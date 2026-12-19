package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.agent.GeminiAgentEngine
import com.example.agent.PolicyDecision
import com.example.agent.RiskPolicyEngine
import com.example.agent.connectors.ConnectorExecutor
import com.example.agent.connectors.ConnectorSecretStore
import com.example.agent.os.DuetAccessibilityService
import com.example.agent.os.DuetNotificationListenerService
import com.example.agent.os.PhoneToolExecutor
import com.example.agent.os.RoutineAlarmReceiver
import com.example.agent.os.VoiceController
import com.example.data.CloudDuetRepository
import com.example.data.DuetRepository
import com.example.data.DuetSampleData
import com.example.firebase.FsActionLog
import com.example.firebase.FsArtifact
import com.example.firebase.FsChannel
import com.example.firebase.FsConnector
import com.example.firebase.FsMemory
import com.example.firebase.FsMessage
import com.example.firebase.FsRoutine
import com.example.firebase.FsTask
import com.example.firebase.signOutGoogle
import com.example.model.ActionCardData
import com.example.model.ActionCardKind
import com.example.model.ActionLogUiItem
import com.example.model.AgentPlanCardData
import com.example.model.ArtifactCategory
import com.example.model.ArtifactDoc
import com.example.model.ArtifactSection
import com.example.model.AutonomyRung
import com.example.model.CapturedNotificationItem
import com.example.model.ChannelIconType
import com.example.model.ChannelItem
import com.example.model.ChatItem
import com.example.model.ConnectorCategory
import com.example.model.ConnectorItem
import com.example.model.DeviceActionCardData
import com.example.model.DisambiguationCardData
import com.example.model.DocTemplate
import com.example.model.DraftCardData
import com.example.model.DraftCardKind
import com.example.model.DuetUiState
import com.example.model.ForecastScenario
import com.example.model.MainTab
import com.example.model.MakeFilterCategory
import com.example.model.MascotMood
import com.example.model.MemoryEntry
import com.example.model.ProposalTimelineRow
import com.example.model.PushNotificationBanner
import com.example.model.RiskLevel
import com.example.model.RoutineItem
import com.example.model.ScreenPilotStepCardData
import com.example.model.SessionComputer
import com.example.model.SheetType
import com.example.model.SkillItem
import com.example.model.TaskFilterTab
import com.example.model.TaskItem
import com.example.model.TaskSortOrder
import com.example.model.TaskStatus
import com.example.model.TaskStatusFilter
import com.example.model.ToolTraceItem
import com.example.model.ToolTraceStatus
import com.example.model.UndoAction
import com.example.model.VoiceTurn
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "DuetViewModel"

class DuetViewModel(context: Context, isLocalSession: Boolean = false) : ViewModel() {

    private val appContext = context.applicationContext
    private val localPrefs = DuetRepository(appContext)
    private val cloudRepo = CloudDuetRepository(appContext)
    private val geminiEngine = GeminiAgentEngine()
    val phoneExecutor = PhoneToolExecutor(appContext)
    val secretStore = ConnectorSecretStore(appContext)
    private val connectorExecutor = ConnectorExecutor(secretStore, phoneExecutor)
    private val voiceController = VoiceController(appContext)

    private var activeAgentJob: Job? = null
    private var activePlanJob: Job? = null
    private var seededCloudOnce = false
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

    private val _uiState = MutableStateFlow(
        DuetUiState(
            isDarkTheme = localPrefs.loadInitialState().isDarkTheme,
            channels = DuetSampleData.initialChannels,
            chatByChannel = DuetSampleData.initialChatByChannel,
            darkTasks = DuetSampleData.initialDarkTasks,
            lightTasks = DuetSampleData.initialLightTasks,
            artifacts = DuetSampleData.initialArtifacts,
            computers = DuetSampleData.initialComputers,
            memories = DuetSampleData.initialMemories,
            skills = DuetSampleData.initialSkills,
            connectors = enrichConnectors(DuetSampleData.initialConnectors),
            routines = DuetSampleData.initialRoutines,
            proposalRows = DuetSampleData.initialProposalTimeline,
            voiceTranscript = listOf(
                VoiceTurn("vt_intro", isUser = false, text = "Hey — I’m live and connected to Gemini. Tap the mic or a quick prompt."),
            ),
            userDisplayName = if (isLocalSession) {
                "Local mode"
            } else {
                Firebase.auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "You"
            },
            userEmail = if (isLocalSession) {
                "On-device session · cloud sync off"
            } else {
                Firebase.auth.currentUser?.email.orEmpty()
            },
            deviceStatusSummary = phoneExecutor.getDeviceStatusSummary(),
        ),
    )
    val uiState: StateFlow<DuetUiState> = _uiState.asStateFlow()

    init {
        refreshDeviceStatus()
        observeOsServices()
        startCloudSyncIfSignedIn()
    }

    override fun onCleared() {
        super.onCleared()
        activeAgentJob?.cancel()
        activePlanJob?.cancel()
        voiceController.release()
    }

    private fun enrichConnectors(list: List<ConnectorItem>): List<ConnectorItem> {
        val notifOn = phoneExecutor.isNotificationListenerEnabled()
        val accessOn = phoneExecutor.isAccessibilityEnabled()
        return list.map { con ->
            val hasCreds = secretStore.hasConfiguredCredentials(con.id)
            when (con.id) {
                "con_notifications" -> con.copy(
                    connected = notifOn,
                    syncedSummary = if (notifOn) "Listening for digests" else "Toggle Notification Access in Settings",
                    hasCredentials = notifOn,
                )
                "con_screen_pilot" -> con.copy(
                    connected = accessOn,
                    syncedSummary = if (accessOn) "Ready (approval gated)" else "Off by default · enable in Accessibility",
                    hasCredentials = accessOn,
                )
                else -> con.copy(hasCredentials = hasCreds)
            }
        }
    }

    fun refreshDeviceStatus() {
        val summary = phoneExecutor.getDeviceStatusSummary()
        val notifOn = phoneExecutor.isNotificationListenerEnabled()
        val accessOn = phoneExecutor.isAccessibilityEnabled()
        _uiState.update { state ->
            state.copy(
                deviceStatusSummary = summary,
                isNotificationAccessEnabled = notifOn,
                isAccessibilityEnabled = accessOn,
                isFlashlightOn = phoneExecutor.isFlashlightOn,
                connectors = enrichConnectors(state.connectors),
            )
        }
    }

    private fun observeOsServices() {
        viewModelScope.launch {
            DuetNotificationListenerService.notifications.collect { list ->
                _uiState.update { it.copy(capturedNotifications = list) }
            }
        }
        viewModelScope.launch {
            DuetNotificationListenerService.isConnected.collect { connected ->
                _uiState.update { state ->
                    state.copy(
                        isNotificationAccessEnabled = connected || phoneExecutor.isNotificationListenerEnabled(),
                        connectors = enrichConnectors(state.connectors),
                    )
                }
            }
        }
        viewModelScope.launch {
            DuetAccessibilityService.isConnected.collect { connected ->
                _uiState.update { state ->
                    state.copy(
                        isAccessibilityEnabled = connected,
                        connectors = enrichConnectors(state.connectors),
                    )
                }
            }
        }
    }

