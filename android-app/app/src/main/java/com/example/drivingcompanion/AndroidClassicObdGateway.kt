package com.example.drivingcompanion

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.EOFException
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class PairedObdCandidate(val id: String, val name: String)

sealed interface PairedDevicesResult {
    data class Available(val devices: List<PairedObdCandidate>) : PairedDevicesResult
    data object PermissionRequired : PairedDevicesResult
    data object BluetoothUnavailable : PairedDevicesResult
    data object BluetoothDisabled : PairedDevicesResult
}

sealed interface ObdConnectResult {
    data class Connected(val identity: Elm327Identity, val client: Elm327Client) : ObdConnectResult
    data object PermissionRequired : ObdConnectResult
    data object BluetoothUnavailable : ObdConnectResult
    data object BluetoothDisabled : ObdConnectResult
    data object DeviceNotPaired : ObdConnectResult
    data object UnsupportedTransport : ObdConnectResult
    data class Failed(
        val reason: String,
        val category: ObdFailureCategory = ObdFailureCategory.PERMANENT_FAILURE
    ) : ObdConnectResult
}

/** Uses a previously paired Classic/dual-mode device; BLE requires a separate adapter implementation. */
class AndroidClassicObdGateway(context: Context) {
    private val appContext = context.applicationContext
    private val serialPortUuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    private fun hasPermission(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        appContext.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

    private fun adapter() = appContext.getSystemService(BluetoothManager::class.java)?.adapter

    @SuppressLint("MissingPermission")
    fun pairedDevices(): PairedDevicesResult {
        if (!hasPermission()) return PairedDevicesResult.PermissionRequired
        val adapter = adapter() ?: return PairedDevicesResult.BluetoothUnavailable
        return try {
            if (!adapter.isEnabled) return PairedDevicesResult.BluetoothDisabled
            PairedDevicesResult.Available(adapter.bondedDevices
                .filter { it.type == BluetoothDevice.DEVICE_TYPE_CLASSIC || it.type == BluetoothDevice.DEVICE_TYPE_DUAL }
                .map { PairedObdCandidate(it.address, it.name ?: "Dispositivo sem nome") }
                .sortedBy { it.name.lowercase() })
        } catch (_: SecurityException) {
            PairedDevicesResult.PermissionRequired
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun connect(candidateId: String): ObdConnectResult {
        if (!hasPermission()) return ObdConnectResult.PermissionRequired
        val adapter = adapter() ?: return ObdConnectResult.BluetoothUnavailable
        val device = try {
            if (!adapter.isEnabled) return ObdConnectResult.BluetoothDisabled
            adapter.bondedDevices.firstOrNull { it.address == candidateId }
        } catch (_: SecurityException) {
            return ObdConnectResult.PermissionRequired
        } ?: return ObdConnectResult.DeviceNotPaired
        if (device.type != BluetoothDevice.DEVICE_TYPE_CLASSIC && device.type != BluetoothDevice.DEVICE_TYPE_DUAL) {
            return ObdConnectResult.UnsupportedTransport
        }

        var socket: BluetoothSocket? = null
        var client: Elm327Client? = null
        var handedOff = false
        try {
            socket = device.createRfcommSocketToServiceRecord(serialPortUuid)
            val activeSocket = socket
            supervisorScope {
                val connecting = async(Dispatchers.IO) { activeSocket.connect() }
                try {
                    withTimeout(15_000) { connecting.await() }
                } catch (error: Throwable) {
                    runCatching { activeSocket.close() }
                    connecting.cancel()
                    throw error
                }
            }
            client = Elm327Client(BluetoothObdCommandTransport(activeSocket))
            val identity = client.initialize()
            handedOff = true
            return ObdConnectResult.Connected(identity, client)
        } catch (_: TimeoutCancellationException) {
            return ObdConnectResult.Failed("Tempo de conexão esgotado", ObdFailureCategory.TRANSIENT_TRANSPORT)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: SecurityException) {
            return ObdConnectResult.PermissionRequired
        } catch (_: IOException) {
            return ObdConnectResult.Failed("Falha de transporte Bluetooth", ObdFailureCategory.TRANSIENT_TRANSPORT)
        } catch (_: IllegalArgumentException) {
            return ObdConnectResult.Failed("Adaptador incompatível com a configuração ELM327")
        } catch (_: RuntimeException) {
            return ObdConnectResult.Failed("Falha ao iniciar o adaptador")
        } finally {
            if (!handedOff) runCatching { if (client != null) client.close() else socket?.close() }
        }
    }
}

private class BluetoothObdCommandTransport(private val socket: BluetoothSocket) : ObdCommandTransport {
    private val mutex = Mutex()
    private val closed = AtomicBoolean(false)
    private val validCommand = Regex("[A-Z0-9 ]{1,16}")

    override suspend fun exchange(command: String): String = mutex.withLock {
        val normalized = command.trim().uppercase()
        require(validCommand.matches(normalized)) { "Comando ELM327 inválido" }
        if (closed.get()) throw EOFException("Conexão OBD encerrada")
        supervisorScope {
            val operation = async(Dispatchers.IO) {
                socket.outputStream.write((normalized + "\r").toByteArray(StandardCharsets.US_ASCII))
                socket.outputStream.flush()
                val answer = StringBuilder()
                while (answer.length < 4096) {
                    val next = socket.inputStream.read()
                    if (next < 0) throw EOFException("Conexão OBD encerrada pelo adaptador")
                    if (next == '>'.code) return@async answer.toString()
                    answer.append(next.toChar())
                }
                throw IOException("Resposta OBD excedeu o limite")
            }
            try {
                withTimeout(8_000) { operation.await() }
            } catch (error: Throwable) {
                close()
                operation.cancel()
                throw error
            }
        }
    }

    override fun close() {
        if (closed.compareAndSet(false, true)) socket.close()
    }
}
