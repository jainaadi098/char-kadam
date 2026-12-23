package com.charkadam.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.charkadam.data.local.entity.DomainEntity
import com.charkadam.data.local.entity.TaskEntity
import com.charkadam.data.local.entity.TaskStatus
import com.charkadam.data.local.model.DomainProgress
import com.charkadam.ui.theme.PresetDomainColors
import com.charkadam.ui.theme.parseHexColor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

private enum class ManageSection(val label: String) {
    DOMAINS("Domains"),
    TASKS("Tasks")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageScreen(
    domains: List<DomainEntity>,
    domainProgress: List<DomainProgress>,
    tasksByDomain: Map<Long, List<TaskEntity>>,
    onAddDomain: (name: String, colorHex: String) -> Unit,
    onUpdateDomain: (domainId: Long, name: String, colorHex: String) -> Unit,
    onDeleteDomain: (DomainEntity) -> Unit,
    onAddTask: (domainId: Long, title: String, deadline: String?) -> Unit,
    onAddTasksBulk: (domainId: Long, rawTitles: String) -> Unit,
    onUpdateTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by rememberSaveable { mutableStateOf(ManageSection.DOMAINS) }
    var selectedDomainFilterId by rememberSaveable { mutableStateOf<Long?>(null) }

    var showDomainDialog by remember { mutableStateOf(false) }
    var editingDomain by remember { mutableStateOf<DomainEntity?>(null) }
    var deletingDomain by remember { mutableStateOf<DomainEntity?>(null) }
    var groupAddDomain by remember { mutableStateOf<DomainEntity?>(null) }

    var showTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var deletingTask by remember { mutableStateOf<TaskEntity?>(null) }

    val progressById = remember(domainProgress) { domainProgress.associateBy { it.id } }
    val domainsById = remember(domains) { domains.associateBy { it.id } }

    // Keep filter valid if selected domain is deleted
    val activeFilterId = selectedDomainFilterId?.takeIf { it in domainsById }
    val visibleTasks = remember(tasksByDomain, activeFilterId, domains) {
        if (activeFilterId != null) {
            tasksByDomain[activeFilterId].orEmpty()
        } else {
            domains.flatMap { domain -> tasksByDomain[domain.id].orEmpty() }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Manage",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Add, rename, recolor, move, or delete your Domains and Tasks",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ManageSection.entries.forEachIndexed { index, section ->
                    SegmentedButton(
                        selected = selectedSection == section,
                        onClick = { selectedSection = section },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = ManageSection.entries.size
                        ),
                        label = { Text(section.label) }
                    )
                }
            }

            when (selectedSection) {
                ManageSection.DOMAINS -> {
                    if (domains.isEmpty()) {
                        ManageEmptyCard(
                            title = "No domains yet",
                            subtitle = "Tap + below to create your first subject or skill.",
                            actionLabel = "Add Domain",
                            onAction = {
                                editingDomain = null
                                showDomainDialog = true
                            }
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 84.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(items = domains, key = { it.id }) { domain ->
                                val stats = progressById[domain.id]
                                ManageDomainCard(
                                    domain = domain,
                                    completedCount = stats?.completedTasks ?: 0,
                                    totalCount = stats?.totalTasks ?: 0,
                                    onGroupAdd = { groupAddDomain = domain },
                                    onEdit = {
                                        editingDomain = domain
                                        showDomainDialog = true
                                    },
                                    onDelete = { deletingDomain = domain }
                                )
                            }
                        }
                    }
                }

                ManageSection.TASKS -> {
                    if (domains.isEmpty()) {
                        ManageEmptyCard(
                            title = "Create a Domain first",
                            subtitle = "Tasks belong inside a Domain. Switch to Domains to add one.",
                            actionLabel = "Go to Domains",
                            onAction = { selectedSection = ManageSection.DOMAINS }
                        )
                    } else {
                        // Domain filter chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = activeFilterId == null,
                                onClick = { selectedDomainFilterId = null },
                                label = { Text("All") }
                            )
                            domains.forEach { domain ->
                                val color = parseHexColor(domain.colorHex)
                                FilterChip(
                                    selected = activeFilterId == domain.id,
                                    onClick = {
                                        selectedDomainFilterId =
                                            if (activeFilterId == domain.id) null else domain.id
                                    },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                        )
                                    },
                                    label = { Text(domain.name) }
                                )
                            }
                        }

