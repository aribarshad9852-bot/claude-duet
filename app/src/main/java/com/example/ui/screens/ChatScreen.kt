package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActionCardData
import com.example.model.ArtifactLinkCardData
import com.example.model.CapturedNotificationItem
import com.example.model.ChatItem
import com.example.model.DeviceActionCardData
import com.example.model.DraftCardData
import com.example.model.DraftCardKind
import com.example.model.DuetUiState
import com.example.model.ScreenPilotStepCardData
import com.example.model.SheetType
import com.example.ui.components.AgentErrorCard
import com.example.ui.components.AgentPlanRoadmapCard
import com.example.ui.components.AvatarInitialsButton
import com.example.ui.components.DeviceActionApprovalCard
import com.example.ui.components.DisambiguationPickerCard
import com.example.ui.components.DuetComposerPill
import com.example.ui.components.HamburgerIcon
import com.example.ui.components.HeaderCircleButton
import com.example.ui.components.HugeIcons
import com.example.ui.components.MascotOrb
import com.example.ui.components.NotificationDigestCard
import com.example.ui.components.PendingAttachmentChip
import com.example.ui.components.ScreenPilotApprovalCard
import com.example.ui.components.SlackGlyph
import com.example.ui.components.ToolActivityLedgerCard
import com.example.ui.theme.DuetTheme

