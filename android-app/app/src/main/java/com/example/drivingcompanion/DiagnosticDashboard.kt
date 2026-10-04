package com.example.drivingcompanion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DateFormat
import java.util.Date

@Composable
internal fun DiagnosticDashboard(
    state: ObdDiagnosticsUiState,
    connection: ObdConnectionUiState,
    demoMode: Boolean,
    modifier: Modifier = Modifier,
    onScan: () -> Unit
) {
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                Text("DIAGNÓSTICO", fontSize = 10.sp, letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Scanner OBD-II", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Button(onClick = onScan, enabled = !demoMode && connection.status == ConnectionStatus.ACTIVE && !state.scanning) {
                Text(if (state.scanning) "Consultando…" else "Executar consulta")
            }
        }
        Text("Somente leitura · MIL e DTCs de emissões confirmados · não apaga códigos",
            fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (demoMode) {
                item { Text("Demonstração: scanner real indisponível", color = Color(0xFFFFC107)) }
            } else if (connection.status != ConnectionStatus.ACTIVE) {
                item { Text("Sem conexão OBD. Abra Configurações para conectar.") }
            } else if (state.scanning) {
                item { Text("Consultando a ECU; aguarde a resposta…") }
            } else if (state.error != null) {
                item { Text(state.error, color = Color(0xFFFFC107)) }
            } else if (state.report == null) {
                item { Text("Nenhuma consulta realizada nesta conexão.") }
            }
            state.report?.let { report ->
                item {
                    Text(if (state.simulated) "ORIGEM: SIMULADOR · dados artificiais" else "ORIGEM: OBD · resposta do adaptador",
                        fontSize = 11.sp, color = if (state.simulated) Color(0xFFFFC107) else MaterialTheme.colorScheme.primary)
                    Text("Última consulta: ${DateFormat.getTimeInstance(DateFormat.MEDIUM).format(Date(report.observedAtEpochMs))}",
                        fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Luz de avaria (MIL)", fontWeight = FontWeight.Bold)
                            when (val monitor = report.monitor) {
                                is DiagnosticValue.Available -> {
                                    Text(if (monitor.value.milOn) "MIL acesa" else "MIL apagada (resposta OBD)",
                                        color = if (monitor.value.milOn) Color(0xFFFFC107) else MaterialTheme.colorScheme.primary)
                                    Text("Contagem informada: ${monitor.value.storedCodeCount}", fontSize = 13.sp)
                                }
                                is DiagnosticValue.Unavailable -> Text(diagnosticUnavailableLabel(monitor.reason), fontSize = 13.sp)
                            }
                        }
                    }
                }
                item { Text("DTCs confirmados · Modo 03", fontWeight = FontWeight.Bold) }
                when (val codes = report.confirmedCodes) {
                    is DiagnosticValue.Unavailable -> item { Text(diagnosticUnavailableLabel(codes.reason)) }
                    is DiagnosticValue.Available -> {
                        if (codes.value.isEmpty()) item { Text("Nenhum DTC confirmado retornado") }
                        items(codes.value, key = { it }) { code ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                Text(code, modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
            item {
                Text("Consulta genérica de emissões, não de todos os módulos. Não inclui códigos pendentes/permanentes, readiness ou diagnóstico mecânico. Ausência de DTCs não comprova que o veículo esteja saudável.",
                    fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

internal fun diagnosticUnavailableLabel(reason: ReadingUnavailableReason): String = when (reason) {
    ReadingUnavailableReason.NO_SAMPLE -> "ECU sem dados para esta consulta"
    ReadingUnavailableReason.UNSUPPORTED -> "Formato ou protocolo não suportado"
    ReadingUnavailableReason.PERMISSION_DENIED -> "Permissão necessária"
    ReadingUnavailableReason.DISCONNECTED -> "Conexão interrompida"
    ReadingUnavailableReason.INVALID -> "Resposta inválida ou incompleta"
    ReadingUnavailableReason.ERROR -> "Adaptador informou erro"
}
