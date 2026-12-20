package com.sysdesign.app.ui.screens.games

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sysdesign.app.R
import com.sysdesign.app.data.ProgressRepository
import com.sysdesign.app.data.content.FlashcardDeck
import com.sysdesign.app.data.content.GameContent
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.BottleneckScenario
import com.sysdesign.app.data.model.Flashcard
import com.sysdesign.app.data.model.FlowPuzzle
import com.sysdesign.app.data.model.GameType
import com.sysdesign.app.domain.stats
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.BentoCard
import com.sysdesign.app.ui.components.BentoInnerCard
import com.sysdesign.app.ui.components.ConfettiBurst
import com.sysdesign.app.ui.components.ScreenTopBar
import com.sysdesign.app.ui.components.SectionCard
import com.sysdesign.app.ui.navigation.Dest
import com.sysdesign.app.ui.theme.BentoStyle
import com.sysdesign.app.ui.theme.LocalExtraColors
import com.sysdesign.app.ui.theme.Palette
import com.sysdesign.app.ui.theme.accessibleAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ───────────────────────────── Hub ─────────────────────────────

@Composable
fun GamesScreen(state: AppState, onNavigate: (String) -> Unit) {
    val stats = remember(state) { state.stats() }
    val doneCount = stats.gamesDoneToday.size
    val totalGames = GameType.entries.size
    val extra = LocalExtraColors.current

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Daily games", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "First run of each game every day earns full XP.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = if (doneCount == totalGames) extra.correctContainer else MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    "$doneCount/$totalGames TODAY",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (doneCount == totalGames) extra.correct else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        GameCard(
            type = GameType.MATCH,
            blurb = "Pair 5 system design terms with their definitions against the clock.",
            meta = "5 PAIRS · TIMED",
            bento = extra.bentoBlue,
            done = stats.gamesDoneToday,
            best = stats.bestScores,
        ) { onNavigate(Dest.MATCH) }

        GameCard(
            type = GameType.ORDER,
            blurb = "Arrange the steps of a real request lifecycle into the right order.",
            meta = "6 STEPS · TAP OR ARROWS",
            bento = extra.bentoLavender,
            done = stats.gamesDoneToday,
            best = stats.bestScores,
        ) { onNavigate(Dest.ORDER) }

        GameCard(
            type = GameType.BOTTLENECK,
            blurb = "Inspect production symptoms and spot what's choking the system.",
            meta = "5 ROUNDS · 20S EACH",
            bento = extra.bentoYellow,
            done = stats.gamesDoneToday,
            best = stats.bestScores,
        ) { onNavigate(Dest.BOTTLENECK) }

        GameCard(
            type = GameType.ESTIMATE,
            blurb = "Back-of-the-envelope QPS, storage, RAM, and latency sizing with a cheat sheet.",
            meta = "5 ROUNDS · CHEAT SHEET",
            bento = extra.bentoTeal,
            done = stats.gamesDoneToday,
            best = stats.bestScores,
        ) { onNavigate(Dest.ESTIMATE) }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun GameCard(
    type: GameType,
    blurb: String,
    meta: String,
    bento: BentoStyle,
    done: Set<GameType>,
    best: Map<GameType, Int>,
    onClick: () -> Unit,
) {
    val extra = LocalExtraColors.current
    val completed = type in done

    BentoCard(style = bento, modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(meta, style = MaterialTheme.typography.labelSmall, color = bento.accent, modifier = Modifier.weight(1f))
            if (completed) {
                Surface(shape = RoundedCornerShape(50), color = extra.correctContainer) {
                    Row(
                        Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        AppIcon(R.drawable.ic_check, tint = extra.correct, size = 13.dp)
                        Text("DONE", style = MaterialTheme.typography.labelSmall, color = extra.correct)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(type.label, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        Text(blurb, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        BentoInnerCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "Best score: ${best[type] ?: "—"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (completed) "Play again" else "Play now",
                        style = MaterialTheme.typography.labelMedium,
                        color = bento.accent,
                    )
                    AppIcon(R.drawable.ic_chevron_right, tint = bento.accent, size = 16.dp)
                }
            }
        }
    }
}

// ───────────────────────────── Shared bits ─────────────────────────────

@Composable
private fun TimerChip(text: String, color: Color = MaterialTheme.colorScheme.primary) {
    val ink = accessibleAccent(color)
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, ink.copy(alpha = 0.35f)),
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(R.drawable.ic_timer, tint = ink, size = 16.dp)
            Spacer(Modifier.width(5.dp))
            Text(text, style = MaterialTheme.typography.labelMedium, color = ink)
        }
    }
}

