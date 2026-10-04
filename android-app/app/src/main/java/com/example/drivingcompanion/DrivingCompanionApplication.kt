package com.example.drivingcompanion

import android.app.Application
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DrivingCompanionApplication : Application() {
    val runtime by lazy { DrivingRuntime(applicationContext) }
}

/** Process-owned session state. Only the OBD foreground service may keep hardware work alive. */
class DrivingRuntime(context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val sessionStore = SessionStore()
    val obdController = AndroidObdConnectionController(context, scope)

    init {
        scope.launch {
            obdController.state.collect { connection ->
                sessionStore.dispatch(SessionEvent.ObdChanged(connection.status))
                if (connection.status == ConnectionStatus.FAILED && sessionStore.state.value.phase == SessionPhase.ACTIVE) {
                    sessionStore.dispatch(SessionEvent.Degraded)
                }
            }
        }
    }

    fun startSession() {
        sessionStore.dispatch(SessionEvent.StartRequested)
        // Media, location and validated OBD availability are not yet complete.
        sessionStore.dispatch(SessionEvent.StartedLimited)
    }

    fun stopSession() {
        sessionStore.dispatch(SessionEvent.StopRequested)
        obdController.disconnect()
        sessionStore.dispatch(SessionEvent.Stopped)
    }
}
