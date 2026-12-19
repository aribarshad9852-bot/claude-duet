package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChatItem
import com.example.model.DraftCardData
import com.example.model.TaskDetailState
import com.example.model.TaskStatus
import com.example.ui.components.DuetComposerPill
import com.example.ui.components.HeaderCircleButton
import com.example.ui.components.HugeIcons
import com.example.ui.theme.DuetTheme

/**
 * Exact Task Chat Detail screen matching the RIGHT half of the attached screenshot:
 * - Top bar: Circular "<" | Pill ("[doc] Series A meeting / Needs input") | Circular "..."
 * - Right peach user bubble ("Send the deck to Maya at Harbor.")
 * - Left warm gray reply bubble ("Drafted with the data room link. Send from you?")
 * - Elevated Email Draft card with Copy & Edit icons, To/Subject rows, editable body,
 *   bordered attachment chip ("Series A deck · 24 MB"), and [Not now] / [Send] pills
 * - Disclaimer ("Claude is AI and can make mistakes.")
 * - Composer pill ("+ Reply to Claude [Mic] [Black Circle Waveform]")
 */
@Composable
fun TaskDetailScreen(
    detail: TaskDetailState,
    onBack: () -> Unit,
    onSendEmail: (String) -> Unit,
    onDismissEmail: () -> Unit,
    onReply: (String) -> Unit,
    onOpenVoice: () -> Unit,
    onCopyToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val colors = DuetTheme.colors
    var replyText by remember { mutableStateOf("") }
    val statusColor = when (detail.status) {
        TaskStatus.READY_FOR_REVIEW -> colors.statusGreen
        TaskStatus.NEEDS_INPUT -> colors.statusAmber
        TaskStatus.WORKING -> colors.statusBlue
        else -> colors.textSecondary
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
        ) {
            // Top bar: Back | Task pill | More menu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HeaderCircleButton(
                    onClick = onBack,
                    contentDescription = "Back",
                    testTag = "task_detail_back",
                ) {
                    Icon(
                        imageVector = HugeIcons.ArrowLeft01,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }

                // Center pill: [doc circle] Title + status subtitle
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (colors.isDark) colors.surfaceElevated else Color(0xFFF9F8F4))
                        .border(1.dp, colors.border, RoundedCornerShape(24.dp))
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.secondaryButtonBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = HugeIcons.File02,
                            contentDescription = null,
                            tint = colors.textPrimary.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = detail.title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = detail.status.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = statusColor,
                            maxLines = 1,
                        )
                    }
                }

                HeaderCircleButton(
                    onClick = { onCopyToast("Task options coming soon") },
                    contentDescription = "More options",
                    testTag = "task_detail_more",
                ) {
                    Icon(
                        imageVector = HugeIcons.MoreHorizontal,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // Thread body
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // User peach bubble (right)
                item(key = "user_prompt") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 290.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 20.dp,
                                        topEnd = 20.dp,
                                        bottomStart = 20.dp,
                                        bottomEnd = 6.dp,
                                    ),
                                )
                                .background(colors.userBubble)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Text(
                                text = detail.userPrompt,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
                                color = colors.userBubbleText,
                            )
                        }
                    }
                }

                // Assistant warm gray bubble (left)
                item(key = "assistant_reply") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 310.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 20.dp,
                                        topEnd = 20.dp,
                                        bottomEnd = 20.dp,
                                        bottomStart = 6.dp,
                                    ),
                                )
                                .background(colors.assistantBubble)
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                        ) {
                            Text(
                                text = detail.assistantReply,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 15.5.sp,
                                    lineHeight = 22.sp,
                                ),
                                color = colors.textPrimary,
                            )
                        }
                    }
                }

                // Full Email Draft Card
                item(key = "email_draft") {
                    EmailDraftDetailCard(
                        draft = detail.emailDraft,
                        onSend = onSendEmail,
                        onNotNow = onDismissEmail,
                        onCopy = { onCopyToast("Email draft copied") },
                    )
                }

                // Any follow-up user/assistant replies
                items(detail.followUpReplies, key = { it.id }) { item ->
                    when (item) {
                        is ChatItem.UserMessage -> {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 280.dp)
                                        .clip(RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp))
                                        .background(colors.userBubble)
                                        .padding(horizontal = 16.dp, vertical = 11.dp),
                                ) {
                                    Text(item.text, color = colors.userBubbleText, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                        is ChatItem.AssistantMessage -> {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 290.dp)
                                        .clip(RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp))
                                        .background(colors.assistantBubble)
                                        .padding(horizontal = 16.dp, vertical = 11.dp),
                                ) {
                                    Text(item.text, color = colors.textPrimary, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                        else -> Unit
                    }
                }

                item(key = "disclaimer") {
                    Text(
                        text = "Claude is AI and can make mistakes.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = colors.textSecondary,
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp),
                    )
                }
            }

            // Bottom composer pill: "+ Reply to Claude [Mic] [Black Circle Waveform]"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                DuetComposerPill(
                    text = replyText,
                    onTextChange = { replyText = it },
                    placeholder = "Reply to Claude",
                    onSend = {
                        val trimmed = replyText.trim()
                        if (trimmed.isNotEmpty()) {
                            replyText = ""
                            onReply(trimmed)
                        }
                    },
                    onPlusClick = { onCopyToast("Attachment picker ready") },
                    onTalkClick = onOpenVoice,
                    compactCircleTalk = true,
                )
            }
        }
    }
}

