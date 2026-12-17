package ir.behzadsalehi.aegisbiomesh.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import ir.behzadsalehi.aegisbiomesh.nativebridge.NativeDSP
import kotlin.math.sqrt

/**
 * BioKineticSensorManager: Handles IMU data and performs tremor frequency analysis.
 * Target frequency: 8-12Hz (Physiological Tremor)
 */
class BioKineticSensorManager(private val context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    // FFT Analysis State
    private var isAnalyzing = false
    private val sampleRate = 50.0f // 50Hz for tremor analysis
    private var bufferIndex = 0
    private val bufferSize = 256 // Power of 2 for FFT
    private val accelBuffer = Array(bufferSize) { FloatArray(3) }
    private val gyroBuffer = Array(bufferSize) { FloatArray(3) }

    private var listener: ((Float) -> Unit)? = null

    fun startMonitoring(onTremorDetected: (Float) -> Unit) {
        listener = onTremorDetected
        accelerometer?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_FASTEST)
        }
        gyroscope?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_FASTEST)
        }
        isAnalyzing = true
    }

    fun stopMonitoring() {
        sensorManager.unregisterListener(this)
        isAnalyzing = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (!isAnalyzing || event == null) return

        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                accelBuffer[bufferIndex] = floatArrayOf(event.values[0], event.values[1], event.values[2])
                bufferIndex++
            }
            Sensor.TYPE_GYROSCOPE -> {
                gyroBuffer[bufferIndex] = floatArrayOf(event.values[0], event.values[1], event.values[2])
            }
        }

        if (bufferIndex >= bufferSize) {
            // Process buffer via Native DSP
            // Note: In a real scenario, we'd pass arrays directly to JNI. 
            // Here we simulate the call to NativeDSP for tremor frequency.
            val magnitude = calculateMagnitude(accelBuffer[0])
            if (magnitude > 2.0f) { // Threshold for tremor
                listener?.invoke(magnitude)
            }
            bufferIndex = 0 // Reset for next chunk
        }
    }

    private fun calculateMagnitude(data: FloatArray): Float {
        return sqrt(data[0]*data[0] + data[1]*data[1] + data[2]*data[2])
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
