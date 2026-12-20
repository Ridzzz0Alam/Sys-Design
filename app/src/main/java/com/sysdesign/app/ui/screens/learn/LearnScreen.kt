package com.sysdesign.app.ui.screens.learn

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.sysdesign.app.container
import com.sysdesign.app.data.ProgressRepository
import com.sysdesign.app.data.content.LearnLibrary
import com.sysdesign.app.data.content.QuestionReading
import com.sysdesign.app.data.content.RoadmapLinks
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.LearnNode
import com.sysdesign.app.data.model.LearnResource
import com.sysdesign.app.data.model.ResourceKind
import com.sysdesign.app.data.remote.ResourceOrigin
import com.sysdesign.app.data.remote.RoadmapCache
import com.sysdesign.app.data.remote.RoadmapState
import com.sysdesign.app.data.remote.RoadmapStore
import com.sysdesign.app.domain.Days
import com.sysdesign.app.domain.Xp
import com.sysdesign.app.domain.stats
import com.sysdesign.app.ui.components.AnimatedFlame
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.BentoCard
import com.sysdesign.app.ui.components.FlowDiagram
import com.sysdesign.app.ui.components.ScreenTopBar
import com.sysdesign.app.ui.components.SectionCard
import com.sysdesign.app.ui.components.TopicTag
import com.sysdesign.app.ui.theme.LocalExtraColors
import com.sysdesign.app.ui.theme.Palette
import com.sysdesign.app.ui.theme.accessibleAccent
import com.sysdesign.app.ui.theme.color
import com.sysdesign.app.ui.theme.inkColor
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun LearnHomeScreen(
    state: AppState,
    onOpenNode: (String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val today = Days.today()
    val stats = remember(state, today) { state.stats(today) }
    val (doneAll, totalAll) = remember(state.completedLessons) {
        LearnLibrary.overallProgress(state.completedLessons)
    }
    val nextLesson = remember(state.completedLessons) {
        LearnLibrary.allNodes.firstOrNull { it.id !in state.completedLessons }
    }
    val results = remember(query) { LearnLibrary.search(query) }
    val isSearching = query.isNotBlank()
    val roadmap = LocalContext.current.container.roadmap
    val roadmapState by roadmap.state.collectAsState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { roadmap.refreshIfStale() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Top track bar (matches UI Design 1.jpg: track pill left, streak + XP right)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Row(
                        Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        AppIcon(R.drawable.ic_learn, size = 16.dp, tint = MaterialTheme.colorScheme.primary)
                        Text("System Design", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "$doneAll/$totalAll",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        AnimatedFlame(stats.streak, size = 16.dp)
                        Text(
                            "${stats.streak}",
                            style = MaterialTheme.typography.labelMedium,
                            color = LocalExtraColors.current.flame,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("${stats.xp}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text("XP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Signature Cobalt Blue "Up Next" focus card (matches UI Design 1.jpg)
        if (!isSearching && nextLesson != null) {
            item {
                val crumbs = remember(nextLesson.id) { LearnLibrary.breadcrumb(nextLesson.id) }
                val unitTitle = crumbs.firstOrNull()?.title?.uppercase() ?: "UP NEXT"
                val rewarded = nextLesson.id in state.rewardedLessons
                Surface(
                    onClick = { onOpenNode(nextLesson.id) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Palette.Cobalt,
                    shadowElevation = if (LocalExtraColors.current.isDark) 0.dp else 4.dp,
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            "UP NEXT · $unitTitle",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            nextLesson.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            nextLesson.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(14.dp))
                        Surface(
                            onClick = { onOpenNode(nextLesson.id) },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(13.dp),
                            color = Color.White,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    if (rewarded) "Continue lesson" else "Start · +${Xp.LESSON_COMPLETED} XP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Palette.Cobalt,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search input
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
                        size = 18.dp,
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
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
            )
        }

        if (isSearching) {
            item {
                Text(
                    "${results.size} ${if (results.size == 1) "TOPIC" else "TOPICS"} FOUND",
                    style = MaterialTheme.typography.labelSmall,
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
            itemsIndexed(LearnLibrary.roots, key = { _, n -> n.id }) { index, section ->
                RootUnitCard(
                    unitNumber = index + 1,
                    node = section,
                    completed = state.completedLessons,
                    onClick = { onOpenNode(section.id) },
                    onOpenChild = onOpenNode,
                )
            }

            item {
                RoadmapStatus(roadmapState, onRetry = { scope.launch { roadmap.refresh() } })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RootUnitCard(
    unitNumber: Int,
    node: LearnNode,
    completed: Set<String>,
    onClick: () -> Unit,
    onOpenChild: (String) -> Unit,
) {
    val extra = LocalExtraColors.current
    val accent = node.topic.color()
    val ink = node.topic.inkColor()
    val (done, total) = remember(node.id, completed) { LearnLibrary.progressOf(node, completed) }
    val cache = rememberRoadmapCache()
    val (articles, videos) = remember(node.id, cache) { RoadmapStore.subtreeCounts(node, cache) }
    val allDone = done == total && total > 0
    val frac = if (total == 0) 0f else done.toFloat() / total.toFloat()

    // Left-striped Unit Header Card (matches UI Design 1.jpg & 9.jpg)
    SectionCard(accent = if (allDone) extra.correct else accent, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "UNIT $unitNumber · $done OF $total DONE",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (allDone) extra.correct else ink,
                )
                Spacer(Modifier.height(3.dp))
                Text(node.title, style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.width(12.dp))
            Box(
                Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (allDone) extra.correctContainer else ink.copy(alpha = 0.11f)),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(
                    if (allDone) R.drawable.ic_check else R.drawable.ic_learn,
                    size = 18.dp,
                    tint = if (allDone) extra.correct else ink,
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            node.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { frac },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
            color = if (allDone) extra.correct else ink,
            trackColor = extra.grid,
            strokeCap = StrokeCap.Round,
            drawStopIndicator = {},
        )

        if (node.children.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                node.children.forEach { child ->
                    val childDone = child.id in completed
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onOpenChild(child.id) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (childDone) extra.correctContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            if (childDone) {
                                AppIcon(R.drawable.ic_check, size = 12.dp, tint = extra.correct)
                            }
                            Text(
                                child.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (childDone) extra.correct else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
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
                size = 16.dp,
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

    SectionCard(accent = if (learned) extra.correct else node.topic.color(), onClick = onClick) {
        if (crumbs.isNotEmpty()) {
            Text(
                crumbs.joinToString(" › ") { it.title }.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = node.topic.inkColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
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
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(extra.correctContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(R.drawable.ic_check, size = 14.dp, tint = extra.correct)
                }
                Spacer(Modifier.width(6.dp))
            }
            AppIcon(
                R.drawable.ic_chevron_right,
                size = 16.dp,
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
    onStartQuiz: () -> Unit = {},
) {
    val node = remember(nodeId) { LearnLibrary.byId[nodeId] }
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val extra = LocalExtraColors.current

    if (node == null) {
        Column(Modifier.fillMaxSize().padding(18.dp)) {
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
        Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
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
                            AppIcon(R.drawable.ic_check, size = 13.dp, tint = extra.correct)
                            Text("DONE", style = MaterialTheme.typography.labelSmall, color = extra.correct)
                        }
                    }
                },
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Breadcrumb trail
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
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
                        Text("›", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val isLast = i == crumbs.lastIndex
                        Text(
                            crumb.title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isLast) FontWeight.Bold else FontWeight.Medium,
                            color = if (isLast) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .then(if (!isLast) Modifier.clickable { onOpenNode(crumb.id) } else Modifier)
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            // Overview Card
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
                                "$subtreeDone/$subtreeTotal DONE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(node.title, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        node.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Spacer(Modifier.height(12.dp))
                    Text(node.summary, style = MaterialTheme.typography.bodyLarge)

                    if (node.keyPoints.isNotEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        Text("KEY TAKEAWAYS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                    Text(point, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    if (node.diagram.isNotEmpty()) {
                        Spacer(Modifier.height(18.dp))
                        Text("ARCHITECTURE FLOW", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        FlowDiagram(steps = node.diagram, accent = node.topic.color())
                    }
                }
            }

            // Resources
            if (resources.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                style = MaterialTheme.typography.labelSmall,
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

            // Sub-topics
            if (node.children.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Sub-topics", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${node.children.size} ${if (node.children.size == 1) "TOPIC" else "TOPICS"}",
                            style = MaterialTheme.typography.labelSmall,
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

            // Learn → Quiz mastery check card
            item {
                val directCount = remember(node.id) { QuestionReading.questionIdsForSubtree(node.id).size }
                BentoCard(
                    style = extra.bentoBlue,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    onClick = onStartQuiz,
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "CHECK YOUR UNDERSTANDING",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.bentoBlue.accent,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text("Quiz this topic", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                if (directCount >= 3) "$directCount matched questions · quick active recall"
                                else "3–5 curated ${node.topic.label.lowercase()} questions",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = extra.bentoBlue.accent,
                        ) {
                            Text(
                                "Start",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            )
                        }
                    }
                }
            }
        }

        // Sticky bottom CTA bar
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxWidth()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    if (isLearned) {
                        OutlinedButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch { repository.toggleLessonCompleted(node.id) }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, extra.correct.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.correct),
                        ) {
                            AppIcon(R.drawable.ic_check, size = 18.dp, tint = extra.correct)
                            Spacer(Modifier.width(8.dp))
                            Text("Learned · Tap to undo", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch { repository.toggleLessonCompleted(node.id) }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            AppIcon(R.drawable.ic_check, size = 18.dp, tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (node.id in state.rewardedLessons) "Mark as learned"
                                else "Mark as learned · +${Xp.LESSON_COMPLETED} XP",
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
        ResourceKind.ARTICLE -> Palette.Cobalt
        ResourceKind.GUIDE -> Palette.Violet
        ResourceKind.PAPER -> Palette.Ember
        ResourceKind.OFFICIAL -> Palette.Mint
        ResourceKind.COURSE -> Palette.Ice
        ResourceKind.OPEN_SOURCE -> Palette.Violet
        ResourceKind.BOOK -> Palette.Ember
        ResourceKind.PODCAST -> Palette.Coral
    }
    val ink = accessibleAccent(rawAccent)
    val bgTint = rawAccent.copy(alpha = if (LocalExtraColors.current.isDark) 0.16f else 0.10f)

    SectionCard(
        onClick = onClick,
        contentPadding = PaddingValues(13.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(bgTint),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(
                    res = if (isVideo) R.drawable.ic_video else R.drawable.ic_article,
                    size = 19.dp,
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
                    if (showFree) {
                        Text(
                            "FREE",
                            style = MaterialTheme.typography.labelSmall,
                            color = LocalExtraColors.current.correct,
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(LocalExtraColors.current.correctContainer)
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        resource.source,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            AppIcon(R.drawable.ic_external, size = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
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
        accent = if (allSubtreeDone || learned) extra.correct else node.topic.color(),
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
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (allSubtreeDone || learned) extra.correctContainer
                        else ink.copy(alpha = 0.11f),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (allSubtreeDone || learned) {
                    AppIcon(R.drawable.ic_check, size = 15.dp, tint = extra.correct)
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
                Spacer(Modifier.height(5.dp))
                val meta = buildString {
                    append(formatMetaSummary(node.children.size, articles, videos))
                    if (node.children.isNotEmpty()) {
                        append(" · ")
                        append("$done/$total done")
                    }
                }
                Text(
                    meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (allSubtreeDone) extra.correct else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AppIcon(R.drawable.ic_chevron_right, size = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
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

@Composable
private fun RoadmapStatus(state: RoadmapState, onRetry: () -> Unit) {
    val text = when {
        state.loading -> "Syncing free resources from roadmap.sh…"
        state.error != null && state.cache.bySlug.isEmpty() -> "Offline · showing saved resource links."
        state.cache.fetchedAt > 0 -> "Free resources from roadmap.sh · updated " +
            DateTimeFormatter.ofPattern("d MMM").format(
                Instant.ofEpochMilli(state.cache.fetchedAt).atZone(ZoneId.systemDefault()),
            )
        else -> "Free resources from roadmap.sh/system-design"
    }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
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
        ResourceOrigin.ROADMAP -> Triple("Matched with free links from roadmap.sh.", "Open roadmap.sh", onOpenRoadmap)
        ResourceOrigin.FALLBACK -> if (loading) Triple("Loading roadmap.sh links…", null, onRetry)
        else Triple("Showing saved free picks until roadmap.sh loads.", "Retry", onRetry)
        ResourceOrigin.OWN -> Triple("Hand-picked free resources for this topic.", null, onRetry)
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
