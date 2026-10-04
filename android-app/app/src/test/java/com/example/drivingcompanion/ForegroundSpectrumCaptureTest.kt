package com.example.drivingcompanion

import org.junit.Assert.assertEquals
import org.junit.Test

class ForegroundSpectrumCaptureTest {
    private class Fixture(enabled: Boolean = true) {
        val events = mutableListOf<String>()
        val policy = ForegroundSpectrumCapture(enabled, { events += "start" }, { events += "stop" })
    }

    @Test fun foregroundStartsAutomaticallyWithPermission() {
        val f = Fixture()
        f.policy.onForeground(true)
        assertEquals(listOf("start"), f.events)
    }

    @Test fun permissionIsRequiredAndGrantStartsWithoutAnotherButton() {
        val f = Fixture()
        f.policy.onForeground(false)
        assertEquals(emptyList<String>(), f.events)
        f.policy.onPermissionChanged(true)
        assertEquals(listOf("start"), f.events)
    }

    @Test fun repeatedForegroundAndPermissionChecksDoNotRestartCapture() {
        val f = Fixture()
        repeat(20) {
            f.policy.onForeground(true)
            f.policy.onPermissionChanged(true)
        }
        assertEquals(listOf("start"), f.events)
    }

    @Test fun backgroundAndRepeatedCleanupStopExactlyOnce() {
        val f = Fixture()
        f.policy.onForeground(true)
        repeat(3) { f.policy.onBackground() }
        assertEquals(listOf("start", "stop"), f.events)
    }

    @Test fun latePermissionGrantCannotStartCaptureInBackground() {
        val f = Fixture()
        f.policy.onForeground(false)
        f.policy.onBackground()
        f.policy.onPermissionChanged(true)
        assertEquals(emptyList<String>(), f.events)
        f.policy.onForeground(true)
        assertEquals(listOf("start"), f.events)
    }

    @Test fun permissionRevocationReleasesAndRegrantResumesVisibleCapture() {
        val f = Fixture()
        f.policy.onForeground(true)
        f.policy.onPermissionChanged(false)
        f.policy.onPermissionChanged(false)
        f.policy.onPermissionChanged(true)
        assertEquals(listOf("start", "stop", "start"), f.events)
    }

    @Test fun backgroundReturnOrRotationStartsAFreshCapture() {
        val f = Fixture()
        f.policy.onForeground(true)
        f.policy.onBackground()
        f.policy.onForeground(true)
        f.policy.onPermissionChanged(true)
        assertEquals(listOf("start", "stop", "start"), f.events)
    }

    @Test fun demoNeverRequestsRealAudioEvenWithPermission() {
        val f = Fixture(enabled = false)
        f.policy.onForeground(true)
        f.policy.onPermissionChanged(true)
        f.policy.onBackground()
        assertEquals(emptyList<String>(), f.events)
    }

    @Test fun noPermissionWhileBackgroundedOrBeforeForegroundHasNoEffect() {
        val f = Fixture()
        f.policy.onPermissionChanged(true)
        f.policy.onBackground()
        f.policy.onPermissionChanged(false)
        assertEquals(emptyList<String>(), f.events)
    }
}
