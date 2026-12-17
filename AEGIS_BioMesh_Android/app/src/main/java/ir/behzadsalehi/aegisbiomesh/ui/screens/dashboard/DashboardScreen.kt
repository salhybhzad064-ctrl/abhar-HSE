package ir.behzadsalehi.aegisbiomesh.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.behzadsalehi.aegisbiomesh.sensor.BioKineticSensorManager

@Composable
fun DashboardScreen(
    onTriggerCrisis: () -> Unit = {}
) {
    val context = LocalContext.current
    val sensorManager = remember { BioKineticSensorManager(context) }

    // راه‌اندازی سنسور واقعی هنگام باز شدن صفحه و آزادسازی آن هنگام خروج
    DisposableEffect(Unit) {
        sensorManager.startListening()
        onDispose {
            sensorManager.stopListening()
        }
    }

    // دریافت مقادیر زنده از سنسور سخت‌افزاری
    val liveRisk by sensorManager.quantumRisk.collectAsState()
    val isFallDetected by sensorManager.isFallDetected.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // نام سیستم و پدیدآورنده
            Text(
                text = "AEGIS-BioMesh",
                color = Color(0xFF38BDF8),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "AHSE-OS Core Engine • Behzad Salehi",
                color = Color(0xFF94A3B8),
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // کارت ریسک کوانتومی متصل به سنسور واقعی
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "QUANTUM RISK (LIVE)",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${liveRisk.toInt()}%",
                        color = if (liveRisk > 50f) Color(0xFFEF4444) else Color(0xFF10B981),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (liveRisk > 50f) "CRITICAL VIBRATION" else "NORMAL DYNAMICS",
                        color = if (liveRisk > 50f) Color(0xFFEF4444) else Color(0xFF10B981),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // هشدار سقوط در صورت رخداد
            if (isFallDetected) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text(
                        text = "MAN-DOWN / FALL DETECTED!",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp),
                        fontSize = 14.sp
                    )
                }
            }

            // کارت وضعیت سیستم و اتصالات
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "DSP NATIVE", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        Text(text = "ACTIVE (FFT)", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "SAMPLING", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        Text(text = "FASTEST", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // دکمه وضعیت بحران
        Button(
            onClick = onTriggerCrisis,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
        ) {
            Text(
                text = "TRIGGER CRISIS MODE",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}
