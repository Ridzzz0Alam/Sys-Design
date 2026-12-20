package com.sysdesign.app.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.sysdesign.app.R
import com.sysdesign.app.data.ProgressRepository
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.ThemeMode
import com.sysdesign.app.data.model.Topic
import com.sysdesign.app.notify.Notifications
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.ScreenTopBar
import com.sysdesign.app.ui.components.SectionCard
import com.sysdesign.app.ui.theme.LocalExtraColors
import com.sysdesign.app.ui.theme.color
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(state: AppState, repository: ProgressRepository, onBack: () -> Unit) {
    val settings = state.settings
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val extra = LocalExtraColors.current
    var showTime by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    var url by remember(settings.serverUrl) { mutableStateOf(settings.serverUrl) }
    var token by remember(settings.apiToken) { mutableStateOf(settings.apiToken) }
    var showToken by remember { mutableStateOf(false) }
    var syncMessage by remember { mutableStateOf<String?>(null) }
    var syncing by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenTopBar("Settings", onBack)

        SectionCard {
            Label("REMINDERS")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(R.drawable.ic_bell, tint = MaterialTheme.colorScheme.primary, size = 18.dp)
                }
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text("Daily question", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "%02d:%02d".format(settings.reminderHour, settings.reminderMinute),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = { showTime = true },
                    shape = RoundedCornerShape(10.dp),
                ) { Text("Change") }
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = extra.grid.copy(alpha = 0.7f))
            Spacer(Modifier.height(6.dp))
            ToggleRow("Streak at risk (8 PM)", settings.eveningReminder) { on ->
                scope.launch { repository.updateSettings { it.copy(eveningReminder = on) } }
            }
            ToggleRow("Weekly summary (Sun 6 PM)", settings.weeklySummary) { on ->
                scope.launch { repository.updateSettings { it.copy(weeklySummary = on) } }
            }
            TextButton(onClick = {
                Notifications.show(context, 9, Notifications.CH_DAILY, "Test reminder", "Notifications are working!", "home")
            }) { Text("Send a test notification") }
        }

        SectionCard {
            Label("ACTIVE TOPICS")
            Text(
                "Used for daily questions and your daily flashcard queue.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Topic.entries.forEach { t ->
                    val on = t in settings.topics
                    FilterChip(
                        selected = on,
                        onClick = {
                            scope.launch {
                                repository.updateSettings { s ->
                                    val next = if (on) s.topics - t else s.topics + t
                                    s.copy(topics = next.ifEmpty { s.topics })
                                }
                            }
                        },
                        leadingIcon = { Box(Modifier.size(8.dp).clip(CircleShape).background(t.color())) },
                        label = { Text(t.label) },
                    )
                }
            }
        }

        SectionCard {
            Label("APPEARANCE")
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                ThemeMode.entries.forEachIndexed { i, mode ->
                    SegmentedButton(
                        selected = settings.themeMode == mode,
                        onClick = { scope.launch { repository.updateSettings { it.copy(themeMode = mode) } } },
                        shape = SegmentedButtonDefaults.itemShape(i, ThemeMode.entries.size),
                    ) { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                }
            }
        }

        SectionCard {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("SYNC WITH NEON", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val (badgeLabel, badgeFg, badgeBg) = when {
                    settings.serverUrl.isBlank() -> Triple("OFFLINE", MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant)
                    state.lastSyncError != null -> Triple("ERROR", extra.wrong, extra.wrongContainer)
                    state.lastSyncAt > 0 -> Triple("CONNECTED", extra.correct, extra.correctContainer)
                    else -> Triple("READY", MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
                }
                Surface(shape = RoundedCornerShape(50), color = badgeBg) {
                    Text(
                        badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Optional: point at your Sys Design server. The app works completely offline without it.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = url,
                onValueChange = { url = it.trim() },
                label = { Text("Server URL") },
                placeholder = { Text("https://my-server.example.com") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = token,
                onValueChange = { token = it.trim() },
                label = { Text("API token") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showToken = !showToken }) {
                        AppIcon(
                            if (showToken) R.drawable.ic_eye_off else R.drawable.ic_eye,
                            size = 20.dp,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            contentDescription = if (showToken) "Hide token" else "Show token",
                        )
                    }
                },
            )
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            repository.updateSettings { it.copy(serverUrl = url, apiToken = token) }
                            syncMessage = "Saved"
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                ) { Text("Save") }
                Button(
                    enabled = !syncing,
                    onClick = {
                        scope.launch {
                            syncing = true
                            repository.updateSettings { it.copy(serverUrl = url, apiToken = token) }
                            val result = repository.sync()
                            syncMessage = result.fold({ "Synced successfully" }, { "Failed: ${it.message}" })
                            syncing = false
                        }
                    },
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    AppIcon(R.drawable.ic_sync, tint = MaterialTheme.colorScheme.onPrimary, size = 16.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(if (syncing) "Syncing…" else "Sync now")
                }
            }
            syncMessage?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
            }
            if (state.lastSyncAt > 0) {
                Text(
                    "Last sync: " + DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(state.lastSyncAt)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        SectionCard {
            Label("DATA")
            OutlinedButton(
                onClick = { confirmReset = true },
                shape = RoundedCornerShape(12.dp),
            ) { Text("Reset all progress", color = MaterialTheme.colorScheme.error) }
        }
        Text(
            "Sys Design 1.0 · Blueprint Edition",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
    }

    if (showTime) {
        val picker = rememberTimePickerState(settings.reminderHour, settings.reminderMinute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTime = false },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { repository.updateSettings { it.copy(reminderHour = picker.hour, reminderMinute = picker.minute) } }
                    showTime = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showTime = false }) { Text("Cancel") } },
            text = { TimePicker(state = picker) },
        )
    }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset progress?") },
            text = { Text("This clears your answers, streak, flashcard schedule and game scores on this phone. Settings are kept.") },
            confirmButton = {
                TextButton(onClick = { scope.launch { repository.resetProgress() }; confirmReset = false }) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
