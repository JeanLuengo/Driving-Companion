package com.example.drivingcompanion

import java.net.InetSocketAddress
import java.net.Socket
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Opt-in loopback test against Ircama/ELM327-emulator, pinned by the test runbook. */
class Elm327EmulatorIntegrationTest {
    @Test(timeout = 30_000)
    fun `owned TCP client loss reconnects with fresh handshake without restarting emulator`() = runBlocking {
        val port = System.getenv("ELM327_EMULATOR_PORT")?.toIntOrNull()
        assumeTrue("Set auxiliary ELM327_EMULATOR_PORT to run reconnect", port != null)
        require(port in 1..65535 && port != 35000) { "Reserve main emulator port for the phone" }
        val sockets = mutableListOf<Socket>()
        val events = mutableListOf<ObdConnectionEvent>()
        val waits = mutableListOf<Long>()
        var samples = 0
        val result = runCatching {
            ObdConnectionLoop(wait = { waits += it }).run(
                connect = {
                    assertTrue(sockets.all { it.isClosed })
                    val socket = Socket().also(sockets::add)
                    var client: Elm327Client? = null
                    try {
                        socket.connect(InetSocketAddress("127.0.0.1", port!!), 3_000)
                        socket.soTimeout = 10_000
                        client = Elm327Client(LoopbackTransport(socket))
                        ObdConnectResult.Connected(client.initialize(), client)
                    } catch (error: Throwable) {
                        if (client != null) client.close() else socket.close()
                        throw error
                    }
                }, poll = { client ->
                    val sampler = ObdTelemetrySampler(client, { 1_000L }, { 1_000L }, simulated = true)
                    val catalog = sampler.discover()
                    val snapshot = sampler.readOnce(catalog)
                    assertTrue(snapshot.readings[VehicleSignal.BOOST_BAR] is QualifiedReading.Measured)
                    samples++
                    if (samples == 1) {
                        // Fault only this test's socket, never the emulator process or phone tunnel.
                        client.close()
                        client.request("010C")
                        error("Closed TCP socket unexpectedly accepted request")
                    }
                    throw CancellationException("Test completed after recovered sample")
                }, observe = events::add
            )
        }
        assertTrue(result.exceptionOrNull() is CancellationException)
        assertEquals(2, samples)
        assertEquals(2, sockets.size)
        assertTrue(sockets.all { it.isClosed })
        assertEquals(listOf(500L), waits) // virtual wait; not measured real adapter backoff timing
        assertEquals(1, events.count { it is ObdConnectionEvent.Retrying })
        assertEquals(2, events.count { it is ObdConnectionEvent.Connected })
        assertFalse(events.any { it is ObdConnectionEvent.Stopped })
    }

    @Test(timeout = 30_000)
    fun `car on demand diagnostics reads MIL and confirmed codes without clearing or reconnecting`() = runBlocking {
        val port = System.getenv("ELM327_EMULATOR_PORT")?.toIntOrNull()
        assumeTrue("Set ELM327_EMULATOR_PORT to run diagnostics", port != null)
        require(port in 1..65535)
        val socket = Socket()
        socket.connect(InetSocketAddress("127.0.0.1", port!!), 3_000)
        socket.soTimeout = 10_000
        val delegate = LoopbackTransport(socket)
        val commands = mutableListOf<String>()
        val client = Elm327Client(object : ObdCommandTransport {
            override suspend fun exchange(command: String): String {
                commands += command
                return delegate.exchange(command)
            }
            override fun close() = delegate.close()
        })
        try {
            client.initialize()
            commands.clear()
            val report = ObdDiagnosticsReader(client, { 123L }, { 456L }).read()
            assertEquals(listOf("0101", "ATDPN", "03"), commands)
            assertEquals(DiagnosticValue.Available(ObdMonitorStatus(false, 0)), report.monitor)
            assertEquals(DiagnosticValue.Available(emptyList<String>()), report.confirmedCodes)
            assertEquals(123L, report.observedAtElapsedRealtimeMs)
            assertEquals(456L, report.observedAtEpochMs)
        } finally { client.close() }
    }

