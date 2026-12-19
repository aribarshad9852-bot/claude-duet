package com.example.model

import androidx.compose.runtime.Immutable

enum class MainTab {
    CHAT,
    TASKS,
    MAKE,
}

enum class MascotMood {
    IDLE,
    THINKING,
    SPEAKING,
    PLAYFUL,
    HAPPY,
}

enum class TaskStatus(val label: String) {
    READY_FOR_REVIEW("Ready for review"),
    NEEDS_INPUT("Needs input"),
    WORKING("Working"),
    SUGGESTED("Suggested"),
    RESOLVED("Resolved"),
}

enum class TaskFilterTab(val label: String) {
    ACTIVE("Active"),
    UP_NEXT("Up next"),
}

enum class TaskStatusFilter(val label: String) {
    ALL("All"),
    REVIEW("Review"),
    INPUT("Input"),
    WORKING("Working"),
    DONE("Done"),
}

enum class TaskSortOrder(val label: String) {
    PRIORITY("Priority"),
    TITLE("A–Z"),
    RECENT("Recent"),
}

enum class MakeFilterCategory(val label: String) {
    ALL("All"),
    CHANGED("Changed"),
    PINNED("Pinned"),
    BRIEFS("Briefs"),
    FORECASTS("Forecasts"),
    DRAFTS("Drafts"),
}

enum class ForecastScenario(val label: String, val annualTotal: String, val note: String) {
    CONSERVATIVE("Downside", "\$5.1M", "Assumes 18% slippage on enterprise renewals and slower Q2 hiring."),
    BASE("Base", "\$6.4M", "The open pipeline and last year's close rate. \$6.4M for the year."),
    UPSIDE("Best case", "\$7.9M", "Includes two accelerated multi-year Harbor pilot expansions in Q3."),
}

enum class ChannelIconType {
    STACK,
    CALENDAR,
    SPARK,
    BRIEFCASE,
}

@Immutable
data class ChannelItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val iconType: ChannelIconType = ChannelIconType.CALENDAR,
    val isCustom: Boolean = false,
)

@Immutable
data class TaskItem(
    val id: String,
    val title: String,
    val status: TaskStatus,
    val detail: String,
    val timestamp: String,
    val channelId: String = "meeting_prep",
    val isSuggested: Boolean = false,
    val isUpNext: Boolean = false,
    val isSlackSuggested: Boolean = false,
    val isResolved: Boolean = false,
    val priorityScore: Int = 2,
    val sheetType: SheetType? = null,
    val linkedArtifactId: String? = null,
    val hasEmailDetail: Boolean = false,
    val emailPresetId: String? = null,
    val progressArc: Float = 0.72f,
)

enum class ActionCardKind {
    MORNING_BRIEF,
    UPDATE_PROPOSAL,
    DRAFT_SLACK_UPDATE,
    OPEN_FORECAST,
    OPEN_EMAIL_DRAFT,
}

enum class DraftCardKind {
    SLACK_MESSAGE,
    EMAIL_DRAFT,
}

@Immutable
data class ActionCardData(
    val id: String,
    val kind: ActionCardKind,
    val title: String,
    val description: String,
    val hideLabel: String = "Hide",
    val startLabel: String = "Start",
    val isHidden: Boolean = false,
    val isLoading: Boolean = false,
    val isCompleted: Boolean = false,
)

@Immutable
data class DraftCardData(
    val id: String,
    val kind: DraftCardKind,
    val headerTitle: String,
    val toLine: String,
    val subjectLine: String = "",
    val body: String,
    val attachmentName: String? = null,
    val attachmentSize: String? = null,
    val primaryLabel: String = "Send",
    val secondaryLabel: String = "Edit",
    val isSent: Boolean = false,
    val isDismissed: Boolean = false,
)

@Immutable
data class ArtifactLinkCardData(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val sheetType: SheetType,
)

@Immutable
sealed interface ChatItem {
    val id: String

    @Immutable
    data class Timestamp(
        override val id: String,
        val text: String,
    ) : ChatItem

    @Immutable
    data class AssistantMessage(
        override val id: String,
        val text: String,
        val isPinned: Boolean = false,
        val quickReplies: List<String> = emptyList(),
    ) : ChatItem

    @Immutable
    data class UserMessage(
        override val id: String,
        val text: String,
        val attachmentLabel: String? = null,
    ) : ChatItem