@Composable
fun ChatScreen(
    uiState: DuetUiState,
    onOpenDrawer: () -> Unit,
    onToggleAccountMenu: () -> Unit,
    onMascotClick: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSaveToMemory: (String) -> Unit,
    onActionHide: (String) -> Unit,
    onActionStart: (ActionCardData) -> Unit,
    onDraftSend: (String, String) -> Unit,
    onDraftDismiss: (String) -> Unit,
    onOpenArtifactSheet: (SheetType) -> Unit,
    onCopyToast: (String) -> Unit,
    onOpenVoice: () -> Unit,
    onOpenQuickActions: () -> Unit,
    onRemoveAttachment: () -> Unit,
    onStopAgent: () -> Unit = {},
    onTogglePlanStep: (String, String) -> Unit = { _, _ -> },
    onRunPlan: (String) -> Unit = {},
    onPausePlan: (String) -> Unit = {},
    onExecuteDeviceAction: (DeviceActionCardData) -> Unit = {},
    onDismissDeviceAction: (String) -> Unit = {},
    onSelectDisambiguation: (String, String) -> Unit = { _, _ -> },
    onApproveScreenPilot: (ScreenPilotStepCardData) -> Unit = {},
    onStopScreenPilot: () -> Unit = {},
    onDraftNotificationReply: (CapturedNotificationItem) -> Unit = {},
    onCreateNotificationTask: (CapturedNotificationItem) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val activeItems = uiState.activeChatItems
    val channelName = uiState.channels.find { it.id == uiState.selectedChannelId }?.name

    LaunchedEffect(uiState.selectedChannelId, activeItems.size) {
        if (activeItems.isNotEmpty()) {
            listState.animateScrollToItem(activeItems.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
    ) {
        // Top Header: Hamburger | MascotOrb (+ subtle channel badge if non-default) | MR
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
        ) {
            HeaderCircleButton(
                onClick = onOpenDrawer,
                contentDescription = "Open menu",
                testTag = "chat_menu_button",
                modifier = Modifier.align(Alignment.TopStart),
            ) {
                HamburgerIcon(color = colors.textPrimary)
            }

            Column(
                modifier = Modifier.align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MascotOrb(
                    mood = uiState.mascotMood,
                    size = 64.dp,
                    onClick = onMascotClick,
                )
                if (channelName != null && uiState.selectedChannelId != "meeting_prep") {
                    Text(
                        text = channelName,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }

            AvatarInitialsButton(
                initials = uiState.userDisplayName
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.take(1).uppercase() }
                    .ifBlank { "U" },
                onClick = onToggleAccountMenu,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }

        AnimatedVisibility(visible = uiState.isAgentRunning) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.accentTint)
                    .border(1.dp, colors.accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = colors.accent,
                    )
                    Text(
                        text = "Agent working…",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accentTintText,
                    )
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.primaryButtonBg)
                        .clickable(role = Role.Button, onClick = onStopAgent)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                        .testTag("agent_kill_switch_button"),
                ) {
                    Text(
                        text = "Stop",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryButtonText,
                    )
                }
            }
        }

        // Conversation Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(
                items = activeItems,
                key = { it.id },
            ) { item ->
                when (item) {
                    is ChatItem.Timestamp -> {
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 2.dp),
                        )
                    }

                    is ChatItem.AssistantMessage -> {
                        AssistantBubbleWithActions(
                            text = item.text,
                            quickReplies = item.quickReplies,
                            onCopy = { onCopyToast("Copied reply") },
                            onSaveMemory = { onSaveToMemory(item.text) },
                            onQuickReply = onSendMessage,
                        )
                    }

                    is ChatItem.UserMessage -> {
                        UserBubble(text = item.text, attachment = item.attachmentLabel)
                    }

                    is ChatItem.TypingIndicator -> {
                        TypingDotsBubble(statusText = item.statusText)
                    }

                    is ChatItem.AgentPlanCard -> {
                        AgentPlanRoadmapCard(
                            data = item.data,
                            onToggleStep = onTogglePlanStep,
                            onRunPlan = onRunPlan,
                            onStopPlan = onPausePlan,
                        )
                    }

                    is ChatItem.ToolLedgerCard -> {
                        ToolActivityLedgerCard(
                            traces = item.traces,
                            modelUsed = item.modelUsed,
                        )
                    }

                    is ChatItem.DeviceActionCard -> {
                        DeviceActionApprovalCard(
                            data = item.data,
                            onRun = onExecuteDeviceAction,
                            onDismiss = onDismissDeviceAction,
                        )
                    }

                    is ChatItem.DisambiguationCard -> {
                        DisambiguationPickerCard(
                            data = item.data,
                            onSelect = onSelectDisambiguation,
                        )
                    }

                    is ChatItem.ScreenPilotCard -> {
                        ScreenPilotApprovalCard(
                            data = item.data,
                            onApprove = onApproveScreenPilot,
                            onStopAll = onStopScreenPilot,
                        )
                    }

                    is ChatItem.NotificationDigestCard -> {
                        NotificationDigestCard(
                            items = item.items,
                            onDraftReply = onDraftNotificationReply,
                            onCreateTask = onCreateNotificationTask,
                        )
                    }

                    is ChatItem.ErrorCard -> {
                        AgentErrorCard(
                            message = item.message,
                            onRetry = { onSendMessage(item.retryPrompt) },
                        )
                    }

                    is ChatItem.ActionCard -> {
                        AnimatedVisibility(
                            visible = !item.data.isHidden,
                            enter = fadeIn(tween(240)) + slideInVertically { it / 4 },
                            exit = fadeOut(tween(180)) + shrinkVertically(),
                        ) {
                            ActionPromptCard(
                                data = item.data,
                                onHide = { onActionHide(item.data.id) },
                                onStart = { onActionStart(item.data) },
                            )
                        }
                    }

                    is ChatItem.DraftCard -> {
                        AnimatedVisibility(
                            visible = !item.data.isDismissed,
                            enter = fadeIn(tween(260)) + slideInVertically { it / 3 },
                            exit = fadeOut(tween(180)) + shrinkVertically(),
                        ) {
                            InlineDraftCard(
                                data = item.data,
                                onSend = { updatedBody -> onDraftSend(item.data.id, updatedBody) },
                                onDismiss = { onDraftDismiss(item.data.id) },
                                onCopy = { onCopyToast("Draft copied to clipboard") },
                            )
                        }
                    }

                    is ChatItem.ArtifactLink -> {
                        ArtifactLinkCard(
                            data = item.data,
                            onClick = { onOpenArtifactSheet(item.data.sheetType) },
                        )
                    }
                }
            }
            item(key = "bottom_pad") { Spacer(modifier = Modifier.height(6.dp)) }
        }

        // Bottom composer stack
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 86.dp),
        ) {
            AnimatedVisibility(visible = uiState.pendingAttachment != null) {
                if (uiState.pendingAttachment != null) {
                    PendingAttachmentChip(
                        label = uiState.pendingAttachment,
                        onRemove = onRemoveAttachment,
                        modifier = Modifier.padding(start = 6.dp, bottom = 6.dp),
                    )
                }
            }

            Text(
                text = "Claude Duet is AI and can make mistakes.",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = colors.textTertiary,
                modifier = Modifier.padding(start = 10.dp, bottom = 6.dp),
            )
            DuetComposerPill(
                text = messageText,
                onTextChange = { messageText = it },
                placeholder = if (channelName != null && uiState.selectedChannelId != "meeting_prep") "Message #$channelName" else "Message",
                onSend = {
                    val sent = messageText.trim()
                    if (sent.isNotEmpty()) {
                        messageText = ""
                        onSendMessage(sent)
                    }
                },
                onPlusClick = onOpenQuickActions,
                onTalkClick = onOpenVoice,
                compactCircleTalk = !colors.isDark,
            )
        }
    }
}