    @Test(timeout = 90_000)
    fun `car scenario completes ELM handshake and samples supported Mode 01 signals`() = runBlocking {
        val port = System.getenv("ELM327_EMULATOR_PORT")?.toIntOrNull()
        assumeTrue("Set ELM327_EMULATOR_PORT to run the local emulator test", port != null)
        require(port in 1..65535)

        val socket = Socket()
        socket.connect(InetSocketAddress("127.0.0.1", port!!), 3_000)
        socket.soTimeout = 10_000
        val client = Elm327Client(LoopbackTransport(socket))
        try {
            val identity = client.initialize()
            assertTrue(identity.reportedVersion.startsWith("ELM327"))

            val sampler = ObdTelemetrySampler(client, { 1_000L }, { 1_000L }, simulated = true)
            val catalog = sampler.discover()
            assertFalse("Mode 01 discovery must receive a PID page", catalog.pages.isEmpty())
            assertEquals(PidSupport.SUPPORTED, catalog.support(0x0B))
            assertEquals(PidSupport.SUPPORTED, catalog.support(0x33))

            val snapshot = sampler.readOnce(catalog)
            val map = snapshot.readings[VehicleSignal.MAP_KPA] as QualifiedReading.Measured
            val ambient = snapshot.readings[VehicleSignal.BAROMETRIC_PRESSURE_KPA] as QualifiedReading.Measured
            val boost = snapshot.readings[VehicleSignal.BOOST_BAR] as QualifiedReading.Measured
            val voltage = snapshot.readings[VehicleSignal.BATTERY_VOLTAGE_V] as QualifiedReading.Measured
            assertTrue(map.value in 20.0..99.0)
            assertEquals(97.0, ambient.value, 0.001)
            assertEquals((map.value - ambient.value) / 100.0, boost.value, 0.001)
            assertTrue(voltage.value in 14.6..14.8)
            assertEquals(TelemetrySource.SIMULATOR_DERIVED, boost.source)
            assertTrue(snapshot.readings[VehicleSignal.OIL_TEMPERATURE_C] is QualifiedReading.Unavailable)
        } finally {
            client.close()
        }
    }

    @Test(timeout = 120_000)
    fun `car scenario sustains twenty qualified samples with changing MAP`() = runBlocking {
        val port = System.getenv("ELM327_EMULATOR_PORT")?.toIntOrNull()
        assumeTrue("Set ELM327_EMULATOR_PORT to run the local emulator test", port != null)
        require(port in 1..65535)

        val socket = Socket()
        socket.connect(InetSocketAddress("127.0.0.1", port!!), 3_000)
        socket.soTimeout = 10_000
        val client = Elm327Client(LoopbackTransport(socket))
        try {
            client.initialize()
            val sampler = ObdTelemetrySampler(client, { 1_000L }, { 1_000L }, simulated = true)
            val catalog = sampler.discover()
            assertEquals(PidSupport.SUPPORTED, catalog.support(0x0B))
            val mapValues = mutableSetOf<Double>()
            repeat(20) {
                val snapshot = sampler.readOnce(catalog)
                val map = snapshot.readings[VehicleSignal.MAP_KPA] as QualifiedReading.Measured
                val ambient = snapshot.readings[VehicleSignal.BAROMETRIC_PRESSURE_KPA] as QualifiedReading.Measured
                val boost = snapshot.readings[VehicleSignal.BOOST_BAR] as QualifiedReading.Measured
                val voltage = snapshot.readings[VehicleSignal.BATTERY_VOLTAGE_V] as QualifiedReading.Measured
                assertEquals((map.value - ambient.value) / 100.0, boost.value, 0.001)
                assertTrue(voltage.value in 14.6..14.8)
                assertTrue(snapshot.readings[VehicleSignal.OIL_TEMPERATURE_C] is QualifiedReading.Unavailable)
                mapValues += map.value
            }
            assertTrue("Repeated polling must observe changing simulated MAP", mapValues.size > 1)
        } finally {
            client.close()
        }
    }

