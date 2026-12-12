package com.example.drivingcompanion

import android.content.Context
import android.os.SystemClock
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

data class ObdConnectionUiState(
    val devices: List<PairedObdCandidate> = emptyList(),
    val status: ConnectionStatus = ConnectionStatus.UNAVAILABLE,
    val message: String = "Nenhum adaptador selecionado",
    val simulated: Boolean = false
)

/** Process-scoped; long-running hardware work is authorized by ObdForegroundService. */
class AndroidObdConnectionController(context: Context, private val scope: CoroutineScope) {
    private val gateway = AndroidClassicObdGateway(context)
    private val mutableState = MutableStateFlow(ObdConnectionUiState())
    val state: StateFlow<ObdConnectionUiState> = mutableState.asStateFlow()
    private val mutableTelemetry = MutableStateFlow(TelemetrySnapshot())
    val telemetry: StateFlow<TelemetrySnapshot> = mutableTelemetry.asStateFlow()
    private val diagnosticScanner = ObdDiagnosticScanner(scope, SystemClock::elapsedRealtime, System::currentTimeMillis)
    val diagnostics: StateFlow<ObdDiagnosticsUiState> = diagnosticScanner.state
    private var connection: Elm327Client? = null
    private var connectJob: Job? = null
    private var simulatorConnection = false

    fun refreshPairedDevices() {
        if (simulatorConnection) return
        val result = gateway.pairedDevices()
        if (result == PairedDevicesResult.PermissionRequired || result == PairedDevicesResult.BluetoothDisabled ||
            result == PairedDevicesResult.BluetoothUnavailable) {
            disconnect()
            if (result == PairedDevicesResult.PermissionRequired)
                mutableTelemetry.value = unavailableTelemetry(ReadingUnavailableReason.PERMISSION_DENIED)
        }
        val previous = mutableState.value
        mutableState.value = when (result) {
            is PairedDevicesResult.Available -> previous.copy(
                devices = result.devices,
                status = if (previous.status == ConnectionStatus.ACTIVE || previous.status == ConnectionStatus.CONNECTING)
                    previous.status else ConnectionStatus.READY,
                message = when {
                    previous.status == ConnectionStatus.ACTIVE || previous.status == ConnectionStatus.CONNECTING -> previous.message
                    result.devices.isEmpty() -> "Pareie um adaptador OBD nas configurações do Android"
                    else -> "${result.devices.size} dispositivos pareados; selecione o adaptador OBD"
                }
            )
            PairedDevicesResult.PermissionRequired -> ObdConnectionUiState(status = ConnectionStatus.PERMISSION_REQUIRED, message = "Permissão Bluetooth necessária")
            PairedDevicesResult.BluetoothUnavailable -> ObdConnectionUiState(message = "Bluetooth indisponível")
            PairedDevicesResult.BluetoothDisabled -> ObdConnectionUiState(status = ConnectionStatus.LIMITED, message = "Ative o Bluetooth")
        }
    }

    fun connect(candidateId: String) {
        if (mutableState.value.status == ConnectionStatus.CONNECTING) return
        if (mutableState.value.devices.none { it.id == candidateId }) {
            reportStartFailure("Dispositivo selecionado não está mais pareado")
            return
        }
        startConnection("Conectando ao adaptador…", simulated = false) { gateway.connect(candidateId) }
    }

    /** Only the debug UI supplies a loopback connector; the release build has no network implementation. */
    fun connectSimulator(connector: suspend () -> ObdConnectResult) {
        if (mutableState.value.status == ConnectionStatus.CONNECTING) return
        startConnection("Conectando ao simulador local…", simulated = true, connector)
    }

    fun disconnectSimulatorIfActive() {
        if (simulatorConnection) disconnect()
    }

    fun scanDiagnostics() {
        val client = connection ?: return
        if (mutableState.value.status != ConnectionStatus.ACTIVE) return
        diagnosticScanner.scan(client, simulatorConnection)
    }