@Composable
private fun AssistantBubbleWithActions(
    text: String,
    quickReplies: List<String>,
    onCopy: () -> Unit,
    onSaveMemory: () -> Unit,
    onQuickReply: (String) -> Unit,
) {
    val colors = DuetTheme.colors
    val clipboard = LocalClipboardManager.current
    var showActions by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .clip(RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp))
                .background(colors.assistantBubble)
                .clickable { showActions = !showActions }
                .padding(horizontal = 16.dp, vertical = 13.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.5.sp),
                color = colors.textPrimary,
            )
        }

        AnimatedVisibility(visible = showActions) {
            Row(
                modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString(text))
                            onCopy()
                            showActions = false
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(HugeIcons.Copy01, null, tint = colors.textSecondary, modifier = Modifier.size(13.dp))
                    Text("Copy", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                        .clickable {
                            onSaveMemory()
                            showActions = false
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(HugeIcons.BookmarkAdd01, null, tint = colors.accent, modifier = Modifier.size(13.dp))
                    Text("Remember", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                }
            }
        }

        if (quickReplies.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickReplies.forEach { suggestion ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                            .clickable { onQuickReply(suggestion) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = suggestion,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                            color = colors.textPrimary.copy(alpha = 0.88f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UserBubble(text: String, attachment: String?) {
    val colors = DuetTheme.colors
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
        if (attachment != null) {
            Row(
                modifier = Modifier
                    .padding(bottom = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(HugeIcons.Attachment01, null, tint = colors.accent, modifier = Modifier.size(12.dp))
                Text(attachment, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
            }
        }
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .clip(RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp))
                .background(colors.userBubble)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 21.5.sp),
                color = colors.userBubbleText,
            )
        }
    }
}

@Composable
private fun TypingDotsBubble(statusText: String = "Thinking…") {
    val colors = DuetTheme.colors
    val infinite = rememberInfiniteTransition(label = "typing")
    val progress by infinite.animateFloat(0f, 3f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart), label = "typing_prog")
    Row(
        modifier = Modifier
            .widthIn(max = 310.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.assistantBubble)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(3) { index ->
                val active = (progress - index).let { d -> d >= 0f && d <= 1.2f }
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .alpha(if (active) 1f else 0.35f)
                        .clip(CircleShape)
                        .background(colors.accent),
                )
            }
        }
        Text(
            text = statusText,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            maxLines = 2,
        )
    }
}

