package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AgentPlanCardData
import com.example.model.CapturedNotificationItem
import com.example.model.DeviceActionCardData
import com.example.model.DisambiguationCardData
import com.example.model.RiskLevel
import com.example.model.ScreenPilotStepCardData
import com.example.model.ToolTraceItem
import com.example.model.ToolTraceStatus
import com.example.ui.theme.DuetTheme

@Composable
fun ToolActivityLedgerCard(
    traces: List<ToolTraceItem>,
    modelUsed: String,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val totalMs = traces.sumOf { it.latencyMs }
    val connectorsText = traces.map { it.connector }.distinct().take(3).joinToString(", ")
    val hasWarning = traces.any { it.untrustedDataFlag || it.status == ToolTraceStatus.FAILED || it.status == ToolTraceStatus.BLOCKED }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surfaceElevated)
            .border(
                1.dp,
                if (hasWarning) colors.statusAmber.copy(alpha = 0.65f) else colors.border,
                RoundedCornerShape(16.dp),
            )
            .clickable { expanded = !expanded }
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("tool_ledger_card"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (hasWarning) colors.statusAmber else colors.statusGreen),
                )
                Text(
                    text = buildString {
                        append("${traces.size} tool${if (traces.size == 1) "" else "s"}")
                        if (totalMs > 0) append(" · ${"%.1f".format(totalMs / 1000f)}s")
                        if (connectorsText.isNotBlank()) append(" · $connectorsText")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = if (expanded) "Hide" else "Trace",
                style = MaterialTheme.typography.labelSmall,
                color = colors.accent,
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(
                modifier = Modifier.padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HorizontalDivider(color = colors.divider)
                traces.forEach { trace ->
                    val statusTint = when (trace.status) {
                        ToolTraceStatus.DONE -> colors.statusGreen
                        ToolTraceStatus.RUNNING -> colors.statusBlue
                        ToolTraceStatus.BLOCKED -> colors.statusAmber
                        ToolTraceStatus.FAILED -> colors.accent
                        ToolTraceStatus.REVERTED -> colors.textSecondary
                        ToolTraceStatus.QUEUED -> colors.textTertiary
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 5.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(statusTint),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${trace.toolName} (${trace.connector})",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = trace.status.label + if (trace.latencyMs > 0) " · ${trace.latencyMs}ms" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusTint,
                                )
                            }
                            Text(
                                text = trace.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                            if (trace.untrustedDataFlag) {
                                Text(
                                    text = "Untrusted external content flagged — approval enforced.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.statusAmber,
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "Planned by $modelUsed",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textTertiary,
                )
            }
        }
    }
}

@Composable
fun AgentPlanRoadmapCard(
    data: AgentPlanCardData,
    onToggleStep: (planId: String, stepId: String) -> Unit,
    onRunPlan: (planId: String) -> Unit,
    onStopPlan: (planId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.borderStrong.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
            .padding(16.dp)
            .testTag("agent_plan_card_${data.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(HugeIcons.Sparkles, null, tint = colors.accent, modifier = Modifier.size(18.dp))
                Text("Plan & Review", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            }
            if (data.untrustedSourceDetected) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.statusAmber.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text("Guard on", style = MaterialTheme.typography.labelSmall, color = colors.statusAmber)
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(data.summary, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        Spacer(modifier = Modifier.height(12.dp))

        data.steps.forEach { step ->
            val riskColor = when (step.riskLevel) {
                RiskLevel.LOW -> colors.statusGreen
                RiskLevel.MEDIUM -> colors.statusAmber
                RiskLevel.HIGH -> colors.accent
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = !data.isRunning && !data.isCompleted) {
                        onToggleStep(data.id, step.id)
                    }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                step.status == ToolTraceStatus.DONE -> colors.statusGreen
                                step.status == ToolTraceStatus.BLOCKED -> colors.statusAmber
                                step.enabled -> colors.accentTint
                                else -> colors.secondaryButtonBg
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    when (step.status) {
                        ToolTraceStatus.DONE -> Icon(HugeIcons.Tick02, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        ToolTraceStatus.RUNNING -> CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = colors.accent)
                        else -> Text(
                            text = step.index.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (step.enabled) colors.accentTintText else colors.textTertiary,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = if (step.enabled) colors.textPrimary else colors.textTertiary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(step.toolName, style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                        Text("· ${step.riskLevel.label}", style = MaterialTheme.typography.labelSmall, color = riskColor)
                    }
                    if (step.resultNote.isNotBlank()) {
                        Text(step.resultNote, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (data.isRunning) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.accentTint)
                        .clickable(role = Role.Button) { onStopPlan(data.id) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Pause plan", style = MaterialTheme.typography.labelLarge, color = colors.accentTintText)
                }
            } else if (data.isCompleted) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(23.dp))
                        .background(colors.statusGreen.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(HugeIcons.Tick02, null, tint = colors.statusGreen, modifier = Modifier.size(16.dp))
                        Text("Plan complete", style = MaterialTheme.typography.labelLarge, color = colors.statusGreen)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.primaryButtonBg)
                        .clickable(role = Role.Button) { onRunPlan(data.id) }
                        .testTag("run_plan_${data.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    val activeCount = data.steps.count { it.enabled }
                    Text("Run $activeCount step${if (activeCount == 1) "" else "s"}", style = MaterialTheme.typography.labelLarge, color = colors.primaryButtonText)
                }
            }
        }
    }
}

@Composable
fun DeviceActionApprovalCard(
    data: DeviceActionCardData,
    onRun: (DeviceActionCardData) -> Unit,
    onDismiss: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    val riskColor = when (data.riskLevel) {
        RiskLevel.LOW -> colors.statusGreen
        RiskLevel.MEDIUM -> colors.statusAmber
        RiskLevel.HIGH -> colors.accent
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, if (data.riskLevel == RiskLevel.HIGH) colors.accent.copy(alpha = 0.65f) else colors.border, RoundedCornerShape(22.dp))
            .padding(16.dp)
            .testTag("device_action_card_${data.id}"),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.accentTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(HugeIcons.Settings02, null, tint = colors.accent, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(data.title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp), color = colors.textPrimary)
                Text("${data.connectorLabel} · ${data.riskLevel.label}", style = MaterialTheme.typography.labelSmall, color = riskColor)
            }
        }
        if (data.subtitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(data.subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }
        if (data.previewDiff.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.secondaryButtonBg.copy(alpha = 0.65f))
                    .padding(10.dp),
            ) {
                Text(data.previewDiff, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        if (data.isExecuted) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.statusGreen.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(HugeIcons.Tick02, null, tint = colors.statusGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(data.resultMessage ?: "Executed", style = MaterialTheme.typography.labelMedium, color = colors.statusGreen, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.secondaryButtonBg)
                        .clickable(role = Role.Button) { onDismiss(data.id) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Not now", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.primaryButtonBg)
                        .clickable(role = Role.Button) { onRun(data) }
                        .testTag("device_action_run_${data.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(data.primaryLabel, style = MaterialTheme.typography.labelLarge, color = colors.primaryButtonText)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DisambiguationPickerCard(
    data: DisambiguationCardData,
    onSelect: (cardId: String, option: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
            .padding(14.dp),
    ) {
        Text(data.prompt, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            data.options.forEach { opt ->
                val chosen = data.selectedOption == opt
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (chosen) colors.accentTint else colors.secondaryButtonBg)
                        .border(1.dp, if (chosen) colors.accent else colors.border, RoundedCornerShape(18.dp))
                        .clickable { onSelect(data.id, opt) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text(opt, style = MaterialTheme.typography.labelMedium, color = if (chosen) colors.accentTintText else colors.textPrimary)
                }
            }
        }
    }
}

@Composable
fun ScreenPilotApprovalCard(
    data: ScreenPilotStepCardData,
    onApprove: (ScreenPilotStepCardData) -> Unit,
    onStopAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surfaceElevated)
            .border(1.5.dp, colors.statusAmber.copy(alpha = 0.8f), RoundedCornerShape(22.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(HugeIcons.Layers01, null, tint = colors.statusAmber, modifier = Modifier.size(18.dp))
            Text("Screen Pilot · ${data.appName}", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(data.screenSummary, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.secondaryButtonBg)
                .padding(10.dp),
        ) {
            Text(
                text = "Next step: ${data.proposedAction} → \"${data.targetLabel}\"",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textPrimary,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (data.isApproved) {
            Text("Step executed", style = MaterialTheme.typography.labelMedium, color = colors.statusGreen)
        } else if (data.isStopped) {
            Text("Screen Pilot stopped", style = MaterialTheme.typography.labelMedium, color = colors.textTertiary)
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.accentTint)
                        .clickable(onClick = onStopAll),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Stop all", style = MaterialTheme.typography.labelLarge, color = colors.accentTintText)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.primaryButtonBg)
                        .clickable { onApprove(data) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Approve step", style = MaterialTheme.typography.labelLarge, color = colors.primaryButtonText)
                }
            }
        }
    }
}

@Composable
fun NotificationDigestCard(
    items: List<CapturedNotificationItem>,
    onDraftReply: (CapturedNotificationItem) -> Unit,
    onCreateTask: (CapturedNotificationItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.border, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Notification Digest · ${items.size}", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        items.take(5).forEach { n ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.secondaryButtonBg.copy(alpha = 0.55f))
                    .padding(12.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${n.appName} · ${n.title}", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text(n.timestampLabel, style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(n.body, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.primaryButtonBg)
                            .clickable { onDraftReply(n) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Text("Draft reply", style = MaterialTheme.typography.labelSmall, color = colors.primaryButtonText)
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                            .clickable { onCreateTask(n) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Text("Create task", style = MaterialTheme.typography.labelSmall, color = colors.textPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun AgentErrorCard(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.accentTint)
            .border(1.dp, colors.accent.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Agent couldn’t finish that", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.accentTintText)
        Text(message, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.primaryButtonBg)
                .clickable(onClick = onRetry)
                .padding(horizontal = 16.dp, vertical = 9.dp),
        ) {
            Text("Retry", style = MaterialTheme.typography.labelMedium, color = colors.primaryButtonText)
        }
    }
}
