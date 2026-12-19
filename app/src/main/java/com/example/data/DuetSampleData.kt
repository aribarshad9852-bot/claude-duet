package com.example.data

import com.example.model.ActionCardData
import com.example.model.ActionCardKind
import com.example.model.ArtifactCategory
import com.example.model.ArtifactDoc
import com.example.model.ArtifactSection
import com.example.model.AutonomyRung
import com.example.model.BarDataPoint
import com.example.model.ChannelIconType
import com.example.model.ChannelItem
import com.example.model.ChatItem
import com.example.model.ConnectorCategory
import com.example.model.ConnectorItem
import com.example.model.DocTemplate
import com.example.model.DraftCardData
import com.example.model.DraftCardKind
import com.example.model.ForecastScenario
import com.example.model.MemoryEntry
import com.example.model.ProposalTimelineRow
import com.example.model.RoutineItem
import com.example.model.SessionComputer
import com.example.model.SheetType
import com.example.model.SkillItem
import com.example.model.TaskDetailState
import com.example.model.TaskItem
import com.example.model.TaskStatus
import com.example.model.VoiceTurn

object DuetSampleData {

    val initialChannels = listOf(
        ChannelItem(
            id = "everything",
            name = "Everything",
            subtitle = "All chat context across every channel",
            iconType = ChannelIconType.STACK,
        ),
        ChannelItem(
            id = "meeting_prep",
            name = "Meeting prep",
            subtitle = "Briefs for each meeting",
            iconType = ChannelIconType.CALENDAR,
        ),
        ChannelItem(
            id = "fundraising",
            name = "Series A",
            subtitle = "Deck, data room, and investor notes",
            iconType = ChannelIconType.BRIEFCASE,
        ),
    )

    val initialMeetingPrepChat: List<ChatItem> = listOf(
        ChatItem.Timestamp(id = "ts_830", text = "Today, 8:30 am"),
        ChatItem.AssistantMessage(
            id = "msg_morning",
            text = "Good morning. Your brief is ready, and your 10 am review has prep. This includes a pre-read, notes from the last meeting, and some talking points.",
            quickReplies = listOf("Draft Slack update", "Revenue forecast", "Update proposal"),
        ),
        ChatItem.ActionCard(
            id = "card_10am",
            data = ActionCardData(
                id = "action_10am",
                kind = ActionCardKind.MORNING_BRIEF,
                title = "Start with the 10 am review",
                description = "Open the prep: the pre-read, the latest from Slack, and who is in the room.",
            ),
        ),
    )

    val initialEverythingChat: List<ChatItem> = listOf(
        ChatItem.Timestamp(id = "ts_all", text = "Today, 9:05 am"),
        ChatItem.AssistantMessage(
            id = "msg_all_intro",
            text = "You're viewing Everything — I have context from Gmail, Slack, Calendar, and your pinned docs. What should we tackle first?",
            quickReplies = listOf("Show my top priorities", "Draft email to Maya", "Build Q4 forecast"),
        ),
    )

    val initialFundraisingChat: List<ChatItem> = listOf(
        ChatItem.Timestamp(id = "ts_fund", text = "Today, 7:45 am"),
        ChatItem.AssistantMessage(
            id = "msg_fund_intro",
            text = "Harbor Ventures asked for the Q3 retention slide and updated data room link before Thursday. I've staged the email draft.",
        ),
        ChatItem.ActionCard(
            id = "card_maya_email",
            data = ActionCardData(
                id = "action_maya_email",
                kind = ActionCardKind.OPEN_EMAIL_DRAFT,
                title = "Review email to Maya",
                description = "Includes Series A deck (24 MB) and data room access.",
                startLabel = "Review",
            ),
        ),
    )

    val initialChatByChannel: Map<String, List<ChatItem>> = mapOf(
        "everything" to initialEverythingChat,
        "meeting_prep" to initialMeetingPrepChat,
        "fundraising" to initialFundraisingChat,
    )

