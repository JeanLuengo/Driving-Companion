package com.example.drivingcompanion

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

private val Mint = Color(0xFF77E2C0)
private val Muted = Color(0xFF90A4AE)
private val Track = Color(0xFF203541)

@Composable
internal fun CompanionHome(
    state: HomeState, performance: PerformanceState, diagnostics: SpectrumCaptureDiagnostics,
    demo: Boolean, modifier: Modifier, audioPermissionGranted: Boolean, requestAudioPermission: () -> Unit,
    onPrevious: () -> Unit, onToggle: () -> Unit, onNext: () -> Unit,
    sessionActive: Boolean = false, onSessionToggle: () -> Unit = {}
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val geometry = HomeSizing.geometry(maxWidth.value, maxHeight.value)
        Column(Modifier.fillMaxSize().semantics { contentDescription = "Home musical" },
            verticalArrangement = Arrangement.spacedBy(geometry.gapDp.dp)) {
            DrivingVibe(state.intent, compact = geometry.wide)
            SpectrumPanel(state.spectrum, Modifier.weight(1f))
            AutomaticCaptureStatus(diagnostics, demo, audioPermissionGranted, requestAudioPermission)
            if (geometry.wide) {
                Row(Modifier.fillMaxWidth().height(geometry.footerDp.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    PlayerCard(state.media, onPrevious, onToggle, onNext, Modifier.weight(.36f),
                        sessionActive = sessionActive, onSessionToggle = onSessionToggle)
                    HomeGauges(performance, Modifier.weight(.64f).fillMaxHeight())
                }
            } else {
                PlayerCard(state.media, onPrevious, onToggle, onNext, inline = true)
                HomeGauges(performance, Modifier.height(geometry.footerDp.dp))
            }
        }
    }
}

@Composable
private fun DrivingVibe(intent: Capability<Float>, compact: Boolean = false) {
    val level = (intent as? Capability.Available)?.value?.coerceIn(0f, 1f)
    Column(Modifier.fillMaxWidth().border(1.dp, Track, RoundedCornerShape(12.dp))
        .background(Color(0xFF0D1C27), RoundedCornerShape(12.dp)).padding(if (compact) 5.dp else 10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("DRIVING VIBE", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(8) { index ->
                    Canvas(Modifier.size(8.dp)) { drawCircle(if (level != null && index < level * 8) Mint else Track) }
                }
            }
            Text(if (level == null) "Não calculado" else "Simulado", color = Muted, fontSize = 9.sp)
        }
        Spacer(Modifier.height(if (compact) 3.dp else 7.dp))
        Box(Modifier.fillMaxWidth().height(5.dp).background(Track, RoundedCornerShape(10.dp))) {
            if (level != null && level > 0f) Box(Modifier.fillMaxWidth(level).fillMaxHeight().background(Mint, RoundedCornerShape(10.dp)))
        }
    }
}

@Composable
private fun PlayerCard(media: MediaState, previous: () -> Unit, toggle: () -> Unit, next: () -> Unit,
    modifier: Modifier = Modifier, inline: Boolean = false, sessionActive: Boolean = false,
    onSessionToggle: (() -> Unit)? = null) {
    val metadata: @Composable RowScope.() -> Unit = {
        Column(Modifier.weight(1f).padding(end = 4.dp)) {
            Text(media.title ?: "Mídia indisponível", fontSize = 13.sp, lineHeight = 15.sp,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(media.artist ?: "Conexão de mídia pendente", color = Muted, fontSize = 10.sp,
                lineHeight = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    if (inline) Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        metadata()
        PlayerButtons(media, previous, toggle, next, compact = true)
    } else Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
            metadata()
            if (onSessionToggle != null) TextButton(onClick = onSessionToggle) {
                Text(if (sessionActive) "Encerrar" else "Iniciar", fontSize = 10.sp)
            }
        }
        PlayerButtons(media, previous, toggle, next, compact = true)
    }
}

@Composable
private fun PlayerButtons(media: MediaState, previous: () -> Unit, toggle: () -> Unit, next: () -> Unit, compact: Boolean = false) {
    if (compact) Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = previous, enabled = media.canControl, modifier = Modifier.size(48.dp).semantics { contentDescription = "Faixa anterior" }) { Text("|◀", fontSize = 19.sp) }
        FilledTonalIconButton(onClick = toggle, enabled = media.canControl, modifier = Modifier.size(48.dp).semantics { contentDescription = "Reproduzir ou pausar" }) { Text("▶", fontSize = 21.sp) }
        IconButton(onClick = next, enabled = media.canControl, modifier = Modifier.size(48.dp).semantics { contentDescription = "Próxima faixa" }) { Text("▶|", fontSize = 19.sp) }
    } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = previous, enabled = media.canControl) { Text("Anterior", fontSize = 11.sp) }
        FilledTonalButton(onClick = toggle, enabled = media.canControl) { Text("Reproduzir", fontSize = 11.sp) }
        TextButton(onClick = next, enabled = media.canControl) { Text("Próxima", fontSize = 11.sp) }
    }
}

