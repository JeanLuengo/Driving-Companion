package com.example.drivingcompanion

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ObdDiagnosticsReaderTest {
    private class Transport(private val responses: Map<String, String>) : ObdCommandTransport {
        val commands = mutableListOf<String>()
        override suspend fun exchange(command: String): String { commands += command; return responses.getValue(command) }
        override fun close() = Unit
    }

    @Test fun sendsOnlyRequiredCommandsAndCapturesBothClocks() = runBlocking {
        val transport = Transport(mapOf("0101" to "41010007A100", "ATDPN" to "A6", "03" to "4300"))
        val report = ObdDiagnosticsReader(Elm327Client(transport), { 123L }, { 456L }).read()
        assertEquals(listOf("0101", "ATDPN", "03"), transport.commands)
        assertEquals(123L, report.observedAtElapsedRealtimeMs)
        assertEquals(456L, report.observedAtEpochMs)
        assertEquals(DiagnosticValue.Available(emptyList<String>()), report.confirmedCodes)
    }

    @Test fun cancellationPropagates() = runBlocking {
        val transport = object : ObdCommandTransport {
            override suspend fun exchange(command: String): String = throw CancellationException("cancel")
            override fun close() = Unit
        }
        try {
            ObdDiagnosticsReader(Elm327Client(transport), { 1L }, { 2L }).read()
            throw AssertionError("Cancellation should propagate")
        } catch (_: CancellationException) { }
    }

    @Test fun noDataIsUnavailableWhileDefaultCanResponseIsAvailableEmpty() = runBlocking {
        val noData = Transport(mapOf("0101" to "41010007A100", "ATDPN" to "A6", "03" to "NO DATA"))
        val noDataReport = ObdDiagnosticsReader(Elm327Client(noData), { 1L }, { 2L }).read()
        assertEquals(DiagnosticValue.Unavailable(ReadingUnavailableReason.NO_SAMPLE), noDataReport.confirmedCodes)

        val empty = Transport(mapOf("0101" to "41010007A100", "ATDPN" to "A6", "03" to "4300"))
        val emptyReport = ObdDiagnosticsReader(Elm327Client(empty), { 1L }, { 2L }).read()
        assertEquals(DiagnosticValue.Available(emptyList<String>()), emptyReport.confirmedCodes)
    }
}