    val initialDarkTasks: List<TaskItem> = listOf(
        TaskItem(
            id = "dt_10am",
            title = "Prep the 10 am pricing review",
            status = TaskStatus.READY_FOR_REVIEW,
            detail = "The pre-read and talking points",
            timestamp = "now",
            channelId = "meeting_prep",
            priorityScore = 1,
            sheetType = SheetType.MorningBrief,
            progressArc = 0.0f,
        ),
        TaskItem(
            id = "dt_vendor",
            title = "Reply to the vendor renewal",
            status = TaskStatus.NEEDS_INPUT,
            detail = "Send the reply as drafted?",
            timestamp = "1h",
            channelId = "meeting_prep",
            priorityScore = 1,
            hasEmailDetail = true,
            emailPresetId = "vendor",
            progressArc = 0.65f,
        ),
        TaskItem(
            id = "dt_series_a",
            title = "Send Series A deck to Maya",
            status = TaskStatus.NEEDS_INPUT,
            detail = "Harbor Ventures · 24 MB attached",
            timestamp = "2h",
            channelId = "fundraising",
            priorityScore = 2,
            hasEmailDetail = true,
            emailPresetId = "series_a",
            progressArc = 0.55f,
        ),
        TaskItem(
            id = "dt_launch",
            title = "Draft the launch update",
            status = TaskStatus.SUGGESTED,
            detail = "You told Tomas it would go out today.",
            timestamp = "",
            channelId = "meeting_prep",
            isSuggested = true,
            isSlackSuggested = true,
            priorityScore = 2,
        ),
    )

    val initialLightTasks: List<TaskItem> = listOf(
        TaskItem(
            id = "lt_series_a_deck",
            title = "Series A deck",
            status = TaskStatus.READY_FOR_REVIEW,
            detail = "12 slides, with Q3 numbers",
            timestamp = "now",
            channelId = "fundraising",
            priorityScore = 1,
            sheetType = SheetType.RevenueForecast,
        ),
        TaskItem(
            id = "lt_partner_prep",
            title = "Partner meeting prep",
            status = TaskStatus.READY_FOR_REVIEW,
            detail = "A 2-minute read",
            timestamp = "1h",
            channelId = "meeting_prep",
            priorityScore = 1,
            sheetType = SheetType.MorningBrief,
        ),
        TaskItem(
            id = "lt_chicago",
            title = "Chicago cafe opening",
            status = TaskStatus.NEEDS_INPUT,
            detail = "Approve the \$640 health permit",
            timestamp = "2h",
            channelId = "everything",
            priorityScore = 2,
            sheetType = SheetType.GenericDoc(
                docId = "doc_chicago",
                title = "Chicago cafe opening",
                subtitle = "Needs input · Permit approval",
                body = "The city health department issued final review invoice #CH-8842 for \$640.00.\n\nChecklist:\n• Ventilation & hood certification verified\n• Refrigeration temp logs uploaded\n• Floor drain inspection passed\n\nReply 'approve' to queue payment from operations checking.",
            ),
        ),
        TaskItem(
            id = "lt_series_a_meeting",
            title = "Series A meeting",
            status = TaskStatus.NEEDS_INPUT,
            detail = "Slides 6 and 9 need your review",
            timestamp = "3h",
            channelId = "fundraising",
            priorityScore = 1,
            hasEmailDetail = true,
            emailPresetId = "series_a",
        ),
        TaskItem(
            id = "lt_hiring",
            title = "Hiring",
            status = TaskStatus.WORKING,
            detail = "All 3 finalists are booked",
            timestamp = "5h",
            channelId = "everything",
            priorityScore = 3,
            sheetType = SheetType.GenericDoc(
                docId = "art_hiring_plan",
                title = "Hiring plan",
                subtitle = "Working · 3 finalists booked",
                body = "Final panel interviews are confirmed for Tuesday and Wednesday with Maya, Elena, and Tomas. Scorecards and system design prompts are attached for each reviewer.",
            ),
        ),
        TaskItem(
            id = "lt_q4_board",
            title = "Q4 board memo",
            status = TaskStatus.WORKING,
            detail = "Pulling retention cohorts",
            timestamp = "Tomorrow",
            channelId = "everything",
            isUpNext = true,
            priorityScore = 2,
            sheetType = SheetType.RevenueForecast,
        ),
        TaskItem(
            id = "lt_offsite",
            title = "Decide: move the offsite?",
            status = TaskStatus.NEEDS_INPUT,
            detail = "Two people can't come on the 14th",
            timestamp = "Fri",
            channelId = "meeting_prep",
            isUpNext = true,
            priorityScore = 3,
            sheetType = SheetType.MorningBrief,
        ),
        TaskItem(
            id = "lt_legal_nda",
            title = "Harbor Ventures NDA",
            status = TaskStatus.RESOLVED,
            detail = "Countersigned and filed",
            timestamp = "Yesterday",
            channelId = "fundraising",
            isResolved = true,
            priorityScore = 4,
        ),
    )

