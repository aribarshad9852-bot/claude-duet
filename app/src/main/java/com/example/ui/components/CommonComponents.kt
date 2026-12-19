package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MainTab
import com.example.model.MascotMood
import com.example.model.PushNotificationBanner
import com.example.model.TaskStatus
import com.example.model.VoiceTurn
import com.example.ui.theme.DuetTheme
import com.example.ui.theme.GmailRed
import com.example.ui.theme.SlackBlue
import com.example.ui.theme.SlackGreen
import com.example.ui.theme.SlackRed
import com.example.ui.theme.SlackYellow
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun HeaderCircleButton(
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    content: @Composable () -> Unit,
) {
    val colors = DuetTheme.colors
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(size)
            .then(
                if (!colors.isDark) {
                    Modifier.shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.06f),
                        spotColor = Color.Black.copy(alpha = 0.06f),
                    )
                } else {
                    Modifier
                },
            )
            .clip(CircleShape)
            .background(colors.surfaceElevated)
            .border(1.dp, colors.border.copy(alpha = if (colors.isDark) 0.7f else 1f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription }
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
fun HamburgerIcon(
    color: Color,
    modifier: Modifier = Modifier,
    threeLines: Boolean = false,
) {
    Icon(
        imageVector = if (threeLines) HugeIcons.MenuThreeLine else HugeIcons.Menu02,
        contentDescription = null,
        tint = color,
        modifier = modifier.size(20.dp),
    )
}

@Composable
fun AvatarInitialsButton(
    initials: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    HeaderCircleButton(
        onClick = onClick,
        contentDescription = "Your Claude account",
        testTag = "account_avatar_button",
        modifier = modifier,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, letterSpacing = 0.2.sp),
            color = colors.textPrimary,
        )
    }
}

@Composable
fun TasksTopRightPill(
    initials: String,
    onGridClick: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.border.copy(alpha = 0.75f), RoundedCornerShape(22.dp))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(38.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onGridClick)
                .semantics { contentDescription = "Connectors and tools" }
                .testTag("tasks_grid_button"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = HugeIcons.GridView,
                contentDescription = null,
                tint = colors.textPrimary,
                modifier = Modifier.size(18.dp),
            )
        }
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(38.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onAvatarClick)
                .semantics { contentDescription = "Your Claude account" }
                .testTag("tasks_avatar_button"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                color = colors.textPrimary,
            )
        }
    }
}

/**
 * Upgraded Account Popover Menu where Memory, Skills, and Connectors
 * each open full interactive management sheets.
 */
@Composable
fun AccountPopoverMenu(
    visible: Boolean,
    memoryCount: Int,
    skillsCount: Int,
    connectorsCount: Int,
    isDarkTheme: Boolean,
    onOpenMemory: () -> Unit,
    onOpenSkills: () -> Unit,
    onOpenConnectors: () -> Unit,
    onToggleTheme: () -> Unit,
    onReplayDemo: () -> Unit,
    onResetDemo: () -> Unit,
    onDismiss: () -> Unit,
    userEmail: String = "",
    onOpenDeviceHub: () -> Unit = {},
    onOpenRoutines: () -> Unit = {},
    onOpenActionHistory: () -> Unit = {},
    onSignOut: () -> Unit = {},
    signOutLabel: String = "Sign out",
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.92f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
        exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.94f),
        modifier = modifier,
    ) {
        Surface(
            modifier = Modifier
                .width(260.dp)
                .shadow(elevation = 18.dp, shape = RoundedCornerShape(22.dp))
                .border(1.dp, colors.borderStrong.copy(alpha = 0.65f), RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = colors.surfaceElevated,
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Text(
                    text = userEmail.ifBlank { "Your Claude account" },
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                PopoverNavRow("Device Hub", "Phone", onOpenDeviceHub, "popover_device_hub")
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 14.dp))
                PopoverNavRow("Routines", "Auto", onOpenRoutines, "popover_routines")
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 14.dp))
                PopoverNavRow("Action Log", "Audit", onOpenActionHistory, "popover_action_log")
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 14.dp))
                PopoverNavRow("Memory", "$memoryCount active", onOpenMemory, "popover_memory")
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 14.dp))
                PopoverNavRow("Connectors", "$connectorsCount active", onOpenConnectors, "popover_connectors")
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 14.dp))
                PopoverNavRow(
                    label = "Appearance",
                    status = if (isDarkTheme) "Dark" else "Light",
                    onClick = {
                        onToggleTheme()
                        onDismiss()
                    },
                    testTag = "popover_theme",
                    showChevron = false,
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 14.dp))
                PopoverNavRow(
                    label = signOutLabel,
                    status = "",
                    accentText = colors.accent,
                    onClick = {
                        onSignOut()
                        onDismiss()
                    },
                    testTag = "popover_sign_out",
                    showChevron = false,
                )
            }
        }
    }
}