@Composable
private fun EmailDraftDetailCard(
    draft: DraftCardData,
    onSend: (String) -> Unit,
    onNotNow: () -> Unit,
    onCopy: () -> Unit,
) {
    val colors = DuetTheme.colors
    val clipboard = LocalClipboardManager.current
    var isEditing by remember { mutableStateOf(false) }
    var editableBody by remember(draft.body) { mutableStateOf(draft.body) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (!colors.isDark) {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = Color.Black.copy(alpha = 0.06f),
                        spotColor = Color.Black.copy(alpha = 0.06f),
                    )
                } else {
                    Modifier
                },
            )
            .clip(RoundedCornerShape(24.dp))
            .background(colors.surfaceCard)
            .border(1.dp, colors.border, RoundedCornerShape(24.dp))
            .padding(16.dp)
            .testTag("email_draft_card"),
    ) {
        // Header: [Email icon] Email        [Copy] [Edit]
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(colors.secondaryButtonBg)
                    .border(1.dp, colors.border.copy(alpha = 0.7f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = HugeIcons.Mail01,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(17.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = draft.headerTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) {
                        clipboard.setText(AnnotatedString("${draft.toLine}\n${draft.subjectLine}\n\n$editableBody"))
                        onCopy()
                    }
                    .semantics { contentDescription = "Copy email" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = HugeIcons.Copy01,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(17.dp),
                )
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { isEditing = !isEditing }
                    .semantics { contentDescription = "Edit email" }
                    .testTag("email_edit_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = HugeIcons.PencilEdit01,
                    contentDescription = null,
                    tint = if (isEditing) colors.accent else colors.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = draft.toLine,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp),
            color = colors.textSecondary,
        )
        HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 10.dp))

        if (draft.subjectLine.isNotEmpty()) {
            Text(
                text = draft.subjectLine,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp),
                color = colors.textSecondary,
            )
            HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 10.dp))
        }

        if (isEditing) {
            BasicTextField(
                value = editableBody,
                onValueChange = { editableBody = it },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.5.sp,
                    lineHeight = 23.sp,
                    color = colors.textPrimary,
                ),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.secondaryButtonBg.copy(alpha = 0.6f))
                    .padding(12.dp),
            )
        } else {
            Text(
                text = editableBody,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.5.sp,
                    lineHeight = 23.sp,
                ),
                color = colors.textPrimary,
            )
        }

        // Attachment chip: "Series A deck · 24 MB"
        if (draft.attachmentName != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (colors.isDark) colors.secondaryButtonBg else Color(0xFFF7F6F2))
                    .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = HugeIcons.Presentation01,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = draft.attachmentName,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                if (draft.attachmentSize != null) {
                    Text(
                        text = draft.attachmentSize,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = colors.textSecondary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            draft.isSent -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.statusGreen.copy(alpha = 0.14f)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = HugeIcons.Tick02,
                        contentDescription = null,
                        tint = colors.statusGreen,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Email sent",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.statusGreen,
                    )
                }
            }
            draft.isDismissed -> {
                Text(
                    text = "Draft saved for later.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            else -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (colors.isDark) colors.secondaryButtonBg else Color.White)
                            .border(1.dp, colors.borderStrong, RoundedCornerShape(24.dp))
                            .clickable(role = Role.Button, onClick = onNotNow)
                            .testTag("email_not_now_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = draft.secondaryLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.5.sp),
                            color = colors.textPrimary,
                        )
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
                            .testTag("email_send_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = draft.primaryLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.5.sp),
                            color = colors.primaryButtonText,
                        )
                    }
                }
            }
        }
    }
}
