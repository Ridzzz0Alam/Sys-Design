package com.sysdesign.app.ui.screens.question

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sysdesign.app.R
import com.sysdesign.app.data.ProgressRepository
import com.sysdesign.app.data.content.QuestionBank
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.Difficulty
import com.sysdesign.app.data.model.Question
import com.sysdesign.app.domain.DailyPicker
import com.sysdesign.app.domain.Days
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.ConfettiBurst
import com.sysdesign.app.ui.components.FlowDiagram
import com.sysdesign.app.ui.components.ScreenTopBar
import com.sysdesign.app.ui.components.SectionCard
import com.sysdesign.app.ui.components.TopicTag
import com.sysdesign.app.ui.navigation.Dest
import com.sysdesign.app.ui.theme.LocalExtraColors
import com.sysdesign.app.ui.theme.color
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

@Composable
fun QuestionScreen(
    state: AppState,
    repository: ProgressRepository,
    reviewQuestionId: String? = null,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit = {},
    onOpenLearn: (String) -> Unit = {},
) {
    val today = Days.today()
    val isReview = reviewQuestionId != null
    val reviewRecord = remember(reviewQuestionId, state.answers) {
        if (reviewQuestionId != null) state.answers.lastOrNull { it.questionId == reviewQuestionId } else null
    }
    val question = remember(reviewQuestionId, today) {
        if (reviewQuestionId != null) {
            QuestionBank.byId[reviewQuestionId] ?: DailyPicker.questionFor(state, today)
        } else {
            DailyPicker.questionFor(state, today)
        }
    }
    val existing = if (isReview) reviewRecord else state.answers.firstOrNull { it.day == today }
    var chosen by remember(question.id) { mutableStateOf(existing?.chosen) }
    var justAnswered by remember(question.id) { mutableStateOf(false) }
    var xpGained by remember(question.id) { mutableIntStateOf(0) }
    var milestone by remember(question.id) { mutableStateOf<Int?>(null) }
    var confetti by remember { mutableIntStateOf(0) }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val accent = question.topic.color()
    val revealed = chosen != null

    val entrance = remember(question.id) { Animatable(0f) }
    LaunchedEffect(question.id) {
        entrance.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow))
    }

    // Smoothly scroll down to reveal explanation & diagram when the user answers.
    LaunchedEffect(justAnswered) {
        if (justAnswered) {
            delay(280)
            scroll.animateScrollTo(scroll.maxValue)
        }
    }

    val headerTitle = if (isReview && reviewRecord != null) {
        "Review · " + Days.date(reviewRecord.day).format(DateTimeFormatter.ofPattern("d MMM"))
    } else if (isReview) {
        "Review question"
    } else {
        "Daily Question"
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ScreenTopBar(
                title = headerTitle,
                onBack = onBack,
                useCloseIcon = !isReview,
                trailing = { TopicTag(question.topic) },
            )

            SectionCard(
                modifier = Modifier.graphicsLayer {
                    alpha = entrance.value
                    translationY = (1f - entrance.value) * 44f
                },
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        question.topic.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    DifficultyPill(question.difficulty)
                }
                Spacer(Modifier.height(8.dp))
                Text(question.prompt, style = MaterialTheme.typography.titleLarge)
            }

            question.options.forEachIndexed { i, option ->
                OptionCard(
                    index = i,
                    text = option,
                    revealed = revealed,
                    isChosen = chosen == i,
                    isAnswer = question.answer == i,
                    appearDelay = if (isReview) 0L else 80L * (i + 1),
                    onClick = {
                        if (revealed || isReview) return@OptionCard
                        chosen = i
                        justAnswered = true
                        val correct = i == question.answer
                        haptics.performHapticFeedback(if (correct) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
                        scope.launch {
                            val outcome = repository.answer(question, i)
                            xpGained = outcome.xpGained
                            milestone = outcome.milestone
                            if (outcome.correct || outcome.milestone != null) confetti++
                        }
                    },
                )
            }

            AnimatedVisibility(revealed, enter = fadeIn(tween(260)) + expandVertically(tween(360))) {
                val extra = LocalExtraColors.current
                val correct = chosen == question.answer

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Spacer(Modifier.height(2.dp))
                    VerdictBanner(correct = correct, xpGained = xpGained)

                    milestone?.let { m ->
                        SectionCard(accent = extra.flame) {
                            Text("$m-day streak milestone!", style = MaterialTheme.typography.titleLarge, color = extra.flame)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Bonus XP and a streak freeze have been added to your account.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    ExplanationCard(question, accent, chosen = chosen)
                    ReadMoreCard(question, onOpenLearn)

                    if (!isReview) {
                        SectionCard(contentPadding = PaddingValues(14.dp)) {
                            Text("KEEP THE MOMENTUM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { onNavigate(Dest.CARDS) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    AppIcon(R.drawable.ic_cards, tint = MaterialTheme.colorScheme.primary, size = 16.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Flashcards")
                                }
                                OutlinedButton(
                                    onClick = { onNavigate(Dest.GAMES) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    AppIcon(R.drawable.ic_games, tint = MaterialTheme.colorScheme.primary, size = 16.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Mini-Games")
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { onNavigate(if (correct) Dest.practice(question.topic) else Dest.MISTAKES) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                AppIcon(
                                    if (correct) R.drawable.ic_practice else R.drawable.ic_mistakes,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    size = 16.dp,
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (correct) "Practise more ${question.topic.label}" else "Fix it in the mistakes queue")
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        ConfettiBurst(confetti)
    }
}

/** Left-striped feedback card (matches UI Design 2.jpg & 8.jpg). */
@Composable
internal fun VerdictBanner(correct: Boolean, xpGained: Int, note: String? = null) {
    val extra = LocalExtraColors.current
    val verdictColor = if (correct) extra.correct else extra.wrong
    SectionCard(
        accent = verdictColor,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(
                if (correct) R.drawable.ic_check else R.drawable.ic_close,
                tint = verdictColor,
                size = 18.dp,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                if (correct) "NICE!" else "NOT QUITE",
                style = MaterialTheme.typography.labelSmall,
                color = verdictColor,
                modifier = Modifier.weight(1f),
            )
            if (xpGained > 0) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (correct) extra.correctContainer else extra.wrongContainer,
                ) {
                    Text(
                        "+$xpGained XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = verdictColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            note ?: if (correct) "Spot on — solid architectural call." else "Close — review the breakdown below.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Subtle difficulty tier pill (Core / Senior / Staff). */
@Composable
internal fun DifficultyPill(difficulty: Difficulty) {
    val extra = LocalExtraColors.current
    val style = when (difficulty) {
        Difficulty.CORE -> extra.bentoMint
        Difficulty.SENIOR -> extra.bentoBlue
        Difficulty.STAFF -> extra.bentoLavender
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = style.container,
        border = BorderStroke(1.dp, style.border),
    ) {
        Text(
            difficulty.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = style.accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

/** The explanation, targeted "why not your choice?" note, expandable per-option breakdown, and request-flow diagram. */
@Composable
internal fun ExplanationCard(question: Question, accent: Color, chosen: Int? = null) {
    val extra = LocalExtraColors.current
    var showAllOptions by remember(question.id) { mutableStateOf(false) }
    val wrongChosenNote = remember(question.id, chosen) {
        if (chosen != null && chosen != question.answer) question.optionNotes.getOrNull(chosen) else null
    }

    SectionCard(accent = accent) {
        if (wrongChosenNote != null && chosen != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = extra.wrongContainer,
                border = BorderStroke(1.dp, extra.wrong.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        "WHY NOT OPTION ${'A' + chosen}?",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.wrong,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        wrongChosenNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        Text("ARCHITECTURE BREAKDOWN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Text(question.explanation, style = MaterialTheme.typography.bodyLarge)

        if (question.optionNotes.size == question.options.size) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showAllOptions = !showAllOptions }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (showAllOptions) "HIDE ALL OPTION TRADE-OFFS" else "COMPARE ALL ${question.options.size} OPTIONS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                AppIcon(
                    if (showAllOptions) R.drawable.ic_arrow_up else R.drawable.ic_arrow_down,
                    tint = MaterialTheme.colorScheme.primary,
                    size = 16.dp,
                )
            }
            AnimatedVisibility(showAllOptions) {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    question.options.forEachIndexed { i, opt ->
                        val isRight = i == question.answer
                        val badgeColor = if (isRight) extra.correct else MaterialTheme.colorScheme.onSurfaceVariant
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                            Surface(
                                shape = CircleShape,
                                color = if (isRight) extra.correctContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.padding(top = 2.dp).size(20.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        "${'A' + i}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeColor,
                                    )
                                }
                            }
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    opt,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isRight) extra.correct else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    question.optionNotes[i],
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (question.diagram.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text("REQUEST FLOW", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            FlowDiagram(question.diagram, accent)
        }
    }
}

@Composable
internal fun OptionCard(
    index: Int,
    text: String,
    revealed: Boolean,
    isChosen: Boolean,
    isAnswer: Boolean,
    appearDelay: Long,
    onClick: () -> Unit,
) {
    val extra = LocalExtraColors.current
    val highlight = revealed && (isAnswer || isChosen)
    val target = when {
        revealed && isAnswer -> extra.correct
        revealed && isChosen -> extra.wrong
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
    }
    val container = when {
        revealed && isAnswer -> extra.correctContainer
        revealed && isChosen -> extra.wrongContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val border by animateColorAsState(target, tween(300), label = "border")
    val bg by animateColorAsState(container, tween(300), label = "bg")
    val shake = remember { Animatable(0f) }
    var visible by remember { mutableStateOf(appearDelay == 0L) }
    LaunchedEffect(Unit) {
        if (appearDelay > 0L) {
            delay(appearDelay)
            visible = true
        }
    }
    val appear by animateFloatAsState(if (visible) 1f else 0f, spring(dampingRatio = 0.75f), label = "appear")
    val pop by animateFloatAsState(
        if (revealed && isAnswer) 1.015f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pop",
    )

    LaunchedEffect(revealed) {
        if (revealed && isChosen && !isAnswer) {
            for (x in listOf(14f, -12f, 9f, -6f, 3f, 0f)) shake.animateTo(x, tween(45))
        }
    }

    Surface(
        onClick = onClick,
        enabled = !revealed,
        modifier = Modifier
            .fillMaxWidth()
            .scale(pop)
            .alpha(if (revealed && !highlight) 0.58f else appear)
            .graphicsLayer {
                translationX = shake.value
                translationY = (1f - appear) * 28f
            },
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(if (highlight) 2.dp else 1.dp, border),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = if (highlight) target else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(30.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    when {
                        revealed && isAnswer -> AppIcon(R.drawable.ic_check, tint = Color.White, size = 16.dp)
                        revealed && isChosen -> AppIcon(R.drawable.ic_close, tint = Color.White, size = 16.dp)
                        else -> Text(
                            ('A' + index).toString(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        }
    }
}
