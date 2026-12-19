package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArtifactCategory
import com.example.model.ArtifactDoc
import com.example.model.ArtifactSection
import com.example.model.DuetUiState
import com.example.model.MakeFilterCategory
import com.example.ui.components.AvatarInitialsButton
import com.example.ui.components.HamburgerIcon
import com.example.ui.components.HeaderCircleButton
import com.example.ui.components.HugeIcons
import com.example.ui.components.MascotOrb
import com.example.ui.theme.DuetTheme
import com.example.ui.theme.TerracottaBright
import com.example.ui.theme.TerracottaSoft

@Composable
fun MakeScreen(
    uiState: DuetUiState,
    onOpenDrawer: () -> Unit,
    onToggleAccountMenu: () -> Unit,
    onMascotClick: () -> Unit,
    onOpenArtifact: (ArtifactDoc) -> Unit,
    onTogglePinArtifact: (String) -> Unit,
    onSelectCategory: (MakeFilterCategory) -> Unit,
    onToggleSearch: () -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenDeviceHub: () -> Unit = {},
    onOpenRoutines: () -> Unit = {},
    onOpenActionHistory: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    val query = uiState.makeSearchQuery.trim().lowercase()

    val filtered = uiState.artifacts.filter { doc ->
        val matchesQuery = query.isEmpty() || doc.title.lowercase().contains(query) || doc.previewBody.lowercase().contains(query)
        val matchesCat = when (uiState.makeFilterCategory) {
            MakeFilterCategory.ALL -> true
            MakeFilterCategory.CHANGED -> doc.section == ArtifactSection.CHANGED_TODAY
            MakeFilterCategory.PINNED -> doc.isPinned
            MakeFilterCategory.BRIEFS -> doc.category == ArtifactCategory.BRIEF
            MakeFilterCategory.FORECASTS -> doc.category == ArtifactCategory.FORECAST
            MakeFilterCategory.DRAFTS -> doc.category == ArtifactCategory.DRAFT || doc.category == ArtifactCategory.PROPOSAL
        }
        matchesQuery && matchesCat
    }

    val changedToday = filtered.filter { it.section == ArtifactSection.CHANGED_TODAY && !it.isPinned }
    val pinned = filtered.filter { it.isPinned || it.section == ArtifactSection.PINNED }

    Box(modifier = modifier.fillMaxSize().widthIn(max = 640.dp)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            ) {
                HeaderCircleButton(
                    onClick = onOpenDrawer,
                    contentDescription = "Open menu",
                    testTag = "make_menu_button",
                    modifier = Modifier.align(Alignment.TopStart),
                ) { HamburgerIcon(color = colors.textPrimary) }

                MascotOrb(
                    mood = uiState.mascotMood,
                    size = 64.dp,
                    onClick = onMascotClick,
                    modifier = Modifier.align(Alignment.TopCenter),
                )

                Row(
                    modifier = Modifier.align(Alignment.TopEnd),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HeaderCircleButton(
                        onClick = onToggleSearch,
                        contentDescription = "Search documents",
                        testTag = "make_search_button",
                        size = 40.dp,
                    ) {
                        Icon(if (uiState.isMakeSearchActive) HugeIcons.Cancel01 else HugeIcons.Search01, null, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                    }
                    AvatarInitialsButton(
                        initials = uiState.userDisplayName
                            .split(" ")
                            .filter { it.isNotBlank() }
                            .take(2)
                            .joinToString("") { it.take(1).uppercase() }
                            .ifBlank { "U" },
                        onClick = onToggleAccountMenu,
                    )
                }
            }

            // Compact real agent hubs strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    Triple("Device Hub", HugeIcons.Settings02, onOpenDeviceHub),
                    Triple("Routines", HugeIcons.Clock01, onOpenRoutines),
                    Triple("Action Log", HugeIcons.CheckList, onOpenActionHistory),
                ).forEach { (label, icon, onClick) ->
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                            .clickable(onClick = onClick)
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(icon, null, tint = colors.accent, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textPrimary, maxLines = 1)
                    }
                }
            }

            AnimatedVisibility(visible = uiState.isMakeSearchActive) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 4.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(HugeIcons.Search01, null, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (uiState.makeSearchQuery.isEmpty()) Text("Search documents...", style = MaterialTheme.typography.bodyMedium, color = colors.textTertiary)
                        BasicTextField(
                            value = uiState.makeSearchQuery,
                            onValueChange = onSearchChange,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                            singleLine = true,
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Category chips ribbon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MakeFilterCategory.entries.forEach { cat ->
                    val selected = uiState.makeFilterCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) colors.accentTint else colors.surfaceElevated)
                            .border(1.dp, if (selected) colors.accent else colors.border, RoundedCornerShape(14.dp))
                            .clickable { onSelectCategory(cat) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(cat.label, style = MaterialTheme.typography.labelSmall, color = if (selected) colors.accentTintText else colors.textSecondary)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                if (changedToday.isNotEmpty()) {
                    item(key = "section_changed") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            MakeSectionTitle("Changed today", changedToday.size)
                            TwoColumnArtifactGrid(changedToday, onOpenArtifact, onTogglePinArtifact)
                        }
                    }
                }
                if (pinned.isNotEmpty()) {
                    item(key = "section_pinned") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            MakeSectionTitle("Pinned", pinned.size)
                            TwoColumnArtifactGrid(pinned, onOpenArtifact, onTogglePinArtifact)
                        }
                    }
                }
                if (changedToday.isEmpty() && pinned.isEmpty()) {
                    item(key = "empty_make") {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                            Text("No documents match this filter.", style = MaterialTheme.typography.bodyMedium, color = colors.textTertiary)
                        }
                    }
                }
                item(key = "make_bottom_pad") { Spacer(modifier = Modifier.height(120.dp)) }
            }
        }

        // Terracotta circular "+" FAB opening the Template Gallery
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 92.dp)
                .size(56.dp)
                .shadow(12.dp, CircleShape, ambientColor = colors.accent.copy(alpha = 0.45f))
                .clip(CircleShape)
                .background(colors.accent)
                .clickable(role = Role.Button, onClick = onOpenTemplates)
                .semantics { contentDescription = "Create new document from template" }
                .testTag("make_fab_button"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(HugeIcons.Add01, null, tint = Color.White, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun MakeSectionTitle(title: String, count: Int) {
    val colors = DuetTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp), color = colors.textPrimary)
        Text(count.toString(), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp), color = colors.textSecondary)
    }
}

