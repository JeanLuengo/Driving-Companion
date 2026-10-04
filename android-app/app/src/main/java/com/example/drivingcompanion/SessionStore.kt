package com.example.drivingcompanion

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SessionStore(initialState: DrivingSessionState = DrivingSessionState()) {
    private val mutableState = MutableStateFlow(initialState)
    val state: StateFlow<DrivingSessionState> = mutableState.asStateFlow()

    fun dispatch(event: SessionEvent) {
        mutableState.update { previous -> previous.reduce(event) }
    }
}
