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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sysdesign.app.R
import com.sysdesign.app.data.content.QuestionBank
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.GameType
import com.sysdesign.app.data.model.Topic
import com.sysdesign.app.domain.Days
import com.sysdesign.app.domain.Levels
import com.sysdesign.app.domain.stats
import com.sysdesign.app.ui.components.ActivityHeatmap
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.BarChart
import com.sysdesign.app.ui.components.ProgressRing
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
            Column {
                Text("Progress", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "${stats.answered} questions · ${state.activeDays.size} active day${if (state.activeDays.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                onClick = onOpenSettings,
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

        // Level Hero Card
        SectionCard(accent = Palette.Cyan) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressRing(stats.levelProgress, size = 96.dp, stroke = 10.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("LV", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${stats.level}", style = MaterialTheme.typography.headlineMedium)
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(Levels.title(stats.level), style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(2.dp))
                    Text("${stats.xp} XP total", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "${Levels.threshold(stats.level + 1) - stats.xp} XP to level ${stats.level + 1}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(50), color = extra.flameContainer) {
                            Text(
                                "${stats.streak}d streak",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.flame,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                "${stats.thisWeekXp} XP wk",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }

        Text("PERSONAL RECORDS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatPill("LONGEST STREAK", "${stats.longestStreak}d", Palette.Ember, Modifier.weight(1f))
            StatPill("BEST WEEK", "${stats.bestWeekXp} XP", Palette.Cyan, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val accuracy = if (stats.answered == 0) "—" else "${stats.correct * 100 / stats.answered}%"
            StatPill("ACCURACY", accuracy, Palette.Mint, Modifier.weight(1f))
            StatPill("FASTEST MATCH", stats.fastestMatchMillis?.let { "%.1fs".format(it / 1000f) } ?: "—", Palette.Violet, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatPill("BEST ORDER", "${stats.bestScores[GameType.ORDER] ?: "—"}", Palette.Coral, Modifier.weight(1f))
            StatPill("BEST BOTTLENECK", "${stats.bestScores[GameType.BOTTLENECK] ?: "—"}", Palette.Ember, Modifier.weight(1f))
        }

        SectionCard {
            Text("ACTIVITY · LAST 16 WEEKS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            ActivityHeatmap(state.activeDays, state.frozenDays, today, weeks = 16)
        }

        SectionCard {
            Text("XP · LAST 7 DAYS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            val week = (6 downTo 0).map { back ->
                val day = today - back
                Days.date(day).dayOfWeek.name.take(2) to (state.dailyXp[day] ?: 0).toFloat()
            }
            BarChart(week)
        }

        SectionCard {
            Text("ACCURACY BY TOPIC", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            BarChart(
                values = Topic.entries.map { it.tag.take(5) to stats.accuracyByTopic[it]!! * 100f },
                color = Palette.Mint,
                max = 100f,
                valueSuffix = "%",
            )
        }

        SectionCard(contentPadding = PaddingValues(vertical = 16.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("RECENT ANSWERS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (state.answers.isNotEmpty()) {
                    Text("Tap to review", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(Modifier.height(8.dp))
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
                if (i > 0) HorizontalDivider(color = extra.grid.copy(alpha = 0.7f), modifier = Modifier.padding(horizontal = 18.dp))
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
                            size = 15.dp,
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
                    AppIcon(R.drawable.ic_chevron_right, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 18.dp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
