
#include <jni.h>
#include <vector>
#include <cmath>
#include <complex>
#include <algorithm>

// Simple FFT for tremor analysis (Cooley-Tukey)
void fft(std::vector<std::complex<double>>& x) {
    const size_t n = x.size();
    if (n <= 1) return;

    size_t k = n / 2;
    std::vector<std::complex<double>> even(k), odd(k);
    for (size_t i = 0, j = 0; i < n; i += 2, j++) {
        even[j] = x[i];
        odd[j] = x[i + 1];
    }

    fft(even);
    fft(odd);

    for (size_t i = 0; i < k; i++) {
        double ur = 2 * M_PI * (double)i / (double)n;
       std::complex<double> w = std::complex<double>(cos(ur), -sin(ur)) * odd[i];
        x[i] = even[i] + w;
        x[i + k] = even[i] - w;
    }
}

extern "C" JNIEXPORT jfloatArray JNICALL
Java_ir_behzadsalehi_aegisbiomesh_nativebridge_NativeDSP_processTremorFFT(
        JNIEnv *env, jobject thiz, jfloatArray sensor_data) {
    
    jsize len = env->GetArrayLength(sensor_data);
    jfloat* data = env->GetFloatArrayElements(sensor_data, nullptr);

    std::vector<std::complex<double>> buffer(256);
    for(int i=0; i<256; i++) {
        buffer[i] = std::complex<double>(data[i % len], 0.0);
    }

    fft(buffer);

    // Find peak in 8-12Hz range (Sample rate 50Hz -> 8Hz=bin 40, 12Hz=bin 60 approx)
    double max_power = 0.0;
    for(int i = 40; i < 60; i++) {
        double p = std::abs(buffer[i]);
        if (p > max_power) max_power = p;
    }

    env->ReleaseFloatArrayElements(sensor_data, data, JNI_ABORT);

    jfloatArray result = env->NewFloatArray(1);
    jfloat ret_val = (jfloat)(max_power / 256.0);
    env->SetFloatArrayRegion(result, 0, 1, &ret_val);
    return result;
}

// Markov Chain Logic for Quantum Risk Calculation
extern "C" JNIEXPORT jdouble JNICALL
Java_ir_behzadsalehi_aegisbiomesh_nativebridge_NativeDSP_markovRisk(
        JNIEnv *env, jobject thiz, jdouble current_state, jdouble vibration_intensity) {
    
    double p_transition = vibration_intensity * 0.1; 
    if (p_transition > 0.9) p_transition = 0.9;

    double p_next = (current_state * 0.5) + (1.0 - current_state) * p_transition;
    return p_next;
}
