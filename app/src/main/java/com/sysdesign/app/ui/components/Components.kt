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
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sysdesign.app.R
import com.sysdesign.app.data.model.Topic
import com.sysdesign.app.ui.theme.BentoStyle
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

/** Airy dot-grid notebook canvas (clean paper in light mode, calm midnight slate in dark mode). */
@Composable
fun BlueprintBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val extra = LocalExtraColors.current
    val bg = MaterialTheme.colorScheme.background
    val onBg = MaterialTheme.colorScheme.onBackground
    CompositionLocalProvider(LocalContentColor provides onBg) {
        Box(modifier.fillMaxSize().background(bg)) {
            Spacer(
                Modifier.fillMaxSize().drawWithCache {
                    // One dot on a small repeating tile: a single draw call per frame instead of ~1000 circles.
                    val step = 22.dp.toPx().roundToInt().coerceAtLeast(1)
                    val tile = ImageBitmap(step, step)
                    androidx.compose.ui.graphics.Canvas(tile).drawCircle(
                        Offset(step / 2f, step / 2f),
                        1.1.dp.toPx(),
                        Paint().apply { color = extra.dot.copy(alpha = if (extra.isDark) 0.45f else 0.55f) },
                    )
                    val dots = ShaderBrush(ImageShader(tile, TileMode.Repeated, TileMode.Repeated))
                    onDrawBehind { drawRect(dots) }
                },
            )
            content()
        }
    }
}

/** Clean minimal top header bar for secondary screens. */
@Composable
fun ScreenTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    useCloseIcon: Boolean = false,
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
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)),
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                AppIcon(
                    if (useCloseIcon) R.drawable.ic_close else R.drawable.ic_back,
                    size = 18.dp,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    contentDescription = if (useCloseIcon) "Close" else "Back",
                )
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
 * Clean elevated card. When [accent] is supplied, draws a subtle vertical left stripe
 * (matching unit headers and quiz feedback cards) rather than a heavy top gradient.
 */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    accent: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val extra = LocalExtraColors.current
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    val stripeColor = accent?.let { accessibleAccent(it) }

    val body: @Composable () -> Unit = {
        // The stripe is drawn rather than laid out: measuring it with IntrinsicSize.Min cut off
        // the last row of any wrapping chips (FlowRow) inside the card.
        val stripe = if (stripeColor == null) Modifier else {
            Modifier
                .drawBehind { drawRect(stripeColor, size = Size(3.5.dp.toPx(), size.height)) }
                .padding(start = 3.5.dp)
        }
        Column(Modifier.fillMaxWidth().then(stripe).padding(contentPadding), content = content)
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            border = border,
            shadowElevation = if (extra.isDark) 0.dp else 1.dp,
            content = body,
        )
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            border = border,
            shadowElevation = if (extra.isDark) 0.dp else 1.dp,
            content = body,
        )
    }
}

/** Soft pastel bento tile (mint, blue, yellow, lavender, sky, rose). */
@Composable
fun BentoCard(
    style: BentoStyle,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    val border = BorderStroke(1.dp, style.border)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = style.container,
            border = border,
            shadowElevation = 0.dp,
        ) {
            Column(Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = style.container,
            border = border,
            shadowElevation = 0.dp,
        ) {
            Column(Modifier.padding(contentPadding), content = content)
        }
    }
}

