package com.example.drivingcompanion

/** Foreground-only, permission-gated intent. Tabs and the OBD session do not own audio capture. */
internal class ForegroundSpectrumCapture(
    private val enabled: Boolean,
    private val start: () -> Unit,
    private val stop: () -> Unit
) {
    private var visible = false
    private var requested = false

    fun onForeground(permissionGranted: Boolean) {
        visible = true
        reconcile(permissionGranted)
    }

    fun onPermissionChanged(permissionGranted: Boolean) = reconcile(permissionGranted)

    fun onBackground() {
        visible = false
        reconcile(permissionGranted = false)
    }

    private fun reconcile(permissionGranted: Boolean) {
        val wanted = enabled && visible && permissionGranted
        if (wanted && !requested) {
            requested = true
            start()
        } else if (!wanted && requested) {
            requested = false
            stop()
        }
    }
}
