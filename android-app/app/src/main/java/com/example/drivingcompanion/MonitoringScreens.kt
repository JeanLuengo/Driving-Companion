package com.example.drivingcompanion

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val MonitoringMint = Color(0xFF77E2C0)
private val MonitoringMuted = Color(0xFF90A4AE)
private val MonitoringSurface = Color(0xFF0D1C27)

@Composable
internal fun CompanionHealth(
    performance: PerformanceState,
    connection: ObdConnectionUiState,
    modifier: Modifier,
    onOpenDiagnostics: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val readings = listOf(performance.oil, performance.coolant, performance.battery)
    MonitoringScreen(
        heading = "SAÚDE",
        modifier = modifier,
        coverage = { CoverageCard(readings, connection) },
        details = { MonitoringCard("LEITURAS DISPONÍVEIS") {
            ReadingRows(readings)
            Text("Cobertura dos dados; não é um score de saúde.", color = MonitoringMuted, fontSize = 12.sp)
        } },
        actions = { MonitoringActions(onOpenDiagnostics, onOpenSettings) }
    )
}

@Composable
internal fun CompanionEconomy(
    performance: PerformanceState,
    connection: ObdConnectionUiState,
    modifier: Modifier,
    onOpenSettings: () -> Unit
) {
    val readings = listOf(performance.speed, performance.rpm, performance.fuel, performance.boost)
    MonitoringScreen(
        heading = "ECONOMIA",
        modifier = modifier,
        coverage = { CoverageCard(readings, connection) },
        details = { MonitoringCard("CONTEXTO DA VIAGEM") {
            ReadingRows(readings)
            Text("Eficiência ainda não calculada", color = MonitoringMint, fontWeight = FontWeight.SemiBold)
            Text("Estas leituras não calculam consumo, autonomia ou tendência.", color = MonitoringMuted, fontSize = 12.sp)
        } },
        actions = { OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) { Text("Configurações") } }
    )
}

@Composable
private fun MonitoringScreen(
    heading: String,
    modifier: Modifier,
    coverage: @Composable () -> Unit,
    details: @Composable () -> Unit,
    actions: @Composable () -> Unit
) {
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(heading, color = MonitoringMuted, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = if (landscape && maxWidth >= 520.dp) 2 else 1
            if (columns == 1) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    coverage()
                    details()
                    actions()
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        coverage()
                        actions()
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) { details() }
                }
            }
        }
    }
}

@Composable
private fun CoverageCard(readings: List<InstrumentReading>, connection: ObdConnectionUiState) {
    MonitoringCard("COBERTURA DOS DADOS") {
        Text("${MonitoringCoverage.count(readings)} de ${readings.size} leituras disponíveis", fontWeight = FontWeight.SemiBold)
        Text(
            when {
                connection.status == ConnectionStatus.ACTIVE && connection.simulated -> "Origem: SIMULAÇÃO USB"
                connection.status == ConnectionStatus.ACTIVE -> "Origem: OBD-II"
                else -> "Sem conexão OBD"
            },
            color = if (connection.status == ConnectionStatus.ACTIVE && connection.simulated) Color(0xFFFFC107) else MonitoringMuted,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun ReadingRows(readings: List<InstrumentReading>) {
    readings.forEach { reading ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(reading.label, Modifier.weight(1f), color = MonitoringMuted, maxLines = 2)
            Column(Modifier.weight(1f), horizontalAlignment = androidx.compose.ui.Alignment.End) {
                Text(reading.displayValue ?: reading.status, fontWeight = FontWeight.Medium, maxLines = 2)
                if (reading.displayValue != null) {
                    Text(reading.status, color = MonitoringMuted, fontSize = 10.sp, maxLines = 2)
                }
            }
        }
    }
}

@Composable
private fun MonitoringActions(onOpenDiagnostics: () -> Unit, onOpenSettings: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = onOpenDiagnostics, modifier = Modifier.fillMaxWidth()) { Text("Scanner OBD-II") }
        OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) { Text("Configurações") }
    }
}

@Composable
private fun MonitoringCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(MonitoringSurface, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = {
            Text(title, color = MonitoringMint, fontSize = 10.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
            content()
        }
    )
}
