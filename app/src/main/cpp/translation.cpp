#include <jni.h>
#include <llama.h>
#include <gguf.h>
#include <ggml-backend.h>
#if defined(__aarch64__)
#include <android/log.h>
#include <dlfcn.h>
#endif

#include <atomic>
#include <algorithm>
#include <chrono>
#include <cstdlib>
#include <memory>
#include <stdexcept>
#include <string>
#include <vector>

namespace {
std::atomic<int64_t> epoch{0};
std::atomic<int> generated_tokens{0};
constexpr int context_length = 4096;
constexpr int batch_size = 192;
using Clock = std::chrono::steady_clock;

struct Session {
    std::unique_ptr<llama_model, decltype(&llama_model_free)> model{nullptr, llama_model_free};
    std::unique_ptr<llama_context, decltype(&llama_free)> context{nullptr, llama_free};
    std::vector<llama_token> cached_prefix;
    int64_t ticket = 0;
    jlong prefill_ms = 0;
    jlong decode_ms = 0;
    int prompt_tokens = 0;
    bool hexagon = false;
};

jlong elapsed_ms(Clock::time_point start) {
    return std::chrono::duration_cast<std::chrono::milliseconds>(Clock::now() - start).count();
}

ggml_backend_dev_t accelerator(const char *library, const char *symbol) {
#if defined(__aarch64__)
    // The backend and its registry must stay loaded while GGML can reference them.
    void *plugin = dlopen(library, RTLD_NOW | RTLD_LOCAL);
    if (!plugin) {
        __android_log_print(ANDROID_LOG_INFO, "TuturiumTranslate", "%s: %s", library, dlerror());
        return nullptr;
    }
    const auto make_registry = reinterpret_cast<ggml_backend_reg_t (*)()>(dlsym(plugin, symbol));
    const auto registry = make_registry ? make_registry() : nullptr;
    if (registry && ggml_backend_reg_dev_count(registry) > 0) {
        const auto device = ggml_backend_reg_dev_get(registry, 0);
        if (device) {
            ggml_backend_register(registry);
            __android_log_print(ANDROID_LOG_INFO, "TuturiumTranslate", "device=%s",
                                ggml_backend_dev_description(device));
            return device;
        }
    }
    dlclose(plugin);
#endif
    return nullptr;
}

bool cancelled(void *payload) {
    return epoch.load() != *static_cast<int64_t *>(payload);
}

std::string render_chat(const char *format, const char *instruction) {
    if (!format || !*format) return {};
    const llama_chat_message message{"user", instruction};
    const int size = llama_chat_apply_template(format, &message, 1, true, nullptr, 0);
    if (size <= 0 || size > 131072) return {};
    std::string result(size + 1, '\0');
    if (llama_chat_apply_template(format, &message, 1, true, result.data(), result.size()) != size) return {};
    result.resize(size);
    return result;
}

const char *gguf_string(const gguf_context *model, const char *key) {
    const auto index = gguf_find_key(model, key);
    return index >= 0 && gguf_get_kv_type(model, index) == GGUF_TYPE_STRING
        ? gguf_get_val_str(model, index) : "";
}

std::string ascii_metadata(const char *value) {
    std::string result;
    for (; *value && result.size() < 512; ++value) {
        const auto c = static_cast<unsigned char>(*value);
        result.push_back(c >= 32 && c < 127 ? char(c) : ' ');
    }
    return result;
}

void fail(JNIEnv *env, const char *type, const char *message) {
    const auto klass = env->FindClass(type);
    if (klass) env->ThrowNew(klass, message);
}

std::string bytes(JNIEnv *env, jbyteArray array) {
    std::string text(env->GetArrayLength(array), '\0');
    env->GetByteArrayRegion(array, 0, text.size(), reinterpret_cast<jbyte *>(text.data()));
    return text;
}

void append_tokens(std::vector<llama_token> &target, const llama_vocab *vocab,
                   const std::string &text, bool parse_special) {
    const auto size = llama_tokenize(vocab, text.data(), text.size(), nullptr, 0, false, parse_special);
    if (!size) return;
    if (size > 0) throw std::runtime_error("Ukuran token tidak valid.");
    const auto start = target.size();
    target.resize(start - size);
    const auto count = llama_tokenize(vocab, text.data(), text.size(), target.data() + start,
                                      -size, false, parse_special);
    if (count != -size) throw std::runtime_error("Teks tidak dapat ditokenisasi.");
}

void decode(Session &session, llama_token *tokens, int count) {
    if (cancelled(&session.ticket)) throw std::runtime_error("Terjemahan dibatalkan.");
    if (llama_decode(session.context.get(), llama_batch_get_one(tokens, count)) != 0)
        throw std::runtime_error("Model tidak dapat memproses teks.");
}
}

