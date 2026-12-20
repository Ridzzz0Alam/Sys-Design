package com.sysdesign.app.ui.screens.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sysdesign.app.R
import com.sysdesign.app.data.ProgressRepository
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.GameType
import com.sysdesign.app.domain.DailyPicker
import com.sysdesign.app.domain.Days
import com.sysdesign.app.domain.Practice
import com.sysdesign.app.domain.Levels
import com.sysdesign.app.domain.stats
import com.sysdesign.app.ui.components.AnimatedFlame
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.ProgressRing
import com.sysdesign.app.ui.components.SectionCard
import com.sysdesign.app.ui.components.TopicTag
import com.sysdesign.app.ui.navigation.Dest
import com.sysdesign.app.ui.theme.LocalExtraColors
import com.sysdesign.app.ui.theme.Palette
import com.sysdesign.app.ui.theme.accessibleAccent
import com.sysdesign.app.ui.theme.color
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(state: AppState, repository: ProgressRepository, onNavigate: (String) -> Unit) {
    val today = Days.today()
    val stats = remember(state, today) { state.stats(today) }
    val question = remember(state.answers, state.settings.topics, today) { DailyPicker.questionFor(state, today) }
    val scope = rememberCoroutineScope()
    var refreshing by remember { mutableStateOf(false) }
    val syncEnabled = state.settings.serverUrl.isNotBlank()

    val content: @Composable () -> Unit = {
        HomeContent(
            state = state,
            today = today,
            question = question,
            stats = stats,
            syncEnabled = syncEnabled,
            onNavigate = onNavigate,
        )
    }

    if (syncEnabled) {
        PullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = {
                scope.launch {
                    refreshing = true
                    repository.sync()
                    refreshing = false
                }
            },
            modifier = Modifier.fillMaxSize(),
        ) { content() }
    } else {
        Box(Modifier.fillMaxSize()) { content() }
    }
}

