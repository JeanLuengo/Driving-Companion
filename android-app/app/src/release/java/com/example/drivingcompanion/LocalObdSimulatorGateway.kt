package com.example.drivingcompanion

/** Release variant deliberately contains no TCP simulator implementation. */
internal object LocalObdSimulatorGateway {
    suspend fun connect(): ObdConnectResult = ObdConnectResult.Failed("Simulador indisponível na versão de produção")
}
