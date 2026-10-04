package com.example.drivingcompanion

interface RadioGateway { fun currentStatus(): ConnectionStatus }
interface ObdGateway { fun currentStatus(): ConnectionStatus }
interface MediaGateway { fun currentStatus(): ConnectionStatus }

class SessionController(
    private val radio: RadioGateway,
    private val obd: ObdGateway,
    private val media: MediaGateway
) {
    fun refresh(previous: DrivingSessionState): DrivingSessionState = previous
        .reduce(SessionEvent.RadioChanged(radio.currentStatus()))
        .reduce(SessionEvent.ObdChanged(obd.currentStatus()))
        .reduce(SessionEvent.MediaChanged(media.currentStatus()))
}

class FixedRadioGateway(private val status: ConnectionStatus) : RadioGateway { override fun currentStatus() = status }
class FixedObdGateway(private val status: ConnectionStatus) : ObdGateway { override fun currentStatus() = status }
class FixedMediaGateway(private val status: ConnectionStatus) : MediaGateway { override fun currentStatus() = status }
