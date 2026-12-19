package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DuetSampleData
import com.example.model.ActionLogUiItem
import com.example.model.AutonomyRung
import com.example.model.ChannelItem
import com.example.model.ConnectorItem
import com.example.model.DocTemplate
import com.example.model.DuetUiState
import com.example.model.ForecastScenario
import com.example.model.ProposalTimelineRow
import com.example.model.RoutineItem
import com.example.model.SessionComputer
import com.example.model.SheetType
import com.example.model.TaskStatus
import com.example.ui.theme.CalendarViolet
import com.example.ui.theme.DuetTheme
import com.example.ui.theme.TerracottaBright
import com.example.ui.theme.TerracottaDeep
import com.example.ui.theme.TerracottaSoft
import kotlinx.coroutines.delay

@Composable
fun DuetSheetOverlayHost(
    uiState: DuetUiState,
    onDismiss: () -> Unit,
    onCheckComputerAgain: () -> Unit,
    onSelectComputer: (String) -> Unit,
    onAddComputer: (String) -> Unit,
    onNewSessionClick: () -> Unit,
    onMorningBriefPrepFinished: () -> Unit,
    onToggleBriefItem: (String) -> Unit,
    onOpenMayaEmail: () -> Unit,
    onProposalEditFinished: () -> Unit,
    onUpdateProposalScope: (String) -> Unit,
    onAddProposalPhase: (String, String, String) -> Unit,
    onSelectForecastScenario: (ForecastScenario) -> Unit,
    onSelectQuarterIndex: (Int) -> Unit,
    onSaveDocBody: (String, String, String) -> Unit,
    onDuplicateDoc: (String) -> Unit,
    onDeleteDoc: (String) -> Unit,
    onAddMemory: (String, String) -> Unit,
    onToggleMemory: (String) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onToggleSkill: (String) -> Unit,
    onAddSkill: (String, String) -> Unit,
    onToggleConnector: (String) -> Unit,
    onSyncAllConnectors: () -> Unit,
    onCreateFromTemplate: (String, DocTemplate) -> Unit,
    onAttachFromSheet: (String) -> Unit,
    onRunPromptFromSheet: (String) -> Unit,
    onPlayDemoSceneFromSheet: () -> Unit,
    onOpenNewTaskForm: () -> Unit,
    onCreateTaskFull: (String, String, TaskStatus, String, Boolean) -> Unit,
    onToast: (String) -> Unit,
    onConfigureConnector: (String) -> Unit = {},
    onPickPhoto: () -> Unit = {},
    onOpenDeviceHub: () -> Unit = {},
    onOpenRoutines: () -> Unit = {},
    onOpenActionHistory: () -> Unit = {},
    onDigestNotifications: () -> Unit = {},
    onInspectScreen: () -> Unit = {},
    onUndoActionLog: (ActionLogUiItem) -> Unit = {},
    onAddRoutine: (String, String, String, Int) -> Unit = { _, _, _, _ -> },
    onToggleRoutine: (String) -> Unit = {},
    onRunRoutineNow: (RoutineItem) -> Unit = {},
    onDeleteRoutine: (String) -> Unit = {},
    onRunQuickPhoneTool: (String, String) -> Unit = { _, _ -> },
    onOpenNotificationSettings: () -> Unit = {},
    onOpenAccessibilitySettings: () -> Unit = {},
    getConnectorEndpoint: (String) -> String = { "" },
    getConnectorToken: (String) -> String = { "" },
    onSaveConnectorConfig: (String, String, String, AutonomyRung) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    val activeSheet = uiState.activeSheet
    val colors = DuetTheme.colors

    if (activeSheet != null) {
        BackHandler { onDismiss() }
    }

    AnimatedVisibility(
        visible = activeSheet != null,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(180)),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.scrim)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter,
        ) {
            AnimatedVisibility(
                visible = activeSheet != null,
                enter = slideInVertically(
                    initialOffsetY = { it / 2 },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow),
                ) + fadeIn(tween(180)),
                exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(tween(160)),
            ) {
                when (activeSheet) {
                    is SheetType.Sessions -> SessionsSheetContent(
                        computers = uiState.computers,
                        lastCheckedText = uiState.lastCheckedText,
                        isChecking = uiState.isCheckingComputer,
                        onDismiss = onDismiss,
                        onCheckAgain = onCheckComputerAgain,
                        onSelectComputer = onSelectComputer,
                        onAddComputer = onAddComputer,
                        onNewSession = onNewSessionClick,
                    )

                    is SheetType.MorningBrief -> MorningBriefSheetContent(
                        prepDone = uiState.isMorningBriefPrepDone,
                        completedBriefItems = uiState.completedBriefItems,
                        onPrepFinished = onMorningBriefPrepFinished,
                        onToggleBriefItem = onToggleBriefItem,
                        onOpenMayaEmail = onOpenMayaEmail,
                        onDismiss = onDismiss,
                        onToast = onToast,
                    )

                    is SheetType.CustomerProposal -> CustomerProposalSheetContent(
                        editDone = uiState.isProposalEdited,
                        scopeText = uiState.proposalScope,
                        rows = uiState.proposalRows,
                        onEditFinished = onProposalEditFinished,
                        onUpdateScope = onUpdateProposalScope,
                        onAddPhase = onAddProposalPhase,
                        onDismiss = onDismiss,
                        onToast = onToast,
                    )

                    is SheetType.RevenueForecast -> RevenueForecastSheetContent(
                        scenario = uiState.forecastScenario,
                        selectedQuarterIndex = uiState.selectedQuarterIndex,
                        onSelectScenario = onSelectForecastScenario,
                        onSelectQuarter = onSelectQuarterIndex,
                        onDismiss = onDismiss,
                        onToast = onToast,
                    )

                    is SheetType.GenericDoc -> GenericDocSheetContent(
                        docId = activeSheet.docId,
                        initialTitle = activeSheet.title,
                        subtitle = activeSheet.subtitle,
                        initialBody = activeSheet.body,
                        onSave = onSaveDocBody,
                        onDuplicate = onDuplicateDoc,
                        onDelete = onDeleteDoc,
                        onDismiss = onDismiss,
                    )

                    is SheetType.MemoryManager -> MemoryManagerSheet(
                        memories = uiState.memories,
                        onAddMemory = onAddMemory,
                        onToggleMemory = onToggleMemory,
                        onDeleteMemory = onDeleteMemory,
                        onDismiss = onDismiss,
                    )

                    is SheetType.SkillsLibrary -> SkillsLibrarySheet(
                        skills = uiState.skills,
                        onToggleSkill = onToggleSkill,
                        onAddSkill = onAddSkill,
                        onDismiss = onDismiss,
                    )

                    is SheetType.ConnectorsHub -> ConnectorsHubSheet(
                        connectors = uiState.connectors,
                        onToggleConnector = onToggleConnector,
                        onConfigureConnector = onConfigureConnector,
                        onSyncAll = onSyncAllConnectors,
                        onDismiss = onDismiss,
                    )

                    is SheetType.TemplateGallery -> TemplateGallerySheet(
                        onCreateFromTemplate = onCreateFromTemplate,
                        onDismiss = onDismiss,
                    )

                    is SheetType.ComposerQuickActions -> ComposerQuickActionsSheet(
                        onAttach = onAttachFromSheet,
                        onRunPrompt = onRunPromptFromSheet,
                        onPlayDemoScene = onPlayDemoSceneFromSheet,
                        onOpenNewTask = onOpenNewTaskForm,
                        onPickPhoto = onPickPhoto,
                        onOpenDeviceHub = onOpenDeviceHub,
                        onOpenRoutines = onOpenRoutines,
                        onOpenActionHistory = onOpenActionHistory,
                        onDigestNotifications = onDigestNotifications,
                        onInspectScreen = onInspectScreen,
                        onDismiss = onDismiss,
                    )

                    is SheetType.NewTaskForm -> NewTaskFormSheet(
                        channels = uiState.channels,
                        initialChannelId = uiState.selectedChannelId,
                        onCreate = onCreateTaskFull,
                        onDismiss = onDismiss,
                    )

                    is SheetType.ActionHistory -> ActionHistorySheet(
                        logs = uiState.actionLogs,
                        onUndoLog = onUndoActionLog,
                        onDismiss = onDismiss,
                    )

                    is SheetType.RoutinesStudio -> RoutinesStudioSheet(
                        routines = uiState.routines,
                        onAddRoutine = onAddRoutine,
                        onToggleRoutine = onToggleRoutine,
                        onRunRoutineNow = onRunRoutineNow,
                        onDeleteRoutine = onDeleteRoutine,
                        onDismiss = onDismiss,
                    )

                    is SheetType.DeviceHub -> DeviceControlHubSheet(
                        statusSummary = uiState.deviceStatusSummary,
                        isFlashlightOn = uiState.isFlashlightOn,
                        isNotificationAccessEnabled = uiState.isNotificationAccessEnabled,
                        isAccessibilityEnabled = uiState.isAccessibilityEnabled,
                        onRunQuickTool = onRunQuickPhoneTool,
                        onOpenNotificationSettings = onOpenNotificationSettings,
                        onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                        onDigestNotifications = onDigestNotifications,
                        onInspectScreen = onInspectScreen,
                        onDismiss = onDismiss,
                    )

                    is SheetType.ConnectorConfig -> {
                        val connector = uiState.connectors.find { it.id == activeSheet.connectorId }
                        if (connector != null) {
                            val osSettingsAction: (() -> Unit)? = when (connector.id) {
                                "con_notifications" -> onOpenNotificationSettings
                                "con_screen_pilot" -> onOpenAccessibilitySettings
                                else -> null
                            }
                            ConnectorConfigSheet(
                                connector = connector,
                                initialEndpoint = getConnectorEndpoint(connector.id),
                                initialToken = getConnectorToken(connector.id),
                                onSave = { endpoint, token, rung ->
                                    onSaveConnectorConfig(connector.id, endpoint, token, rung)
                                },
                                onOpenOsSettings = osSettingsAction,
                                onDismiss = onDismiss,
                            )
                        }
                    }

                    null -> Unit
                }
            }
        }
    }
}

