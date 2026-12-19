package com.example.agent.connectors

import com.example.agent.os.PhoneToolExecutor
import com.example.agent.os.ToolExecutionResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Real REST & Webhook connector engine backed by OkHttp.
 * Calls user-authorized Google Workspace APIs, Slack webhooks, Notion API, GitHub API,
 * and custom Zapier/Make/n8n HTTP webhooks. Falls back cleanly to native Android Intents
 * when a cloud token is not yet configured.
 */
class ConnectorExecutor(
    private val secretStore: ConnectorSecretStore,
    private val phoneExecutor: PhoneToolExecutor,
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    suspend fun execute(toolName: String, argsJson: String): ToolExecutionResult =
        withContext(Dispatchers.IO) {
            val args = runCatching { JSONObject(argsJson) }.getOrDefault(JSONObject())
            when (toolName) {
                "post_slack_message", "draft_slack_message" ->
                    postSlackWebhook(args.optString("text", args.optString("body", "")))

                "send_webhook" ->
                    sendCustomWebhook(
                        event = args.optString("event", "duet_agent_event"),
                        payload = args.optString("payload", argsJson),
                    )

                "create_notion_draft" ->
                    createNotionPage(
                        title = args.optString("title", "Claude Duet Note"),
                        body = args.optString("body", ""),
                    )

                "create_github_issue" ->
                    createGithubIssue(
                        title = args.optString("title", "Agent follow-up"),
                        body = args.optString("body", ""),
                    )

                "search_emails", "read_email" ->
                    searchGmailOrFallback(args.optString("query", ""))

                "send_email", "draft_email" ->
                    phoneExecutor.composeEmail(
                        to = args.optString("to", ""),
                        subject = args.optString("subject", ""),
                        body = args.optString("body", ""),
                    )

                "list_drive_files", "create_drive_note" ->
                    driveActionOrFallback(
                        toolName = toolName,
                        title = args.optString("title", "Claude Duet Note"),
                        body = args.optString("body", ""),
                    )

                "list_calendar_events" ->
                    listCalendarEventsOrFallback()

                "create_calendar_event", "create_calendar_draft" ->
                    phoneExecutor.insertCalendarEvent(
                        title = args.optString("title", "Meeting"),
                        location = args.optString("location", ""),
                        description = args.optString("description", ""),
                        durationMinutes = args.optInt("durationMinutes", 30),
                    )

                else -> phoneExecutor.execute(toolName, argsJson)
            }
        }

    private fun postSlackWebhook(text: String): ToolExecutionResult {
        val url = secretStore.getEndpoint("con_slack")
        if (url.isBlank()) {
            val shared = phoneExecutor.shareText(text, "Share to Slack")
            return ToolExecutionResult(
                success = shared.success,
                summary = "No Slack Webhook URL set — opened Android Share sheet for Slack.",
                detail = "Configure your Incoming Webhook URL inside Connectors → Slack for 1-tap direct posting.",
            )
        }
        val body = JSONObject().put("text", text).toString().toRequestBody(jsonMedia)
        val req = Request.Builder().url(url).post(body).build()
        return executeHttp(req, "Posted message to Slack webhook")
    }

    private fun sendCustomWebhook(event: String, payload: String): ToolExecutionResult {
        val url = secretStore.getEndpoint("con_webhook")
        if (url.isBlank()) {
            return ToolExecutionResult(
                success = false,
                summary = "No Custom Webhook URL configured yet.",
                detail = "Open Connectors → Custom Webhooks and paste your Zapier, Make, or n8n endpoint URL.",
            )
        }
        val json = JSONObject()
            .put("source", "claude_duet_android")
            .put("event", event)
            .put("payload", payload)
            .put("timestampMs", System.currentTimeMillis())
        val reqBuilder = Request.Builder()
            .url(url)
            .post(json.toString().toRequestBody(jsonMedia))
        val bearer = secretStore.getToken("con_webhook")
        if (bearer.isNotBlank()) reqBuilder.header("Authorization", "Bearer $bearer")
        return executeHttp(reqBuilder.build(), "Triggered webhook event \"$event\"")
    }

    private fun createNotionPage(title: String, body: String): ToolExecutionResult {
        val token = secretStore.getToken("con_notion")
        val dbId = secretStore.getEndpoint("con_notion")
        if (token.isBlank() || dbId.isBlank()) {
            return ToolExecutionResult(
                success = false,
                summary = "Notion token or Database ID not configured.",
                detail = "Open Connectors → Notion to add your Database ID and integration token.",
            )
        }
        val payload = JSONObject()
            .put("parent", JSONObject().put("database_id", dbId))
            .put(
                "properties",
                JSONObject().put(
                    "Name",
                    JSONObject().put(
                        "title",
                        JSONArray().put(JSONObject().put("text", JSONObject().put("content", title.take(120)))),
                    ),
                ),
            )
            .put(
                "children",
                JSONArray().put(
                    JSONObject()
                        .put("object", "block")
                        .put("type", "paragraph")
                        .put(
                            "paragraph",
                            JSONObject().put(
                                "rich_text",
                                JSONArray().put(
                                    JSONObject().put("type", "text").put("text", JSONObject().put("content", body.take(1800))),
                                ),
                            ),
                        ),
                ),
            )
        val req = Request.Builder()
            .url("https://api.notion.com/v1/pages")
            .header("Authorization", "Bearer $token")
            .header("Notion-Version", "2022-06-28")
            .post(payload.toString().toRequestBody(jsonMedia))
            .build()
        return executeHttp(req, "Created Notion page \"$title\"")
    }

    private fun createGithubIssue(title: String, body: String): ToolExecutionResult {
        val token = secretStore.getToken("con_github")
        val repo = secretStore.getEndpoint("con_github").removePrefix("https://github.com/").trim('/')
        if (token.isBlank() || !repo.contains('/')) {
            return ToolExecutionResult(
                success = false,
                summary = "GitHub repo (owner/repo) or token not configured.",
                detail = "Open Connectors → GitHub to enter owner/repo and your personal access token.",
            )
        }
        val payload = JSONObject()
            .put("title", title.take(140))
            .put("body", body.take(4000))
        val req = Request.Builder()
            .url("https://api.github.com/repos/$repo/issues")
            .header("Authorization", "Bearer $token")
            .header("Accept", "application/vnd.github+json")
            .post(payload.toString().toRequestBody(jsonMedia))
            .build()
        return executeHttp(req, "Created GitHub issue in $repo")
    }

    private fun searchGmailOrFallback(query: String): ToolExecutionResult {
        val token = secretStore.getToken("con_gmail")
        if (token.isBlank()) {
            return phoneExecutor.openPopularApp("gmail").let {
                ToolExecutionResult(
                    success = it.success,
                    summary = "Opened Gmail app. Add a Gmail OAuth token in Connectors to read threads inline.",
                )
            }
        }
        val q = java.net.URLEncoder.encode(query.ifBlank { "in:inbox" }, "UTF-8")
        val req = Request.Builder()
            .url("https://gmail.googleapis.com/gmail/v1/users/me/messages?maxResults=5&q=$q")
            .header("Authorization", "Bearer $token")
            .get()
            .build()
        return runCatching {
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val count = runCatching { JSONObject(resp.body?.string().orEmpty()).optJSONArray("messages")?.length() ?: 0 }.getOrDefault(0)
                    ToolExecutionResult(true, "Found $count matching Gmail threads for \"$query\"")
                } else {
                    ToolExecutionResult(false, "Gmail API returned HTTP ${resp.code}. Reconnect token in Connectors.")
                }
            }
        }.getOrElse { e ->
            ToolExecutionResult(false, "Gmail request failed: ${e.localizedMessage ?: "network error"}")
        }
    }

    private fun driveActionOrFallback(toolName: String, title: String, body: String): ToolExecutionResult {
        val token = secretStore.getToken("con_drive")
        if (token.isBlank()) {
            return if (toolName == "create_drive_note") {
                phoneExecutor.shareText("$title\n\n$body", "Save to Google Drive")
            } else {
                phoneExecutor.openPopularApp("drive")
            }
        }
        return if (toolName == "create_drive_note") {
            val meta = JSONObject()
                .put("name", "$title.txt")
                .put("mimeType", "text/plain")
            val req = Request.Builder()
                .url("https://www.googleapis.com/drive/v3/files")
                .header("Authorization", "Bearer $token")
                .post(meta.toString().toRequestBody(jsonMedia))
                .build()
            executeHttp(req, "Created Drive file \"$title.txt\"")
        } else {
            val req = Request.Builder()
                .url("https://www.googleapis.com/drive/v3/files?pageSize=8&fields=files(id,name,mimeType)")
                .header("Authorization", "Bearer $token")
                .get()
                .build()
            runCatching {
                client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val json = JSONObject(resp.body?.string().orEmpty())
                        val files = json.optJSONArray("files") ?: JSONArray()
                        val names = (0 until files.length()).mapNotNull { files.optJSONObject(it)?.optString("name") }
                        ToolExecutionResult(true, "Loaded ${names.size} Drive files", detail = names.joinToString(", "))
                    } else {
                        ToolExecutionResult(false, "Drive API returned HTTP ${resp.code}.")
                    }
                }
            }.getOrElse { e ->
                ToolExecutionResult(false, "Drive request failed: ${e.localizedMessage ?: "network error"}")
            }
        }
    }

    private fun listCalendarEventsOrFallback(): ToolExecutionResult {
        val token = secretStore.getToken("con_cal")
        if (token.isBlank()) {
            return phoneExecutor.openPopularApp("calendar")
        }
        val req = Request.Builder()
            .url("https://www.googleapis.com/calendar/v3/calendars/primary/events?maxResults=5&singleEvents=true&orderBy=startTime")
            .header("Authorization", "Bearer $token")
            .get()
            .build()
        return runCatching {
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val items = JSONObject(resp.body?.string().orEmpty()).optJSONArray("items") ?: JSONArray()
                    val titles = (0 until items.length()).mapNotNull { items.optJSONObject(it)?.optString("summary") }
                    ToolExecutionResult(true, "Fetched ${titles.size} upcoming events", detail = titles.joinToString(" · "))
                } else {
                    ToolExecutionResult(false, "Calendar API returned HTTP ${resp.code}.")
                }
            }
        }.getOrElse { e ->
            ToolExecutionResult(false, "Calendar request failed: ${e.localizedMessage ?: "network error"}")
        }
    }

    private fun executeHttp(request: Request, successMsg: String): ToolExecutionResult {
        return runCatching {
            client.newCall(request).execute().use { resp ->
                if (resp.isSuccessful) {
                    ToolExecutionResult(true, "$successMsg (HTTP ${resp.code})")
                } else {
                    val err = resp.body?.string()?.take(200).orEmpty()
                    ToolExecutionResult(false, "Request failed (HTTP ${resp.code})", detail = err)
                }
            }
        }.getOrElse { e ->
            ToolExecutionResult(false, "Network error: ${e.localizedMessage ?: e.javaClass.simpleName}")
        }
    }
}
