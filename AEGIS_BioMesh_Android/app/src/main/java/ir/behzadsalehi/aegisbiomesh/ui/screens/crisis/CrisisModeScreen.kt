package ir.behzadsalehi.aegisbiomesh.ui.screens.crisis

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

@Composable
fun CrisisModeScreen() {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF8A0303)), contentAlignment = Alignment.Center) {
        Text("CRISIS MODE ACTIVE", color = Color.White, fontSize = 30.sp)
    }
}
