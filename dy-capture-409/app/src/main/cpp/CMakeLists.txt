cmake_minimum_required(VERSION 3.22.1)
project(dycapture LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(dycapture SHARED dy_capture_ssl.cpp)

# 只依赖系统库，无第三方依赖（inline hook 见 simple_hook.h）
target_link_libraries(dycapture log android)

target_compile_options(dycapture PRIVATE
        -O2
        -fvisibility=hidden
        -fno-exceptions
        -fno-rtti)