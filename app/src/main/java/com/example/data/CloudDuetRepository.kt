package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.FsActionLog
import com.example.firebase.FsArtifact
import com.example.firebase.FsChannel
import com.example.firebase.FsConnector
import com.example.firebase.FsMemory
import com.example.firebase.FsMessage
import com.example.firebase.FsRoutine
import com.example.firebase.FsTask
import com.example.firebase.FsUserProfile
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Cloud Firestore repository scoped strictly to the signed-in Google user's UID
 * and bound to the provisioned named database ID (never `(default)`).
 */
class CloudDuetRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private val auth get() = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) {
            "User must be signed in with Google before accessing cloud workspace."
        }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> safeCollectionFlow(
        path: String,
        query: Query,
        clazz: Class<T>,
        uid: String,
    ): Flow<List<T>> = query.snapshots()
        .map { snap -> snap.toObjects(clazz, ServerTimestampBehavior.ESTIMATE) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            if (auth.currentUser?.uid == uid) {
                handleFirestoreError(fsError ?: error, OperationType.LIST, path)
            }
            throw error
        }

    fun observeTasks(): Flow<List<FsTask>> = flow {
        val uid = requireUserId()
        emitAll(safeCollectionFlow("users/$uid/tasks", userDoc(uid).collection("tasks"), FsTask::class.java, uid))
    }

    fun observeMessages(): Flow<List<FsMessage>> = flow {
        val uid = requireUserId()
        emitAll(
            safeCollectionFlow(
                "users/$uid/messages",
                userDoc(uid).collection("messages").orderBy("createdAt", Query.Direction.ASCENDING),
                FsMessage::class.java,
                uid,
            ),
        )
    }

    fun observeMemories(): Flow<List<FsMemory>> = flow {
        val uid = requireUserId()
        emitAll(safeCollectionFlow("users/$uid/memories", userDoc(uid).collection("memories"), FsMemory::class.java, uid))
    }

    fun observeConnectors(): Flow<List<FsConnector>> = flow {
        val uid = requireUserId()
        emitAll(safeCollectionFlow("users/$uid/connectors", userDoc(uid).collection("connectors"), FsConnector::class.java, uid))
    }

    fun observeRoutines(): Flow<List<FsRoutine>> = flow {
        val uid = requireUserId()
        emitAll(safeCollectionFlow("users/$uid/routines", userDoc(uid).collection("routines"), FsRoutine::class.java, uid))
    }

    fun observeActionLogs(): Flow<List<FsActionLog>> = flow {
        val uid = requireUserId()
        emitAll(
            safeCollectionFlow(
                "users/$uid/actionLogs",
                userDoc(uid).collection("actionLogs").orderBy("executedAt", Query.Direction.DESCENDING).limit(100),
                FsActionLog::class.java,
                uid,
            ),
        )
    }

    fun observeChannels(): Flow<List<FsChannel>> = flow {
        val uid = requireUserId()
        emitAll(safeCollectionFlow("users/$uid/channels", userDoc(uid).collection("channels"), FsChannel::class.java, uid))
    }

    fun observeArtifacts(): Flow<List<FsArtifact>> = flow {
        val uid = requireUserId()
        emitAll(safeCollectionFlow("users/$uid/artifacts", userDoc(uid).collection("artifacts"), FsArtifact::class.java, uid))
    }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String?,
        photoUrl: String?,
        darkTheme: Boolean,
    ): Result<FsUserProfile> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val snap = ref.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(FsUserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                Result.success(existing ?: FsUserProfile(id = uid, userId = uid, displayName = displayName.take(120)))
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName.ifBlank { "User" }.take(120),
                    "email" to email?.take(200),
                    "photoUrl" to photoUrl?.take(1000),
                    "darkTheme" to darkTheme,
                    "autonomyDefault" to "DRAFT_STAGE",
                    "onboardingDone" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                ref.set(payload).await()
                Result.success(
                    FsUserProfile(
                        id = uid,
                        userId = uid,
                        displayName = displayName.ifBlank { "User" }.take(120),
                        email = email,
                        photoUrl = photoUrl,
                        darkTheme = darkTheme,
                    ),
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(darkTheme: Boolean? = null, autonomyDefault: String? = null, onboardingDone: Boolean? = null): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            if (darkTheme != null) updates["darkTheme"] = darkTheme
            if (autonomyDefault != null) updates["autonomyDefault"] = autonomyDefault
            if (onboardingDone != null) updates["onboardingDone"] = onboardingDone
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertTask(taskId: String, task: FsTask, isNew: Boolean): Result<Unit> {
        var path = "users/unauthenticated/tasks/$taskId"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(taskId)
            val ref = userDoc(uid).collection("tasks").document(safeId)
            path = ref.path
            if (isNew) {
                val payload = mapOf(
                    "userId" to uid,
                    "title" to task.title.ifBlank { "Untitled task" }.take(160),
                    "detail" to task.detail.take(1200),
                    "status" to task.status,
                    "channelId" to task.channelId.ifBlank { "meeting_prep" }.take(128),
                    "timestampLabel" to (task.timestampLabel ?: "now").take(40),
                    "suggested" to task.suggested,
                    "upNext" to task.upNext,
                    "resolved" to task.resolved,
                    "priorityScore" to task.priorityScore.coerceIn(0L, 10L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                ref.set(payload).await()
            } else {
                val updates = mapOf(
                    "title" to task.title.ifBlank { "Untitled task" }.take(160),
                    "detail" to task.detail.take(1200),
                    "status" to task.status,
                    "channelId" to task.channelId.ifBlank { "meeting_prep" }.take(128),
                    "timestampLabel" to (task.timestampLabel ?: "now").take(40),
                    "suggested" to task.suggested,
                    "upNext" to task.upNext,
                    "resolved" to task.resolved,
                    "priorityScore" to task.priorityScore.coerceIn(0L, 10L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> = safeDelete("tasks", taskId)

    suspend fun saveMessage(messageId: String, msg: FsMessage): Result<Unit> {
        var path = "users/unauthenticated/messages/$messageId"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(messageId)
            val ref = userDoc(uid).collection("messages").document(safeId)
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "channelId" to msg.channelId.ifBlank { "meeting_prep" }.take(128),
                "role" to msg.role,
                "text" to msg.text.take(12000),
                "attachmentLabel" to msg.attachmentLabel?.take(240),
                "cardType" to msg.cardType?.take(60),
                "createdAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveMemory(memoryId: String, memory: FsMemory, isNew: Boolean): Result<Unit> {
        var path = "users/unauthenticated/memories/$memoryId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("memories").document(sanitizeDocId(memoryId))
            path = ref.path
            if (isNew) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "fact" to memory.fact.ifBlank { "Note" }.take(600),
                        "category" to memory.category.ifBlank { "General" }.take(40),
                        "enabled" to memory.enabled,
                        "pinned" to memory.pinned,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "fact" to memory.fact.ifBlank { "Note" }.take(600),
                        "category" to memory.category.ifBlank { "General" }.take(40),
                        "enabled" to memory.enabled,
                        "pinned" to memory.pinned,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMemory(memoryId: String): Result<Unit> = safeDelete("memories", memoryId)

    suspend fun saveConnector(connectorId: String, connector: FsConnector): Result<Unit> {
        var path = "users/unauthenticated/connectors/$connectorId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("connectors").document(sanitizeDocId(connectorId))
            path = ref.path
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "connected" to connector.connected,
                        "autonomyRung" to connector.autonomyRung,
                        "syncedSummary" to connector.syncedSummary.take(120),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "name" to connector.name.ifBlank { "Connector" }.take(80),
                        "description" to connector.description.take(240),
                        "category" to connector.category,
                        "connected" to connector.connected,
                        "autonomyRung" to connector.autonomyRung,
                        "syncedSummary" to connector.syncedSummary.take(120),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveRoutine(routineId: String, routine: FsRoutine, isNew: Boolean): Result<Unit> {
        var path = "users/unauthenticated/routines/$routineId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("routines").document(sanitizeDocId(routineId))
            path = ref.path
            if (isNew) {
                val payload = mapOf(
                    "userId" to uid,
                    "name" to routine.name.ifBlank { "Routine" }.take(100),
                    "prompt" to routine.prompt.ifBlank { "Run morning brief" }.take(2000),
                    "scheduleLabel" to routine.scheduleLabel.take(80),
                    "intervalMinutes" to routine.intervalMinutes.coerceIn(0L, 43200L),
                    "enabled" to routine.enabled,
                    "autonomyRung" to routine.autonomyRung,
                    "lastRunSummary" to routine.lastRunSummary?.take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                ref.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "name" to routine.name.ifBlank { "Routine" }.take(100),
                    "prompt" to routine.prompt.ifBlank { "Run morning brief" }.take(2000),
                    "scheduleLabel" to routine.scheduleLabel.take(80),
                    "intervalMinutes" to routine.intervalMinutes.coerceIn(0L, 43200L),
                    "enabled" to routine.enabled,
                    "autonomyRung" to routine.autonomyRung,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                routine.lastRunSummary?.let { updates["lastRunSummary"] = it.take(300) }
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteRoutine(routineId: String): Result<Unit> = safeDelete("routines", routineId)

    suspend fun logAction(logId: String, entry: FsActionLog): Result<Unit> {
        var path = "users/unauthenticated/actionLogs/$logId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("actionLogs").document(sanitizeDocId(logId))
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "toolName" to entry.toolName.ifBlank { "unknown" }.take(80),
                    "connector" to entry.connector.ifBlank { "Phone" }.take(80),
                    "riskLevel" to entry.riskLevel,
                    "status" to entry.status,
                    "inputSummary" to entry.inputSummary.take(600),
                    "outputSummary" to entry.outputSummary.take(1000),
                    "reversible" to entry.reversible,
                    "reverted" to entry.reverted,
                    "latencyMs" to entry.latencyMs.coerceIn(0L, 120000L),
                    "executedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markActionReverted(logId: String, note: String): Result<Unit> {
        var path = "users/unauthenticated/actionLogs/$logId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("actionLogs").document(sanitizeDocId(logId))
            path = ref.path
            ref.update(
                mapOf(
                    "status" to "REVERTED",
                    "reverted" to true,
                    "outputSummary" to note.take(1000),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveArtifact(artifactId: String, artifact: FsArtifact, isNew: Boolean): Result<Unit> {
        var path = "users/unauthenticated/artifacts/$artifactId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("artifacts").document(sanitizeDocId(artifactId))
            path = ref.path
            if (isNew) {
                val payload = mapOf(
                    "userId" to uid,
                    "title" to artifact.title.ifBlank { "Untitled" }.take(160),
                    "subtitleTime" to (artifact.subtitleTime ?: "Just now").take(80),
                    "section" to artifact.section,
                    "category" to artifact.category,
                    "previewBody" to artifact.previewBody.take(500),
                    "body" to artifact.body.take(30000),
                    "badgeText" to artifact.badgeText?.take(40),
                    "pinned" to artifact.pinned,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                ref.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "title" to artifact.title.ifBlank { "Untitled" }.take(160),
                    "subtitleTime" to (artifact.subtitleTime ?: "Saved").take(80),
                    "section" to artifact.section,
                    "category" to artifact.category,
                    "previewBody" to artifact.previewBody.take(500),
                    "body" to artifact.body.take(30000),
                    "pinned" to artifact.pinned,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                artifact.badgeText?.let { updates["badgeText"] = it.take(40) }
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteArtifact(artifactId: String): Result<Unit> = safeDelete("artifacts", artifactId)

    suspend fun saveChannel(channelId: String, channel: FsChannel): Result<Unit> {
        var path = "users/unauthenticated/channels/$channelId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("channels").document(sanitizeDocId(channelId))
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "name" to channel.name.ifBlank { "Channel" }.take(60),
                    "subtitle" to channel.subtitle.take(140),
                    "iconType" to channel.iconType,
                    "custom" to channel.custom,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteChannel(channelId: String): Result<Unit> = safeDelete("channels", channelId)

    private suspend fun safeDelete(collection: String, docId: String): Result<Unit> {
        var path = "users/unauthenticated/$collection/$docId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection(collection).document(sanitizeDocId(docId))
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "doc_${System.currentTimeMillis()}" }.take(120)
}
