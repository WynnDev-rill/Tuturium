#!/usr/bin/env bash
# Build the pinned local Libra runtime in its own CMake tree, then package only
# the JNI library (weights remain an optional in-app download). No user data
# or audio is sent anywhere.
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/.." && pwd)
CACHE=${1:?usage: build-libra-runtime.sh <cache> <jni-output> <license-output>}
OUT=${2:?missing JNI output}
NOTICE=${3:?missing license output}
SOURCE="$CACHE/audio.cpp"
REF=d7d8dd26f5e9edd43098678ed2e7f88524ee58e5
SDK=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
if [[ -z "$SDK" && -f "$ROOT/local.properties" ]]; then
    SDK=$(sed -n 's/^sdk.dir=//p' "$ROOT/local.properties" | tail -1)
fi
NDK=${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-"$SDK/ndk/27.2.12479018"}}
CMAKE_BIN=${TUTURIUM_CMAKE:-"$SDK/cmake/3.22.1/bin/cmake"}
NINJA_BIN=${TUTURIUM_NINJA:-"$SDK/cmake/3.22.1/bin/ninja"}
[[ -x "$CMAKE_BIN" ]] || CMAKE_BIN=$(command -v cmake)
[[ -x "$NINJA_BIN" ]] || NINJA_BIN=$(command -v ninja)
export PATH="$(dirname "$NINJA_BIN"):$(dirname "$CMAKE_BIN"):$PATH"
# Host shader generation is an ExternalProject and discovers Ninja via PATH.
export PATH="$(dirname "$NINJA_BIN"):$PATH"
[[ -f "$NDK/build/cmake/android.toolchain.cmake" ]] || { echo "Install Android NDK 27.2.12479018" >&2; exit 1; }

mkdir -p "$CACHE" "$OUT" "$NOTICE"
if [[ ! -d "$SOURCE/.git" ]]; then
    mkdir -p "$SOURCE"
    git -C "$SOURCE" init -q
fi
if [[ "$(git -C "$SOURCE" rev-parse HEAD 2>/dev/null || true)" != "$REF" ]]; then
    git -C "$SOURCE" fetch --depth=1 https://github.com/0xShug0/audio.cpp.git "$REF"
    git -C "$SOURCE" checkout --detach --force FETCH_HEAD
fi
[[ "$(git -C "$SOURCE" rev-parse HEAD)" == "$REF" ]]
if [[ -n "$(git -C "$SOURCE" status --porcelain --untracked-files=no)" ]]; then
    echo "Pinned audio.cpp checkout has unexpected tracked modifications" >&2
    exit 1
fi
cp "$SOURCE/LICENSE" "$NOTICE/audio-cpp-LICENSE.txt"
printf 'Libra TTS by Ekam Brar (Apache-2.0): https://huggingface.co/Ekam/Libra-TTS\nNative runtime: https://github.com/0xShug0/audio.cpp/tree/%s\n' "$REF" > "$NOTICE/Libra-NOTICE.txt"

# libtuturium_libra.so exports JNI symbols only. Compile audio.cpp static and
# avoid linking against the different ggml already used by TranslateGemma.
# The app APK does not ship libc++_shared; linking the C++ runtime privately
# avoids a dlopen failure and prevents C++ symbol interposition between engines.
build_runtime() {
    local abi=$1 gpu=$2 build="$CACHE/build-$1-$2"
    local options=()
    if [[ "$gpu" == ON ]]; then
        # The Android NDK only includes the C headers, ggml also needs Vulkan-Hpp.
        local headers="$CACHE/Vulkan-Headers-1.4.321"
        local archive="$CACHE/vulkan-headers-1.4.321.tgz"
        local sha=7c1874f9186d9e7d5245e279cdccaa77a66ed8f52871b428630aeb771dc7623c
        if [[ ! -f "$archive" || "$(sha256sum "$archive" | cut -d' ' -f1)" != "$sha" ]]; then
            curl -fsSL --retry 3 https://codeload.github.com/KhronosGroup/Vulkan-Headers/tar.gz/refs/tags/v1.4.321 -o "$archive" || return 1
        fi
        echo "$sha  $archive" | sha256sum -c - || return 1
        mkdir -p "$headers" || return 1
        tar -xzf "$archive" --strip-components=1 -C "$headers" || return 1
        options+=("-DVulkan_GLSLC_EXECUTABLE=$GLSLC" "-DVulkan_INCLUDE_DIR=$headers/include"
                  "-DTUTURIUM_SPIRV_HEADERS=$NDK/sources/third_party/shaderc/third_party/spirv-tools/external/spirv-headers/include")
    fi
    "$CMAKE_BIN" -S "$ROOT/app/src/main/libra-native" -B "$build" -G Ninja \
      "-DCMAKE_MAKE_PROGRAM=$NINJA_BIN" \
      "-DCMAKE_TOOLCHAIN_FILE=$NDK/build/cmake/android.toolchain.cmake" \
      "-DANDROID_ABI=$abi" -DANDROID_PLATFORM=android-26 -DANDROID_STL=c++_static \
      -DCMAKE_BUILD_TYPE=Release "-DENGINE_ENABLE_VULKAN=$gpu" \
      "-DAUDIOCPP_SOURCE_DIR=$SOURCE" "${options[@]}" || return 1
    "$CMAKE_BIN" --build "$build" --target tuturium_libra --parallel "${TUTURIUM_LIBRA_JOBS:-4}" || return 1
    mkdir -p "$OUT/$abi"
    test -s "$build/libtuturium_libra.so" || return 1
    local elf_tool dependencies
    elf_tool=$(command -v readelf || find -L "$NDK/toolchains/llvm/prebuilt" -type f -name llvm-readelf -perm -u+x -print -quit)
    [[ -n "$elf_tool" ]] || { echo "ELF inspection tool unavailable" >&2; return 1; }
    dependencies=$("$elf_tool" -d "$build/libtuturium_libra.so") || return 1
    if grep -q 'libc++_shared\.so' <<< "$dependencies"; then
        echo "Libra must not require unbundled libc++_shared.so" >&2; return 1
    fi
    cp "$build/libtuturium_libra.so" "$OUT/$abi/libtuturium_libra.so"
}

# Vulkan is enabled by default on arm64 when the NDK has a shader compiler. CPU remains
# a deterministic fallback; release logs explicitly record the backend compiled.
GLSLC=$(find "$NDK/shader-tools" -name glslc -type f -perm -u+x -print -quit 2>/dev/null || true)
for ABI in ${TUTURIUM_LIBRA_ABIS:-arm64-v8a x86_64}; do
    if [[ "$ABI" == arm64-v8a && "${TUTURIUM_LIBRA_GPU:-1}" == 1 && -n "$GLSLC" ]]; then
        if build_runtime "$ABI" ON; then
            echo "Libra $ABI: compiled Vulkan + CPU."
            continue
        fi
        echo "::warning::Libra Vulkan build failed; compiling CPU-only runtime for $ABI."
    fi
    build_runtime "$ABI" OFF
    echo "Libra $ABI: compiled CPU runtime."
done