@Composable
private fun ArtifactLinkCard(
    data: ArtifactLinkCardData,
    onClick: () -> Unit,
) {
    val colors = DuetTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.accent.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.accentTint),
            contentAlignment = Alignment.Center,
        ) {
            Icon(HugeIcons.Analytics01, null, tint = colors.accent, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(data.title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp), color = colors.textPrimary)
            Text(data.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(colors.secondaryButtonBg)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text(data.badge, style = MaterialTheme.typography.labelSmall, color = colors.accentTintText)
        }
        Spacer(modifier = Modifier.width(4.dp))
        Icon(HugeIcons.ArrowRight01, null, tint = colors.textTertiary, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun ActionPromptCard(
    data: ActionCardData,
    onHide: () -> Unit,
    onStart: () -> Unit,
) {
    val colors = DuetTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (!colors.isDark) {
                    Modifier.shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = Color.Black.copy(alpha = 0.05f))
                } else {
                    Modifier
                },
            )
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.border.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
            .padding(16.dp)
            .testTag("action_card_${data.id}"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(HugeIcons.Bulb, null, tint = colors.textPrimary, modifier = Modifier.size(19.dp))
            Text(data.title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp), color = colors.textPrimary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = data.description,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp, lineHeight = 20.5.sp),
            color = colors.textPrimary.copy(alpha = 0.86f),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.secondaryButtonBg)
                    .border(if (colors.isDark) 0.dp else 1.dp, if (colors.isDark) Color.Transparent else colors.border, RoundedCornerShape(24.dp))
                    .clickable(role = Role.Button, onClick = onHide)
                    .testTag("action_hide_${data.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Text(data.hideLabel, style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.5.sp), color = colors.textPrimary)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.primaryButtonBg)
                    .clickable(enabled = !data.isLoading, role = Role.Button, onClick = onStart)
                    .testTag("action_start_${data.id}"),
                contentAlignment = Alignment.Center,
            ) {
                if (data.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = colors.primaryButtonText)
                } else {
                    Text(
                        text = if (data.isCompleted) "Open" else data.startLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.5.sp),
                        color = colors.primaryButtonText,
                    )
                }
            }
        }
    }
}

@Composable
private fun InlineDraftCard(
    data: DraftCardData,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
) {
    val colors = DuetTheme.colors
    val clipboard = LocalClipboardManager.current
    var isEditing by remember { mutableStateOf(false) }
    var editableBody by remember(data.body) { mutableStateOf(data.body) }
    val isEmail = data.kind == DraftCardKind.EMAIL_DRAFT

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (!colors.isDark) {
                    Modifier.shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = Color.Black.copy(alpha = 0.05f))
                } else {
                    Modifier
                },
            )
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.border.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
            .padding(16.dp)
            .testTag(if (isEmail) "inline_email_card" else "slack_draft_card"),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.secondaryButtonBg),
                contentAlignment = Alignment.Center,
            ) {
                if (isEmail) {
                    Icon(HugeIcons.Mail01, null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                } else {
                    SlackGlyph(size = 16.dp)
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(data.headerTitle, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary, modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) {
                        clipboard.setText(AnnotatedString(editableBody))
                        onCopy()
                    }
                    .semantics { contentDescription = "Copy draft" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(HugeIcons.Copy01, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { isEditing = !isEditing }
                    .semantics { contentDescription = "Edit draft" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(HugeIcons.PencilEdit01, null, tint = if (isEditing) colors.accent else colors.textSecondary, modifier = Modifier.size(16.dp))
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onDismiss)
                    .semantics { contentDescription = "Close draft" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(HugeIcons.Cancel01, null, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(data.toLine, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        if (data.subjectLine.isNotEmpty()) {
            HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 8.dp))
            Text(data.subjectLine, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }
        HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 10.dp))

        if (isEditing) {
            BasicTextField(
                value = editableBody,
                onValueChange = { editableBody = it },
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp, color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.secondaryButtonBg.copy(alpha = 0.6f))
                    .padding(10.dp),
            )
        } else {
            Text(editableBody, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp), color = colors.textPrimary)
        }

        if (data.attachmentName != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.secondaryButtonBg.copy(alpha = 0.7f))
                    .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(HugeIcons.Presentation01, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(data.attachmentName, style = MaterialTheme.typography.labelMedium, color = colors.textPrimary, modifier = Modifier.weight(1f))
                if (data.attachmentSize != null) {
                    Text(data.attachmentSize, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (data.isSent) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(23.dp))
                    .background(colors.statusGreen.copy(alpha = 0.14f)),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(HugeIcons.Tick02, null, tint = colors.statusGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isEmail) "Email sent" else "Sent to Tomas in #launch", style = MaterialTheme.typography.labelLarge, color = colors.statusGreen)
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.secondaryButtonBg)
                        .clickable(role = Role.Button) { if (isEditing) isEditing = false else onDismiss() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(if (isEditing) "Done" else data.secondaryLabel, style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.primaryButtonBg)
                        .clickable(role = Role.Button) {
                            isEditing = false
                            onSend(editableBody)
                        }
                        .testTag("slack_send_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(data.primaryLabel, style = MaterialTheme.typography.labelLarge, color = colors.primaryButtonText)
                }
            }
        }
    }
}
