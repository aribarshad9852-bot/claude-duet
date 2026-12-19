package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActionLogUiItem
import com.example.model.AutonomyRung
import com.example.model.ConnectorItem
import com.example.model.RiskLevel
import com.example.model.RoutineItem
import com.example.model.ToolTraceStatus
import com.example.ui.theme.DuetTheme

@Composable
private fun AgentModalContainer(
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    testTag: String,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = DuetTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp)
            .fillMaxHeight(0.86f)
            .statusBarsPadding()
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(colors.sheetBackground)
            .border(1.dp, colors.border.copy(alpha = 0.65f), RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(38.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(colors.borderStrong),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            HeaderCircleButton(
                onClick = onDismiss,
                contentDescription = "Close",
                testTag = "${testTag}_close",
                size = 40.dp,
                modifier = Modifier.align(Alignment.CenterStart),
            ) {
                Icon(HugeIcons.Cancel01, null, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 22.sp), color = colors.textPrimary)
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
            }
            if (trailing != null) Box(modifier = Modifier.align(Alignment.CenterEnd)) { trailing() }
        }
        Spacer(modifier = Modifier.height(16.dp))
        content()
    }
}

@Composable
fun ActionHistorySheet(
    logs: List<ActionLogUiItem>,
    onUndoLog: (ActionLogUiItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuetTheme.colors
    AgentModalContainer(
        title = "Action Log",
        subtitle = "${logs.size} recorded executions · Rollback & audit",
        onDismiss = onDismiss,
        testTag = "action_history_sheet",
    ) {
        if (logs.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                Text("Every tool call the agent runs will appear here.", style = MaterialTheme.typography.bodyMedium, color = colors.textTertiary)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(logs, key = { it.id }) { log ->
                    val statusTint = when (log.status) {
                        ToolTraceStatus.DONE -> colors.statusGreen
                        ToolTraceStatus.BLOCKED -> colors.statusAmber
                        ToolTraceStatus.FAILED -> colors.accent
                        ToolTraceStatus.REVERTED -> colors.textSecondary
                        else -> colors.statusBlue
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${log.toolName} · ${log.connector}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                            Text(log.status.label, style = MaterialTheme.typography.labelSmall, color = statusTint)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(log.inputSummary, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        if (log.outputSummary.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(log.outputSummary, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary.copy(alpha = 0.85f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${log.riskLevel.label} · ${log.latencyMs}ms · ${log.timestampLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textTertiary,
                            )
                            if (log.reversible && !log.reverted) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.accentTint)
                                        .clickable { onUndoLog(log) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Text("Undo", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.accentTintText)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoutinesStudioSheet(
    routines: List<RoutineItem>,
    onAddRoutine: (name: String, prompt: String, scheduleLabel: String, intervalMinutes: Int) -> Unit,
    onToggleRoutine: (String) -> Unit,
    onRunRoutineNow: (RoutineItem) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuetTheme.colors
    var showCreate by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("") }
    var selectedScheduleIdx by remember { mutableIntStateOf(0) }
    val schedules = listOf("Daily · 8 AM" to 1440, "Every 4 hrs" to 240, "Hourly" to 60, "On demand" to 0)

    AgentModalContainer(
        title = "Routines",
        subtitle = "Scheduled & one-tap phone automations",
        onDismiss = onDismiss,
        testTag = "routines_sheet",
        trailing = {
            HeaderCircleButton(
                onClick = { showCreate = !showCreate },
                contentDescription = "New routine",
                testTag = "routines_add_toggle",
                size = 40.dp,
            ) {
                Icon(if (showCreate) HugeIcons.Cancel01 else HugeIcons.Add01, null, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
            }
        },
    ) {
        if (showCreate) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.accent.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Routine name (e.g. Morning brief)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = colors.textPrimary, unfocusedTextColor = colors.textPrimary, focusedBorderColor = colors.accent, unfocusedBorderColor = colors.borderStrong),
                )
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = { Text("What should Claude Duet do?") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = colors.textPrimary, unfocusedTextColor = colors.textPrimary, focusedBorderColor = colors.accent, unfocusedBorderColor = colors.borderStrong),
                )
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    schedules.forEachIndexed { idx, (label, _) ->
                        val active = selectedScheduleIdx == idx
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) colors.accentTint else colors.secondaryButtonBg)
                                .border(1.dp, if (active) colors.accent else Color.Transparent, RoundedCornerShape(14.dp))
                                .clickable { selectedScheduleIdx = idx }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) colors.accentTintText else colors.textSecondary)
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.End)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (name.isNotBlank() && prompt.isNotBlank()) colors.accent else colors.secondaryButtonBg)
                        .clickable(enabled = name.isNotBlank() && prompt.isNotBlank()) {
                            val (label, mins) = schedules[selectedScheduleIdx]
                            onAddRoutine(name.trim(), prompt.trim(), label, mins)
                            name = ""
                            prompt = ""
                            showCreate = false
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                ) {
                    Text("Save routine", style = MaterialTheme.typography.labelLarge, color = if (name.isNotBlank() && prompt.isNotBlank()) Color.White else colors.textTertiary)
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(routines, key = { it.id }) { rt ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                        .padding(14.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rt.name, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp), color = colors.textPrimary)
                            Text("${rt.scheduleLabel} · ${rt.autonomyRung.shortLabel}", style = MaterialTheme.typography.labelSmall, color = colors.accent)
                        }
                        Switch(
                            checked = rt.enabled,
                            onCheckedChange = { onToggleRoutine(rt.id) },
                            colors = SwitchDefaults.colors(checkedTrackColor = colors.accent),
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(rt.prompt, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.primaryButtonBg)
                                .clickable { onRunRoutineNow(rt) }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text("Run now", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.primaryButtonText)
                        }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.secondaryButtonBg)
                                .clickable { onDeleteRoutine(rt.id) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text("Delete", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceControlHubSheet(
    statusSummary: String,
    isFlashlightOn: Boolean,
    isNotificationAccessEnabled: Boolean,
    isAccessibilityEnabled: Boolean,
    onRunQuickTool: (toolName: String, argsJson: String) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onDigestNotifications: () -> Unit,
    onInspectScreen: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuetTheme.colors
    AgentModalContainer(
        title = "Device Hub",
        subtitle = "Real Android phone control & opt-in OS services",
        onDismiss = onDismiss,
        testTag = "device_hub_sheet",
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                ) {
                    Text(statusSummary.ifBlank { "Tap Refresh to check device telemetry." }, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                }
            }
            item {
                Text("HARDWARE & OS ACTIONS", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.textTertiary)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HubActionChip(if (isFlashlightOn) "Flashlight ON" else "Flashlight OFF", isFlashlightOn) {
                        onRunQuickTool("toggle_flashlight", "{\"enabled\":${!isFlashlightOn}}")
                    }
                    HubActionChip("Set 7:30 Alarm") {
                        onRunQuickTool("set_alarm", "{\"hour\":7,\"minute\":30,\"label\":\"Morning focus\"}")
                    }
                    HubActionChip("5m Timer") {
                        onRunQuickTool("set_timer", "{\"seconds\":300,\"label\":\"Focus block\"}")
                    }
                    HubActionChip("Play / Pause") {
                        onRunQuickTool("media_control", "{\"action\":\"play_pause\"}")
                    }
                    HubActionChip("DND Settings") {
                        onRunQuickTool("open_dnd_settings", "{}")
                    }
                    HubActionChip("Volume 50%") {
                        onRunQuickTool("set_volume", "{\"level\":50,\"stream\":\"media\"}")
                    }
                    HubActionChip("Read Clipboard") {
                        onRunQuickTool("read_clipboard", "{}")
                    }
                    HubActionChip("Find Coffee Nearby") {
                        onRunQuickTool("open_maps", "{\"query\":\"coffee shop\"}")
                    }
                }
            }
            item {
                Text("OPT-IN POWER OS SERVICES", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.textTertiary)
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OsServiceCard(
                        title = "Notification Reader & Quick-Reply",
                        desc = "Summarizes incoming alerts and stages fast replies.",
                        enabled = isNotificationAccessEnabled,
                        primaryAction = if (isNotificationAccessEnabled) "Digest now" else "Enable in Settings",
                        onPrimary = if (isNotificationAccessEnabled) onDigestNotifications else onOpenNotificationSettings,
                    )
                    OsServiceCard(
                        title = "Screen Pilot (Accessibility)",
                        desc = "Power-user mode: reads active app screen and executes approved taps/text entry. Always shows a Stop control.",
                        enabled = isAccessibilityEnabled,
                        primaryAction = if (isAccessibilityEnabled) "Inspect screen" else "Enable in Settings",
                        onPrimary = if (isAccessibilityEnabled) onInspectScreen else onOpenAccessibilitySettings,
                    )
                }
            }
        }
    }
}

@Composable
private fun HubActionChip(
    label: String,
    active: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = DuetTheme.colors
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) colors.accentTint else colors.surfaceElevated)
            .border(1.dp, if (active) colors.accent else colors.border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = if (active) colors.accentTintText else colors.textPrimary)
    }
}

