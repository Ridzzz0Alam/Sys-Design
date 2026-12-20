package com.sysdesign.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sysdesign.app.R
import com.sysdesign.app.data.model.Topic
import com.sysdesign.app.ui.theme.LocalExtraColors
import com.sysdesign.app.ui.theme.LocalReduceMotion
import com.sysdesign.app.ui.theme.Palette
import com.sysdesign.app.ui.theme.accessibleAccent
import com.sysdesign.app.ui.theme.containerColor
import com.sysdesign.app.ui.theme.inkColor
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.TextStyle as DateTextStyle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun AppIcon(
    res: Int,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    size: Dp = 22.dp,
    contentDescription: String? = null,
) {
    Icon(painterResource(res), contentDescription = contentDescription, modifier = modifier.size(size), tint = tint)
}

/** Subtle architectural blueprint grid + soft radial accent glow behind every screen. */
@Composable
fun BlueprintBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val extra = LocalExtraColors.current
    val primary = MaterialTheme.colorScheme.primary
    val bg = MaterialTheme.colorScheme.background
    val onBg = MaterialTheme.colorScheme.onBackground
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.material3.LocalContentColor provides onBg,
    ) {
        Box(modifier.fillMaxSize().background(bg)) {
            Canvas(Modifier.fillMaxSize()) {
                val lineAlpha = if (extra.isDark) 0.28f else 0.35f
                val majorAlpha = if (extra.isDark) 0.45f else 0.55f
                val step = 28.dp.toPx()
                var col = 0
                var x = 0f
                while (x < size.width) {
                    val a = if (col % 4 == 0) majorAlpha else lineAlpha
                    drawLine(extra.grid.copy(alpha = a), Offset(x, 0f), Offset(x, size.height), 1f)
                    x += step
                    col++
                }
                var row = 0
                var y = 0f
                while (y < size.height) {
                    val a = if (row % 4 == 0) majorAlpha else lineAlpha
                    drawLine(extra.grid.copy(alpha = a), Offset(0f, y), Offset(size.width, y), 1f)
                    y += step
                    row++
                }
                // Subtle architectural highlight from top-left
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(primary.copy(alpha = if (extra.isDark) 0.09f else 0.06f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.05f),
                        radius = size.width * 0.9f,
                    ),
                )
            }
            content()
        }
    }
}

/** Consistent top header bar for secondary screens. */
@Composable
fun ScreenTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                AppIcon(R.drawable.ic_back, size = 20.dp, contentDescription = "Back")
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

/**
 * Elevated Blueprint 2.0 card with clipped touch ripples when [onClick] is supplied.
 */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    accent: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val border = BorderStroke(
        width = 1.dp,
        color = if (accent != null) accent.copy(alpha = 0.28f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
    )
    val body: @Composable () -> Unit = {
        Box {
            if (accent != null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0.12f)))),
                )
            }
            Column(Modifier.padding(contentPadding), content = content)
        }
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            border = border,
            shadowElevation = if (LocalExtraColors.current.isDark) 0.dp else 1.5.dp,
            content = body,
        )
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            border = border,
            shadowElevation = if (LocalExtraColors.current.isDark) 0.dp else 1.5.dp,
            content = body,
        )
    }
}