@Composable
private fun SessionsSheetContent(
    computers: List<SessionComputer>,
    lastCheckedText: String,
    isChecking: Boolean,
    onDismiss: () -> Unit,
    onCheckAgain: () -> Unit,
    onSelectComputer: (String) -> Unit,
    onAddComputer: (String) -> Unit,
    onNewSession: () -> Unit,
) {
    val colors = DuetTheme.colors
    var showAddForm by remember { mutableStateOf(false) }
    var newCompName by remember { mutableStateOf("") }
    val localComputers = computers.filter { !it.isCloud }
    val cloudComputers = computers.filter { it.isCloud }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp)
            .fillMaxHeight(0.90f)
            .statusBarsPadding()
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(colors.sheetBackground)
            .border(1.dp, colors.border.copy(alpha = 0.6f), RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
            .testTag("sessions_sheet"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            HeaderCircleButton(onClick = onDismiss, contentDescription = "Close sessions", testTag = "sessions_close_button", size = 40.dp, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(HugeIcons.Cancel01, null, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
            }
            Text("Sessions", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 22.sp), color = colors.textPrimary, modifier = Modifier.align(Alignment.Center))
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surfaceElevated)
                .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                .clickable(role = Role.Button, onClick = onNewSession)
                .padding(horizontal = 18.dp)
                .testTag("sessions_new_button"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(HugeIcons.Add01, null, tint = colors.textPrimary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text("New session", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp), color = colors.textPrimary)
        }

        Spacer(modifier = Modifier.height(22.dp))
        Text("Computers", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = colors.textSecondary, modifier = Modifier.padding(start = 6.dp, bottom = 8.dp))

        localComputers.forEach { comp ->
            ComputerRow(
                comp = comp,
                onClick = { onSelectComputer(comp.id) },
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = colors.textSecondary)) { append(if (isChecking) "Checking computers… " else "$lastCheckedText · ") }
                if (!isChecking) {
                    withStyle(SpanStyle(color = colors.linkBlue, fontWeight = FontWeight.Medium)) { append("Check again") }
                }
            },
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
            modifier = Modifier
                .clickable(enabled = !isChecking, onClick = onCheckAgain)
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .testTag("sessions_check_again"),
        )

        Spacer(modifier = Modifier.height(18.dp))
        Text("In the cloud", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = colors.textSecondary, modifier = Modifier.padding(start = 6.dp, bottom = 8.dp))

        cloudComputers.forEach { comp ->
            ComputerRow(comp = comp, onClick = { onSelectComputer(comp.id) })
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (showAddForm) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.accent.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = newCompName,
                    onValueChange = { newCompName = it },
                    placeholder = { Text("Device name (e.g., Studio Mac Mini)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.borderStrong,
                    ),
                )
                Row(modifier = Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showAddForm = false }) { Text("Cancel", color = colors.textSecondary) }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (newCompName.isNotBlank()) colors.accent else colors.secondaryButtonBg)
                            .clickable(enabled = newCompName.isNotBlank()) {
                                onAddComputer(newCompName.trim())
                                newCompName = ""
                                showAddForm = false
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) { Text("Pair", style = MaterialTheme.typography.labelLarge, color = if (newCompName.isNotBlank()) Color.White else colors.textTertiary) }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                    .clickable(role = Role.Button) { showAddForm = true }
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(HugeIcons.Add01, null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Add a computer", style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp), color = colors.textSecondary)
            }
        }
    }
}

