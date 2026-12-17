package ir.behzadsalehi.aegisbiomesh.sensor

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class MeshNode(
    val id: String,
    val name: String,
    val rssi: Int,
    val role: String,
    val status: String
)

class BleMeshNetworkManager(private val context: Context) {

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private val _activeNodes = MutableStateFlow<List<MeshNode>>(emptyList())
    val activeNodes: StateFlow<List<MeshNode>> = _activeNodes

    private val _meshStatus = MutableStateFlow("INITIALIZING")
    val meshStatus: StateFlow<String> = _meshStatus

    private var simulationJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            result?.device?.let { device ->
                val deviceName = device.name ?: "Unknown HSE Node"
                val deviceAddress = device.address
                val rssi = result.rssi

                val currentNodeList = _activeNodes.value.toMutableList()
                val existingIndex = currentNodeList.indexOfFirst { it.id == deviceAddress }

                val updatedNode = MeshNode(
                    id = deviceAddress,
                    name = deviceName,
                    rssi = rssi,
                    role = if (rssi > -65) "Relay Node" else "Edge Node",
                    status = "ONLINE"
                )

                if (existingIndex >= 0) {
                    currentNodeList[existingIndex] = updatedNode
                } else {
                    currentNodeList.add(updatedNode)
                }

                _activeNodes.value = currentNodeList.take(6)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun startMeshScanning() {
        try {
            val scanner = bluetoothAdapter?.bluetoothLeScanner
            if (bluetoothAdapter?.isEnabled == true && scanner != null) {
                _meshStatus.value = "BLE HARDWARE MESH ACTIVE"
                scanner.startScan(scanCallback)
            } else {
                startFallbackSimulation()
            }
        } catch (e: Exception) {
            startFallbackSimulation()
        }
    }

    private fun startFallbackSimulation() {
        _meshStatus.value = "SYNTHETIC MESH SYNERGY"
        simulationJob?.cancel()
        simulationJob = scope.launch {
            val staticNodes = listOf(
                MeshNode("NODE-01", "Zone A Gas Sensor", -58, "Relay Master", "ONLINE"),
                MeshNode("NODE-02", "Personnel Tag #104", -72, "Worker Edge", "ONLINE"),
                MeshNode("NODE-03", "Exhaust Fan Beacon", -64, "Actuator Node", "ONLINE"),
                MeshNode("NODE-04", "BioMesh Gateway 01", -50, "Root Gateway", "ONLINE")
            )
            while (isActive) {
                // شبیه‌سازی نوسان طبیعی سیگنال در محیط صنعتی
                _activeNodes.value = staticNodes.map { node ->
                    node.copy(rssi = node.rssi + (-3..3).random())
                }
                delay(2000)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun stopMeshScanning() {
        simulationJob?.cancel()
        simulationJob = null
        try {
            bluetoothAdapter?.bluetoothLeScanner?.stopScan(scanCallback)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _meshStatus.value = "IDLE"
    }
}
