cmake_minimum_required(VERSION 3.22.1)

project(aegis_native_dsp LANGUAGES CXX)

add_library(
    aegis_native_dsp
    SHARED
    ../main/cpp/aegis_native_dsp.cpp
)

target_compile_features(aegis_native_dsp PRIVATE cxx_std_17)