    private fun startCloudSyncIfSignedIn() {
        val user = Firebase.auth.currentUser ?: return
        _uiState.update {
            it.copy(
                isSyncingCloud = true,
                userDisplayName = user.displayName?.takeIf { n -> n.isNotBlank() } ?: user.email?.substringBefore('@') ?: "You",
                userEmail = user.email.orEmpty(),
            )
        }

        viewModelScope.launch {
            cloudRepo.ensureUserProfile(
                displayName = user.displayName.orEmpty(),
                email = user.email,
                photoUrl = user.photoUrl?.toString(),
                darkTheme = _uiState.value.isDarkTheme,
            ).onSuccess { profile ->
                _uiState.update {
                    it.copy(
                        isDarkTheme = profile.darkTheme,
                        defaultAutonomyRung = AutonomyRung.fromRaw(profile.autonomyDefault),
                        isSyncingCloud = false,
                    )
                }
            }.onFailure { e ->
                Log.w(TAG, "Profile sync warning: ${e.message}")
                _uiState.update { it.copy(isSyncingCloud = false) }
            }
        }

        // Observe Channels
        viewModelScope.launch {
            cloudRepo.observeChannels()
                .catch { e -> handleStreamError("channels", e) }
                .collect { remote ->
                    if (remote.isEmpty() && !seededCloudOnce) {
                        seedStarterChannels()
                    } else if (remote.isNotEmpty()) {
                        val mapped = remote.map { ch ->
                            ChannelItem(
                                id = ch.id,
                                name = ch.name,
                                subtitle = ch.subtitle,
                                iconType = runCatching { ChannelIconType.valueOf(ch.iconType) }.getOrDefault(ChannelIconType.SPARK),
                                isCustom = ch.custom,
                            )
                        }
                        _uiState.update { it.copy(channels = mapped) }
                    }
                }
        }

        // Observe Tasks
        viewModelScope.launch {
            cloudRepo.observeTasks()
                .catch { e -> handleStreamError("tasks", e) }
                .collect { remote ->
                    if (remote.isEmpty() && !seededCloudOnce) {
                        seedStarterTasks()
                    } else if (remote.isNotEmpty()) {
                        val mapped = remote.map { t ->
                            val st = runCatching { TaskStatus.valueOf(t.status) }.getOrDefault(TaskStatus.WORKING)
                            TaskItem(
                                id = t.id,
                                title = t.title,
                                status = st,
                                detail = t.detail,
                                timestamp = t.timestampLabel ?: "now",
                                channelId = t.channelId,
                                isSuggested = t.suggested,
                                isUpNext = t.upNext,
                                isResolved = t.resolved,
                                priorityScore = t.priorityScore.toInt(),
                                sheetType = SheetType.GenericDoc(t.id, t.title, "${st.label} · Synced", t.detail),
                            )
                        }.sortedBy { it.priorityScore }
                        _uiState.update {
                            it.copy(
                                darkTasks = mapped,
                                lightTasks = mapped,
                                tasksBadgeCount = recalculateBadge(mapped),
                            )
                        }
                    }
                }
        }

        // Observe Memories
        viewModelScope.launch {
            cloudRepo.observeMemories()
                .catch { e -> handleStreamError("memories", e) }
                .collect { remote ->
                    if (remote.isEmpty() && !seededCloudOnce) {
                        seedStarterMemories()
                    } else if (remote.isNotEmpty()) {
                        _uiState.update { state ->
                            state.copy(
                                memories = remote.map { MemoryEntry(it.id, it.fact, it.category, it.enabled) },
                            )
                        }
                    }
                }
        }

        // Observe Connectors
        viewModelScope.launch {
            cloudRepo.observeConnectors()
                .catch { e -> handleStreamError("connectors", e) }
                .collect { remote ->
                    if (remote.isEmpty() && !seededCloudOnce) {
                        seedStarterConnectors()
                    } else if (remote.isNotEmpty()) {
                        val merged = remote.map { c ->
                            ConnectorItem(
                                id = c.id,
                                name = c.name,
                                description = c.description,
                                syncedSummary = c.syncedSummary,
                                connected = c.connected,
                                category = ConnectorCategory.fromRaw(c.category),
                                autonomyRung = AutonomyRung.fromRaw(c.autonomyRung),
                                hasCredentials = secretStore.hasConfiguredCredentials(c.id),
                            )
                        }
                        _uiState.update { it.copy(connectors = enrichConnectors(merged)) }
                    }
                }
        }

        // Observe Routines
        viewModelScope.launch {
            cloudRepo.observeRoutines()
                .catch { e -> handleStreamError("routines", e) }
                .collect { remote ->
                    if (remote.isEmpty() && !seededCloudOnce) {
                        seedStarterRoutines()
                    } else if (remote.isNotEmpty()) {
                        val mapped = remote.map { r ->
                            RoutineItem(
                                id = r.id,
                                name = r.name,
                                prompt = r.prompt,
                                scheduleLabel = r.scheduleLabel,
                                intervalMinutes = r.intervalMinutes.toInt(),
                                enabled = r.enabled,
                                autonomyRung = AutonomyRung.fromRaw(r.autonomyRung),
                                lastRunSummary = r.lastRunSummary ?: "Ready",
                            )
                        }
                        _uiState.update { it.copy(routines = mapped) }
                        mapped.forEach { rt ->
                            RoutineAlarmReceiver.scheduleRoutine(appContext, rt.id, rt.name, rt.prompt, rt.intervalMinutes, rt.enabled)
                        }
                    }
                }
        }

        // Observe Action Logs
        viewModelScope.launch {
            cloudRepo.observeActionLogs()
                .catch { e -> handleStreamError("actionLogs", e) }
                .collect { remote ->
                    val mapped = remote.map { l ->
                        ActionLogUiItem(
                            id = l.id,
                            toolName = l.toolName,
                            connector = l.connector,
                            riskLevel = RiskLevel.fromRaw(l.riskLevel),
                            status = runCatching { ToolTraceStatus.valueOf(l.status) }.getOrDefault(ToolTraceStatus.DONE),
                            inputSummary = l.inputSummary,
                            outputSummary = l.outputSummary,
                            reversible = l.reversible,
                            reverted = l.reverted,
                            latencyMs = l.latencyMs,
                            timestampLabel = l.executedAt?.toDate()?.let { timeFormat.format(it) } ?: "now",
                        )
                    }
                    _uiState.update { it.copy(actionLogs = mapped) }
                }
        }

        // Observe Artifacts
        viewModelScope.launch {
            cloudRepo.observeArtifacts()
                .catch { e -> handleStreamError("artifacts", e) }
                .collect { remote ->
                    if (remote.isNotEmpty()) {
                        val mapped = remote.map { a ->
                            ArtifactDoc(
                                id = a.id,
                                title = a.title,
                                subtitleTime = a.subtitleTime ?: "Synced",
                                section = runCatching { ArtifactSection.valueOf(a.section) }.getOrDefault(ArtifactSection.CHANGED_TODAY),
                                category = runCatching { ArtifactCategory.valueOf(a.category) }.getOrDefault(ArtifactCategory.DRAFT),
                                previewBody = a.previewBody,
                                badgeText = a.badgeText,
                                isPinned = a.pinned,
                                sheetType = SheetType.GenericDoc(a.id, a.title, a.subtitleTime ?: "Synced", a.body),
                            )
                        }
                        _uiState.update { it.copy(artifacts = mapped) }
                    }
                }
        }

        // Observe Messages (hydrate recent history into active channels)
        viewModelScope.launch {
            cloudRepo.observeMessages()
                .catch { e -> handleStreamError("messages", e) }
                .collect { remote ->
                    if (remote.isEmpty()) return@collect
                    val grouped = remote.groupBy { it.channelId }.mapValues { (_, list) ->
                        list.map { m ->
                            if (m.role == "USER") {
                                ChatItem.UserMessage(m.id, m.text, m.attachmentLabel)
                            } else {
                                ChatItem.AssistantMessage(m.id, m.text)
                            }
                        }
                    }
                    _uiState.update { state ->
                        val merged = state.chatByChannel.toMutableMap()
                        grouped.forEach { (channelId, remoteItems) ->
                            val current = merged[channelId].orEmpty()
                            val currentIds = current.map { it.id }.toSet()
                            val missing = remoteItems.filterNot { it.id in currentIds }
                            if (missing.isNotEmpty()) {
                                merged[channelId] = if (current.size <= 3) remoteItems else current + missing
                            }
                        }
                        state.copy(chatByChannel = merged)
                    }
                }
        }
    }

    private fun handleStreamError(name: String, error: Throwable) {
        if (error is CancellationException) throw error
        Log.e(TAG, "Cloud stream error ($name): ${error.message}", error)
    }

    private fun seedStarterChannels() {
        seededCloudOnce = true
        viewModelScope.launch {
            DuetSampleData.initialChannels.forEach { ch ->
                cloudRepo.saveChannel(
                    ch.id,
                    FsChannel(id = ch.id, name = ch.name, subtitle = ch.subtitle, iconType = ch.iconType.name, custom = ch.isCustom),
                )
            }
        }
    }

    private fun seedStarterTasks() {
        viewModelScope.launch {
            DuetSampleData.initialDarkTasks.forEach { t ->
                cloudRepo.upsertTask(
                    t.id,
                    FsTask(
                        id = t.id,
                        title = t.title,
                        detail = t.detail,
                        status = t.status.name,
                        channelId = t.channelId,
                        timestampLabel = t.timestamp,
                        suggested = t.isSuggested,
                        upNext = t.isUpNext,
                        resolved = t.isResolved,
                        priorityScore = t.priorityScore.toLong(),
                    ),
                    isNew = true,
                )
            }
        }
    }

    private fun seedStarterMemories() {
        viewModelScope.launch {
            DuetSampleData.initialMemories.forEach { m ->
                cloudRepo.saveMemory(m.id, FsMemory(id = m.id, fact = m.fact, category = m.category, enabled = m.enabled), isNew = true)
            }
        }
    }

    private fun seedStarterConnectors() {
        viewModelScope.launch {
            DuetSampleData.initialConnectors.forEach { c ->
                cloudRepo.saveConnector(
                    c.id,
                    FsConnector(
                        id = c.id,
                        name = c.name,
                        description = c.description,
                        category = c.category.name,
                        connected = c.connected,
                        autonomyRung = c.autonomyRung.name,
                        syncedSummary = c.syncedSummary,
                    ),
                )
            }
        }
    }

    private fun seedStarterRoutines() {
        viewModelScope.launch {
            DuetSampleData.initialRoutines.forEach { r ->
                cloudRepo.saveRoutine(
                    r.id,
                    FsRoutine(
                        id = r.id,
                        name = r.name,
                        prompt = r.prompt,
                        scheduleLabel = r.scheduleLabel,
                        intervalMinutes = r.intervalMinutes.toLong(),
                        enabled = r.enabled,
                        autonomyRung = r.autonomyRung.name,
                        lastRunSummary = r.lastRunSummary,
                    ),
                    isNew = true,
                )
            }
        }
    }

