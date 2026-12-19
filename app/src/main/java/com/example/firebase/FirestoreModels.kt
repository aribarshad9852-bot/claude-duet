package com.example.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FsUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val darkTheme: Boolean = true,
    val autonomyDefault: String = "DRAFT_STAGE",
    val onboardingDone: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsChannel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val subtitle: String = "",
    val iconType: String = "SPARK",
    val custom: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val detail: String = "",
    val status: String = "WORKING",
    val channelId: String = "meeting_prep",
    val timestampLabel: String? = "now",
    val suggested: Boolean = false,
    val upNext: Boolean = false,
    val resolved: Boolean = false,
    val priorityScore: Long = 2L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val channelId: String = "meeting_prep",
    val role: String = "ASSISTANT",
    val text: String = "",
    val attachmentLabel: String? = null,
    val cardType: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsArtifact(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subtitleTime: String? = "Just now",
    val section: String = "CHANGED_TODAY",
    val category: String = "DRAFT",
    val previewBody: String = "",
    val body: String = "",
    val badgeText: String? = null,
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsMemory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fact: String = "",
    val category: String = "General",
    val enabled: Boolean = true,
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsConnector(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "GOOGLE",
    val connected: Boolean = false,
    val autonomyRung: String = "DRAFT_STAGE",
    val syncedSummary: String = "Not connected",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsRoutine(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val prompt: String = "",
    val scheduleLabel: String = "On demand",
    val intervalMinutes: Long = 0L,
    val enabled: Boolean = true,
    val autonomyRung: String = "DRAFT_STAGE",
    val lastRunSummary: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsActionLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val toolName: String = "",
    val connector: String = "",
    val riskLevel: String = "LOW",
    val status: String = "DONE",
    val inputSummary: String = "",
    val outputSummary: String = "",
    val reversible: Boolean = false,
    val reverted: Boolean = false,
    val latencyMs: Long = 0L,
    @ServerTimestamp val executedAt: Timestamp? = null,
)
