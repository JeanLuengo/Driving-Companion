package com.example.drivingcompanion

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.Role

@Composable
fun DrivingCompanionApp(
    state: HomeState,
    performance: PerformanceState = PerformanceState.fromTelemetry(TelemetrySnapshot(), 0, 0),
    spectrumDiagnostics: SpectrumCaptureDiagnostics = SpectrumCaptureDiagnostics(),
    session: DrivingSessionState = DrivingSessionState(),
    demoMode: Boolean,
    onStartSession: () -> Unit = {},
    onStopSession: () -> Unit = {},
    audioPermissionGranted: Boolean = false,
    onAudioPermissionChanged: () -> Unit = {},
    obdConnection: ObdConnectionUiState = ObdConnectionUiState(),
    obdDiagnostics: ObdDiagnosticsUiState = ObdDiagnosticsUiState(),
    onScanDiagnostics: () -> Unit = {},
    onRefreshPairedDevices: () -> Unit = {},
    onConnectObd: (String) -> Unit = {},
    onConnectSimulator: () -> Unit = {},
    onDisconnectObd: () -> Unit = {},
    onMediaPrevious: () -> Unit = {},
    onMediaToggle: () -> Unit = {},
    onMediaNext: () -> Unit = {},
    onOpenSpotify: () -> Unit = {},
    onOpenNavigation: (String, String) -> String = { _, _ -> "Navegação indisponível" },
    onToggleOrientation: () -> Unit = {}
) {
    var selected by rememberSaveable { androidx.compose.runtime.mutableStateOf(AppScreen.HOME) }
    BackHandler(enabled = selected != AppScreen.HOME) {
        selected = if (selected in AppScreen.secondaryDestinations) AppScreen.MORE else AppScreen.HOME
    }
    val context = LocalContext.current
    val displayPreferences = remember(context) { context.getSharedPreferences("display_preferences", android.content.Context.MODE_PRIVATE) }
    var clusterLayout by rememberSaveable {
        androidx.compose.runtime.mutableStateOf(ClusterLayout.fromId(displayPreferences.getString("cluster_layout", null)))
    }
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val compactPerformance = landscape && selected == AppScreen.PERFORMANCE
    val compactHome = landscape && selected == AppScreen.HOME
    val obdGateway = remember(context) { AndroidObdPrerequisiteGateway(context) }
    var obdStatus by remember { androidx.compose.runtime.mutableStateOf(obdGateway.currentStatus()) }
    val bluetoothPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        obdStatus = obdGateway.currentStatus()
        if (it) onRefreshPairedDevices()
    }
    var notificationPermissionGranted by remember { androidx.compose.runtime.mutableStateOf(
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    ) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notificationPermissionGranted = it
    }
    var audioPermissionDenied by remember { androidx.compose.runtime.mutableStateOf(false) }
    val audioPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        audioPermissionDenied = !granted
        onAudioPermissionChanged()
    }
    var showAudioDisclosure by remember { androidx.compose.runtime.mutableStateOf(false) }
    val requestAudioPermission = {
        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) onAudioPermissionChanged()
        else showAudioDisclosure = true
    }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF77E2C0), onPrimary = Color(0xFF06131B),
        primaryContainer = Color(0xFF163747), onPrimaryContainer = Color(0xFFB9F7E1),
        secondary = Color(0xFF77E2C0), secondaryContainer = Color(0xFF163747),
        onSecondaryContainer = Color(0xFFB9F7E1),
        background = Color(0xFF020B12), surface = Color(0xFF020B12),
        surfaceVariant = Color(0xFF071826), onSurface = Color(0xFFF2F7FA),
        onSurfaceVariant = Color(0xFF90A4AE), outline = Color(0xFF294451)
    )) {
        if (showAudioDisclosure) {
            AlertDialog(
                onDismissRequest = { showAudioDisclosure = false },
                title = { Text("Espectro digital") },
                text = { Text("Analisa automaticamente a mixagem digital enquanto o Driving Companion está visível, inclusive sons de outros apps. Ao sair, a captura é encerrada. Não usa o microfone, não salva áudio e não comprova isolamento do Spotify. O Android exige permissão de áudio para esta API.") },
                confirmButton = { TextButton(onClick = {
                    showAudioDisclosure = false
                    audioPermission.launch(Manifest.permission.RECORD_AUDIO)
                }) { Text("Continuar") } },
                dismissButton = { TextButton(onClick = { showAudioDisclosure = false }) { Text("Cancelar") } }
            )
        }
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(if (compactPerformance) 4.dp else 8.dp)) {
                if (demoMode) Text("DEMONSTRAÇÃO · dados simulados", color = Color(0xFFFFC107), style = MaterialTheme.typography.labelSmall)
                if (obdConnection.simulated) {
                    Text("SIMULAÇÃO OBD · leituras artificiais via USB", color = Color(0xFFFFC107), style = MaterialTheme.typography.labelSmall,
                        fontSize = if (compactPerformance) 9.sp else 11.sp, lineHeight = if (compactPerformance) 11.sp else 14.sp)
                }
                if (!compactPerformance && !compactHome) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (session.sessionActive) "Sessão manual · recursos limitados" else "Sessão parada",
                        style = MaterialTheme.typography.labelSmall
                    )
                    TextButton(onClick = if (session.sessionActive) onStopSession else onStartSession) {
                        Text(if (session.sessionActive) "Encerrar" else "Iniciar")
                    }
                }
                }
                if (selected == AppScreen.HOME) {
                    CompanionHome(state, performance, spectrumDiagnostics, demoMode, Modifier.weight(1f),
                        audioPermissionGranted, requestAudioPermission, onMediaPrevious, onMediaToggle, onMediaNext,
                        sessionActive = session.sessionActive,
                        onSessionToggle = if (session.sessionActive) onStopSession else onStartSession)
                } else if (selected == AppScreen.MUSIC) {
                    CompanionMusic(state.media, state.spectrum, spectrumDiagnostics, demoMode, Modifier.weight(1f),
                        audioPermissionGranted, requestAudioPermission, onMediaPrevious, onMediaToggle, onMediaNext, onOpenSpotify)
                } else if (selected == AppScreen.PERFORMANCE) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("PERFORMANCE", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, lineHeight = 11.sp)
                            Text("Driver display", fontSize = 17.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        if (compactPerformance) TextButton(onClick = if (session.sessionActive) onStopSession else onStartSession) {
                            Text(if (session.sessionActive) "Encerrar sessão" else "Iniciar sessão", fontSize = 11.sp, lineHeight = 14.sp)
                        }
                        TextButton(onClick = {
                            clusterLayout = clusterLayout.next()
                            displayPreferences.edit().putString("cluster_layout", clusterLayout.id).apply()
                        }) { Text("Layout: ${clusterLayout.label}", fontSize = 11.sp, lineHeight = 14.sp) }
                        TextButton(onClick = onToggleOrientation) { Text(if (landscape) "Vertical" else "Horizontal") }
                    }
                    PerformanceDashboard(performance, Modifier.weight(1f), clusterLayout)
                    Text("Escalas visuais provisórias · não são limites mecânicos do veículo", fontSize = 9.sp, lineHeight = 11.sp)
                } else if (selected == AppScreen.NAVIGATION) {
                    CompanionNavigation(state.media, performance, Modifier.weight(1f), onOpenNavigation)
                } else if (selected == AppScreen.MORE) {
                    MoreHub(obdConnection, Modifier.weight(1f)) { selected = it }
                } else if (selected == AppScreen.DIAGNOSTICS) {
                    DiagnosticDashboard(obdDiagnostics, obdConnection, demoMode, Modifier.weight(1f), onScanDiagnostics)
                } else if (selected == AppScreen.HEALTH) {
                    CompanionHealth(performance, obdConnection, Modifier.weight(1f),
                        onOpenDiagnostics = { selected = AppScreen.DIAGNOSTICS },
                        onOpenSettings = { selected = AppScreen.SETTINGS })
                } else if (selected == AppScreen.ECONOMY) {
                    CompanionEconomy(performance, obdConnection, Modifier.weight(1f),
                        onOpenSettings = { selected = AppScreen.SETTINGS })
                } else if (selected == AppScreen.SETTINGS) {
                    if (demoMode) {
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Text("Modo demonstração: não conecta a adaptadores reais") }
                    } else {
                        SettingsPrototype(obdStatus, obdConnection, Modifier.weight(1f), onRefreshPairedDevices, onConnectObd, onConnectSimulator, onDisconnectObd) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) bluetoothPermission.launch(Manifest.permission.BLUETOOTH_CONNECT)
                            else { obdStatus = obdGateway.currentStatus(); onRefreshPairedDevices() }
                        }
                        Text("Espectro automático enquanto o app está visível: mixagem digital, sem microfone nem gravação.", style = MaterialTheme.typography.labelSmall)
                        if (audioPermissionDenied && !audioPermissionGranted) Text("Permissão de áudio negada", style = MaterialTheme.typography.labelSmall)
                        if (spectrumDiagnostics.frames > 0) {
                            Text("${if (spectrumDiagnostics.capturing) "Captura ativa" else "Última captura"}: ${spectrumDiagnostics.framesAboveNoiseFloor}/${spectrumDiagnostics.frames} quadros com energia", style = MaterialTheme.typography.labelSmall)
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationPermissionGranted) {
                            TextButton(onClick = { notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text("Permitir notificações") }
                        }
                    }
                } else {
                    PlaceholderScreen(selected, Modifier.weight(1f))
                }
                QuickNavigation(selected, landscape) { selected = it }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF071018)