@Composable
private fun ColumnScope.ResultPanel(score: Int, detail: String, onAgain: () -> Unit, onBack: () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val pop by animateFloatAsState(if (shown) 1f else 0.7f, spring(dampingRatio = 0.5f), label = "pop")
    Spacer(Modifier.weight(1f))
    SectionCard(accent = MaterialTheme.colorScheme.primary) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("FINAL SCORE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(
                "$score",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.scale(pop),
            )
            Spacer(Modifier.height(4.dp))
            Text(detail, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                ) { Text("Done") }
                Button(
                    onClick = onAgain,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                ) { Text("Play again") }
            }
        }
    }
    Spacer(Modifier.weight(1f))
}

private fun formatSeconds(ms: Long) = "%d.%ds".format(ms / 1000, (ms % 1000) / 100)

// ───────────────────────────── Match the term ─────────────────────────────

class MatchViewModel : ViewModel() {
    var round by mutableIntStateOf(0)
        private set
    var pairs: List<Flashcard> = emptyList()
        private set
    var definitions: List<Flashcard> = emptyList()
        private set
    val matched = mutableStateListOf<String>()
    var mistakes by mutableIntStateOf(0)
    var startedAt by mutableLongStateOf(0L)
    var finishedMillis by mutableLongStateOf(-1L)

    init { newRound() }

    fun newRound() {
        pairs = FlashcardDeck.all.shuffled().take(5)
        definitions = pairs.shuffled()
        matched.clear()
        mistakes = 0
        startedAt = System.currentTimeMillis()
        finishedMillis = -1L
        round++
    }

