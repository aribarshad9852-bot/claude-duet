package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DuetSampleData
import com.example.model.ChannelItem
import com.example.model.ConnectorItem
import com.example.model.DocTemplate
import com.example.model.MemoryEntry
import com.example.model.SkillItem
import com.example.model.TaskStatus
import com.example.ui.theme.CalendarViolet
import com.example.ui.theme.DuetTheme
import com.example.ui.theme.GmailRed

@Composable
private fun BaseModalSheetContainer(
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    heightFraction: Float = 0.86f,
    testTag: String,
    trailingAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = DuetTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp)
            .fillMaxHeight(heightFraction)
            .statusBarsPadding()
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(colors.sheetBackground)
            .border(1.dp, colors.border.copy(alpha = 0.65f), RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag(testTag),
    ) {
        // Subtle drag handle bar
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
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 22.sp),
                    color = colors.textPrimary,
                )
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                }
            }
            if (trailingAction != null) {
                Box(modifier = Modifier.align(Alignment.CenterEnd)) { trailingAction() }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        content()
    }
}

@Composable
fun MemoryManagerSheet(
    memories: List<MemoryEntry>,
    onAddMemory: (String, String) -> Unit,
    onToggleMemory: (String) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuetTheme.colors
    var newFact by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Style") }
    val categories = listOf("Style", "Email", "Calendar", "Sales", "Personal")

    BaseModalSheetContainer(
        title = "Memory",
        subtitle = "${memories.count { it.enabled }} active notes guiding replies",
        onDismiss = onDismiss,
        testTag = "memory_sheet",
    ) {
        // Add memory box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surfaceElevated)
                .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                value = newFact,
                onValueChange = { newFact = it },
                placeholder = { Text("Add a preference or fact to remember...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.borderStrong,
                ),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                categories.forEach { cat ->
                    val active = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) colors.accentTint else colors.secondaryButtonBg)
                            .border(1.dp, if (active) colors.accent else Color.Transparent, RoundedCornerShape(14.dp))
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(cat, style = MaterialTheme.typography.labelSmall, color = if (active) colors.accentTintText else colors.textSecondary)
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (newFact.isNotBlank()) colors.accent else colors.secondaryButtonBg)
                        .clickable(enabled = newFact.isNotBlank()) {
                            onAddMemory(newFact.trim(), selectedCategory)
                            newFact = ""
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text("Save", style = MaterialTheme.typography.labelMedium, color = if (newFact.isNotBlank()) Color.White else colors.textTertiary)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(memories, key = { it.id }) { mem ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(HugeIcons.Brain02, null, tint = if (mem.enabled) colors.accent else colors.textTertiary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mem.fact, style = MaterialTheme.typography.bodyMedium, color = if (mem.enabled) colors.textPrimary else colors.textSecondary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(mem.category, style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                    }
                    Switch(
                        checked = mem.enabled,
                        onCheckedChange = { onToggleMemory(mem.id) },
                        colors = SwitchDefaults.colors(checkedTrackColor = colors.accent),
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable { onDeleteMemory(mem.id) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(HugeIcons.Delete02, "Delete memory", tint = colors.textTertiary, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SkillsLibrarySheet(
    skills: List<SkillItem>,
    onToggleSkill: (String) -> Unit,
    onAddSkill: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuetTheme.colors
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var showCreate by remember { mutableStateOf(false) }

    BaseModalSheetContainer(
        title = "Skills",
        subtitle = "${skills.count { it.enabled }} enabled workflows",
        onDismiss = onDismiss,
        testTag = "skills_sheet",
        trailingAction = {
            HeaderCircleButton(
                onClick = { showCreate = !showCreate },
                contentDescription = "Add custom skill",
                testTag = "skills_add_toggle",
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
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Skill name (e.g., Board recap)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.borderStrong,
                    ),
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    placeholder = { Text("What should this workflow do?") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.borderStrong,
                    ),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.End)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (name.isNotBlank()) colors.accent else colors.secondaryButtonBg)
                        .clickable(enabled = name.isNotBlank()) {
                            onAddSkill(name.trim(), desc.trim().ifEmpty { "Custom Claude Duet workflow" })
                            name = ""
                            desc = ""
                            showCreate = false
                        }
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                ) {
                    Text("Create skill", style = MaterialTheme.typography.labelLarge, color = if (name.isNotBlank()) Color.White else colors.textTertiary)
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(skills, key = { it.id }) { skill ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (skill.enabled) colors.accentTint else colors.secondaryButtonBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(HugeIcons.Sparkles, null, tint = if (skill.enabled) colors.accent else colors.textTertiary, modifier = Modifier.size(19.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(skill.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                            Text("· ${skill.usageCount} uses", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(skill.description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = skill.enabled,
                        onCheckedChange = { onToggleSkill(skill.id) },
                        colors = SwitchDefaults.colors(checkedTrackColor = colors.accent),
                    )
                }
            }
        }
    }
}

@Composable
fun ConnectorsHubSheet(
    connectors: List<ConnectorItem>,
    onToggleConnector: (String) -> Unit,
    onConfigureConnector: (String) -> Unit = {},
    onSyncAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuetTheme.colors
    val anySyncing = connectors.any { it.isSyncing }
    val infinite = rememberInfiniteTransition(label = "sync_rot")
    val rot by infinite.animateFloat(0f, 360f, infiniteRepeatable(tween(900, easing = LinearEasing)), label = "sync_angle")

    BaseModalSheetContainer(
        title = "Connectors",
        subtitle = "${connectors.count { it.connected }} of ${connectors.size} active · Tap any row to configure",
        onDismiss = onDismiss,
        testTag = "connectors_sheet",
        trailingAction = {
            HeaderCircleButton(
                onClick = onSyncAll,
                contentDescription = "Sync all connectors",
                testTag = "connectors_sync_all",
                size = 40.dp,
            ) {
                Icon(
                    imageVector = HugeIcons.Refresh,
                    contentDescription = null,
                    tint = if (anySyncing) colors.accent else colors.textPrimary,
                    modifier = Modifier
                        .size(19.dp)
                        .rotate(if (anySyncing) rot else 0f),
                )
            }
        },
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(connectors, key = { it.id }) { con ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                        .clickable { onConfigureConnector(con.id) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.secondaryButtonBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        when (con.id) {
                            "con_gmail" -> MailBadgeIcon(size = 20.dp)
                            "con_slack" -> SlackGlyph(size = 20.dp)
                            "con_cal" -> Icon(HugeIcons.Calendar03, null, tint = CalendarViolet, modifier = Modifier.size(19.dp))
                            "con_phone" -> Icon(HugeIcons.Settings02, null, tint = colors.accent, modifier = Modifier.size(19.dp))
                            "con_notifications" -> Icon(HugeIcons.Notification02, null, tint = if (con.connected) colors.statusGreen else colors.textTertiary, modifier = Modifier.size(19.dp))
                            else -> Icon(HugeIcons.Layers01, null, tint = if (con.connected) colors.accent else colors.textTertiary, modifier = Modifier.size(19.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(con.name, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp), color = colors.textPrimary)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.accentTint)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Text(con.autonomyRung.shortLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = colors.accentTintText)
                            }
                        }
                        Text(con.description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (con.isSyncing) "Syncing…" else if (con.connected) con.syncedSummary else "Tap to configure",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (con.isSyncing) colors.accent else if (con.connected) colors.statusGreen else colors.textTertiary,
                        )
                    }
                    Switch(
                        checked = con.connected,
                        onCheckedChange = { onToggleConnector(con.id) },
                        colors = SwitchDefaults.colors(checkedTrackColor = colors.accent),
                    )
                }
            }
        }
    }
}

@Composable
fun TemplateGallerySheet(
    onCreateFromTemplate: (String, DocTemplate) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuetTheme.colors
    var customTitle by remember { mutableStateOf("") }

    BaseModalSheetContainer(
        title = "Create document",
        subtitle = "Choose a starter template",
        onDismiss = onDismiss,
        heightFraction = 0.72f,
        testTag = "template_gallery_sheet",
    ) {
        OutlinedTextField(
            value = customTitle,
            onValueChange = { customTitle = it },
            placeholder = { Text("Optional document title...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.borderStrong,
            ),
        )
        Spacer(modifier = Modifier.height(14.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(DuetSampleData.docTemplates, key = { it.id }) { tpl ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                        .clickable {
                            onCreateFromTemplate(customTitle.trim().ifEmpty { tpl.title }, tpl)
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.accentTint),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(HugeIcons.File02, null, tint = colors.accent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tpl.title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp), color = colors.textPrimary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(tpl.description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun ComposerQuickActionsSheet(
    onAttach: (String) -> Unit,
    onRunPrompt: (String) -> Unit,
    onPlayDemoScene: () -> Unit,
    onOpenNewTask: () -> Unit,
    onPickPhoto: () -> Unit = {},
    onOpenDeviceHub: () -> Unit = {},
    onOpenRoutines: () -> Unit = {},
    onOpenActionHistory: () -> Unit = {},
    onDigestNotifications: () -> Unit = {},
    onInspectScreen: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    val colors = DuetTheme.colors
    BaseModalSheetContainer(
        title = "Agent tools",
        subtitle = "Attach a photo, control your phone, or run a workflow",
        onDismiss = onDismiss,
        heightFraction = 0.78f,
        testTag = "composer_actions_sheet",
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            item {
                Text("ATTACH CONTEXT", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.textTertiary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AttachOptionChip("Pick Photo", HugeIcons.Image01, Modifier.weight(1f), onPickPhoto)
                    AttachOptionChip("Device Hub", HugeIcons.Settings02, Modifier.weight(1f), onOpenDeviceHub)
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text("REAL PHONE AGENT", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.textTertiary)
                Spacer(modifier = Modifier.height(6.dp))
            }
            item { QuickActionRow("Digest notifications", "Summarize alerts & stage replies", HugeIcons.Notification02, colors.accent, onDigestNotifications) }
            item { QuickActionRow("Inspect active screen", "Opt-in Screen Pilot reading", HugeIcons.Layers01, colors.statusBlue, onInspectScreen) }
            item { QuickActionRow("Routines Studio", "Scheduled & one-tap automations", HugeIcons.Clock01, colors.statusGreen, onOpenRoutines) }
            item { QuickActionRow("Action Log", "Audit trail & 1-tap rollback", HugeIcons.CheckList, colors.textPrimary, onOpenActionHistory) }
            item {
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 8.dp))
                Text("QUICK PROMPTS", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.textTertiary)
                Spacer(modifier = Modifier.height(6.dp))
            }
            item { QuickActionRow("Check phone status", "Battery, network, ringer & storage", HugeIcons.Sparkles, colors.accent) { onRunPrompt("Check my device status and suggest anything to clean up.") } }
            item { QuickActionRow("Set a 7:30 AM alarm", "Opens Clock pre-filled", HugeIcons.Clock01, colors.statusAmber) { onRunPrompt("Set an alarm for 7:30 AM labeled Morning focus") } }
            item { QuickActionRow("Draft email to Maya", "Staged in Gmail composer", HugeIcons.Mail01, GmailRed) { onRunPrompt("Draft an email to Maya confirming Thursday at 10 AM") } }
            item { QuickActionRow("Create a task", "Add straight to synced Tasks", HugeIcons.CheckmarkCircle02, colors.statusGreen) { onOpenNewTask() } }
            item { QuickActionRow("Try guided agent prompt", "Run next real Gemini scenario", HugeIcons.Play, colors.accentBright) { onPlayDemoScene() } }
        }
    }
}

@Composable
private fun AttachOptionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = DuetTheme.colors
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, null, tint = colors.accent, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
    }
}

@Composable
private fun QuickActionRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color? = null,
    onClick: () -> Unit,
) {
    val colors = DuetTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surfaceElevated),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = iconTint ?: colors.textPrimary, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        }
    }
}

@Composable
fun NewTaskFormSheet(
    channels: List<ChannelItem>,
    initialChannelId: String,
    onCreate: (title: String, detail: String, status: TaskStatus, channelId: String, upNext: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuetTheme.colors
    var title by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(TaskStatus.NEEDS_INPUT) }
    var channelId by remember { mutableStateOf(initialChannelId) }
    var upNext by remember { mutableStateOf(false) }

    BaseModalSheetContainer(
        title = "New task",
        onDismiss = onDismiss,
        heightFraction = 0.72f,
        testTag = "new_task_sheet",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.borderStrong,
                ),
            )
            OutlinedTextField(
                value = detail,
                onValueChange = { detail = it },
                label = { Text("Details or context") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.borderStrong,
                ),
            )

            Text("STATUS", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.textTertiary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(TaskStatus.READY_FOR_REVIEW, TaskStatus.NEEDS_INPUT, TaskStatus.WORKING).forEach { st ->
                    val active = status == st
                    val badgeColor = when (st) {
                        TaskStatus.READY_FOR_REVIEW -> colors.statusGreen
                        TaskStatus.NEEDS_INPUT -> colors.statusAmber
                        else -> colors.statusBlue
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (active) badgeColor.copy(alpha = 0.18f) else colors.surfaceElevated)
                            .border(1.dp, if (active) badgeColor else colors.border, RoundedCornerShape(16.dp))
                            .clickable { status = st }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(st.label, style = MaterialTheme.typography.labelSmall, color = if (active) badgeColor else colors.textSecondary)
                    }
                }
            }

            Text("CHANNEL", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.textTertiary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                channels.forEach { ch ->
                    val active = channelId == ch.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (active) colors.accentTint else colors.surfaceElevated)
                            .border(1.dp, if (active) colors.accent else colors.border, RoundedCornerShape(16.dp))
                            .clickable { channelId = ch.id }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(ch.name, style = MaterialTheme.typography.labelSmall, color = if (active) colors.accentTintText else colors.textSecondary)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Place in Up next", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                Switch(
                    checked = upNext,
                    onCheckedChange = { upNext = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.accent),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(if (title.isNotBlank()) colors.primaryButtonBg else colors.secondaryButtonBg)
                    .clickable(enabled = title.isNotBlank()) {
                        onCreate(title.trim(), detail.trim().ifEmpty { "Created just now" }, status, channelId, upNext)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Add task",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (title.isNotBlank()) colors.primaryButtonText else colors.textTertiary,
                )
            }
        }
    }
}
