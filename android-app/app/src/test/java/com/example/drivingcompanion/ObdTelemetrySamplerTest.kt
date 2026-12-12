package com.example.drivingcompanion

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ObdTelemetrySamplerTest {
    private class FakeTransport(private val responses: Map<String, String>) : ObdCommandTransport {
        val commands = mutableListOf<String>()
        override suspend fun exchange(command: String): String {
            commands += command
            return responses[command] ?: error("Unexpected command $command")
        }
        override fun close() = Unit
    }

    @Test fun `simulator provenance survives derivation caching and presentation`() = runBlocking {
        val transport = FakeTransport(mapOf("010B" to "410B78", "0133" to "413364"))
        val catalog = Mode01Catalog(mapOf(0 to setOf(0x0B, 0x20), 0x20 to setOf(0x33)))
        val sampler = ObdTelemetrySampler(Elm327Client(transport), { 1L }, { 2L }, simulated = true)
        val schedule = ObdPollingSchedule()
        val once = sampler.readOnce(catalog)
        val first = sampler.readScheduled(catalog, schedule)
        val cached = sampler.readScheduled(catalog, schedule)
        assertEquals(4, transport.commands.size)
        for (snapshot in listOf(once, first, cached)) {
            val map = snapshot.readings[VehicleSignal.MAP_KPA] as QualifiedReading.Measured
            assertEquals(TelemetrySource.SIMULATOR, map.source)
            val boost = snapshot.readings[VehicleSignal.BOOST_BAR] as QualifiedReading.Measured
            assertEquals(TelemetrySource.SIMULATOR_DERIVED, boost.source)
            val home = HomeState.fromTelemetry(snapshot, 1, 0, Capability.Unavailable,
                Capability.Unavailable, MediaState(null, null))
            assertEquals("Calculado via simulador", home.gauges.first().status)
            assertEquals("Calculado via simulador", PerformanceState.fromTelemetry(snapshot, 1, 0).boost.status)
            assertEquals("Leitura antiga", PerformanceState.fromTelemetry(snapshot, 2, 0).boost.status)
        }
    }

    @Test fun `failed extension retries with backoff without replaying confirmed pages`() = runBlocking {
        var now = 0L
        val responses = mutableMapOf("0100" to "410000080001", "010D" to "410D00", "0120" to "NO DATA")
        val transport = FakeTransport(responses)
        val sampler = ObdTelemetrySampler(Elm327Client(transport), { now }, { now }, simulated = true)
        val schedule = ObdPollingSchedule()
        val partial = sampler.scheduledCatalog()
        assertEquals(PidSupport.UNKNOWN, partial.support(0x2F))
        val first = sampler.readScheduled(partial, schedule)
        assertTrue(first.readings[VehicleSignal.SPEED_KMH] is QualifiedReading.Measured)
        now = 2_499
        assertEquals(partial, sampler.scheduledCatalog())
        now = 2_500
        assertEquals(partial, sampler.scheduledCatalog())
        responses["0120"] = "412000020000"
        responses["012F"] = "412F80"
        now = 7_499
        assertEquals(partial, sampler.scheduledCatalog())
        now = 7_500
        val recovered = sampler.scheduledCatalog()
        assertEquals(PidSupport.SUPPORTED, recovered.support(0x2F))
        assertEquals(PidSupport.UNSUPPORTED, recovered.support(0x46))
        val snapshot = sampler.readScheduled(recovered, schedule)
        assertTrue(snapshot.readings[VehicleSignal.FUEL_LEVEL_PERCENT] is QualifiedReading.Measured)
        now = 60_000
        assertEquals(recovered, sampler.scheduledCatalog())
        assertEquals(listOf("0100", "0120", "010D", "0120", "0120", "010D", "012F"), transport.commands)
    }

    @Test fun `empty discovery saturates retry delay and can still recover`() = runBlocking {
        var now = 0L
        val responses = mutableMapOf("0100" to "NO DATA")
        val transport = FakeTransport(responses)
        val sampler = ObdTelemetrySampler(Elm327Client(transport), { now }, { now }, simulated = true)
        for (tick in listOf(0L, 2_500L, 7_500L, 17_500L)) {
            now = tick
            assertTrue(sampler.scheduledCatalog().pages.isEmpty())
        }
        responses["0100"] = "410000000000"
        now = 32_499L
        assertTrue(sampler.scheduledCatalog().pages.isEmpty())
        now = 32_500L
        assertEquals(PidSupport.UNSUPPORTED, sampler.scheduledCatalog().support(0x0D))
        assertEquals(List(5) { "0100" }, transport.commands)
    }

    @Test fun `discovers extension pages and samples only supported PIDs`() = runBlocking {
        val transport = FakeTransport(mapOf(
            "0100" to "410008300001", // 05, 0B, 0C, 20
            "0120" to "412000002001", // 33, 40
            "0140" to "414040000010", // 42, 5C
            "010B" to "410B78", "0133" to "413364", "015C" to "415C82",
            "0142" to "414235E8", "010C" to "410C1AF8", "0105" to "41057B"
        ))
        val sampler = ObdTelemetrySampler(Elm327Client(transport), { 1_000L }, { 2_000L })
        val catalog = sampler.discover()
        assertEquals(PidSupport.SUPPORTED, catalog.support(0x5C))
        assertEquals(PidSupport.UNSUPPORTED, catalog.support(0x0D))
        val readings = sampler.readOnce(catalog).readings
        val boost = readings[VehicleSignal.BOOST_BAR] as QualifiedReading.Measured
        assertEquals(.2, boost.value, .0001)
        assertEquals(TelemetrySource.OBD_DERIVED, boost.source)
        assertEquals(90.0, (readings[VehicleSignal.OIL_TEMPERATURE_C] as QualifiedReading.Measured).value, .0001)
        assertEquals(13.8, (readings[VehicleSignal.BATTERY_VOLTAGE_V] as QualifiedReading.Measured).value, .0001)
        assertEquals(listOf("0100", "0120", "0140", "010B", "0133", "015C", "0142", "010C", "0105"), transport.commands)
    }

    @Test fun `missing extension bit proves later PIDs unsupported without polling`() = runBlocking {
        val transport = FakeTransport(mapOf("0100" to "410008300000", "010B" to "410B78", "010C" to "410C1AF8", "0105" to "41057B"))
        val sampler = ObdTelemetrySampler(Elm327Client(transport), { 1L }, { 2L })
        val catalog = sampler.discover()
        assertEquals(PidSupport.UNSUPPORTED, catalog.support(0x33))
        assertEquals(PidSupport.UNSUPPORTED, catalog.support(0x5C))
        val readings = sampler.readOnce(catalog).readings
        assertEquals(QualifiedReading.Unavailable(VehicleSignal.BOOST_BAR, ReadingUnavailableReason.UNSUPPORTED), readings[VehicleSignal.BOOST_BAR])
        assertEquals(QualifiedReading.Unavailable(VehicleSignal.OIL_TEMPERATURE_C, ReadingUnavailableReason.UNSUPPORTED), readings[VehicleSignal.OIL_TEMPERATURE_C])
        assertFalse(transport.commands.contains("0120"))
        assertFalse(transport.commands.contains("015C"))
    }

    @Test fun `no data is unknown rather than proof of unsupported or a zero reading`() = runBlocking {
        val transport = FakeTransport(mapOf("0100" to "NO DATA"))
        val sampler = ObdTelemetrySampler(Elm327Client(transport), { 1L }, { 2L })
        val catalog = sampler.discover()
        assertEquals(PidSupport.UNKNOWN, catalog.support(0x0B))
        assertEquals(PidSupport.UNKNOWN, catalog.support(0x5C))
        val readings = sampler.readOnce(catalog).readings
        assertEquals(QualifiedReading.Unavailable(VehicleSignal.OIL_TEMPERATURE_C, ReadingUnavailableReason.NO_SAMPLE), readings[VehicleSignal.OIL_TEMPERATURE_C])
        assertEquals(listOf("0100"), transport.commands)
        assertTrue(readings.values.none { it is QualifiedReading.Measured })
    }

    @Test fun `partial supported PID response is unavailable rather than measured zero`() = runBlocking {
        val transport = FakeTransport(mapOf(
            "0100" to "410000200000", // PID 0B supported
            "010B" to "410B" // Missing the PID data byte
        ))
        val sampler = ObdTelemetrySampler(Elm327Client(transport), { 1L }, { 2L })
        val catalog = sampler.discover()

        assertEquals(PidSupport.SUPPORTED, catalog.support(0x0B))
        val reading = sampler.readOnce(catalog).readings[VehicleSignal.MAP_KPA]
        assertEquals(QualifiedReading.Unavailable(VehicleSignal.MAP_KPA, ReadingUnavailableReason.INVALID), reading)
        assertFalse(reading is QualifiedReading.Measured)
    }

    @Test fun `no data from supported PID is qualified unavailable not zero`() = runBlocking {
        val transport = FakeTransport(mapOf(
            "0100" to "410000200000", // PID 0B supported
            "010B" to "NO DATA"
        ))
        val sampler = ObdTelemetrySampler(Elm327Client(transport), { 1L }, { 2L })
        val catalog = sampler.discover()

        assertEquals(PidSupport.SUPPORTED, catalog.support(0x0B))
        val reading = sampler.readOnce(catalog).readings[VehicleSignal.MAP_KPA]
        assertEquals(QualifiedReading.Unavailable(VehicleSignal.MAP_KPA, ReadingUnavailableReason.NO_SAMPLE), reading)
        assertFalse(reading is QualifiedReading.Measured)
    }

    @Test fun `scheduled sampling prioritizes essentials and preserves cached dependency age`() = runBlocking {
        var now = 0L
        val transport = FakeTransport(mapOf(
            "010B" to "410B78", "0133" to "413364", "015C" to "415C82",
            "0142" to "414235E8", "010C" to "410C1AF8", "0105" to "41057B"
        ))
        val catalog = Mode01Catalog(mapOf(
            0 to setOf(0x0B, 0x0C, 0x05, 0x20),
            0x20 to setOf(0x33, 0x40), 0x40 to setOf(0x42, 0x5C)
        ))
        val sampler = ObdTelemetrySampler(Elm327Client(transport), { now }, { 1_000L + now })
        val schedule = ObdPollingSchedule()
        val first = sampler.readScheduled(catalog, schedule)
        assertEquals(listOf("010B", "010C", "0142", "0133", "015C", "0105"), transport.commands)
        now = 1_000
        val second = sampler.readScheduled(catalog, schedule)
        assertEquals(listOf("010B", "010C", "0142"), transport.commands.takeLast(3))
        assertEquals(first.readings[VehicleSignal.OIL_TEMPERATURE_C], second.readings[VehicleSignal.OIL_TEMPERATURE_C])
        assertEquals(0L, (second.readings[VehicleSignal.BOOST_BAR] as QualifiedReading.Measured).observedAtElapsedRealtimeMs)
        assertTrue(second.reading(VehicleSignal.BOOST_BAR, 6_000, 5_000) is QualifiedReading.Stale)
        now = 1_001
        assertEquals(second, sampler.readScheduled(catalog, schedule))
        assertEquals(9, transport.commands.size)
    }

    @Test fun `scheduled no data clears previous value and backs off without pretending it is fresh`() = runBlocking {
        var now = 0L
        val responses = mutableMapOf("010B" to "410B78", "0133" to "413364")
        val transport = FakeTransport(responses)
        val catalog = Mode01Catalog(mapOf(0 to setOf(0x0B, 0x20), 0x20 to setOf(0x33)))
        val sampler = ObdTelemetrySampler(Elm327Client(transport), { now }, { now })
        val schedule = ObdPollingSchedule()
        assertTrue(sampler.readScheduled(catalog, schedule).readings[VehicleSignal.BOOST_BAR] is QualifiedReading.Measured)
        now = 1_000
        responses["010B"] = "NO DATA"
        val failed = sampler.readScheduled(catalog, schedule)
        assertEquals(QualifiedReading.Unavailable(VehicleSignal.BOOST_BAR, ReadingUnavailableReason.NO_SAMPLE), failed.readings[VehicleSignal.BOOST_BAR])
        val count = transport.commands.size
        now = 2_000
        sampler.readScheduled(catalog, schedule)
        assertEquals(count, transport.commands.size)
        now = 3_000
        responses["010B"] = "410B78"
        assertTrue(sampler.readScheduled(catalog, schedule).readings[VehicleSignal.BOOST_BAR] is QualifiedReading.Measured)
        assertTrue(VehicleSignal.MAP_KPA in schedule.dueSignals(catalog, 4_000))
    }

    @Test fun `new performance signals are queried only when supported and decode valid stopped speed`() = runBlocking {
        val transport = FakeTransport(mapOf("010D" to "410D00", "012F" to "412F80", "0146" to "414646"))
        val catalog = Mode01Catalog(mapOf(0 to setOf(0x0D, 0x20), 0x20 to setOf(0x2F, 0x40), 0x40 to setOf(0x46)))
        val sampler = ObdTelemetrySampler(Elm327Client(transport), { 1L }, { 2L })
        val readings = sampler.readScheduled(catalog, ObdPollingSchedule()).readings
        assertEquals(listOf("010D", "012F", "0146"), transport.commands)
        assertEquals(0.0, (readings[VehicleSignal.SPEED_KMH] as QualifiedReading.Measured).value, 0.0)
        assertEquals(128 * 100.0 / 255, (readings[VehicleSignal.FUEL_LEVEL_PERCENT] as QualifiedReading.Measured).value, 0.001)
        assertEquals(30.0, (readings[VehicleSignal.AMBIENT_TEMPERATURE_C] as QualifiedReading.Measured).value, 0.0)
        assertEquals(QualifiedReading.Unavailable(VehicleSignal.OIL_TEMPERATURE_C, ReadingUnavailableReason.UNSUPPORTED), readings[VehicleSignal.OIL_TEMPERATURE_C])
    }

    @Test fun `conflicting ECU frames are invalid rather than selecting a zero reading`() = runBlocking {
        val transport = FakeTransport(mapOf(
            "0100" to "410000200000", // PID 0B supported
            "010B" to "410B00\n410B01"
        ))
        val sampler = ObdTelemetrySampler(Elm327Client(transport), { 1L }, { 2L })
        val catalog = sampler.discover()

        assertEquals(PidSupport.SUPPORTED, catalog.support(0x0B))
        val reading = sampler.readOnce(catalog).readings[VehicleSignal.MAP_KPA]
        assertEquals(QualifiedReading.Unavailable(VehicleSignal.MAP_KPA, ReadingUnavailableReason.INVALID), reading)
        assertFalse(reading is QualifiedReading.Measured)
    }
}
