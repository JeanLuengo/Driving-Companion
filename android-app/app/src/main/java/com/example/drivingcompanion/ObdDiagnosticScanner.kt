package com.example.drivingcompanion

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

data class ObdDiagnosticsUiState(
    val scanning: Boolean = false,
    val report: ObdDiagnosticReport? = null,
    val error: String? = null,
    val simulated: Boolean = false
)

/** Caller confines actions to its owning scope; transport serializes each ELM command. */
class ObdDiagnosticScanner(
    private val scope: CoroutineScope,
    private val elapsedRealtimeMs: () -> Long,
    private val epochMs: () -> Long
) {
    private val mutableState = MutableStateFlow(ObdDiagnosticsUiState())
    val state: StateFlow<ObdDiagnosticsUiState> = mutableState.asStateFlow()
    private var scanJob: Job? = null

    fun scan(client: Elm327Client, simulated: Boolean): Boolean {
        if (scanJob?.isActive == true) return false
        mutableState.value = ObdDiagnosticsUiState(scanning = true, simulated = simulated)
        val job = scope.launch(start = CoroutineStart.LAZY) {
            val ownJob = coroutineContext[Job]
            try {
                val report = withTimeout(30_000) {
                    ObdDiagnosticsReader(client, elapsedRealtimeMs, epochMs).read()
                }
                if (scanJob === ownJob && currentCoroutineContext().isActive) {
                    mutableState.value = ObdDiagnosticsUiState(report = report, simulated = simulated)
                }
            } catch (_: TimeoutCancellationException) {
                if (scanJob === ownJob) publishError("Consulta excedeu o tempo limite; verifique a conexão", simulated)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: SecurityException) {
                if (scanJob === ownJob) publishError("Permissão OBD indisponível", simulated)
            } catch (_: Exception) {
                if (scanJob === ownJob) publishError("Consulta interrompida; verifique a conexão", simulated)
            } finally {
                if (scanJob === ownJob) scanJob = null
            }
        }
        scanJob = job
        job.start()
        return true
    }

    fun clear() {
        scanJob?.cancel()
        scanJob = null
        mutableState.value = ObdDiagnosticsUiState()
    }

    private fun publishError(message: String, simulated: Boolean) {
        mutableState.value = ObdDiagnosticsUiState(error = message, simulated = simulated)
    }
}
