package com.example.drivingcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionControllerTest {
    @Test fun `refresh keeps gateways independent and preserves session`() {
        val controller = SessionController(
            FixedRadioGateway(ConnectionStatus.ACTIVE),
            FixedObdGateway(ConnectionStatus.PERMISSION_REQUIRED),
            FixedMediaGateway(ConnectionStatus.LIMITED)
        )
        val result = controller.refresh(DrivingSessionState(phase = SessionPhase.ACTIVE))
        assertEquals(ConnectionStatus.ACTIVE, result.radio)
        assertEquals(ConnectionStatus.PERMISSION_REQUIRED, result.obd)
        assertEquals(ConnectionStatus.LIMITED, result.media)
        assertTrue(result.sessionActive)
    }

    @Test fun `store exposes reduced state atomically`() {
        val store = SessionStore()
        store.dispatch(SessionEvent.StartRequested)
        store.dispatch(SessionEvent.ConnectionRequested)
        store.dispatch(SessionEvent.ObdChanged(ConnectionStatus.ACTIVE))
        store.dispatch(SessionEvent.Started)
        assertEquals(SessionPhase.ACTIVE, store.state.value.phase)
        assertEquals(ConnectionStatus.ACTIVE, store.state.value.obd)
    }
}
