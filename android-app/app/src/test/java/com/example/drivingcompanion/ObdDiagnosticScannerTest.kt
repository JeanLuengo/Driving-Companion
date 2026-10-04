package com.example.drivingcompanion

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ObdDiagnosticScannerTest {
    @Test fun `on demand scan publishes provenance and clocks then clear removes report`() = runBlocking {
        val scanner = ObdDiagnosticScanner(CoroutineScope(coroutineContext), { 123L }, { 456L })
        assertNull(scanner.state.value.report)
        val commands = mutableListOf<String>()
        val client = client { command ->
            commands += command
            when (command) { "0101" -> "41010007A100"; "ATDPN" -> "A6"; else -> "4300" }
        }
        assertTrue(scanner.scan(client, simulated = true))
        val completed = scanner.state.first { it.report != null }
        assertFalse(completed.scanning)
        assertTrue(completed.simulated)
        assertEquals(listOf("0101", "ATDPN", "03"), commands)
        assertEquals(123L, completed.report!!.observedAtElapsedRealtimeMs)
        assertEquals(456L, completed.report.observedAtEpochMs)
        scanner.clear()
        assertEquals(ObdDiagnosticsUiState(), scanner.state.value)
    }

    @Test fun `duplicate scan is refused and disconnect cancellation cannot overwrite a new report`() = runBlocking {
        val scanner = ObdDiagnosticScanner(CoroutineScope(coroutineContext), { 1L }, { 2L })
        val started = CompletableDeferred<Unit>()
        val cancelled = CompletableDeferred<Unit>()
        val old = client {
            started.complete(Unit)
            try { awaitCancellation() } finally { cancelled.complete(Unit) }
        }
        assertTrue(scanner.scan(old, simulated = true))
        started.await()
        assertFalse(scanner.scan(old, simulated = true))
        scanner.clear()
        assertEquals(ObdDiagnosticsUiState(), scanner.state.value)
        val fresh = client { command -> when (command) { "0101" -> "410181076504"; "ATDPN" -> "6"; else -> "43010133" } }
        assertTrue(scanner.scan(fresh, simulated = false))
        cancelled.await()
        val state = scanner.state.first { it.report != null }
        yield()
        assertFalse(state.simulated)
        assertEquals(DiagnosticValue.Available(listOf("P0133")), state.report!!.confirmedCodes)
        assertEquals(state, scanner.state.value)
        scanner.clear()
    }

    @Test fun `transport errors show no raw exception and no invented diagnostic`() = runBlocking {
        val scanner = ObdDiagnosticScanner(CoroutineScope(coroutineContext), { 1L }, { 2L })
        scanner.scan(client { error("sensitive transport detail") }, simulated = false)
        val state = scanner.state.first { it.error != null }
        assertFalse(state.scanning)
        assertNull(state.report)
        assertFalse(state.error!!.contains("sensitive"))
        scanner.clear()
    }

    private fun client(exchange: suspend (String) -> String) = Elm327Client(object : ObdCommandTransport {
        override suspend fun exchange(command: String) = exchange.invoke(command)
        override fun close() = Unit
    })
}
