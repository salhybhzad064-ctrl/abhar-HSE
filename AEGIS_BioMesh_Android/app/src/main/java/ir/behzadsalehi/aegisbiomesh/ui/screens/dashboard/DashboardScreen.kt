package ir.behzadsalehi.aegisbiomesh.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DashboardScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Quantum Risk Score Ring
        Card(
            modifier = Modifier.fillMaxWidth().height(120.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("Quantum Risk: 12%", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }

        // NPU Latency & BLE Mesh
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(16.dp)) {
                    Text("NPU Latency", fontWeight = FontWeight.Bold)
                    Text("4.2ms")
                }
            }
            Card(modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(16.dp)) {
                    Text("BLE Mesh", fontWeight = FontWeight.Bold)
                    Text("CONNECTED (3 Nodes)", color = Color.Green)
                }
            }
        }

        // Glove-friendly buttons (Large touch targets)
        Button(
            onClick = { /* SOS Action */ },
            modifier = Modifier.fillMaxWidth().height(80.dp),
            shape = RoundedCornerShape(40.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
        ) {
            Text("TRIGGER CRISIS MODE", fontSize = 20.sp, fontWeight = FontWeight.Black)
        }
    }
}