@Composable
private fun PopoverNavRow(
    label: String,
    status: String,
    onClick: () -> Unit,
    testTag: String,
    accentText: Color? = null,
    showChevron: Boolean = true,
) {
    val colors = DuetTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
            color = colors.textPrimary,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            if (status.isNotEmpty()) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall,
                    color = accentText ?: colors.textSecondary,
                )
            }
            if (showChevron) {
                Icon(
                    imageVector = HugeIcons.ArrowRight01,
                    contentDescription = null,
                    tint = colors.textTertiary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun PushNotificationOverlay(
    banner: PushNotificationBanner?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    AnimatedVisibility(
        visible = banner != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(tween(220)),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(tween(180)),
        modifier = modifier,
    ) {
        if (banner != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .shadow(18.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (colors.isDark) Color(0xFF282624) else Color.White)
                    .border(1.dp, colors.borderStrong.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                    .clickable(onClick = onClick)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("push_notification_banner"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (colors.isDark) Color(0xFF141413) else Color(0xFFF3F1EB)),
                    contentAlignment = Alignment.Center,
                ) {
                    MascotMiniIcon(size = 24.dp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = banner.title,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
                            color = colors.textPrimary,
                        )
                        Text(
                            text = banner.timeLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = banner.message,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                        color = colors.textPrimary.copy(alpha = 0.88f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun DuetBottomBar(
    currentTab: MainTab,
    tasksBadgeCount: Int,
    onSelectTab: (MainTab) -> Unit,
    onSessionsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    val haptic = LocalHapticFeedback.current
    val badgeScale by animateFloatAsState(
        targetValue = if (tasksBadgeCount > 0) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "badge_scale",
    )

    if (colors.isDark) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier
                    .height(60.dp)
                    .shadow(16.dp, RoundedCornerShape(30.dp))
                    .clip(RoundedCornerShape(30.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.border.copy(alpha = 0.8f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                DarkNavPillItem(
                    selected = currentTab == MainTab.CHAT,
                    contentDescription = "Chat",
                    testTag = "nav_chat",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(MainTab.CHAT)
                    },
                ) { tint ->
                    Icon(HugeIcons.BubbleChat, null, tint = tint, modifier = Modifier.size(22.dp))
                }

                DarkNavPillItem(
                    selected = currentTab == MainTab.TASKS,
                    contentDescription = "Tasks",
                    testTag = "nav_tasks",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(MainTab.TASKS)
                    },
                ) { tint ->
                    Box(contentAlignment = Alignment.Center) {
                        Icon(HugeIcons.TasksSliders, null, tint = tint, modifier = Modifier.size(22.dp))
                        if (tasksBadgeCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 8.dp, y = (-7).dp)
                                    .scale(badgeScale)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent),
                                contentAlignment = Alignment.Center,
                            ) {
                                AnimatedContent(
                                    targetState = tasksBadgeCount,
                                    transitionSpec = {
                                        (scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn()) togetherWith
                                            (scaleOut() + fadeOut())
                                    },
                                    label = "badge_count",
                                ) { count ->
                                    Text(
                                        text = count.toString(),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 10.sp,
                                    )
                                }
                            }
                        }
                    }
                }

                DarkNavPillItem(
                    selected = currentTab == MainTab.MAKE,
                    contentDescription = "Make",
                    testTag = "nav_make",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(MainTab.MAKE)
                    },
                ) { tint ->
                    Icon(HugeIcons.NoteEdit, null, tint = tint, modifier = Modifier.size(22.dp))
                }
            }

            Box(
                modifier = Modifier
                    .size(58.dp)
                    .shadow(16.dp, CircleShape)
                    .clip(CircleShape)
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.border.copy(alpha = 0.8f), CircleShape)
                    .clickable(role = Role.Button) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSessionsClick()
                    }
                    .semantics { contentDescription = "Sessions" }
                    .testTag("nav_sessions_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(HugeIcons.Laptop, null, tint = colors.textPrimary, modifier = Modifier.size(22.dp))
            }
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 390.dp)
                    .height(66.dp)
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(34.dp),
                        ambientColor = Color.Black.copy(alpha = 0.08f),
                        spotColor = Color.Black.copy(alpha = 0.10f),
                    )
                    .clip(RoundedCornerShape(34.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.border, RoundedCornerShape(34.dp))
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LightNavTabItem("Chat", currentTab == MainTab.CHAT, Modifier.weight(1f), "nav_chat", {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectTab(MainTab.CHAT)
                }) { tint -> Icon(HugeIcons.BubbleChatWave, null, tint = tint, modifier = Modifier.size(22.dp)) }

                LightNavTabItem("Tasks", currentTab == MainTab.TASKS, Modifier.weight(1f), "nav_tasks", {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectTab(MainTab.TASKS)
                }) { tint -> Icon(HugeIcons.CheckList, null, tint = tint, modifier = Modifier.size(22.dp)) }

                LightNavTabItem("Make", currentTab == MainTab.MAKE, Modifier.weight(1f), "nav_make", {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectTab(MainTab.MAKE)
                }) { tint -> Icon(HugeIcons.NoteEdit, null, tint = tint, modifier = Modifier.size(22.dp)) }
            }
        }
    }
}