    @Immutable
    data class ActionCard(
        override val id: String,
        val data: ActionCardData,
    ) : ChatItem

    @Immutable
    data class DraftCard(
        override val id: String,
        val data: DraftCardData,
    ) : ChatItem

    @Immutable
    data class ArtifactLink(
        override val id: String,
        val data: ArtifactLinkCardData,
    ) : ChatItem

    @Immutable
    data class TypingIndicator(
        override val id: String,
        val statusText: String = "Thinking…",
    ) : ChatItem

    @Immutable
    data class AgentPlanCard(
        override val id: String,
        val data: AgentPlanCardData,
    ) : ChatItem

    @Immutable
    data class ToolLedgerCard(
        override val id: String,
        val traces: List<ToolTraceItem>,
        val modelUsed: String = "gemini-4-hydrogen",
    ) : ChatItem

    @Immutable
    data class DeviceActionCard(
        override val id: String,
        val data: DeviceActionCardData,
    ) : ChatItem

    @Immutable
    data class DisambiguationCard(
        override val id: String,
        val data: DisambiguationCardData,
    ) : ChatItem

    @Immutable
    data class ScreenPilotCard(
        override val id: String,
        val data: ScreenPilotStepCardData,
    ) : ChatItem

    @Immutable
    data class NotificationDigestCard(
        override val id: String,
        val items: List<CapturedNotificationItem>,
    ) : ChatItem

    @Immutable
    data class ErrorCard(
        override val id: String,
        val message: String,
        val retryPrompt: String,
    ) : ChatItem
}

enum class ArtifactSection {
    CHANGED_TODAY,
    PINNED,
}

enum class ArtifactCategory {
    BRIEF,
    PROPOSAL,
    FORECAST,
    DRAFT,
}

@Immutable
data class ArtifactDoc(
    val id: String,
    val title: String,
    val subtitleTime: String,
    val section: ArtifactSection,
    val category: ArtifactCategory = ArtifactCategory.DRAFT,
    val previewBody: String = "",
    val badgeText: String? = null,
    val hasCoralBorder: Boolean = false,
    val isPinned: Boolean = false,
    val sheetType: SheetType,
)

@Immutable
data class SessionComputer(
    val id: String,
    val name: String,
    val subtitle: String,
    val foldersCount: Int = 3,
    val isCloud: Boolean = false,
    val isOnline: Boolean = true,
    val isActive: Boolean = false,
)

@Immutable
data class MemoryEntry(
    val id: String,
    val fact: String,
    val category: String,
    val enabled: Boolean = true,
)

@Immutable
data class SkillItem(
    val id: String,
    val name: String,
    val description: String,
    val usageCount: Int = 0,
    val enabled: Boolean = true,
)

@Immutable
data class ConnectorItem(
    val id: String,
    val name: String,
    val description: String,
    val syncedSummary: String,
    val connected: Boolean = true,
    val isSyncing: Boolean = false,
    val category: ConnectorCategory = ConnectorCategory.GOOGLE,
    val autonomyRung: AutonomyRung = AutonomyRung.DRAFT_STAGE,
    val hasCredentials: Boolean = false,
)

@Immutable
data class BarDataPoint(
    val label: String,
    val valueLabel: String,
    val detail: String,
    val fraction: Float,
)

@Immutable
data class ProposalTimelineRow(
    val id: String,
    val phase: String,
    val scope: String,
    val whenLabel: String,
)

@Immutable
data class DocTemplate(
    val id: String,
    val title: String,
    val description: String,
    val category: ArtifactCategory,
    val starterBody: String,
)

sealed interface SheetType {
    data object Sessions : SheetType
    data object MorningBrief : SheetType
    data object CustomerProposal : SheetType
    data object RevenueForecast : SheetType
    data object MemoryManager : SheetType
    data object SkillsLibrary : SheetType
    data object ConnectorsHub : SheetType
    data object TemplateGallery : SheetType
    data object ComposerQuickActions : SheetType
    data object NewTaskForm : SheetType
    data object ActionHistory : SheetType
    data object RoutinesStudio : SheetType
    data object DeviceHub : SheetType
    data class ConnectorConfig(val connectorId: String) : SheetType
    data class GenericDoc(val docId: String, val title: String, val subtitle: String, val body: String) : SheetType
}

@Immutable
data class PushNotificationBanner(
    val title: String,
    val timeLabel: String,
    val message: String,
)