@Composable
private fun DrivingCompanionPreview() = DrivingCompanionApp(HomeState.preview(), PerformanceState.preview(), demoMode = true)

@Composable private fun SettingsPrototype(
    status: ConnectionStatus,
    connection: ObdConnectionUiState,
    modifier: Modifier = Modifier,
    onRefreshPairedDevices: () -> Unit,
    onConnectObd: (String) -> Unit,
    onConnectSimulator: () -> Unit,
    onDisconnectObd: () -> Unit,
    onCheckBluetooth: () -> Unit
) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Configurações", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Versão ${BuildConfig.VERSION_NAME} · ${if (BuildConfig.DEBUG) "teste" else "release"}", style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(12.dp))
        Text("Pré-requisito OBD: ${status.name}")
        Button(onClick = onCheckBluetooth) { Text(if (status == ConnectionStatus.PERMISSION_REQUIRED) "Permitir Bluetooth" else "Verificar Bluetooth") }
        Text(connection.message, style = MaterialTheme.typography.labelMedium, color = Color(0xFF90A4AE))
        if (BuildConfig.DEBUG) {
            Text("Teste local via USB/ADB · não valida Bluetooth", style = MaterialTheme.typography.labelSmall)
            if (!connection.simulated && connection.status != ConnectionStatus.ACTIVE) {
                TextButton(onClick = onConnectSimulator, enabled = connection.status != ConnectionStatus.CONNECTING) {
                    Text("Conectar simulador OBD")
                }
            }
        }
        if (connection.status == ConnectionStatus.ACTIVE) {
            Button(onClick = onDisconnectObd) { Text(if (connection.simulated) "Desconectar simulador" else "Desconectar adaptador") }
        } else {
            TextButton(onClick = onRefreshPairedDevices) { Text("Listar dispositivos pareados") }
            connection.devices.forEach { device ->
                TextButton(onClick = { onConnectObd(device.id) }, enabled = connection.status != ConnectionStatus.CONNECTING) {
                    Text("Conectar: ${device.name}")
                }
            }
        }
    }
}

