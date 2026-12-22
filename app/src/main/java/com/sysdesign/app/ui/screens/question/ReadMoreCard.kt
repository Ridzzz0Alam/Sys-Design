package com.sysdesign.app.ui.screens.question

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sysdesign.app.R
import com.sysdesign.app.container
import com.sysdesign.app.data.content.Glossary
import com.sysdesign.app.data.content.QuestionLinks
import com.sysdesign.app.data.content.QuestionReading
import com.sysdesign.app.data.model.Question
import com.sysdesign.app.data.model.ResourceKind
import com.sysdesign.app.data.remote.ResourceOrigin
import com.sysdesign.app.data.remote.RoadmapStore
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.SectionCard
import com.sysdesign.app.ui.components.openExternalUrl
import com.sysdesign.app.ui.theme.Palette

/** Topic links shown when a question has none of its own. */
private const val FALLBACK_LINKS = 3

/**
 * "Read more" under a question's explanation: links about that exact question, chips for
 * the key terms it names, then a row that opens the matching Learn topic with its full list of free links.
 */
@Composable
internal fun ReadMoreCard(question: Question, onOpenLearn: (String) -> Unit) {
    val node = remember(question.id) { QuestionReading.nodeFor(question.id) } ?: return
    val context = LocalContext.current
    val roadmap = context.container.roadmap
    val roadmapState by roadmap.state.collectAsState()
    LaunchedEffect(Unit) { roadmap.refreshIfStale() }
    val resolved = remember(node.id, roadmapState.cache) { RoadmapStore.resourcesFor(node, roadmapState.cache) }
    val links = QuestionLinks.forQuestion(question.id).ifEmpty { resolved.items.take(FALLBACK_LINKS) }

    SectionCard(accent = Palette.Ice) {
        Text("READ MORE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        links.forEach { res ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { openExternalUrl(context, res.url) }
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
        KeyTerms(Glossary.forQuestion(question.id)) { openExternalUrl(context, it.url) }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        Row(
            Modifier.fillMaxWidth().clickable { onOpenLearn(node.id) }.padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(R.drawable.ic_learn, tint = MaterialTheme.colorScheme.primary, size = 22.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Open the full lesson", style = MaterialTheme.typography.titleMedium)
                Text(
                    buildString {
                        append("${node.title} · ${resolved.items.size} free links")
                        if (resolved.origin == ResourceOrigin.ROADMAP) append(" from roadmap.sh")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AppIcon(R.drawable.ic_chevron_right, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KeyTerms(terms: List<Glossary.Term>, onOpen: (Glossary.Term) -> Unit) {
    if (terms.isEmpty()) return
    Spacer(Modifier.height(6.dp))
    Text("KEY TERMS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    // Each chip already takes up a 48dp touch target, which spaces the rows.
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        terms.forEach { term ->
            Surface(
                onClick = { onOpen(term) },
                modifier = Modifier.widthIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            ) {
                Text(
                    term.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
    Spacer(Modifier.height(8.dp))
}