@Composable
fun TopicTag(topic: Topic, modifier: Modifier = Modifier, fullLabel: Boolean = false) {
    val ink = topic.inkColor()
    val bg = topic.containerColor()
    Text(
        text = if (fullLabel) topic.label else topic.tag,
        style = MaterialTheme.typography.labelSmall,
        color = ink,
        maxLines = 1,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, ink.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

/** Hand-drawn flickering flame. */
@Composable
fun AnimatedFlame(streak: Int, modifier: Modifier = Modifier, size: Dp = 44.dp) {
    val reduce = LocalReduceMotion.current
    val t = rememberInfiniteTransition(label = "flame")
    val flicker by t.animateFloat(
        initialValue = 0.94f, targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "flicker",
    )
    val sway by t.animateFloat(
        initialValue = -4f, targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "sway",
    )
    val lit = streak > 0
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val scaleY = if (reduce) 1f else flicker
        rotate(if (reduce) 0f else sway, pivot = Offset(w / 2, h)) {
            fun flame(widthFactor: Float, heightFactor: Float): Path = Path().apply {
                val top = h * (1 - heightFactor * scaleY)
                moveTo(w / 2, top)
                cubicTo(w * (0.5f + widthFactor), h * 0.45f, w * (0.5f + widthFactor * 0.9f), h * 0.95f, w / 2, h * 0.98f)
                cubicTo(w * (0.5f - widthFactor * 0.9f), h * 0.95f, w * (0.5f - widthFactor), h * 0.45f, w / 2, top)
                close()
            }
            if (lit) {
                drawPath(flame(0.42f, 0.95f), Brush.verticalGradient(listOf(Palette.Coral, Palette.Ember), startY = 0f, endY = h))
                drawPath(flame(0.26f, 0.62f), Brush.verticalGradient(listOf(Color(0xFFFFD166), Palette.Ember)))
                drawPath(flame(0.12f, 0.34f), Color(0xFFFFF4D6))
            } else {
                drawPath(flame(0.42f, 0.9f), Palette.Mist.copy(alpha = 0.45f))
            }
        }
    }
}

/** Circular progress with an animated sweep. */
@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    stroke: Dp = 10.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing), label = "ring")
    val track = LocalExtraColors.current.grid
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = stroke.toPx()
            val arc = Size(this.size.width - s, this.size.height - s)
            val tl = Offset(s / 2, s / 2)
            drawArc(track, 0f, 360f, false, tl, arc, style = Stroke(s))
            if (animated > 0.005f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * animated,
                    useCenter = false,
                    topLeft = tl,
                    size = arc,
                    style = Stroke(s, cap = StrokeCap.Round),
                )
            }
        }
        content()
    }
}

/** Confetti burst drawn on a Canvas. Changing [trigger] fires it again. */
@Composable
fun ConfettiBurst(trigger: Int, modifier: Modifier = Modifier) {
    if (LocalReduceMotion.current || trigger == 0) return
    val progress = remember(trigger) { Animatable(0f) }
    val pieces = remember(trigger) {
        val r = Random(trigger)
        val colors = listOf(Palette.Cyan, Palette.Ember, Palette.Mint, Palette.Coral, Palette.Violet)
        List(90) {
            val angle = r.nextDouble(-PI * 0.95, -PI * 0.05)
            val speed = r.nextDouble(0.6, 1.25).toFloat()
            Triple(Offset(cos(angle).toFloat() * speed, sin(angle).toFloat() * speed), colors[it % colors.size], r.nextFloat() * 360f)
        }
    }
    LaunchedEffect(trigger) { progress.animateTo(1f, tween(2200, easing = LinearEasing)) }
    Canvas(modifier.fillMaxSize()) {
        val p = progress.value
        if (p >= 1f) return@Canvas
        val origin = Offset(size.width / 2, size.height * 0.55f)
        pieces.forEach { (v, c, rot) ->
            val dist = size.height * 0.75f
            val x = origin.x + v.x * dist * p
            val y = origin.y + v.y * dist * p + (size.height * 0.9f) * p * p
            rotate(rot + p * 720f, pivot = Offset(x, y)) {
                drawRect(c.copy(alpha = 1f - p * 0.8f), topLeft = Offset(x - 6f, y - 3f), size = Size(12f, 6f))
            }
        }
    }
}

