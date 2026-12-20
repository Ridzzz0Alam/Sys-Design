package com.sysdesign.app.ui.screens.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sysdesign.app.R
import com.sysdesign.app.data.ProgressRepository
import com.sysdesign.app.data.model.Settings
import com.sysdesign.app.data.model.Topic
import com.sysdesign.app.notify.Notifications
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.CardStackArt
import com.sysdesign.app.ui.components.NodeNetworkArt
import com.sysdesign.app.ui.components.SectionCard
import com.sysdesign.app.ui.theme.LocalExtraColors
import com.sysdesign.app.ui.theme.color
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(repository: ProgressRepository, onDone: () -> Unit) {
    val pager = rememberPagerState { 3 }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val extra = LocalExtraColors.current
    var topics by remember { mutableStateOf(Topic.entries.toSet()) }
    val time = rememberTimePickerState(initialHour = 9, initialMinute = 0, is24Hour = true)
    var notifGranted by remember { mutableStateOf(Notifications.canPost(context)) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notifGranted = granted
    }

    fun finish() {
        scope.launch {
            repository.completeOnboarding(Settings(topics = topics, reminderHour = time.hour, reminderMinute = time.minute))
            onDone()
        }
    }

    Column(Modifier.fillMaxSize().padding(bottom = 20.dp)) {
        // Top Skip row
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = { finish() }) { Text("Skip") }
        }

        HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { page ->
            Column(
                Modifier.fillMaxSize().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                when (page) {
                    0 -> {
                        NodeNetworkArt(Modifier.fillMaxWidth().height(230.dp))
                        Headline(
                            "Sys Design",
                            "Think like an architect with one daily question, spaced-repetition flashcards, and 3 quick mini-games.",
                        )
                    }
                    1 -> {
                        CardStackArt(Modifier.fillMaxWidth().height(170.dp))
                        Headline("Pick your topics", "Choose what you want to practice. You can change these anytime in Settings.")
                        Spacer(Modifier.height(20.dp))
                        SectionCard(contentPadding = PaddingValues(16.dp)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Topic.entries.forEach { t ->
                                    val on = t in topics
                                    FilterChip(
                                        selected = on,
                                        onClick = { topics = if (on && topics.size > 1) topics - t else topics + t },
                                        label = { Text(t.label) },
                                        leadingIcon = { Box(Modifier.size(9.dp).clip(CircleShape).background(t.color())) },
                                    )
                                }
                            }
                        }
                    }
                    2 -> {
                        Headline(
                            "Daily reminder",
                            "Pick a time for your daily nudge. You'll also get an evening heads-up if your streak is at risk.",
                        )
                        Spacer(Modifier.height(24.dp))
                        SectionCard(contentPadding = PaddingValues(18.dp)) {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                TimeInput(state = time)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    Spacer(Modifier.height(12.dp))
                                    if (notifGranted) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            AppIcon(R.drawable.ic_check, tint = extra.correct, size = 16.dp)
                                            Text("Notifications enabled", style = MaterialTheme.typography.labelMedium, color = extra.correct)
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { permission.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                            shape = RoundedCornerShape(12.dp),
                                        ) {
                                            AppIcon(R.drawable.ic_bell, tint = MaterialTheme.colorScheme.primary, size = 16.dp)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Allow notifications")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Animated page dots
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.Center) {
            repeat(3) { i ->
                val active = pager.currentPage == i
                val w by animateDpAsState(if (active) 26.dp else 8.dp, label = "dot")
                val c by animateColorAsState(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, label = "dotc")
                Box(Modifier.padding(horizontal = 4.dp).height(8.dp).width(w).clip(CircleShape).background(c))
            }
        }

        // Primary CTA
        Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
            Button(
                onClick = {
                    if (pager.currentPage < 2) scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                    else finish()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
            ) {
                Text(
                    if (pager.currentPage < 2) "Continue" else "Start learning",
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
    }
}

@Composable
private fun Headline(title: String, body: String) {
    Spacer(Modifier.height(20.dp))
    Text(title, style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
    Spacer(Modifier.height(10.dp))
    Text(body, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
}
