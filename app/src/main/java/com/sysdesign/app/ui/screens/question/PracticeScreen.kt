package com.sysdesign.app.ui.screens.question

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sysdesign.app.R
import com.sysdesign.app.data.ProgressRepository
import com.sysdesign.app.data.content.LearnLibrary
import com.sysdesign.app.data.content.QuestionBank
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.Difficulty
import com.sysdesign.app.data.model.PracticeMode
import com.sysdesign.app.data.model.Topic
import com.sysdesign.app.domain.Days
import com.sysdesign.app.domain.MistakeStage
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
 * Extra practice ([PracticeMode.PRACTICE]), a focused Learn topic quiz ([learnNodeId] != null),
 * or the spaced-repetition review queue ([PracticeMode.MISTAKES]).
 */
@Composable
fun PracticeScreen(
    state: AppState,
    repository: ProgressRepository,
    mode: PracticeMode,
    initialTopic: Topic?,
    learnNodeId: String? = null,
    onBack: () -> Unit,
    onSwitchToPractice: () -> Unit,
    onOpenLearn: (String) -> Unit = {},
) {
    val today = Days.today()
    val learnNode = remember(learnNodeId) { learnNodeId?.let { LearnLibrary.byId[it] } }
    // Saveable, so opening "Read more" and coming back keeps the round where it was.
    var topic by rememberSaveable { mutableStateOf(initialTopic) }
    var difficulty by rememberSaveable { mutableStateOf<Difficulty?>(null) }
    var roundNo by rememberSaveable { mutableIntStateOf(0) }

    // Capture the review stage per question at the start of a Mistakes round so verdict copy stays accurate.
    val initialStages = remember(roundNo, topic, difficulty, learnNodeId) {
        if (mode == PracticeMode.MISTAKES) {
            Practice.dueReviews(state, today).associate { it.question.id to it.stage }
        } else {
            emptyMap()
        }
    }

    // The round is fixed when it starts, so answering (which changes state) doesn't reshuffle it.
    val roundIds = rememberSaveable(roundNo, topic, difficulty, learnNodeId) {
        val questions = when {
            learnNodeId != null -> Practice.forLearnNode(state, today, learnNodeId, seed = System.nanoTime())
            mode == PracticeMode.PRACTICE -> Practice.round(state, today, topic, seed = System.nanoTime(), difficulty = difficulty)
            else -> Practice.mistakes(state, today).take(Practice.ROUND_SIZE)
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

    val title = when {
        learnNode != null -> "Quiz · ${learnNode.title}"
        mode == PracticeMode.MISTAKES -> "Review queue"
        else -> "Extra practice"
    }

    val upcoming = remember(state, today) {
        if (mode == PracticeMode.MISTAKES) Practice.upcomingReviews(state, today) else emptyList()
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
                title = title,
                onBack = onBack,
                useCloseIcon = true,
                trailing = { round.getOrNull(index)?.takeIf { !finished }?.let { TopicTag(it.topic) } },
            )

            if (mode == PracticeMode.PRACTICE && learnNodeId == null && results.isEmpty() && chosen == null) {
                TopicChips(selected = topic, enabled = state.settings.topics) { topic = it }
                DifficultyChips(selected = difficulty) { difficulty = it }
            }

            when {
                round.isEmpty() -> EmptyState(
                    mode = mode,
                    upcomingCount = upcoming.size,
                    nextDueInDays = upcoming.firstOrNull()?.let { (it.dueDay - today).coerceAtLeast(1) },
                    onBack = onBack,
                    onSwitchToPractice = onSwitchToPractice,
                )
                finished -> Summary(
                    mode = mode,
                    learnNodeId = learnNode?.id,
                    learnNodeTitle = learnNode?.title,
                    lessonCompleted = learnNode != null && learnNode.id in state.completedLessons,
                    lessonAlreadyRewarded = learnNode != null && learnNode.id in state.rewardedLessons,
                    results = results,
                    remainingMistakes = Practice.mistakes(state, today).size,
                    upcomingMistakes = upcoming.size,
                    practiceXpLeft = (Xp.PRACTICE_DAILY_CAP - Practice.xpToday(state, today)).coerceAtLeast(0),
                    onCompleteLesson = {
                        val id = learnNode?.id ?: return@Summary
                        scope.launch {
                            if (id !in state.completedLessons) {
                                repository.toggleLessonCompleted(id)
                                confetti++
                            }
                        }
                    },
                    onAgain = { roundNo++ },
                    onSwitchToPractice = onSwitchToPractice,
                    onDone = onBack,
                )
                else -> {
                    val question = round[index]
                    val accent = question.topic.color()
                    val revealed = chosen != null
                    val stage = initialStages[question.id]

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                question.topic.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            if (stage != null) {
                                StagePill(stage)
                            }
                        }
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
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                DifficultyPill(question.difficulty)
                            }
                            Spacer(Modifier.height(6.dp))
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
                                        correct && mode == PracticeMode.MISTAKES -> when (stage) {
                                            MistakeStage.CHECK_14D -> "Graduated! Mastered out of your review cycle."
                                            MistakeStage.CHECK_3D -> "Locked in! Final retention check scheduled in 14 days."
                                            else -> "Fixed! Scheduled for a 3-day retention check."
                                        }
                                        !correct && mode == PracticeMode.MISTAKES -> "Reset — stays at the front of your review queue."
                                        correct && capped -> "Correct · today's practice XP is maxed"
                                        else -> null
                                    },
                                )
                                ExplanationCard(question, accent, chosen = chosen)
                                if (learnNodeId == null) {
                                    ReadMoreCard(question, onOpenLearn)
                                }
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
private fun StagePill(stage: MistakeStage) {
    val extra = LocalExtraColors.current
    val (bg, border, fg) = when (stage) {
        MistakeStage.NEEDS_FIX -> Triple(extra.wrongContainer, extra.wrong.copy(alpha = 0.35f), extra.wrong)
        MistakeStage.CHECK_3D -> Triple(extra.bentoYellow.container, extra.bentoYellow.border, extra.bentoYellow.accent)
        MistakeStage.CHECK_14D -> Triple(extra.bentoMint.container, extra.bentoMint.border, extra.bentoMint.accent)
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Text(
            stage.badge,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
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
private fun DifficultyChips(selected: Difficulty?, onSelect: (Difficulty?) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(selected = selected == null, onClick = { onSelect(null) }, label = { Text("All levels") })
        Difficulty.entries.forEach { d ->
            FilterChip(selected = selected == d, onClick = { onSelect(d) }, label = { Text(d.label) })
        }
    }
}

@Composable
private fun EmptyState(
    mode: PracticeMode,
    upcomingCount: Int,
    nextDueInDays: Long?,
    onBack: () -> Unit,
    onSwitchToPractice: () -> Unit,
) {
    val extra = LocalExtraColors.current
    SectionCard(accent = extra.correct) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            AppIcon(R.drawable.ic_check, tint = extra.correct, size = 36.dp)
            Spacer(Modifier.height(10.dp))
            Text(
                if (mode == PracticeMode.MISTAKES) "Review queue clear" else "Nothing matches this filter",
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                when {
                    mode == PracticeMode.MISTAKES && upcomingCount > 0 -> {
                        val nextTxt = if (nextDueInDays == 1L) "tomorrow" else "in $nextDueInDays days"
                        "All caught up for today! $upcomingCount retention ${if (upcomingCount == 1) "check" else "checks"} scheduled (3d / 14d SRS) — next due $nextTxt."
                    }
                    mode == PracticeMode.MISTAKES -> {
                        "Every question you missed has been fixed and mastered. Future wrong answers appear here with 3-day and 14-day retention checks."
                    }
                    else -> {
                        "No questions match this topic and difficulty combination. Try switching to All levels."
                    }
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
    learnNodeId: String?,
    learnNodeTitle: String?,
    lessonCompleted: Boolean,
    lessonAlreadyRewarded: Boolean,
    results: List<Result>,
    remainingMistakes: Int,
    upcomingMistakes: Int,
    practiceXpLeft: Int,
    onCompleteLesson: () -> Unit,
    onAgain: () -> Unit,
    onSwitchToPractice: () -> Unit,
    onDone: () -> Unit,
) {
    val extra = LocalExtraColors.current
    val correct = results.count { it.correct }
    val xp = results.sumOf { it.xp }
    val passedLearnQuiz = learnNodeId != null && results.isNotEmpty() && correct * 100 / results.size >= 60

    SectionCard(accent = if (correct == results.size) extra.correct else MaterialTheme.colorScheme.primary) {
        Text(
            if (learnNodeId != null) "TOPIC CHECK COMPLETE" else "ROUND COMPLETE",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Text("$correct / ${results.size} correct", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        val detail = buildList {
            add("+$xp XP")
            if (mode == PracticeMode.MISTAKES) {
                add("$correct cleared")
                add(if (remainingMistakes == 0) "due queue cleared" else "$remainingMistakes still due")
                if (upcomingMistakes > 0) add("$upcomingMistakes scheduled later")
            }
            if (practiceXpLeft == 0) add("practice XP maxed for today")
        }.joinToString(" · ")
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (learnNodeId != null && learnNodeTitle != null && passedLearnQuiz && !lessonCompleted) {
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onCompleteLesson,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(13.dp),
            ) {
                AppIcon(R.drawable.ic_check, tint = MaterialTheme.colorScheme.onPrimary, size = 16.dp)
                Spacer(Modifier.width(6.dp))
                Text(
                    if (lessonAlreadyRewarded) "Mark $learnNodeTitle learned"
                    else "Mark learned · +${Xp.LESSON_COMPLETED} XP",
                )
            }
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = onDone, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp)) {
            Text(if (learnNodeId != null) "Back to lesson" else "Done")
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
