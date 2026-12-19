package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.agent.os.RoutineAlarmReceiver
import com.example.firebase.configureAppCheck
import com.example.model.MainTab
import com.example.model.SheetType
import com.example.ui.components.AccountPopoverMenu
import com.example.ui.components.DuetBottomBar
import com.example.ui.components.DuetDrawerContent
import com.example.ui.components.DuetSheetOverlayHost
import com.example.ui.components.NewChannelDialog
import com.example.ui.components.PushNotificationOverlay
import com.example.ui.components.VoiceTalkOverlay
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.MakeScreen
import com.example.ui.screens.TaskDetailScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.ClaudeDuetTheme
import com.example.ui.theme.DuetTheme
import com.example.viewmodel.DuetViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    private var pendingSharedText by mutableStateOf<String?>(null)
    private var pendingRoutinePrompt by mutableStateOf<String?>(null)

    companion object {
        private const val AUTH_PREFS = "duet_auth_state"
        private const val KEY_LOCAL_SESSION = "local_session"
        private const val LOCAL_SESSION_KEY = "local-session"
    }

    private val authPrefs by lazy { getSharedPreferences(AUTH_PREFS, Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must execute BEFORE setContent, ViewModel instantiation, or any Firebase call.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        captureIncomingIntent(intent)

        setContent {
            val auth = remember { Firebase.auth }
            val prefs = remember { authPrefs }
            var currentUser by remember { mutableStateOf(auth.currentUser) }
            var localSession by remember { mutableStateOf(prefs.getBoolean(KEY_LOCAL_SESSION, false)) }

            DisposableEffect(auth) {
                val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                    currentUser = firebaseAuth.currentUser
                }
                auth.addAuthStateListener(listener)
                onDispose { auth.removeAuthStateListener(listener) }
            }

            val user = currentUser
            if (user == null && !localSession) {
                ClaudeDuetTheme(darkTheme = true) {
                    AuthScreen(
                        onAuthSuccess = { currentUser = auth.currentUser },
                        onContinueWithoutAccount = {
                            prefs.edit().putBoolean(KEY_LOCAL_SESSION, true).apply()
                            localSession = true
                        },
                    )
                }
            } else {
                val sessionKey = user?.uid ?: LOCAL_SESSION_KEY
                key(sessionKey) {
                    val context = LocalContext.current
                    val vm: DuetViewModel = viewModel(
                        key = sessionKey,
                        factory = DuetViewModel.Factory(
                            context.applicationContext,
                            isLocalSession = user == null,
                        ),
                    )
                    val uiState by vm.uiState.collectAsStateWithLifecycle()

                    LaunchedEffect(pendingSharedText) {
                        val shared = pendingSharedText
                        if (!shared.isNullOrBlank()) {
                            vm.handleSharedText(shared)
                            pendingSharedText = null
                        }
                    }
                    LaunchedEffect(pendingRoutinePrompt) {
                        val routinePrompt = pendingRoutinePrompt
                        if (!routinePrompt.isNullOrBlank()) {
                            vm.selectTab(MainTab.CHAT)
                            vm.onSendChatMessage(routinePrompt)
                            pendingRoutinePrompt = null
                        }
                    }

                    ClaudeDuetTheme(darkTheme = uiState.isDarkTheme) {
                        ClaudeDuetApp(
                            viewModel = vm,
                            onExitLocalSession = {
                                prefs.edit().putBoolean(KEY_LOCAL_SESSION, false).apply()
                                localSession = false
                            },
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureIncomingIntent(intent)
    }

    private fun captureIncomingIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)
                ?.takeIf { it.isNotBlank() }
                ?.let { pendingSharedText = it }
        }
        intent.getStringExtra(RoutineAlarmReceiver.EXTRA_LAUNCH_PROMPT)
            ?.takeIf { it.isNotBlank() }
            ?.let {
                pendingRoutinePrompt = it
                intent.removeExtra(RoutineAlarmReceiver.EXTRA_LAUNCH_PROMPT)
            }
    }
}

@Composable
private fun ClaudeDuetApp(viewModel: DuetViewModel, onExitLocalSession: () -> Unit = {}) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = DuetTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshDeviceStatus()
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.attachImageUri(uri.toString())
            viewModel.dismissSheet()
            viewModel.selectTab(MainTab.CHAT)
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.startRealVoiceListening()
        } else {
            viewModel.showToast("Microphone permission is needed for live voice input")
        }
    }

    val postNotificationsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted) {
            viewModel.showToast("Notifications disabled — routines will still run when opened")
        }
    }

    val requestVoiceListening: () -> Unit = {
        val hasMic = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasMic) {
            viewModel.startRealVoiceListening()
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val requestNotificationPermissionIfNeeded: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                postNotificationsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    if (uiState.isDrawerOpen) BackHandler { viewModel.toggleDrawer(false) }
    if (uiState.isAccountMenuOpen) BackHandler { viewModel.toggleAccountMenu(false) }
    if (uiState.isVoiceOverlayOpen) BackHandler { viewModel.setVoiceOverlay(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.drawerBackground),
    ) {
        val drawerWidth = (maxWidth * 0.78f).coerceAtMost(320.dp)

        val contentOffsetX by animateDpAsState(
            targetValue = if (uiState.isDrawerOpen) drawerWidth else 0.dp,
            animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow),
            label = "drawer_offset",
        )
        val contentScale by animateFloatAsState(
            targetValue = if (uiState.isDrawerOpen) 0.93f else 1f,
            animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow),
            label = "drawer_scale",
        )
        val contentCorner by animateDpAsState(
            targetValue = if (uiState.isDrawerOpen) 32.dp else 0.dp,
            animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow),
            label = "drawer_corner",
        )

        // Slide-in Left Navigation Drawer
        if (uiState.isDrawerOpen || contentOffsetX > 0.dp) {
            val openCount = if (uiState.isDarkTheme) {
                uiState.darkTasks.count { !it.isResolved && !it.isSuggested }
            } else {
                uiState.lightTasks.count { !it.isResolved }
            }
            DuetDrawerContent(
                channels = uiState.channels,
                selectedChannelId = uiState.selectedChannelId,
                activeTasksCount = openCount,
                docsCount = uiState.artifacts.size,
                isDarkTheme = uiState.isDarkTheme,
                onSelectChannel = viewModel::selectChannel,
                onDeleteChannel = viewModel::deleteChannel,
                onNewChannelClick = { viewModel.setNewChannelDialogOpen(true) },
                onToggleTheme = viewModel::toggleTheme,
                onOpenConnectors = { viewModel.openSheet(SheetType.ConnectorsHub) },
                userEmail = uiState.userEmail,
                onOpenDeviceHub = { viewModel.openSheet(SheetType.DeviceHub) },
                onOpenRoutines = { viewModel.openSheet(SheetType.RoutinesStudio) },
                onOpenActionHistory = { viewModel.openSheet(SheetType.ActionHistory) },
                modifier = Modifier.width(drawerWidth),
            )
        }

        // Front Layer Application Canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = contentOffsetX)
                .scale(contentScale)
                .then(
                    if (contentCorner > 1.dp) {
                        Modifier
                            .shadow(20.dp, RoundedCornerShape(contentCorner))
                            .clip(RoundedCornerShape(contentCorner))
                            .border(1.dp, colors.border.copy(alpha = 0.65f), RoundedCornerShape(contentCorner))
                    } else {
                        Modifier
                    },
                )
                .background(colors.background),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.TopCenter,
            ) {
                AnimatedContent(
                    targetState = uiState.currentTab,
                    transitionSpec = { fadeIn(tween(190)) togetherWith fadeOut(tween(140)) },
                    label = "main_tab_transition",
                ) { tab ->
                    when (tab) {
                        MainTab.CHAT -> ChatScreen(
                            uiState = uiState,
                            onOpenDrawer = { viewModel.toggleDrawer(true) },
                            onToggleAccountMenu = { viewModel.toggleAccountMenu() },
                            onMascotClick = viewModel::onMascotTap,
                            onSendMessage = viewModel::onSendChatMessage,
                            onSaveToMemory = { text -> viewModel.addMemory(text.take(90), "Chat") },
                            onActionHide = viewModel::onHideActionCard,
                            onActionStart = viewModel::onStartActionCard,
                            onDraftSend = viewModel::onDraftSend,
                            onDraftDismiss = viewModel::onDraftDismiss,
                            onOpenArtifactSheet = viewModel::openSheet,
                            onCopyToast = viewModel::showToast,
                            onOpenVoice = { viewModel.setVoiceOverlay(true) },
                            onOpenQuickActions = { viewModel.openSheet(SheetType.ComposerQuickActions) },
                            onRemoveAttachment = {
                                viewModel.setPendingAttachment(null)
                                viewModel.attachImageUri(null)
                            },
                            onStopAgent = viewModel::stopActiveAgentRun,
                            onTogglePlanStep = viewModel::togglePlanStep,
                            onRunPlan = viewModel::runPlan,
                            onPausePlan = viewModel::pausePlan,
                            onExecuteDeviceAction = viewModel::executeDeviceAction,
                            onDismissDeviceAction = viewModel::dismissDeviceAction,
                            onSelectDisambiguation = viewModel::selectDisambiguationOption,
                            onApproveScreenPilot = viewModel::approveScreenPilotStep,
                            onStopScreenPilot = viewModel::stopScreenPilot,
                            onDraftNotificationReply = viewModel::draftReplyForNotification,
                            onCreateNotificationTask = viewModel::createTaskFromNotification,
                        )

                        MainTab.TASKS -> TasksScreen(
                            uiState = uiState,
                            onOpenDrawer = { viewModel.toggleDrawer(true) },
                            onToggleAccountMenu = { viewModel.toggleAccountMenu() },
                            onOpenConnectors = { viewModel.openSheet(SheetType.ConnectorsHub) },
                            onMascotClick = viewModel::onMascotTap,
                            onTaskClick = viewModel::onTaskClick,
                            onToggleDarkTaskResolved = viewModel::toggleDarkTaskResolved,
                            onToggleLightTaskResolved = viewModel::toggleLightTaskResolved,
                            onDeleteTask = viewModel::deleteTask,
                            onStartSuggestedTask = viewModel::onStartSuggestedTask,
                            onDismissSuggestedTask = viewModel::onDismissSuggestedTask,
                            onAddTask = viewModel::addTaskQuick,
                            onSelectChannelFilter = viewModel::selectChannel,
                            onSelectLightFilter = viewModel::selectLightFilter,
                            onSelectStatusFilter = viewModel::selectStatusFilter,
                            onToggleImportant = viewModel::toggleImportantExpanded,
                            onToggleSuggested = viewModel::toggleSuggestedExpanded,
                            onToggleResolved = viewModel::toggleResolvedExpanded,
                            onToggleSearch = viewModel::toggleSearch,
                            onSearchQueryChange = viewModel::onSearchQueryChange,
                            onCycleSort = viewModel::cycleSortOrder,
                            onOpenVoice = { viewModel.setVoiceOverlay(true) },
                            onOpenNewTaskForm = { viewModel.openSheet(SheetType.NewTaskForm) },
                        )

                        MainTab.MAKE -> MakeScreen(
                            uiState = uiState,
                            onOpenDrawer = { viewModel.toggleDrawer(true) },
                            onToggleAccountMenu = { viewModel.toggleAccountMenu() },
                            onMascotClick = viewModel::onMascotTap,
                            onOpenArtifact = { viewModel.openSheet(it.sheetType) },
                            onTogglePinArtifact = viewModel::togglePinArtifact,
                            onSelectCategory = viewModel::toggleMakeCategory,
                            onToggleSearch = viewModel::toggleMakeSearch,
                            onSearchChange = viewModel::onMakeSearchChange,
                            onOpenTemplates = { viewModel.openSheet(SheetType.TemplateGallery) },
                            onOpenDeviceHub = { viewModel.openSheet(SheetType.DeviceHub) },
                            onOpenRoutines = { viewModel.openSheet(SheetType.RoutinesStudio) },
                            onOpenActionHistory = { viewModel.openSheet(SheetType.ActionHistory) },
                        )
                    }
                }
            }

            DuetBottomBar(
                currentTab = uiState.currentTab,
                tasksBadgeCount = uiState.tasksBadgeCount,
                onSelectTab = viewModel::selectTab,
                onSessionsClick = { viewModel.openSheet(SheetType.Sessions) },
                modifier = Modifier.align(Alignment.BottomCenter),
            )

            if (uiState.isAccountMenuOpen) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            viewModel.toggleAccountMenu(false)
                        },
                )
            }

            AccountPopoverMenu(
                visible = uiState.isAccountMenuOpen,
                memoryCount = uiState.memoryEnabledCount,
                skillsCount = uiState.skillsEnabledCount,
                connectorsCount = uiState.connectorsEnabledCount,
                isDarkTheme = uiState.isDarkTheme,
                onOpenMemory = { viewModel.openSheet(SheetType.MemoryManager) },
                onOpenSkills = { viewModel.openSheet(SheetType.SkillsLibrary) },
                onOpenConnectors = { viewModel.openSheet(SheetType.ConnectorsHub) },
                onToggleTheme = viewModel::toggleTheme,
                onReplayDemo = viewModel::triggerNextDemoScene,
                onResetDemo = viewModel::resetWorkspace,
                onDismiss = { viewModel.toggleAccountMenu(false) },
                userEmail = uiState.userEmail,
                onOpenDeviceHub = { viewModel.openSheet(SheetType.DeviceHub) },
                onOpenRoutines = { viewModel.openSheet(SheetType.RoutinesStudio) },
                onOpenActionHistory = { viewModel.openSheet(SheetType.ActionHistory) },
                onSignOut = {
                    viewModel.signOut(credentialManager, scope) {
                        viewModel.toggleAccountMenu(false)
                        // Ends a no-account (local) session and returns to the sign-in screen.
                        onExitLocalSession()
                    }
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 62.dp, end = 18.dp),
            )

            if (uiState.isDrawerOpen) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.08f))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            viewModel.toggleDrawer(false)
                        },
                )
            }
        }

        // Slide-in Task Detail Email Draft Screen
        AnimatedVisibility(
            visible = uiState.activeTaskDetail != null,
            enter = slideInHorizontally(initialOffsetX = { it }, animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)),
            exit = slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(220)),
        ) {
            val detail = uiState.activeTaskDetail
            if (detail != null) {
                TaskDetailScreen(
                    detail = detail,
                    onBack = viewModel::closeTaskDetail,
                    onSendEmail = viewModel::sendDetailEmail,
                    onDismissEmail = viewModel::dismissDetailEmail,
                    onReply = viewModel::replyInTaskDetail,
                    onOpenVoice = { viewModel.setVoiceOverlay(true) },
                    onCopyToast = viewModel::showToast,
                )
            }
        }

        // All Modal Sheets Host
        DuetSheetOverlayHost(
            uiState = uiState,
            onDismiss = viewModel::dismissSheet,
            onCheckComputerAgain = viewModel::checkComputerAgain,
            onSelectComputer = viewModel::selectActiveComputer,
            onAddComputer = viewModel::addComputer,
            onNewSessionClick = {
                viewModel.dismissSheet()
                viewModel.selectTab(MainTab.CHAT)
                viewModel.showToast("Started fresh session")
            },
            onMorningBriefPrepFinished = viewModel::markMorningBriefPrepDone,
            onToggleBriefItem = viewModel::toggleBriefItem,
            onOpenMayaEmail = viewModel::openMayaEmailFromBrief,
            onProposalEditFinished = viewModel::markProposalEdited,
            onUpdateProposalScope = viewModel::updateProposalScope,
            onAddProposalPhase = viewModel::addProposalPhase,
            onSelectForecastScenario = viewModel::selectForecastScenario,
            onSelectQuarterIndex = viewModel::selectQuarterIndex,
            onSaveDocBody = viewModel::saveGenericDoc,
            onDuplicateDoc = viewModel::duplicateDoc,
            onDeleteDoc = viewModel::deleteDoc,
            onAddMemory = viewModel::addMemory,
            onToggleMemory = viewModel::toggleMemory,
            onDeleteMemory = viewModel::deleteMemory,
            onToggleSkill = viewModel::toggleSkill,
            onAddSkill = viewModel::addSkill,
            onToggleConnector = viewModel::toggleConnector,
            onSyncAllConnectors = viewModel::syncAllConnectors,
            onCreateFromTemplate = viewModel::createArtifactFromTemplate,
            onAttachFromSheet = viewModel::setPendingAttachment,
            onRunPromptFromSheet = { prompt ->
                viewModel.dismissSheet()
                viewModel.onSendChatMessage(prompt)
            },
            onPlayDemoSceneFromSheet = viewModel::triggerNextDemoScene,
            onOpenNewTaskForm = { viewModel.openSheet(SheetType.NewTaskForm) },
            onCreateTaskFull = viewModel::addTaskFull,
            onToast = viewModel::showToast,
            onConfigureConnector = { id -> viewModel.openSheet(SheetType.ConnectorConfig(id)) },
            onPickPhoto = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            onOpenDeviceHub = { viewModel.openSheet(SheetType.DeviceHub) },
            onOpenRoutines = { viewModel.openSheet(SheetType.RoutinesStudio) },
            onOpenActionHistory = { viewModel.openSheet(SheetType.ActionHistory) },
            onDigestNotifications = {
                viewModel.dismissSheet()
                viewModel.selectTab(MainTab.CHAT)
                viewModel.digestNotifications()
            },
            onInspectScreen = {
                viewModel.dismissSheet()
                viewModel.selectTab(MainTab.CHAT)
                viewModel.inspectActiveScreen()
            },
            onUndoActionLog = viewModel::undoActionLog,
            onAddRoutine = { name, prompt, label, mins ->
                requestNotificationPermissionIfNeeded()
                viewModel.addRoutine(name, prompt, label, mins)
            },
            onToggleRoutine = { id ->
                requestNotificationPermissionIfNeeded()
                viewModel.toggleRoutine(id)
            },
            onRunRoutineNow = { routine ->
                viewModel.dismissSheet()
                viewModel.selectTab(MainTab.CHAT)
                viewModel.runRoutineNow(routine)
            },
            onDeleteRoutine = viewModel::deleteRoutine,
            onRunQuickPhoneTool = viewModel::runQuickPhoneTool,
            onOpenNotificationSettings = { viewModel.phoneExecutor.openNotificationListenerSettings() },
            onOpenAccessibilitySettings = { viewModel.phoneExecutor.openAccessibilitySettings() },
            getConnectorEndpoint = { id -> viewModel.secretStore.getEndpoint(id) },
            getConnectorToken = { id -> viewModel.secretStore.getToken(id) },
            onSaveConnectorConfig = viewModel::saveConnectorConfig,
        )

        PushNotificationOverlay(
            banner = uiState.pushBanner,
            onClick = {
                viewModel.dismissPushBanner()
                viewModel.selectTab(MainTab.CHAT)
            },
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
        )

        VoiceTalkOverlay(
            visible = uiState.isVoiceOverlayOpen,
            transcript = uiState.voiceTranscript,
            isMuted = uiState.isVoiceMuted,
            onToggleMute = viewModel::toggleVoiceMute,
            onSpeakSample = viewModel::speakVoicePrompt,
            onDismiss = { viewModel.setVoiceOverlay(false) },
            statusText = uiState.voiceStatusText,
            isListening = uiState.isVoiceListening,
            onStartListening = requestVoiceListening,
        )

        // Toast pill
        AnimatedVisibility(
            visible = uiState.toastMessage != null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 74.dp),
        ) {
            val msg = uiState.toastMessage
            if (msg != null) {
                Box(
                    modifier = Modifier
                        .shadow(12.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (colors.isDark) Color(0xFF2D2B28) else Color(0xFF1A1918))
                        .border(1.dp, colors.borderStrong.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                ) {
                    Text(msg, style = MaterialTheme.typography.labelMedium, color = Color(0xFFFAF9F5))
                }
            }
        }

        // Undo Banner Pill when completing/resolving a task
        AnimatedVisibility(
            visible = uiState.undoAction != null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 148.dp),
        ) {
            val undo = uiState.undoAction
            if (undo != null) {
                Row(
                    modifier = Modifier
                        .shadow(16.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (colors.isDark) Color(0xFF2D2B28) else Color(0xFF1A1918))
                        .border(1.dp, colors.borderStrong.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                        .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(undo.message, style = MaterialTheme.typography.labelMedium, color = Color(0xFFFAF9F5))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.accent)
                            .clickable(onClick = viewModel::undoLastTaskToggle)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text("Undo", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    }
                }
            }
        }

        if (uiState.isNewChannelDialogOpen) {
            NewChannelDialog(
                onConfirm = viewModel::addChannel,
                onDismiss = { viewModel.setNewChannelDialogOpen(false) },
            )
        }
    }
}

