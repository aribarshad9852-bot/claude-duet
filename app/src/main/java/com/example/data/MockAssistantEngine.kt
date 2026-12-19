package com.example.data

import com.example.model.ActionCardData
import com.example.model.ActionCardKind
import com.example.model.ArtifactLinkCardData
import com.example.model.ChatItem
import com.example.model.DraftCardData
import com.example.model.DraftCardKind
import com.example.model.DuetUiState
import com.example.model.SheetType

data class MockResponseBundle(
    val items: List<ChatItem>,
    val addTasks: Boolean = false,
    val createdTaskTitle: String? = null,
    val triggerHappyMood: Boolean = false,
)

/**
 * Rich deterministic local mock intelligence engine.
 * Reads user intent, active channel, enabled memory, and active skills
 * to craft realistic, actionable Claude Duet responses without requiring network calls.
 */
object MockAssistantEngine {

    fun reply(
        prompt: String,
        state: DuetUiState,
    ): MockResponseBundle {
        val now = System.currentTimeMillis()
        val lower = prompt.lowercase()
        val activeMemoryCount = state.memoryEnabledCount
        val channelName = state.channels.find { it.id == state.selectedChannelId }?.name ?: "Workspace"

        return when {
            lower.contains("forecast") || lower.contains("revenue") || lower.contains("chart") || lower.contains("q4") || lower.contains("numbers") -> {
                MockResponseBundle(
                    items = listOf(
                        ChatItem.AssistantMessage(
                            id = "mr_$now",
                            text = "I refreshed your four-quarter revenue model using open pipeline and last year's close rate. Base case lands at \$6.4M — tap below to toggle Downside, Base, or Best case.",
                            quickReplies = listOf("Draft email to Maya", "Add to board memo"),
                        ),
                        ChatItem.ArtifactLink(
                            id = "al_rev_$now",
                            data = ArtifactLinkCardData(
                                id = "rev_card_$now",
                                title = "Revenue forecast",
                                subtitle = "Interactive chart · Q1–Q4 scenarios",
                                badge = "\$6.4M Base",
                                sheetType = SheetType.RevenueForecast,
                            ),
                        ),
                    ),
                    addTasks = lower.contains("deck") || lower.contains("ines"),
                    triggerHappyMood = true,
                )
            }

            lower.contains("slack") || lower.contains("tomas") || lower.contains("launch") || lower.contains("team") -> {
                MockResponseBundle(
                    items = listOf(
                        ChatItem.AssistantMessage(
                            id = "mr_s_$now",
                            text = "Here's a crisp update for #launch based on staging status and today's pricing review.",
                        ),
                        ChatItem.DraftCard(
                            id = "draft_slack_$now",
                            data = DuetSampleData.slackDraftCard(),
                        ),
                        ChatItem.AssistantMessage(
                            id = "mr_note_$now",
                            text = "Nothing goes out until you send it.",
                            quickReplies = listOf("Open morning brief", "Build Q4 forecast"),
                        ),
                    ),
                )
            }

            lower.contains("email") || lower.contains("maya") || lower.contains("harbor") || lower.contains("vendor") || lower.contains("reply") -> {
                val isVendor = lower.contains("vendor") || lower.contains("ines") || lower.contains("renewal")
                MockResponseBundle(
                    items = listOf(
                        ChatItem.AssistantMessage(
                            id = "mr_e_$now",
                            text = if (isVendor) {
                                "Drafted a concise reply to Ines keeping annual pricing with quarterly invoicing."
                            } else {
                                "Drafted with the data room link and your 'Elena' sign-off from Memory ($activeMemoryCount active notes)."
                            },
                        ),
                        ChatItem.DraftCard(
                            id = "draft_email_$now",
                            data = if (isVendor) {
                                DuetSampleData.emailDetailForVendor().emailDraft.copy(id = "de_$now")
                            } else {
                                DuetSampleData.emailDetailForSeriesA().emailDraft.copy(id = "de_$now")
                            },
                        ),
                    ),
                )
            }

            lower.contains("proposal") || lower.contains("rollout") || lower.contains("timeline") || lower.contains("client") -> {
                MockResponseBundle(
                    items = listOf(
                        ChatItem.AssistantMessage(
                            id = "mr_p_$now",
                            text = "I updated the Customer proposal with the phased Pilot + Rollout timeline from your 10 am review notes.",
                            quickReplies = listOf("Open proposal", "Send update in Slack"),
                        ),
                        ChatItem.ActionCard(
                            id = "card_p_$now",
                            data = ActionCardData(
                                id = "act_p_$now",
                                kind = ActionCardKind.UPDATE_PROPOSAL,
                                title = "Review updated proposal",
                                description = "240 seats · phased timeline with January pilot and March global rollout.",
                                startLabel = "Open",
                            ),
                        ),
                    ),
                    triggerHappyMood = true,
                )
            }

            lower.contains("brief") || lower.contains("morning") || lower.contains("meeting") || lower.contains("agenda") || lower.contains("priorit") -> {
                val pending = state.darkTasks.count { !it.isResolved && !it.isSuggested }
                MockResponseBundle(
                    items = listOf(
                        ChatItem.AssistantMessage(
                            id = "mr_b_$now",
                            text = "You have $pending active items in $channelName. Top focus right now is the 10 am pricing review and the reply to Maya at Harbor Ventures.",
                            quickReplies = listOf("Review email to Maya", "Draft Slack update"),
                        ),
                        ChatItem.ActionCard(
                            id = "card_b_$now",
                            data = ActionCardData(
                                id = "act_b_$now",
                                kind = ActionCardKind.MORNING_BRIEF,
                                title = "Open Morning brief",
                                description = "3 emails waiting, offsite decision, and 10 am prep.",
                                startLabel = "Start",
                            ),
                        ),
                    ),
                )
            }

            lower.contains("add task") || lower.contains("remind") || lower.contains("todo") || lower.contains("create task") -> {
                val cleaned = prompt
                    .replace(Regex("(?i)(add task|remind me to|create task|todo)[:\\s]*"), "")
                    .trim()
                    .ifEmpty { "Follow up on action item" }
                MockResponseBundle(
                    items = listOf(
                        ChatItem.AssistantMessage(
                            id = "mr_t_$now",
                            text = "Got it — I added \"$cleaned\" to your Tasks list under $channelName and updated your badge.",
                            quickReplies = listOf("Show my top priorities", "Draft Slack update"),
                        ),
                    ),
                    createdTaskTitle = cleaned,
                    triggerHappyMood = true,
                )
            }

            lower.contains("hire") || lower.contains("hiring") || lower.contains("candidate") || lower.contains("interview") -> {
                MockResponseBundle(
                    items = listOf(
                        ChatItem.AssistantMessage(
                            id = "mr_h_$now",
                            text = "All 3 Staff iOS finalists are booked across Tuesday and Wednesday. Scorecards and system design prompts are ready in your Hiring plan doc.",
                        ),
                        ChatItem.ArtifactLink(
                            id = "al_hire_$now",
                            data = ArtifactLinkCardData(
                                id = "hire_link_$now",
                                title = "Hiring plan",
                                subtitle = "Pinned · 3 finalists booked",
                                badge = "Pinned",
                                sheetType = SheetType.GenericDoc(
                                    docId = "art_hiring_plan",
                                    title = "Hiring plan",
                                    subtitle = "Last week · Pinned",
                                    body = "Q4 Engineering & Product Hiring Plan\n\n• Staff iOS Engineer — 3 finalists booked\n• Founding Designer — Portfolio reviews Thursday\n• Product Ops Lead — Role brief approved\n\nAll interview loops include a 45-minute paired working session and rubric scorecard.",
                                ),
                            ),
                        ),
                    ),
                )
            }

            else -> {
                MockResponseBundle(
                    items = listOf(
                        ChatItem.AssistantMessage(
                            id = "mr_g_$now",
                            text = "Got it — I've noted \"$prompt\" in $channelName (using $activeMemoryCount active memory cues). Want me to spin that into a Slack update, an email draft, or a task?",
                            quickReplies = listOf("Add task: $prompt".take(36), "Draft Slack update", "Open morning brief"),
                        ),
                    ),
                )
            }
        }
    }

    fun voiceReply(userText: String): String {
        val lower = userText.lowercase()
        return when {
            lower.contains("brief") || lower.contains("today") ->
                "Your day is light until 10 am. You have three emails waiting, the offsite decision, and a pre-read ready for pricing review."
            lower.contains("revenue") || lower.contains("forecast") ->
                "Base case is 6.4 million for the year — Q1 starts at 1.2 million and ramps to 2.1 million by Q4. Upside reaches 7.9 million."
            lower.contains("maya") || lower.contains("email") ->
                "Your email to Maya at Harbor Ventures is ready with the 24 megabyte Series A deck attached. Say send whenever you're ready."
            lower.contains("slack") || lower.contains("tomas") ->
                "I drafted a quick note for Tomas in #launch confirming Friday is still green. I can post it after you review."
            else ->
                "Noted. I've captured that in your active session and kept your Tasks list synced."
        }
    }
}