                        if (visibleTasks.isEmpty()) {
                            ManageEmptyCard(
                                title = "No tasks found",
                                subtitle = "Tap + below to add a task with an optional deadline.",
                                actionLabel = "Add Task",
                                onAction = {
                                    editingTask = null
                                    showTaskDialog = true
                                }
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 84.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(items = visibleTasks, key = { it.id }) { task ->
                                    val domain = domainsById[task.domainId]
                                    ManageTaskCard(
                                        task = task,
                                        domainName = domain?.name ?: "Unknown",
                                        domainColor = parseHexColor(
                                            domain?.colorHex ?: DomainEntity.DEFAULT_COLOR_HEX
                                        ),
                                        onToggle = { onToggleTask(task) },
                                        onEdit = {
                                            editingTask = task
                                            showTaskDialog = true
                                        },
                                        onDelete = { deletingTask = task }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val showFab = selectedSection == ManageSection.DOMAINS || domains.isNotEmpty()
        if (showFab) {
            FloatingActionButton(
                onClick = {
                    if (selectedSection == ManageSection.DOMAINS) {
                        editingDomain = null
                        showDomainDialog = true
                    } else {
                        editingTask = null
                        showTaskDialog = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = if (selectedSection == ManageSection.DOMAINS) {
                        "Add Domain"
                    } else {
                        "Add Task"
                    }
                )
            }
        }
    }

    if (showDomainDialog) {
        DomainEditorDialog(
            initialDomain = editingDomain,
            onDismiss = {
                showDomainDialog = false
                editingDomain = null
            },
            onSave = { name, colorHex ->
                val target = editingDomain
                if (target == null) {
                    onAddDomain(name, colorHex)
                } else {
                    onUpdateDomain(target.id, name, colorHex)
                }
                showDomainDialog = false
                editingDomain = null
            }
        )
    }

    deletingDomain?.let { domain ->
        val taskCount = progressById[domain.id]?.totalTasks ?: 0
        AlertDialog(
            onDismissRequest = { deletingDomain = null },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Delete \"${domain.name}\"?") },
            text = {
                Text(
                    if (taskCount > 0) {
                        "This will permanently delete this domain and all $taskCount linked task${if (taskCount == 1) "" else "s"}."
                    } else {
                        "This will permanently delete this domain."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDomain(domain)
                        deletingDomain = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingDomain = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showTaskDialog && domains.isNotEmpty()) {
        TaskEditorDialog(
            domains = domains,
            defaultDomainId = editingTask?.domainId ?: activeFilterId ?: domains.first().id,
            initialTask = editingTask,
            onDismiss = {
                showTaskDialog = false
                editingTask = null
            },
            onSave = { domainId, title, deadline ->
                val target = editingTask
                if (target == null) {
                    onAddTask(domainId, title, deadline)
                } else {
                    onUpdateTask(
                        target.copy(
                            domainId = domainId,
                            title = title,
                            deadline = deadline
                        )
                    )
                }
                showTaskDialog = false
                editingTask = null
            }
        )
    }

    deletingTask?.let { task ->
        AlertDialog(
            onDismissRequest = { deletingTask = null },
            title = { Text("Delete task?") },
            text = { Text("Remove \"${task.title}\" permanently?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTask(task)
                        deletingTask = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingTask = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    groupAddDomain?.let { domain ->
        GroupAddTasksDialog(
            domain = domain,
            onDismiss = { groupAddDomain = null },
            onSave = { rawLines ->
                onAddTasksBulk(domain.id, rawLines)
                groupAddDomain = null
            }
        )
    }
}

@Composable
private fun ManageDomainCard(
    domain: DomainEntity,
    completedCount: Int,
    totalCount: Int,
    onGroupAdd: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val accentColor = parseHexColor(domain.colorHex)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(38.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = domain.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$completedCount/$totalCount tasks completed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onGroupAdd) {
                Icon(
                    imageVector = Icons.Rounded.PlaylistAdd,
                    contentDescription = "Group add tasks",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit domain",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Delete domain",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun ManageTaskCard(
    task: TaskEntity,
    domainName: String,
    domainColor: Color,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isCompleted = task.status == TaskStatus.MASTERED

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = domainColor,
                    checkmarkColor = Color.White
                )
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = domainColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = domainName,
                            style = MaterialTheme.typography.labelSmall,
                            color = domainColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (task.deadline != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = formatDeadlineLabel(task.deadline),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit task",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Delete task",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun DomainEditorDialog(
    initialDomain: DomainEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, colorHex: String) -> Unit
) {
    var name by remember(initialDomain) { mutableStateOf(initialDomain?.name.orEmpty()) }
    var selectedColorHex by remember(initialDomain) {
        mutableStateOf(initialDomain?.colorHex ?: DomainEntity.DEFAULT_COLOR_HEX)
    }
    var showNameError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialDomain == null) "New Domain" else "Edit Domain") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (showNameError && it.isNotBlank()) showNameError = false
                    },
                    label = { Text("Domain name") },
                    placeholder = { Text("e.g., DSA, System Design, Physics") },
                    singleLine = true,
                    isError = showNameError,
                    supportingText = if (showNameError) {
                        { Text("Please enter a domain name") }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Color",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    PresetDomainColors.chunked(5).forEach { rowColors ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            rowColors.forEach { hex ->
                                val swatchColor = parseHexColor(hex)
                                val isSelected = selectedColorHex.equals(hex, ignoreCase = true)

                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .then(
                                            if (isSelected) {
                                                Modifier.border(
                                                    width = 3.dp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    shape = CircleShape
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable { selectedColorHex = hex },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected color",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isEmpty()) {
                        showNameError = true
                    } else {
                        onSave(trimmed, selectedColorHex)
                    }
                }
            ) {
                Text(if (initialDomain == null) "Add" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskEditorDialog(
    domains: List<DomainEntity>,
    defaultDomainId: Long,
    initialTask: TaskEntity?,
    onDismiss: () -> Unit,
    onSave: (domainId: Long, title: String, deadline: String?) -> Unit
) {
    var title by remember(initialTask) { mutableStateOf(initialTask?.title.orEmpty()) }
    var selectedDomainId by remember(initialTask, defaultDomainId) {
        mutableStateOf(defaultDomainId)
    }
    var deadline by remember(initialTask) { mutableStateOf(initialTask?.deadline) }
    var showTitleError by remember { mutableStateOf(false) }
    var domainDropdownExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedDomain = domains.find { it.id == selectedDomainId } ?: domains.first()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialTask == null) "New Task" else "Edit Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (showTitleError && it.isNotBlank()) showTitleError = false
                    },
                    label = { Text("Task title") },
                    placeholder = { Text("e.g., Revise Binary Trees") },
                    singleLine = true,
                    isError = showTitleError,
                    supportingText = if (showTitleError) {
                        { Text("Please enter a task title") }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )

                // Domain selector (also moves task to another domain when editing)
                ExposedDropdownMenuBox(
                    expanded = domainDropdownExpanded,
                    onExpandedChange = { domainDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedDomain.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Domain") },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(parseHexColor(selectedDomain.colorHex))
                            )
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = domainDropdownExpanded
                            )
                        },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = domainDropdownExpanded,
                        onDismissRequest = { domainDropdownExpanded = false }
                    ) {
                        domains.forEach { domain ->
                            DropdownMenuItem(
                                text = { Text(domain.name) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(parseHexColor(domain.colorHex))
                                    )
                                },
                                onClick = {
                                    selectedDomainId = domain.id
                                    domainDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Optional deadline field backed by Material 3 DatePickerDialog
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = deadline?.let(::formatDeadlineLabel) ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Deadline (optional)") },
                        placeholder = { Text("Tap to pick a date") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Event,
                                contentDescription = null
                            )
                        },
                        trailingIcon = if (deadline != null) {
                            {
                                IconButton(onClick = { deadline = null }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear deadline"
                                    )
                                }
                            }
                        } else null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    // Transparent clickable overlay opens the picker without stealing focus
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(end = if (deadline != null) 48.dp else 0.dp)
                            .clickable { showDatePicker = true }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = title.trim()
                    if (trimmed.isEmpty()) {
                        showTitleError = true
                    } else {
                        onSave(selectedDomain.id, trimmed, deadline)
                    }
                }
            ) {
                Text(if (initialTask == null) "Add" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showDatePicker) {
        val initialMillis = deadline?.let {
            try {
                LocalDate.parse(it).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            } catch (_: DateTimeParseException) {
                null
            }
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            deadline = picked.toString()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun GroupAddTasksDialog(
    domain: DomainEntity,
    onDismiss: () -> Unit,
    onSave: (rawTitles: String) -> Unit
) {
    var rawText by remember(domain) { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val parsedCount = remember(rawText) {
        rawText.lines().count { it.trim().isNotEmpty() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Group Add to ${domain.name}",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Paste or type one task per line. Each line will be inserted as its own task.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = rawText,
                    onValueChange = {
                        rawText = it
                        if (showError && it.isNotBlank()) showError = false
                    },
                    label = { Text("Tasks (one per line)") },
                    placeholder = {
                        Text("Arrays\nStrings\nHashing\nTwo Pointers")
                    },
                    minLines = 5,
                    maxLines = 10,
                    isError = showError,
                    supportingText = {
                        Text(
                            if (showError) {
                                "Please enter at least one task"
                            } else {
                                "$parsedCount task${if (parsedCount == 1) "" else "s"} ready to add"
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (parsedCount == 0) {
                        showError = true
                    } else {
                        onSave(rawText)
                    }
                }
            ) {
                Text(if (parsedCount > 0) "Add $parsedCount" else "Add Tasks")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ManageEmptyCard(
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

private fun formatDeadlineLabel(isoDate: String): String =
    try {
        LocalDate.parse(isoDate).format(
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
        )
    } catch (_: DateTimeParseException) {
        isoDate
    }