@Composable
private fun DarkNavPillItem(
    selected: Boolean,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit,
) {
    val colors = DuetTheme.colors
    val bg by animateColorAsState(if (selected) colors.activeNavPill else Color.Transparent, tween(200), label = "nav_pill_bg")
    val tint by animateColorAsState(if (selected) colors.textPrimary else colors.textSecondary, tween(200), label = "nav_pill_tint")
    Box(
        modifier = Modifier
            .width(68.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(bg)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.contentDescription = contentDescription }
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) { icon(tint) }
}

@Composable
private fun LightNavTabItem(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit,
) {
    val colors = DuetTheme.colors
    val bg by animateColorAsState(if (selected) colors.activeNavPill else Color.Transparent, tween(200), label = "light_nav_bg")
    val tint by animateColorAsState(if (selected) colors.textPrimary else colors.textSecondary, tween(200), label = "light_nav_tint")
    Column(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(27.dp))
            .background(bg)
            .clickable(role = Role.Tab, onClick = onClick)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        icon(tint)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
            color = tint,
        )
    }
}


@Composable
fun TaskStatusRing(
    status: TaskStatus,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    val infinite = rememberInfiniteTransition(label = "ring_spin")
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)),
        label = "spin_angle",
    )

    Canvas(modifier = modifier.size(22.dp)) {
        val sw = 2.1.dp.toPx()
        val inset = sw / 2f
        val arcSize = Size(size.width - sw, size.height - sw)
        drawArc(
            color = colors.borderStrong.copy(alpha = 0.7f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(sw),
        )
        when (status) {
            TaskStatus.READY_FOR_REVIEW -> {
                drawArc(colors.statusGreen, -90f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(sw, cap = StrokeCap.Round))
            }
            TaskStatus.NEEDS_INPUT -> {
                drawArc(colors.statusAmber, -90f, 215f, false, Offset(inset, inset), arcSize, style = Stroke(sw, cap = StrokeCap.Round))
            }
            TaskStatus.WORKING -> {
                drawArc(colors.statusBlue, spin - 90f, 120f, false, Offset(inset, inset), arcSize, style = Stroke(sw, cap = StrokeCap.Round))
            }
            TaskStatus.RESOLVED -> {
                drawCircle(color = colors.statusGreen, radius = size.minDimension / 2f)
                val check = Path().apply {
                    moveTo(size.width * 0.28f, size.height * 0.52f)
                    lineTo(size.width * 0.44f, size.height * 0.68f)
                    lineTo(size.width * 0.74f, size.height * 0.34f)
                }
                drawPath(check, color = Color.White, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            }
            TaskStatus.SUGGESTED -> Unit
        }
    }
}

@Composable
fun TaskSquareCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    val haptic = LocalHapticFeedback.current
    val bg by animateColorAsState(if (checked) colors.accent else Color.Transparent, tween(180), label = "cb_bg")
    val border by animateColorAsState(if (checked) colors.accent else colors.borderStrong, tween(180), label = "cb_border")

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.4.dp, border, RoundedCornerShape(6.dp))
            .clickable(role = Role.Checkbox) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggle()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(HugeIcons.Tick02, "Completed", tint = Color.White, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
fun SlackGlyph(modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val u = this.size.minDimension / 10f
        val sw = u * 1.45f
        drawLine(SlackBlue, Offset(u * 1.6f, u * 3.8f), Offset(u * 8.4f, u * 3.8f), sw, StrokeCap.Round)
        drawLine(SlackYellow, Offset(u * 1.6f, u * 6.2f), Offset(u * 8.4f, u * 6.2f), sw, StrokeCap.Round)
        drawLine(SlackRed, Offset(u * 3.8f, u * 1.6f), Offset(u * 3.8f, u * 8.4f), sw, StrokeCap.Round)
        drawLine(SlackGreen, Offset(u * 6.2f, u * 1.6f), Offset(u * 6.2f, u * 8.4f), sw, StrokeCap.Round)
    }
}