    val initialArtifacts: List<ArtifactDoc> = listOf(
        ArtifactDoc(
            id = "art_morning_brief",
            title = "Morning brief",
            subtitleTime = "Just now",
            section = ArtifactSection.CHANGED_TODAY,
            category = ArtifactCategory.BRIEF,
            previewBody = "3 emails, offsite decision, 10 am pricing review prep.",
            badgeText = "Just made",
            hasCoralBorder = true,
            sheetType = SheetType.MorningBrief,
        ),
        ArtifactDoc(
            id = "art_revenue_forecast",
            title = "Revenue forecast",
            subtitleTime = "24m ago",
            section = ArtifactSection.CHANGED_TODAY,
            category = ArtifactCategory.FORECAST,
            previewBody = "\$6.4M annual base projection across Q1–Q4.",
            badgeText = "Live chart",
            hasCoralBorder = false,
            sheetType = SheetType.RevenueForecast,
        ),
        ArtifactDoc(
            id = "art_customer_proposal",
            title = "Customer proposal",
            subtitleTime = "1h ago",
            section = ArtifactSection.CHANGED_TODAY,
            category = ArtifactCategory.PROPOSAL,
            previewBody = "240 seats · phased pilot & global rollout timeline.",
            sheetType = SheetType.CustomerProposal,
        ),
        ArtifactDoc(
            id = "art_hiring_plan",
            title = "Hiring plan",
            subtitleTime = "Last week",
            section = ArtifactSection.PINNED,
            category = ArtifactCategory.DRAFT,
            previewBody = "Staff iOS, Founding Designer, Product Ops Lead scorecards.",
            isPinned = true,
            sheetType = SheetType.GenericDoc(
                docId = "art_hiring_plan",
                title = "Hiring plan",
                subtitle = "Last week · Pinned",
                body = "Q4 Engineering & Product Hiring Plan\n\n• Staff iOS Engineer — 3 finalists booked\n• Founding Designer — Portfolio reviews Thursday\n• Product Ops Lead — Role brief approved\n\nAll interview loops include a 45-minute paired working session and rubric scorecard.",
            ),
        ),
    )

    val initialComputers: List<SessionComputer> = listOf(
        SessionComputer(
            id = "comp_macbook",
            name = "MacBook Pro",
            subtitle = "On · 3 folders",
            foldersCount = 3,
            isCloud = false,
            isOnline = true,
            isActive = true,
        ),
        SessionComputer(
            id = "comp_cloud",
            name = "Claude's own computer",
            subtitle = "Always on",
            foldersCount = 0,
            isCloud = true,
            isOnline = true,
            isActive = false,
        ),
    )

    val initialMemories: List<MemoryEntry> = listOf(
        MemoryEntry("mem_1", "Prefers concise, direct bullet points in morning briefs.", "Style", true),
        MemoryEntry("mem_2", "Signs investor emails as 'Elena' with data room link included.", "Email", true),
        MemoryEntry("mem_3", "Pricing review meetings run every Thursday at 10:00 AM.", "Calendar", true),
        MemoryEntry("mem_4", "Targets annual contracts billed quarterly above 200 seats.", "Sales", true),
    )

    val initialSkills: List<SkillItem> = listOf(
        SkillItem("sk_prep", "Meeting prep", "Builds pre-reads from Calendar, Slack threads, and past notes.", 28, true),
        SkillItem("sk_email", "Tone-matched drafts", "Drafts replies matching your sign-off and brevity preferences.", 46, true),
        SkillItem("sk_forecast", "Scenario modeling", "Projects conservative, base, and upside quarterly revenue.", 14, true),
        SkillItem("sk_proposal", "Phased rollout writer", "Turns meeting transcripts into structured Pilot + Rollout tables.", 19, true),
        SkillItem("sk_slack", "Launch pulse", "Summarizes staging, pricing, and blockers for #launch.", 33, true),
        SkillItem("sk_hiring", "Interview scorecards", "Generates paired working session rubrics and debrief templates.", 7, false),
    )

