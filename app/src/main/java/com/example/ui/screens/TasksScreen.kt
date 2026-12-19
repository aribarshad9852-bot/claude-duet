package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DuetUiState
import com.example.model.TaskFilterTab
import com.example.model.TaskItem
import com.example.model.TaskSortOrder
import com.example.model.TaskStatus
import com.example.model.TaskStatusFilter
import com.example.ui.components.HamburgerIcon
import com.example.ui.components.HeaderCircleButton
import com.example.ui.components.HugeIcons
import com.example.ui.components.MascotOrb
import com.example.ui.components.SlackGlyph
import com.example.ui.components.TaskSquareCheckbox
import com.example.ui.components.TaskStatusRing
import com.example.ui.components.TasksTopRightPill
import com.example.ui.theme.DuetTheme

@Composable
fun TasksScreen(
    uiState: DuetUiState,
    onOpenDrawer: () -> Unit,
    onToggleAccountMenu: () -> Unit,
    onOpenConnectors: () -> Unit,
    onMascotClick: () -> Unit,
    onTaskClick: (TaskItem) -> Unit,
    onToggleDarkTaskResolved: (String) -> Unit,
    onToggleLightTaskResolved: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onStartSuggestedTask: () -> Unit,
    onDismissSuggestedTask: () -> Unit,
    onAddTask: (String) -> Unit,
    onSelectChannelFilter: (String) -> Unit,
    onSelectLightFilter: (TaskFilterTab) -> Unit,
    onSelectStatusFilter: (TaskStatusFilter) -> Unit,
    onToggleImportant: () -> Unit,
    onToggleSuggested: () -> Unit,
    onToggleResolved: () -> Unit,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCycleSort: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenNewTaskForm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    if (colors.isDark) {
        DarkVideoTasksScreen(
            uiState = uiState,
            onOpenDrawer = onOpenDrawer,
            onToggleAccountMenu = onToggleAccountMenu,
            onOpenConnectors = onOpenConnectors,
            onTaskClick = onTaskClick,
            onToggleDarkTaskResolved = onToggleDarkTaskResolved,
            onDeleteTask = onDeleteTask,
            onStartSuggestedTask = onStartSuggestedTask,
            onDismissSuggestedTask = onDismissSuggestedTask,
            onAddTask = onAddTask,
            onSelectChannelFilter = onSelectChannelFilter,
            onSelectStatusFilter = onSelectStatusFilter,
            onToggleImportant = onToggleImportant,
            onToggleSuggested = onToggleSuggested,
            onToggleSearch = onToggleSearch,
            onSearchQueryChange = onSearchQueryChange,
            onCycleSort = onCycleSort,
            onOpenVoice = onOpenVoice,
            onOpenNewTaskForm = onOpenNewTaskForm,
            modifier = modifier,
        )
    } else {
        LightScreenshotTasksScreen(
            uiState = uiState,
            onOpenDrawer = onOpenDrawer,
            onMascotClick = onMascotClick,
            onTaskClick = onTaskClick,
            onToggleLightTaskResolved = onToggleLightTaskResolved,
            onDeleteTask = onDeleteTask,
            onSelectLightFilter = onSelectLightFilter,
            onToggleResolved = onToggleResolved,
            onToggleSearch = onToggleSearch,
            onSearchQueryChange = onSearchQueryChange,
            onCycleSort = onCycleSort,
            onOpenNewTaskForm = onOpenNewTaskForm,
            modifier = modifier,
        )
    }
}