/** GitHub-style activity heatmap with month headers and a legend. */
@Composable
fun ActivityHeatmap(
    active: Set<Long>,
    frozen: Set<Long>,
    today: Long,
    modifier: Modifier = Modifier,
    weeks: Int = 16,
    showLegend: Boolean = true,
) {
    val on = MaterialTheme.colorScheme.primary
    val ice = LocalExtraColors.current.freeze
    val off = LocalExtraColors.current.grid.copy(alpha = if (LocalExtraColors.current.isDark) 0.85f else 0.7f)
    val todayDate = LocalDate.ofEpochDay(today)
    val lastColumnStart = today - (todayDate.dayOfWeek.value - 1)
    val firstDay = lastColumnStart - (weeks - 1) * 7L

    // Compute distinct month markers across the grid
    val months = remember(today, weeks) {
        val list = mutableListOf<String>()
        var lastMonth = -1
        for (w in 0 until weeks step 4) {
            val d = LocalDate.ofEpochDay(firstDay + w * 7L)
            if (d.monthValue != lastMonth) {
                list += d.month.getDisplayName(DateTextStyle.SHORT, Locale.getDefault()).uppercase()
                lastMonth = d.monthValue
            }
        }
        list
    }

    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            months.forEach { m ->
                Text(m, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(6.dp))
        Canvas(Modifier.fillMaxWidth().height(106.dp)) {
            val gap = 4.dp.toPx()
            val cell = minOf((size.width - gap * (weeks - 1)) / weeks, (size.height - gap * 6) / 7)
            val totalW = weeks * cell + (weeks - 1) * gap
            val startX = ((size.width - totalW) / 2f).coerceAtLeast(0f)
            for (w in 0 until weeks) {
                for (d in 0 until 7) {
                    val day = firstDay + w * 7 + d
                    if (day > today) continue
                    val color = when (day) {
                        in active -> on
                        in frozen -> ice
                        else -> off
                    }
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(startX + w * (cell + gap), d * (cell + gap)),
                        size = Size(cell, cell),
                        cornerRadius = CornerRadius(cell * 0.28f),
                    )
                }
            }
        }
        if (showLegend) {
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LegendDot(off, "Missed")
                LegendDot(ice, "Frozen")
                LegendDot(on, "Active")
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(9.dp).clip(RoundedCornerShape(3.dp)).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Vertical bar chart with value labels above bars and smooth spring growth. */
@Composable
fun BarChart(
    values: List<Pair<String, Float>>,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    max: Float? = null,
    valueSuffix: String = "",
) {
    val ink = accessibleAccent(color)
    val top = max ?: (values.maxOfOrNull { it.second }?.takeIf { it > 0 } ?: 1f)
    val baseline = LocalExtraColors.current.grid
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().height(152.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            values.forEachIndexed { i, (label, v) ->
                var started by remember(values) { mutableStateOf(false) }
                LaunchedEffect(values) { delay(50L * i); started = true }
                val frac by animateFloatAsState(
                    if (started) (v / top).coerceIn(0f, 1f) else 0f,
                    spring(dampingRatio = 0.72f),
                    label = "bar",
                )
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (v > 0f) "${v.roundToInt()}$valueSuffix" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = ink,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.BottomCenter) {
                        Box(
                            Modifier
                                .fillMaxWidth(0.78f)
                                .fillMaxHeight(frac.coerceAtLeast(if (v > 0f) 0.06f else 0.025f))
                                .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                                .background(
                                    if (v > 0f) Brush.verticalGradient(listOf(ink, color.copy(alpha = 0.45f)))
                                    else Brush.verticalGradient(listOf(baseline, baseline)),
                                ),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Explanation diagram: numbered architecture nodes connected by animated arrows. */
@Composable
fun FlowDiagram(steps: List<String>, accent: Color, modifier: Modifier = Modifier) {
    if (steps.isEmpty()) return
    val reduce = LocalReduceMotion.current
    val ink = accessibleAccent(accent)
    var shown by remember(steps) { mutableStateOf(if (reduce) steps.size else 0) }
    LaunchedEffect(steps) {
        if (!reduce) for (i in 1..steps.size) { delay(180); shown = i }
    }
    val t = rememberInfiniteTransition(label = "packet")
    val packet by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1100, easing = LinearEasing)), label = "packet")
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        steps.forEachIndexed { i, step ->
            AnimatedVisibility(visible = i < shown, enter = fadeIn(tween(240)) + slideInVertically { it / 3 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (i > 0) {
                        Canvas(Modifier.width(24.dp).height(24.dp)) {
                            val x = size.width / 2
                            drawLine(ink.copy(alpha = 0.5f), Offset(x, 0f), Offset(x, size.height - 6f), 2.5f, cap = StrokeCap.Round)
                            val arrow = Path().apply {
                                moveTo(x - 6f, size.height - 9f); lineTo(x, size.height); lineTo(x + 6f, size.height - 9f)
                            }
                            drawPath(arrow, ink, style = Stroke(2.5f, cap = StrokeCap.Round))
                            if (!reduce) drawCircle(ink, 4f, Offset(x, (size.height - 8f) * packet))
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = if (LocalExtraColors.current.isDark) 0.13f else 0.09f))
                            .border(1.dp, ink.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "%02d".format(i + 1),
                            style = MaterialTheme.typography.labelSmall,
                            color = ink,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ink.copy(alpha = 0.14f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            step,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

/** Animated network of nodes with packets travelling between them (onboarding art). */
@Composable
fun NodeNetworkArt(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "net")
    val phase by t.animateFloat(0f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "phase")
    val pulse by t.animateFloat(0.88f, 1.12f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulse")
    val nodes = listOf(Offset(0.18f, 0.30f), Offset(0.50f, 0.15f), Offset(0.82f, 0.32f), Offset(0.30f, 0.72f), Offset(0.70f, 0.75f), Offset(0.50f, 0.46f))
    val edges = listOf(0 to 5, 1 to 5, 2 to 5, 3 to 5, 4 to 5, 0 to 1, 1 to 2, 3 to 4)
    val colors = listOf(Palette.Cyan, Palette.Violet, Palette.Ember, Palette.Mint, Palette.Coral, Palette.Cyan)
    Canvas(modifier) {
        fun p(i: Int) = Offset(nodes[i].x * size.width, nodes[i].y * size.height)
        edges.forEachIndexed { k, (a, b) ->
            drawLine(Palette.Mist.copy(alpha = 0.45f), p(a), p(b), 3f)
            val f = (phase + k * 0.13f) % 1f
            drawCircle(colors[k % colors.size], 6f, p(a) + (p(b) - p(a)) * f)
        }
        nodes.indices.forEach { i ->
            val r = if (i == 5) 28f * pulse else 16f
            drawCircle(colors[i].copy(alpha = 0.2f), r * 1.7f, p(i))
            drawCircle(colors[i], r, p(i))
        }
    }
}

/** Fan of three tilted cards (onboarding art for the daily question). */
@Composable
fun CardStackArt(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "stack")
    val lift by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "lift")
    Canvas(modifier) {
        val w = size.width * 0.52f
        val h = size.height * 0.62f
        val c = Offset(size.width / 2, size.height / 2)
        listOf(-14f to Palette.Violet, 8f to Palette.Ember, 0f to Palette.Cyan).forEachIndexed { i, (angle, color) ->
            val dy = if (i == 2) -18f * lift else 0f
            rotate(angle, pivot = c) {
                drawRoundRect(color, Offset(c.x - w / 2, c.y - h / 2 + dy), Size(w, h), CornerRadius(28f))
                if (i == 2) {
                    repeat(3) { line ->
                        drawRoundRect(
                            Color.White.copy(alpha = 0.85f),
                            Offset(c.x - w / 2 + 28f, c.y - h / 2 + dy + 40f + line * 34f),
                            Size(w * (0.7f - line * 0.15f), 14f), CornerRadius(7f),
                        )
                    }
                    drawCircle(Color.White, 22f, Offset(c.x + w / 2 - 50f, c.y + h / 2 + dy - 50f))
                }
            }
        }
    }
}

@Composable
fun StatPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val ink = accessibleAccent(color)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ink.copy(alpha = 0.28f)),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(ink))
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = ink, maxLines = 1)
        }
    }
}

/** Loading placeholder with a moving sheen. */
@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "shimmer")
    val x by t.animateFloat(-1f, 2f, infiniteRepeatable(tween(1200, easing = LinearEasing)), label = "x")
    val base = LocalExtraColors.current.grid
    Box(
        modifier.clip(RoundedCornerShape(16.dp)).background(
            Brush.linearGradient(
                listOf(base, base.copy(alpha = 0.3f), base),
                start = Offset(x * 600f, 0f), end = Offset(x * 600f + 300f, 300f),
            ),
        ),
    )
}