@Composable
fun MailBadgeIcon(modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val padX = w * 0.12f
        val padY = h * 0.22f
        val path = Path().apply {
            moveTo(padX, h - padY)
            lineTo(padX, padY + h * 0.08f)
            lineTo(w * 0.5f, h * 0.56f)
            lineTo(w - padX, padY + h * 0.08f)
            lineTo(w - padX, h - padY)
        }
        drawPath(path, color = GmailRed, style = Stroke(width = w * 0.16f, cap = StrokeCap.Round))
    }
}

@Composable
fun PendingAttachmentChip(
    label: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.accentTint)
            .border(1.dp, colors.accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(HugeIcons.Attachment01, null, tint = colors.accentTintText, modifier = Modifier.size(14.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.accentTintText)
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .clickable(onClick = onRemove),
            contentAlignment = Alignment.Center,
        ) {
            Icon(HugeIcons.Cancel01, "Remove attachment", tint = colors.accentTintText, modifier = Modifier.size(12.dp))
        }
    }
}

@Composable
fun DuetComposerPill(
    text: String,
    onTextChange: (String) -> Unit,
    placeholder: String,
    onSend: () -> Unit,
    onPlusClick: () -> Unit,
    onTalkClick: () -> Unit,
    compactCircleTalk: Boolean = false,
    showPlusIcon: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .then(
                if (!colors.isDark) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = Color.Black.copy(alpha = 0.06f),
                        spotColor = Color.Black.copy(alpha = 0.06f),
                    )
                } else {
                    Modifier
                },
            )
            .clip(RoundedCornerShape(28.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.border, RoundedCornerShape(28.dp))
            .padding(start = if (showPlusIcon) 6.dp else 18.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showPlusIcon) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onPlusClick)
                    .semantics { contentDescription = "Quick actions and attachments" }
                    .testTag("composer_plus_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(HugeIcons.Add01, null, tint = colors.textPrimary, modifier = Modifier.size(21.dp))
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (text.isEmpty()) {
                Text(placeholder, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp), color = colors.textSecondary)
            }
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp, color = colors.textPrimary),
                singleLine = true,
                cursorBrush = SolidColor(colors.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (text.isNotBlank()) onSend() }),
                modifier = Modifier.fillMaxWidth().testTag("composer_text_field"),
            )
        }

        if (text.isNotBlank()) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.accent)
                    .clickable(role = Role.Button, onClick = onSend)
                    .semantics { contentDescription = "Send message" }
                    .testTag("composer_send_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(HugeIcons.Sent, null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        } else {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onTalkClick)
                    .semantics { contentDescription = "Voice input" }
                    .testTag("composer_mic_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(HugeIcons.Mic01, null, tint = colors.textPrimary.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(2.dp))
            if (compactCircleTalk) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.talkButtonBg)
                        .clickable(role = Role.Button, onClick = onTalkClick)
                        .semantics { contentDescription = "Talk to Claude" }
                        .testTag("composer_talk_circle"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(HugeIcons.AudioWave01, null, tint = colors.talkButtonContent, modifier = Modifier.size(19.dp))
                }
            } else {
                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.talkButtonBg)
                        .clickable(role = Role.Button, onClick = onTalkClick)
                        .padding(horizontal = 14.dp)
                        .testTag("composer_talk_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(HugeIcons.AudioWave01, null, tint = colors.talkButtonContent, modifier = Modifier.size(17.dp))
                    Text("Talk", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp), color = colors.talkButtonContent)
                }
            }
        }
    }
}