@Composable
private fun DarkVideoTasksScreen(
    uiState: DuetUiState,
    onOpenDrawer: () -> Unit,
    onToggleAccountMenu: () -> Unit,
    onOpenConnectors: () -> Unit,
    onTaskClick: (TaskItem) -> Unit,
    onToggleDarkTaskResolved: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onStartSuggestedTask: () -> Unit,
    onDismissSuggestedTask: () -> Unit,
    onAddTask: (String) -> Unit,
    onSelectChannelFilter: (String) -> Unit,
    onSelectStatusFilter: (TaskStatusFilter) -> Unit,
    onToggleImportant: () -> Unit,
    onToggleSuggested: () -> Unit,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCycleSort: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenNewTaskForm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    var addTaskText by remember { mutableStateOf("") }
    var channelDropdownOpen by remember { mutableStateOf(false) }

    val query = uiState.searchQuery.trim().lowercase()
    val filteredImportant = remember(uiState.darkTasks, query, uiState.taskSortOrder, uiState.taskStatusFilter) {
        val list = uiState.darkTasks
            .filter { !it.isSuggested }
            .filter {
                when (uiState.taskStatusFilter) {
                    TaskStatusFilter.ALL -> !it.isResolved
                    TaskStatusFilter.REVIEW -> it.status == TaskStatus.READY_FOR_REVIEW && !it.isResolved
                    TaskStatusFilter.INPUT -> it.status == TaskStatus.NEEDS_INPUT && !it.isResolved
                    TaskStatusFilter.WORKING -> it.status == TaskStatus.WORKING && !it.isResolved
                    TaskStatusFilter.DONE -> it.isResolved
                }
            }
            .filter { query.isEmpty() || it.title.lowercase().contains(query) || it.detail.lowercase().contains(query) }
        when (uiState.taskSortOrder) {
            TaskSortOrder.PRIORITY -> list.sortedBy { it.priorityScore }
            TaskSortOrder.TITLE -> list.sortedBy { it.title }
            TaskSortOrder.RECENT -> list
        }
    }
    val filteredSuggested = remember(uiState.darkTasks, query, uiState.taskStatusFilter) {
        if (uiState.taskStatusFilter != TaskStatusFilter.ALL) emptyList()
        else uiState.darkTasks.filter { it.isSuggested }.filter {
            query.isEmpty() || it.title.lowercase().contains(query) || it.detail.lowercase().contains(query)
        }
    }

    val channelLabel = when (uiState.selectedChannelId) {
        "everything" -> "All channels"
        else -> uiState.channels.find { it.id == uiState.selectedChannelId }?.name ?: "All channels"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
        ) {
            HeaderCircleButton(
                onClick = onOpenDrawer,
                contentDescription = "Open menu",
                testTag = "tasks_menu_button",
                modifier = Modifier.align(Alignment.CenterStart),
            ) { HamburgerIcon(color = colors.textPrimary) }

            Text(
                text = "Tasks",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                color = colors.textPrimary,
                modifier = Modifier.align(Alignment.Center),
            )

            TasksTopRightPill(
                initials = "MR",
                onGridClick = onOpenConnectors,
                onAvatarClick = onToggleAccountMenu,
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }

        // Filter row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { channelDropdownOpen = true }
                        .padding(vertical = 6.dp, horizontal = 2.dp)
                        .testTag("tasks_channel_filter"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (uiState.selectedChannelId == "meeting_prep") "All channels" else channelLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(HugeIcons.ArrowDown01, null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(
                    expanded = channelDropdownOpen,
                    onDismissRequest = { channelDropdownOpen = false },
                    modifier = Modifier.background(colors.surfaceElevated),
                ) {
                    DropdownMenuItem(
                        text = { Text("All channels", color = colors.textPrimary) },
                        onClick = { onSelectChannelFilter("everything"); channelDropdownOpen = false },
                    )
                    uiState.channels.filter { it.id != "everything" }.forEach { ch ->
                        DropdownMenuItem(
                            text = { Text(ch.name, color = colors.textPrimary) },
                            onClick = { onSelectChannelFilter(ch.id); channelDropdownOpen = false },
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconControl(HugeIcons.Add01, "New task", "tasks_add_form_button", onOpenNewTaskForm)
                IconControl(if (uiState.isSearchActive) HugeIcons.Cancel01 else HugeIcons.Search01, "Search tasks", "tasks_search_button", onToggleSearch)
                IconControl(
                    HugeIcons.FilterHorizontal,
                    "Sort: ${uiState.taskSortOrder.label}",
                    "tasks_sort_button",
                    onCycleSort,
                    tint = if (uiState.taskSortOrder != TaskSortOrder.PRIORITY) colors.accent else colors.textSecondary,
                )
            }
        }

        // Compact status filter pills ribbon
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TaskStatusFilter.entries.forEach { filter ->
                val selected = uiState.taskStatusFilter == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) colors.accentTint else colors.surfaceElevated)
                        .border(1.dp, if (selected) colors.accent else colors.border, RoundedCornerShape(14.dp))
                        .clickable { onSelectStatusFilter(filter) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = filter.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) colors.accentTintText else colors.textSecondary,
                    )
                }
            }
        }

        AnimatedVisibility(visible = uiState.isSearchActive) {
            SearchBarInput(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        ) {
            item(key = "header_important") {
                SectionChevronHeader(
                    title = if (uiState.taskStatusFilter == TaskStatusFilter.DONE) "Completed" else "Important",
                    count = filteredImportant.size,
                    expanded = uiState.isImportantExpanded,
                    onClick = onToggleImportant,
                )
            }
            if (uiState.isImportantExpanded) {
                if (filteredImportant.isEmpty()) {
                    item(key = "empty_tasks") {
                        Text(
                            text = "All clear in this view.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textTertiary,
                            modifier = Modifier.padding(vertical = 18.dp),
                        )
                    }
                } else {
                    items(filteredImportant, key = { it.id }) { task ->
                        DarkTaskRow(
                            task = task,
                            onClick = { onTaskClick(task) },
                            onToggleComplete = { onToggleDarkTaskResolved(task.id) },
                            onDelete = { onDeleteTask(task.id) },
                        )
                    }
                }
            }

            if (filteredSuggested.isNotEmpty()) {
                item(key = "spacer_mid") { Spacer(modifier = Modifier.height(16.dp)) }
                item(key = "header_suggested") {
                    SectionChevronHeader(
                        title = "Suggested",
                        count = filteredSuggested.size,
                        expanded = uiState.isSuggestedExpanded,
                        onClick = onToggleSuggested,
                    )
                }
                if (uiState.isSuggestedExpanded) {
                    items(filteredSuggested, key = { it.id }) { task ->
                        SuggestedTaskRow(
                            task = task,
                            onStart = onStartSuggestedTask,
                            onDismiss = onDismissSuggestedTask,
                        )
                    }
                }
            }
        }

        // Floating "Add a task..." composer pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 86.dp)
                .height(54.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(colors.surfaceElevated)
                .border(1.dp, colors.border, RoundedCornerShape(28.dp))
                .padding(start = 18.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (addTaskText.isEmpty()) {
                    Text("Add a task...", style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
                }
                BasicTextField(
                    value = addTaskText,
                    onValueChange = { addTaskText = it },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                    singleLine = true,
                    cursorBrush = SolidColor(colors.accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (addTaskText.isNotBlank()) {
                                onAddTask(addTaskText.trim())
                                addTaskText = ""
                            }
                        },
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_task_input"),
                )
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (addTaskText.isNotBlank()) colors.accent else colors.primaryButtonBg)
                    .clickable(role = Role.Button) {
                        if (addTaskText.isNotBlank()) {
                            onAddTask(addTaskText.trim())
                            addTaskText = ""
                        } else {
                            onOpenVoice()
                        }
                    }
                    .semantics { contentDescription = if (addTaskText.isNotBlank()) "Add task" else "Voice add task" }
                    .testTag("add_task_action_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (addTaskText.isNotBlank()) HugeIcons.Sent else HugeIcons.AudioWave01,
                    contentDescription = null,
                    tint = if (addTaskText.isNotBlank()) Color.White else colors.primaryButtonText,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

@Composable
private fun IconControl(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    testTag: String,
    onClick: () -> Unit,
    tint: Color? = null,
) {
    val colors = DuetTheme.colors
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(38.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description }
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = tint ?: colors.textSecondary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SectionChevronHeader(title: String, count: Int, expanded: Boolean, onClick: () -> Unit) {
    val colors = DuetTheme.colors
    val rotation by animateFloatAsState(if (expanded) 0f else -90f, label = "chevron_rot")
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("$title · $count", style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(HugeIcons.ArrowDown01, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp).rotate(rotation))
    }
}

@Composable
private fun DarkTaskRow(
    task: TaskItem,
    onClick: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = DuetTheme.colors
    val statusColor = when (task.status) {
        TaskStatus.READY_FOR_REVIEW -> colors.statusGreen
        TaskStatus.NEEDS_INPUT -> colors.statusAmber
        TaskStatus.WORKING -> colors.statusBlue
        TaskStatus.RESOLVED -> colors.statusGreen
        else -> colors.textSecondary
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
            .testTag("task_row_${task.id}"),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .clickable(role = Role.Checkbox, onClick = onToggleComplete)
                .padding(2.dp),
        ) {
            TaskStatusRing(status = task.status)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.5.sp,
                        textDecoration = if (task.isResolved) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    color = if (task.isResolved) colors.textSecondary else colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(task.timestamp, style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp), color = colors.textSecondary)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = statusColor, fontWeight = FontWeight.Medium)) { append(task.status.label) }
                    withStyle(SpanStyle(color = colors.textSecondary)) { append(" · ${task.detail}") }
                },
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(30.dp)
                .clip(CircleShape)
                .clickable(onClick = onDelete),
            contentAlignment = Alignment.Center,
        ) {
            Icon(HugeIcons.Delete02, "Delete task", tint = colors.textTertiary, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun SuggestedTaskRow(
    task: TaskItem,
    onStart: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuetTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp).testTag("suggested_task_${task.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SlackGlyph(size = 20.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(task.title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp), color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(2.dp))
            Text(task.detail, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp), color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(32.dp)
                .clip(CircleShape)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Icon(HugeIcons.Cancel01, "Dismiss suggestion", tint = colors.textTertiary, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .height(34.dp)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(17.dp))
                .background(colors.primaryButtonBg)
                .clickable(role = Role.Button, onClick = onStart)
                .padding(horizontal = 16.dp)
                .testTag("suggested_start_button"),
            contentAlignment = Alignment.Center,
        ) {
            Text("Start", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = colors.primaryButtonText)
        }
    }
}

@Composable
private fun LightScreenshotTasksScreen(
    uiState: DuetUiState,
    onOpenDrawer: () -> Unit,
    onMascotClick: () -> Unit,
    onTaskClick: (TaskItem) -> Unit,
    onToggleLightTaskResolved: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onSelectLightFilter: (TaskFilterTab) -> Unit,
    onToggleResolved: () -> Unit,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCycleSort: () -> Unit,
    onOpenNewTaskForm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    val query = uiState.searchQuery.trim().lowercase()
    val matching = remember(uiState.lightTasks, uiState.selectedLightFilter, query, uiState.taskSortOrder) {
        val base = uiState.lightTasks.filter {
            query.isEmpty() || it.title.lowercase().contains(query) || it.detail.lowercase().contains(query)
        }
        when (uiState.taskSortOrder) {
            TaskSortOrder.PRIORITY -> base.sortedBy { it.priorityScore }
            TaskSortOrder.TITLE -> base.sortedBy { it.title }
            TaskSortOrder.RECENT -> base
        }
    }

    val activeItems = matching.filter { !it.isResolved && (if (uiState.selectedLightFilter == TaskFilterTab.ACTIVE) !it.isUpNext else it.isUpNext) }
    val readyGroup = activeItems.filter { it.status == TaskStatus.READY_FOR_REVIEW }
    val needsInputGroup = activeItems.filter { it.status == TaskStatus.NEEDS_INPUT }
    val workingGroup = activeItems.filter { it.status == TaskStatus.WORKING }
    val resolvedGroup = matching.filter { it.isResolved }

    Box(modifier = modifier.fillMaxSize().widthIn(max = 640.dp)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
                HeaderCircleButton(onClick = onOpenDrawer, contentDescription = "Open menu", testTag = "light_tasks_menu", modifier = Modifier.align(Alignment.TopStart)) {
                    HamburgerIcon(color = colors.textPrimary, threeLines = true)
                }
                MascotOrb(mood = uiState.mascotMood, size = 70.dp, onClick = onMascotClick, modifier = Modifier.align(Alignment.TopCenter))
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    TaskFilterTab.entries.forEach { tab ->
                        val selected = uiState.selectedLightFilter == tab
                        Column(
                            modifier = Modifier
                                .clickable { onSelectLightFilter(tab) }
                                .padding(vertical = 4.dp)
                                .testTag("filter_tab_${tab.name.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 18.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                ),
                                color = if (selected) colors.textPrimary else colors.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(if (selected) 2.dp else 4.dp))
                            if (selected) {
                                Box(modifier = Modifier.width(24.dp).height(2.dp).clip(RoundedCornerShape(1.dp)).background(colors.textPrimary))
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconControl(
                        HugeIcons.Sorting05,
                        "Sort tasks",
                        "light_sort_button",
                        onCycleSort,
                        tint = if (uiState.taskSortOrder != TaskSortOrder.PRIORITY) colors.accent else colors.textSecondary,
                    )
                    IconControl(if (uiState.isSearchActive) HugeIcons.Cancel01 else HugeIcons.Search01, "Search tasks", "light_search_button", onToggleSearch)
                }
            }

            AnimatedVisibility(visible = uiState.isSearchActive) {
                SearchBarInput(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchQueryChange,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp),
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 6.dp, bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (readyGroup.isNotEmpty()) {
                    item(key = "grp_ready") { LightGroupHeader("Ready for review", readyGroup.size) }
                    items(readyGroup, key = { it.id }) { task ->
                        LightTaskRow(task, { onTaskClick(task) }, { onToggleLightTaskResolved(task.id) }, { onDeleteTask(task.id) })
                    }
                }
                if (needsInputGroup.isNotEmpty()) {
                    item(key = "grp_needs") { Spacer(modifier = Modifier.height(10.dp)); LightGroupHeader("Needs input", needsInputGroup.size) }
                    items(needsInputGroup, key = { it.id }) { task ->
                        LightTaskRow(task, { onTaskClick(task) }, { onToggleLightTaskResolved(task.id) }, { onDeleteTask(task.id) })
                    }
                }
                if (workingGroup.isNotEmpty()) {
                    item(key = "grp_working") { Spacer(modifier = Modifier.height(10.dp)); LightGroupHeader("Working", workingGroup.size) }
                    items(workingGroup, key = { it.id }) { task ->
                        LightTaskRow(task, { onTaskClick(task) }, { onToggleLightTaskResolved(task.id) }, { onDeleteTask(task.id) })
                    }
                }
                item(key = "grp_resolved") {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = colors.divider)
                    Spacer(modifier = Modifier.height(6.dp))
                    val rot by animateFloatAsState(if (uiState.isResolvedExpanded) 180f else 0f, label = "res_rot")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onToggleResolved)
                            .padding(vertical = 10.dp)
                            .testTag("resolved_section_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (uiState.isResolvedExpanded) "Resolved ${resolvedGroup.size}" else "Resolved",
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                            color = colors.textSecondary,
                        )
                        Icon(HugeIcons.ArrowDown01, null, tint = colors.textSecondary, modifier = Modifier.size(20.dp).rotate(rot))
                    }
                }
                item(key = "resolved_items") {
                    AnimatedVisibility(visible = uiState.isResolvedExpanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                        Column {
                            resolvedGroup.forEach { task ->
                                LightTaskRow(task, { onTaskClick(task) }, { onToggleLightTaskResolved(task.id) }, { onDeleteTask(task.id) })
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 22.dp, bottom = 96.dp)
                .size(56.dp)
                .shadow(12.dp, CircleShape, ambientColor = colors.accent.copy(alpha = 0.4f))
                .clip(CircleShape)
                .background(colors.accent)
                .clickable(role = Role.Button, onClick = onOpenNewTaskForm)
                .semantics { contentDescription = "Create new task" }
                .testTag("light_tasks_fab"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(HugeIcons.Add01, null, tint = Color.White, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun LightGroupHeader(title: String, count: Int) {
    val colors = DuetTheme.colors
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = colors.textSecondary, fontWeight = FontWeight.Medium)) { append(title) }
            withStyle(SpanStyle(color = colors.textTertiary, fontWeight = FontWeight.Normal)) { append("  $count") }
        },
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
        modifier = Modifier.padding(vertical = 8.dp),
    )
}

@Composable
private fun LightTaskRow(
    task: TaskItem,
    onClick: () -> Unit,
    onToggleChecked: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = DuetTheme.colors
    val statusColor = when (task.status) {
        TaskStatus.READY_FOR_REVIEW, TaskStatus.RESOLVED -> colors.statusGreen
        TaskStatus.NEEDS_INPUT -> colors.statusAmber
        TaskStatus.WORKING -> colors.statusBlue
        else -> colors.textSecondary
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
            .testTag("light_task_row_${task.id}"),
        verticalAlignment = Alignment.Top,
    ) {
        Box(modifier = Modifier.padding(top = 1.dp)) {
            TaskSquareCheckbox(checked = task.isResolved, onToggle = onToggleChecked)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.5.sp,
                    textDecoration = if (task.isResolved) TextDecoration.LineThrough else TextDecoration.None,
                ),
                color = if (task.isResolved) colors.textSecondary else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = statusColor, fontWeight = FontWeight.Medium)) { append(task.status.label) }
                    withStyle(SpanStyle(color = colors.textSecondary)) { append(" · ${task.detail}") }
                },
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (task.isResolved) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center,
            ) {
                Icon(HugeIcons.Delete02, "Delete task", tint = colors.textTertiary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun SearchBarInput(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuetTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(HugeIcons.Search01, null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) Text("Search tasks...", style = MaterialTheme.typography.bodyMedium, color = colors.textTertiary)
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                singleLine = true,
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