    val initialConnectors: List<ConnectorItem> = listOf(
        ConnectorItem(
            id = "con_gmail",
            name = "Gmail",
            description = "Search inbox & draft emails (confirms sends)",
            syncedSummary = "Composer ready · add token for inline search",
            connected = true,
            category = ConnectorCategory.GOOGLE,
            autonomyRung = AutonomyRung.DRAFT_STAGE,
        ),
        ConnectorItem(
            id = "con_drive",
            name = "Google Drive",
            description = "List files, save notes, share via Android",
            syncedSummary = "Share sheet ready · optional API token",
            connected = true,
            category = ConnectorCategory.GOOGLE,
            autonomyRung = AutonomyRung.DRAFT_STAGE,
        ),
        ConnectorItem(
            id = "con_cal",
            name = "Google Calendar",
            description = "View schedule & stage new events",
            syncedSummary = "Calendar intent ready · optional API token",
            connected = true,
            category = ConnectorCategory.GOOGLE,
            autonomyRung = AutonomyRung.DRAFT_STAGE,
        ),
        ConnectorItem(
            id = "con_tasks",
            name = "Google Tasks",
            description = "Capture follow-ups & cloud-synced todos",
            syncedSummary = "Synced with Claude Duet cloud",
            connected = true,
            category = ConnectorCategory.GOOGLE,
            autonomyRung = AutonomyRung.AUTO_LOW_RISK,
        ),
        ConnectorItem(
            id = "con_phone",
            name = "Android Phone Control",
            description = "Alarms, timers, flashlight, volume, Maps, calls, SMS, app launcher",
            syncedSummary = "Active on this device",
            connected = true,
            category = ConnectorCategory.PHONE,
            autonomyRung = AutonomyRung.DRAFT_STAGE,
        ),
        ConnectorItem(
            id = "con_notifications",
            name = "Notification Reader",
            description = "Opt-in digest & quick-reply for incoming alerts",
            syncedSummary = "Toggle Notification Access in Settings",
            connected = false,
            category = ConnectorCategory.OS_OPT_IN,
            autonomyRung = AutonomyRung.READ_ONLY,
        ),
        ConnectorItem(
            id = "con_screen_pilot",
            name = "Screen Pilot (Accessibility)",
            description = "Opt-in active screen reading & approved taps with instant Stop",
            syncedSummary = "Off by default · enable in Accessibility",
            connected = false,
            category = ConnectorCategory.OS_OPT_IN,
            autonomyRung = AutonomyRung.CONFIRM_ALL,
        ),
        ConnectorItem(
            id = "con_slack",
            name = "Slack",
            description = "Post status updates via Incoming Webhook URL",
            syncedSummary = "Share fallback active · add webhook URL",
            connected = true,
            category = ConnectorCategory.WORK,
            autonomyRung = AutonomyRung.DRAFT_STAGE,
        ),
        ConnectorItem(
            id = "con_notion",
            name = "Notion",
            description = "Create pages in your Notion database via API",
            syncedSummary = "Add Database ID & token to connect",
            connected = false,
            category = ConnectorCategory.WORK,
            autonomyRung = AutonomyRung.DRAFT_STAGE,
        ),
        ConnectorItem(
            id = "con_github",
            name = "GitHub",
            description = "Create issues & track tasks in owner/repo",
            syncedSummary = "Add repo & token to connect",
            connected = false,
            category = ConnectorCategory.WORK,
            autonomyRung = AutonomyRung.CONFIRM_ALL,
        ),
        ConnectorItem(
            id = "con_webhook",
            name = "Custom Webhooks",
            description = "Trigger Zapier, Make, or n8n HTTP automations",
            syncedSummary = "Add endpoint URL to enable",
            connected = false,
            category = ConnectorCategory.WEBHOOK,
            autonomyRung = AutonomyRung.CONFIRM_ALL,
        ),
    )

