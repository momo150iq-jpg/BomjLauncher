cmake_minimum_required(VERSION 3.10.0)
project(LTW VERSION 1.0.0 LANGUAGES C CXX)

set(CMAKE_CXX_STANDARD 17)

add_library(ltw SHARED
    basevertex.c
    blending.c
    egl.c
    framebuffer.c
    env.c
    glformats.c
    license_notice.c
    main.c
    multidraw.c
    of_buffer_copier.c
    proc.c
    query.c
    shader_wrapper.c
    string_utils.c
    stubs.c
    unpack.c
    vertexattrib.c
)

include_directories("${CMAKE_CURRENT_SOURCE_DIR}")
add_subdirectory(unordered_map)
add_subdirectory(vgpu_shaderconv)
add_subdirectory(glsl_optimizer)

target_link_options(ltw PUBLIC
    -Wl,--version-script=${CMAKE_CURRENT_SOURCE_DIR}/version.script
    -Wl,-z,max-page-size=16384
    -ffunction-sections
    -fdata-sections
    -flto
    -Wl,--gc-sections
)

string(TIMESTAMP BUILD_DATE "%d.%m.%y")
target_compile_definitions(ltw PRIVATE BUILD_DATE="${BUILD_DATE}" GIT_HASH="bomj263" GIT_BRANCH="v3_openjdk")

target_link_libraries(ltw unordered_map vgpu_shaderconv glsl_optimizer)
if(ANDROID)
    target_link_libraries(ltw log)
endif()
