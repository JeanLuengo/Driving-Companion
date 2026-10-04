package com.example.drivingcompanion

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

private val DashboardBackground = Color(0xFF020B12)
private val DashboardSurface = Color(0xFF081116)
private val DashboardCyan = Color(0xFF77E2C0)
private val DashboardMuted = Color(0xFF91A3AF)
private val DashboardTrack = Color(0xFF33434D)
private val DashboardText = Color(0xFFEAF3F7)

@Composable
fun PerformanceDashboard(state: PerformanceState, modifier: Modifier = Modifier, layout: ClusterLayout = ClusterLayout.CENTRAL) {
    var contextPage by rememberSaveable { mutableIntStateOf(0) }
    val changeContext: (Int) -> Unit = { contextPage = (contextPage + it + 3) % 3 }
    BoxWithConstraints(modifier.fillMaxSize().background(DashboardBackground).padding(2.dp), contentAlignment = Alignment.Center) {
        val geometry = ClusterSizing.geometry(maxWidth.value, maxHeight.value, layout)
        val motor = geometry.motorDp.dp
        val secondary = geometry.secondaryDp.dp
        val outer = geometry.outerDp.dp
        val gap = geometry.gapDp.dp
        val caption = geometry.captionDp.dp
        val cluster = Modifier.size(geometry.widthDp.dp, geometry.heightDp.dp)
            .semantics { contentDescription = "Painel ${layout.label}" }
        if (layout == ClusterLayout.CENTRAL) {
            val left: @Composable () -> Unit = {
                SideCluster(geometry) {
                    Instrument(state.speed, "VELOCIDADE", Modifier.weight(1f).fillMaxWidth(), max = 300.0,
                        unitFallback = "km/h", maxDiameter = secondary)
                    Instrument(state.ambient, "CONTEXTO", Modifier.weight(1f).fillMaxWidth(), maxDiameter = secondary,
                        contextPage = contextPage, onContextChange = changeContext)
                }
            }
            val right: @Composable () -> Unit = {
                SideCluster(geometry) {
                    Temperatures(state, Modifier.weight(1f).fillMaxWidth(), secondary)
                    Instrument(state.fuel, "COMBUSTÍVEL", Modifier.weight(1f).fillMaxWidth(), max = 100.0,
                        unitFallback = "%", fuel = true, maxDiameter = secondary)
                }
            }
            if (geometry.wide) Row(cluster, horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
                left()
                Instrument(state.rpm, "MOTOR", Modifier.width(motor).height(motor + caption), max = 10000.0,
                    unitFallback = "rpm", boost = state.boost, dominant = true, maxDiameter = motor)
                right()
            } else Column(cluster, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(gap)) {
                Instrument(state.rpm, "MOTOR", Modifier.width(motor).height(motor + caption), max = 10000.0,
                    unitFallback = "rpm", boost = state.boost, dominant = true, maxDiameter = motor)
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) { left(); right() }
            }
        } else if (geometry.wide) {
            Row(cluster, horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.Bottom) {
                Temperatures(state, Modifier.width(outer).height(outer + caption), outer)
                Instrument(state.speed, "VELOCIDADE", Modifier.width(secondary).height(secondary + caption),
                    max = 300.0, unitFallback = "km/h", maxDiameter = secondary)
                Instrument(state.rpm, "MOTOR", Modifier.width(motor).height(motor + caption), max = 10000.0,
                    unitFallback = "rpm", boost = state.boost, dominant = true, maxDiameter = motor)
                Instrument(state.ambient, "CONTEXTO", Modifier.width(secondary).height(secondary + caption),
                    maxDiameter = secondary, contextPage = contextPage, onContextChange = changeContext)
                Instrument(state.fuel, "COMBUSTÍVEL", Modifier.width(outer).height(outer + caption), max = 100.0,
                    unitFallback = "%", fuel = true, maxDiameter = outer)
            }
        } else Column(cluster, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(gap)) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                Temperatures(state, Modifier.width(secondary).height(secondary + caption), secondary)
                Instrument(state.speed, "VELOCIDADE", Modifier.width(secondary).height(secondary + caption),
                    max = 300.0, unitFallback = "km/h", maxDiameter = secondary)
            }
            Instrument(state.rpm, "MOTOR", Modifier.width(motor).height(motor + caption), max = 10000.0,
                unitFallback = "rpm", boost = state.boost, dominant = true, maxDiameter = motor)
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                Instrument(state.ambient, "CONTEXTO", Modifier.width(outer).height(outer + caption),
                    maxDiameter = outer, contextPage = contextPage, onContextChange = changeContext)
                Instrument(state.fuel, "COMBUSTÍVEL", Modifier.width(outer).height(outer + caption), max = 100.0,
                    unitFallback = "%", fuel = true, maxDiameter = outer)
            }
        }
    }
}

