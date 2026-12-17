package ir.behzadsalehi.aegisbiomesh.ui.screens.sensorlive

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.behzadsalehi.aegisbiomesh.sensor.AcousticLeakSonarManager
import ir.behzadsalehi.aegisbiomesh.sensor.BioKineticSensorManager

@Composable
fun SensorLiveScreen() {
    val context = LocalContext.current

    // راه‌اندازی هر دو سنسور زنده (حرکتی و آکوستیک)
    val kineticManager = remember { BioKineticSensorManager(context) }
    val acousticManager = remember { AcousticLeakSonarManager() }

    DisposableEffect(Unit) {
        kineticManager.startListening()
        acousticManager.startListening()
        onDispose {
            kineticManager.stopListening()
            acousticManager.stopListening()
        }
    }

    val riskLevel by kineticManager.quantumRisk.collectAsState()
    val isFall by kineticManager.isFallDetected.collectAsState()
    val decibel by acousticManager.decibelLevel.collectAsState()
    val isLeak by acousticManager.isLeakDetected.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // سربرگ
        Text(
            text = "LIVE SENSOR TELEMETRY",
            color = Color(0xFF38BDF8),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Hardware In-Situ Monitoring • Behzad Salehi",
            color = Color(0xFF94A3B8),
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        // کارت 1: سنسور آکوستیک نشت گاز/فشار بالا
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "ACOUSTIC LEAK SONAR (MIC)",
                    color = Color(0xFF38BDF8),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Noise Amplitude:", color = Color(0xFF94A3B8), fontSize = 13.sp)
                    Text(
                        text = "${decibel.toInt()} dB",
                        color = if (decibel > 75f) Color(0xFFEF4444) else Color(0xFF10B981),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = (decibel / 120f).coerceIn(0f, 1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = if (decibel > 75f) Color(0xFFEF4444) else Color(0xFF38BDF8),
                    trackColor = Color(0xFF334155)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isLeak) "STATUS: HIGH PRESSURE LEAK ALERT!" else "STATUS: ACOUSTIC NORMAL",
                    color = if (isLeak) Color(0xFFEF4444) else Color(0xFF10B981),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        // کارت 2: سنسور بیوکینتیک و ضربه/سقوط
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "BIO-KINETIC IMU & VIBRATION",
                    color = Color(0xFF38BDF8),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Kinetic Energy Index:", color = Color(0xFF94A3B8), fontSize = 13.sp)
                    Text(
                        text = "${riskLevel.toInt()} / 100",
                        color = if (riskLevel > 50f) Color(0xFFEF4444) else Color(0xFF10B981),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isFall) "MAN-DOWN STATE: FALL DETECTED" else "MAN-DOWN STATE: STABLE",
                    color = if (isFall) Color(0xFFEF4444) else Color(0xFF10B981),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        // کارت 3: وضعیت تجمیع داده‌ها در لبه (Edge Synapse)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "EDGE COMPUTING ENGINE",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• C++ NDK Fast Fourier Transform (FFT) Active\n• Real-Time Audio PCM Stream: 44.1 kHz 16-Bit\n• Zero Cloud Latency Guarantee",
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