extern "C" JNIEXPORT jlong JNICALL
Java_id_tuturium_app_NativeTranslation_epoch(JNIEnv *, jobject) { return epoch.load(); }

extern "C" JNIEXPORT jobjectArray JNICALL
Java_id_tuturium_app_NativeTranslation_inspectGguf(JNIEnv *env, jobject, jstring path) {
    const char *filename = env->GetStringUTFChars(path, nullptr);
    if (!filename) return nullptr;
    std::unique_ptr<gguf_context, decltype(&gguf_free)> model(
        gguf_init_from_file(filename, {true, nullptr}), gguf_free);
    env->ReleaseStringUTFChars(path, filename);
    if (!model || gguf_get_n_tensors(model.get()) == 0) return nullptr;
    const auto part_count = gguf_find_key(model.get(), "split.count");
    if (part_count >= 0 && (gguf_get_kv_type(model.get(), part_count) != GGUF_TYPE_UINT16 ||
        gguf_get_val_u16(model.get(), part_count) > 1)) return nullptr;
    const auto type = std::string(gguf_string(model.get(), "general.type"));
    if (!type.empty() && type != "model") return nullptr;
    const auto architecture = ascii_metadata(gguf_string(model.get(), "general.architecture"));
    const auto identity = ascii_metadata(gguf_string(model.get(), "general.name")) + " " +
        ascii_metadata(gguf_string(model.get(), "general.basename")) + " " +
        ascii_metadata(gguf_string(model.get(), "general.finetune"));
    const bool supported = !render_chat(gguf_string(model.get(), "tokenizer.chat_template"), "TUTURIUM_TEXT").empty();
    const auto result = env->NewObjectArray(3, env->FindClass("java/lang/String"), nullptr);
    if (!result) return nullptr;
    env->SetObjectArrayElement(result, 0, env->NewStringUTF(architecture.c_str()));
    env->SetObjectArrayElement(result, 1, env->NewStringUTF(identity.c_str()));
    env->SetObjectArrayElement(result, 2, env->NewStringUTF(supported ? "1" : "0"));
    return result;
}

extern "C" JNIEXPORT jbyteArray JNICALL
Java_id_tuturium_app_NativeTranslation_chatPrompt(JNIEnv *env, jobject, jlong handle, jbyteArray message) {
    const auto &session = *reinterpret_cast<Session *>(handle);
    const auto input = bytes(env, message);
    const auto output = render_chat(llama_model_chat_template(session.model.get(), nullptr), input.c_str());
    if (output.empty()) return nullptr;
    const auto result = env->NewByteArray(output.size());
    if (result) env->SetByteArrayRegion(result, 0, output.size(), reinterpret_cast<const jbyte *>(output.data()));
    return result;
}

extern "C" JNIEXPORT void JNICALL
Java_id_tuturium_app_NativeTranslation_cancel(JNIEnv *, jobject) { ++epoch; }

extern "C" JNIEXPORT jint JNICALL
Java_id_tuturium_app_NativeTranslation_generatedTokens(JNIEnv *, jobject) {
    return generated_tokens.load(std::memory_order_relaxed);
}

