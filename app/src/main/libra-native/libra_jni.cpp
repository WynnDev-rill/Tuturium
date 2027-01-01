#include <jni.h>
#include "audiocpp.h"
#include <algorithm>
#include <atomic>
#include <cmath>
#include <cstdint>
#include <limits>
#include <memory>
#include <mutex>
#include <stdexcept>
#include <string>
#include <unordered_map>
#include <vector>

namespace {

void throw_io(JNIEnv * env, const char * message) {
    if (!env->ExceptionCheck()) {
        jclass cls = env->FindClass("java/io/IOException");
        if (cls) env->ThrowNew(cls, message);
    }
}

void check_status(audiocpp_status status, const char * stage) {
    if (status != AUDIOCPP_OK) {
        const char * error = audiocpp_last_error();
        throw std::runtime_error(std::string(stage) + ": " + (error ? error : "unknown audio runtime error"));
    }
}

// Java's GetStringUTFChars uses modified UTF-8. Text may contain astral Unicode
// or embedded nulls. Convert through the platform's standard UTF-8 encoding.
std::string utf8(JNIEnv * env, jstring input) {
    if (!input) return {};
    jclass cls = env->GetObjectClass(input);
    jmethodID method = env->GetMethodID(cls, "getBytes", "(Ljava/lang/String;)[B");
    jstring charset = env->NewStringUTF("UTF-8");
    auto bytes = static_cast<jbyteArray>(env->CallObjectMethod(input, method, charset));
    if (!bytes || env->ExceptionCheck()) throw std::runtime_error("UTF-8 conversion failed");
    jsize length = env->GetArrayLength(bytes);
    std::string value(static_cast<size_t>(length), '\0');
    env->GetByteArrayRegion(bytes, 0, length, reinterpret_cast<jbyte *>(value.data()));
    env->DeleteLocalRef(bytes);
    env->DeleteLocalRef(charset);
    env->DeleteLocalRef(cls);
    if (env->ExceptionCheck()) throw std::runtime_error("UTF-8 conversion failed");
    // C ABI accepts null-terminated strings; don't silently truncate an utterance.
    std::replace(value.begin(), value.end(), '\0', ' ');
    return value;
}

struct RequestDeleter { void operator()(audiocpp_request * p) const { audiocpp_request_free(p); } };
struct ResultDeleter { void operator()(audiocpp_result * p) const { audiocpp_result_free(p); } };

struct Runtime {
    audiocpp_registry * registry = nullptr;
    audiocpp_model * model = nullptr;
    audiocpp_session * session = nullptr;
    std::string backend;
    int threads;
    std::atomic<bool> stopped{false};
    bool streaming = true;
    std::mutex run_mutex;  // one warm inference session, no concurrent generation
    std::mutex session_mutex; // protects lifetime for asynchronous cancellation

