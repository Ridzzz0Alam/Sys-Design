package com.sysdesign.app.ui.screens.cards

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sysdesign.app.R
import com.sysdesign.app.data.ProgressRepository
import com.sysdesign.app.data.content.FlashcardDeck
import com.sysdesign.app.data.content.Glossary
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.Flashcard
import com.sysdesign.app.data.model.Topic
import com.sysdesign.app.domain.Days
import com.sysdesign.app.domain.Srs
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.BentoCard
import com.sysdesign.app.ui.components.ConfettiBurst
import com.sysdesign.app.ui.components.ScreenTopBar
import com.sysdesign.app.ui.components.SectionCard
import com.sysdesign.app.ui.components.TopicTag
import com.sysdesign.app.ui.components.openExternalUrl
import com.sysdesign.app.ui.theme.LocalExtraColors
import com.sysdesign.app.ui.theme.color
import com.sysdesign.app.ui.theme.inkColor
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Holds a study session so it survives rotation. "Again" cards return to the end of the queue. */
class FlashcardSessionViewModel(private val repository: ProgressRepository) : ViewModel() {
    val queue = mutableStateListOf<Flashcard>()
    var sessionTitle by mutableStateOf("Daily Review")
        private set
    var reviewed by mutableIntStateOf(0)
        private set
    var total by mutableIntStateOf(0)
        private set
    /** Monotonic counter so even a 1-card "Again" re-queue resets animations cleanly. */
    var turn by mutableIntStateOf(0)
        private set
    var active by mutableStateOf(false)
        private set

    fun startDaily(state: AppState) {
        startWith(Srs.session(state, Days.today()), "Daily Review")
    }

    fun startTopic(state: AppState, topic: Topic) {
        startWith(Srs.topicSession(state, topic, Days.today()), topic.label)
    }

    private fun startWith(cards: List<Flashcard>, title: String) {
        queue.clear()
        queue.addAll(cards)
        sessionTitle = title
        total = queue.size
        reviewed = 0
        turn++
        active = true
    }

    fun grade(quality: Int) {
        val card = queue.removeFirstOrNull() ?: return
        viewModelScope.launch { repository.reviewCard(card.id, quality) }
        if (quality == Srs.AGAIN) queue.add(card) else reviewed++
        turn++
    }

    fun end() {
        active = false
        queue.clear()
    }
}

@Composable
fun FlashcardsScreen(state: AppState, repository: ProgressRepository) {
    val vm: FlashcardSessionViewModel = viewModel { FlashcardSessionViewModel(repository) }
    AnimatedContent(
        vm.active,
        transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
        label = "cards",
    ) { inSession ->
        if (inSession) {
            SessionView(state, vm)
        } else {
            DeckOverview(
                state = state,
                onStartDaily = { vm.startDaily(state) },
                onStartTopic = { topic -> vm.startTopic(state, topic) },
            )
        }
    }
}