    fun score(): Int {
        val seconds = (finishedMillis / 1000).toInt()
        return (100 - (seconds - 20).coerceAtLeast(0) * 2 - mistakes * 8).coerceIn(10, 100)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatchGameScreen(repository: ProgressRepository, onBack: () -> Unit) {
    val vm: MatchViewModel = viewModel { MatchViewModel() }
    var selectedTerm by remember(vm.round) { mutableStateOf<String?>(null) }
    var selectedDef by remember(vm.round) { mutableStateOf<String?>(null) }
    var wrongFlash by remember(vm.round) { mutableStateOf<String?>(null) }
    var elapsed by remember(vm.round) { mutableLongStateOf(0L) }
    var confetti by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val extra = LocalExtraColors.current
    val finished = vm.finishedMillis >= 0

    fun tryMatch(termId: String, defId: String) {
        if (termId == defId) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            vm.matched.add(termId)
            selectedTerm = null
            selectedDef = null
            if (vm.matched.size == vm.pairs.size) {
                vm.finishedMillis = System.currentTimeMillis() - vm.startedAt
                confetti++
                scope.launch { repository.recordGame(GameType.MATCH, vm.score(), vm.finishedMillis) }
            }
        } else {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            vm.mistakes++
            wrongFlash = defId
            selectedTerm = null
            selectedDef = null
            scope.launch { delay(420); wrongFlash = null }
        }
    }

    LaunchedEffect(vm.round, finished) {
        while (!finished) {
            elapsed = System.currentTimeMillis() - vm.startedAt
            delay(100)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp)) {
            ScreenTopBar(GameType.MATCH.label, onBack) {
                TimerChip(formatSeconds(if (finished) vm.finishedMillis else elapsed))
            }
            Spacer(Modifier.height(8.dp))

            if (finished) {
                ResultPanel(
                    score = vm.score(),
                    detail = "${formatSeconds(vm.finishedMillis)} · ${vm.mistakes} mistake${if (vm.mistakes == 1) "" else "s"}",
                    onAgain = { vm.newRound() },
                    onBack = onBack,
                )
            } else {
                // Status row
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Tap a term & its matching definition",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "${vm.matched.size}/${vm.pairs.size} · ${vm.mistakes} err",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (vm.mistakes > 0) extra.wrong else MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(10.dp))

                // Top: Full-width wrapping Term chips (always visible above definitions)
                SectionCard(contentPadding = PaddingValues(12.dp)) {
                    Text("TERMS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        vm.pairs.forEach { card ->
                            val isMatched = card.id in vm.matched
                            val isSelected = selectedTerm == card.id
                            val bg by animateColorAsState(
                                when {
                                    isMatched -> extra.correctContainer
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                label = "chipBg",
                            )
                            val fg = when {
                                isMatched -> extra.correct
                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                            Surface(
                                onClick = {
                                    if (isMatched) return@Surface
                                    val def = selectedDef
                                    if (def != null) tryMatch(card.id, def)
                                    else selectedTerm = if (isSelected) null else card.id
                                },
                                enabled = !isMatched,
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = when {
                                        isMatched -> extra.correct.copy(alpha = 0.4f)
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                                    },
                                ),
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (isMatched) {
                                        AppIcon(R.drawable.ic_check, tint = extra.correct, size = 14.dp)
                                    }
                                    Text(
                                        card.term,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = fg,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("DEFINITIONS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))

                // Bottom: Full-width readable definition cards
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    vm.definitions.forEach { card ->
                        val isMatched = card.id in vm.matched
                        val isSelected = selectedDef == card.id
                        val isWrong = wrongFlash == card.id
                        val border by animateColorAsState(
                            when {
                                isMatched -> extra.correct
                                isWrong -> extra.wrong
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                            },
                            label = "defBorder",
                        )
                        val container by animateColorAsState(
                            when {
                                isMatched -> extra.correctContainer.copy(alpha = 0.65f)
                                isWrong -> extra.wrongContainer
                                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            label = "defBg",
                        )
                        val alpha by animateFloatAsState(if (isMatched) 0.72f else 1f, label = "defAlpha")

                        Surface(
                            onClick = {
                                if (isMatched) return@Surface
                                val term = selectedTerm
                                if (term != null) tryMatch(term, card.id)
                                else selectedDef = if (isSelected) null else card.id
                            },
                            enabled = !isMatched,
                            modifier = Modifier.fillMaxWidth().graphicsLayer { this.alpha = alpha },
                            shape = RoundedCornerShape(16.dp),
                            color = container,
                            border = BorderStroke(if (isSelected || isWrong || isMatched) 2.dp else 1.dp, border),
                        ) {
                            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                if (isMatched) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(bottom = 4.dp),
                                    ) {
                                        AppIcon(R.drawable.ic_check, tint = extra.correct, size = 15.dp)
                                        Text(card.term, style = MaterialTheme.typography.labelMedium, color = extra.correct)
                                    }
                                }
                                Text(card.definition, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
        ConfettiBurst(confetti)
    }
}

// ───────────────────────────── Order the flow ─────────────────────────────

class OrderViewModel : ViewModel() {
    var round by mutableIntStateOf(0)
        private set
    var puzzle: FlowPuzzle = GameContent.flows.random()
        private set
    val items = mutableStateListOf<String>()
    var checks by mutableIntStateOf(0)
    var solved by mutableStateOf(false)
    var startedAt by mutableLongStateOf(0L)
    var finishedMillis by mutableLongStateOf(0L)
    /** Positions confirmed correct by the last check. */
    val confirmed = mutableStateListOf<Int>()

    init { newRound() }

    fun newRound() {
        puzzle = GameContent.flows.filter { it != puzzle }.random()
        items.clear()
        var shuffled = puzzle.steps.shuffled()
        while (shuffled == puzzle.steps) shuffled = puzzle.steps.shuffled()
        items.addAll(shuffled)
        checks = 0
        solved = false
        confirmed.clear()
        startedAt = System.currentTimeMillis()
        round++
    }

    fun move(from: Int, to: Int) {
        if (from !in items.indices || to !in items.indices || from == to) return
        val item = items.removeAt(from)
        items.add(to, item)
        confirmed.clear()
    }

    fun swap(a: Int, b: Int) {
        if (a !in items.indices || b !in items.indices || a == b) return
        val tmp = items[a]
        items[a] = items[b]
        items[b] = tmp
        confirmed.clear()
    }

    /** Returns true if solved. */
    fun check(): Boolean {
        checks++
        confirmed.clear()
        items.forEachIndexed { i, s -> if (puzzle.steps[i] == s) confirmed.add(i) }
        solved = confirmed.size == items.size
        if (solved) finishedMillis = System.currentTimeMillis() - startedAt
        return solved
    }

    fun score(): Int = (100 - (checks - 1) * 20).coerceAtLeast(20)
}

@Composable
fun OrderGameScreen(repository: ProgressRepository, onBack: () -> Unit) {
    val vm: OrderViewModel = viewModel { OrderViewModel() }
    var selectedIndex by remember(vm.round) { mutableStateOf<Int?>(null) }
    var confetti by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val extra = LocalExtraColors.current

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp)) {
            ScreenTopBar(GameType.ORDER.label, onBack) {
                TimerChip("${vm.checks} check${if (vm.checks == 1) "" else "s"}")
            }
            Spacer(Modifier.height(8.dp))

            if (vm.solved) {
                ResultPanel(
                    score = vm.score(),
                    detail = "${vm.puzzle.title} · ${formatSeconds(vm.finishedMillis)}",
                    onAgain = { vm.newRound() },
                    onBack = onBack,
                )
            } else {
                Text(vm.puzzle.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(2.dp))
                Text(
                    if (selectedIndex == null) "Tap two steps to swap them, or use the arrows."
                    else "Now tap another step to swap with #${selectedIndex!! + 1}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectedIndex != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (vm.checks > 0) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = extra.flameContainer,
                        border = BorderStroke(1.dp, extra.flame.copy(alpha = 0.35f)),
                    ) {
                        Text(
                            "${vm.confirmed.size} of ${vm.items.size} steps in the right position",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.flame,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))

                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    vm.items.forEachIndexed { index, step ->
                        key(step) {
                            val isSelected = selectedIndex == index
                            val ok = index in vm.confirmed
                            val wrongAfterCheck = vm.checks > 0 && !ok
                            val border by animateColorAsState(
                                when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    ok -> extra.correct
                                    wrongAfterCheck -> extra.wrong.copy(alpha = 0.65f)
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                                },
                                label = "orderBorder",
                            )
                            val container by animateColorAsState(
                                when {
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    ok -> extra.correctContainer.copy(alpha = 0.65f)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                label = "orderBg",
                            )

                            Surface(
                                onClick = {
                                    val prev = selectedIndex
                                    if (prev == null) {
                                        selectedIndex = index
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    } else if (prev == index) {
                                        selectedIndex = null
                                    } else {
                                        vm.swap(prev, index)
                                        selectedIndex = null
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 58.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = container,
                                border = BorderStroke(if (ok || isSelected) 2.dp else 1.dp, border),
                            ) {
                                Row(
                                    Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = when {
                                            ok -> extra.correct
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        modifier = Modifier.size(28.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                "${index + 1}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (ok || isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        step,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                selectedIndex = null
                                                vm.move(index, index - 1)
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            },
                                            enabled = index > 0,
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            AppIcon(
                                                R.drawable.ic_arrow_up,
                                                size = 18.dp,
                                                tint = if (index > 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline,
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                selectedIndex = null
                                                vm.move(index, index + 1)
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            },
                                            enabled = index < vm.items.lastIndex,
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            AppIcon(
                                                R.drawable.ic_arrow_down,
                                                size = 18.dp,
                                                tint = if (index < vm.items.lastIndex) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }

                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        selectedIndex = null
                        if (vm.check()) {
                            confetti++
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            scope.launch { repository.recordGame(GameType.ORDER, vm.score(), vm.finishedMillis) }
                        } else {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 13.dp),
                ) { Text("Check order", style = MaterialTheme.typography.titleSmall) }
            }
        }
        ConfettiBurst(confetti)
    }
}

// ───────────────────────────── Spot the bottleneck ─────────────────────────────

class BottleneckViewModel : ViewModel() {
    companion object {
        const val ROUNDS = 5
        const val SECONDS = 20
    }

    var game by mutableIntStateOf(0)
        private set
    var scenarios: List<BottleneckScenario> = emptyList()
        private set
    var index by mutableIntStateOf(0)
    var chosen by mutableStateOf<Int?>(null)
    var timedOut by mutableStateOf(false)
    var score by mutableIntStateOf(0)
    var correctCount by mutableIntStateOf(0)
    var roundStartedAt by mutableLongStateOf(0L)
    var gameStartedAt by mutableLongStateOf(0L)
    var finished by mutableStateOf(false)

    init { newGame() }

    fun newGame() {
        scenarios = GameContent.bottlenecks.shuffled().take(ROUNDS)
        index = 0
        score = 0
        correctCount = 0
        finished = false
        chosen = null
        timedOut = false
        gameStartedAt = System.currentTimeMillis()
        roundStartedAt = gameStartedAt
        game++
    }

    fun answer(i: Int, secondsLeft: Int) {
        if (chosen != null || timedOut) return
        chosen = i
        if (i == scenarios[index].answer) {
            correctCount++
            score += 10 + secondsLeft
        }
    }

    fun next() {
        if (index + 1 >= scenarios.size) {
            finished = true
        } else {
            index++
            chosen = null
            timedOut = false
            roundStartedAt = System.currentTimeMillis()
        }
    }
}

@Composable
fun BottleneckGameScreen(repository: ProgressRepository, onBack: () -> Unit) {
    val vm: BottleneckViewModel = viewModel { BottleneckViewModel() }
    var secondsLeft by remember { mutableIntStateOf(BottleneckViewModel.SECONDS) }
    var confetti by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val extra = LocalExtraColors.current
    val countdown = remember { Animatable(1f) }

    LaunchedEffect(vm.game, vm.index, vm.chosen, vm.timedOut, vm.finished) {
        if (vm.finished || vm.chosen != null || vm.timedOut) return@LaunchedEffect
        while (true) {
            val left = BottleneckViewModel.SECONDS - ((System.currentTimeMillis() - vm.roundStartedAt) / 1000).toInt()
            secondsLeft = left.coerceAtLeast(0)
            countdown.snapTo(
                ((System.currentTimeMillis() - vm.roundStartedAt) / (BottleneckViewModel.SECONDS * 1000f))
                    .let { 1f - it }
                    .coerceIn(0f, 1f),
            )
            if (left <= 0) {
                vm.timedOut = true
                break
            }
            delay(100)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp)) {
            ScreenTopBar(GameType.BOTTLENECK.label, onBack) {
                if (!vm.finished) {
                    TimerChip("${secondsLeft}s", if (secondsLeft <= 5) extra.wrong else MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(Modifier.height(8.dp))

            if (vm.finished) {
                ResultPanel(
                    score = vm.score,
                    detail = "${vm.correctCount}/${vm.scenarios.size} bottlenecks found",
                    onAgain = { vm.newGame() },
                    onBack = onBack,
                )
            } else {
                LinearProgressIndicator(
                    progress = { countdown.value },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = if (secondsLeft <= 5) extra.wrong else MaterialTheme.colorScheme.primary,
                    trackColor = extra.grid,
                    drawStopIndicator = {},
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "INCIDENT ${vm.index + 1}/${vm.scenarios.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "SCORE ${vm.score}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(12.dp))

                AnimatedContent(
                    vm.index,
                    transitionSpec = {
                        (slideInHorizontally { it } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it } + fadeOut() + scaleOut(targetScale = 0.94f))
                    },
                    label = "round",
                    modifier = Modifier.weight(1f),
                ) { idx ->
                    val sc = vm.scenarios[idx]
                    val revealed = vm.chosen != null || vm.timedOut
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Symptoms card (matches UI Design 2.jpg crisp red-bordered symptoms box)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, extra.wrong.copy(alpha = 0.5f)),
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                ) {
                                    Box(Modifier.size(7.dp).clip(CircleShape).background(extra.wrong))
                                    Text("SYMPTOMS", style = MaterialTheme.typography.labelSmall, color = extra.wrong)
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    sc.situation,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                )
                            }
                        }

                        Text("IDENTIFY THE BOTTLENECK", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        sc.components.forEachIndexed { i, comp ->
                            val isAnswer = i == sc.answer
                            val isChosen = i == vm.chosen
                            val highlight = revealed && (isAnswer || isChosen)
                            val border = when {
                                revealed && isAnswer -> extra.correct
                                revealed && isChosen -> extra.wrong
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                            }
                            val bg = when {
                                revealed && isAnswer -> extra.correctContainer
                                revealed && isChosen -> extra.wrongContainer
                                else -> MaterialTheme.colorScheme.surface
                            }
                            Surface(
                                onClick = {
                                    vm.answer(i, secondsLeft)
                                    haptics.performHapticFeedback(if (isAnswer) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
                                },
                                enabled = !revealed,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = bg,
                                border = BorderStroke(if (highlight) 2.dp else 1.dp, border),
                            ) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        ('A' + i).toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (highlight) border else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        comp,
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(revealed) {
                            val verdictColor = when {
                                vm.chosen == sc.answer -> extra.correct
                                else -> extra.wrong
                            }
                            SectionCard(accent = verdictColor, contentPadding = PaddingValues(14.dp)) {
                                Text(
                                    when {
                                        vm.timedOut && vm.chosen == null -> "Time's up"
                                        vm.chosen == sc.answer -> "Bottleneck isolated!"
                                        else -> "Not that component"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = verdictColor,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(sc.why, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }

                if (vm.chosen != null || vm.timedOut) {
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val last = vm.index + 1 >= vm.scenarios.size
                            vm.next()
                            if (last) {
                                confetti++
                                val millis = System.currentTimeMillis() - vm.gameStartedAt
                                scope.launch { repository.recordGame(GameType.BOTTLENECK, vm.score, millis) }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 13.dp),
                    ) {
                        Text(
                            if (vm.index + 1 >= vm.scenarios.size) "See score" else "Next incident",
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }
            }
        }
        ConfettiBurst(confetti)
    }
}