@Composable
private fun SpectrumPanel(bands: Capability<List<Float>>, modifier: Modifier) {
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("ESPECTRO DIGITAL", color = Muted, fontSize = 9.sp)
            Text("Bandas logarítmicas", color = Muted, fontSize = 9.sp)
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Canvas(Modifier.fillMaxSize()) {
                repeat(5) { row ->
                    val y = size.height * row / 4
                    drawLine(Track, Offset(0f, y), Offset(size.width, y), 1f)
                }
            }
            Spectrum(bands, Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun AutomaticCaptureStatus(diagnostics: SpectrumCaptureDiagnostics, demo: Boolean,
    audioPermissionGranted: Boolean, requestAudioPermission: () -> Unit) {
    if (!demo) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(when {
                !audioPermissionGranted -> "Permissão de áudio necessária"
                diagnostics.capturing -> "Captura digital ativa"
                else -> "Captura digital indisponível"
            }, modifier = Modifier.weight(1f), color = Muted, fontSize = 10.sp)
            if (!audioPermissionGranted) TextButton(onClick = requestAudioPermission,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                Text("Permitir áudio digital", fontSize = 10.sp)
            } else {
                Text("Automática", color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun HomeGauges(state: PerformanceState, modifier: Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        HomeGauge("BOOST", state.boost, -1.0, 2.0, Modifier.weight(1f))
        HomeGauge("TEMP. ÓLEO", state.oil, 50.0, 150.0, Modifier.weight(1f))
        HomeGauge("TENSÃO ECU", state.battery, 10.0, 16.0, Modifier.weight(1f))
    }
}

@Composable
private fun HomeGauge(title: String, reading: InstrumentReading, minimum: Double, maximum: Double, modifier: Modifier) {
    val displayed = animatedInstrumentReading(reading)
    Column(modifier.fillMaxHeight().semantics {
        contentDescription = "$title: ${reading.displayValue ?: "Sem valor"}; ${reading.status}"
    }, horizontalAlignment = Alignment.CenterHorizontally) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val diameter = (minOf(maxWidth.value, maxHeight.value) * .94f).coerceAtLeast(1f)
            val number = displayed.displayValue?.removeSuffix(" ${reading.unit}") ?: "—"
            val typography = HomeSizing.readoutTypography(diameter, number.length, LocalDensity.current.fontScale)
            Box(Modifier.size(diameter.dp).semantics { contentDescription = "Mostrador Home: $title" }, contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val radius = minOf(size.width, size.height) * .47f
                val center = Offset(size.width / 2, size.height / 2)
                val origin = Offset(center.x - radius, center.y - radius)
                val area = Size(radius * 2, radius * 2)
                drawCircle(Muted, radius, center, style = Stroke(1.dp.toPx()))
                drawArc(Track, 135f, 270f, false, origin, area, style = Stroke(2.dp.toPx()))
                repeat(33) { tick ->
                    val angle = Math.toRadians(135.0 + tick * 270.0 / 32)
                    val outer = Offset(center.x + cos(angle).toFloat() * radius, center.y + sin(angle).toFloat() * radius)
                    val innerRadius = radius * if (tick % 4 == 0) .87f else .94f
                    val inner = Offset(center.x + cos(angle).toFloat() * innerRadius, center.y + sin(angle).toFloat() * innerRadius)
                    drawLine(Muted, inner, outer, 1.dp.toPx())
                }
                GaugeScale.fraction(displayed.value, minimum, maximum)?.let { fraction ->
                    val angle = Math.toRadians((135 + fraction * 270).toDouble())
                    val tip = Offset(center.x + cos(angle).toFloat() * radius * .70f, center.y + sin(angle).toFloat() * radius * .70f)
                    drawLine(Mint, center, tip, 2.dp.toPx(), StrokeCap.Round)
                    drawCircle(Mint, 3.dp.toPx(), center)
                }
            }
            Column(Modifier.size((diameter * .56f).dp).background(Color(0xFF081116), CircleShape),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(number, modifier = Modifier.clearAndSetSemantics {
                    text = AnnotatedString(reading.displayValue?.removeSuffix(" ${reading.unit}") ?: "—")
                }, fontSize = typography.valueSp.sp, lineHeight = (typography.valueSp + 2).sp,
                    fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, maxLines = 1)
                Text(reading.unit, fontSize = typography.unitSp.sp, lineHeight = (typography.unitSp + 2).sp, color = Muted)
            }
            }
        }
        Text(title, fontSize = 9.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold)
        Text(reading.status, fontSize = 8.sp, lineHeight = 10.sp, color = Muted, textAlign = TextAlign.Center, maxLines = 2)
    }
}

@Composable
internal fun CompanionMusic(
    media: MediaState, spectrum: Capability<List<Float>>, diagnostics: SpectrumCaptureDiagnostics,
    demo: Boolean, modifier: Modifier, audioPermissionGranted: Boolean, requestAudioPermission: () -> Unit,
    previous: () -> Unit, toggle: () -> Unit, next: () -> Unit, openSpotify: () -> Unit
) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("MÚSICA", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
        Box(Modifier.size(150.dp).background(Color(0xFF172C39), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) { Text("♫", fontSize = 60.sp, color = Mint) }
        Text(media.title ?: "Nenhuma faixa conectada", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(media.artist ?: "Spotify · conexão de mídia pendente", color = Muted)
        PlayerButtons(media, previous, toggle, next)
        if (!demo) OutlinedButton(onClick = openSpotify) { Text("Abrir Spotify") }
        Text("O espectro lê a mixagem digital do aparelho; não comprova áudio exclusivo do Spotify.", fontSize = 11.sp, color = Muted, textAlign = TextAlign.Center)
        SpectrumPanel(spectrum, Modifier.height(180.dp))
        AutomaticCaptureStatus(diagnostics, demo, audioPermissionGranted, requestAudioPermission)
    }
}

@Composable
internal fun CompanionNavigation(media: MediaState, state: PerformanceState, modifier: Modifier, launch: (String, String) -> String) {
    var destination by rememberSaveable { mutableStateOf("") }
    var provider by rememberSaveable { mutableStateOf("Google Maps") }
    var result by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmation by remember { mutableStateOf<Pair<String, String>?>(null) }
    confirmation?.let { request ->
        AlertDialog(onDismissRequest = { confirmation = null }, title = { Text("Confirmar destino") },
            text = { Text("Abrir ${request.first} para: ${request.second}\nA navegação acontecerá no aplicativo escolhido.") },
            confirmButton = { TextButton(onClick = { confirmation = null; result = launch(request.first, request.second) }) { Text("Abrir navegação") } },
            dismissButton = { TextButton(onClick = { confirmation = null }) { Text("Cancelar") } })
    }
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("NAVEGAÇÃO", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
        Text("Para onde vamos?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(destination, { destination = it.take(300); result = null }, label = { Text("Endereço ou destino") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Google Maps", "Waze").forEach { item -> FilterChip(provider == item, { provider = item; result = null }, label = { Text(item) }) }
        }
        Box(Modifier.fillMaxWidth().height(140.dp).background(Color(0xFF10232D), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("➤", color = Mint, fontSize = 32.sp)
                Text("Escolha um destino e abra o aplicativo de navegação", color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
                Text("Mapa integrado ainda indisponível", color = Muted, fontSize = 10.sp)
            }
        }
        Button(onClick = { confirmation = provider to destination.trim() }, enabled = destination.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Abrir no $provider") }
        result?.let { Text(it, color = Muted, fontSize = 12.sp) }
        Text(media.title ?: "Mídia indisponível", fontWeight = FontWeight.Bold)
        Row(Modifier.height(130.dp)) { HomeGauges(state, Modifier.fillMaxSize()) }
    }
}

@Composable
internal fun MoreHub(connection: ObdConnectionUiState, modifier: Modifier, select: (AppScreen) -> Unit) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("MAIS", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
        Text("Seu Driving Companion", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(connection.message, color = Muted, fontSize = 12.sp)
        AppScreen.secondaryDestinations.forEach { screen ->
            OutlinedButton(onClick = { select(screen) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(8.dp)) { Text(screen.label, fontWeight = FontWeight.Bold); Text(screen.description, fontSize = 11.sp) }
            }
        }
    }
}

@Composable
internal fun CompanionNavIcon(screen: AppScreen, active: Boolean) {
    Canvas(Modifier.size(22.dp)) {
        val color = if (active) Mint else Muted
        val w = size.width; val h = size.height; val stroke = 1.7.dp.toPx()
        when (screen) {
            AppScreen.HOME -> repeat(4) { i -> drawLine(color, Offset(w * (.18f + i * .21f), h * .85f), Offset(w * (.18f + i * .21f), h * (.58f - i * .14f)), stroke, StrokeCap.Round) }
            AppScreen.MUSIC -> {
                drawLine(color, Offset(w * .36f, h * .70f), Offset(w * .36f, h * .18f), stroke)
                drawLine(color, Offset(w * .36f, h * .18f), Offset(w * .82f, h * .10f), stroke)
                drawLine(color, Offset(w * .82f, h * .10f), Offset(w * .82f, h * .64f), stroke)
                drawCircle(color, w * .13f, Offset(w * .23f, h * .76f)); drawCircle(color, w * .13f, Offset(w * .69f, h * .70f))
            }
            AppScreen.NAVIGATION -> {
                val path = Path().apply { moveTo(w * .50f, h * .08f); lineTo(w * .12f, h * .90f); lineTo(w * .50f, h * .70f); lineTo(w * .88f, h * .90f); close() }
                drawPath(path, color, style = Stroke(stroke))
            }
            AppScreen.PERFORMANCE -> { drawArc(color, 180f, 180f, false, Offset(w * .06f, h * .22f), Size(w * .88f, h * .88f), style = Stroke(stroke)); drawLine(color, Offset(w * .5f, h * .65f), Offset(w * .74f, h * .27f), stroke, StrokeCap.Round) }
            else -> { drawLine(color, Offset(w * .5f, h * .15f), Offset(w * .5f, h * .85f), stroke, StrokeCap.Round); drawLine(color, Offset(w * .15f, h * .5f), Offset(w * .85f, h * .5f), stroke, StrokeCap.Round) }
        }
    }
}