@Composable
private fun OsServiceCard(
    title: String,
    desc: String,
    enabled: Boolean,
    primaryAction: String,
    onPrimary: () -> Unit,
) {
    val colors = DuetTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, if (enabled) colors.statusGreen.copy(alpha = 0.5f) else colors.border, RoundedCornerShape(18.dp))
            .padding(14.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary, modifier = Modifier.weight(1f))
            Text(if (enabled) "ON" else "OFF", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (enabled) colors.statusGreen else colors.textTertiary)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(desc, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.primaryButtonBg)
                .clickable(onClick = onPrimary)
                .padding(horizontal = 14.dp, vertical = 9.dp),
        ) {
            Text(primaryAction, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.primaryButtonText)
        }
    }
}

@Composable
fun ConnectorConfigSheet(
    connector: ConnectorItem,
    initialEndpoint: String,
    initialToken: String,
    onSave: (endpoint: String, token: String, rung: AutonomyRung) -> Unit,
    onOpenOsSettings: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val colors = DuetTheme.colors
    var endpoint by remember(connector.id) { mutableStateOf(initialEndpoint) }
    var token by remember(connector.id) { mutableStateOf(initialToken) }
    var rung by remember(connector.id) { mutableStateOf(connector.autonomyRung) }

    val endpointLabel = when (connector.id) {
        "con_slack" -> "Slack Incoming Webhook URL"
        "con_webhook" -> "Webhook URL (Zapier / Make / n8n)"
        "con_notion" -> "Notion Database ID"
        "con_github" -> "GitHub Repo (owner/repo)"
        else -> "Optional Endpoint / Note"
    }

    AgentModalContainer(
        title = connector.name,
        subtitle = "Device-private credentials & 5-rung autonomy",
        onDismiss = onDismiss,
        testTag = "connector_config_sheet",
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text(connector.description, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }
            if (onOpenOsSettings != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(colors.accentTint)
                            .clickable(onClick = onOpenOsSettings),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Open Android System Settings", style = MaterialTheme.typography.labelLarge, color = colors.accentTintText)
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = endpoint,
                    onValueChange = { endpoint = it },
                    label = { Text(endpointLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = colors.textPrimary, unfocusedTextColor = colors.textPrimary, focusedBorderColor = colors.accent, unfocusedBorderColor = colors.borderStrong),
                )
            }
            item {
                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it },
                    label = { Text("API / OAuth Token (stored on device only)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = colors.textPrimary, unfocusedTextColor = colors.textPrimary, focusedBorderColor = colors.accent, unfocusedBorderColor = colors.borderStrong),
                )
            }
            item {
                Text("5-RUNG PERMISSION LADDER", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.textTertiary)
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AutonomyRung.entries.forEach { option ->
                        val active = rung == option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) colors.accentTint else colors.surfaceElevated)
                                .border(1.dp, if (active) colors.accent else colors.border, RoundedCornerShape(14.dp))
                                .clickable { rung = option }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(option.label, style = MaterialTheme.typography.labelLarge, color = if (active) colors.accentTintText else colors.textPrimary)
                                Text(option.description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                            }
                            if (active) Icon(HugeIcons.Tick02, null, tint = colors.accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(25.dp))
                        .background(colors.primaryButtonBg)
                        .clickable { onSave(endpoint, token, rung) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Save connector", style = MaterialTheme.typography.labelLarge, color = colors.primaryButtonText)
                }
            }
        }
    }
}