    val initialRoutines: List<RoutineItem> = listOf(
        RoutineItem(
            id = "rt_morning_brief",
            name = "Morning brief",
            prompt = "Summarize my priorities, device status, and any unread notifications, then suggest my top 3 actions for today.",
            scheduleLabel = "Daily · 8 AM",
            intervalMinutes = 1440,
            enabled = true,
            autonomyRung = AutonomyRung.DRAFT_STAGE,
            lastRunSummary = "Ready to run",
        ),
        RoutineItem(
            id = "rt_inbox_triage",
            name = "Inbox triage",
            prompt = "Review incoming notifications and urgent follow-ups. Draft replies for important messages without sending them.",
            scheduleLabel = "Every 4 hrs",
            intervalMinutes = 240,
            enabled = false,
            autonomyRung = AutonomyRung.DRAFT_STAGE,
            lastRunSummary = "Not run yet",
        ),
        RoutineItem(
            id = "rt_evening_wrap",
            name = "Evening wrap",
            prompt = "Recap completed tasks today, list open blockers, and stage a concise checklist for tomorrow morning.",
            scheduleLabel = "On demand",
            intervalMinutes = 0,
            enabled = true,
            autonomyRung = AutonomyRung.READ_ONLY,
            lastRunSummary = "Not run yet",
        ),
    )

    val docTemplates: List<DocTemplate> = listOf(
        DocTemplate(
            id = "tpl_blank",
            title = "Blank note",
            description = "Start with an open page and draft live.",
            category = ArtifactCategory.DRAFT,
            starterBody = "Notes\n\n• ",
        ),
        DocTemplate(
            id = "tpl_brief",
            title = "Meeting brief",
            description = "Pre-read, attendees, open decisions, talking points.",
            category = ArtifactCategory.BRIEF,
            starterBody = "Meeting Brief\n\nAttendees\n• \n\nKey Decisions\n• \n\nTalking Points\n1. \n2. ",
        ),
        DocTemplate(
            id = "tpl_proposal",
            title = "Project proposal",
            description = "Scope, phased timeline, pricing, and next steps.",
            category = ArtifactCategory.PROPOSAL,
            starterBody = "Scope\nOutline core deliverables and target team size.\n\nTimeline\n• Phase 1 (Pilot): \n• Phase 2 (Rollout): \n\nNext Steps\n• Legal review",
        ),
        DocTemplate(
            id = "tpl_update",
            title = "Weekly update",
            description = "Wins, metrics, blockers, and asks for next week.",
            category = ArtifactCategory.DRAFT,
            starterBody = "Weekly Update\n\nHighlights\n• \n\nMetrics\n• \n\nBlockers & Risks\n• \n\nFocus Next Week\n• ",
        ),
    )

    fun barsForScenario(scenario: ForecastScenario): List<BarDataPoint> = when (scenario) {
        ForecastScenario.CONSERVATIVE -> listOf(
            BarDataPoint("Q1", "\$1.0M", "Core renewals only · 84% retention", 0.44f),
            BarDataPoint("Q2", "\$1.1M", "Delayed enterprise closes", 0.49f),
            BarDataPoint("Q3", "\$1.4M", "Moderate mid-market ramp", 0.62f),
            BarDataPoint("Q4", "\$1.6M", "Conservative expansion rate", 0.71f),
        )
        ForecastScenario.BASE -> listOf(
            BarDataPoint("Q1", "\$1.2M", "Open pipeline at 31% close rate", 0.53f),
            BarDataPoint("Q2", "\$1.4M", "Self-serve + 240-seat pilot", 0.62f),
            BarDataPoint("Q3", "\$1.7M", "All regions phased rollout live", 0.75f),
            BarDataPoint("Q4", "\$2.1M", "Annual renewal expansion wave", 0.93f),
        )
        ForecastScenario.UPSIDE -> listOf(
            BarDataPoint("Q1", "\$1.3M", "Fast-tracked Q1 commits", 0.58f),
            BarDataPoint("Q2", "\$1.8M", "Harbor enterprise expansion", 0.76f),
            BarDataPoint("Q3", "\$2.2M", "Partner channel acceleration", 0.89f),
            BarDataPoint("Q4", "\$2.6M", "Multi-year pricing uplift", 1.0f),
        )
    }