@Composable internal fun Spectrum(bands: Capability<List<Float>>, modifier: Modifier = Modifier) {
    val values = (bands as? Capability.Available)?.value
    if (values.isNullOrEmpty()) {
        Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val message = when (bands) {
                is Capability.Limited -> "Espectro digital: ${bands.reason}"
                else -> "Espectro digital inativo"
            }
            Text(message, color = Color(0xFF90A4AE), textAlign = TextAlign.Center)
        }
        return
    }
    Canvas(modifier.fillMaxWidth()) {
        val step = size.width / values.size
        val topInset = 6.dp.toPx()
        val bottomInset = 16.dp.toPx()
        val baseline = (size.height - bottomInset).coerceAtLeast(0f)
        val availableHeight = (baseline - topInset).coerceAtLeast(0f)
        val segmentHeight = 4.dp.toPx()
        val segmentGap = 2.dp.toPx()
        val brush = Brush.verticalGradient(listOf(Color(0xFF9EEEFF), Color(0xFF00BFFF), Color(0xFF064DFF)))
        values.forEachIndexed { index, value ->
            val x = step * index + step / 2
            val barHeight = availableHeight * value.coerceIn(0f, 1f)
            var y = baseline
            while (baseline - y < barHeight) {
                val top = maxOf(y - segmentHeight, baseline - barHeight)
                drawLine(brush, Offset(x, y), Offset(x, top), step * .7f, StrokeCap.Butt)
                y -= segmentHeight + segmentGap
            }
        }
    }
}

@Composable private fun PlaceholderScreen(screen: AppScreen, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(screen.label, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(screen.description, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))
        Text("Capacidades reais ainda não conectadas", style = MaterialTheme.typography.labelMedium, color = Color(0xFF90A4AE))
    }
}

@Composable private fun QuickNavigation(selected: AppScreen, compact: Boolean, onSelected: (AppScreen) -> Unit) {
    if (compact) {
        Row(Modifier.fillMaxWidth().height(54.dp).background(Color(0xFF0D1C27))) {
            AppScreen.primaryDestinations.forEach { screen ->
                val active = if (screen == AppScreen.MORE) selected == AppScreen.MORE || selected in AppScreen.secondaryDestinations else screen == selected
                Column(Modifier.weight(1f).fillMaxHeight().selectable(selected = active, role = Role.Tab, onClick = { onSelected(screen) }),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    CompanionNavIcon(screen, active)
                    Text(screen.label, fontSize = 9.sp, lineHeight = 12.sp, maxLines = 1,
                        color = if (active) Color(0xFF77E2C0) else Color(0xFF90A4AE))
                }
            }
        }
        return
    }
    NavigationBar(containerColor = Color(0xFF0D1C27), tonalElevation = 0.dp, windowInsets = WindowInsets(0, 0, 0, 0)) {
        AppScreen.primaryDestinations.forEach { screen ->
            val active = if (screen == AppScreen.MORE) selected == AppScreen.MORE || selected in AppScreen.secondaryDestinations else screen == selected
            NavigationBarItem(
                selected = active,
                onClick = { onSelected(screen) },
                icon = { CompanionNavIcon(screen, active) },
                label = { Text(screen.label, maxLines = 1, softWrap = false, fontSize = 9.sp) },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF77E2C0), selectedTextColor = Color(0xFF77E2C0), indicatorColor = Color(0xFF163747))
            )
        }
    }
}
