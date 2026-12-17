package ir.behzadsalehi.aegisbiomesh.ui.screens.microclimate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import ir.behzadsalehi.aegisbiomesh.sensor.BleMeshNetworkManager
import ir.behzadsalehi.aegisbiomesh.sensor.MeshNode

@Composable
fun MicroclimateCfdScreen() {
    val context = LocalContext.current
    val meshManager = remember { BleMeshNetworkManager(context) }

    DisposableEffect(Unit) {
        meshManager.startMeshScanning()
        onDispose {
            meshManager.stopMeshScanning()
        }
    }

    val nodes by meshManager.activeNodes.collectAsState()
    val meshStatus by meshManager.meshStatus.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // سربرگ
        Text(
            text = "MICROCLIMATE & BLE MESH",
            color = Color(0xFF38BDF8),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "AHSE-OS CFD Synapse • Behzad Salehi",
            color = Color(0xFF94A3B8),
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // وضعیت شبکه مش
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "MESH TOPOLOGY", color = Color(0xFF94A3B8), fontSize = 11.sp)
                    Text(text = meshStatus, color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Text(
                    text = "${nodes.size} Nodes Active",
                    color = Color(0xFF38BDF8),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "DISCOVERED INDUSTRIAL NODES",
            color = Color(0xFF94A3B8),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        )

        // لیست گره‌های شبکه مش
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(nodes) { node ->
                MeshNodeCard(node = node)
            }
        }
    }
}

@Composable
fun MeshNodeCard(node: MeshNode) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = node.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "ID: ${node.id} • Role: ${node.role}",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${node.rssi} dBm",
                    color = if (node.rssi > -70) Color(0xFF10B981) else Color(0xFFF59E0B),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = node.status,
                    color = Color(0xFF38BDF8),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
