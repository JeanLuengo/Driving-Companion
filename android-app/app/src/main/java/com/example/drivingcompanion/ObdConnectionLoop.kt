package com.example.drivingcompanion

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive

sealed interface ObdConnectionEvent {
    data class Connecting(val attempt: Int) : ObdConnectionEvent
    data class Connected(val result: ObdConnectResult.Connected) : ObdConnectionEvent
    data class Released(val client: Elm327Client) : ObdConnectionEvent
    data class Retrying(val failure: ObdConnectResult, val nextAttempt: Int, val delayMillis: Long) : ObdConnectionEvent
    data class Stopped(val failure: ObdConnectResult) : ObdConnectionEvent
}

/** One user-authorized connection lifetime. The budget includes initial connect and reconnects;
 * successful samples do not reset it. Cancellation never retries or emits a terminal failure. */
class ObdConnectionLoop(
    private val policy: ObdRetryPolicy = ObdRetryPolicy(),
    private val wait: suspend (Long) -> Unit = { delay(it) }
) {
    suspend fun run(
        connect: suspend () -> ObdConnectResult,
        poll: suspend (Elm327Client) -> Unit,
        observe: (ObdConnectionEvent) -> Unit
    ) {
        var attempt = 1
        while (true) {
            currentCoroutineContext().ensureActive()
            observe(ObdConnectionEvent.Connecting(attempt))
            val result = classified { connect() }
            val failure = if (result is ObdConnectResult.Connected) {
                try {
                    currentCoroutineContext().ensureActive()
                    observe(ObdConnectionEvent.Connected(result))
                    classified {
                        poll(result.client)
                        // Polling is expected to run until cancellation or a classified failure.
                        ObdConnectResult.Failed("Atualização OBD encerrada")
                    }
                } finally {
                    runCatching { result.client.close() }
                    observe(ObdConnectionEvent.Released(result.client))
                }
            } else result
            currentCoroutineContext().ensureActive()
            val pause = policy.delayAfterFailure(attempt, category(failure))
            if (pause == null) {
                observe(ObdConnectionEvent.Stopped(failure))
                return
            }
            observe(ObdConnectionEvent.Retrying(failure, attempt + 1, pause))
            wait(pause)
            attempt++
        }
    }

    private suspend fun classified(operation: suspend () -> ObdConnectResult): ObdConnectResult = try {
        operation()
    } catch (_: TimeoutCancellationException) {
        ObdConnectResult.Failed("Tempo de resposta OBD esgotado", ObdFailureCategory.TRANSIENT_TRANSPORT)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: SecurityException) {
        ObdConnectResult.PermissionRequired
    } catch (_: IOException) {
        ObdConnectResult.Failed("Transporte OBD interrompido", ObdFailureCategory.TRANSIENT_TRANSPORT)
    } catch (_: Exception) {
        // Unknown/protocol/programming failures must not become an endless reconnect loop.
        ObdConnectResult.Failed("Não foi possível continuar a conexão OBD")
    }

    private fun category(result: ObdConnectResult): ObdFailureCategory = when (result) {
        is ObdConnectResult.Failed -> result.category
        ObdConnectResult.PermissionRequired -> ObdFailureCategory.PERMISSION_REQUIRED
        ObdConnectResult.BluetoothDisabled -> ObdFailureCategory.BLUETOOTH_DISABLED
        ObdConnectResult.DeviceNotPaired -> ObdFailureCategory.DEVICE_NOT_PAIRED
        ObdConnectResult.BluetoothUnavailable, ObdConnectResult.UnsupportedTransport -> ObdFailureCategory.UNSUPPORTED_TRANSPORT
        is ObdConnectResult.Connected -> error("A successful connection is not a retry failure")
    }
}
