package com.example.drivingcompanion

import java.io.IOException
import java.io.EOFException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ObdConnectionLoopTest {
    @Test fun `transport connect failures stop after five attempts with exact bounded delays`() = runBlocking {
        val waits = mutableListOf<Long>()
        val events = mutableListOf<ObdConnectionEvent>()
        var attempts = 0
        ObdConnectionLoop(wait = { waits += it }).run(
            connect = { attempts++; throw IOException("private transport details") },
            poll = { error("Must not poll a failed connection") }, observe = events::add
        )
        assertEquals(5, attempts)
        assertEquals(listOf(500L, 1_000L, 2_000L, 4_000L), waits)
        val failure = (events.last() as ObdConnectionEvent.Stopped).failure as ObdConnectResult.Failed
        assertEquals(ObdFailureCategory.TRANSIENT_TRANSPORT, failure.category)
        assertFalse(failure.reason.contains("private"))
    }

    @Test fun `permission bluetooth pairing protocol and unknown failures never retry`() = runBlocking {
        val failures = listOf(ObdConnectResult.PermissionRequired, ObdConnectResult.BluetoothDisabled,
            ObdConnectResult.BluetoothUnavailable, ObdConnectResult.DeviceNotPaired,
            ObdConnectResult.UnsupportedTransport, ObdConnectResult.Failed("Invalid protocol"))
        failures.forEach { failure ->
            val events = mutableListOf<ObdConnectionEvent>()
            var attempts = 0
            ObdConnectionLoop(wait = { error("A terminal failure must not wait") }).run(
                connect = { attempts++; failure }, poll = { error("Must not poll") }, observe = events::add
            )
            assertEquals(1, attempts)
            assertEquals(ObdConnectionEvent.Stopped(failure), events.last())
            assertFalse(events.any { it is ObdConnectionEvent.Retrying })
        }
    }

    @Test fun `poll transport loss closes old client before reconnect and cannot reset budget`() = runBlocking {
        val waits = mutableListOf<Long>()
        val events = mutableListOf<ObdConnectionEvent>()
        val transports = mutableListOf<FakeTransport>()
        ObdConnectionLoop(wait = { waits += it }).run(
            connect = {
                assertTrue(transports.all { it.closed == 1 })
                val transport = FakeTransport().also(transports::add)
                connected(transport)
            }, poll = { throw IOException("Lost link") }, observe = events::add
        )
        assertEquals(5, transports.size)
        assertTrue(transports.all { it.closed == 1 })
        assertEquals(listOf(500L, 1_000L, 2_000L, 4_000L), waits)
        assertEquals(5, events.count { it is ObdConnectionEvent.Released })
        assertTrue(events.last() is ObdConnectionEvent.Stopped)
    }

    @Test fun `transient connection error recovers then normal polling return is terminal`() = runBlocking {
        val transport = FakeTransport()
        val events = mutableListOf<ObdConnectionEvent>()
        var attempts = 0
        ObdConnectionLoop(wait = {}).run(
            connect = { if (++attempts == 1) ObdConnectResult.Failed("Transient", ObdFailureCategory.TRANSIENT_TRANSPORT)
                else connected(transport) }, poll = {}, observe = events::add
        )
        assertEquals(2, attempts)
        assertEquals(1, transport.closed)
        assertEquals(1, events.count { it is ObdConnectionEvent.Connected })
        assertEquals(ObdFailureCategory.PERMANENT_FAILURE,
            ((events.last() as ObdConnectionEvent.Stopped).failure as ObdConnectResult.Failed).category)
    }

    @Test fun `permission revoked during polling closes connection and stops without retry`() = runBlocking {
        val transport = FakeTransport()
        val events = mutableListOf<ObdConnectionEvent>()
        ObdConnectionLoop(wait = { error("Permission failure must not retry") }).run(
            connect = { connected(transport) }, poll = { throw SecurityException("private") }, observe = events::add
        )
        assertEquals(1, transport.closed)
        assertEquals(ObdConnectionEvent.Stopped(ObdConnectResult.PermissionRequired), events.last())
    }

    @Test fun `unclassified poll errors close connection and stop without exposing exception`() = runBlocking {
        val transport = FakeTransport()
        val events = mutableListOf<ObdConnectionEvent>()
        ObdConnectionLoop(wait = { error("Unknown failure must not retry") }).run(
            connect = { connected(transport) }, poll = { error("private runtime detail") }, observe = events::add
        )
        assertEquals(1, transport.closed)
        val failure = (events.last() as ObdConnectionEvent.Stopped).failure as ObdConnectResult.Failed
        assertEquals(ObdFailureCategory.PERMANENT_FAILURE, failure.category)
        assertFalse(failure.reason.contains("private"))
    }

    @Test fun `manual cancellation during backoff prevents all further attempts and terminal events`() = runBlocking {
        var attempts = 0
        val events = mutableListOf<ObdConnectionEvent>()
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            ObdConnectionLoop(wait = { awaitCancellation() }).run(
                connect = { attempts++; throw IOException() }, poll = {}, observe = events::add
            )
        }
        assertTrue(events.last() is ObdConnectionEvent.Retrying)
        job.cancelAndJoin()
        assertEquals(1, attempts)
        assertFalse(events.any { it is ObdConnectionEvent.Stopped })
    }

    @Test fun `manual cancellation during polling closes socket without reconnect`() = runBlocking {
        val transport = FakeTransport()
        val events = mutableListOf<ObdConnectionEvent>()
        var attempts = 0
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            ObdConnectionLoop(wait = { error("Cancellation must not wait") }).run(
                connect = { attempts++; connected(transport) },
                poll = { try { awaitCancellation() } finally { throw EOFException("Socket closed by manual stop") } },
                observe = events::add
            )
        }
        job.cancelAndJoin()
        assertEquals(1, attempts)
        assertEquals(1, transport.closed)
        assertFalse(events.any { it is ObdConnectionEvent.Stopped || it is ObdConnectionEvent.Retrying })
    }

    @Test fun `late socket returned by cancelled connector is closed and never activated`() = runBlocking {
        val gate = CompletableDeferred<Unit>()
        val transport = FakeTransport()
        val events = mutableListOf<ObdConnectionEvent>()
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            ObdConnectionLoop().run(
                connect = { withContext(NonCancellable) { gate.await(); connected(transport) } },
                poll = { error("Cancelled socket must not poll") }, observe = events::add
            )
        }
        job.cancel()
        gate.complete(Unit)
        job.join()
        assertEquals(1, transport.closed)
        assertFalse(events.any { it is ObdConnectionEvent.Connected || it is ObdConnectionEvent.Stopped })
    }

    @Test fun `operation timeout retries but parent cancellation remains terminal cancellation`() = runBlocking {
        val events = mutableListOf<ObdConnectionEvent>()
        val transport = FakeTransport()
        var attempts = 0
        ObdConnectionLoop(wait = {}).run(
            connect = { if (++attempts == 1) connected(transport) else ObdConnectResult.DeviceNotPaired },
            poll = { withTimeout(1) { awaitCancellation() } }, observe = events::add
        )
        assertEquals(2, attempts)
        assertEquals(1, transport.closed)
        assertTrue(events.any { it is ObdConnectionEvent.Retrying })
        val parentEvents = mutableListOf<ObdConnectionEvent>()
        val parentTransport = FakeTransport()
        val timeout = runCatching { withTimeout(1) { awaitCancellation() } }.exceptionOrNull()
            as TimeoutCancellationException
        // Cancel an already-polling job with an actual timeout cause. A 1 ms outer deadline
        // could expire before connecting on a busy JVM, testing scheduler speed instead.
        val parentJob = launch(start = CoroutineStart.UNDISPATCHED) {
            ObdConnectionLoop(wait = { error("Parent cancellation must not retry") }).run(
                connect = { connected(parentTransport) }, poll = { awaitCancellation() }, observe = parentEvents::add
            )
        }
        parentJob.cancel(timeout)
        parentJob.join()
        assertEquals(1, parentTransport.closed)
        assertFalse(parentEvents.any { it is ObdConnectionEvent.Retrying || it is ObdConnectionEvent.Stopped })
    }

    private fun connected(transport: FakeTransport) =
        ObdConnectResult.Connected(Elm327Identity("ELM327 test"), Elm327Client(transport))

    private class FakeTransport : ObdCommandTransport {
        var closed = 0
        override suspend fun exchange(command: String): String = "OK"
        override fun close() { closed++ }
    }
}