@Immutable
data class TaskDetailState(
    val taskId: String,
    val title: String,
    val status: TaskStatus,
    val userPrompt: String,
    val assistantReply: String,
    val emailDraft: DraftCardData,
    val followUpReplies: List<ChatItem> = emptyList(),
)

@Immutable
data class UndoAction(
    val message: String,
    val taskId: String,
    val previousStatus: TaskStatus,
    val previousResolved: Boolean,
)

@Immutable
data class VoiceTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
)

@Immutable
data class DuetUiState(
    val isDarkTheme: Boolean = true,
    val currentTab: MainTab = MainTab.CHAT,
    val mascotMood: MascotMood = MascotMood.IDLE,
    val isDrawerOpen: Boolean = false,
    val isAccountMenuOpen: Boolean = false,
    val isVoiceOverlayOpen: Boolean = false,
    val voiceTranscript: List<VoiceTurn> = emptyList(),
    val isVoiceMuted: Boolean = false,
    val isNewChannelDialogOpen: Boolean = false,
    val selectedChannelId: String = "meeting_prep",
    val channels: List<ChannelItem> = emptyList(),
    val chatByChannel: Map<String, List<ChatItem>> = emptyMap(),
    val pendingAttachment: String? = null,
    val darkTasks: List<TaskItem> = emptyList(),
    val lightTasks: List<TaskItem> = emptyList(),
    val selectedLightFilter: TaskFilterTab = TaskFilterTab.ACTIVE,
    val taskStatusFilter: TaskStatusFilter = TaskStatusFilter.ALL,
    val taskSortOrder: TaskSortOrder = TaskSortOrder.PRIORITY,
    val makeFilterCategory: MakeFilterCategory = MakeFilterCategory.ALL,
    val makeSearchQuery: String = "",
    val isMakeSearchActive: Boolean = false,
    val isResolvedExpanded: Boolean = false,
    val isImportantExpanded: Boolean = true,
    val isSuggestedExpanded: Boolean = true,
    val isSearchActive: Boolean = false,
    val searchQuery: String = "",
    val tasksBadgeCount: Int = 1,
    val artifacts: List<ArtifactDoc> = emptyList(),
    val proposalRows: List<ProposalTimelineRow> = emptyList(),
    val proposalScope: String = "Support and sales teams. 240 seats, with single sign-on and admin controls.",
    val forecastScenario: ForecastScenario = ForecastScenario.BASE,
    val selectedQuarterIndex: Int = 3,
    val computers: List<SessionComputer> = emptyList(),
    val lastCheckedText: String = "Checked at 8:30 AM",
    val isCheckingComputer: Boolean = false,
    val memories: List<MemoryEntry> = emptyList(),
    val skills: List<SkillItem> = emptyList(),
    val connectors: List<ConnectorItem> = emptyList(),
    val activeSheet: SheetType? = null,
    val activeTaskDetail: TaskDetailState? = null,
    val pushBanner: PushNotificationBanner? = null,
    val demoStepIndex: Int = 0,
    val isMorningBriefPrepDone: Boolean = false,
    val completedBriefItems: Set<String> = emptySet(),
    val isProposalEdited: Boolean = false,
    val toastMessage: String? = null,
    val undoAction: UndoAction? = null,
    val userDisplayName: String = "Arib",
    val userEmail: String = "",
    val isAgentRunning: Boolean = false,
    val isSyncingCloud: Boolean = false,
    val isFlashlightOn: Boolean = false,
    val isNotificationAccessEnabled: Boolean = false,
    val isAccessibilityEnabled: Boolean = false,
    val pendingImageUri: String? = null,
    val routines: List<RoutineItem> = emptyList(),
    val actionLogs: List<ActionLogUiItem> = emptyList(),
    val capturedNotifications: List<CapturedNotificationItem> = emptyList(),
    val deviceStatusSummary: String = "",
    val voiceStatusText: String = "Tap mic to speak",
    val isVoiceListening: Boolean = false,
    val defaultAutonomyRung: AutonomyRung = AutonomyRung.DRAFT_STAGE,
) {
    val activeChatItems: List<ChatItem>
        get() = chatByChannel[selectedChannelId] ?: emptyList()

    val memoryEnabledCount: Int get() = memories.count { it.enabled }
    val skillsEnabledCount: Int get() = skills.count { it.enabled }
    val connectorsEnabledCount: Int get() = connectors.count { it.connected }
}
