package com.example.drivingcompanion

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Opt-in check of the exact debug transport used by the app, not the production Bluetooth path. */
class LocalObdSimulatorGatewayIntegrationTest {
    @Test(timeout = 90_000)
    fun `debug loopback gateway reads the upstream car scenario`() = runBlocking {
        assumeTrue("Start the emulator on port 35000 and set ELM327_EMULATOR_PORT=35000",
            System.getenv("ELM327_EMULATOR_PORT") == "35000")
        val result = LocalObdSimulatorGateway.connect()
        assertTrue(result is ObdConnectResult.Connected)
        val connected = result as ObdConnectResult.Connected
        try {
            assertTrue(connected.identity.reportedVersion.startsWith("ELM327"))
            val sampler = ObdTelemetrySampler(connected.client, { 1_000L }, { 1_000L }, simulated = true)
            val catalog = sampler.discover()
            assertEquals(PidSupport.SUPPORTED, catalog.support(0x0B))
            assertTrue(sampler.readOnce(catalog).readings[VehicleSignal.MAP_KPA] is QualifiedReading.Measured)
        } finally {
            connected.client.close()
        }
    }
}
