cmake_minimum_required(VERSION 3.31.6)
project(forma_llama_android LANGUAGES C CXX)

include(FetchContent)

# Keep the native runtime pinned to the exact revision audited in docs/23.
set(FORMA_LLAMA_COMMIT "3234c400b5191de9bab75da54f77ef7c700f6f34" CACHE STRING "Pinned llama.cpp revision" FORCE)

# CPU-only, static upstream libraries. No GPU, Vulkan, OpenCL, CUDA, OpenMP,
# backend plugin loading, examples, server, or upstream common sample wrapper.
set(BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_COMMON OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TESTS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_SERVER OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_APP OFF CACHE BOOL "" FORCE)
set(GGML_NATIVE OFF CACHE BOOL "" FORCE)
set(GGML_CPU ON CACHE BOOL "" FORCE)
set(GGML_BACKEND_DL OFF CACHE BOOL "" FORCE)
set(GGML_CPU_ALL_VARIANTS OFF CACHE BOOL "" FORCE)
set(GGML_OPENMP OFF CACHE BOOL "" FORCE)
set(GGML_LLAMAFILE OFF CACHE BOOL "" FORCE)
set(GGML_CUDA OFF CACHE BOOL "" FORCE)
set(GGML_VULKAN OFF CACHE BOOL "" FORCE)
set(GGML_METAL OFF CACHE BOOL "" FORCE)
set(GGML_HIP OFF CACHE BOOL "" FORCE)
set(GGML_SYCL OFF CACHE BOOL "" FORCE)
set(GGML_RPC OFF CACHE BOOL "" FORCE)

FetchContent_Declare(
    llama_cpp
    GIT_REPOSITORY https://github.com/ggml-org/llama.cpp.git
    GIT_TAG ${FORMA_LLAMA_COMMIT}
    GIT_SHALLOW FALSE
    GIT_SUBMODULES ggml
    GIT_SUBMODULES_RECURSE TRUE
)
FetchContent_MakeAvailable(llama_cpp)

add_library(forma_llama SHARED forma_llama_jni.cpp)
target_compile_features(forma_llama PRIVATE cxx_std_17)
target_compile_options(forma_llama PRIVATE -Wall -Wextra -Werror=return-type)
target_include_directories(forma_llama PRIVATE ${llama_cpp_SOURCE_DIR}/include)
target_link_libraries(forma_llama PRIVATE llama android log)
