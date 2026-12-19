package com.example.model

import androidx.compose.runtime.Immutable

enum class AutonomyRung(
    val label: String,
    val shortLabel: String,
    val description: String,
) {
    READ_ONLY("Read-only", "Read", "Can inspect and summarize data only."),
    SUGGEST("Suggest only", "Suggest", "Proposes steps; never stages or executes."),
    DRAFT_STAGE("Draft & stage", "Draft", "Auto-reads & drafts; you confirm sends & writes."),
    CONFIRM_ALL("Confirm every action", "Confirm", "Asks before every tool call."),
    AUTO_LOW_RISK("Auto-run low-risk", "Auto", "Runs low-risk local tools; still gates sends/deletes."),
    ;

    companion object {
        fun fromRaw(raw: String?): AutonomyRung =
            entries.firstOrNull { it.name == raw } ?: DRAFT_STAGE
    }
}

enum class RiskLevel(val label: String) {
    LOW("Low risk"),
    MEDIUM("Medium risk"),
    HIGH("High risk · Needs approval"),
    ;

    companion object {
        fun fromRaw(raw: String?): RiskLevel =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class ConnectorCategory(val label: String) {
    GOOGLE("Google Workspace"),
    PHONE("Android Phone Tools"),
    OS_OPT_IN("Power OS Access (Opt-in)"),
    WORK("Work & Dev Apps"),
    WEBHOOK("Custom Webhooks"),
    ;

    companion object {
        fun fromRaw(raw: String?): ConnectorCategory =
            entries.firstOrNull { it.name == raw } ?: GOOGLE
    }
}

enum class ToolTraceStatus(val label: String) {
    QUEUED("Queued"),
    RUNNING("Running"),
    DONE("Done"),
    BLOCKED("Needs approval"),
    FAILED("Failed"),
    REVERTED("Undone"),
}

@Immutable
data class ToolTraceItem(
    val id: String,
    val toolName: String,
    val connector: String,
    val summary: String,
    val status: ToolTraceStatus,
    val latencyMs: Long = 0L,
    val riskLevel: RiskLevel = RiskLevel.LOW,
    val untrustedDataFlag: Boolean = false,
)

@Immutable
data class PlanStepItem(
    val id: String,
    val index: Int,
    val title: String,
    val toolName: String,
    val argsJson: String,
    val riskLevel: RiskLevel,
    val enabled: Boolean = true,
    val status: ToolTraceStatus = ToolTraceStatus.QUEUED,
    val resultNote: String = "",
)

@Immutable
data class AgentPlanCardData(
    val id: String,
    val goalTitle: String,
    val summary: String,
    val steps: List<PlanStepItem>,
    val isRunning: Boolean = false,
    val isCompleted: Boolean = false,
    val isPaused: Boolean = false,
    val untrustedSourceDetected: Boolean = false,
)

@Immutable
data class DeviceActionCardData(
    val id: String,
    val title: String,
    val subtitle: String,
    val toolName: String,
    val argsJson: String,
    val previewDiff: String,
    val connectorLabel: String,
    val riskLevel: RiskLevel,
    val primaryLabel: String = "Run now",
    val isExecuted: Boolean = false,
    val isDismissed: Boolean = false,
    val resultMessage: String? = null,
)

@Immutable
data class DisambiguationCardData(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val selectedOption: String? = null,
)

@Immutable
data class CapturedNotificationItem(
    val id: String,
    val appName: String,
    val packageName: String,
    val title: String,
    val body: String,
    val timestampLabel: String,
    val priority: String = "Normal",
)

@Immutable
data class ScreenPilotStepCardData(
    val id: String,
    val appName: String,
    val screenSummary: String,
    val proposedAction: String,
    val targetLabel: String,
    val textToType: String? = null,
    val isApproved: Boolean = false,
    val isStopped: Boolean = false,
)

@Immutable
data class RoutineItem(
    val id: String,
    val name: String,
    val prompt: String,
    val scheduleLabel: String,
    val intervalMinutes: Int,
    val enabled: Boolean = true,
    val autonomyRung: AutonomyRung = AutonomyRung.DRAFT_STAGE,
    val lastRunSummary: String = "Not run yet",
)

@Immutable
data class ActionLogUiItem(
    val id: String,
    val toolName: String,
    val connector: String,
    val riskLevel: RiskLevel,
    val status: ToolTraceStatus,
    val inputSummary: String,
    val outputSummary: String,
    val reversible: Boolean,
    val reverted: Boolean,
    val latencyMs: Long,
    val timestampLabel: String,
)