@Composable
private fun DeckOverview(
    state: AppState,
    onStartDaily: () -> Unit,
    onStartTopic: (Topic) -> Unit,
) {
    val today = Days.today()
    val todayCount = remember(state, today) { Srs.session(state, today).size }
    val totalMastered = remember(state) { Topic.entries.sumOf { Srs.mastered(state, it) } }
    val totalCards = FlashcardDeck.all.size

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column {
            Text("Flashcards", style = MaterialTheme.typography.headlineMedium)
            Text(
                "$totalMastered/$totalCards mastered · Spaced repetition (SM-2)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        val extra = LocalExtraColors.current
        BentoCard(style = extra.bentoLavender, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("DAILY QUEUE", style = MaterialTheme.typography.labelSmall, color = extra.bentoLavender.accent)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (todayCount == 0) extra.correctContainer else MaterialTheme.colorScheme.surface,
                ) {
                    Text(
                        if (todayCount == 0) "ALL CAUGHT UP" else "$todayCount DUE",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (todayCount == 0) extra.correct else extra.bentoLavender.accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                if (todayCount == 0) "You're all caught up today" else "$todayCount cards ready for review",
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (todayCount == 0) "Tap any topic below for an extra focused drill."
                else "Tap a card to flip it, then grade honestly or swipe left/right.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onStartDaily,
                enabled = todayCount > 0,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(13.dp),
            ) {
                Text(if (todayCount > 0) "Start daily session" else "Come back tomorrow")
            }
        }

        Text(
            "DRILL BY TOPIC",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Topic.entries.forEach { topic ->
            val total = remember(topic) { FlashcardDeck.all.count { it.topic == topic } }
            val seen = remember(state, topic) { Srs.seen(state, topic) }
            val mastered = remember(state, topic) { Srs.mastered(state, topic) }
            val animated by animateFloatAsState(seen.toFloat() / total.coerceAtLeast(1), tween(700), label = "seen")
            val ink = topic.inkColor()

            SectionCard(
                onClick = { onStartTopic(topic) },
                contentPadding = PaddingValues(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(topic.color()))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(topic.label, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "$mastered mastered · $seen/$total seen",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = topic.color().copy(alpha = 0.14f),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Drill", style = MaterialTheme.typography.labelSmall, color = ink)
                            AppIcon(R.drawable.ic_chevron_right, tint = ink, size = 14.dp)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { animated },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = ink,
                    trackColor = LocalExtraColors.current.grid,
                    drawStopIndicator = {},
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SessionView(state: AppState, vm: FlashcardSessionViewModel) {
    val card = vm.queue.firstOrNull()
    val today = Days.today()
    var flipped by remember(card?.id, vm.turn) { mutableStateOf(false) }
    var confetti by remember { mutableIntStateOf(0) }
    val extra = LocalExtraColors.current
    LaunchedEffect(card == null) { if (card == null && vm.reviewed > 0) confetti++ }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ScreenTopBar(
                title = vm.sessionTitle,
                onBack = { vm.end() },
                useCloseIcon = true,
                trailing = {
                    Text(
                        "${vm.reviewed} / ${vm.total}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { if (vm.total == 0) 1f else vm.reviewed.toFloat() / vm.total },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                trackColor = extra.grid,
                drawStopIndicator = {},
            )
            Spacer(Modifier.height(20.dp))

            if (card == null) {
                Spacer(Modifier.weight(1f))
                SectionCard(accent = extra.correct) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(56.dp).clip(CircleShape).background(extra.correctContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            AppIcon(R.drawable.ic_check, tint = extra.correct, size = 28.dp)
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("Session complete", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${vm.reviewed} cards reviewed",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = { vm.end() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                        ) { Text("Back to decks") }
                    }
                }
                Spacer(Modifier.weight(1f))
            } else {
                // Card stack area with subtle next-card depth peek
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (vm.queue.size > 1) {
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp)
                                .graphicsLayer {
                                    scaleX = 0.94f
                                    scaleY = 0.94f
                                    translationY = 26f
                                    alpha = 0.55f
                                },
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        ) {}
                    }
                    AnimatedContent(
                        targetState = card to vm.turn,
                        transitionSpec = { (fadeIn(tween(200)) + scaleIn(initialScale = 0.94f)) togetherWith fadeOut(tween(120)) },
                        contentKey = { (c, t) -> "${c.id}_$t" },
                        label = "card",
                        modifier = Modifier.fillMaxSize(),
                    ) { (c, turn) ->
                        SwipeCard(
                            card = c,
                            turn = turn,
                            flipped = flipped,
                            onFlip = { flipped = !flipped },
                            onGrade = { q -> vm.grade(q) },
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Bottom grading bar: reveal first, then 4 equal-width interval pills
                val schedule = state.cards[card.id]
                AnimatedContent(
                    targetState = flipped,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                    label = "gradebar",
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                ) { isFlipped ->
                    if (!isFlipped) {
                        Button(
                            onClick = { flipped = true },
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Text("Reveal answer", style = MaterialTheme.typography.titleMedium)
                        }
                    } else {
                        Row(
                            Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            GradePill(
                                label = "Again",
                                interval = Srs.previewIntervalLabel(schedule, Srs.AGAIN, today),
                                fg = extra.wrong,
                                bg = extra.wrongContainer,
                                modifier = Modifier.weight(1f),
                                onClick = { vm.grade(Srs.AGAIN) },
                            )
                            GradePill(
                                label = "Hard",
                                interval = Srs.previewIntervalLabel(schedule, Srs.HARD, today),
                                fg = extra.flame,
                                bg = extra.flameContainer,
                                modifier = Modifier.weight(1f),
                                onClick = { vm.grade(Srs.HARD) },
                            )
                            GradePill(
                                label = "Good",
                                interval = Srs.previewIntervalLabel(schedule, Srs.GOOD, today),
                                fg = MaterialTheme.colorScheme.primary,
                                bg = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.weight(1f),
                                onClick = { vm.grade(Srs.GOOD) },
                            )
                            GradePill(
                                label = "Easy",
                                interval = Srs.previewIntervalLabel(schedule, Srs.EASY, today),
                                fg = extra.correct,
                                bg = extra.correctContainer,
                                modifier = Modifier.weight(1f),
                                onClick = { vm.grade(Srs.EASY) },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
        ConfettiBurst(confetti)
    }
}

@Composable
private fun GradePill(
    label: String,
    interval: String,
    fg: Color,
    bg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.4f)),
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(interval, style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.85f), maxLines = 1)
        }
    }
}

/** A card that flips in 3D on tap and can be flung left (again) or right (good). */
@Composable
private fun SwipeCard(
    card: Flashcard,
    turn: Int,
    flipped: Boolean,
    onFlip: () -> Unit,
    onGrade: (Int) -> Unit,
) {
    val rotation by animateFloatAsState(if (flipped) 180f else 0f, tween(420, easing = FastOutSlowInEasing), label = "flip")
    val offsetX = remember(card.id, turn) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val extra = LocalExtraColors.current
    val accent = card.topic.color()
    val ink = card.topic.inkColor()

    val swipeTint = when {
        offsetX.value > 50f -> extra.correct.copy(alpha = (offsetX.value / 420f).coerceIn(0f, 0.28f))
        offsetX.value < -50f -> extra.wrong.copy(alpha = (abs(offsetX.value) / 420f).coerceIn(0f, 0.28f))
        else -> Color.Transparent
    }

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = offsetX.value
                rotationZ = offsetX.value / 34f
            }
            .pointerInput(card.id, turn) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            val v = offsetX.value
                            if (abs(v) > size.width * 0.26f) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                offsetX.animateTo(if (v > 0) size.width * 1.4f else -size.width * 1.4f, tween(200))
                                onGrade(if (v > 0) Srs.GOOD else Srs.AGAIN)
                            } else {
                                offsetX.animateTo(0f, spring(dampingRatio = 0.65f))
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch { offsetX.animateTo(0f, spring(dampingRatio = 0.65f)) }
                    },
                ) { change, drag ->
                    change.consume()
                    scope.launch { offsetX.snapTo(offsetX.value + drag) }
                }
            }
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onFlip),
    ) {
        Surface(
            Modifier.fillMaxSize(),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.35f)),
            shadowElevation = if (extra.isDark) 0.dp else 4.dp,
        ) {
            Box(Modifier.fillMaxSize().background(swipeTint)) {
                if (rotation <= 90f) {
                    Column(
                        Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            TopicTag(card.topic, fullLabel = true)
                            Text("TERM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            card.term,
                            style = MaterialTheme.typography.displaySmall,
                            color = ink,
                            textAlign = TextAlign.Start,
                        )
                        Text(
                            "Tap anywhere on the card to flip",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    // Back face: counter-rotate so text isn't mirrored.
                    Column(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f }
                            .padding(24.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                card.term.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            TopicTag(card.topic)
                        }
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                                .verticalScroll(rememberScrollState()),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(card.definition, style = MaterialTheme.typography.headlineSmall)
                        }
                        Glossary.forCard(card)?.let { term ->
                            LearnMoreLink(term.source, ink) { openExternalUrl(context, term.url) }
                            Spacer(Modifier.height(16.dp))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("← swipe: again", style = MaterialTheme.typography.labelSmall, color = extra.wrong)
                            Text("swipe: good →", style = MaterialTheme.typography.labelSmall, color = extra.correct)
                        }
                    }
                }

                // Swipe feedback badge
                if (abs(offsetX.value) > 75f) {
                    val right = offsetX.value > 0
                    val badgeColor = if (right) extra.correct else extra.wrong
                    Surface(
                        modifier = Modifier
                            .align(if (right) Alignment.TopStart else Alignment.TopEnd)
                            .padding(18.dp)
                            .graphicsLayer { if (rotation > 90f) rotationY = 180f },
                        shape = RoundedCornerShape(10.dp),
                        color = badgeColor,
                    ) {
                        Text(
                            if (right) "GOOD" else "AGAIN",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Small link on the back of a card. Only this pill opens the page; the rest of the card still flips and swipes. */
@Composable
private fun LearnMoreLink(source: String, tint: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "Learn more · $source",
                style = MaterialTheme.typography.labelLarge,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            AppIcon(R.drawable.ic_external, tint = tint, size = 16.dp)
        }
    }
}