extern "C" JNIEXPORT jlong JNICALL
Java_id_tuturium_app_NativeTranslation_open(JNIEnv *env, jobject, jstring path, jint threads,
                                           jlong ticket, jint engine, jstring backend_directory) {
    generated_tokens.store(0, std::memory_order_relaxed);
    static const bool initialized = [] { llama_backend_init(); return true; }();
    (void) initialized;
    auto session = std::make_unique<Session>();
    session->ticket = ticket;
    session->hexagon = engine == 2;
    ggml_backend_dev_t device = nullptr;
    if (engine != 0 && backend_directory) {
        const char *directory = env->GetStringUTFChars(backend_directory, nullptr);
        if (!directory) return 0;
        if (engine == 1) {
            setenv("GGML_OPENCL_KERNEL_CACHE_DIR", directory, 1);
        } else if (engine == 2) {
            setenv("GGML_HEXAGON_LIBHTP_DIR", directory, 1);
            // The v73 HMX path can corrupt output (llama.cpp #31645).
            // Keep offloading to Hexagon, using HVX instead of HMX.
            setenv("GGML_HEXAGON_NHMX", "0", 1);
            setenv("GGML_HEXAGON_MM_SELECT", "1", 1);
        }
        env->ReleaseStringUTFChars(backend_directory, directory);
        if (engine == 1) {
            static const auto gpu = accelerator("libggml-opencl.so", "ggml_backend_opencl_reg");
            device = gpu;
        } else if (engine == 2) {
            static const auto npu = accelerator("libggml-hexagon.so", "ggml_backend_hexagon_reg");
            device = npu;
        }
    }
    if ((engine != 0 && !device) || cancelled(&session->ticket)) return 0;
    ggml_backend_dev_t devices[] = {device, nullptr};
    auto params = llama_model_default_params();
    params.devices = devices;
    params.n_gpu_layers = device ? -1 : 0;
    params.load_mode = LLAMA_LOAD_MODE_MMAP;
    params.progress_callback = [](float, void *data) { return !cancelled(data); };
    params.progress_callback_user_data = &session->ticket;
    const char *name = env->GetStringUTFChars(path, nullptr);
    if (!name) return 0;
    session->model.reset(llama_model_load_from_file(name, params));
    env->ReleaseStringUTFChars(path, name);
    if (!session->model) {
        fail(env, "java/lang/IllegalStateException", "Model tidak dapat dimuat.");
        return 0;
    }
    auto context = llama_context_default_params();
    context.n_ctx = context_length;
    context.n_batch = batch_size;
    context.n_ubatch = batch_size;
    context.n_threads = threads;
    context.n_threads_batch = threads;
    context.op_offload = device != nullptr;
    context.abort_callback = cancelled;
    context.abort_callback_data = &session->ticket;
    session->context.reset(llama_init_from_model(session->model.get(), context));
    if (!session->context) {
        fail(env, "java/lang/IllegalStateException", "Memori untuk terjemahan tidak tersedia.");
        return 0;
    }
    return reinterpret_cast<jlong>(session.release());
}

extern "C" JNIEXPORT void JNICALL
Java_id_tuturium_app_NativeTranslation_close(JNIEnv *, jobject, jlong handle) {
    delete reinterpret_cast<Session *>(handle);
}

extern "C" JNIEXPORT jlongArray JNICALL
Java_id_tuturium_app_NativeTranslation_timings(JNIEnv *env, jobject, jlong handle) {
    const auto &session = *reinterpret_cast<Session *>(handle);
    const jlong values[] = {session.prefill_ms, session.decode_ms, session.prompt_tokens,
                            generated_tokens.load(std::memory_order_relaxed)};
    const auto result = env->NewLongArray(4);
    if (result) env->SetLongArrayRegion(result, 0, 4, values);
    return result;
}

