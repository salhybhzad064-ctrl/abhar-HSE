package ir.behzadsalehi.aegisbiomesh.sensor

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.log10

class AcousticLeakSonarManager {

    private val sampleRate = 44100
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)

    private var audioRecord: AudioRecord? = null
    private var recordingJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private val _decibelLevel = MutableStateFlow(0f)
    val decibelLevel: StateFlow<Float> = _decibelLevel

    private val _isLeakDetected = MutableStateFlow(false)
    val isLeakDetected: StateFlow<Boolean> = _isLeakDetected

    @SuppressLint("MissingPermission")
    fun startListening() {
        if (bufferSize <= 0) return

        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize
            )

            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                return
            }

            audioRecord?.startRecording()

            recordingJob = scope.launch {
                val audioBuffer = ShortArray(bufferSize)
                while (isActive) {
                    val readResult = audioRecord?.read(audioBuffer, 0, bufferSize) ?: 0
                    if (readResult > 0) {
                        var sum = 0.0
                        for (i in 0 until readResult) {
                            sum += abs(audioBuffer[i].toDouble())
                        }
                        val average = sum / readResult
                        
                        // محاسبه تقریب دسی‌بل محیط
                        val db = if (average > 0) (20 * log10(average)).toFloat() else 0f
                        _decibelLevel.value = db.coerceIn(0f, 120f)

                        // آستانه تشخیص نشت یا صدای با فرکانس/شدت غیرعادی صنعتی (بالای 75 دسی‌بل)
                        _isLeakDetected.value = db > 75f
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopListening() {
        recordingJob?.cancel()
        recordingJob = null
        try {
            audioRecord?.stop()
            audioRecord?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        audioRecord = null
    }
}