@Composable
private fun HomeContent(
    state: AppState,
    today: Long,
    question: com.sysdesign.app.data.model.Question,
    stats: com.sysdesign.app.domain.Stats,
    syncEnabled: Boolean,
    onNavigate: (String) -> Unit,
) {
    val extra = LocalExtraColors.current
    val record = state.answers.firstOrNull { it.day == today }
    val cardsDoneToday = stats.dueCards == 0
    val gamesStartedToday = stats.gamesDoneToday.isNotEmpty()
    val goalsDone = listOf(record != null, cardsDoneToday, gamesStartedToday).count { it }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Top Header: Date + Greeting on left, Streak Pill + Settings on right
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    Days.date(today).format(DateTimeFormatter.ofPattern("EEE · d MMM")).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    greeting(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Compact Streak Badge
                Surface(
                    onClick = { onNavigate(Dest.PROGRESS) },
                    shape = RoundedCornerShape(50),
                    color = extra.flameContainer,
                    border = BorderStroke(1.dp, extra.flame.copy(alpha = 0.35f)),
                ) {
                    Row(
                        Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        AnimatedFlame(stats.streak, size = 22.dp)
                        AnimatedContent(
                            stats.streak,
                            transitionSpec = {
                                (slideInVertically { -it } + fadeIn()) togetherWith (slideOutVertically { it } + fadeOut())
                            },
                            label = "streak",
                        ) { s ->
                            Text("$s", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = extra.flame)
                        }
                        if (state.freezes > 0) {
                            Spacer(Modifier.width(2.dp))
                            AppIcon(R.drawable.ic_freeze, tint = extra.freeze, size = 14.dp)
                            Text("${state.freezes}", style = MaterialTheme.typography.labelSmall, color = extra.freeze)
                        }
                    }
                }
                // Settings Button
                Surface(
                    onClick = { onNavigate(Dest.SETTINGS) },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(R.drawable.ic_settings, size = 20.dp, contentDescription = "Settings")
                    }
                }
            }
        }

        // Daily Blueprint Checklist Strip
        SectionCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("TODAY'S BLUEPRINT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "$goalsDone/3 COMPLETE",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (goalsDone == 3) extra.correct else MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChecklistPill("Question", record != null, Modifier.weight(1f)) { onNavigate(Dest.QUESTION) }
                ChecklistPill("Cards", cardsDoneToday, Modifier.weight(1f)) { onNavigate(Dest.CARDS) }
                ChecklistPill("Games", gamesStartedToday, Modifier.weight(1f)) { onNavigate(Dest.GAMES) }
            }
        }

        // Hero Question of the Day Card
        SectionCard(
            accent = question.topic.color(),
            onClick = { onNavigate(Dest.QUESTION) },
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("QUESTION OF THE DAY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TopicTag(question.topic, fullLabel = true)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                question.prompt,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(16.dp))
            if (record == null) {
                Button(
                    onClick = { onNavigate(Dest.QUESTION) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                ) {
                    Text("Answer today's question", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.width(6.dp))
                    AppIcon(R.drawable.ic_chevron_right, tint = MaterialTheme.colorScheme.onPrimary, size = 18.dp)
                }
            } else {
                val statusColor = if (record.correct) extra.correct else extra.wrong
                val statusBg = if (record.correct) extra.correctContainer else extra.wrongContainer
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = statusBg,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppIcon(
                            if (record.correct) R.drawable.ic_check else R.drawable.ic_close,
                            tint = statusColor,
                            size = 18.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (record.correct) "Nailed it · Review explanation" else "Missed · Review explanation",
                            style = MaterialTheme.typography.labelMedium,
                            color = statusColor,
                            modifier = Modifier.weight(1f),
                        )
                        AppIcon(R.drawable.ic_chevron_right, tint = statusColor, size = 18.dp)
                    }
                }
            }
        }

        // Equal-height 2-column Practice Cards
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PracticeCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = R.drawable.ic_cards,
                accent = Palette.Violet,
                title = "Flashcards",
                metric = if (stats.dueCards == 0) "Done" else "${stats.dueCards} due",
                subtitle = if (stats.dueCards == 0) "Drill any topic" else "Spaced repetition",
                onClick = { onNavigate(Dest.CARDS) },
            )
            PracticeCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = R.drawable.ic_games,
                accent = Palette.Mint,
                title = "Mini-Games",
                metric = "${stats.gamesDoneToday.size}/${GameType.entries.size}",
                subtitle = if (stats.gamesDoneToday.size == GameType.entries.size) "All cleared!" else "Daily drills",
                dots = GameType.entries.map { it in stats.gamesDoneToday },
                onClick = { onNavigate(Dest.GAMES) },
            )
        }

        // Extra practice + mistakes queue
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PracticeCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = R.drawable.ic_practice,
                accent = Palette.Ice,
                title = "Extra practice",
                metric = if (stats.practicedToday == 0) "${Practice.ROUND_SIZE} Qs" else "${stats.practicedToday} today",
                subtitle = "Rounds by topic",
                onClick = { onNavigate(Dest.practice()) },
            )
            PracticeCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = R.drawable.ic_mistakes,
                accent = Palette.Coral,
                title = "Mistakes",
                metric = if (stats.mistakes == 0) "Clear" else "${stats.mistakes} to fix",
                subtitle = if (stats.mistakes == 0) "Nothing to redo" else "Redo wrong answers",
                onClick = { onNavigate(Dest.MISTAKES) },
            )
        }

        // Level & Weekly Momentum Card
        SectionCard(
            accent = Palette.Cyan,
            onClick = { onNavigate(Dest.PROGRESS) },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressRing(stats.levelProgress, size = 66.dp, stroke = 7.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("LV", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${stats.level}", style = MaterialTheme.typography.titleLarge)
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(Levels.title(stats.level), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "${stats.xp} XP · ${Levels.threshold(stats.level + 1) - stats.xp} to Lv ${stats.level + 1}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { stats.levelProgress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = extra.grid,
                        drawStopIndicator = {},
                    )
                }
                Spacer(Modifier.width(8.dp))
                AppIcon(R.drawable.ic_chevron_right, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "THIS WEEK: ${stats.thisWeekXp} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "BEST STREAK: ${stats.longestStreak}D",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (syncEnabled && state.lastSyncError != null) {
            Surface(
                onClick = { onNavigate(Dest.SETTINGS) },
                shape = RoundedCornerShape(14.dp),
                color = extra.wrongContainer,
                border = BorderStroke(1.dp, extra.wrong.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(R.drawable.ic_sync, tint = extra.wrong, size = 18.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Sync issue: ${state.lastSyncError}",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.wrong,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun ChecklistPill(label: String, done: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val extra = LocalExtraColors.current
    val bg = if (done) extra.correctContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    val fg = if (done) extra.correct else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, if (done) extra.correct.copy(alpha = 0.35f) else Color.Transparent),
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (done) extra.correct else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center,
            ) {
                if (done) AppIcon(R.drawable.ic_check, tint = Color.White, size = 11.dp)
            }
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun PracticeCard(
    modifier: Modifier,
    icon: Int,
    accent: Color,
    title: String,
    metric: String,
    subtitle: String,
    dots: List<Boolean> = emptyList(),
    onClick: () -> Unit,
) {
    val ink = accessibleAccent(accent)
    SectionCard(
        modifier = modifier,
        accent = accent,
        onClick = onClick,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(icon, tint = ink, size = 20.dp)
            }
            if (dots.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    dots.forEach { filled ->
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (filled) ink else MaterialTheme.colorScheme.outline),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(metric, style = MaterialTheme.typography.headlineSmall, color = ink, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private fun greeting(): String = when (LocalTime.now().hour) {
    in 5..11 -> "Good morning"
    in 12..17 -> "Good afternoon"
    else -> "Good evening"
}
