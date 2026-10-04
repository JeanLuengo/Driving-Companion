package com.example.drivingcompanion

enum class AppScreen(val label: String, val description: String) {
    HOME("Home", "Home musical"),
    MUSIC("Música", "Player e espectro digital"),
    PERFORMANCE("Performance", "Telemetria validada do veículo"),
    ECONOMY("Economia", "Feedback de eficiência"),
    NAVIGATION("Navegação", "Google Maps ou Waze"),
    HEALTH("Saúde", "Saúde e diagnóstico"),
    DIAGNOSTICS("Diagnóstico", "Scanner OBD-II somente leitura"),
    SETTINGS("Config.", "Dispositivos e permissões"),
    MORE("Mais", "Configurações e diagnóstico");

    companion object {
        val primaryDestinations = listOf(HOME, MUSIC, NAVIGATION, PERFORMANCE, MORE)
        val secondaryDestinations = listOf(SETTINGS, DIAGNOSTICS, HEALTH, ECONOMY)
    }
}
