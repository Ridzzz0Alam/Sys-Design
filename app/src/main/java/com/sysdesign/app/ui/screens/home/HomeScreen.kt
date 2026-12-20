package com.sysdesign.app.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sysdesign.app.R
import com.sysdesign.app.data.ProgressRepository
import com.sysdesign.app.data.content.FlashcardDeck
import com.sysdesign.app.data.content.LearnLibrary
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.GameType
import com.sysdesign.app.domain.DailyPicker
import com.sysdesign.app.domain.Days
import com.sysdesign.app.domain.Levels
import com.sysdesign.app.domain.Practice
import com.sysdesign.app.domain.Srs
import com.sysdesign.app.domain.stats
import com.sysdesign.app.ui.components.AnimatedFlame
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.BentoCard
import com.sysdesign.app.ui.components.BentoInnerCard
import com.sysdesign.app.ui.components.ProgressRing
import com.sysdesign.app.ui.navigation.Dest
import com.sysdesign.app.ui.theme.LocalExtraColors
import com.sysdesign.app.ui.theme.color
import com.sysdesign.app.ui.theme.inkColor
import kotlinx.coroutines.launch

private const val DAILY_XP_GOAL = 50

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
    val todayXp = state.dailyXp[today] ?: 0
    val goalProgress = (todayXp.toFloat() / DAILY_XP_GOAL.toFloat()).coerceIn(0f, 1f)

    val (lessonsDone, lessonsTotal) = remember(state.completedLessons) {
        LearnLibrary.overallProgress(state.completedLessons)
    }
    val nextLesson = remember(state.completedLessons) {
        LearnLibrary.allNodes.firstOrNull { it.id !in state.completedLessons } ?: LearnLibrary.roots.first()
    }
    val nextLessonIndex = remember(nextLesson.id) {
        LearnLibrary.allNodes.indexOfFirst { it.id == nextLesson.id }.coerceAtLeast(0) + 1
    }
    val previewCard = remember(state, today) {
        Srs.session(state, today).firstOrNull() ?: FlashcardDeck.all.first()
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Minimal centered wordmark + settings button (matches UI Design 4.jpg)
        Box(Modifier.fillMaxWidth()) {
            Text(
                "SYS DESIGN",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Center),
            )
            Surface(
                onClick = { onNavigate(Dest.SETTINGS) },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.size(36.dp).align(Alignment.CenterEnd),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AppIcon(
                        R.drawable.ic_settings,
                        size = 18.dp,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        contentDescription = "Settings",
                    )
                }
            }
        }

        // Compact inline metrics strip (streak · XP · freezes)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.clickable { onNavigate(Dest.PROGRESS) },
            ) {
                AnimatedFlame(stats.streak, size = 18.dp)
                Text(
                    if (stats.streak > 0) "${stats.streak} in a row" else "Start a streak",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.clickable { onNavigate(Dest.PROGRESS) },
                ) {
                    Text("${stats.xp}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text("XP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                if (state.freezes > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        AppIcon(R.drawable.ic_freeze, tint = extra.freeze, size = 14.dp)
                        Text("${state.freezes}", style = MaterialTheme.typography.labelMedium, color = extra.freeze)
                    }
                }
            }
        }

        // Row 1: Daily Goal (Mint) + Level & Weekly Momentum (Blue)
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BentoCard(
                style = extra.bentoMint,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onNavigate(Dest.PROGRESS) },
                contentPadding = PaddingValues(14.dp),
            ) {
                Text("Daily goal", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    ProgressRing(
                        progress = goalProgress,
                        size = 86.dp,
                        stroke = 9.dp,
                        color = extra.bentoMint.accent,
                        trackColor = extra.bentoMint.border.copy(alpha = 0.75f),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "$todayXp",
                                style = MaterialTheme.typography.headlineSmall,
                                color = extra.bentoMint.accent,
                            )
                            Text(
                                "of $DAILY_XP_GOAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            BentoCard(
                style = extra.bentoBlue,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onNavigate(Dest.PROGRESS) },
                contentPadding = PaddingValues(14.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Level ${stats.level}", style = MaterialTheme.typography.titleSmall)
                    BentoArrow(extra.bentoBlue.accent)
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "+${stats.thisWeekXp}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = extra.bentoBlue.accent,
                    )
                    Text(
                        "XP this wk",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { stats.levelProgress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = extra.bentoBlue.accent,
                    trackColor = extra.bentoBlue.border,
                    strokeCap = StrokeCap.Round,
                    drawStopIndicator = {},
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(
                            "${stats.xp}",
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.bentoBlue.accent,
                        )
                        Text(
                            Levels.title(stats.level),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "${Levels.threshold(stats.level + 1)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "Lv ${stats.level + 1}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Row 2: Today's Lesson Hero (Teal pastel card with deep teal pill CTA — matches 4.jpg)
        BentoCard(
            style = extra.bentoTeal,
            modifier = Modifier.fillMaxWidth(),
            onClick = { onNavigate(Dest.learnTopic(nextLesson.id)) },
            contentPadding = PaddingValues(16.dp),
        ) {
            Text(
                if (lessonsDone >= lessonsTotal && lessonsTotal > 0) "CURRICULUM COMPLETE · $lessonsDone OF $lessonsTotal"
                else "TODAY'S LESSON · LESSON $nextLessonIndex OF $lessonsTotal",
                style = MaterialTheme.typography.labelSmall,
                color = extra.bentoTeal.accent,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                nextLesson.title,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                nextLesson.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { onNavigate(Dest.learnTopic(nextLesson.id)) },
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extra.tealCta,
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    if (lessonsDone >= lessonsTotal && lessonsTotal > 0) "Browse curriculum" else "Start today's lesson",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        // Row 3: Daily Question (Blue) + Practice & Games (Yellow)
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BentoCard(
                style = extra.bentoBlue,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onNavigate(Dest.QUESTION) },
                contentPadding = PaddingValues(14.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Daily question", style = MaterialTheme.typography.titleSmall)
                    BentoArrow(extra.bentoBlue.accent)
                }
                Spacer(Modifier.height(10.dp))
                BentoInnerCard {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            question.topic.tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = question.topic.inkColor(),
                        )
                        if (record != null) {
                            Box(
                                Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(if (record.correct) extra.correct else extra.wrong),
                                contentAlignment = Alignment.Center,
                            ) {
                                AppIcon(
                                    if (record.correct) R.drawable.ic_check else R.drawable.ic_close,
                                    tint = Color.White,
                                    size = 10.dp,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        question.prompt,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            BentoCard(
                style = extra.bentoYellow,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onNavigate(Dest.practice()) },
                contentPadding = PaddingValues(14.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Practice", style = MaterialTheme.typography.titleSmall)
                    BentoArrow(extra.bentoYellow.accent)
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BentoInnerCard(
                        modifier = Modifier.clickable { onNavigate(Dest.practice()) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Text(
                            if (stats.practicedToday == 0) "Extra rounds · ${Practice.ROUND_SIZE} Qs"
                            else "Practiced ${stats.practicedToday} today",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BentoInnerCard(
                        modifier = Modifier.clickable { onNavigate(Dest.GAMES) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Text(
                            "Daily games · ${stats.gamesDoneToday.size}/${GameType.entries.size}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Row 4: Flashcards (Lavender with tilted preview card) + Review Queue / Mistakes (Sky)
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BentoCard(
                style = extra.bentoLavender,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onNavigate(Dest.CARDS) },
                contentPadding = PaddingValues(14.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Flashcards", style = MaterialTheme.typography.titleSmall)
                    BentoArrow(extra.bentoLavender.accent)
                }
                Spacer(Modifier.height(12.dp))
                BentoInnerCard(
                    modifier = Modifier.graphicsLayer { rotationZ = -2.2f },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                ) {
                    Text(
                        previewCard.term,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        if (stats.dueCards == 0) "All caught up · Drill" else "${stats.dueCards} due · Tap to flip",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            BentoCard(
                style = extra.bentoSky,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onNavigate(Dest.MISTAKES) },
                contentPadding = PaddingValues(14.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Review queue", style = MaterialTheme.typography.titleSmall)
                    BentoArrow(extra.bentoSky.accent)
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (stats.mistakes == 0) extra.bentoSky.accent else extra.wrong),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (stats.mistakes == 0) {
                            AppIcon(R.drawable.ic_check, tint = Color.White, size = 18.dp)
                        } else {
                            Text(
                                "${stats.mistakes}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }
                    Column {
                        Text(
                            if (stats.mistakes == 0) "All caught up" else "${stats.mistakes} due now",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            when {
                                stats.mistakes > 0 -> "Redo & retention"
                                stats.upcomingMistakes > 0 -> "${stats.upcomingMistakes} scheduled later"
                                else -> "No mistakes left"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Row 5: Quick reads (Rose pastel card with horizontal white topic pills — matches 4.jpg)
        BentoCard(
            style = extra.bentoRose,
            modifier = Modifier.fillMaxWidth(),
            onClick = { onNavigate(Dest.LEARN) },
            contentPadding = PaddingValues(14.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Quick reads", style = MaterialTheme.typography.titleSmall)
                BentoArrow(extra.bentoRose.accent)
            }
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LearnLibrary.roots.forEach { section ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onNavigate(Dest.learnTopic(section.id)) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extra.bentoRose.border),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Box(Modifier.size(7.dp).clip(CircleShape).background(section.topic.color()))
                            Text(
                                section.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                        }
                    }
                }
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

        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun BentoArrow(tint: Color) {
    Box(
        Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.13f)),
        contentAlignment = Alignment.Center,
    ) {
        AppIcon(R.drawable.ic_chevron_right, tint = tint, size = 14.dp)
    }
}
