package com.sysdesign.app.ui.screens.question

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import com.sysdesign.app.data.content.QuestionBank
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sysdesign.app.R
import com.sysdesign.app.data.ProgressRepository
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.PracticeMode
import com.sysdesign.app.data.model.Topic
import com.sysdesign.app.domain.Days
import com.sysdesign.app.domain.Practice
import com.sysdesign.app.domain.Xp
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.ConfettiBurst
import com.sysdesign.app.ui.components.ScreenTopBar
import com.sysdesign.app.ui.components.SectionCard
import com.sysdesign.app.ui.components.TopicTag
import com.sysdesign.app.ui.theme.LocalExtraColors
import com.sysdesign.app.ui.theme.color
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class Result(val correct: Boolean, val xp: Int)

private val ResultsSaver = listSaver<SnapshotStateList<Result>, Int>(
    save = { list -> list.flatMap { listOf(if (it.correct) 1 else 0, it.xp) } },
    restore = { flat -> flat.chunked(2).map { (c, xp) -> Result(c == 1, xp) }.toMutableStateList() },
)

/**
 * Extra practice ([PracticeMode.PRACTICE]) or the mistakes queue ([PracticeMode.MISTAKES]),
 * played in rounds of [Practice.ROUND_SIZE] questions.
 */
@Composable
fun PracticeScreen(
    state: AppState,
    repository: ProgressRepository,
    mode: PracticeMode,
    initialTopic: Topic?,
    onBack: () -> Unit,
    onSwitchToPractice: () -> Unit,
    onOpenLearn: (String) -> Unit = {},
) {
    val today = Days.today()
    // Saveable, so opening "Read more" and coming back keeps the round where it was.
    var topic by rememberSaveable { mutableStateOf(initialTopic) }
    var roundNo by rememberSaveable { mutableIntStateOf(0) }
    // The round is fixed when it starts, so answering (which changes state) doesn't reshuffle it.
    val roundIds = rememberSaveable(roundNo, topic) {
        val questions = when (mode) {
            PracticeMode.PRACTICE -> Practice.round(state, today, topic, seed = System.nanoTime())
            PracticeMode.MISTAKES -> Practice.mistakes(state, today).take(Practice.ROUND_SIZE)
        }
        ArrayList(questions.map { it.id })
    }
    val round = remember(roundIds) { roundIds.mapNotNull { QuestionBank.byId[it] } }
    var index by rememberSaveable(roundIds) { mutableIntStateOf(0) }
    var chosen by rememberSaveable(roundIds, index) { mutableStateOf<Int?>(null) }
    var capped by rememberSaveable(roundIds, index) { mutableStateOf(false) }
    val results = rememberSaveable(roundIds, saver = ResultsSaver) { mutableStateListOf<Result>() }
    var confetti by remember { mutableIntStateOf(0) }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val finished = round.isNotEmpty() && results.size == round.size && chosen == null

    LaunchedEffect(chosen) {
        if (chosen != null) {
            delay(280)
            scroll.animateScrollTo(scroll.maxValue)
        } else {
            scroll.scrollTo(0)
        }
    }

    val title = if (mode == PracticeMode.MISTAKES) "Mistakes" else "Extra practice"

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ScreenTopBar(
                title = title,
                onBack = onBack,
                useCloseIcon = true,
                trailing = { round.getOrNull(index)?.takeIf { !finished }?.let { TopicTag(it.topic) } },
            )

            if (mode == PracticeMode.PRACTICE && results.isEmpty() && chosen == null) {
                TopicChips(selected = topic, enabled = state.settings.topics) { topic = it }
            }

            when {
                round.isEmpty() -> EmptyState(mode, onBack, onSwitchToPractice)
                finished -> Summary(
                    mode = mode,
                    results = results,
                    remainingMistakes = Practice.mistakes(state, today).size,
                    practiceXpLeft = (Xp.PRACTICE_DAILY_CAP - Practice.xpToday(state, today)).coerceAtLeast(0),
                    onAgain = { roundNo++ },
                    onSwitchToPractice = onSwitchToPractice,
                    onDone = onBack,
                )
                else -> {
                    val question = round[index]
                    val accent = question.topic.color()
                    val revealed = chosen != null

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            question.topic.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            "${index + 1} / ${round.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (results.size.toFloat()) / round.size },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                        trackColor = LocalExtraColors.current.grid,
                        drawStopIndicator = {},
                    )

                    key(question.id) {
                        SectionCard {
                            Text(question.prompt, style = MaterialTheme.typography.titleLarge)
                        }

                        question.options.forEachIndexed { i, option ->
                            OptionCard(
                                index = i,
                                text = option,
                                revealed = revealed,
                                isChosen = chosen == i,
                                isAnswer = question.answer == i,
                                appearDelay = 60L * (i + 1),
                                onClick = {
                                    if (chosen != null) return@OptionCard
                                    chosen = i
                                    val correct = i == question.answer
                                    haptics.performHapticFeedback(
                                        if (correct) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
                                    )
                                    scope.launch {
                                        val outcome = repository.answerPractice(question, i, mode)
                                        capped = outcome.capped
                                        results += Result(outcome.correct, outcome.xpGained)
                                    }
                                },
                            )
                        }

                        AnimatedVisibility(revealed, enter = fadeIn(tween(260)) + expandVertically(tween(360))) {
                            val correct = chosen == question.answer
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Spacer(Modifier.height(2.dp))
                                VerdictBanner(
                                    correct = correct,
                                    xpGained = results.getOrNull(index)?.xp ?: 0,
                                    note = when {
                                        correct && mode == PracticeMode.MISTAKES -> "Fixed! Out of your mistakes queue"
                                        !correct && mode == PracticeMode.MISTAKES -> "Still tricky. It stays in the queue"
                                        correct && capped -> "Correct · today's practice XP is maxed"
                                        else -> null
                                    },
                                )
                                ExplanationCard(question, accent)
                                ReadMoreCard(question, onOpenLearn)
                                Button(
                                    onClick = {
                                        val last = index == round.lastIndex
                                        if (last && results.all { it.correct }) confetti++
                                        if (!last) index++
                                        chosen = null
                                    },
                                    // Wait until the answer is saved, so the summary counts it.
                                    enabled = results.size > index,
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Text(if (index == round.lastIndex) "See results" else "Next question")
                                }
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

@Composable
private fun TopicChips(selected: Topic?, enabled: Set<Topic>, onSelect: (Topic?) -> Unit) {
    val topics = Topic.entries.filter { enabled.isEmpty() || it in enabled || it == selected }
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(selected = selected == null, onClick = { onSelect(null) }, label = { Text("All topics") })
        topics.forEach { t ->
            FilterChip(selected = selected == t, onClick = { onSelect(t) }, label = { Text(t.label) })
        }
    }
}

@Composable
private fun EmptyState(mode: PracticeMode, onBack: () -> Unit, onSwitchToPractice: () -> Unit) {
    val extra = LocalExtraColors.current
    SectionCard(accent = extra.correct) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            AppIcon(R.drawable.ic_check, tint = extra.correct, size = 36.dp)
            Spacer(Modifier.height(10.dp))
            Text(
                if (mode == PracticeMode.MISTAKES) "No mistakes to fix" else "Nothing to practise here",
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (mode == PracticeMode.MISTAKES) {
                    "Every question you got wrong has since been answered correctly. Wrong answers will show up here."
                } else {
                    "No questions match this topic yet. Try All topics."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            if (mode == PracticeMode.MISTAKES) {
                Button(onClick = onSwitchToPractice, shape = RoundedCornerShape(14.dp)) { Text("Extra practice instead") }
            } else {
                OutlinedButton(onClick = onBack, shape = RoundedCornerShape(14.dp)) { Text("Back") }
            }
        }
    }
}

@Composable
private fun Summary(
    mode: PracticeMode,
    results: List<Result>,
    remainingMistakes: Int,
    practiceXpLeft: Int,
    onAgain: () -> Unit,
    onSwitchToPractice: () -> Unit,
    onDone: () -> Unit,
) {
    val extra = LocalExtraColors.current
    val correct = results.count { it.correct }
    val xp = results.sumOf { it.xp }
    SectionCard(accent = if (correct == results.size) extra.correct else MaterialTheme.colorScheme.primary) {
        Text("ROUND COMPLETE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Text("$correct / ${results.size} correct", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        val detail = buildList {
            add("+$xp XP")
            if (mode == PracticeMode.MISTAKES) {
                add("$correct fixed")
                add(if (remainingMistakes == 0) "queue cleared" else "$remainingMistakes left in the queue")
            }
            if (practiceXpLeft == 0) add("practice XP maxed for today")
        }.joinToString(" · ")
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = onDone, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp)) {
            Text("Done")
        }
        val canContinue = mode == PracticeMode.PRACTICE || remainingMistakes > 0
        Button(
            onClick = if (canContinue) onAgain else onSwitchToPractice,
            modifier = Modifier.weight(1f).height(50.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            AppIcon(
                if (canContinue) R.drawable.ic_mistakes else R.drawable.ic_practice,
                tint = MaterialTheme.colorScheme.onPrimary,
                size = 16.dp,
            )
            Spacer(Modifier.width(6.dp))
            Text(if (canContinue) "Another round" else "Extra practice")
        }
    }
}
