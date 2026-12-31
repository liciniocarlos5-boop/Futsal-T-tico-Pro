package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.UUID

enum class BluetoothBridgeMode {
    IDLE,
    LISTENING_PHONE,
    CONNECTING_TABLET,
    CONNECTED_TABLET,
    CONNECTED_PHONE
}

data class PairedDeviceInfo(
    val name: String,
    val address: String
)

data class IncomingDialRequest(
    val number: String,
    val label: String
)

data class BluetoothBridgeState(
    val mode: BluetoothBridgeMode = BluetoothBridgeMode.IDLE,
    val bluetoothSupported: Boolean = true,
    val bluetoothEnabled: Boolean = false,
    val hasConnectPermission: Boolean = false,
    val pairedDevices: List<PairedDeviceInfo> = emptyList(),
    val connectedDeviceName: String? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null
) {
    val isConnectedAsTablet: Boolean
        get() = mode == BluetoothBridgeMode.CONNECTED_TABLET

    val isListeningOrConnectedAsPhone: Boolean
        get() = mode == BluetoothBridgeMode.LISTENING_PHONE || mode == BluetoothBridgeMode.CONNECTED_PHONE
}

/**
 * Lightweight Bluetooth Classic RFCOMM bridge between two devices running Futsal Tático Pro
 * (Tablet without SIM -> Phone with SIM) using already-paired devices only (no scan/location needed).
 */