    @Test(timeout = 120_000)
    fun `car scheduled polling reduces context queries and keeps twenty boost samples qualified`() = runBlocking {
        val port = System.getenv("ELM327_EMULATOR_PORT")?.toIntOrNull()
        assumeTrue("Set ELM327_EMULATOR_PORT to run the local emulator test", port != null)
        require(port in 1..65535)
        val socket = Socket()
        socket.connect(InetSocketAddress("127.0.0.1", port!!), 3_000)
        socket.soTimeout = 10_000
        val delegate = LoopbackTransport(socket)
        val commands = mutableListOf<String>()
        val transport = object : ObdCommandTransport {
            override suspend fun exchange(command: String): String {
                commands += command
                return delegate.exchange(command)
            }
            override fun close() = delegate.close()
        }
        val client = Elm327Client(transport)
        try {
            client.initialize()
            var now = 1_000L
            val sampler = ObdTelemetrySampler(client, { now }, { now }, simulated = true)
            val catalog = sampler.discover()
            val schedule = ObdPollingSchedule()
            commands.clear()
            val values = mutableSetOf<Double>()
            repeat(20) { tick ->
                now = 1_000L + tick * 1_000L
                val snapshot = sampler.readScheduled(catalog, schedule)
                val boost = snapshot.reading(VehicleSignal.BOOST_BAR, now, 5_000) as QualifiedReading.Measured
                assertEquals(TelemetrySource.SIMULATOR_DERIVED, boost.source)
                assertTrue(now - boost.observedAtElapsedRealtimeMs in 0..2_000)
                values += (snapshot.readings[VehicleSignal.MAP_KPA] as QualifiedReading.Measured).value
            }
            assertEquals(20, commands.count { it == "010B" })
            assertEquals(20, commands.count { it == "0142" })
            assertEquals(7, commands.count { it == "0133" })
            assertEquals(0, commands.count { it == "015C" })
            assertTrue(values.size > 1)
        } finally {
            client.close()
        }
    }

    @Test(timeout = 30_000)
    fun `engine off scenario leaves PID catalog unknown instead of inventing telemetry`() = runBlocking {
        val port = System.getenv("ELM327_EMULATOR_ENGINEOFF_PORT")?.toIntOrNull()
        assumeTrue("Set ELM327_EMULATOR_ENGINEOFF_PORT to run the engine-off test", port != null)
        require(port in 1..65535)

        val socket = Socket()
        socket.connect(InetSocketAddress("127.0.0.1", port!!), 3_000)
        socket.soTimeout = 10_000
        val client = Elm327Client(LoopbackTransport(socket))
        try {
            client.initialize()
            val sampler = ObdTelemetrySampler(client, { 1_000L }, { 1_000L }, simulated = true)
            assertTrue(sampler.discover().pages.isEmpty())
            assertTrue(sampler.discover().pages.isEmpty())
        } finally {
            client.close()
        }
    }

    private class LoopbackTransport(private val socket: Socket) : ObdCommandTransport {
        override suspend fun exchange(command: String): String {
            socket.getOutputStream().write((command + "\r").toByteArray(StandardCharsets.US_ASCII))
            socket.getOutputStream().flush()
            val reply = StringBuilder()
            while (reply.length < 8_192) {
                val next = socket.getInputStream().read()
                check(next >= 0) { "Emulator closed the socket before the ELM prompt" }
                if (next == '>'.code) return reply.toString()
                reply.append(next.toChar())
            }
            error("Emulator response exceeded 8192 characters")
        }

        override fun close() = socket.close()
    }
}