    // --- Navigation & Chrome ---
    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(currentTab = tab, isAccountMenuOpen = false, isDrawerOpen = false) }
    }

    fun toggleDrawer(open: Boolean? = null) {
        _uiState.update { it.copy(isDrawerOpen = open ?: !it.isDrawerOpen, isAccountMenuOpen = false) }
    }

    fun toggleAccountMenu(open: Boolean? = null) {
        _uiState.update { it.copy(isAccountMenuOpen = open ?: !it.isAccountMenuOpen) }
    }

    fun toggleTheme() {
        val nextDark = !_uiState.value.isDarkTheme
        localPrefs.saveTheme(nextDark)
        _uiState.update { it.copy(isDarkTheme = nextDark, isAccountMenuOpen = false, isDrawerOpen = false) }
        viewModelScope.launch { cloudRepo.updateProfilePreferences(darkTheme = nextDark) }
    }

    fun selectChannel(channelId: String) {
        _uiState.update { state ->
            val updatedChats = if (channelId !in state.chatByChannel) {
                val chName = state.channels.find { it.id == channelId }?.name ?: "channel"
                state.chatByChannel + (
                    channelId to listOf(
                        ChatItem.Timestamp("ts_${channelId}", "Today"),
                        ChatItem.AssistantMessage(
                            id = "welcome_$channelId",
                            text = "Connected Gemini agent in #$chName. Ask me to plan workflows, control your phone, or draft replies.",
                            quickReplies = listOf("Check device status", "Digest notifications", "Set a 5 min timer"),
                        ),
                    )
                )
            } else state.chatByChannel
            state.copy(selectedChannelId = channelId, chatByChannel = updatedChats, isDrawerOpen = false)
        }
    }

    fun deleteChannel(channelId: String) {
        _uiState.update { state ->
            val updated = state.channels.filterNot { it.id == channelId && it.isCustom }
            state.copy(
                channels = updated,
                selectedChannelId = if (state.selectedChannelId == channelId) "meeting_prep" else state.selectedChannelId,
            )
        }
        viewModelScope.launch { cloudRepo.deleteChannel(channelId) }
        showToast("Channel removed")
    }

    fun onMascotTap() {
        viewModelScope.launch {
            _uiState.update { it.copy(mascotMood = MascotMood.PLAYFUL) }
            delay(650)
            _uiState.update { if (it.mascotMood == MascotMood.PLAYFUL) it.copy(mascotMood = MascotMood.IDLE) else it }
        }
    }

    private fun flashHappyMood() {
        viewModelScope.launch {
            _uiState.update { it.copy(mascotMood = MascotMood.HAPPY) }
            delay(1100)
            _uiState.update { if (it.mascotMood == MascotMood.HAPPY) it.copy(mascotMood = MascotMood.IDLE) else it }
        }
    }

    // --- Real Gemini Agent Chat & Multimodal ---
    fun attachImageUri(uri: String?) {
        _uiState.update {
            it.copy(
                pendingImageUri = uri,
                pendingAttachment = if (uri != null) "Attached photo" else it.pendingAttachment,
                activeSheet = null,
            )
        }
    }

    fun setPendingAttachment(label: String?) {
        _uiState.update {
            it.copy(
                pendingAttachment = label,
                pendingImageUri = if (label == null) null else it.pendingImageUri,
                activeSheet = null,
            )
        }
    }

    fun handleSharedText(text: String) {
        if (text.isBlank()) return
        _uiState.update { it.copy(currentTab = MainTab.CHAT) }
        onSendChatMessage("Analyze this shared text and propose next actions:\n$text")
    }

    fun stopActiveAgentRun() {
        activeAgentJob?.cancel()
        activePlanJob?.cancel()
        DuetAccessibilityService.setPaused(true)
        _uiState.update { it.copy(isAgentRunning = false, mascotMood = MascotMood.IDLE) }
        updateActiveChat { list -> list.filterNot { it is ChatItem.TypingIndicator } }
        showToast("Stopped active agent run")
    }

    fun onSendChatMessage(text: String) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return

        val stateSnapshot = _uiState.value
        val channelId = stateSnapshot.selectedChannelId
        val channelName = stateSnapshot.channels.find { it.id == channelId }?.name ?: "General"
        val attachmentLabel = stateSnapshot.pendingAttachment
        val imageUriString = stateSnapshot.pendingImageUri
        val nowId = System.currentTimeMillis()
        val userMsgId = "u_$nowId"
        val typingId = "typing_$nowId"

        val userItem = ChatItem.UserMessage(id = userMsgId, text = cleanText, attachmentLabel = attachmentLabel)
        _uiState.update {
            it.copy(
                pendingAttachment = null,
                pendingImageUri = null,
                mascotMood = MascotMood.THINKING,
                isAgentRunning = true,
                activeSheet = null,
            )
        }
        updateActiveChat { it + userItem + ChatItem.TypingIndicator(typingId, "Planning with Gemini…") }

        viewModelScope.launch {
            cloudRepo.saveMessage(userMsgId, FsMessage(id = userMsgId, channelId = channelId, role = "USER", text = cleanText, attachmentLabel = attachmentLabel))
        }

        val recentTurns = stateSnapshot.activeChatItems.takeLast(6).mapNotNull { item ->
            when (item) {
                is ChatItem.UserMessage -> "User: ${item.text.take(240)}"
                is ChatItem.AssistantMessage -> "Agent: ${item.text.take(240)}"
                else -> null
            }
        }

        activeAgentJob?.cancel()
        activeAgentJob = viewModelScope.launch {
            val startedMs = System.currentTimeMillis()
            try {
                val bitmap = imageUriString?.let { decodeScaledBitmap(Uri.parse(it)) }
                val untrusted = if (cleanText.contains("notification", ignoreCase = true) && stateSnapshot.capturedNotifications.isNotEmpty()) {
                    stateSnapshot.capturedNotifications.take(5).joinToString("\n") { "${it.appName} - ${it.title}: ${it.body}" }
                } else null

                val decision = geminiEngine.planUserRequest(
                    userPrompt = cleanText,
                    channelContext = channelName,
                    memories = stateSnapshot.memories,
                    connectors = stateSnapshot.connectors,
                    recentHistory = recentTurns,
                    untrustedContext = untrusted,
                    attachedBitmap = bitmap,
                    deviceSummary = phoneExecutor.getDeviceStatusSummary(),
                    onStreamProgress = { preview ->
                        updateActiveChat { list ->
                            list.map { item ->
                                if (item is ChatItem.TypingIndicator && item.id == typingId) {
                                    item.copy(statusText = preview.take(120))
                                } else item
                            }
                        }
                    },
                )

                val latency = System.currentTimeMillis() - startedMs
                val responseItems = mutableListOf<ChatItem>()
                val assistantMsgId = "a_${System.currentTimeMillis()}"

                responseItems += ChatItem.AssistantMessage(
                    id = assistantMsgId,
                    text = decision.replyText,
                    quickReplies = decision.quickReplies,
                )

                val traces = mutableListOf(
                    ToolTraceItem(
                        id = "tr_plan_$nowId",
                        toolName = "gemini_planner",
                        connector = "Gemini",
                        summary = "Planned response (${if (decision.plan != null) "${decision.plan.steps.size} steps" else "direct"})",
                        status = ToolTraceStatus.DONE,
                        latencyMs = latency,
                        riskLevel = RiskLevel.LOW,
                        untrustedDataFlag = decision.untrustedFlag,
                    ),
                )

                // Disambiguation Card
                if (!decision.disambiguationPrompt.isNullOrBlank() && decision.disambiguationOptions.isNotEmpty()) {
                    responseItems += ChatItem.DisambiguationCard(
                        id = "dis_$nowId",
                        data = DisambiguationCardData(
                            id = "dis_$nowId",
                            prompt = decision.disambiguationPrompt,
                            options = decision.disambiguationOptions,
                        ),
                    )
                }

                // Editable Draft Card (Draft-first safety)
                decision.draft?.let { d ->
                    val draftKind = if (d.kind.equals("SLACK", ignoreCase = true)) DraftCardKind.SLACK_MESSAGE else DraftCardKind.EMAIL_DRAFT
                    val draftId = "draft_$nowId"
                    val headerTitle = when (d.kind.uppercase()) {
                        "SLACK" -> "Slack draft"
                        "SMS" -> "SMS draft"
                        else -> "Email draft"
                    }
                    responseItems += ChatItem.DraftCard(
                        id = draftId,
                        data = DraftCardData(
                            id = draftId,
                            kind = draftKind,
                            headerTitle = headerTitle,
                            toLine = if (d.to.isNotBlank()) "To: ${d.to}" else "To: (choose recipient)",
                            subjectLine = if (d.subject.isNotBlank()) "Subject: ${d.subject}" else "",
                            body = d.body,
                            attachmentName = d.attachment,
                            primaryLabel = if (d.kind.equals("SMS", ignoreCase = true)) "Open SMS" else "Send",
                            secondaryLabel = "Not now",
                        ),
                    )
                }

                // Direct Device Action Card (evaluated by RiskPolicyEngine)
                decision.deviceAction?.let { act ->
                    val connectorRung = findConnectorRungForTool(act.toolName)
                    val eval = RiskPolicyEngine.evaluate(act.toolName, connectorRung, decision.untrustedFlag)
                    if (eval.decision == PolicyDecision.AUTO_EXECUTE && eval.riskLevel == RiskLevel.LOW) {
                        val exec = connectorExecutor.execute(act.toolName, act.argsJson)
                        traces += ToolTraceItem(
                            id = "tr_exec_$nowId",
                            toolName = act.toolName,
                            connector = act.connectorLabel,
                            summary = exec.summary,
                            status = if (exec.success) ToolTraceStatus.DONE else ToolTraceStatus.FAILED,
                            riskLevel = eval.riskLevel,
                        )
                        recordActionLog(act.toolName, act.connectorLabel, eval.riskLevel, if (exec.success) ToolTraceStatus.DONE else ToolTraceStatus.FAILED, act.argsJson, exec.summary, exec.reversible, latency)
                        refreshDeviceStatus()
                    } else {
                        val cardId = "dev_$nowId"
                        responseItems += ChatItem.DeviceActionCard(
                            id = cardId,
                            data = DeviceActionCardData(
                                id = cardId,
                                title = act.title,
                                subtitle = act.subtitle.ifBlank { eval.reason },
                                toolName = act.toolName,
                                argsJson = act.argsJson,
                                previewDiff = act.previewDiff.ifBlank { act.argsJson },
                                connectorLabel = act.connectorLabel,
                                riskLevel = eval.riskLevel,
                                primaryLabel = if (eval.riskLevel == RiskLevel.HIGH) "Confirm & run" else "Run now",
                            ),
                        )
                    }
                }

                // Multi-Step Editable Plan Roadmap
                decision.plan?.let { plan ->
                    responseItems += ChatItem.AgentPlanCard(id = plan.id, data = plan)
                }

                // Optional Task creation
                if (!decision.createTaskTitle.isNullOrBlank()) {
                    createTaskInternal(
                        title = decision.createTaskTitle,
                        detail = decision.createTaskDetail ?: "Created by Gemini agent",
                        status = TaskStatus.WORKING,
                        channelId = channelId,
                        upNext = false,
                    )
                    traces += ToolTraceItem(
                        id = "tr_task_$nowId",
                        toolName = "create_local_task",
                        connector = "Tasks",
                        summary = "Added \"${decision.createTaskTitle}\"",
                        status = ToolTraceStatus.DONE,
                        riskLevel = RiskLevel.LOW,
                    )
                }

                // Collapsible Tool Activity Ledger
                responseItems += ChatItem.ToolLedgerCard(
                    id = "ledger_$nowId",
                    traces = traces,
                    modelUsed = decision.modelUsed,
                )

                updateActiveChat { list -> list.filterNot { it.id == typingId } + responseItems }
                cloudRepo.saveMessage(assistantMsgId, FsMessage(id = assistantMsgId, channelId = channelId, role = "ASSISTANT", text = decision.replyText))
                _uiState.update { it.copy(isAgentRunning = false) }
                flashHappyMood()
            } catch (e: CancellationException) {
                _uiState.update { it.copy(isAgentRunning = false, mascotMood = MascotMood.IDLE) }
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini agent error", e)
                val friendly = e.localizedMessage?.take(220) ?: "Unable to reach Gemini right now. Check connection and try again."
                updateActiveChat { list ->
                    list.filterNot { it.id == typingId } + ChatItem.ErrorCard(
                        id = "err_$nowId",
                        message = friendly,
                        retryPrompt = cleanText,
                    )
                }
                _uiState.update { it.copy(isAgentRunning = false, mascotMood = MascotMood.IDLE) }
            }
        }
    }

    // --- Interactive Agent Card Handlers ---
    fun togglePlanStep(planId: String, stepId: String) {
        updateActiveChat { list ->
            list.map { item ->
                if (item is ChatItem.AgentPlanCard && item.id == planId) {
                    val steps = item.data.steps.map { s ->
                        if (s.id == stepId) s.copy(enabled = !s.enabled) else s
                    }
                    item.copy(data = item.data.copy(steps = steps))
                } else item
            }
        }
    }

    fun runPlan(planId: String) {
        val planCard = _uiState.value.activeChatItems
            .filterIsInstance<ChatItem.AgentPlanCard>()
            .firstOrNull { it.id == planId } ?: return

        activePlanJob?.cancel()
        activePlanJob = viewModelScope.launch {
            _uiState.update { it.copy(isAgentRunning = true, mascotMood = MascotMood.THINKING) }
            updatePlanCard(planId) { it.copy(isRunning = true, isPaused = false) }

            for (step in planCard.data.steps) {
                if (!step.enabled) continue
                updatePlanStepStatus(planId, step.id, ToolTraceStatus.RUNNING, "")
                val t0 = System.currentTimeMillis()
                val rung = findConnectorRungForTool(step.toolName)
                val eval = RiskPolicyEngine.evaluate(step.toolName, rung, planCard.data.untrustedSourceDetected)

                if (eval.decision != PolicyDecision.AUTO_EXECUTE && eval.riskLevel == RiskLevel.HIGH) {
                    // Gate high-risk step into an explicit approval card instead of silently firing
                    val cardId = "gate_${step.id}"
                    updatePlanStepStatus(planId, step.id, ToolTraceStatus.BLOCKED, "Waiting for your approval below")
                    updateActiveChat {
                        it + ChatItem.DeviceActionCard(
                            id = cardId,
                            data = DeviceActionCardData(
                                id = cardId,
                                title = step.title,
                                subtitle = eval.reason,
                                toolName = step.toolName,
                                argsJson = step.argsJson,
                                previewDiff = step.argsJson,
                                connectorLabel = connectorLabelForTool(step.toolName),
                                riskLevel = eval.riskLevel,
                                primaryLabel = "Approve & run",
                            ),
                        )
                    }
                    continue
                }

                val exec = connectorExecutor.execute(step.toolName, step.argsJson)
                val lat = System.currentTimeMillis() - t0
                val status = if (exec.success) ToolTraceStatus.DONE else ToolTraceStatus.FAILED
                updatePlanStepStatus(planId, step.id, status, exec.summary)
                recordActionLog(step.toolName, connectorLabelForTool(step.toolName), eval.riskLevel, status, step.argsJson, exec.summary, exec.reversible, lat)
            }

            updatePlanCard(planId) { it.copy(isRunning = false, isCompleted = true) }
            _uiState.update { it.copy(isAgentRunning = false) }
            refreshDeviceStatus()
            flashHappyMood()
            showToast("Plan finished")
        }
    }

    fun pausePlan(planId: String) {
        activePlanJob?.cancel()
        updatePlanCard(planId) { it.copy(isRunning = false, isPaused = true) }
        _uiState.update { it.copy(isAgentRunning = false, mascotMood = MascotMood.IDLE) }
        showToast("Plan paused")
    }

    fun executeDeviceAction(card: DeviceActionCardData) {
        viewModelScope.launch {
            val t0 = System.currentTimeMillis()
            val result = connectorExecutor.execute(card.toolName, card.argsJson)
            val latency = System.currentTimeMillis() - t0
            val status = if (result.success) ToolTraceStatus.DONE else ToolTraceStatus.FAILED
            updateActiveChat { list ->
                list.map { item ->
                    if (item is ChatItem.DeviceActionCard && item.id == card.id) {
                        item.copy(data = item.data.copy(isExecuted = result.success, resultMessage = result.summary))
                    } else item
                }
            }
            recordActionLog(card.toolName, card.connectorLabel, card.riskLevel, status, card.argsJson, result.summary, result.reversible, latency)
            refreshDeviceStatus()
            showToast(result.summary.take(70))
        }
    }

    fun dismissDeviceAction(cardId: String) {
        updateActiveChat { list ->
            list.filterNot { it is ChatItem.DeviceActionCard && it.id == cardId }
        }
    }

    fun runQuickPhoneTool(toolName: String, argsJson: String) {
        viewModelScope.launch {
            val t0 = System.currentTimeMillis()
            val result = connectorExecutor.execute(toolName, argsJson)
            val latency = System.currentTimeMillis() - t0
            recordActionLog(toolName, "Phone", RiskPolicyEngine.classifyRisk(toolName), if (result.success) ToolTraceStatus.DONE else ToolTraceStatus.FAILED, argsJson, result.summary, result.reversible, latency)
            refreshDeviceStatus()
            showToast(result.summary.take(70))
        }
    }

    fun selectDisambiguationOption(cardId: String, option: String) {
        updateActiveChat { list ->
            list.map { item ->
                if (item is ChatItem.DisambiguationCard && item.id == cardId) {
                    item.copy(data = item.data.copy(selectedOption = option))
                } else item
            }
        }
        onSendChatMessage(option)
    }

    fun digestNotifications() {
        val items = _uiState.value.capturedNotifications
        _uiState.update { it.copy(activeSheet = null, currentTab = MainTab.CHAT) }
        if (items.isEmpty()) {
            if (!phoneExecutor.isNotificationListenerEnabled()) {
                showToast("Enable Notification Access in Android Settings first")
                phoneExecutor.openNotificationListenerSettings()
            } else {
                showToast("No recent notifications captured yet")
            }
            return
        }
        val id = "ndig_${System.currentTimeMillis()}"
        updateActiveChat { it + ChatItem.NotificationDigestCard(id, items.take(8)) }
    }

    fun draftReplyForNotification(notif: CapturedNotificationItem) {
        onSendChatMessage("Draft a concise polite reply to this ${notif.appName} notification from ${notif.title}: \"${notif.body}\"")
    }

    fun createTaskFromNotification(notif: CapturedNotificationItem) {
        createTaskInternal(
            title = "Follow up: ${notif.title}",
            detail = "${notif.appName}: ${notif.body}",
            status = TaskStatus.NEEDS_INPUT,
            channelId = _uiState.value.selectedChannelId,
            upNext = false,
        )
        showToast("Task created from notification")
    }

    fun inspectActiveScreen() {
        _uiState.update { it.copy(activeSheet = null, currentTab = MainTab.CHAT) }
        val service = DuetAccessibilityService.instance
        if (service == null) {
            showToast("Enable Screen Pilot in Accessibility Settings first")
            phoneExecutor.openAccessibilitySettings()
            return
        }
        DuetAccessibilityService.setPaused(false)
        val (pkg, summary) = service.captureScreenSummary()
        val id = "sp_${System.currentTimeMillis()}"
        updateActiveChat {
            it + ChatItem.ScreenPilotCard(
                id = id,
                data = ScreenPilotStepCardData(
                    id = id,
                    appName = pkg.substringAfterLast('.'),
                    screenSummary = summary.ifBlank { "Active window has no readable labels." },
                    proposedAction = "Ready to inspect or assist",
                    targetLabel = "Review screen",
                ),
            )
        }
    }

    fun approveScreenPilotStep(card: ScreenPilotStepCardData) {
        DuetAccessibilityService.setPaused(false)
        val res = if (!card.textToType.isNullOrBlank()) {
            phoneExecutor.executeScreenType(card.targetLabel, card.textToType)
        } else {
            phoneExecutor.executeScreenTap(card.targetLabel)
        }
        updateActiveChat { list ->
            list.map { item ->
                if (item is ChatItem.ScreenPilotCard && item.id == card.id) {
                    item.copy(data = item.data.copy(isApproved = res.success))
                } else item
            }
        }
        showToast(res.summary)
    }

    fun stopScreenPilot() {
        DuetAccessibilityService.setPaused(true)
        updateActiveChat { list ->
            list.map { item ->
                if (item is ChatItem.ScreenPilotCard) item.copy(data = item.data.copy(isStopped = true)) else item
            }
        }
        showToast("Screen Pilot stopped")
    }

    fun undoActionLog(log: ActionLogUiItem) {
        if (!log.reversible || log.reverted) return
        viewModelScope.launch {
            val revertSummary = when (log.toolName) {
                "toggle_flashlight" -> {
                    phoneExecutor.toggleFlashlight(!phoneExecutor.isFlashlightOn).summary
                }
                "copy_to_clipboard" -> {
                    phoneExecutor.copyToClipboard("").summary
                }
                else -> "Marked reverted"
            }
            cloudRepo.markActionReverted(log.id, "Undone: $revertSummary")
            refreshDeviceStatus()
            showToast("Undid ${log.toolName}")
        }
    }

    // --- Routines ---
    fun addRoutine(name: String, prompt: String, scheduleLabel: String, intervalMinutes: Int) {
        val id = "rt_${System.currentTimeMillis()}"
        val item = RoutineItem(id, name, prompt, scheduleLabel, intervalMinutes, true, AutonomyRung.DRAFT_STAGE, "Scheduled")
        _uiState.update { it.copy(routines = listOf(item) + it.routines) }
        RoutineAlarmReceiver.scheduleRoutine(appContext, id, name, prompt, intervalMinutes, true)
        viewModelScope.launch {
            cloudRepo.saveRoutine(
                id,
                FsRoutine(id = id, name = name, prompt = prompt, scheduleLabel = scheduleLabel, intervalMinutes = intervalMinutes.toLong(), enabled = true, autonomyRung = "DRAFT_STAGE", lastRunSummary = "Scheduled"),
                isNew = true,
            )
        }
        showToast("Saved routine \"$name\"")
    }

    fun toggleRoutine(routineId: String) {
        val target = _uiState.value.routines.find { it.id == routineId } ?: return
        val next = target.copy(enabled = !target.enabled)
        _uiState.update { state -> state.copy(routines = state.routines.map { if (it.id == routineId) next else it }) }
        RoutineAlarmReceiver.scheduleRoutine(appContext, next.id, next.name, next.prompt, next.intervalMinutes, next.enabled)
        viewModelScope.launch {
            cloudRepo.saveRoutine(
                next.id,
                FsRoutine(id = next.id, name = next.name, prompt = next.prompt, scheduleLabel = next.scheduleLabel, intervalMinutes = next.intervalMinutes.toLong(), enabled = next.enabled, autonomyRung = next.autonomyRung.name, lastRunSummary = next.lastRunSummary),
                isNew = false,
            )
        }
    }

    fun runRoutineNow(routine: RoutineItem) {
        _uiState.update { it.copy(activeSheet = null, currentTab = MainTab.CHAT) }
        onSendChatMessage(routine.prompt)
    }

    fun deleteRoutine(routineId: String) {
        RoutineAlarmReceiver.scheduleRoutine(appContext, routineId, "", "", 0, false)
        _uiState.update { state -> state.copy(routines = state.routines.filterNot { it.id == routineId }) }
        viewModelScope.launch { cloudRepo.deleteRoutine(routineId) }
        showToast("Routine deleted")
    }

    // --- Voice / Talk Mode (Real SpeechRecognizer + Gemini + TTS) ---
    fun setVoiceOverlay(open: Boolean) {
        if (!open) {
            voiceController.stopListening()
            voiceController.stopSpeaking()
        }
        _uiState.update {
            it.copy(
                isVoiceOverlayOpen = open,
                isVoiceListening = false,
                voiceStatusText = if (open) "Tap mic to speak" else it.voiceStatusText,
                mascotMood = if (open) MascotMood.SPEAKING else MascotMood.IDLE,
                isAccountMenuOpen = false,
            )
        }
    }

    fun toggleVoiceMute() {
        val nextMuted = !_uiState.value.isVoiceMuted
        if (nextMuted) {
            voiceController.stopListening()
            voiceController.stopSpeaking()
        }
        _uiState.update { it.copy(isVoiceMuted = nextMuted, isVoiceListening = false, voiceStatusText = if (nextMuted) "Muted" else "Tap mic to speak") }
    }

    fun startRealVoiceListening() {
        if (_uiState.value.isVoiceMuted) return
        _uiState.update { it.copy(isVoiceListening = true, voiceStatusText = "Listening…") }
        voiceController.startListening(
            onPartial = { partial ->
                _uiState.update { it.copy(voiceStatusText = partial) }
            },
            onResult = { finalText ->
                _uiState.update { it.copy(isVoiceListening = false, voiceStatusText = "Thinking…") }
                speakVoicePrompt(finalText)
            },
            onError = { err ->
                _uiState.update { it.copy(isVoiceListening = false, voiceStatusText = err) }
            },
        )
    }

    fun speakVoicePrompt(text: String) {
        val id = System.currentTimeMillis()
        _uiState.update { state ->
            state.copy(
                voiceTranscript = state.voiceTranscript + VoiceTurn("vu_$id", true, text),
                voiceStatusText = "Thinking with Gemini…",
            )
        }
        viewModelScope.launch {
            try {
                val reply = geminiEngine.generateVoiceReply(text, _uiState.value.memories)
                _uiState.update { state ->
                    state.copy(
                        voiceTranscript = state.voiceTranscript + VoiceTurn("va_$id", false, reply),
                        voiceStatusText = "Speaking…",
                    )
                }
                if (!_uiState.value.isVoiceMuted) {
                    voiceController.speak(reply)
                }
                delay(1500)
                _uiState.update { it.copy(voiceStatusText = "Tap mic to speak") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Voice reply failed"
                _uiState.update { state ->
                    state.copy(
                        voiceTranscript = state.voiceTranscript + VoiceTurn("ve_$id", false, msg),
                        voiceStatusText = "Tap mic to retry",
                    )
                }
            }
        }
    }

    // --- Sheets ---
    fun openSheet(sheetType: SheetType) {
        if (sheetType == SheetType.DeviceHub) refreshDeviceStatus()
        _uiState.update { it.copy(activeSheet = sheetType, isAccountMenuOpen = false, isDrawerOpen = false) }
    }

    fun dismissSheet() {
        _uiState.update { it.copy(activeSheet = null) }
    }

    // --- Sessions & Computers ---
    fun checkComputerAgain() {
        if (_uiState.value.isCheckingComputer) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingComputer = true) }
            refreshDeviceStatus()
            delay(500)
            _uiState.update { it.copy(isCheckingComputer = false, lastCheckedText = "Checked just now") }
            showToast("Device & cloud status refreshed")
        }
    }

    fun selectActiveComputer(computerId: String) {
        _uiState.update { state ->
            val updated = state.computers.map { it.copy(isActive = it.id == computerId) }
            state.copy(computers = updated)
        }
        val activeName = _uiState.value.computers.find { it.id == computerId }?.name ?: "Device"
        showToast("Switched active host to $activeName")
    }

    fun addComputer(name: String) {
        val comp = SessionComputer(
            id = "comp_${System.currentTimeMillis()}",
            name = name,
            subtitle = "On · 2 folders",
            foldersCount = 2,
            isCloud = false,
            isOnline = true,
            isActive = true,
        )
        _uiState.update { state -> state.copy(computers = state.computers.map { it.copy(isActive = false) } + comp) }
        showToast("Paired $name")
    }

    // --- Memory / Skills / Connectors ---
    fun addMemory(fact: String, category: String) {
        val id = "mem_${System.currentTimeMillis()}"
        val entry = MemoryEntry(id, fact, category, true)
        _uiState.update { state -> state.copy(memories = listOf(entry) + state.memories) }
        viewModelScope.launch {
            cloudRepo.saveMemory(id, FsMemory(id = id, fact = fact, category = category, enabled = true), isNew = true)
        }
        showToast("Saved to cloud Memory")
    }

    fun toggleMemory(id: String) {
        val target = _uiState.value.memories.find { it.id == id } ?: return
        val next = target.copy(enabled = !target.enabled)
        _uiState.update { state -> state.copy(memories = state.memories.map { if (it.id == id) next else it }) }
        viewModelScope.launch {
            cloudRepo.saveMemory(id, FsMemory(id = id, fact = next.fact, category = next.category, enabled = next.enabled), isNew = false)
        }
    }

    fun deleteMemory(id: String) {
        _uiState.update { state -> state.copy(memories = state.memories.filterNot { it.id == id }) }
        viewModelScope.launch { cloudRepo.deleteMemory(id) }
    }

    fun toggleSkill(id: String) {
        _uiState.update { state -> state.copy(skills = state.skills.map { if (it.id == id) it.copy(enabled = !it.enabled) else it }) }
    }

    fun addSkill(name: String, description: String) {
        val skill = SkillItem("sk_${System.currentTimeMillis()}", name, description, 0, true)
        _uiState.update { state -> state.copy(skills = listOf(skill) + state.skills) }
        showToast("Added skill \"$name\"")
    }

    fun toggleConnector(id: String) {
        if (id == "con_notifications") {
            phoneExecutor.openNotificationListenerSettings()
            return
        }
        if (id == "con_screen_pilot") {
            phoneExecutor.openAccessibilitySettings()
            return
        }
        val target = _uiState.value.connectors.find { it.id == id } ?: return
        val next = target.copy(connected = !target.connected)
        _uiState.update { state -> state.copy(connectors = state.connectors.map { if (it.id == id) next else it }) }
        viewModelScope.launch {
            cloudRepo.saveConnector(
                next.id,
                FsConnector(id = next.id, name = next.name, description = next.description, category = next.category.name, connected = next.connected, autonomyRung = next.autonomyRung.name, syncedSummary = next.syncedSummary),
            )
        }
    }

    fun saveConnectorConfig(connectorId: String, endpoint: String, token: String, rung: AutonomyRung) {
        secretStore.saveEndpoint(connectorId, endpoint)
        secretStore.saveToken(connectorId, token)
        val hasCreds = secretStore.hasConfiguredCredentials(connectorId)
        val target = _uiState.value.connectors.find { it.id == connectorId } ?: return
        val next = target.copy(
            autonomyRung = rung,
            connected = hasCreds || target.connected,
            hasCredentials = hasCreds,
            syncedSummary = if (hasCreds) "Configured · ${rung.shortLabel}" else "${rung.label} mode",
        )
        _uiState.update { state ->
            state.copy(
                connectors = state.connectors.map { if (it.id == connectorId) next else it },
                activeSheet = SheetType.ConnectorsHub,
            )
        }
        viewModelScope.launch {
            cloudRepo.saveConnector(
                next.id,
                FsConnector(id = next.id, name = next.name, description = next.description, category = next.category.name, connected = next.connected, autonomyRung = next.autonomyRung.name, syncedSummary = next.syncedSummary),
            )
        }
        showToast("Saved ${next.name} (${rung.shortLabel})")
    }

    fun syncAllConnectors() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(connectors = state.connectors.map { if (it.connected) it.copy(isSyncing = true) else it })
            }
            refreshDeviceStatus()
            delay(650)
            _uiState.update { state ->
                state.copy(
                    connectors = enrichConnectors(state.connectors.map {
                        if (it.connected) it.copy(isSyncing = false, syncedSummary = "Synced just now") else it.copy(isSyncing = false)
                    }),
                )
            }
            showToast("Connectors refreshed")
        }
    }

    // --- Existing Action Card & Draft Card Flows (Real Executors) ---
    fun onHideActionCard(actionId: String) {
        updateActiveChat { list ->
            list.map { item ->
                if (item is ChatItem.ActionCard && item.data.id == actionId) item.copy(data = item.data.copy(isHidden = true)) else item
            }
        }
    }

    fun onStartActionCard(card: ActionCardData) {
        when (card.kind) {
            ActionCardKind.MORNING_BRIEF -> _uiState.update { it.copy(activeSheet = SheetType.MorningBrief, isMorningBriefPrepDone = false) }
            ActionCardKind.UPDATE_PROPOSAL -> _uiState.update { it.copy(activeSheet = SheetType.CustomerProposal, isProposalEdited = false) }
            ActionCardKind.OPEN_FORECAST -> _uiState.update { it.copy(activeSheet = SheetType.RevenueForecast) }
            ActionCardKind.OPEN_EMAIL_DRAFT -> _uiState.update { it.copy(activeTaskDetail = DuetSampleData.emailDetailForSeriesA()) }
            ActionCardKind.DRAFT_SLACK_UPDATE -> {
                updateActionCard(card.id) { it.copy(isCompleted = true) }
                onSendChatMessage("Draft a concise Slack launch update for Tomas in #launch.")
            }
        }
    }

    fun onDraftSend(draftId: String, updatedBody: String) {
        val target = _uiState.value.activeChatItems
            .filterIsInstance<ChatItem.DraftCard>()
            .firstOrNull { it.id == draftId }?.data ?: return
        viewModelScope.launch {
            val res = if (target.kind == DraftCardKind.SLACK_MESSAGE) {
                connectorExecutor.execute("post_slack_message", JSONObject().put("text", updatedBody).toString())
            } else if (target.headerTitle.contains("SMS", ignoreCase = true)) {
                connectorExecutor.execute(
                    "compose_sms".let { "draft_sms" },
                    JSONObject().put("phone", target.toLine.removePrefix("To:").trim()).put("body", updatedBody).toString(),
                )
            } else {
                connectorExecutor.execute(
                    "send_email",
                    JSONObject()
                        .put("to", target.toLine.removePrefix("To:").trim())
                        .put("subject", target.subjectLine.removePrefix("Subject:").trim())
                        .put("body", updatedBody)
                        .toString(),
                )
            }
            recordActionLog(
                if (target.kind == DraftCardKind.SLACK_MESSAGE) "post_slack_message" else "send_email",
                if (target.kind == DraftCardKind.SLACK_MESSAGE) "Slack" else "Gmail",
                RiskLevel.HIGH,
                if (res.success) ToolTraceStatus.DONE else ToolTraceStatus.FAILED,
                updatedBody.take(160),
                res.summary,
                false,
                0L,
            )
            updateActiveChat { list ->
                list.map { item ->
                    if (item is ChatItem.DraftCard && item.id == draftId) {
                        item.copy(data = item.data.copy(body = updatedBody, isSent = res.success))
                    } else item
                }
            }
            showToast(res.summary.take(70))
            if (res.success) flashHappyMood()
        }
    }

    fun onDraftDismiss(draftId: String) {
        updateActiveChat { list ->
            list.map { item ->
                if (item is ChatItem.DraftCard && item.id == draftId) item.copy(data = item.data.copy(isDismissed = true)) else item
            }
        }
    }

    // --- Morning Brief / Proposal / Forecast ---
    fun markMorningBriefPrepDone() { _uiState.update { it.copy(isMorningBriefPrepDone = true) } }

    fun toggleBriefItem(key: String) {
        _uiState.update { state ->
            val set = state.completedBriefItems
            state.copy(completedBriefItems = if (key in set) set - key else set + key)
        }
    }

    fun markProposalEdited() { _uiState.update { it.copy(isProposalEdited = true) } }
    fun updateProposalScope(newScope: String) { _uiState.update { it.copy(proposalScope = newScope) } }

    fun addProposalPhase(phase: String, scope: String, whenLabel: String) {
        val row = ProposalTimelineRow("row_${System.currentTimeMillis()}", phase, scope, whenLabel)
        _uiState.update { it.copy(proposalRows = it.proposalRows + row) }
        showToast("Added phase $phase")
    }

    fun selectForecastScenario(scenario: ForecastScenario) { _uiState.update { it.copy(forecastScenario = scenario) } }
    fun selectQuarterIndex(index: Int) { _uiState.update { it.copy(selectedQuarterIndex = index) } }

    // --- Make Studio Docs (Cloud Synced) ---
    fun toggleMakeCategory(cat: MakeFilterCategory) { _uiState.update { it.copy(makeFilterCategory = cat) } }

    fun toggleMakeSearch() {
        _uiState.update { it.copy(isMakeSearchActive = !it.isMakeSearchActive, makeSearchQuery = if (it.isMakeSearchActive) "" else it.makeSearchQuery) }
    }

    fun onMakeSearchChange(query: String) { _uiState.update { it.copy(makeSearchQuery = query) } }

    fun togglePinArtifact(docId: String) {
        val target = _uiState.value.artifacts.find { it.id == docId } ?: return
        val nextPinned = !target.isPinned
        _uiState.update { state -> state.copy(artifacts = state.artifacts.map { if (it.id == docId) it.copy(isPinned = nextPinned) else it }) }
        val body = (target.sheetType as? SheetType.GenericDoc)?.body ?: target.previewBody
        viewModelScope.launch {
            cloudRepo.saveArtifact(
                docId,
                FsArtifact(id = docId, title = target.title, subtitleTime = target.subtitleTime, section = target.section.name, category = target.category.name, previewBody = target.previewBody, body = body, badgeText = target.badgeText, pinned = nextPinned),
                isNew = false,
            )
        }
    }

    fun createArtifactFromTemplate(title: String, template: DocTemplate) {
        val id = "art_${System.currentTimeMillis()}"
        val preview = template.starterBody.replace("\n", " ").take(120)
        val doc = ArtifactDoc(
            id = id,
            title = title,
            subtitleTime = "Just now",
            section = ArtifactSection.CHANGED_TODAY,
            category = template.category,
            previewBody = preview,
            badgeText = "New",
            hasCoralBorder = true,
            sheetType = SheetType.GenericDoc(id, title, "Draft · Just now", template.starterBody),
        )
        _uiState.update { state -> state.copy(artifacts = listOf(doc) + state.artifacts, activeSheet = doc.sheetType) }
        viewModelScope.launch {
            cloudRepo.saveArtifact(
                id,
                FsArtifact(id = id, title = title, subtitleTime = "Just now", section = ArtifactSection.CHANGED_TODAY.name, category = template.category.name, previewBody = preview, body = template.starterBody, badgeText = "New", pinned = false),
                isNew = true,
            )
        }
        showToast("Created \"$title\"")
    }

    fun saveGenericDoc(docId: String, title: String, body: String) {
        val preview = body.take(120).replace("\n", " ")
        _uiState.update { state ->
            state.copy(
                artifacts = state.artifacts.map { doc ->
                    if (doc.id == docId) doc.copy(title = title, subtitleTime = "Saved just now", previewBody = preview, sheetType = SheetType.GenericDoc(docId, title, "Saved just now", body)) else doc
                },
            )
        }
        viewModelScope.launch {
            cloudRepo.saveArtifact(
                docId,
                FsArtifact(id = docId, title = title, subtitleTime = "Saved just now", section = ArtifactSection.CHANGED_TODAY.name, category = ArtifactCategory.DRAFT.name, previewBody = preview, body = body, pinned = false),
                isNew = false,
            )
        }
        showToast("Saved \"$title\"")
    }

    fun duplicateDoc(docId: String) {
        val orig = _uiState.value.artifacts.find { it.id == docId } ?: return
        val newId = "art_${System.currentTimeMillis()}"
        val copyTitle = "${orig.title} (Copy)"
        val origBody = (orig.sheetType as? SheetType.GenericDoc)?.body ?: orig.previewBody
        val copyDoc = orig.copy(
            id = newId,
            title = copyTitle,
            subtitleTime = "Just now",
            isPinned = false,
            section = ArtifactSection.CHANGED_TODAY,
            badgeText = "Copy",
            sheetType = SheetType.GenericDoc(newId, copyTitle, "Copy · Just now", origBody),
        )
        _uiState.update { state -> state.copy(artifacts = listOf(copyDoc) + state.artifacts, activeSheet = null) }
        viewModelScope.launch {
            cloudRepo.saveArtifact(
                newId,
                FsArtifact(id = newId, title = copyTitle, subtitleTime = "Just now", section = ArtifactSection.CHANGED_TODAY.name, category = orig.category.name, previewBody = orig.previewBody, body = origBody, badgeText = "Copy", pinned = false),
                isNew = true,
            )
        }
        showToast("Duplicated \"$copyTitle\"")
    }

    fun deleteDoc(docId: String) {
        _uiState.update { state -> state.copy(artifacts = state.artifacts.filterNot { it.id == docId }, activeSheet = null) }
        viewModelScope.launch { cloudRepo.deleteArtifact(docId) }
        showToast("Document deleted")
    }

    // --- Quick Agent Scenes ---
    fun triggerNextDemoScene() {
        _uiState.update { it.copy(currentTab = MainTab.CHAT, activeSheet = null) }
        val prompts = listOf(
            "Check my phone status and suggest what to optimize.",
            "Set a 5 minute focus timer and create a task to send the launch update.",
            "Draft a quick email to Maya confirming Thursday at 10 AM.",
        )
        val step = _uiState.value.demoStepIndex
        _uiState.update { it.copy(demoStepIndex = step + 1) }
        onSendChatMessage(prompts[step % prompts.size])
    }

    fun dismissPushBanner() { _uiState.update { it.copy(pushBanner = null) } }

    // --- Tasks & Task Detail (Cloud Synced) ---
    fun onTaskClick(task: TaskItem) {
        when {
            task.hasEmailDetail -> {
                val detail = if (task.emailPresetId == "series_a") DuetSampleData.emailDetailForSeriesA() else DuetSampleData.emailDetailForVendor()
                _uiState.update { it.copy(activeTaskDetail = detail) }
            }
            task.sheetType != null -> _uiState.update { it.copy(activeSheet = task.sheetType) }
            else -> _uiState.update {
                it.copy(activeSheet = SheetType.GenericDoc(task.id, task.title, "${task.status.label} · ${task.timestamp}", task.detail))
            }
        }
    }

    fun openMayaEmailFromBrief() {
        _uiState.update { it.copy(activeSheet = null, activeTaskDetail = DuetSampleData.emailDetailForSeriesA()) }
    }

    fun onStartSuggestedTask() {
        _uiState.update { it.copy(currentTab = MainTab.CHAT) }
        onSendChatMessage("Draft a Slack launch update for Tomas.")
    }

    fun onDismissSuggestedTask() {
        val suggestedIds = _uiState.value.darkTasks.filter { it.isSuggested }.map { it.id }
        _uiState.update { state -> state.copy(darkTasks = state.darkTasks.filterNot { it.isSuggested }) }
        viewModelScope.launch { suggestedIds.forEach { cloudRepo.deleteTask(it) } }
        showToast("Suggestion dismissed")
    }

    fun closeTaskDetail() { _uiState.update { it.copy(activeTaskDetail = null) } }

    fun sendDetailEmail(updatedBody: String) {
        val current = _uiState.value.activeTaskDetail ?: return
        val res = phoneExecutor.composeEmail(
            to = current.emailDraft.toLine.removePrefix("To:").trim(),
            subject = current.emailDraft.subjectLine.removePrefix("Subject:").trim(),
            body = updatedBody,
        )
        _uiState.update { state ->
            state.copy(
                activeTaskDetail = current.copy(
                    status = TaskStatus.READY_FOR_REVIEW,
                    emailDraft = current.emailDraft.copy(body = updatedBody, isSent = res.success),
                ),
            )
        }
        viewModelScope.launch {
            recordActionLog("send_email", "Gmail", RiskLevel.HIGH, if (res.success) ToolTraceStatus.DONE else ToolTraceStatus.FAILED, current.emailDraft.toLine, res.summary, false, 0L)
        }
        showToast(res.summary.take(70))
        if (res.success) flashHappyMood()
    }

    fun dismissDetailEmail() {
        _uiState.update { state ->
            val current = state.activeTaskDetail ?: return@update state
            state.copy(activeTaskDetail = current.copy(emailDraft = current.emailDraft.copy(isDismissed = true)))
        }
    }

    fun replyInTaskDetail(text: String) {
        val id = System.currentTimeMillis()
        _uiState.update { state ->
            val current = state.activeTaskDetail ?: return@update state
            state.copy(
                activeTaskDetail = current.copy(
                    followUpReplies = current.followUpReplies + ChatItem.UserMessage("du_$id", text),
                ),
            )
        }
        viewModelScope.launch {
            val reply = runCatching {
                geminiEngine.generateVoiceReply("Update email draft with: $text", _uiState.value.memories)
            }.getOrDefault("Noted — tap Edit on the card to refine the wording before sending.")
            _uiState.update { state ->
                val current = state.activeTaskDetail ?: return@update state
                state.copy(
                    activeTaskDetail = current.copy(
                        followUpReplies = current.followUpReplies + ChatItem.AssistantMessage("da_$id", reply),
                    ),
                )
            }
        }
    }

    fun toggleDarkTaskResolved(taskId: String) {
        toggleTaskResolvedInternal(taskId, isDark = true)
    }

    fun toggleLightTaskResolved(taskId: String) {
        toggleTaskResolvedInternal(taskId, isDark = false)
    }

    private fun toggleTaskResolvedInternal(taskId: String, isDark: Boolean) {
        val target = (if (isDark) _uiState.value.darkTasks else _uiState.value.lightTasks).find { it.id == taskId } ?: return
        val nowResolved = !target.isResolved
        val nextStatus = if (nowResolved) TaskStatus.RESOLVED else TaskStatus.NEEDS_INPUT
        _uiState.update { state ->
            val nextDark = state.darkTasks.map { if (it.id == taskId) it.copy(isResolved = nowResolved, status = nextStatus) else it }
            val nextLight = state.lightTasks.map { if (it.id == taskId) it.copy(isResolved = nowResolved, status = nextStatus) else it }
            state.copy(
                darkTasks = nextDark,
                lightTasks = nextLight,
                tasksBadgeCount = recalculateBadge(nextDark),
                undoAction = if (nowResolved) UndoAction("Completed \"${target.title}\"", taskId, target.status, false) else null,
            )
        }
        viewModelScope.launch {
            cloudRepo.upsertTask(
                taskId,
                FsTask(id = taskId, title = target.title, detail = target.detail, status = nextStatus.name, channelId = target.channelId, timestampLabel = target.timestamp, suggested = target.isSuggested, upNext = target.isUpNext, resolved = nowResolved, priorityScore = target.priorityScore.toLong()),
                isNew = false,
            )
        }
        if (nowResolved) clearUndoLater()
    }

    fun undoLastTaskToggle() {
        val undo = _uiState.value.undoAction ?: return
        val target = _uiState.value.darkTasks.find { it.id == undo.taskId } ?: return
        _uiState.update { state ->
            val updatedDark = state.darkTasks.map { if (it.id == undo.taskId) it.copy(isResolved = undo.previousResolved, status = undo.previousStatus) else it }
            val updatedLight = state.lightTasks.map { if (it.id == undo.taskId) it.copy(isResolved = undo.previousResolved, status = undo.previousStatus) else it }
            state.copy(darkTasks = updatedDark, lightTasks = updatedLight, tasksBadgeCount = recalculateBadge(updatedDark), undoAction = null)
        }
        viewModelScope.launch {
            cloudRepo.upsertTask(
                undo.taskId,
                FsTask(id = undo.taskId, title = target.title, detail = target.detail, status = undo.previousStatus.name, channelId = target.channelId, timestampLabel = target.timestamp, suggested = target.isSuggested, upNext = target.isUpNext, resolved = undo.previousResolved, priorityScore = target.priorityScore.toLong()),
                isNew = false,
            )
        }
    }

    fun deleteTask(taskId: String) {
        _uiState.update { state ->
            val updatedDark = state.darkTasks.filterNot { it.id == taskId }
            val updatedLight = state.lightTasks.filterNot { it.id == taskId }
            state.copy(darkTasks = updatedDark, lightTasks = updatedLight, tasksBadgeCount = recalculateBadge(updatedDark))
        }
        viewModelScope.launch { cloudRepo.deleteTask(taskId) }
        showToast("Task deleted")
    }

    fun addTaskQuick(title: String) {
        createTaskInternal(title, "Added just now", TaskStatus.WORKING, _uiState.value.selectedChannelId, false)
        showToast("Added \"$title\"")
    }

    fun addTaskFull(title: String, detail: String, status: TaskStatus, channelId: String, upNext: Boolean) {
        createTaskInternal(title, detail, status, channelId, upNext)
        _uiState.update { it.copy(activeSheet = null) }
        showToast("Added \"$title\"")
    }

    private fun createTaskInternal(title: String, detail: String, status: TaskStatus, channelId: String, upNext: Boolean) {
        val id = "task_${System.currentTimeMillis()}"
        val item = TaskItem(
            id = id,
            title = title,
            status = status,
            detail = detail,
            timestamp = "now",
            channelId = channelId,
            isUpNext = upNext,
            priorityScore = 1,
            sheetType = SheetType.GenericDoc(id, title, "${status.label} · Synced", detail),
        )
        _uiState.update { state ->
            val updatedDark = listOf(item) + state.darkTasks
            val updatedLight = listOf(item) + state.lightTasks
            state.copy(darkTasks = updatedDark, lightTasks = updatedLight, tasksBadgeCount = recalculateBadge(updatedDark))
        }
        viewModelScope.launch {
            cloudRepo.upsertTask(
                id,
                FsTask(id = id, title = title, detail = detail, status = status.name, channelId = channelId, timestampLabel = "now", suggested = false, upNext = upNext, resolved = false, priorityScore = 1L),
                isNew = true,
            )
        }
    }

    fun setNewChannelDialogOpen(open: Boolean) {
        _uiState.update { it.copy(isNewChannelDialogOpen = open, isDrawerOpen = false) }
    }

    fun addChannel(name: String, description: String) {
        val id = name.lowercase().replace(Regex("[^a-z0-9]+"), "_") + "_${System.currentTimeMillis() % 1000}"
        val channel = ChannelItem(id, name, description, ChannelIconType.SPARK, isCustom = true)
        _uiState.update { state -> state.copy(channels = state.channels + channel, isNewChannelDialogOpen = false) }
        viewModelScope.launch {
            cloudRepo.saveChannel(id, FsChannel(id = id, name = name, subtitle = description, iconType = "SPARK", custom = true))
        }
        selectChannel(id)
        showToast("Created #$name")
    }

    fun selectLightFilter(tab: TaskFilterTab) { _uiState.update { it.copy(selectedLightFilter = tab) } }
    fun selectStatusFilter(filter: TaskStatusFilter) { _uiState.update { it.copy(taskStatusFilter = filter) } }

    fun cycleSortOrder() {
        _uiState.update { state ->
            val next = when (state.taskSortOrder) {
                TaskSortOrder.PRIORITY -> TaskSortOrder.TITLE
                TaskSortOrder.TITLE -> TaskSortOrder.RECENT
                TaskSortOrder.RECENT -> TaskSortOrder.PRIORITY
            }
            state.copy(taskSortOrder = next)
        }
    }

    fun toggleImportantExpanded() { _uiState.update { it.copy(isImportantExpanded = !it.isImportantExpanded) } }
    fun toggleSuggestedExpanded() { _uiState.update { it.copy(isSuggestedExpanded = !it.isSuggestedExpanded) } }
    fun toggleResolvedExpanded() { _uiState.update { it.copy(isResolvedExpanded = !it.isResolvedExpanded) } }
    fun toggleSearch() { _uiState.update { it.copy(isSearchActive = !it.isSearchActive, searchQuery = if (it.isSearchActive) "" else it.searchQuery) } }
    fun onSearchQueryChange(query: String) { _uiState.update { it.copy(searchQuery = query) } }

    fun resetWorkspace() {
        showToast("Refreshing cloud workspace…")
        refreshDeviceStatus()
    }

    fun signOut(credentialManager: CredentialManager, scope: CoroutineScope, onComplete: () -> Unit) {
        activeAgentJob?.cancel()
        activePlanJob?.cancel()
        voiceController.stopListening()
        voiceController.stopSpeaking()
        signOutGoogle(credentialManager, scope, onComplete)
    }

    fun showToast(message: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(toastMessage = message) }
            delay(2400)
            _uiState.update { if (it.toastMessage == message) it.copy(toastMessage = null) else it }
        }
    }

    private fun clearUndoLater() {
        val current = _uiState.value.undoAction ?: return
        viewModelScope.launch {
            delay(3600)
            _uiState.update { if (it.undoAction == current) it.copy(undoAction = null) else it }
        }
    }

    private suspend fun recordActionLog(
        toolName: String,
        connector: String,
        riskLevel: RiskLevel,
        status: ToolTraceStatus,
        inputSummary: String,
        outputSummary: String,
        reversible: Boolean,
        latencyMs: Long,
    ) {
        val id = "log_${System.currentTimeMillis()}"
        cloudRepo.logAction(
            id,
            FsActionLog(
                id = id,
                toolName = toolName,
                connector = connector,
                riskLevel = riskLevel.name,
                status = status.name,
                inputSummary = inputSummary.take(600),
                outputSummary = outputSummary.take(1000),
                reversible = reversible,
                reverted = false,
                latencyMs = latencyMs,
            ),
        )
    }

    private suspend fun decodeScaledBitmap(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            appContext.contentResolver.openInputStream(uri)?.use { stream ->
                val raw = BitmapFactory.decodeStream(stream) ?: return@use null
                val maxDim = 1024
                if (raw.width <= maxDim && raw.height <= maxDim) return@use raw
                val scale = maxDim.toFloat() / maxOf(raw.width, raw.height)
                Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt(), (raw.height * scale).toInt(), true)
            }
        }.getOrNull()
    }

    private fun findConnectorRungForTool(toolName: String): AutonomyRung {
        val id = when {
            toolName.contains("email") -> "con_gmail"
            toolName.contains("drive") -> "con_drive"
            toolName.contains("calendar") -> "con_cal"
            toolName.contains("slack") -> "con_slack"
            toolName.contains("notion") -> "con_notion"
            toolName.contains("github") -> "con_github"
            toolName.contains("webhook") -> "con_webhook"
            toolName.contains("notification") -> "con_notifications"
            toolName.contains("screen") -> "con_screen_pilot"
            else -> "con_phone"
        }
        return _uiState.value.connectors.find { it.id == id }?.autonomyRung ?: _uiState.value.defaultAutonomyRung
    }

    private fun connectorLabelForTool(toolName: String): String = when {
        toolName.contains("email") -> "Gmail"
        toolName.contains("drive") -> "Drive"
        toolName.contains("calendar") -> "Calendar"
        toolName.contains("slack") -> "Slack"
        toolName.contains("notion") -> "Notion"
        toolName.contains("github") -> "GitHub"
        toolName.contains("webhook") -> "Webhook"
        toolName.contains("notification") -> "Notifications"
        toolName.contains("screen") -> "Screen Pilot"
        else -> "Phone"
    }

    private fun updateActiveChat(transform: (List<ChatItem>) -> List<ChatItem>) {
        _uiState.update { state ->
            val key = state.selectedChannelId
            val updated = transform(state.chatByChannel[key] ?: emptyList())
            state.copy(chatByChannel = state.chatByChannel + (key to updated))
        }
    }

    private fun updateActionCard(actionId: String, transform: (ActionCardData) -> ActionCardData) {
        updateActiveChat { list ->
            list.map { item ->
                if (item is ChatItem.ActionCard && item.data.id == actionId) item.copy(data = transform(item.data)) else item
            }
        }
    }

    private fun updatePlanCard(planId: String, transform: (AgentPlanCardData) -> AgentPlanCardData) {
        updateActiveChat { list ->
            list.map { item ->
                if (item is ChatItem.AgentPlanCard && item.id == planId) item.copy(data = transform(item.data)) else item
            }
        }
    }

    private fun updatePlanStepStatus(planId: String, stepId: String, status: ToolTraceStatus, note: String) {
        updatePlanCard(planId) { plan ->
            plan.copy(
                steps = plan.steps.map { s ->
                    if (s.id == stepId) s.copy(status = status, resultNote = note) else s
                },
            )
        }
    }

    private fun recalculateBadge(tasks: List<TaskItem>): Int =
        tasks.count { !it.isResolved && !it.isSuggested && it.status == TaskStatus.NEEDS_INPUT }

    class Factory(
        private val context: Context,
        private val isLocalSession: Boolean = false,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DuetViewModel(context.applicationContext, isLocalSession) as T
        }
    }
}
