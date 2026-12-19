package com.example.data

import android.content.Context
import com.example.model.ArtifactCategory
import com.example.model.ArtifactDoc
import com.example.model.ArtifactSection
import com.example.model.ChannelIconType
import com.example.model.ChannelItem
import com.example.model.ConnectorItem
import com.example.model.DuetUiState
import com.example.model.MemoryEntry
import com.example.model.SessionComputer
import com.example.model.SheetType
import com.example.model.SkillItem
import com.example.model.TaskItem
import com.example.model.TaskStatus
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight zero-dependency local persistence store using SharedPreferences + JSON.
 * Keeps theme, tasks, documents, channels, memories, skills, connectors, and computers
 * persisted across app restarts.
 */
class DuetRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadInitialState(): DuetUiState {
        val isDark = prefs.getBoolean(KEY_DARK_THEME, true)
        val channels = loadChannels() ?: DuetSampleData.initialChannels
        val darkTasks = loadTasks(KEY_DARK_TASKS) ?: DuetSampleData.initialDarkTasks
        val lightTasks = loadTasks(KEY_LIGHT_TASKS) ?: DuetSampleData.initialLightTasks
        val artifacts = loadArtifacts() ?: DuetSampleData.initialArtifacts
        val memories = loadMemories() ?: DuetSampleData.initialMemories
        val skills = loadSkills() ?: DuetSampleData.initialSkills
        val connectors = loadConnectors() ?: DuetSampleData.initialConnectors
        val computers = loadComputers() ?: DuetSampleData.initialComputers

        val activeBadge = darkTasks.count { !it.isResolved && !it.isSuggested && it.status == TaskStatus.NEEDS_INPUT }
            .coerceAtLeast(1)

