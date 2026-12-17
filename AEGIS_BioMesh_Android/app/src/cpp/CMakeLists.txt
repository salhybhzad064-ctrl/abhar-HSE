
cmake_minimum_required(VERSION 3.4.1)

add_library( aegis-native-dsp SHARED aegis_native_dsp.cpp )

# Find liblog for Android logging
find_library( log-lib log )

target_link_libraries( aegis-native-dsp ${log-lib} )
