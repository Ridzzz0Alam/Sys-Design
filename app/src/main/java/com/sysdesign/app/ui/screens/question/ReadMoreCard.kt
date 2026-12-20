package com.sysdesign.app.ui.screens.question

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sysdesign.app.R
import com.sysdesign.app.container
import com.sysdesign.app.data.content.QuestionReading
import com.sysdesign.app.data.model.Question
import com.sysdesign.app.data.model.ResourceKind
import com.sysdesign.app.data.remote.ResourceOrigin
import com.sysdesign.app.data.remote.RoadmapStore
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.SectionCard
import com.sysdesign.app.ui.theme.Palette

private const val PREVIEW_LINKS = 3

/**
 * "Read more" under a question's explanation: the matching Learn topic, plus its first few
 * free links (roadmap.sh's when downloaded) that open straight in the browser.
 */
@Composable
internal fun ReadMoreCard(question: Question, onOpenLearn: (String) -> Unit) {
    val node = remember(question.id) { QuestionReading.nodeFor(question.id) } ?: return
    val context = LocalContext.current
    val roadmap = context.container.roadmap
    val roadmapState by roadmap.state.collectAsState()
    LaunchedEffect(Unit) { roadmap.refreshIfStale() }
    val resolved = remember(node.id, roadmapState.cache) { RoadmapStore.resourcesFor(node, roadmapState.cache) }
    val preview = resolved.items.take(PREVIEW_LINKS)

    SectionCard(accent = Palette.Ice) {
        Text("READ MORE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth().clickable { onOpenLearn(node.id) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(R.drawable.ic_learn, tint = MaterialTheme.colorScheme.primary, size = 22.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(node.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    buildString {
                        append("${resolved.items.size} free links")
                        if (resolved.origin == ResourceOrigin.ROADMAP) append(" from roadmap.sh")
                        append(" · open the lesson")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AppIcon(R.drawable.ic_chevron_right, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
        }
        if (preview.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            preview.forEach { res ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(res.url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                )
                            }.onFailure { Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show() }
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AppIcon(
                        if (res.kind == ResourceKind.VIDEO) R.drawable.ic_video else R.drawable.ic_article,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 18.dp,
                    )
                    Column(Modifier.weight(1f)) {
                        Text(res.title, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${res.kind.label} · ${res.source}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    AppIcon(R.drawable.ic_external, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 16.dp)
                }
            }
        }
    }
}
