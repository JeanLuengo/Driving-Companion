package com.example.drivingcompanion

enum class ConnectionStatus { UNAVAILABLE, PERMISSION_REQUIRED, READY, CONNECTING, ACTIVE, LIMITED, FAILED }

enum class SessionPhase { IDLE, PREPARING, CONNECTING, ACTIVE, DEGRADED, STOPPING, FAILED }

/** Capability states remain independent; the policy that declares a session active is external. */
data class DrivingSessionState(
    val phase: SessionPhase = SessionPhase.IDLE,
    val radio: ConnectionStatus = ConnectionStatus.UNAVAILABLE,
    val obd: ConnectionStatus = ConnectionStatus.UNAVAILABLE,
    val media: ConnectionStatus = ConnectionStatus.UNAVAILABLE
) {
    val sessionActive: Boolean
        get() = phase == SessionPhase.ACTIVE || phase == SessionPhase.DEGRADED
}

sealed interface SessionEvent {
    data class RadioChanged(val status: ConnectionStatus) : SessionEvent
    data class ObdChanged(val status: ConnectionStatus) : SessionEvent
    data class MediaChanged(val status: ConnectionStatus) : SessionEvent
    data object StartRequested : SessionEvent
    data object ConnectionRequested : SessionEvent
    data object Started : SessionEvent
    data object StartedLimited : SessionEvent
    data object Degraded : SessionEvent
    data object Recovered : SessionEvent
    data object StartFailed : SessionEvent
    data object StopRequested : SessionEvent
    data object Stopped : SessionEvent
}

/** Invalid/late transitions are ignored, so a cancelled connection cannot resurrect a session. */
fun DrivingSessionState.reduce(event: SessionEvent): DrivingSessionState = when (event) {
    is SessionEvent.RadioChanged -> copy(radio = event.status)
    is SessionEvent.ObdChanged -> copy(obd = event.status)
    is SessionEvent.MediaChanged -> copy(media = event.status)
    SessionEvent.StartRequested -> if (phase == SessionPhase.IDLE || phase == SessionPhase.FAILED)
        copy(phase = SessionPhase.PREPARING) else this
    SessionEvent.ConnectionRequested -> if (phase == SessionPhase.PREPARING)
        copy(phase = SessionPhase.CONNECTING) else this
    SessionEvent.Started -> if (phase == SessionPhase.PREPARING || phase == SessionPhase.CONNECTING)
        copy(phase = SessionPhase.ACTIVE) else this
    SessionEvent.StartedLimited -> if (phase == SessionPhase.PREPARING || phase == SessionPhase.CONNECTING)
        copy(phase = SessionPhase.DEGRADED) else this
    SessionEvent.Degraded -> if (phase == SessionPhase.ACTIVE)
        copy(phase = SessionPhase.DEGRADED) else this
    SessionEvent.Recovered -> if (phase == SessionPhase.DEGRADED)
        copy(phase = SessionPhase.ACTIVE) else this
    SessionEvent.StartFailed -> if (phase == SessionPhase.PREPARING || phase == SessionPhase.CONNECTING)
        copy(phase = SessionPhase.FAILED) else this
    SessionEvent.StopRequested -> if (phase != SessionPhase.IDLE && phase != SessionPhase.STOPPING)
        copy(phase = SessionPhase.STOPPING) else this
    SessionEvent.Stopped -> if (phase == SessionPhase.STOPPING)
        copy(phase = SessionPhase.IDLE) else this
}