    val initialProposalTimeline = listOf(
        ProposalTimelineRow(id = "row_1", phase = "1. Pilot", scope = "Two teams", whenLabel = "January"),
        ProposalTimelineRow(id = "row_2", phase = "2. Rollout", scope = "All regions", whenLabel = "March"),
    )

    val initialVoiceTranscript = listOf(
        VoiceTurn("vt_1", isUser = false, text = "Hey Elena — I have your morning brief and 10 am review ready. What would you like to do?"),
    )

    fun emailDetailForSeriesA(): TaskDetailState = TaskDetailState(
        taskId = "lt_series_a_meeting",
        title = "Series A meeting",
        status = TaskStatus.NEEDS_INPUT,
        userPrompt = "Send the deck to Maya at Harbor.",
        assistantReply = "Drafted with the data room link. Send from you?",
        emailDraft = DraftCardData(
            id = "email_maya",
            kind = DraftCardKind.EMAIL_DRAFT,
            headerTitle = "Email",
            toLine = "To: Maya, Harbor Ventures",
            subjectLine = "Subject: Deck and data room",
            body = "Hi Maya,\n\nHere is our deck for Thursday, with the link to the data room.\n\nElena",
            attachmentName = "Series A deck",
            attachmentSize = "24 MB",
            primaryLabel = "Send",
            secondaryLabel = "Not now",
        ),
    )

    fun emailDetailForVendor(): TaskDetailState = TaskDetailState(
        taskId = "dt_vendor",
        title = "Reply to the vendor renewal",
        status = TaskStatus.NEEDS_INPUT,
        userPrompt = "Draft a reply asking for quarterly billing.",
        assistantReply = "Drafted the renewal reply referencing last year's discount. Send from you?",
        emailDraft = DraftCardData(
            id = "email_vendor",
            kind = DraftCardKind.EMAIL_DRAFT,
            headerTitle = "Email",
            toLine = "To: Ines, Legal & Vendor Ops",
            subjectLine = "Subject: Annual renewal — quarterly terms",
            body = "Hi Ines,\n\nThanks for sending over the renewal. We're happy to lock in the 240-seat tier if we can keep annual pricing invoiced quarterly.\n\nBest,\nElena",
            attachmentName = "Renewal terms",
            attachmentSize = "1.4 MB",
            primaryLabel = "Send",
            secondaryLabel = "Not now",
        ),
    )

    fun slackDraftCard(): DraftCardData = DraftCardData(
        id = "slack_tomas_${System.currentTimeMillis()}",
        kind = DraftCardKind.SLACK_MESSAGE,
        headerTitle = "Message",
        toLine = "To: Tomas in #launch",
        body = "The launch is on track for Friday. Staging is green, and the pricing page is ready for review.",
        primaryLabel = "Send",
        secondaryLabel = "Edit",
    )

    val threeRequestedTasks: List<TaskItem> = listOf(
        TaskItem(
            id = "dt_rev_forecast",
            title = "Draft the revenue forecast",
            status = TaskStatus.READY_FOR_REVIEW,
            detail = "Four quarters · \$6.4M base case",
            timestamp = "now",
            channelId = "meeting_prep",
            priorityScore = 1,
            sheetType = SheetType.RevenueForecast,
            progressArc = 0.0f,
        ),
        TaskItem(
            id = "dt_client_deck",
            title = "Build the client deck",
            status = TaskStatus.WORKING,
            detail = "Eight slides for the client review",
            timestamp = "now",
            channelId = "meeting_prep",
            priorityScore = 2,
            sheetType = SheetType.CustomerProposal,
            progressArc = 0.4f,
        ),
        TaskItem(
            id = "dt_ines_time",
            title = "Schedule time with Ines",
            status = TaskStatus.NEEDS_INPUT,
            detail = "What time works tomorrow?",
            timestamp = "now",
            channelId = "meeting_prep",
            priorityScore = 2,
            hasEmailDetail = true,
            emailPresetId = "vendor",
            progressArc = 0.65f,
        ),
    )
}