        return DuetUiState(
            isDarkTheme = isDark,
            channels = channels,
            chatByChannel = DuetSampleData.initialChatByChannel,
            darkTasks = darkTasks,
            lightTasks = lightTasks,
            artifacts = artifacts,
            proposalRows = DuetSampleData.initialProposalTimeline,
            memories = memories,
            skills = skills,
            connectors = connectors,
            computers = computers,
            voiceTranscript = DuetSampleData.initialVoiceTranscript,
            tasksBadgeCount = activeBadge,
        )
    }

    fun saveTheme(isDark: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, isDark).apply()
    }

    fun saveChannels(channels: List<ChannelItem>) {
        val arr = JSONArray()
        channels.forEach { ch ->
            arr.put(
                JSONObject()
                    .put("id", ch.id)
                    .put("name", ch.name)
                    .put("subtitle", ch.subtitle)
                    .put("icon", ch.iconType.name)
                    .put("custom", ch.isCustom),
            )
        }
        prefs.edit().putString(KEY_CHANNELS, arr.toString()).apply()
    }

    fun saveTasks(isDarkList: Boolean, tasks: List<TaskItem>) {
        val arr = JSONArray()
        tasks.forEach { t ->
            arr.put(
                JSONObject()
                    .put("id", t.id)
                    .put("title", t.title)
                    .put("status", t.status.name)
                    .put("detail", t.detail)
                    .put("timestamp", t.timestamp)
                    .put("channelId", t.channelId)
                    .put("isSuggested", t.isSuggested)
                    .put("isUpNext", t.isUpNext)
                    .put("isSlackSuggested", t.isSlackSuggested)
                    .put("isResolved", t.isResolved)
                    .put("priorityScore", t.priorityScore)
                    .put("hasEmailDetail", t.hasEmailDetail)
                    .put("emailPresetId", t.emailPresetId ?: "")
                    .put("sheetKind", encodeSheetKind(t.sheetType)),
            )
        }
        prefs.edit().putString(if (isDarkList) KEY_DARK_TASKS else KEY_LIGHT_TASKS, arr.toString()).apply()
    }

    fun saveArtifacts(artifacts: List<ArtifactDoc>) {
        val arr = JSONArray()
        artifacts.forEach { doc ->
            val body = when (val st = doc.sheetType) {
                is SheetType.GenericDoc -> st.body
                else -> doc.previewBody
            }
            arr.put(
                JSONObject()
                    .put("id", doc.id)
                    .put("title", doc.title)
                    .put("subtitleTime", doc.subtitleTime)
                    .put("section", doc.section.name)
                    .put("category", doc.category.name)
                    .put("previewBody", doc.previewBody)
                    .put("body", body)
                    .put("badgeText", doc.badgeText ?: "")
                    .put("hasCoralBorder", doc.hasCoralBorder)
                    .put("isPinned", doc.isPinned)
                    .put("sheetKind", encodeSheetKind(doc.sheetType)),
            )
        }
        prefs.edit().putString(KEY_ARTIFACTS, arr.toString()).apply()
    }

    fun saveMemories(memories: List<MemoryEntry>) {
        val arr = JSONArray()
        memories.forEach { m ->
            arr.put(
                JSONObject()
                    .put("id", m.id)
                    .put("fact", m.fact)
                    .put("category", m.category)
                    .put("enabled", m.enabled),
            )
        }
        prefs.edit().putString(KEY_MEMORIES, arr.toString()).apply()
    }

    fun saveSkills(skills: List<SkillItem>) {
        val arr = JSONArray()
        skills.forEach { s ->
            arr.put(
                JSONObject()
                    .put("id", s.id)
                    .put("name", s.name)
                    .put("description", s.description)
                    .put("usageCount", s.usageCount)
                    .put("enabled", s.enabled),
            )
        }
        prefs.edit().putString(KEY_SKILLS, arr.toString()).apply()
    }

    fun saveConnectors(connectors: List<ConnectorItem>) {
        val arr = JSONArray()
        connectors.forEach { c ->
            arr.put(
                JSONObject()
                    .put("id", c.id)
                    .put("name", c.name)
                    .put("description", c.description)
                    .put("syncedSummary", c.syncedSummary)
                    .put("connected", c.connected),
            )
        }
        prefs.edit().putString(KEY_CONNECTORS, arr.toString()).apply()
    }

    fun saveComputers(computers: List<SessionComputer>) {
        val arr = JSONArray()
        computers.forEach { c ->
            arr.put(
                JSONObject()
                    .put("id", c.id)
                    .put("name", c.name)
                    .put("subtitle", c.subtitle)
                    .put("foldersCount", c.foldersCount)
                    .put("isCloud", c.isCloud)
                    .put("isOnline", c.isOnline)
                    .put("isActive", c.isActive),
            )
        }
        prefs.edit().putString(KEY_COMPUTERS, arr.toString()).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    private fun loadChannels(): List<ChannelItem>? {
        val raw = prefs.getString(KEY_CHANNELS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ChannelItem(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    subtitle = o.getString("subtitle"),
                    iconType = runCatching { ChannelIconType.valueOf(o.getString("icon")) }
                        .getOrDefault(ChannelIconType.SPARK),
                    isCustom = o.optBoolean("custom", false),
                )
            }
        }.getOrNull()
    }

    private fun loadTasks(key: String): List<TaskItem>? {
        val raw = prefs.getString(key, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val title = o.getString("title")
                val detail = o.getString("detail")
                val status = runCatching { TaskStatus.valueOf(o.getString("status")) }
                    .getOrDefault(TaskStatus.WORKING)
                TaskItem(
                    id = o.getString("id"),
                    title = title,
                    status = status,
                    detail = detail,
                    timestamp = o.optString("timestamp", "now"),
                    channelId = o.optString("channelId", "everything"),
                    isSuggested = o.optBoolean("isSuggested", false),
                    isUpNext = o.optBoolean("isUpNext", false),
                    isSlackSuggested = o.optBoolean("isSlackSuggested", false),
                    isResolved = o.optBoolean("isResolved", false),
                    priorityScore = o.optInt("priorityScore", 2),
                    hasEmailDetail = o.optBoolean("hasEmailDetail", false),
                    emailPresetId = o.optString("emailPresetId").ifBlank { null },
                    sheetType = decodeSheetKind(
                        kind = o.optString("sheetKind"),
                        id = o.getString("id"),
                        title = title,
                        subtitle = "${status.label} · ${o.optString("timestamp", "now")}",
                        body = detail,
                    ),
                )
            }
        }.getOrNull()
    }

    private fun loadArtifacts(): List<ArtifactDoc>? {
        val raw = prefs.getString(KEY_ARTIFACTS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val id = o.getString("id")
                val title = o.getString("title")
                val subtitle = o.optString("subtitleTime", "Just now")
                val body = o.optString("body", o.optString("previewBody", ""))
                ArtifactDoc(
                    id = id,
                    title = title,
                    subtitleTime = subtitle,
                    section = runCatching { ArtifactSection.valueOf(o.getString("section")) }
                        .getOrDefault(ArtifactSection.CHANGED_TODAY),
                    category = runCatching { ArtifactCategory.valueOf(o.getString("category")) }
                        .getOrDefault(ArtifactCategory.DRAFT),
                    previewBody = o.optString("previewBody", ""),
                    badgeText = o.optString("badgeText").ifBlank { null },
                    hasCoralBorder = o.optBoolean("hasCoralBorder", false),
                    isPinned = o.optBoolean("isPinned", false),
                    sheetType = decodeSheetKind(o.optString("sheetKind"), id, title, subtitle, body)
                        ?: SheetType.GenericDoc(id, title, subtitle, body),
                )
            }
        }.getOrNull()
    }

    private fun loadMemories(): List<MemoryEntry>? {
        val raw = prefs.getString(KEY_MEMORIES, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                MemoryEntry(
                    id = o.getString("id"),
                    fact = o.getString("fact"),
                    category = o.optString("category", "General"),
                    enabled = o.optBoolean("enabled", true),
                )
            }
        }.getOrNull()
    }

    private fun loadSkills(): List<SkillItem>? {
        val raw = prefs.getString(KEY_SKILLS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                SkillItem(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    description = o.getString("description"),
                    usageCount = o.optInt("usageCount", 0),
                    enabled = o.optBoolean("enabled", true),
                )
            }
        }.getOrNull()
    }

    private fun loadConnectors(): List<ConnectorItem>? {
        val raw = prefs.getString(KEY_CONNECTORS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ConnectorItem(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    description = o.getString("description"),
                    syncedSummary = o.optString("syncedSummary", "Connected"),
                    connected = o.optBoolean("connected", true),
                )
            }
        }.getOrNull()
    }

    private fun loadComputers(): List<SessionComputer>? {
        val raw = prefs.getString(KEY_COMPUTERS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                SessionComputer(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    subtitle = o.optString("subtitle", "Online"),
                    foldersCount = o.optInt("foldersCount", 0),
                    isCloud = o.optBoolean("isCloud", false),
                    isOnline = o.optBoolean("isOnline", true),
                    isActive = o.optBoolean("isActive", false),
                )
            }
        }.getOrNull()
    }

    private fun encodeSheetKind(sheetType: SheetType?): String = when (sheetType) {
        SheetType.MorningBrief -> "brief"
        SheetType.CustomerProposal -> "proposal"
        SheetType.RevenueForecast -> "forecast"
        is SheetType.GenericDoc -> "generic"
        else -> ""
    }

    private fun decodeSheetKind(
        kind: String,
        id: String,
        title: String,
        subtitle: String,
        body: String,
    ): SheetType? = when (kind) {
        "brief" -> SheetType.MorningBrief
        "proposal" -> SheetType.CustomerProposal
        "forecast" -> SheetType.RevenueForecast
        "generic" -> SheetType.GenericDoc(id, title, subtitle, body)
        else -> null
    }

    companion object {
        private const val PREFS_NAME = "claude_duet_store"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_CHANNELS = "channels"
        private const val KEY_DARK_TASKS = "dark_tasks"
        private const val KEY_LIGHT_TASKS = "light_tasks"
        private const val KEY_ARTIFACTS = "artifacts"
        private const val KEY_MEMORIES = "memories"
        private const val KEY_SKILLS = "skills"
        private const val KEY_CONNECTORS = "connectors"
        private const val KEY_COMPUTERS = "computers"
    }
}