@Composable
private fun ComputerRow(comp: SessionComputer, onClick: () -> Unit) {
    val colors = DuetTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, if (comp.isActive) colors.accent.copy(alpha = 0.7f) else colors.border, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (comp.isCloud) HugeIcons.Cloud else HugeIcons.Laptop,
            contentDescription = null,
            tint = if (comp.isActive) colors.statusGreen else colors.textSecondary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(comp.name, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp), color = colors.textPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(if (comp.isOnline) colors.statusGreen else colors.textTertiary))
                Spacer(modifier = Modifier.width(6.dp))
                Text(comp.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            }
        }
        if (comp.isActive) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.accentTint)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) { Text("Active", style = MaterialTheme.typography.labelSmall, color = colors.accentTintText) }
        }
    }
}

@Composable
private fun ArtifactFloatingSheetFrame(
    title: String,
    statusDotColor: Color,
    statusText: String,
    statusPulsing: Boolean,
    shareText: String,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    extraActions: (@Composable () -> Unit)? = null,
    testTag: String,
    content: @Composable () -> Unit,
) {
    val colors = DuetTheme.colors
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp)
            .padding(horizontal = 10.dp)
            .padding(bottom = 14.dp)
            .navigationBarsPadding()
            .fillMaxHeight(0.84f)
            .shadow(24.dp, RoundedCornerShape(32.dp))
            .clip(RoundedCornerShape(32.dp))
            .background(colors.sheetBackground)
            .border(1.dp, colors.borderStrong.copy(alpha = 0.65f), RoundedCornerShape(32.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                HeaderCircleButton(onClick = onDismiss, contentDescription = "Close sheet", testTag = "${testTag}_close", size = 38.dp) {
                    Icon(HugeIcons.Cancel01, null, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (extraActions != null) extraActions()
                    HeaderCircleButton(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, title)
                                putExtra(Intent.EXTRA_TEXT, "$title\n\n$shareText")
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share $title"))
                        },
                        contentDescription = "Share document",
                        testTag = "${testTag}_share",
                        size = 38.dp,
                    ) { Icon(HugeIcons.Share08, null, tint = colors.textPrimary, modifier = Modifier.size(17.dp)) }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Tab 1", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                Icon(HugeIcons.ArrowDown01, null, tint = colors.textSecondary, modifier = Modifier.size(15.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 29.sp), color = colors.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                MetaChip { Icon(HugeIcons.Calendar03, null, tint = colors.textSecondary, modifier = Modifier.size(12.dp)); Text("Today", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary) }
                MetaChip { MascotMiniIcon(size = 12.dp); Text("Claude Duet", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary) }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                PulsingStatusDot(color = statusDotColor, isPulsing = statusPulsing)
                Text(statusText, style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp), color = if (statusPulsing) statusDotColor else colors.textSecondary)
            }

            Spacer(modifier = Modifier.height(16.dp))
            content()
            Spacer(modifier = Modifier.height(80.dp))
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp)
                .size(46.dp)
                .shadow(10.dp, CircleShape)
                .clip(CircleShape)
                .background(colors.surfaceElevated)
                .border(1.dp, colors.borderStrong, CircleShape)
                .clickable(role = Role.Button, onClick = onEdit),
            contentAlignment = Alignment.Center,
        ) {
            Icon(HugeIcons.PencilEdit01, "Edit document", tint = colors.textPrimary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun MetaChip(content: @Composable () -> Unit) {
    val colors = DuetTheme.colors
    Row(
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(colors.secondaryButtonBg).padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) { content() }
}

@Composable
private fun MorningBriefSheetContent(
    prepDone: Boolean,
    completedBriefItems: Set<String>,
    onPrepFinished: () -> Unit,
    onToggleBriefItem: (String) -> Unit,
    onOpenMayaEmail: () -> Unit,
    onDismiss: () -> Unit,
    onToast: (String) -> Unit,
) {
    val colors = DuetTheme.colors
    LaunchedEffect(prepDone) {
        if (!prepDone) {
            delay(1100)
            onPrepFinished()
        }
    }

    ArtifactFloatingSheetFrame(
        title = "Morning brief",
        statusDotColor = if (prepDone) colors.accent else colors.statusAmber,
        statusText = if (prepDone) "Prep opened by Claude Duet · just now" else "Claude Duet is working",
        statusPulsing = !prepDone,
        shareText = "• Reply to 3 emails\n• Decide: move the offsite?\n• 10 am pricing review prep\n• 2 items can wait",
        onDismiss = onDismiss,
        onEdit = { onToast("Morning brief updated") },
        testTag = "morning_brief_sheet",
    ) {
        BriefCardRow(
            checked = "emails" in completedBriefItems,
            icon = { MailBadgeIcon(size = 20.dp) },
            title = "Reply to 3 emails",
            subtitle = "Tap to open Maya's staged reply",
            onClick = { onOpenMayaEmail() },
        )
        Spacer(modifier = Modifier.height(10.dp))
        BriefCardRow(
            checked = "offsite" in completedBriefItems,
            icon = { SlackGlyph(size = 20.dp) },
            title = "Decide: move the offsite?",
            subtitle = "Tap to mark decided (Nov 21 works for all)",
            onClick = { onToggleBriefItem("offsite") },
        )
        Spacer(modifier = Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.surfaceElevated)
                .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                .padding(14.dp),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(CalendarViolet.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) { Icon(HugeIcons.Calendar03, null, tint = CalendarViolet, modifier = Modifier.size(15.dp)) }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("10 am pricing review", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp), color = colors.textPrimary)
                        Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(colors.secondaryButtonBg).padding(horizontal = 7.dp, vertical = 2.dp)) {
                            Text("Prep open", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = colors.textSecondary)
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text("The pre-read, the latest from Slack, 5 attendees", style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = colors.textSecondary)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.secondaryButtonBg.copy(alpha = 0.7f)).padding(12.dp),
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = colors.textPrimary, fontWeight = FontWeight.SemiBold)) { append("Prep. ") }
                        withStyle(SpanStyle(color = colors.textSecondary)) { append("The proposal to read first, yesterday's thread in #pricing, and talking points on phased rollout pricing.") }
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        BriefCardRow(
            checked = "wait" in completedBriefItems,
            icon = {
                Box(modifier = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)).background(colors.secondaryButtonBg), contentAlignment = Alignment.Center) {
                    Text("2", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                }
            },
            title = "Can wait",
            subtitle = "The expense report and the newsletter draft",
            onClick = { onToggleBriefItem("wait") },
        )
    }
}

