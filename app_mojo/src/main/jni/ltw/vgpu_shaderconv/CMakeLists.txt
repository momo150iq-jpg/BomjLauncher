set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -fPIC")

add_library(vgpu_shaderconv STATIC shaderconv.c)
