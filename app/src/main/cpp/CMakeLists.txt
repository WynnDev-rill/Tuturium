cmake_minimum_required(VERSION 3.22)
project(tuturium_translation LANGUAGES C CXX)

include(FetchContent)
if(ANDROID_ABI STREQUAL "arm64-v8a")
    # The optional Snapdragon backends share ggml-base with the pinned runtime.
    set(BUILD_SHARED_LIBS ON CACHE BOOL "" FORCE)
else()
    set(BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
endif()
set(GGML_NATIVE OFF CACHE BOOL "" FORCE)
set(GGML_OPENMP OFF CACHE BOOL "" FORCE)
set(GGML_LLAMAFILE OFF CACHE BOOL "" FORCE)
if(ANDROID_ABI STREQUAL "x86_64")
    # The Cloud emulator lacks AVX and older Android x86 devices may lack it too.
    foreach(flag AVX AVX2 BMI2 F16C FMA)
        set(GGML_${flag} OFF CACHE BOOL "" FORCE)
    endforeach()
endif()
set(LLAMA_OPENSSL OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_COMMON OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TESTS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TOOLS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_SERVER OFF CACHE BOOL "" FORCE)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)
set(CMAKE_TLS_VERIFY ON)
FetchContent_Declare(llama_cpp
    URL https://codeload.github.com/ggml-org/llama.cpp/tar.gz/refs/tags/b13093
    URL_HASH SHA256=8df2e9ef13f82984ce0fd645dd74b6b3158a0bf07042980431cac0ec7bd215ff)
FetchContent_MakeAvailable(llama_cpp)

add_library(tuturium_translation SHARED translation.cpp)
target_compile_features(tuturium_translation PRIVATE cxx_std_17)
target_link_libraries(tuturium_translation PRIVATE llama)
target_link_options(tuturium_translation PRIVATE "-Wl,-z,max-page-size=16384")
if(ANDROID_ABI STREQUAL "arm64-v8a")
    target_link_libraries(tuturium_translation PRIVATE dl log)
    foreach(target llama ggml ggml-base ggml-cpu)
        target_link_options(${target} PRIVATE "-Wl,-z,max-page-size=16384")
    endforeach()
endif()

if(ANDROID_ABI STREQUAL "arm64-v8a")
    # VoxNexus has a different GGML/llama ABI. Hide its static symbols inside
    # a separate JNI library so it can coexist with the reader's GGUF engine.
    include(ExternalProject)
    set(vox_build "${CMAKE_CURRENT_BINARY_DIR}/vox-runtime")
    set(vox_archives "${vox_build}/archives")
    ExternalProject_Add(vox_runtime
        URL https://codeload.github.com/VoxNexusAI/voxnexus-mt.cpp/tar.gz/refs/tags/v0.1.2
        URL_HASH SHA256=350816fdb9d790b6a419b9db77f547eb519b107816f8997455a2ad9199d6c0fc
        SOURCE_DIR "${vox_build}/source"
        BINARY_DIR "${vox_build}/build"
        CONFIGURE_COMMAND "${CMAKE_COMMAND}" -S "${CMAKE_CURRENT_SOURCE_DIR}/vox-runtime"
            -B <BINARY_DIR> -G "${CMAKE_GENERATOR}"
            -DVOX_SOURCE=<SOURCE_DIR> -DCMAKE_ARCHIVE_OUTPUT_DIRECTORY=${vox_archives}
            -DCMAKE_BUILD_TYPE=Release -DCMAKE_TOOLCHAIN_FILE=${CMAKE_TOOLCHAIN_FILE}
            -DCMAKE_MAKE_PROGRAM=${CMAKE_MAKE_PROGRAM}
            -DANDROID_ABI=${ANDROID_ABI} -DANDROID_PLATFORM=${ANDROID_PLATFORM}
        BUILD_COMMAND "${CMAKE_COMMAND}" --build <BINARY_DIR> --target voxnexus-mt --parallel 3
        INSTALL_COMMAND ""
        BUILD_BYPRODUCTS "${vox_archives}/libvoxnexus-mt.a" "${vox_archives}/libllama.a"
            "${vox_archives}/libggml.a" "${vox_archives}/libggml-base.a" "${vox_archives}/libggml-cpu.a")
    add_library(tuturium_vox SHARED voxnexus.cpp)
    add_dependencies(tuturium_vox vox_runtime)
    target_include_directories(tuturium_vox PRIVATE "${vox_build}/source/tools/voxnexus-mt")
    target_compile_features(tuturium_vox PRIVATE cxx_std_17)
    target_link_libraries(tuturium_vox PRIVATE "-Wl,--start-group"
        "${vox_archives}/libvoxnexus-mt.a" "${vox_archives}/libllama.a" "${vox_archives}/libggml.a"
        "${vox_archives}/libggml-base.a" "${vox_archives}/libggml-cpu.a" "-Wl,--end-group" dl m)
    target_link_options(tuturium_vox PRIVATE "-Wl,--exclude-libs,ALL" "-Wl,-z,max-page-size=16384")
endif()
