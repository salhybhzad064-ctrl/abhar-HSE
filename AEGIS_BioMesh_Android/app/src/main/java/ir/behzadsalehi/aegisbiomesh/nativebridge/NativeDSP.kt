package ir.behzadsalehi.aegisbiomesh.nativebridge

object NativeDSP {
    init {
        System.loadLibrary("aegis-native-dsp")
    }
    external fun processTremorFFT(data: FloatArray): FloatArray
    external fun markovRisk(currentState: Double, vibrationIntensity: Double): Double
}
