package com.example.drivingcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AppScreenTest {
    @Test fun `primary navigation preserves the mockup five destinations and order`() {
        assertEquals(listOf("Home", "Música", "Navegação", "Performance", "Mais"), AppScreen.primaryDestinations.map { it.label })
        assertEquals(5, AppScreen.primaryDestinations.distinct().size)
        assertFalse(AppScreen.SETTINGS in AppScreen.primaryDestinations)
        assertFalse(AppScreen.HEALTH in AppScreen.primaryDestinations)
        assertFalse(AppScreen.DIAGNOSTICS in AppScreen.primaryDestinations)
        assertEquals(listOf(AppScreen.SETTINGS, AppScreen.DIAGNOSTICS, AppScreen.HEALTH, AppScreen.ECONOMY), AppScreen.secondaryDestinations)
    }
}
