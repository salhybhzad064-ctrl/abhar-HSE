package ir.behzadsalehi.aegisbiomesh.ui.screens.sensorlive

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

@Composable
fun SensorLiveScreen() {
    // Waveform for Tremor (FFT) and Acoustic Sonar
    Canvas(modifier = Modifier.fillMaxSize()) {
        val path = Path()
        path.moveTo(0f, size.height / 2)
        // Simulate sine wave for demo
        for (i in 0 until size.width.toInt() step 10) {
            val y = size.height / 2 + kotlin.math.sin(i * 0.05f).toFloat() * (size.height / 4)
            path.lineTo(i.toFloat(), y)
        }
        drawPath(path, color = Color.Cyan, alpha = 0.8f)
    }
}
