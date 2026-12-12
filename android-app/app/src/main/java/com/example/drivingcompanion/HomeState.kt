package com.example.drivingcompanion

import java.util.Locale

sealed interface Capability<out T> {
    data class Available<T>(val value: T) : Capability<T>
    data class Limited(val reason: String) : Capability<Nothing>
    data object Unavailable : Capability<Nothing>
}

data class MediaState(val title: String?, val artist: String?, val canControl: Boolean = false)
data class GaugeState(val label: String, val displayValue: String?, val status: String)
data class HomeState(
    val intent: Capability<Float>, val spectrum: Capability<List<Float>>,
    val media: MediaState, val gauges: List<GaugeState>
) {
    companion object {
        fun initial(demoMode: Boolean): HomeState = if (demoMode) preview() else unavailable()

        fun unavailable() = fromTelemetry(
            snapshot = TelemetrySnapshot(), nowElapsedRealtimeMs = 0L, maximumAgeMs = 0L,
            intent = Capability.Unavailable, spectrum = Capability.Unavailable,
            media = MediaState(null, null)
        )

        fun preview() = fromTelemetry(
            snapshot = TelemetrySnapshot(
                mapOf(
                    VehicleSignal.BOOST_BAR to demoReading(VehicleSignal.BOOST_BAR, 0.42),
                    VehicleSignal.OIL_TEMPERATURE_C to demoReading(VehicleSignal.OIL_TEMPERATURE_C, 90.0),
                    VehicleSignal.BATTERY_VOLTAGE_V to demoReading(VehicleSignal.BATTERY_VOLTAGE_V, 13.8)
                )
            ),
            nowElapsedRealtimeMs = 0L,
            maximumAgeMs = 0L,
            intent = Capability.Available(.42f),
            spectrum = Capability.Available(List(24) { i -> .12f + ((i * 37) % 80) / 100f }),
            media = MediaState("Faixa de demonstração", "Player simulado")
        )

        fun fromTelemetry(
            snapshot: TelemetrySnapshot,
            nowElapsedRealtimeMs: Long,
            maximumAgeMs: Long,
            intent: Capability<Float>,
            spectrum: Capability<List<Float>>,
            media: MediaState
        ) = HomeState(
            intent = intent,
            spectrum = spectrum,
            media = media,
            gauges = listOf(
                gauge(snapshot, VehicleSignal.BOOST_BAR, "BOOST", 2, nowElapsedRealtimeMs, maximumAgeMs),
                gauge(snapshot, VehicleSignal.OIL_TEMPERATURE_C, "ÓLEO", 0, nowElapsedRealtimeMs, maximumAgeMs),
                gauge(snapshot, VehicleSignal.BATTERY_VOLTAGE_V, "BATERIA", 1, nowElapsedRealtimeMs, maximumAgeMs)
            )
        )

        private fun demoReading(signal: VehicleSignal, value: Double) = QualifiedReading.Measured(
            signal, value, observedAtElapsedRealtimeMs = 0L, observedAtEpochMs = 0L, source = TelemetrySource.DEMO
        )

        private fun gauge(
            snapshot: TelemetrySnapshot, signal: VehicleSignal, label: String, decimals: Int,
            nowElapsedRealtimeMs: Long, maximumAgeMs: Long
        ): GaugeState = when (val reading = snapshot.reading(signal, nowElapsedRealtimeMs, maximumAgeMs)) {
            is QualifiedReading.Measured -> GaugeState(
                label,
                String.format(Locale.getDefault(), "%.${decimals}f %s", reading.value, signal.unit),
                when (reading.source) {
                    TelemetrySource.DEMO -> "Simulado"
                    TelemetrySource.SIMULATOR -> "Simulador OBD"
                    TelemetrySource.SIMULATOR_DERIVED -> "Calculado via simulador"
                    TelemetrySource.OBD_DERIVED -> "Calculado via OBD"
                    TelemetrySource.OBD -> if (signal == VehicleSignal.BATTERY_VOLTAGE_V) "Tensão ECU via OBD" else "OBD-II"
                }
            )
            is QualifiedReading.Stale -> GaugeState(label, null, "Leitura antiga")
            is QualifiedReading.Unavailable -> GaugeState(label, null, when (reading.reason) {
                ReadingUnavailableReason.NO_SAMPLE -> "Sem leitura"
                ReadingUnavailableReason.UNSUPPORTED -> "Não suportado"
                ReadingUnavailableReason.PERMISSION_DENIED -> "Permissão necessária"
                ReadingUnavailableReason.DISCONNECTED -> "OBD desconectado"
                ReadingUnavailableReason.INVALID -> "Leitura inválida"
                ReadingUnavailableReason.ERROR -> "Erro de leitura"
            })
        }
    }
}
