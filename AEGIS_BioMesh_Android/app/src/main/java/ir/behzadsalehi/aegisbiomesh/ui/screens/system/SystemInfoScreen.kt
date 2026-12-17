package ir.behzadsalehi.aegisbiomesh.ui.screens.system

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun SystemInfoScreen() {
    Column {
        Text("Creator: بهزاد صالحی (Behzad Salehi)")
        Text("Architecture: ARM64-v8a / NPU Optimized")
        Text("Disclaimer: IECEx/ATEX Certified Zone 1 Ready (Hardware dependent)")
    }
}