    Runtime(std::string selected, int count) : backend(std::move(selected)), threads(count) {}
    ~Runtime() {
        audiocpp_session_free(session);
        audiocpp_model_free(model);
        audiocpp_registry_free(registry);
    }
    void ensure_session() {
        std::lock_guard<std::mutex> lock(session_mutex);
        if (!session) {
            audiocpp_backend_config config{backend.c_str(), 0, threads};
            if (streaming && audiocpp_session_create(model, "tts", "streaming", &config, nullptr, &session) != AUDIOCPP_OK) {
                streaming = false; // Old GGUFs can carry an offline-only spec.
            }
            if (!streaming) {
                check_status(audiocpp_session_create(model, "tts", "offline", &config, nullptr, &session),
                             "Create Libra session");
            }
            if (backend == "vulkan") {
                const char * actual = nullptr;
                check_status(audiocpp_session_backend(session, &actual, nullptr, nullptr, nullptr),
                             "Read Libra backend");
                if (!actual || backend != actual) throw std::runtime_error("Libra Vulkan unavailable");
            }
        }
    }
    void cancel() {
        std::lock_guard<std::mutex> lock(session_mutex);
        stopped = true;
        if (session) audiocpp_cancel_session(session);
    }
    void discard_session() {
        std::lock_guard<std::mutex> lock(session_mutex);
        audiocpp_session_free(session);
        session = nullptr;
    }
};

std::mutex handles_mutex;
std::unordered_map<jlong, std::shared_ptr<Runtime>> handles;
std::atomic<jlong> next_handle{1};

std::shared_ptr<Runtime> get_runtime(jlong handle) {
    std::lock_guard<std::mutex> lock(handles_mutex);
    auto it = handles.find(handle);
    if (it == handles.end()) throw std::runtime_error("Libra session is closed");
    return it->second;
}

jfloatArray float_pcm(JNIEnv * env, const audiocpp_result * result, size_t & total) {
    const float * samples = nullptr;
    size_t frames = 0;
    int rate = 0, channels = 0;
    check_status(audiocpp_result_audio(result, &samples, &frames, &rate, &channels), "Read Libra PCM");
    if (!samples || frames == 0 || frames > 24000u * 600u - total || rate != 24000 || channels != 1)
        throw std::runtime_error("Invalid Libra PCM");
    for (size_t i = 0; i < frames; ++i) {
        if (!std::isfinite(samples[i])) throw std::runtime_error("Libra produced non-finite PCM");
    }
    total += frames;
    auto pcm = env->NewFloatArray(static_cast<jsize>(frames));
    if (!pcm) throw std::bad_alloc();
    env->SetFloatArrayRegion(pcm, 0, static_cast<jsize>(frames), samples);
    if (env->ExceptionCheck()) throw std::runtime_error("Libra PCM transfer failed");
    return pcm;
}

// The pinned C++ C-API guard catches sink exceptions and resets the codec on abort.
// audiocpp_cancel_session alone only interrupts offline-mode requests.
struct Sink {
    JNIEnv * env;
    jobject receiver;
    jmethodID accept;
    Runtime & runtime;
    size_t frames = 0;
    static void publish(const audiocpp_event * event, void * opaque) {
        auto & self = *static_cast<Sink *>(opaque);
        if (self.runtime.stopped) throw std::runtime_error("Libra stopped");
        auto block = float_pcm(self.env, audiocpp_event_as_result(event), self.frames);
        auto more = self.env->CallBooleanMethod(self.receiver, self.accept, block);
        self.env->DeleteLocalRef(block);
        if (self.env->ExceptionCheck() || !more) {
            self.runtime.stopped = true;
            throw std::runtime_error("Libra callback stopped");
        }
    }
};

} // namespace

extern "C" JNIEXPORT jlong JNICALL
Java_id_tuturium_app_LibraNative_createNative(JNIEnv * env, jobject, jstring model_path,
                                              jint threads, jstring selected_backend) {
    try {
        auto path = utf8(env, model_path);
        auto backend = utf8(env, selected_backend);
        if (path.empty()) throw std::invalid_argument("Empty Libra model path");
        const bool offline = backend == "cpu-offline";
        if (offline || backend.empty()) backend = "cpu";
        if (backend != "cpu" && backend != "vulkan" && backend != "best")
            throw std::invalid_argument("Unsupported Libra backend");
        auto runtime = std::make_shared<Runtime>(backend, std::clamp(static_cast<int>(threads), 1, 8));
        runtime->streaming = !offline;
        check_status(audiocpp_registry_create(nullptr, &runtime->registry), "Create Libra registry");
        audiocpp_model_config config{"libra_tts", nullptr, nullptr, nullptr};
        check_status(audiocpp_model_load(runtime->registry, path.c_str(), &config, nullptr, &runtime->model),
                     "Load Libra model");
        runtime->ensure_session();
        jlong handle = next_handle.fetch_add(1);
        std::lock_guard<std::mutex> lock(handles_mutex);
        handles.emplace(handle, std::move(runtime));
        return handle;
    } catch (const std::exception & e) {
        throw_io(env, e.what());
        return 0;
    } catch (...) {
        throw_io(env, "Unknown Libra model error");
        return 0;
    }
}