    private fun startConnection(
        message: String,
        simulated: Boolean,
        connector: suspend () -> ObdConnectResult
    ) {
        disconnect()
        simulatorConnection = simulated
        mutableState.value = mutableState.value.copy(status = ConnectionStatus.CONNECTING, message = message, simulated = simulated)
        val job = scope.launch(start = CoroutineStart.LAZY) {
            val ownJob = coroutineContext[Job]
            try {
                ObdConnectionLoop().run(connector, { client -> pollTelemetry(client, ownJob, simulated) }) { event ->
                    // A cancelled/replaced job cannot overwrite a new user-selected connection.
                    if (connectJob === ownJob && ownJob?.isActive == true) when (event) {
                        is ObdConnectionEvent.Connecting -> mutableState.value = mutableState.value.copy(
                            status = ConnectionStatus.CONNECTING,
                            message = if (event.attempt == 1) message else "Reconectando OBD · tentativa ${event.attempt}/5"
                        )
                        is ObdConnectionEvent.Connected -> {
                            connection = event.result.client
                            mutableTelemetry.value = TelemetrySnapshot()
                            mutableState.value = mutableState.value.copy(
                                status = ConnectionStatus.ACTIVE,
                                message = "${if (simulated) "Simulador" else "Adaptador"} respondeu: ${event.result.identity.reportedVersion.take(48)}"
                            )
                        }
                        is ObdConnectionEvent.Released -> {
                            if (connection === event.client) connection = null
                            diagnosticScanner.clear()
                        }
                        is ObdConnectionEvent.Retrying -> {
                            mutableTelemetry.value = disconnectedTelemetry()
                            mutableState.value = mutableState.value.copy(
                                status = ConnectionStatus.CONNECTING,
                                message = "Transporte interrompido · tentativa ${event.nextAttempt}/5 em ${event.delayMillis} ms"
                            )
                        }
                        is ObdConnectionEvent.Stopped -> finishFailure(event.failure)
                    }
                }
            } finally {
                if (connectJob === ownJob) connectJob = null
            }
        }
        connectJob = job
        job.start()
    }

    fun disconnect() {
        diagnosticScanner.clear()
        connectJob?.cancel()
        connectJob = null
        runCatching { connection?.close() }
        connection = null
        simulatorConnection = false
        mutableTelemetry.value = disconnectedTelemetry()
        val previous = mutableState.value
        mutableState.value = previous.copy(
            status = if (previous.devices.isEmpty()) ConnectionStatus.UNAVAILABLE else ConnectionStatus.READY,
            message = "Desconectado",
            simulated = false
        )
    }

    fun reportStartFailure(message: String) {
        disconnect()
        mutableState.value = mutableState.value.copy(status = ConnectionStatus.FAILED, message = message)
    }

    private fun fail(status: ConnectionStatus, message: String) {
        diagnosticScanner.clear()
        simulatorConnection = false
        mutableState.value = mutableState.value.copy(status = status, message = message, simulated = false)
        if (status == ConnectionStatus.PERMISSION_REQUIRED) {
            mutableTelemetry.value = unavailableTelemetry(ReadingUnavailableReason.PERMISSION_DENIED)
        }
    }

    private fun finishFailure(result: ObdConnectResult) {
        mutableTelemetry.value = disconnectedTelemetry()
        when (result) {
            ObdConnectResult.PermissionRequired -> fail(ConnectionStatus.PERMISSION_REQUIRED, "Permissão Bluetooth necessária")
            ObdConnectResult.BluetoothUnavailable -> fail(ConnectionStatus.UNAVAILABLE, "Bluetooth indisponível")
            ObdConnectResult.BluetoothDisabled -> fail(ConnectionStatus.LIMITED, "Ative o Bluetooth")
            ObdConnectResult.DeviceNotPaired -> fail(ConnectionStatus.FAILED, "Dispositivo não está mais pareado")
            ObdConnectResult.UnsupportedTransport -> fail(ConnectionStatus.FAILED, "Dispositivo não oferece Bluetooth Classic")
            is ObdConnectResult.Failed -> fail(ConnectionStatus.FAILED, "${result.reason.take(160)}. Conecte novamente para tentar.")
            is ObdConnectResult.Connected -> error("Unexpected successful terminal result")
        }
    }

    private suspend fun pollTelemetry(client: Elm327Client, ownJob: Job?, simulated: Boolean) {
        val sampler = ObdTelemetrySampler(client, SystemClock::elapsedRealtime, System::currentTimeMillis, simulated)
        val schedule = ObdPollingSchedule()
        var catalog = sampler.discover()
        while (currentCoroutineContext().isActive) {
            if (catalog.pages.isEmpty()) {
                if (connectJob === ownJob) mutableState.value = mutableState.value.copy(
                    message = "Adaptador conectado; ECU sem resposta. Verifique a ignição."
                )
                delay(2_500)
                catalog = sampler.discover()
                continue
            }
            val snapshot = sampler.readScheduled(catalog, schedule)
            if (connectJob === ownJob && currentCoroutineContext().isActive) {
                mutableTelemetry.value = snapshot
                mutableState.value = mutableState.value.copy(message = "OBD conectado; leituras em atualização")
            }
            // Adaptive intervals remain provisional until adapter/vehicle timing is approved.
            delay(schedule.millisecondsUntilNext(catalog, SystemClock.elapsedRealtime()).coerceAtLeast(1))
        }
    }

    private fun disconnectedTelemetry() = unavailableTelemetry(ReadingUnavailableReason.DISCONNECTED)

    private fun unavailableTelemetry(reason: ReadingUnavailableReason) = TelemetrySnapshot(
        VehicleSignal.entries.associateWith { QualifiedReading.Unavailable(it, reason) }
    )
}
