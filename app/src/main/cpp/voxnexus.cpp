#include <jni.h>
#include <voxnexus-mt.h>

#include <atomic>
#include <cstring>
#include <string>

namespace {
std::atomic<jlong> epoch{0};
std::atomic<int> tokens{0};

std::string bytes(JNIEnv *env, jbyteArray input) {
    std::string result(env->GetArrayLength(input), '\0');
    env->GetByteArrayRegion(input, 0, result.size(), reinterpret_cast<jbyte *>(result.data()));
    return result;
}

void fail(JNIEnv *env, const char *message) {
    const auto type = env->FindClass("java/lang/IllegalStateException");
    if (type) env->ThrowNew(type, message);
}

bool progress(const char *, void *payload) {
    tokens.fetch_add(1, std::memory_order_relaxed);
    return epoch.load() == *static_cast<jlong *>(payload);
}
}

extern "C" JNIEXPORT jlong JNICALL
Java_id_tuturium_app_NativeVox_epoch(JNIEnv *, jobject) {
    return epoch.load();
}

extern "C" JNIEXPORT void JNICALL
Java_id_tuturium_app_NativeVox_cancel(JNIEnv *, jobject) {
    ++epoch;
}

extern "C" JNIEXPORT jint JNICALL
Java_id_tuturium_app_NativeVox_generatedTokens(JNIEnv *, jobject) {
    return tokens.load(std::memory_order_relaxed);
}

extern "C" JNIEXPORT jlong JNICALL
Java_id_tuturium_app_NativeVox_open(JNIEnv *env, jobject, jstring path, jint threads) {
    const char *name = env->GetStringUTFChars(path, nullptr);
    if (!name) return 0;
    auto params = voxnexus_mt_default_params();
    params.n_gpu_layers = 0;
    params.n_threads = threads;
    params.n_threads_batch = threads;
    params.poll = 0;
    voxnexus_mt_context *context = nullptr;
    const auto status = voxnexus_mt_init(name, &params, &context);
    env->ReleaseStringUTFChars(path, name);
    if (status != VOXNEXUS_MT_OK) {
        fail(env, "Runtime VoxNexus gagal memuat model. Periksa file Q4_0 dan memori yang tersedia.");
        return 0;
    }
    return reinterpret_cast<jlong>(context);
}

extern "C" JNIEXPORT void JNICALL
Java_id_tuturium_app_NativeVox_close(JNIEnv *, jobject, jlong handle) {
    voxnexus_mt_free(reinterpret_cast<voxnexus_mt_context *>(handle));
}

extern "C" JNIEXPORT jbyteArray JNICALL
Java_id_tuturium_app_NativeVox_translate(JNIEnv *env, jobject, jlong handle,
                                       jbyteArray input, jbyteArray from, jbyteArray to, jlong ticket) {
    tokens.store(0, std::memory_order_relaxed);
    if (epoch.load() != ticket) {
        fail(env, "Inferensi VoxNexus dibatalkan.");
        return nullptr;
    }
    voxnexus_mt_result result{};
    const auto status = voxnexus_mt_translate_stream(reinterpret_cast<voxnexus_mt_context *>(handle),
        bytes(env, input).c_str(), bytes(env, from).c_str(), bytes(env, to).c_str(), progress, &ticket, &result);
    jbyteArray output = nullptr;
    if (status == VOXNEXUS_MT_OK && result.text && !result.truncated) {
        const auto length = std::strlen(result.text);
        output = env->NewByteArray(length);
        if (output) env->SetByteArrayRegion(output, 0, length, reinterpret_cast<const jbyte *>(result.text));
    } else if (status != VOXNEXUS_MT_ERROR_INPUT_TOO_LONG && !(status == VOXNEXUS_MT_OK && result.truncated)) {
        fail(env, status == VOXNEXUS_MT_ERROR_LANGUAGE ? "Pasangan bahasa ini belum didukung VoxNexus."
                                                       : "Inferensi VoxNexus gagal atau dibatalkan.");
    }
    voxnexus_mt_result_free(&result);
    return output;
}