@Composable
private fun TwoColumnArtifactGrid(
    docs: List<ArtifactDoc>,
    onOpenArtifact: (ArtifactDoc) -> Unit,
    onTogglePin: (String) -> Unit,
) {
    val rows = docs.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        rows.forEach { rowDocs ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowDocs.forEach { doc ->
                    ArtifactCard(doc, { onOpenArtifact(doc) }, { onTogglePin(doc.id) }, Modifier.weight(1f))
                }
                if (rowDocs.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ArtifactCard(
    doc: ArtifactDoc,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    val borderColor = if (doc.hasCoralBorder) colors.accent else colors.border
    val borderWidth = if (doc.hasCoralBorder) 1.25.dp else 1.dp

    Column(
        modifier = modifier
            .height(172.dp)
            .then(
                if (!colors.isDark) {
                    Modifier.shadow(6.dp, RoundedCornerShape(18.dp), ambientColor = Color.Black.copy(alpha = 0.05f))
                } else {
                    Modifier
                },
            )
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceElevated)
            .border(borderWidth, borderColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag("artifact_card_${doc.id}"),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = doc.title,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 18.sp, lineHeight = 22.sp),
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onTogglePin)
                    .semantics { contentDescription = if (doc.isPinned) "Unpin" else "Pin" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (doc.isPinned) HugeIcons.PinFilled else HugeIcons.Pin,
                    contentDescription = null,
                    tint = if (doc.isPinned) colors.statusGreen else colors.textTertiary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(HugeIcons.File02, null, tint = colors.statusBlue, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(doc.subtitleTime, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = colors.textSecondary)
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (doc.category == ArtifactCategory.FORECAST) {
            // Actual miniature terracotta bar chart preview inside card!
            Row(
                modifier = Modifier.fillMaxWidth().height(42.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                listOf(0.45f, 0.62f, 0.78f, 1f).forEach { frac ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp * frac)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(Brush.verticalGradient(listOf(TerracottaSoft, TerracottaBright))),
                    )
                }
            }
        } else {
            Text(
                text = doc.previewBody.ifEmpty { "Ready for review and edits." },
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = colors.textSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        if (doc.badgeText != null) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.accentTint)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = doc.badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold),
                        color = colors.accentTintText,
                    )
                }
            }
        }
    }
}
