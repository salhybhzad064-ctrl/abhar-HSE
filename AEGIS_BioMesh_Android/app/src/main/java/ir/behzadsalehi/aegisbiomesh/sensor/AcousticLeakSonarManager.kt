package ir.behzadsalehi.aegisbiomesh.sensor

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import ir.behzadsalehi.aegisbiomesh.nativebridge.NativeDSP
import kotlin.math.ln
import kotlin.math.sin

/**
 * AcousticLeakSonarManager: Handles audio recording for ultrasonic leak detection.
 * Simulated FFT Spectrogram range: 35-48kHz (Ultrasonic)
 */
class AcousticLeakSonarManager(private val context: Context) {

    private val sampleRate = 96000 // 96kHz to capture up to 48kHz (Nyquist)
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    private var thread: Thread? = null

    private var listener: ((Float, FloatArray) -> Unit)? = null

    fun startListening(onDataReceived: (leakProb: Float, spectrum: FloatArray) -> Unit) {
        listener = onDataReceived
        isRecording = true
        thread = Thread {
            val minBufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
            audioRecord = AudioRecord(MediaRecorder.AudioSource.MIC, sampleRate, channelConfig, audioFormat, minBufferSize)
            
            if (audioRecord?.state == AudioRecord.STATE_INITIALIZED) {
                audioRecord?.startRecording()
                val buffer = ShortArray(1024)
                while (isRecording) {
                    val read = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                    if (read > 0) {
                        // Process audio buffer through Native DSP (FFT, Spectrogram)
                        // Simulating FFT output for the sake of the demo structure
                        val mockSpectrum = FloatArray(512) { sin(it * 0.1).toFloat() }
                        listener?.invoke(0.1f, mockSpectrum)
                    }
                }
            }
        }
        thread?.start()
    }

    fun stopListening() {
        isRecording = false
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
        thread?.join()
    }
}
