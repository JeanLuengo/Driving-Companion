package com.example.drivingcompanion

import java.util.Locale

data class InstrumentReading(
    val label: String,
    val value: Double?,
    val displayValue: String?,
    val status: String,
    val unit: String
)

data class PerformanceState(
    val speed: InstrumentReading,
    val rpm: InstrumentReading,
    val boost: InstrumentReading,
    val oil: InstrumentReading,
    val coolant: InstrumentReading,
    val battery: InstrumentReading,
    val fuel: InstrumentReading,
    val ambient: InstrumentReading
) {
    companion object {
        private val locale = Locale.forLanguageTag("pt-BR")

        fun fromTelemetry(
            snapshot: TelemetrySnapshot,
            nowElapsedRealtimeMs: Long,
            maximumAgeMs: Long
        ): PerformanceState = PerformanceState(
            speed = instrument(snapshot, VehicleSignal.SPEED_KMH, "VELOCIDADE", 0, nowElapsedRealtimeMs, maximumAgeMs),
            rpm = instrument(snapshot, VehicleSignal.RPM, "RPM", 0, nowElapsedRealtimeMs, maximumAgeMs),
            boost = instrument(snapshot, VehicleSignal.BOOST_BAR, "BOOST", 2, nowElapsedRealtimeMs, maximumAgeMs),
            oil = instrument(snapshot, VehicleSignal.OIL_TEMPERATURE_C, "ÓLEO", 0, nowElapsedRealtimeMs, maximumAgeMs),
            coolant = instrument(snapshot, VehicleSignal.COOLANT_TEMPERATURE_C, "ÁGUA", 0, nowElapsedRealtimeMs, maximumAgeMs),
            battery = instrument(snapshot, VehicleSignal.BATTERY_VOLTAGE_V, "BATERIA", 1, nowElapsedRealtimeMs, maximumAgeMs),
            fuel = instrument(snapshot, VehicleSignal.FUEL_LEVEL_PERCENT, "COMBUSTÍVEL", 0, nowElapsedRealtimeMs, maximumAgeMs),
            ambient = instrument(snapshot, VehicleSignal.AMBIENT_TEMPERATURE_C, "AMBIENTE", 1, nowElapsedRealtimeMs, maximumAgeMs)
        )

        fun preview(): PerformanceState = PerformanceState(
            speed = demo("VELOCIDADE", 0.0, "km/h"),
            rpm = demo("RPM", 0.0, "rpm"),
            boost = demo("PRESSÃO", 0.42, "bar", 2),
            oil = demo("ÓLEO", 90.0, "°C"),
            coolant = demo("ÁGUA", 88.0, "°C"),
            battery = demo("BATERIA", 13.8, "V", 1),
            fuel = demo("COMBUSTÍVEL", 72.0, "%"),
            ambient = demo("AMBIENTE", 24.0, "°C", 1)
        )

        private fun demo(label: String, value: Double, unit: String, decimals: Int = 0) = InstrumentReading(
            label, value, format(value, unit, decimals), "Simulado", unit
        )

        private fun instrument(
            snapshot: TelemetrySnapshot,
            signal: VehicleSignal,
            label: String,
            decimals: Int,
            now: Long,
            maximumAge: Long
        ): InstrumentReading = when (val reading = snapshot.reading(signal, now, maximumAge)) {
            is QualifiedReading.Measured -> InstrumentReading(
                label,
                reading.value,
                format(reading.value, signal.unit, decimals),
                when (reading.source) {
                    TelemetrySource.DEMO -> "Simulado"
                    TelemetrySource.SIMULATOR -> "Simulador OBD"
                    TelemetrySource.SIMULATOR_DERIVED -> "Calculado via simulador"
                    TelemetrySource.OBD_DERIVED -> "Calculado via OBD"
                    TelemetrySource.OBD -> if (signal == VehicleSignal.BATTERY_VOLTAGE_V) "Tensão ECU via OBD" else "Via OBD"
                },
                signal.unit
            )
            is QualifiedReading.Stale -> InstrumentReading(label, null, null, "Leitura antiga", signal.unit)
            is QualifiedReading.Unavailable -> InstrumentReading(
                label, null, null, unavailableReason(reading.reason), signal.unit
            )
        }

        private fun unavailableReason(reason: ReadingUnavailableReason): String = when (reason) {
            ReadingUnavailableReason.NO_SAMPLE -> "Sem leitura"
            ReadingUnavailableReason.UNSUPPORTED -> "Não suportado"
            ReadingUnavailableReason.PERMISSION_DENIED -> "Permissão necessária"
            ReadingUnavailableReason.DISCONNECTED -> "OBD desconectado"
            ReadingUnavailableReason.INVALID -> "Leitura inválida"
            ReadingUnavailableReason.ERROR -> "Erro de leitura"
        }

        private fun format(value: Double, unit: String, decimals: Int): String =
            String.format(locale, "%.${decimals}f %s", value, unit)
    }
}
