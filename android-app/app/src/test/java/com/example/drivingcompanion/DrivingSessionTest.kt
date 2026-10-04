package com.example.drivingcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrivingSessionTest {
    @Test fun `radio connection does not imply obd or media connection`() {
        val result = DrivingSessionState().reduce(SessionEvent.RadioChanged(ConnectionStatus.ACTIVE))
        assertEquals(ConnectionStatus.ACTIVE, result.radio)
        assertEquals(ConnectionStatus.UNAVAILABLE, result.obd)
        assertEquals(ConnectionStatus.UNAVAILABLE, result.media)
    }

    @Test fun `starting session does not invent capabilities`() {
        val result = DrivingSessionState().reduce(SessionEvent.StartRequested)
        assertEquals(SessionPhase.PREPARING, result.phase)
        assertFalse(result.sessionActive)
        assertEquals(ConnectionStatus.UNAVAILABLE, result.obd)
    }

    @Test fun `stopping session preserves explicit capability states until cleanup`() {
        val active = DrivingSessionState(phase = SessionPhase.ACTIVE, obd = ConnectionStatus.LIMITED)
        val result = active.reduce(SessionEvent.StopRequested)
        assertFalse(result.sessionActive)
        assertEquals(SessionPhase.STOPPING, result.phase)
        assertEquals(ConnectionStatus.LIMITED, result.obd)
    }

    @Test fun `late connection cannot reactivate a stopped session`() {
        val state = DrivingSessionState()
            .reduce(SessionEvent.StartRequested)
            .reduce(SessionEvent.ConnectionRequested)
            .reduce(SessionEvent.StopRequested)
            .reduce(SessionEvent.Stopped)
            .reduce(SessionEvent.Started)
        assertEquals(SessionPhase.IDLE, state.phase)
    }

    @Test fun `partial loss and recovery do not change unrelated capabilities`() {
        val active = DrivingSessionState(phase = SessionPhase.ACTIVE, radio = ConnectionStatus.ACTIVE, media = ConnectionStatus.ACTIVE)
        val degraded = active.reduce(SessionEvent.ObdChanged(ConnectionStatus.FAILED)).reduce(SessionEvent.Degraded)
        assertEquals(SessionPhase.DEGRADED, degraded.phase)
        assertEquals(ConnectionStatus.ACTIVE, degraded.media)
        assertEquals(ConnectionStatus.ACTIVE, degraded.radio)
        assertEquals(SessionPhase.ACTIVE, degraded.reduce(SessionEvent.Recovered).phase)
    }
}