@Composable
private fun SideCluster(geometry: ClusterGeometry, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(Modifier.size(geometry.panelWidthDp.dp, geometry.panelHeightDp.dp)
        .background(DashboardSurface, RoundedCornerShape(12.dp))
        .border(1.dp, DashboardTrack.copy(alpha = .6f), RoundedCornerShape(12.dp))
        .padding((geometry.captionDp / 7f).dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(geometry.gapDp.dp), content = content)
}

private fun contextLabel(page: Int) = when (page) { 1 -> "RELÓGIO"; 2 -> "MÚSICA"; else -> "VIAGEM" }

@Composable
private fun Instrument(
    reading: InstrumentReading, title: String, modifier: Modifier = Modifier, max: Double = 1.0,
    unitFallback: String = "", contextPage: Int? = null, maxDiameter: Dp = 220.dp,
    onContextChange: (Int) -> Unit = {}, boost: InstrumentReading? = null,
    dominant: Boolean = false, fuel: Boolean = false
) {
    val displayed = animatedInstrumentReading(reading)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        BoxWithConstraints(Modifier.widthIn(max = maxDiameter).fillMaxWidth().aspectRatio(1f).background(DashboardSurface, CircleShape)
            .border(1.dp, DashboardTrack, CircleShape).semantics { contentDescription = "Mostrador: $title" }
            .then(if (contextPage != null) Modifier.clickable(onClickLabel = "Alterar modo do contexto") { onContextChange(1) } else Modifier),
            contentAlignment = Alignment.Center) {
            val valueText = displayed.displayValue?.removeSuffix(" ${reading.unit}") ?: "—"
            val gaugePadding = minOf(8.dp, maxWidth * .04f)
            val gaugeDiameter = (maxWidth - gaugePadding * 2f).coerceAtLeast(1.dp)
            val typography = DialSizing.typography(if (contextPage == null) gaugeDiameter.value * .9f else maxWidth.value,
                if (contextPage == 1) 5 else valueText.length, LocalDensity.current.fontScale)
            if (contextPage == null) GaugeCanvas(displayed.value, max, fuel = fuel, modifier = Modifier.fillMaxSize().padding(gaugePadding))
            if (contextPage == null) Box(Modifier.size(gaugeDiameter * .48f).background(DashboardSurface, CircleShape))
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier =
                if (contextPage == null) Modifier.width(maxWidth * .56f).padding(horizontal = 3.dp)
                else Modifier.padding(horizontal = 8.dp)) {
                if (contextPage != null) {
                    Text("‹ ${contextLabel(contextPage)} ›", color = DashboardCyan, fontSize = (typography.auxiliarySp + 1).sp, lineHeight = (typography.auxiliarySp + 3).sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    val contextReading = contextPage == 0
                    if (contextPage == 1) {
                        ContextClock(typography)
                    } else ReadingText(if (contextReading) displayed else null, if (contextReading) "°C" else "", typography,
                        if (contextReading) reading.displayValue else null)
                    Text(if (contextReading) reading.status else if (contextPage == 1) "Hora local" else "Mídia indisponível",
                        color = DashboardMuted, fontSize = typography.auxiliarySp.sp, lineHeight = (typography.auxiliarySp + 2).sp, textAlign = TextAlign.Center, maxLines = 2)
                    if (contextPage == 0) Text("Viagem indisponível", color = DashboardMuted, fontSize = typography.auxiliarySp.sp, lineHeight = (typography.auxiliarySp + 2).sp, textAlign = TextAlign.Center, maxLines = 1)
                } else if (dominant) {
                    Text("MOTOR", color = DashboardMuted, fontSize = (typography.auxiliarySp + 1).sp, lineHeight = (typography.auxiliarySp + 3).sp, fontWeight = FontWeight.Bold)
                    ReadingText(displayed, unitFallback, typography, reading.displayValue)
                } else {
                    ReadingText(displayed, unitFallback, typography, reading.displayValue)
                }
            }
            if (dominant && boost != null) {
                BoostInset(boost, Modifier.align(Alignment.BottomCenter)
                    .padding(bottom = maxWidth * .025f).size(maxWidth * .31f))
            }
        }
        Row(Modifier.padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = DashboardText, fontSize = 9.sp, lineHeight = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
        if (contextPage == null) {
            val statusSp = minOf(8f, maxDiameter.value * .065f / LocalDensity.current.fontScale)
            Text(if (boost != null) "${reading.status} · ${boost.status}" else reading.status,
                color = DashboardMuted, fontSize = statusSp.sp, lineHeight = (statusSp + 2).sp,
                textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}

@Composable
private fun BoostInset(reading: InstrumentReading, modifier: Modifier) {
    val displayed = animatedInstrumentReading(reading)
    BoxWithConstraints(modifier.background(DashboardSurface, CircleShape)
        .semantics { contentDescription = "Instrumento suplementar: BOOST" }, contentAlignment = Alignment.Center) {
        GaugeCanvas(displayed.value, maximum = 2.0, minimum = -1.0, showMarks = false,
            modifier = Modifier.fillMaxSize())
        val sizeSp = (maxWidth.value * .16f / LocalDensity.current.fontScale).coerceIn(6f, 11f)
        Column(Modifier.width(maxWidth * .67f).background(DashboardSurface, CircleShape),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text("BOOST", color = DashboardCyan, fontSize = (sizeSp * .64f).sp, lineHeight = (sizeSp * .64f + 1).sp)
            Text(displayed.displayValue?.removeSuffix(" bar") ?: "—", modifier = Modifier.clearAndSetSemantics {
                text = AnnotatedString(reading.displayValue ?: "—")
            }, color = DashboardText, fontSize = sizeSp.sp, lineHeight = (sizeSp + 1).sp,
                fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, maxLines = 1)
            Text("bar", color = DashboardMuted, fontSize = (sizeSp * .64f).sp, lineHeight = (sizeSp * .64f + 1).sp)
        }
    }
}

@Composable
private fun ContextClock(typography: DialTypography) {
    val clock by produceState(initialValue = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))) {
        while (true) {
            value = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
            delay(1_000)
        }
    }
    Text(clock, color = DashboardText, fontSize = typography.valueSp.sp, lineHeight = (typography.valueSp + 2).sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
}

@Composable
private fun ReadingText(reading: InstrumentReading?, unit: String, typography: DialTypography,
    accessibleValue: String? = reading?.displayValue) {
    val text = reading?.displayValue?.removeSuffix(" ${reading.unit}") ?: "—"
    val accessibleText = accessibleValue?.removeSuffix(" ${reading?.unit.orEmpty()}") ?: "—"
    Text(text, modifier = Modifier.clearAndSetSemantics { this.text = AnnotatedString(accessibleText) },
        color = DashboardText, fontSize = typography.valueSp.sp, lineHeight = (typography.valueSp + 2).sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, textAlign = TextAlign.Center, maxLines = 1)
    if (unit.isNotBlank()) Text(if (reading?.displayValue == null) "— $unit" else unit, color = DashboardCyan,
        fontSize = typography.unitSp.sp, lineHeight = (typography.unitSp + 2).sp)
}

@Composable
private fun GaugeCanvas(value: Double?, maximum: Double, modifier: Modifier = Modifier, fuel: Boolean = false,
    minimum: Double = 0.0, showMarks: Boolean = true) {
    Canvas(modifier) {
        val side = min(size.width, size.height)
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = side * .43f
        val stroke = 1.dp.toPx()
        val start = 135f
        val sweep = 270f
        drawCircle(DashboardMuted, radius * 1.1f, center, style = Stroke(stroke))
        drawArc(DashboardTrack, start, sweep, false, Offset(center.x - radius, center.y - radius), Size(radius * 2, radius * 2), style = Stroke(3.dp.toPx()))
        repeat(51) { tick ->
            val angle = Math.toRadians(start + tick * sweep.toDouble() / 50)
            val major = tick % 5 == 0
            val outer = Offset(center.x + cos(angle).toFloat() * radius, center.y + sin(angle).toFloat() * radius)
            val innerRadius = radius * if (major) .89f else .94f
            val inner = Offset(center.x + cos(angle).toFloat() * innerRadius, center.y + sin(angle).toFloat() * innerRadius)
            drawLine(DashboardText, inner, outer, stroke)
        }
        GaugeScale.fraction(value, minimum, maximum)?.let { fraction ->
            drawArc(DashboardCyan.copy(alpha = .35f), start, sweep * fraction, false, Offset(center.x - radius, center.y - radius), Size(radius * 2, radius * 2), style = Stroke(3.dp.toPx()))
            val angle = Math.toRadians((start + sweep * fraction).toDouble())
            val tip = Offset(center.x + cos(angle).toFloat() * radius * .82f, center.y + sin(angle).toFloat() * radius * .82f)
            drawLine(DashboardCyan, center, tip, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(DashboardCyan, 2.dp.toPx(), center)
        }
        val marks = if (fuel) listOf("E", "¼", "½", "¾", "F")
            else if (maximum == 10000.0) (0..10).map { it.toString() }
            else (0..6).map { (it * maximum / 6).toInt().toString() }
        if (showMarks) marks.forEachIndexed { index, mark ->
                val angle = Math.toRadians(start + index * sweep.toDouble() / (marks.size - 1))
                val point = Offset(center.x + cos(angle).toFloat() * radius * .78f, center.y + sin(angle).toFloat() * radius * .78f)
                drawContext.canvas.nativeCanvas.drawText(mark, point.x, point.y, android.graphics.Paint().apply {
                    color = android.graphics.Color.LTGRAY; textSize = side * .065f; textAlign = android.graphics.Paint.Align.CENTER; isAntiAlias = true
                })
        }
    }
}

@Composable
private fun Temperatures(state: PerformanceState, modifier: Modifier = Modifier, maxDiameter: Dp = 220.dp) {
    val oil = animatedInstrumentReading(state.oil)
    val coolant = animatedInstrumentReading(state.coolant)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        BoxWithConstraints(Modifier.widthIn(max = maxDiameter).fillMaxWidth().aspectRatio(1f).background(DashboardSurface, CircleShape)
            .semantics { contentDescription = "Mostrador: TEMPERATURAS" }, contentAlignment = Alignment.Center) {
            val typography = DialSizing.typography(maxWidth.value, 4, LocalDensity.current.fontScale)
            TemperatureCanvas(oil.value, coolant.value, Modifier.fillMaxSize().padding(7.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TemperatureValue("ÓLEO", oil, typography, state.oil)
                TemperatureValue("ÁGUA", coolant, typography, state.coolant)
            }
        }
        Text("TEMPERATURAS", Modifier.padding(top = 2.dp), color = DashboardText, fontSize = 9.sp, lineHeight = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, maxLines = 1)
    }
}

@Composable
private fun TemperatureValue(label: String, reading: InstrumentReading, typography: DialTypography,
    target: InstrumentReading = reading) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = DashboardCyan, fontSize = typography.auxiliarySp.sp, lineHeight = (typography.auxiliarySp + 2).sp, fontWeight = FontWeight.Bold)
        Text(reading.displayValue ?: "—", modifier = Modifier.clearAndSetSemantics { text = AnnotatedString(target.displayValue ?: "—") },
            color = DashboardText, fontSize = (typography.valueSp * .72f).sp,
            lineHeight = (typography.valueSp * .72f + 2).sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, maxLines = 1)
        Text(reading.status, color = DashboardMuted, fontSize = typography.auxiliarySp.sp, lineHeight = (typography.auxiliarySp + 2).sp, textAlign = TextAlign.Center, maxLines = 1)
    }
}

@Composable
private fun TemperatureCanvas(oil: Double?, coolant: Double?, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = min(size.width, size.height) * .42f
        val stroke = (min(size.width, size.height) * .035f).coerceIn(2.dp.toPx(), 7.dp.toPx())
        drawArc(DashboardTrack, 180f, 180f, false, Offset(center.x-radius, center.y-radius), Size(radius*2, radius*2), style=Stroke(stroke, cap=StrokeCap.Round))
        drawArc(DashboardTrack, 0f, 180f, false, Offset(center.x-radius, center.y-radius), Size(radius*2, radius*2), style=Stroke(stroke, cap=StrokeCap.Round))
        fun fillTemperature(reading: Double?, start: Float) {
            if (reading == null || !reading.isFinite()) return
            val fraction = ((reading - 50.0) / 100.0).coerceIn(0.0, 1.0)
            drawArc(DashboardCyan, start, 180f * fraction.toFloat(), false, Offset(center.x-radius, center.y-radius), Size(radius*2, radius*2), style=Stroke(stroke, cap=StrokeCap.Round))
        }
        fillTemperature(oil, 180f)
        fillTemperature(coolant, 0f)
    }
}