/**
 * Upgraded interactive Voice / Talk Mode with live transcript, sample voice prompts, and mute control.
 */
@Composable
fun VoiceTalkOverlay(
    visible: Boolean,
    transcript: List<VoiceTurn>,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onSpeakSample: (String) -> Unit,
    onDismiss: () -> Unit,
    statusText: String = "Tap mic to speak",
    isListening: Boolean = false,
    onStartListening: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    val infinite = rememberInfiniteTransition(label = "voice_bars")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)),
        label = "voice_phase",
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(180)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background.copy(alpha = 0.98f))
                .statusBarsPadding()
                .navigationBarsPadding()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                .padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = if (isMuted) "Muted" else statusText,
                style = MaterialTheme.typography.labelLarge,
                color = if (isMuted) colors.textTertiary else colors.accent,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(14.dp))

            MascotOrb(
                mood = when {
                    isMuted -> MascotMood.IDLE
                    isListening -> MascotMood.THINKING
                    else -> MascotMood.SPEAKING
                },
                size = 112.dp,
                showStatusLabel = false,
                onClick = onStartListening,
            )
            Spacer(modifier = Modifier.height(18.dp))

            // Animated equalizer
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(34.dp),
            ) {
                repeat(11) { idx ->
                    val h = if (isMuted) 6.dp else (8f + 22f * ((sin(phase + idx * 0.65f) + 1f) / 2f)).dp
                    Box(
                        modifier = Modifier
                            .width(3.5.dp)
                            .height(h)
                            .clip(RoundedCornerShape(2.dp))
                            .background(colors.accent.copy(alpha = if (isMuted) 0.28f else 0.85f)),
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Live conversation transcript
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(transcript, key = { it.id }) { turn ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (turn.isUser) Arrangement.End else Arrangement.Start,
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 290.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (turn.isUser) colors.userBubble else colors.surfaceElevated)
                                .border(1.dp, colors.border.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = turn.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sample spoken prompts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "What's on my morning brief?",
                    "Show Q4 revenue",
                    "Draft email to Maya",
                    "Slack Tomas",
                ).forEach { prompt ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                            .clickable { onSpeakSample(prompt) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(prompt, style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Controls: Mute, Speak (Mic), & End
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(if (isMuted) colors.accentTint else colors.surfaceElevated)
                        .border(1.dp, colors.borderStrong, CircleShape)
                        .clickable(role = Role.Button, onClick = onToggleMute)
                        .semantics { contentDescription = if (isMuted) "Unmute mic" else "Mute mic" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isMuted) HugeIcons.MicOff01 else HugeIcons.Mic01,
                        contentDescription = null,
                        tint = if (isMuted) colors.accent else colors.textPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(if (isListening) colors.statusGreen else colors.primaryButtonBg)
                        .clickable(role = Role.Button, enabled = !isMuted, onClick = onStartListening)
                        .semantics { contentDescription = "Start speaking" }
                        .testTag("voice_listen_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = HugeIcons.AudioWave01,
                        contentDescription = null,
                        tint = if (isListening) Color.White else colors.primaryButtonText,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(colors.accent)
                        .clickable(role = Role.Button, onClick = onDismiss)
                        .semantics { contentDescription = "End voice mode" }
                        .testTag("close_voice_overlay"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(HugeIcons.Cancel01, null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

@Composable
fun PulsingStatusDot(
    color: Color,
    isPulsing: Boolean,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "pulse_dot")
    val alpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "pulse_alpha",
    )
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = if (isPulsing) alpha else 1f)),
    )
}
