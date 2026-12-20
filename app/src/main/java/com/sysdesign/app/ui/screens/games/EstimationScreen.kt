package com.sysdesign.app.ui.screens.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sysdesign.app.R
import com.sysdesign.app.data.ProgressRepository
import com.sysdesign.app.data.content.EstimationContent
import com.sysdesign.app.data.model.EstimationProblem
import com.sysdesign.app.data.model.GameType
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.ConfettiBurst
import com.sysdesign.app.ui.components.ScreenTopBar
import com.sysdesign.app.ui.components.SectionCard
import com.sysdesign.app.ui.screens.question.OptionCard
import com.sysdesign.app.ui.screens.question.VerdictBanner
import com.sysdesign.app.ui.theme.LocalExtraColors
import com.sysdesign.app.ui.theme.Palette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val ESTIMATION_ROUNDS = 5

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstimationGameScreen(repository: ProgressRepository, onBack: () -> Unit) {
    var sessionSeed by remember { mutableIntStateOf(0) }
    val problems = remember(sessionSeed) { EstimationContent.all.shuffled().take(ESTIMATION_ROUNDS) }
    var index by remember(sessionSeed) { mutableIntStateOf(0) }
    var chosen by remember(sessionSeed, index) { mutableStateOf<Int?>(null) }
    var correctCount by remember(sessionSeed) { mutableIntStateOf(0) }
    var score by remember(sessionSeed) { mutableIntStateOf(0) }
    var startedAt by remember(sessionSeed) { mutableLongStateOf(System.currentTimeMillis()) }
    var finished by remember(sessionSeed) { mutableStateOf(false) }
    var confetti by remember { mutableIntStateOf(0) }
    var showCheatSheet by remember { mutableStateOf(false) }

    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val extra = LocalExtraColors.current

    LaunchedEffect(chosen) {
        if (chosen != null) {
            delay(260)
            scroll.animateScrollTo(scroll.maxValue)
        } else {
            scroll.scrollTo(0)
        }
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
                title = "Capacity Math",
                onBack = onBack,
                useCloseIcon = true,
                trailing = {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showCheatSheet = true },
                        shape = RoundedCornerShape(50),
                        color = extra.bentoTeal.container,
                        border = BorderStroke(1.dp, extra.bentoTeal.border),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            AppIcon(R.drawable.ic_learn, size = 14.dp, tint = extra.bentoTeal.accent)
                            Text(
                                "CHEAT SHEET",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.bentoTeal.accent,
                            )
                        }
                    }
                },
            )

            if (finished) {
                EstimationSummary(
                    correctCount = correctCount,
                    total = problems.size,
                    score = score,
                    onOpenCheatSheet = { showCheatSheet = true },
                    onPlayAgain = { sessionSeed++ },
                    onDone = onBack,
                )
            } else {
                val problem = problems[index]
                val revealed = chosen != null

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = extra.bentoBlue.container,
                        border = BorderStroke(1.dp, extra.bentoBlue.border),
                    ) {
                        Text(
                            problem.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.bentoBlue.accent,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        "${index + 1} / ${problems.size} · $score pts",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                LinearProgressIndicator(
                    progress = { (index + if (revealed) 1 else 0).toFloat() / problems.size },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                    color = Palette.Emerald,
                    trackColor = extra.grid,
                    drawStopIndicator = {},
                )

                key(problem.id) {
                    SectionCard {
                        Text(problem.prompt, style = MaterialTheme.typography.titleLarge)
                    }

                    GivensBox(problem)

                    problem.options.forEachIndexed { i, option ->
                        OptionCard(
                            index = i,
                            text = option,
                            revealed = revealed,
                            isChosen = chosen == i,
                            isAnswer = problem.answer == i,
                            appearDelay = 55L * (i + 1),
                            onClick = {
                                if (revealed) return@OptionCard
                                chosen = i
                                val isRight = i == problem.answer
                                haptics.performHapticFeedback(
                                    if (isRight) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
                                )
                                if (isRight) {
                                    correctCount++
                                    score += 20
                                }
                            },
                        )
                    }

                    AnimatedVisibility(revealed, enter = fadeIn(tween(240)) + expandVertically(tween(320))) {
                        val isRight = chosen == problem.answer
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            VerdictBanner(
                                correct = isRight,
                                xpGained = 0,
                                note = if (isRight) {
                                    "Right order of magnitude — +20 pts."
                                } else {
                                    "Off by a factor — walk through the shortcut math below."
                                },
                            )

                            SectionCard(accent = Palette.Emerald) {
                                Text(
                                    "STEP-BY-STEP MATH",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Palette.Emerald,
                                )
                                Spacer(Modifier.height(10.dp))
                                problem.steps.forEachIndexed { sIdx, step ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Text(
                                            "${sIdx + 1}. ",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                                            color = Palette.Emerald,
                                        )
                                        Text(
                                            step,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 13.sp,
                                                lineHeight = 19.sp,
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    "ARCHITECTURAL TAKEAWAY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    problem.takeaway,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            Button(
                                onClick = {
                                    if (index == problems.lastIndex) {
                                        finished = true
                                        if (correctCount >= 4) confetti++
                                        val elapsed = (System.currentTimeMillis() - startedAt).coerceAtLeast(1000L)
                                        scope.launch {
                                            repository.recordGame(GameType.ESTIMATE, score.coerceAtLeast(10), elapsed)
                                        }
                                    } else {
                                        index++
                                        chosen = null
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text(if (index == problems.lastIndex) "See results" else "Next estimate")
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        ConfettiBurst(confetti)
    }

    if (showCheatSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCheatSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            NumbersCheatSheetContent(onClose = { showCheatSheet = false })
        }
    }
}

@Composable
private fun GivensBox(problem: EstimationProblem) {
    val extra = LocalExtraColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, extra.bentoBlue.accent.copy(alpha = 0.35f)),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(extra.bentoBlue.accent))
                Text(
                    "GIVENS",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.bentoBlue.accent,
                )
            }
            Spacer(Modifier.height(8.dp))
            problem.givens.forEach { given ->
                Text(
                    "• $given",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun EstimationSummary(
    correctCount: Int,
    total: Int,
    score: Int,
    onOpenCheatSheet: () -> Unit,
    onPlayAgain: () -> Unit,
    onDone: () -> Unit,
) {
    val extra = LocalExtraColors.current
    SectionCard(accent = if (correctCount >= 4) extra.correct else Palette.Cobalt) {
        Text("DRILL COMPLETE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        Text(
            "$correctCount / $total estimates nailed",
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            when {
                correctCount == total -> "Sharp mental math — ready for any whiteboard sizing question."
                correctCount >= 3 -> "Solid order-of-magnitude intuition. Review the cheat sheet to lock in the rest."
                else -> "Keep 10⁵ sec/day and 1M/day ≈ 12 QPS handy — another round will make it second nature."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = extra.bentoTeal.container,
            border = BorderStroke(1.dp, extra.bentoTeal.border),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Score recorded", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("$score pts", style = MaterialTheme.typography.titleMedium, color = extra.bentoTeal.accent)
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onPlayAgain,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
        ) { Text("Play another 5 rounds") }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onOpenCheatSheet,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
            ) { Text("Cheat sheet") }
            OutlinedButton(
                onClick = onDone,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
            ) { Text("Done") }
        }
    }
}

@Composable
fun NumbersCheatSheetContent(onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("INTERVIEW REFERENCE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text("Numbers to Know", style = MaterialTheme.typography.headlineSmall)
            }
            OutlinedButton(onClick = onClose, shape = RoundedCornerShape(50), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                Text("Close")
            }
        }

        EstimationContent.cheatSheet.forEach { group ->
            SectionCard(contentPadding = PaddingValues(14.dp)) {
                Text(group.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                group.rows.forEachIndexed { idx, row ->
                    if (idx > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 7.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(row.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            if (row.note.isNotBlank()) {
                                Text(row.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            row.value,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}