extern "C" JNIEXPORT jbyteArray JNICALL
Java_id_tuturium_app_NativeTranslation_translate(JNIEnv *env, jobject, jlong handle,
                                                jbyteArray prefix, jbyteArray input,
                                                jbyteArray suffix, jint threads, jlong ticket) {
    generated_tokens.store(0, std::memory_order_relaxed);
    auto &session = *reinterpret_cast<Session *>(handle);
    session.ticket = ticket;
    try {
        auto *context = session.context.get();
        const auto *vocab = llama_model_get_vocab(session.model.get());
        std::vector<llama_token> prompt_prefix;
        append_tokens(prompt_prefix, vocab, bytes(env, prefix), true);
        if (!prompt_prefix.empty() && llama_vocab_get_add_bos(vocab) &&
            prompt_prefix.front() != llama_vocab_bos(vocab)) {
            prompt_prefix.insert(prompt_prefix.begin(), llama_vocab_bos(vocab));
        }
        auto tokens = prompt_prefix;
        append_tokens(tokens, vocab, bytes(env, input), false);
        append_tokens(tokens, vocab, bytes(env, suffix), true);
        const int budget = static_cast<int>(llama_n_ctx(context)) - static_cast<int>(tokens.size());
        if (budget < 1600) return nullptr;
        // Parallelize the linear prefill, while keeping decode's worker count bounded.
        const int prefill_threads = threads == 1 ? 1 : std::min(threads + 1, 4);
        llama_set_n_threads(context, threads, prefill_threads);
        auto memory = llama_get_memory(context);
        const auto prefix_end = static_cast<llama_pos>(prompt_prefix.size());
        const bool reuse_prefix = prefix_end > 0 && session.cached_prefix == prompt_prefix &&
            llama_memory_seq_pos_min(memory, 0) == 0 &&
            llama_memory_seq_pos_max(memory, 0) >= prefix_end - 1 &&
            llama_memory_seq_rm(memory, 0, prefix_end, -1);
        // Gemma's sliding window can evict the prefix. Metadata-only clear is
        // sufficient for a fresh sequence if the exact prefix is no longer live.
        if (!reuse_prefix) llama_memory_clear(memory, false);
        const size_t start = reuse_prefix ? prompt_prefix.size() : 0;
        const auto prefill_start = Clock::now();
        for (size_t i = start; i < tokens.size(); i += batch_size) {
            decode(session, tokens.data() + i, std::min<size_t>(batch_size, tokens.size() - i));
        }
        llama_synchronize(context);
        session.prefill_ms = elapsed_ms(prefill_start);
        session.prompt_tokens = static_cast<int>(tokens.size() - start);
        session.cached_prefix = std::move(prompt_prefix);

        std::unique_ptr<llama_sampler, decltype(&llama_sampler_free)> sampler(
            llama_sampler_init_greedy(), llama_sampler_free);
        const auto decode_start = Clock::now();
        std::string result;
        for (int i = 0; i < budget - 1; ++i) {
            if (cancelled(&session.ticket)) throw std::runtime_error("Terjemahan dibatalkan.");
            auto token = llama_sampler_sample(sampler.get(), context, -1);
            if (llama_vocab_is_eog(vocab, token)) {
                session.decode_ms = elapsed_ms(decode_start);
                const auto output = env->NewByteArray(result.size());
                if (output) env->SetByteArrayRegion(output, 0, result.size(),
                    reinterpret_cast<const jbyte *>(result.data()));
                return output;
            }
            char piece[256];
            const int size = llama_token_to_piece(vocab, token, piece, sizeof(piece), 0, false);
            if (size < 0) throw std::runtime_error("Keluaran token tidak valid.");
            result.append(piece, size);
            decode(session, &token, 1);
            generated_tokens.fetch_add(1, std::memory_order_relaxed);
        }
        // Report a missing end token separately from a prompt that needs splitting.
        if (session.hexagon) {
            throw std::runtime_error("Batas token tercapai sebelum terjemahan selesai.");
        }
        // CPU and GPU keep the existing split-and-retry behavior.
        return nullptr;
    } catch (const std::exception &error) {
        session.cached_prefix.clear();
        fail(env, "java/lang/IllegalStateException", error.what());
        return nullptr;
    }
}
