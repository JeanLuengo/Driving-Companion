package com.example.drivingcompanion

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Elm327ClientTest {
    private class FakeTransport(private val responses: Map<String, String>) : ObdCommandTransport {
        val requests = mutableListOf<String>()
        var closed = false
        override suspend fun exchange(command: String): String {
            requests += command
            return responses[command] ?: error("Missing fixture for $command")
        }
        override fun close() { closed = true }
    }

    @Test fun `handshake handles echo and prompt`() = runBlocking {
        val responses = (listOf("ATE0", "ATL0", "ATS0", "ATH0", "ATSP0")
            .associateWith { "$it\rOK\r>" } + ("ATI" to "ATI\rELM327 v1.5\r>"))
        val transport = FakeTransport(responses)
        val client = Elm327Client(transport)
        assertEquals("ELM327 v1.5", client.initialize().reportedVersion)
        assertEquals(listOf("ATI", "ATE0", "ATL0", "ATS0", "ATH0", "ATSP0"), transport.requests)
        client.close()
        assertTrue(transport.closed)
    }

    @Test fun `rejects unapproved and compound commands before transport`() = runBlocking {
        val transport = FakeTransport(emptyMap())
        val client = Elm327Client(transport)
        for (command in listOf("", "04", "ATI", "ATSP0", "01FF", "010c", "010C ", "010C\r03", "03\n")) {
            val failure = runCatching { client.request(command) }.exceptionOrNull()
            assertTrue(failure is IllegalArgumentException)
        }
        assertTrue(transport.requests.isEmpty())
    }

    @Test fun `adapter rejection stops setup`() = runBlocking {
        val transport = FakeTransport(mapOf("ATI" to "ELM327\r>", "ATE0" to "?\r>"))
        try {
            Elm327Client(transport).initialize()
            throw AssertionError("Expected setup to fail")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message!!.contains("ATE0"))
        }
        assertEquals(listOf("ATI", "ATE0"), transport.requests)
    }
}
