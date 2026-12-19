package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChannelIconType
import com.example.model.ChannelItem
import com.example.ui.theme.DuetTheme

@Composable
fun DuetDrawerContent(
    channels: List<ChannelItem>,
    selectedChannelId: String,
    activeTasksCount: Int,
    docsCount: Int,
    isDarkTheme: Boolean,
    onSelectChannel: (String) -> Unit,
    onDeleteChannel: (String) -> Unit,
    onNewChannelClick: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenConnectors: () -> Unit,
    userEmail: String = "",
    onOpenDeviceHub: () -> Unit = {},
    onOpenRoutines: () -> Unit = {},
    onOpenActionHistory: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(colors.drawerBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Header: Coral mascot + editorial brand title
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MascotMiniIcon(size = 24.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Claude Duet",
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 23.sp),
                color = colors.textPrimary,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Compact workspace stats pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.surfaceElevated.copy(alpha = 0.7f))
                .border(1.dp, colors.border.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenConnectors)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$activeTasksCount open tasks · $docsCount docs",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
            )
            Text(
                text = "Synced",
                style = MaterialTheme.typography.labelSmall,
                color = colors.statusGreen,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (userEmail.isNotBlank()) {
            Text(
                text = userEmail,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Quick Agent Hub Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                Triple("Hub", HugeIcons.Settings02, onOpenDeviceHub),
                Triple("Routines", HugeIcons.Clock01, onOpenRoutines),
                Triple("Log", HugeIcons.CheckList, onOpenActionHistory),
            ).forEach { (label, icon, action) ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .clickable(onClick = action)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(icon, null, tint = colors.accent, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textPrimary, maxLines = 1)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "CHANNELS",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
            color = colors.textTertiary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(channels, key = { it.id }) { channel ->
                val selected = channel.id == selectedChannelId
                val bgColor by animateColorAsState(
                    targetValue = if (selected) colors.drawerSelected else Color.Transparent,
                    animationSpec = tween(180),
                    label = "drawer_item_bg",
                )
                val iconVector = when (channel.iconType) {
                    ChannelIconType.STACK -> HugeIcons.Layers01
                    ChannelIconType.CALENDAR -> HugeIcons.Calendar03
                    ChannelIconType.BRIEFCASE -> HugeIcons.Briefcase01
                    ChannelIconType.SPARK -> HugeIcons.Sparkles
                }
                val iconTint = when {
                    channel.iconType == ChannelIconType.CALENDAR && selected -> colors.meetingPrepTint
                    selected -> colors.textPrimary
                    else -> colors.textSecondary
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(bgColor)
                        .clickable(role = Role.Button) { onSelectChannel(channel.id) }
                        .padding(start = 12.dp, end = 6.dp, top = 11.dp, bottom = 11.dp)
                        .testTag("drawer_channel_${channel.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(iconVector, null, tint = iconTint, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = channel.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = channel.subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (channel.isCustom) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button) { onDeleteChannel(channel.id) }
                                .semantics { contentDescription = "Delete ${channel.name}" },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = HugeIcons.Delete02,
                                contentDescription = null,
                                tint = colors.textTertiary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            item(key = "new_channel_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button, onClick = onNewChannelClick)
                        .padding(horizontal = 12.dp, vertical = 13.dp)
                        .testTag("drawer_new_channel"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(HugeIcons.Add01, null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "New channel",
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                        color = colors.textSecondary,
                    )
                }
            }
        }

        HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 10.dp))

        // Bottom controls: signature circular icon + appearance pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.border.copy(alpha = 0.8f), CircleShape)
                    .clickable(role = Role.Button, onClick = onToggleTheme)
                    .semantics { contentDescription = "Toggle theme" }
                    .testTag("drawer_theme_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isDarkTheme) HugeIcons.Ticket01 else HugeIcons.Moon02,
                    contentDescription = null,
                    tint = colors.textPrimary.copy(alpha = 0.85f),
                    modifier = Modifier.size(19.dp),
                )
            }
            Row(
                modifier = Modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.border.copy(alpha = 0.8f), RoundedCornerShape(22.dp))
                    .clickable(role = Role.Button, onClick = onToggleTheme)
                    .padding(horizontal = 14.dp)
                    .testTag("drawer_theme_pill"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = if (isDarkTheme) HugeIcons.Sun01 else HugeIcons.Moon02,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = if (isDarkTheme) "Light mode" else "Dark mode",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary,
                )
            }
        }
    }
}