@Composable
private fun BriefCardRow(
    checked: Boolean,
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val colors = DuetTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, if (checked) colors.statusGreen.copy(alpha = 0.5f) else colors.border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp), color = if (checked) colors.textSecondary else colors.textPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = colors.textSecondary)
        }
        if (checked) {
            Icon(HugeIcons.Tick02, "Done", tint = colors.statusGreen, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun CustomerProposalSheetContent(
    editDone: Boolean,
    scopeText: String,
    rows: List<ProposalTimelineRow>,
    onEditFinished: () -> Unit,
    onUpdateScope: (String) -> Unit,
    onAddPhase: (String, String, String) -> Unit,
    onDismiss: () -> Unit,
    onToast: (String) -> Unit,
) {
    val colors = DuetTheme.colors
    var visibleRows by remember(rows.size) { mutableIntStateOf(if (editDone) rows.size else 0) }
    var isEditingScope by remember { mutableStateOf(false) }
    var draftScope by remember(scopeText) { mutableStateOf(scopeText) }
    var showAddPhase by remember { mutableStateOf(false) }
    var phaseName by remember { mutableStateOf("") }
    var phaseScope by remember { mutableStateOf("") }
    var phaseWhen by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (!editDone) {
            delay(400)
            visibleRows = 1
            delay(550)
            visibleRows = rows.size
            delay(300)
            onEditFinished()
        }
    }

    ArtifactFloatingSheetFrame(
        title = "Customer proposal",
        statusDotColor = colors.accent,
        statusText = if (editDone) "Edited by Claude Duet · just now" else "Claude Duet is editing",
        statusPulsing = !editDone,
        shareText = "Scope: $scopeText\n\nTimeline:\n" + rows.joinToString("\n") { "${it.phase}: ${it.scope} (${it.whenLabel})" },
        onDismiss = onDismiss,
        onEdit = {
            if (isEditingScope) {
                onUpdateScope(draftScope)
                isEditingScope = false
                onToast("Saved proposal scope")
            } else {
                isEditingScope = true
            }
        },
        testTag = "customer_proposal_sheet",
    ) {
        Text("Scope", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        if (isEditingScope) {
            OutlinedTextField(
                value = draftScope,
                onValueChange = { draftScope = it },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.accent,
                ),
            )
            TextButton(onClick = {
                onUpdateScope(draftScope)
                isEditingScope = false
                onToast("Saved scope")
            }) { Text("Save scope", color = colors.accent) }
        } else {
            Text(scopeText, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }

        Spacer(modifier = Modifier.height(18.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Timeline", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
            Text(
                text = "+ Add phase",
                style = MaterialTheme.typography.labelMedium,
                color = colors.accent,
                modifier = Modifier.clickable { showAddPhase = !showAddPhase }.padding(4.dp),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Text("Phase", style = MaterialTheme.typography.labelMedium, color = colors.textTertiary, modifier = Modifier.weight(1f))
            Text("Scope", style = MaterialTheme.typography.labelMedium, color = colors.textTertiary, modifier = Modifier.weight(1.1f))
            Text("When", style = MaterialTheme.typography.labelMedium, color = colors.textTertiary, modifier = Modifier.weight(0.8f))
        }
        HorizontalDivider(color = colors.divider)
        rows.forEachIndexed { idx, row ->
            AnimatedVisibility(visible = idx < visibleRows || editDone, enter = fadeIn(tween(340))) {
                Column {
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                        Text(row.phase, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = colors.textPrimary, modifier = Modifier.weight(1f))
                        Text(row.scope, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary, modifier = Modifier.weight(1.1f))
                        Text(row.whenLabel, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary, modifier = Modifier.weight(0.8f))
                    }
                    HorizontalDivider(color = colors.divider)
                }
            }
        }

        AnimatedVisibility(visible = showAddPhase) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(14.dp)).background(colors.surfaceElevated).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(phaseName, { phaseName = it }, placeholder = { Text("3. Expansion") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phaseScope, { phaseScope = it }, placeholder = { Text("APAC teams") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phaseWhen, { phaseWhen = it }, placeholder = { Text("May") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                TextButton(
                    onClick = {
                        if (phaseName.isNotBlank()) {
                            onAddPhase(phaseName.trim(), phaseScope.trim().ifEmpty { "Selected teams" }, phaseWhen.trim().ifEmpty { "TBD" })
                            phaseName = ""; phaseScope = ""; phaseWhen = ""; showAddPhase = false
                        }
                    },
                    modifier = Modifier.align(Alignment.End),
                ) { Text("Add row", color = colors.accent, fontWeight = FontWeight.SemiBold) }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text("Pricing", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Plan", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            Text("Annual, invoiced each quarter", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Volume pricing", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            Text("Above 200 seats", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
        }
    }
}

@Composable
private fun RevenueForecastSheetContent(
    scenario: ForecastScenario,
    selectedQuarterIndex: Int,
    onSelectScenario: (ForecastScenario) -> Unit,
    onSelectQuarter: (Int) -> Unit,
    onDismiss: () -> Unit,
    onToast: (String) -> Unit,
) {
    val colors = DuetTheme.colors
    var animateBars by remember { mutableStateOf(false) }
    val bars = DuetSampleData.barsForScenario(scenario)
    val selectedBar = bars.getOrNull(selectedQuarterIndex) ?: bars.last()

    LaunchedEffect(Unit) {
        delay(100)
        animateBars = true
    }

    ArtifactFloatingSheetFrame(
        title = "Revenue forecast",
        statusDotColor = colors.accent,
        statusText = "${scenario.label} scenario · ${scenario.annualTotal} annual",
        statusPulsing = false,
        shareText = "Scenario: ${scenario.label} (${scenario.annualTotal})\n" + bars.joinToString("\n") { "${it.label}: ${it.valueLabel} — ${it.detail}" },
        onDismiss = onDismiss,
        onEdit = { onToast("Scenario saved to Revenue forecast") },
        testTag = "revenue_forecast_sheet",
    ) {
        // Segmented Scenario Selector: Downside | Base | Best case
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.secondaryButtonBg)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ForecastScenario.entries.forEach { option ->
                val active = option == scenario
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) colors.surfaceElevated else Color.Transparent)
                        .border(if (active) 1.dp else 0.dp, if (active) colors.border else Color.Transparent, RoundedCornerShape(12.dp))
                        .clickable { onSelectScenario(option) }
                        .testTag("scenario_${option.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium),
                        color = if (active) colors.textPrimary else colors.textSecondary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Text("Next four quarters", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Text(scenario.annualTotal, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 24.sp), color = colors.accent)
        }
        Spacer(modifier = Modifier.height(14.dp))

        val maxBarHeight = 148.dp
        Row(
            modifier = Modifier.fillMaxWidth().height(maxBarHeight + 52.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            bars.forEachIndexed { idx, point ->
                val isSelected = idx == selectedQuarterIndex
                val animatedFraction by animateFloatAsState(
                    targetValue = if (animateBars) point.fraction else 0.04f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
                    label = "bar_$idx",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectQuarter(idx) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Text(
                        text = point.valueLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium),
                        color = if (isSelected) colors.accent else colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(maxBarHeight * animatedFraction)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                            .background(
                                if (isSelected) Brush.verticalGradient(listOf(TerracottaSoft, TerracottaBright, TerracottaDeep))
                                else Brush.verticalGradient(listOf(TerracottaBright.copy(alpha = 0.65f), TerracottaDeep.copy(alpha = 0.6f))),
                            ),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = point.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium),
                        color = if (isSelected) colors.textPrimary else colors.textSecondary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        // Selected Quarter Breakdown Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.accentTint.copy(alpha = 0.65f))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${selectedBar.label} Driver", style = MaterialTheme.typography.labelSmall, color = colors.accentTintText)
                Text(selectedBar.detail, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
            }
            Text(selectedBar.valueLabel, style = MaterialTheme.typography.titleMedium, color = colors.accent)
        }

        HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 16.dp))
        Text("Based on", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(scenario.note, style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp), color = colors.textSecondary)
    }
}

@Composable
private fun GenericDocSheetContent(
    docId: String,
    initialTitle: String,
    subtitle: String,
    initialBody: String,
    onSave: (String, String, String) -> Unit,
    onDuplicate: (String) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuetTheme.colors
    var isEditing by remember { mutableStateOf(false) }
    var title by remember(docId, initialTitle) { mutableStateOf(initialTitle) }
    var body by remember(docId, initialBody) { mutableStateOf(initialBody) }

    ArtifactFloatingSheetFrame(
        title = title,
        statusDotColor = colors.statusGreen,
        statusText = if (isEditing) "Editing draft…" else subtitle,
        statusPulsing = isEditing,
        shareText = body,
        onDismiss = {
            if (isEditing) onSave(docId, title, body)
            onDismiss()
        },
        onEdit = {
            if (isEditing) {
                onSave(docId, title, body)
                isEditing = false
            } else {
                isEditing = true
            }
        },
        extraActions = {
            HeaderCircleButton(onClick = { onDuplicate(docId) }, contentDescription = "Duplicate doc", testTag = "doc_duplicate", size = 38.dp) {
                Icon(HugeIcons.Copy01, null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
            }
            HeaderCircleButton(onClick = { onDelete(docId) }, contentDescription = "Delete doc", testTag = "doc_delete", size = 38.dp) {
                Icon(HugeIcons.Delete02, null, tint = colors.textPrimary, modifier = Modifier.size(17.dp))
            }
        },
        testTag = "generic_doc_sheet",
    ) {
        if (isEditing) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.accent,
                ),
            )
            Spacer(modifier = Modifier.height(10.dp))
            BasicTextField(
                value = body,
                onValueChange = { body = it },
                textStyle = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp, color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.primaryButtonBg)
                    .clickable {
                        onSave(docId, title.ifBlank { initialTitle }, body)
                        isEditing = false
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text("Save changes", style = MaterialTheme.typography.labelLarge, color = colors.primaryButtonText)
            }
        } else {
            Text(body, style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp), color = colors.textPrimary.copy(alpha = 0.92f))
        }
    }
}

@Composable
fun NewChannelDialog(
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuetTheme.colors
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text("New channel", color = colors.textPrimary, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Channel name") },
                    singleLine = true,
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
                    label = { Text("Description") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.borderStrong,
                    ),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onConfirm(name.trim(), desc.trim().ifEmpty { "Custom workspace channel" }) }) {
                Text("Create", color = colors.accent, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = colors.textSecondary) } },
    )
}
