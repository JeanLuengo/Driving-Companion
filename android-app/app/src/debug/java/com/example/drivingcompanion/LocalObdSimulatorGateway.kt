package com.example.drivingcompanion

import java.io.EOFException
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Debug-only loopback path to the upstream ELM327 emulator through `adb reverse tcp:35000 tcp:35000`. */
internal object LocalObdSimulatorGateway {
    private const val PORT = 35000

    suspend fun connect(): ObdConnectResult = withContext(Dispatchers.IO) {
        val socket = Socket()
        var client: Elm327Client? = null
        var handedOff = false
        try {
            socket.connect(InetSocketAddress("127.0.0.1", PORT), 3_000)
            socket.soTimeout = 8_000
            client = Elm327Client(LoopbackObdTransport(socket))
            val identity = client.initialize()
            currentCoroutineContext().ensureActive()
            handedOff = true
            ObdConnectResult.Connected(identity, client)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: IOException) {
            ObdConnectResult.Failed("Simulador local indisponível; verifique o emulador e o adb reverse", ObdFailureCategory.TRANSIENT_TRANSPORT)
        } catch (_: IllegalArgumentException) {
            ObdConnectResult.Failed("Resposta ELM327 inválida do simulador")
        } catch (_: RuntimeException) {
            ObdConnectResult.Failed("Falha ao iniciar o simulador OBD")
        } finally {
            if (!handedOff) runCatching { if (client != null) client.close() else socket.close() }
        }
    }
}

private class LoopbackObdTransport(private val socket: Socket) : ObdCommandTransport {
    private val mutex = Mutex()
    private val closed = AtomicBoolean(false)
    private val validCommand = Regex("[A-Z0-9 ]{1,16}")

    override suspend fun exchange(command: String): String = mutex.withLock {
        withContext(Dispatchers.IO) {
            val normalized = command.trim().uppercase()
            require(validCommand.matches(normalized)) { "Comando ELM327 inválido" }
            if (closed.get()) throw EOFException("Conexão OBD encerrada")
            socket.outputStream.write((normalized + "\r").toByteArray(StandardCharsets.US_ASCII))
            socket.outputStream.flush()
            val answer = StringBuilder()
            while (answer.length < 4_096) {
                val next = socket.inputStream.read()
                if (next < 0) throw EOFException("Simulador encerrou a conexão")
                if (next == '>'.code) return@withContext answer.toString()
                answer.append(next.toChar())
            }
            throw IOException("Resposta OBD excedeu o limite")
        }
    }

    override fun close() {
        if (closed.compareAndSet(false, true)) socket.close()
    }
}