extern "C" JNIEXPORT jfloatArray JNICALL
Java_id_tuturium_app_LibraNative_synthesizeNative(JNIEnv * env, jobject, jlong handle, jstring input,
                                                  jstring voice, jstring style, jint seed, jobject receiver) {
    try {
        auto runtime = get_runtime(handle);
        std::lock_guard<std::mutex> run_lock(runtime->run_mutex);
        runtime->stopped = false;
        const auto text = utf8(env, input);
        const auto voice_id = utf8(env, voice);
        const auto style_id = utf8(env, style);
        if (text.empty()) throw std::invalid_argument("Empty Libra utterance");
        // Keep the model, reuse the warmed runtime/session, and retain upstream sampler defaults.
        runtime->ensure_session();
        std::unique_ptr<audiocpp_request, RequestDeleter> request(audiocpp_request_create());
        if (!request) throw std::runtime_error("Create Libra request failed");
        check_status(audiocpp_request_set_text(request.get(), text.c_str(), "id"), "Set Libra text");
        check_status(audiocpp_request_set_option(request.get(), "voice_id", voice_id.c_str()), "Set Libra voice");
        if (!style_id.empty()) {
            check_status(audiocpp_request_set_option(request.get(), "style", style_id.c_str()), "Set Libra style");
        }
        const auto seed_text = std::to_string(std::max(0, static_cast<int>(seed)));
        check_status(audiocpp_request_set_option(request.get(), "seed", seed_text.c_str()), "Set Libra seed");

        audiocpp_result * raw = nullptr;
        if (receiver && !runtime->streaming) throw std::runtime_error("Libra streaming not available");
        if (runtime->streaming) {
            jmethodID accept = nullptr;
            if (receiver) {
                auto cls = env->GetObjectClass(receiver);
                if (!cls) return nullptr;
                accept = env->GetMethodID(cls, "accept", "([F)Z");
                env->DeleteLocalRef(cls);
                if (!accept) return nullptr;
            }
            Sink sink{env, receiver, accept, *runtime};
            // Full clips use the offline codec block size. Playback starts with one
            // frame and grows progressively, with identical weights and sampler.
            check_status(audiocpp_request_set_option(request.get(), "stream_chunk_policy", receiver ? "grow" : "fixed"), "Chunk policy");
            check_status(audiocpp_request_set_option(request.get(), "stream_frames_per_event", receiver ? "12" : "48"), "Chunk size");
            check_status(audiocpp_stream_set_event_callback(runtime->session, receiver ? Sink::publish : nullptr, &sink),
                         "Attach Libra sink");
            const auto status = audiocpp_stream_start(runtime->session, request.get());
            // Detach before returning, even when Java threw or cancelled.
            const auto detached = audiocpp_stream_set_event_callback(runtime->session, nullptr, nullptr);
            if (status != AUDIOCPP_OK || detached != AUDIOCPP_OK) {
                if (runtime->stopped && detached == AUDIOCPP_OK) return nullptr;
                runtime->streaming = false;
                runtime->discard_session();
                throw std::runtime_error("Libra stream failed");
            }
            if (receiver) {
                check_status(audiocpp_stream_reset(runtime->session), "Reset Libra stream");
                if (!sink.frames) throw std::runtime_error("Empty Libra stream");
                return nullptr;
            }
            check_status(audiocpp_stream_finish(runtime->session, &raw), "Finish Libra stream");
        } else {
            const auto status = audiocpp_session_run(runtime->session, request.get(), &raw);
            if (status != AUDIOCPP_OK) {
                audiocpp_result_free(raw);
                runtime->discard_session();
                check_status(status, "Libra synthesis");
            }
        }
        std::unique_ptr<audiocpp_result, ResultDeleter> result(raw);
        size_t total = 0;
        return float_pcm(env, result.get(), total);
    } catch (const std::exception & e) {
        throw_io(env, e.what());
        return nullptr;
    } catch (...) {
        throw_io(env, "Unknown Libra synthesis error");
        return nullptr;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_id_tuturium_app_LibraNative_cancelNative(JNIEnv *, jobject, jlong handle) {
    try { get_runtime(handle)->cancel(); } catch (...) {}
}

extern "C" JNIEXPORT void JNICALL
Java_id_tuturium_app_LibraNative_destroyNative(JNIEnv *, jobject, jlong handle) {
    std::shared_ptr<Runtime> runtime;
    {
        std::lock_guard<std::mutex> lock(handles_mutex);
        auto it = handles.find(handle);
        if (it == handles.end()) return;
        runtime = std::move(it->second);
        handles.erase(it);
    }
    // An active synthesis holds its own shared_ptr; cancellation never frees a live session.
    runtime->cancel();
}