class BluetoothDialBridge(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val bluetoothAdapter: BluetoothAdapter?
        get() = appContext.getSystemService(BluetoothManager::class.java)?.adapter

    private val _state = MutableStateFlow(BluetoothBridgeState())
    val state: StateFlow<BluetoothBridgeState> = _state.asStateFlow()

    private val _incomingDialRequests = MutableSharedFlow<IncomingDialRequest>(extraBufferCapacity = 8)
    val incomingDialRequests: SharedFlow<IncomingDialRequest> = _incomingDialRequests.asSharedFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private var connectionJob: Job? = null
    @Volatile private var activeSocket: BluetoothSocket? = null
    @Volatile private var serverSocket: BluetoothServerSocket? = null
    @Volatile private var writer: BufferedWriter? = null

    init {
        refreshEnvironment()
    }

    fun hasConnectPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshEnvironment() {
        val adapter = bluetoothAdapter
        if (adapter == null) {
            _state.update {
                it.copy(
                    bluetoothSupported = false,
                    bluetoothEnabled = false,
                    hasConnectPermission = false,
                    pairedDevices = emptyList(),
                    errorMessage = "Este dispositivo não tem Bluetooth disponível."
                )
            }
            return
        }

        val permitted = hasConnectPermission()
        val enabled = try {
            adapter.isEnabled
        } catch (_: SecurityException) {
            false
        }
        val bonded = if (permitted && enabled) {
            try {
                adapter.bondedDevices.orEmpty()
                    .map { device ->
                        PairedDeviceInfo(
                            name = device.name?.takeIf { it.isNotBlank() } ?: device.address,
                            address = device.address
                        )
                    }
                    .sortedBy { it.name.lowercase() }
            } catch (_: SecurityException) {
                emptyList()
            }
        } else {
            emptyList()
        }

        _state.update {
            it.copy(
                bluetoothSupported = true,
                bluetoothEnabled = enabled,
                hasConnectPermission = permitted,
                pairedDevices = bonded
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun startListeningAsPhone() {
        refreshEnvironment()
        val adapter = bluetoothAdapter ?: return
        if (!hasConnectPermission()) {
            _state.update { it.copy(errorMessage = "Permissão Bluetooth necessária.") }
            return
        }
        if (!adapter.isEnabled) {
            _state.update { it.copy(errorMessage = "Ativa o Bluetooth primeiro.") }
            return
        }

        stopInternal()
        _state.update {
            it.copy(
                mode = BluetoothBridgeMode.LISTENING_PHONE,
                connectedDeviceName = null,
                statusMessage = "A aguardar ligação do tablet…",
                errorMessage = null
            )
        }

        connectionJob = scope.launch {
            try {
                val server = adapter.listenUsingRfcommWithServiceRecord(SERVICE_NAME, APP_UUID)
                serverSocket = server
                val socket = server.accept() // blocks until tablet connects or server closed
                closeQuietly(server)
                serverSocket = null

                activeSocket = socket
                val remoteName = try {
                    socket.remoteDevice?.name?.takeIf { it.isNotBlank() } ?: "Tablet"
                } catch (_: SecurityException) {
                    "Tablet"
                }
                _state.update {
                    it.copy(
                        mode = BluetoothBridgeMode.CONNECTED_PHONE,
                        connectedDeviceName = remoteName,
                        statusMessage = "Ligado ao tablet ($remoteName).",
                        errorMessage = null
                    )
                }
                _events.tryEmit("Bluetooth ligado a $remoteName (pronto a receber chamadas).")
                readLoop(socket, isPhoneSide = true)
            } catch (e: IOException) {
                if (_state.value.mode != BluetoothBridgeMode.IDLE) {
                    _state.update {
                        it.copy(
                            mode = BluetoothBridgeMode.IDLE,
                            connectedDeviceName = null,
                            statusMessage = null,
                            errorMessage = "Ligação Bluetooth terminada."
                        )
                    }
                }
            } catch (_: SecurityException) {
                _state.update {
                    it.copy(
                        mode = BluetoothBridgeMode.IDLE,
                        connectedDeviceName = null,
                        statusMessage = null,
                        errorMessage = "Permissão Bluetooth recusada."
                    )
                }
            } finally {
                closeResources()
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToPhoneAsTablet(deviceAddress: String, deviceName: String) {
        refreshEnvironment()
        val adapter = bluetoothAdapter ?: return
        if (!hasConnectPermission()) {
            _state.update { it.copy(errorMessage = "Permissão Bluetooth necessária.") }
            return
        }
        if (!adapter.isEnabled) {
            _state.update { it.copy(errorMessage = "Ativa o Bluetooth primeiro.") }
            return
        }

        stopInternal()
        _state.update {
            it.copy(
                mode = BluetoothBridgeMode.CONNECTING_TABLET,
                connectedDeviceName = deviceName,
                statusMessage = "A ligar a $deviceName…",
                errorMessage = null
            )
        }

        connectionJob = scope.launch {
            try {
                val device = adapter.getRemoteDevice(deviceAddress)
                val socket = device.createRfcommSocketToServiceRecord(APP_UUID)
                activeSocket = socket
                socket.connect()

                writer = BufferedWriter(OutputStreamWriter(socket.outputStream, Charsets.UTF_8))
                _state.update {
                    it.copy(
                        mode = BluetoothBridgeMode.CONNECTED_TABLET,
                        connectedDeviceName = deviceName,
                        statusMessage = "Ligado ao telemóvel ($deviceName).",
                        errorMessage = null
                    )
                }
                _events.tryEmit("Tablet ligado a $deviceName.")
                readLoop(socket, isPhoneSide = false)
            } catch (_: IOException) {
                _state.update {
                    it.copy(
                        mode = BluetoothBridgeMode.IDLE,
                        connectedDeviceName = null,
                        statusMessage = null,
                        errorMessage = "Não foi possível ligar. Abre a app no telemóvel e ativa 'Aguardar tablet'."
                    )
                }
            } catch (_: SecurityException) {
                _state.update {
                    it.copy(
                        mode = BluetoothBridgeMode.IDLE,
                        connectedDeviceName = null,
                        statusMessage = null,
                        errorMessage = "Permissão Bluetooth recusada."
                    )
                }
            } finally {
                closeResources()
                if (_state.value.mode == BluetoothBridgeMode.CONNECTING_TABLET ||
                    _state.value.mode == BluetoothBridgeMode.CONNECTED_TABLET
                ) {
                    _state.update {
                        it.copy(
                            mode = BluetoothBridgeMode.IDLE,
                            connectedDeviceName = null,
                            statusMessage = null
                        )
                    }
                }
            }
        }
    }

    suspend fun sendDialRequest(number: String, label: String): Boolean {
        val payload = encodeDialPayload(number, label) ?: return false
        val out = writer ?: return false
        return withContext(Dispatchers.IO) {
            try {
                out.write(payload)
                out.newLine()
                out.flush()
                true
            } catch (_: IOException) {
                _state.update {
                    it.copy(
                        mode = BluetoothBridgeMode.IDLE,
                        connectedDeviceName = null,
                        statusMessage = null,
                        errorMessage = "Ligação Bluetooth perdida."
                    )
                }
                false
            }
        }
    }

    fun disconnect() {
        stopInternal()
        _state.update {
            it.copy(
                mode = BluetoothBridgeMode.IDLE,
                connectedDeviceName = null,
                statusMessage = null,
                errorMessage = null
            )
        }
    }

    fun release() {
        stopInternal()
        scope.cancel()
    }

    private suspend fun readLoop(socket: BluetoothSocket, isPhoneSide: Boolean) {
        val reader = BufferedReader(InputStreamReader(socket.inputStream, Charsets.UTF_8))
        if (isPhoneSide) {
            writer = BufferedWriter(OutputStreamWriter(socket.outputStream, Charsets.UTF_8))
        }
        while (true) {
            val line = reader.readLine() ?: break
            if (isPhoneSide) {
                val request = parseDialPayload(line) ?: continue
                _incomingDialRequests.tryEmit(request)
                try {
                    writer?.write("$ACK_PREFIX${request.number}")
                    writer?.newLine()
                    writer?.flush()
                } catch (_: IOException) {
                    // Best-effort ack
                }
            } else if (line.startsWith(ACK_PREFIX)) {
                val ackNum = line.removePrefix(ACK_PREFIX).trim()
                if (ackNum.isNotEmpty()) {
                    _events.tryEmit("Número $ackNum aberto no telemóvel.")
                }
            }
        }
    }

    private fun stopInternal() {
        connectionJob?.cancel()
        connectionJob = null
        closeResources()
    }

    private fun closeResources() {
        try {
            writer?.close()
        } catch (_: Exception) {
        }
        writer = null
        closeQuietly(activeSocket)
        activeSocket = null
        closeQuietly(serverSocket)
        serverSocket = null
    }

    private fun closeQuietly(closeable: java.io.Closeable?) {
        try {
            closeable?.close()
        } catch (_: Exception) {
        }
    }

    companion object {
        private const val SERVICE_NAME = "FutsalTaticoDial"
        private val APP_UUID: UUID = UUID.fromString("7b8f5c20-6f3e-4e92-9f4b-3b4d1e2f9a10")
        private const val DIAL_PREFIX = "DIAL:"
        private const val ACK_PREFIX = "ACK:"

        fun encodeDialPayload(rawNumber: String, rawLabel: String): String? {
            val cleanNumber = QrCodeGenerator.sanitizePhoneNumber(rawNumber)
            if (cleanNumber.isEmpty()) return null
            val safeLabel = rawLabel.replace("|", " ").replace("\n", " ").trim().take(40)
            return "$DIAL_PREFIX$cleanNumber|$safeLabel"
        }

        fun parseDialPayload(line: String): IncomingDialRequest? {
            val trimmed = line.trim()
            if (!trimmed.startsWith(DIAL_PREFIX)) return null
            val body = trimmed.removePrefix(DIAL_PREFIX)
            val separatorIdx = body.indexOf('|')
            val rawNumber = if (separatorIdx >= 0) body.substring(0, separatorIdx) else body
            val label = if (separatorIdx >= 0) body.substring(separatorIdx + 1).trim() else ""
            val cleanNumber = QrCodeGenerator.sanitizePhoneNumber(rawNumber)
            if (cleanNumber.isEmpty()) return null
            return IncomingDialRequest(number = cleanNumber, label = label)
        }
    }
}
