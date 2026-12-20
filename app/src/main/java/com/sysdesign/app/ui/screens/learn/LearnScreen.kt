package com.sysdesign.app.ui.screens.learn

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import com.sysdesign.app.container
import com.sysdesign.app.data.content.RoadmapLinks
import com.sysdesign.app.data.remote.RoadmapCache
import com.sysdesign.app.data.remote.RoadmapState
import com.sysdesign.app.data.remote.RoadmapStore
import com.sysdesign.app.data.remote.ResourceOrigin
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sysdesign.app.R
import com.sysdesign.app.data.ProgressRepository
import com.sysdesign.app.data.content.LearnLibrary
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.LearnNode
import com.sysdesign.app.data.model.LearnResource
import com.sysdesign.app.data.model.ResourceKind
import com.sysdesign.app.domain.Xp
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.FlowDiagram
import com.sysdesign.app.ui.components.ProgressRing
import com.sysdesign.app.ui.components.ScreenTopBar
import com.sysdesign.app.ui.components.SectionCard
import com.sysdesign.app.ui.components.TopicTag
import com.sysdesign.app.ui.theme.LocalExtraColors
import com.sysdesign.app.ui.theme.Palette
import com.sysdesign.app.ui.theme.accessibleAccent
import com.sysdesign.app.ui.theme.color
import com.sysdesign.app.ui.theme.inkColor
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearnHomeScreen(
    state: AppState,
    onOpenNode: (String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val (doneAll, totalAll) = remember(state.completedLessons) {
        LearnLibrary.overallProgress(state.completedLessons)
    }
    val pct = if (totalAll == 0) 0f else doneAll.toFloat() / totalAll.toFloat()
    val results = remember(query) { LearnLibrary.search(query) }
    val isSearching = query.isNotBlank()
    val roadmap = LocalContext.current.container.roadmap
    val roadmapState by roadmap.state.collectAsState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { roadmap.refreshIfStale() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Learn", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Structured system design curriculum with free articles & videos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            SectionCard(accent = MaterialTheme.colorScheme.primary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ProgressRing(
                        progress = pct,
                        size = 72.dp,
                        stroke = 7.dp,
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Text(
                            "${(pct * 100).toInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Curriculum Progress", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "$doneAll of $totalAll topics learned",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (doneAll >= totalAll && totalAll > 0) "Every topic completed — great work!"
                            else "Mark any topic learned for +${Xp.LESSON_COMPLETED} XP.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            RoadmapStatus(roadmapState, onRetry = { scope.launch { roadmap.refresh() } })
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                placeholder = {
                    Text(
                        "Search topics, RAG, CAP, sharding, Kafka...",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    AppIcon(
                        R.drawable.ic_learn,
                        size = 19.dp,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            AppIcon(
                                R.drawable.ic_close,
                                size = 18.dp,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                contentDescription = "Clear search",
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                ),
            )
        }

        if (isSearching) {
            item {
                Text(
                    "${results.size} ${if (results.size == 1) "topic" else "topics"} found",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (results.isEmpty()) {
                item {
                    SectionCard {
                        Text("No matching topics", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Try searching for DNS, caching, AI agents, Raft, or load balancing.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(results, key = { it.id }) { node ->
                    SearchResultCard(
                        node = node,
                        completed = state.completedLessons,
                        onClick = { onOpenNode(node.id) },
                    )
                }
            }
        } else {
            item {
                Text(
                    "CURRICULUM SECTIONS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            itemsIndexed(LearnLibrary.roots, key = { _, n -> n.id }) { index, section ->
                RootSectionCard(
                    index = index + 1,
                    node = section,
                    completed = state.completedLessons,
                    onClick = { onOpenNode(section.id) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RootSectionCard(
    index: Int,
    node: LearnNode,
    completed: Set<String>,
    onClick: () -> Unit,
) {
    val extra = LocalExtraColors.current
    val accent = node.topic.color()
    val ink = node.topic.inkColor()
    val (done, total) = remember(node.id, completed) { LearnLibrary.progressOf(node, completed) }
    val cache = rememberRoadmapCache()
    val (articles, videos) = remember(node.id, cache) { RoadmapStore.subtreeCounts(node, cache) }
    val allDone = done == total && total > 0
    val frac = if (total == 0) 0f else done.toFloat() / total.toFloat()

    SectionCard(accent = accent, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "%02d".format(index),
                style = MaterialTheme.typography.labelSmall,
                color = ink,
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(ink.copy(alpha = 0.14f))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
            )
            TopicTag(node.topic)
            Spacer(Modifier.weight(1f))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (allDone) extra.correctContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                    )
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            ) {
                if (allDone) {
                    AppIcon(R.drawable.ic_check, size = 13.dp, tint = extra.correct)
                }
                Text(
                    "$done/$total",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (allDone) extra.correct else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(node.title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        Text(
            node.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { frac },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50)),
            color = if (allDone) extra.correct else ink,
            trackColor = extra.grid,
            strokeCap = StrokeCap.Round,
        )

        if (node.children.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val preview = node.children.take(3)
                preview.forEach { child ->
                    val childDone = child.id in completed
                    Text(
                        text = if (childDone) "✓ ${child.title}" else child.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (childDone) extra.correct else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (childDone) extra.correctContainer.copy(alpha = 0.7f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                if (node.children.size > 3) {
                    Text(
                        "+${node.children.size - 3} more",
                        style = MaterialTheme.typography.labelSmall,
                        color = ink,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ink.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                formatMetaSummary(node.children.size, articles, videos),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            AppIcon(
                R.drawable.ic_chevron_right,
                size = 18.dp,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SearchResultCard(
    node: LearnNode,
    completed: Set<String>,
    onClick: () -> Unit,
) {
    val extra = LocalExtraColors.current
    val crumbs = remember(node.id) { LearnLibrary.breadcrumb(node.id).dropLast(1) }
    val learned = node.id in completed

    SectionCard(accent = node.topic.color(), onClick = onClick) {
        if (crumbs.isNotEmpty()) {
            Text(
                crumbs.joinToString(" › ") { it.title },
                style = MaterialTheme.typography.labelSmall,
                color = node.topic.inkColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(node.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(2.dp))
                Text(
                    node.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            if (learned) {
                Box(
                    Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(extra.correctContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(R.drawable.ic_check, size = 15.dp, tint = extra.correct)
                }
                Spacer(Modifier.width(6.dp))
            }
            AppIcon(
                R.drawable.ic_chevron_right,
                size = 18.dp,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private enum class ResourceFilter(val label: String) {
    ALL("All"),
    READING("Articles & Guides"),
    VIDEOS("Videos"),
}

@Composable
fun LearnDetailScreen(
    nodeId: String,
    state: AppState,
    repository: ProgressRepository,
    onBack: () -> Unit,
    onOpenLearnHome: () -> Unit,
    onOpenNode: (String) -> Unit,
) {
    val node = remember(nodeId) { LearnLibrary.byId[nodeId] }
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val extra = LocalExtraColors.current

    if (node == null) {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            ScreenTopBar(title = "Learn", onBack = onBack)
            Spacer(Modifier.height(20.dp))
            SectionCard {
                Text("Topic not found", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "This section could not be located in the curriculum.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }

    val crumbs = remember(node.id) { LearnLibrary.breadcrumb(node.id) }
    val isLearned = node.id in state.completedLessons
    val (subtreeDone, subtreeTotal) = remember(node.id, state.completedLessons) {
        LearnLibrary.progressOf(node, state.completedLessons)
    }

    val roadmap = context.container.roadmap
    val roadmapState by roadmap.state.collectAsState()
    LaunchedEffect(Unit) { roadmap.refreshIfStale() }
    val resolved = remember(node.id, roadmapState.cache) { RoadmapStore.resourcesFor(node, roadmapState.cache) }
    val resources = resolved.items
    val hasVideos = resources.any { it.kind == ResourceKind.VIDEO }
    val hasReading = resources.any { it.kind != ResourceKind.VIDEO }
    var filter by remember(node.id) { mutableStateOf(ResourceFilter.ALL) }
    val visibleResources = remember(resources, filter) {
        when (filter) {
            ResourceFilter.ALL -> resources
            ResourceFilter.READING -> resources.filter { it.kind != ResourceKind.VIDEO }
            ResourceFilter.VIDEOS -> resources.filter { it.kind == ResourceKind.VIDEO }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            ScreenTopBar(
                title = node.title,
                onBack = onBack,
                trailing = {
                    if (isLearned) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(extra.correctContainer)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            AppIcon(R.drawable.ic_check, size = 14.dp, tint = extra.correct)
                            Text("Learned", style = MaterialTheme.typography.labelSmall, color = extra.correct)
                        }
                    }
                },
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Breadcrumb navigation
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        "Learn",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenLearnHome)
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                    crumbs.forEachIndexed { i, crumb ->
                        Text(
                            "›",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val isLast = i == crumbs.lastIndex
                        Text(
                            crumb.title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isLast) FontWeight.Bold else FontWeight.Medium,
                            color = if (isLast) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .then(
                                    if (!isLast) Modifier.clickable { onOpenNode(crumb.id) }
                                    else Modifier,
                                )
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            // Overview + Key Points + Flow Diagram
            item {
                SectionCard(accent = node.topic.color()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TopicTag(node.topic, fullLabel = true)
                        if (node.children.isNotEmpty()) {
                            Text(
                                "$subtreeDone/$subtreeTotal in section",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(node.title, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        node.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    Spacer(Modifier.height(14.dp))
                    Text(node.summary, style = MaterialTheme.typography.bodyLarge)

                    if (node.keyPoints.isNotEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "KEY TAKEAWAYS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        val dotColor = node.topic.inkColor()
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            node.keyPoints.forEach { point ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        Modifier
                                            .padding(top = 8.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(dotColor),
                                    )
                                    Text(
                                        point,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    if (node.diagram.isNotEmpty()) {
                        Spacer(Modifier.height(18.dp))
                        Text(
                            "ARCHITECTURE FLOW",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(10.dp))
                        FlowDiagram(steps = node.diagram, accent = node.topic.color())
                    }
                }
            }

            // Free Articles & Videos
            if (resources.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                if (resolved.origin == ResourceOrigin.ROADMAP) "roadmap.sh Resources" else "Free Articles & Videos",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                "${resources.size} ${if (resources.size == 1) "link" else "links"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        ResourceOriginNote(
                            origin = resolved.origin,
                            loading = roadmapState.loading,
                            onOpenRoadmap = { openExternalUrl(context, RoadmapLinks.ROADMAP_URL) },
                            onRetry = { scope.launch { roadmap.refresh() } },
                        )
                        if (hasVideos && hasReading) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ResourceFilter.entries.forEach { option ->
                                    val selected = filter == option
                                    FilterChip(
                                        selected = selected,
                                        onClick = { filter = option },
                                        label = { Text(option.label, style = MaterialTheme.typography.labelMedium) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                items(visibleResources, key = { "${it.kind}_${it.url}_${it.title}" }) { res ->
                    ResourceLinkCard(
                        resource = res,
                        showFree = resolved.origin != ResourceOrigin.ROADMAP,
                        onClick = { openExternalUrl(context, res.url) },
                    )
                }
            }

            // Sub-topics (further subdivisions)
            if (node.children.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Sub-topics", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${node.children.size} ${if (node.children.size == 1) "topic" else "topics"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                itemsIndexed(node.children, key = { _, c -> c.id }) { idx, child ->
                    SubTopicCard(
                        index = idx + 1,
                        node = child,
                        completed = state.completedLessons,
                        onClick = { onOpenNode(child.id) },
                    )
                }
            }
        }

        // Sticky bottom progress bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
        ) {
            Column(Modifier.fillMaxWidth()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
                    if (isLearned) {
                        OutlinedButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch { repository.toggleLessonCompleted(node.id) }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, extra.correct.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.correct),
                        ) {
                            AppIcon(R.drawable.ic_check, size = 18.dp, tint = extra.correct)
                            Spacer(Modifier.width(8.dp))
                            Text("Learned  ·  Tap to undo", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch { repository.toggleLessonCompleted(node.id) }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            AppIcon(R.drawable.ic_check, size = 18.dp, tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (node.id in state.rewardedLessons) "Mark as learned"
                                else "Mark as learned  ·  +${Xp.LESSON_COMPLETED} XP",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResourceLinkCard(
    resource: LearnResource,
    showFree: Boolean,
    onClick: () -> Unit,
) {
    val isVideo = resource.kind == ResourceKind.VIDEO
    val rawAccent = when (resource.kind) {
        ResourceKind.VIDEO -> Palette.Coral
        ResourceKind.ARTICLE -> Palette.Cyan
        ResourceKind.GUIDE -> Palette.Violet
        ResourceKind.PAPER -> Palette.Ember
        ResourceKind.OFFICIAL -> Palette.Mint
        ResourceKind.COURSE -> Palette.Ice
        ResourceKind.OPEN_SOURCE -> Palette.Violet
        ResourceKind.BOOK -> Palette.Ember
        ResourceKind.PODCAST -> Palette.Coral
    }
    val ink = accessibleAccent(rawAccent)
    val bgTint = rawAccent.copy(alpha = if (LocalExtraColors.current.isDark) 0.16f else 0.12f)

    SectionCard(
        onClick = onClick,
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgTint)
                    .border(1.dp, ink.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(
                    res = if (isVideo) R.drawable.ic_video else R.drawable.ic_article,
                    size = 20.dp,
                    tint = ink,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    resource.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        resource.kind.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = ink,
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(bgTint)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                    if (showFree) Text(
                        "FREE",
                        style = MaterialTheme.typography.labelSmall,
                        color = LocalExtraColors.current.correct,
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(LocalExtraColors.current.correctContainer)
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                    )
                    Text(
                        resource.source,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            AppIcon(
                R.drawable.ic_external,
                size = 17.dp,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SubTopicCard(
    index: Int,
    node: LearnNode,
    completed: Set<String>,
    onClick: () -> Unit,
) {
    val extra = LocalExtraColors.current
    val ink = node.topic.inkColor()
    val learned = node.id in completed
    val (done, total) = remember(node.id, completed) { LearnLibrary.progressOf(node, completed) }
    val cache = rememberRoadmapCache()
    val (articles, videos) = remember(node.id, cache) { RoadmapStore.subtreeCounts(node, cache) }
    val allSubtreeDone = done == total && total > 0

    SectionCard(
        accent = node.topic.color(),
        onClick = onClick,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (allSubtreeDone || learned) extra.correctContainer
                        else ink.copy(alpha = 0.13f),
                    )
                    .border(
                        1.dp,
                        if (allSubtreeDone || learned) extra.correct.copy(alpha = 0.45f)
                        else ink.copy(alpha = 0.3f),
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (allSubtreeDone || learned) {
                    AppIcon(R.drawable.ic_check, size = 16.dp, tint = extra.correct)
                } else {
                    Text("%02d".format(index), style = MaterialTheme.typography.labelSmall, color = ink)
                }
            }

            Column(Modifier.weight(1f)) {
                Text(node.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(2.dp))
                Text(
                    node.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                val meta = buildString {
                    append(formatMetaSummary(node.children.size, articles, videos))
                    if (node.children.isNotEmpty()) {
                        append(" · ")
                        append("$done/$total learned")
                    }
                }
                Text(
                    meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (allSubtreeDone) extra.correct else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AppIcon(
                R.drawable.ic_chevron_right,
                size = 18.dp,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun formatMetaSummary(subTopics: Int, articles: Int, videos: Int): String {
    val parts = mutableListOf<String>()
    if (subTopics > 0) parts += "$subTopics ${if (subTopics == 1) "sub-topic" else "sub-topics"}"
    if (articles > 0) parts += "$articles ${if (articles == 1) "article" else "articles"}"
    if (videos > 0) parts += "$videos ${if (videos == 1) "video" else "videos"}"
    return parts.joinToString(" · ")
}

@Composable
private fun rememberRoadmapCache(): RoadmapCache {
    val state by LocalContext.current.container.roadmap.state.collectAsState()
    return state.cache
}

/** One line under the Learn header: where the links come from and whether they are up to date. */
@Composable
private fun RoadmapStatus(state: RoadmapState, onRetry: () -> Unit) {
    val text = when {
        state.loading -> "Loading free resources from roadmap.sh…"
        state.error != null && state.cache.bySlug.isEmpty() -> "Couldn't reach roadmap.sh. Showing saved links."
        state.cache.fetchedAt > 0 -> "Free resources from roadmap.sh/system-design · updated " +
            DateTimeFormatter.ofPattern("d MMM").format(
                Instant.ofEpochMilli(state.cache.fetchedAt).atZone(ZoneId.systemDefault()),
            )
        else -> "Free resources from roadmap.sh/system-design"
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (!state.loading) {
            TextButton(onClick = onRetry) { Text(if (state.error != null) "Retry" else "Refresh") }
        }
    }
}

@Composable
private fun ResourceOriginNote(origin: ResourceOrigin, loading: Boolean, onOpenRoadmap: () -> Unit, onRetry: () -> Unit) {
    val (text, action, onAction) = when (origin) {
        ResourceOrigin.ROADMAP -> Triple("The same free links as this topic on roadmap.sh.", "Open roadmap.sh", onOpenRoadmap)
        ResourceOrigin.FALLBACK -> if (loading) Triple("Loading roadmap.sh's links…", null, onRetry)
            else Triple("roadmap.sh's links aren't downloaded yet, so these are saved picks.", "Retry", onRetry)
        ResourceOrigin.OWN -> Triple("roadmap.sh doesn't cover this topic, so these links are hand-picked.", null, onRetry)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (action != null) TextButton(onClick = onAction) { Text(action) }
    }
}

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "Could not open link in browser", Toast.LENGTH_SHORT).show()
    }
}
