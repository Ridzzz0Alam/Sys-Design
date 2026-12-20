package com.sysdesign.app.ui.screens.progress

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sysdesign.app.R
import com.sysdesign.app.data.content.LearnLibrary
import com.sysdesign.app.data.content.QuestionBank
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.GameType
import com.sysdesign.app.data.model.Topic
import com.sysdesign.app.domain.Days
import com.sysdesign.app.domain.Levels
import com.sysdesign.app.domain.Srs
import com.sysdesign.app.domain.stats
import com.sysdesign.app.ui.components.ActivityHeatmap
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.BarChart
import com.sysdesign.app.ui.components.SectionCard
import com.sysdesign.app.ui.components.StatPill
import com.sysdesign.app.ui.components.TopicTag
import com.sysdesign.app.ui.theme.LocalExtraColors
import com.sysdesign.app.ui.theme.Palette
import java.time.format.DateTimeFormatter

@Composable
fun ProgressScreen(
    state: AppState,
    onOpenSettings: () -> Unit,
    onReviewQuestion: (String) -> Unit,
) {
    val today = Days.today()
    val stats = remember(state, today) { state.stats(today) }
    val extra = LocalExtraColors.current
    val (lessonsDone, lessonsTotal) = remember(state.completedLessons) {
        LearnLibrary.overallProgress(state.completedLessons)
    }
    val cardsMastered = remember(state) { Topic.entries.sumOf { Srs.mastered(state, it) } }
    val accuracy = if (stats.answered == 0) "—" else "${stats.correct * 100 / stats.answered}%"
    val lessonPct = if (lessonsTotal == 0) 0f else lessonsDone.toFloat() / lessonsTotal.toFloat()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Minimal centered "STATS" eyebrow + settings icon (matches UI Design 7.jpg)
        Box(Modifier.fillMaxWidth()) {
            Text(
                "STATS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Center),
            )
            Surface(
                onClick = onOpenSettings,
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

        Text(
            "Your Progress",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 2.dp),
        )

        // YOUR LEARNING card: 2x2 metrics + clean bar chart (matches UI Design 7.jpg)
        SectionCard(contentPadding = PaddingValues(18.dp)) {
            Text(
                "YOUR LEARNING",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth()) {
                BigStat(
                    value = "$lessonsDone",
                    label = "lessons done",
                    modifier = Modifier.weight(1f),
                )
                BigStat(
                    value = "${stats.streak}d",
                    label = "current streak",
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth()) {
                BigStat(
                    value = "${stats.xp}",
                    label = "total XP",
                    modifier = Modifier.weight(1f),
                )
                BigStat(
                    value = accuracy,
                    label = if (stats.answered == 0) "no answers yet" else "right (${stats.correct} of ${stats.answered})",
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "XP earned, last 7 days",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            val week = (6 downTo 0).map { back ->
                val day = today - back
                Days.date(day).dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() } to
                    (state.dailyXp[day] ?: 0).toFloat()
            }
            BarChart(week, highlightLast = true)
        }

        // Curriculum & Level progress summary card (matches middle card of 7.jpg)
        SectionCard(contentPadding = PaddingValues(18.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "LEVEL ${stats.level} · ${Levels.title(stats.level).uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "$lessonsDone OF $lessonsTotal TOPICS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text("System Design Track", style = MaterialTheme.typography.titleLarge)
            Text(
                "${Levels.threshold(stats.level + 1) - stats.xp} XP to Level ${stats.level + 1}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { lessonPct.coerceAtLeast(stats.levelProgress.coerceAtMost(0.08f)) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = extra.correct,
                trackColor = extra.grid,
                strokeCap = StrokeCap.Round,
                drawStopIndicator = {},
            )
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                CompactMetric("${state.activeDays.size}", "days")
                CompactMetric("${stats.thisWeekXp}", "wk XP")
                CompactMetric(accuracy, "right")
                CompactMetric("$cardsMastered", "mastered")
            }
        }

        // Personal Records 2x2
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatPill("Longest streak", "${stats.longestStreak}d", Palette.Ember, Modifier.weight(1f))
            StatPill("Best week", "${stats.bestWeekXp} XP", Palette.Cobalt, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatPill(
                "Fastest match",
                stats.fastestMatchMillis?.let { "%.1fs".format(it / 1000f) } ?: "—",
                Palette.Violet,
                Modifier.weight(1f),
            )
            StatPill(
                "Best bottleneck",
                "${stats.bestScores[GameType.BOTTLENECK] ?: "—"}",
                Palette.Mint,
                Modifier.weight(1f),
            )
        }

        // Activity Heatmap
        SectionCard(contentPadding = PaddingValues(18.dp)) {
            Text("ACTIVITY · LAST 16 WEEKS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            ActivityHeatmap(state.activeDays, state.frozenDays, today, weeks = 16)
        }

        // Accuracy by Topic
        SectionCard(contentPadding = PaddingValues(18.dp)) {
            Text("ACCURACY BY TOPIC", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            BarChart(
                values = Topic.entries.map { it.tag.take(5) to stats.accuracyByTopic[it]!! * 100f },
                color = Palette.Cobalt,
                max = 100f,
                valueSuffix = "%",
                highlightLast = false,
            )
        }

        // Daily Question History (matches bottom card of 7.jpg)
        SectionCard(contentPadding = PaddingValues(vertical = 16.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Daily Question History", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${stats.answered}/${QuestionBank.all.size} answered",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (state.answers.isNotEmpty()) {
                Text(
                    "Tap a question to review your answer and explanation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            val recent = remember(state.answers) { state.answers.sortedByDescending { it.day }.take(20) }
            if (recent.isEmpty()) {
                Text(
                    "Answer your first daily question to start your history.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
            }
            recent.forEachIndexed { i, rec ->
                if (i > 0) HorizontalDivider(color = extra.grid, modifier = Modifier.padding(horizontal = 18.dp))
                val question = QuestionBank.byId[rec.questionId]
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onReviewQuestion(rec.questionId) }
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (rec.correct) extra.correctContainer else extra.wrongContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        AppIcon(
                            if (rec.correct) R.drawable.ic_check else R.drawable.ic_close,
                            tint = if (rec.correct) extra.correct else extra.wrong,
                            size = 14.dp,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            question?.prompt ?: rec.questionId,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                Days.date(rec.day).format(DateTimeFormatter.ofPattern("d MMM yyyy")),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            question?.let { TopicTag(it.topic) }
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    AppIcon(R.drawable.ic_chevron_right, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 16.dp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun BigStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CompactMetric(value: String, label: String) {
    Column {
        Text(value, style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
