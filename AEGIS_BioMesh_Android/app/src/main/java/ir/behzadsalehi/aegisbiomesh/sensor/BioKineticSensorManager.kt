package ir.behzadsalehi.aegisbiomesh.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import ir.behzadsalehi.aegisbiomesh.nativebridge.NativeDSP
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.sqrt

class BioKineticSensorManager(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _quantumRisk = MutableStateFlow(12f)
    val quantumRisk: StateFlow<Float> = _quantumRisk

    private val _isFallDetected = MutableStateFlow(false)
    val isFallDetected: StateFlow<Boolean> = _isFallDetected

    private val buffer = FloatArray(256)
    private var bufferIndex = 0

    fun startListening() {
        accelerometer?.let {
                    sensorManager.registerListener(
            this,
            accelerometer,
            SensorManager.SENSOR_DELAY_GAME
        )

        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            val ax = it.values[0]
            val ay = it.values[1]
            val az = it.values[2]
            val magnitude = sqrt((ax * ax + ay * ay + az * az).toDouble()).toFloat()

            // تشخیص سقوط آزاد (Free-Fall)
            if (magnitude < 2.0f) {
                _isFallDetected.value = true
            }

            // پر کردن بافر برای پردازش فرکانسی در کتابخانه نِیتیو C++
            buffer[bufferIndex] = magnitude
            bufferIndex = (bufferIndex + 1) % 256

            if (bufferIndex == 0) {
                // فراخوانی مستقیم بدون پرانتز NativeDSP()
                val spectrum = NativeDSP.processTremorFFT(buffer)
                val peakTremor = spectrum.maxOrNull() ?: 0f

                val calculatedRisk = (peakTremor * 10f + (magnitude - 9.8f).coerceAtLeast(0f) * 5f)
                    .coerceIn(5f, 98f)
                _quantumRisk.value = calculatedRisk
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