/** Crisp white (or dark elevated) mini-card nested inside a pastel [BentoCard]. */
@Composable
fun BentoInnerCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val extra = LocalExtraColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
        shadowElevation = if (extra.isDark) 0.dp else 1.dp,
    ) {
        Column(Modifier.padding(contentPadding), content = content)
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
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

/** Subtle flickering streak flame. */
@Composable
fun AnimatedFlame(streak: Int, modifier: Modifier = Modifier, size: Dp = 44.dp) {
    val reduce = LocalReduceMotion.current
    val t = rememberInfiniteTransition(label = "flame")
    val flicker by t.animateFloat(
        initialValue = 0.95f, targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(480, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "flicker",
    )
    val sway by t.animateFloat(
        initialValue = -3f, targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "sway",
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

/** Clean circular progress ring with animated sweep. */
@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    stroke: Dp = 10.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = LocalExtraColors.current.grid,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(850, easing = FastOutSlowInEasing), label = "ring")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = stroke.toPx()
            val arc = Size(this.size.width - s, this.size.height - s)
            val tl = Offset(s / 2, s / 2)
            drawArc(trackColor, 0f, 360f, false, tl, arc, style = Stroke(s))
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
        val colors = listOf(Palette.Cobalt, Palette.Ember, Palette.Mint, Palette.Coral, Palette.Violet)
        List(80) {
            val angle = r.nextDouble(-PI * 0.95, -PI * 0.05)
            val speed = r.nextDouble(0.6, 1.2).toFloat()
            Triple(Offset(cos(angle).toFloat() * speed, sin(angle).toFloat() * speed), colors[it % colors.size], r.nextFloat() * 360f)
        }
    }
    LaunchedEffect(trigger) { progress.animateTo(1f, tween(2100, easing = LinearEasing)) }
    Canvas(modifier.fillMaxSize()) {
        val p = progress.value
        if (p >= 1f) return@Canvas
        val origin = Offset(size.width / 2, size.height * 0.55f)
        pieces.forEach { (v, c, rot) ->
            val dist = size.height * 0.72f
            val x = origin.x + v.x * dist * p
            val y = origin.y + v.y * dist * p + (size.height * 0.9f) * p * p
            rotate(rot + p * 720f, pivot = Offset(x, y)) {
                drawRect(c.copy(alpha = 1f - p * 0.8f), topLeft = Offset(x - 6f, y - 3f), size = Size(12f, 6f))
            }
        }
    }
}

/** Clean activity heatmap with month headers and a legend. */
@Composable
fun ActivityHeatmap(
    active: Set<Long>,
    frozen: Set<Long>,
    today: Long,
    modifier: Modifier = Modifier,
    weeks: Int = 16,
    showLegend: Boolean = true,
) {
    val on = LocalExtraColors.current.correct
    val ice = LocalExtraColors.current.freeze
    val off = LocalExtraColors.current.grid.copy(alpha = if (LocalExtraColors.current.isDark) 0.9f else 0.75f)
    val todayDate = LocalDate.ofEpochDay(today)
    val lastColumnStart = today - (todayDate.dayOfWeek.value - 1)
    val firstDay = lastColumnStart - (weeks - 1) * 7L

    val months = remember(today, weeks) {
        val list = mutableListOf<String>()
        var lastMonth = -1
        for (w in 0 until weeks step 4) {
            val d = LocalDate.ofEpochDay(firstDay + w * 7L)
            if (d.monthValue != lastMonth) {
                list += d.month.getDisplayName(DateTextStyle.SHORT, Locale.getDefault())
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
        Canvas(Modifier.fillMaxWidth().height(104.dp)) {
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

/** Clean vertical bar chart: soft muted bars for earlier items, vibrant accent on the latest item. */
@Composable
fun BarChart(
    values: List<Pair<String, Float>>,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    max: Float? = null,
    valueSuffix: String = "",
    highlightLast: Boolean = true,
) {
    val extra = LocalExtraColors.current
    val ink = accessibleAccent(color)
    val mutedBar = if (color == MaterialTheme.colorScheme.primary) extra.barMuted else color.copy(alpha = if (extra.isDark) 0.38f else 0.35f)
    val top = max ?: (values.maxOfOrNull { it.second }?.takeIf { it > 0 } ?: 1f)
    val baseline = extra.grid

    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().height(142.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            values.forEachIndexed { i, (label, v) ->
                var started by remember(values) { mutableStateOf(false) }
                LaunchedEffect(values) { delay(40L * i); started = true }
                val frac by animateFloatAsState(
                    if (started) (v / top).coerceIn(0f, 1f) else 0f,
                    spring(dampingRatio = 0.78f),
                    label = "bar",
                )
                val isHighlighted = highlightLast && i == values.lastIndex
                val barColor = when {
                    v <= 0f -> baseline
                    isHighlighted -> ink
                    else -> mutedBar
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (v > 0f) "${v.roundToInt()}$valueSuffix" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isHighlighted) ink else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(5.dp))
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.BottomCenter) {
                        Box(
                            Modifier
                                .fillMaxWidth(0.72f)
                                .fillMaxHeight(frac.coerceAtLeast(if (v > 0f) 0.07f else 0.03f))
                                .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                .background(barColor),
                        )
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isHighlighted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Explanation diagram: clean bordered architecture nodes connected by crisp directional arrows. */
@Composable
fun FlowDiagram(steps: List<String>, accent: Color, modifier: Modifier = Modifier) {
    if (steps.isEmpty()) return
    val reduce = LocalReduceMotion.current
    val ink = accessibleAccent(accent)
    var shown by remember(steps) { mutableStateOf(if (reduce) steps.size else 0) }
    LaunchedEffect(steps) {
        if (!reduce) for (i in 1..steps.size) { delay(130); shown = i }
    }
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        steps.forEachIndexed { i, step ->
            AnimatedVisibility(visible = i < shown, enter = fadeIn(tween(200)) + slideInVertically { it / 4 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (i > 0) {
                        Canvas(Modifier.width(24.dp).height(20.dp)) {
                            val x = size.width / 2
                            drawLine(ink.copy(alpha = 0.55f), Offset(x, 0f), Offset(x, size.height - 5f), 2.dp.toPx(), cap = StrokeCap.Round)
                            val arrow = Path().apply {
                                moveTo(x - 5f, size.height - 8f); lineTo(x, size.height - 1f); lineTo(x + 5f, size.height - 8f)
                            }
                            drawPath(arrow, ink, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, ink.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "%02d".format(i + 1),
                            style = MaterialTheme.typography.labelSmall,
                            color = ink,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ink.copy(alpha = 0.11f))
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

/** Animated network of nodes (onboarding art). */
@Composable
fun NodeNetworkArt(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "net")
    val phase by t.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "phase")
    val pulse by t.animateFloat(0.92f, 1.08f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "pulse")
    val nodes = listOf(Offset(0.18f, 0.30f), Offset(0.50f, 0.15f), Offset(0.82f, 0.32f), Offset(0.30f, 0.72f), Offset(0.70f, 0.75f), Offset(0.50f, 0.46f))
    val edges = listOf(0 to 5, 1 to 5, 2 to 5, 3 to 5, 4 to 5, 0 to 1, 1 to 2, 3 to 4)
    val colors = listOf(Palette.Cobalt, Palette.Violet, Palette.Ember, Palette.Mint, Palette.Ice, Palette.Cobalt)
    Canvas(modifier) {
        fun p(i: Int) = Offset(nodes[i].x * size.width, nodes[i].y * size.height)
        edges.forEachIndexed { k, (a, b) ->
            drawLine(Palette.Mist.copy(alpha = 0.4f), p(a), p(b), 2.5f)
            val f = (phase + k * 0.13f) % 1f
            drawCircle(colors[k % colors.size], 5.5f, p(a) + (p(b) - p(a)) * f)
        }
        nodes.indices.forEach { i ->
            val r = if (i == 5) 26f * pulse else 15f
            drawCircle(colors[i].copy(alpha = 0.16f), r * 1.65f, p(i))
            drawCircle(colors[i], r, p(i))
        }
    }
}

/** Fan of three tilted cards (onboarding art). */
@Composable
fun CardStackArt(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "stack")
    val lift by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "lift")
    Canvas(modifier) {
        val w = size.width * 0.52f
        val h = size.height * 0.62f
        val c = Offset(size.width / 2, size.height / 2)
        listOf(-12f to Palette.Violet, 7f to Palette.Emerald, 0f to Palette.Cobalt).forEachIndexed { i, (angle, color) ->
            val dy = if (i == 2) -14f * lift else 0f
            rotate(angle, pivot = c) {
                drawRoundRect(color, Offset(c.x - w / 2, c.y - h / 2 + dy), Size(w, h), CornerRadius(26f))
                if (i == 2) {
                    repeat(3) { line ->
                        drawRoundRect(
                            Color.White.copy(alpha = 0.85f),
                            Offset(c.x - w / 2 + 28f, c.y - h / 2 + dy + 40f + line * 34f),
                            Size(w * (0.7f - line * 0.15f), 14f), CornerRadius(7f),
                        )
                    }
                    drawCircle(Color.White, 20f, Offset(c.x + w / 2 - 48f, c.y + h / 2 + dy - 48f))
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = ink, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Loading placeholder with a gentle sheen. */
@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "shimmer")
    val x by t.animateFloat(-1f, 2f, infiniteRepeatable(tween(1200, easing = LinearEasing)), label = "x")
    val base = LocalExtraColors.current.grid
    Box(
        modifier.clip(RoundedCornerShape(16.dp)).background(
            Brush.linearGradient(
                listOf(base, base.copy(alpha = 0.35f), base),
                start = Offset(x * 600f, 0f), end = Offset(x * 600f + 300f, 300f),
            ),
        ),
    )
}
