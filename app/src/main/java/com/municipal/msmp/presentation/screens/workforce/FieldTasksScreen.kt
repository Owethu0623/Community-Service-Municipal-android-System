package com.municipal.msmp.presentation.screens.workforce

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.FieldTaskCategory
import com.municipal.msmp.domain.model.FieldTaskPriority
import com.municipal.msmp.domain.model.IntegratedMaintenanceJobItem
import com.municipal.msmp.domain.model.WorkforceDepartmentOption
import com.municipal.msmp.domain.model.WorkforceEmployeeOption
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import java.time.LocalDate

@Composable
fun FieldTasksScreen(
    viewModel: FieldTasksViewModel,
    onOpenFieldTaskDetail: (Long) -> Unit,
    onOpenIntegratedMaintenanceJob: (IntegratedMaintenanceJobItem) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Field Tasks & Operations",
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (uiState.canCreateOrSupervise) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = NavyPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Create Field Task")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 920.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WorkforcePrototypeBanner()

                uiState.feedbackMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Field Task Dispatched",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation / Dispatch Error",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    WorkforceInputField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::updateSearchQuery,
                        label = "Search by reference, title, department, or location"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FieldTaskFilterMode.entries.forEach { mode ->
                            FilterChip(
                                selected = uiState.filterMode == mode,
                                onClick = { viewModel.selectFilterMode(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }

                    Text(
                        text = "Field Operations Tasks (${uiState.filteredTasks.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )

                    val filtered = uiState.filteredTasks
                    if (filtered.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No field tasks match the current search or filter.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    } else {
                        filtered.forEach { task ->
                            FieldTaskCard(
                                task = task,
                                onClick = { onOpenFieldTaskDetail(task.taskId) }
                            )
                        }
                    }

                    Text(
                        text = "Integrated Batch 5 Maintenance Work Orders (${uiState.maintenanceJobs.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    Text(
                        text = "Live maintenance jobs are read directly from Batch 5 without creating duplicate task rows. Tap any job to open its Batch 5 workflow screen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    if (uiState.maintenanceJobs.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No maintenance work orders queued in Batch 5.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    } else {
                        uiState.maintenanceJobs.forEach { job ->
                            IntegratedMaintenanceJobCard(
                                job = job,
                                onClick = { onOpenIntegratedMaintenanceJob(job) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateFieldTaskDialog(
            departments = uiState.departments,
            employees = uiState.employees,
            onDismiss = { showCreateDialog = false },
            onCreate = { ref, title, desc, deptId, location, priority, dueDay, category, teamLabel, assigneeId ->
                viewModel.createFieldTask(
                    taskReference = ref.ifBlank { null },
                    title = title,
                    description = desc,
                    departmentId = deptId,
                    locationDescription = location,
                    priority = priority,
                    dueDateEpochDay = dueDay,
                    category = category,
                    requiredTeamLabel = teamLabel,
                    initialAssigneeUserId = assigneeId
                )
                showCreateDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateFieldTaskDialog(
    departments: List<WorkforceDepartmentOption>,
    employees: List<WorkforceEmployeeOption>,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Long, String, FieldTaskPriority, Long, FieldTaskCategory, String, Long?) -> Unit
) {
    val today = LocalDate.now().toEpochDay()
    var taskReference by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var teamLabel by remember { mutableStateOf("Field Operations Crew") }
    var dueOffsetText by remember { mutableStateOf("1") }

    var selectedDept by remember { mutableStateOf(departments.firstOrNull()) }
    var deptExpanded by remember { mutableStateOf(false) }

    var selectedPriority by remember { mutableStateOf(FieldTaskPriority.MEDIUM) }
    var priorityExpanded by remember { mutableStateOf(false) }

    var selectedCategory by remember { mutableStateOf(FieldTaskCategory.FIELD_INSPECTION) }
    var categoryExpanded by remember { mutableStateOf(false) }

    var selectedAssignee by remember { mutableStateOf<WorkforceEmployeeOption?>(null) }
    var assigneeExpanded by remember { mutableStateOf(false) }

    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Dispatch Field Task") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                localError?.let { err ->
                    Text(err, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                }
                WorkforceInputField(
                    value = taskReference,
                    onValueChange = { taskReference = it },
                    label = "Unique Reference (Optional, auto-generated if blank)",
                    placeholder = "e.g. FLD-2026-014"
                )
                WorkforceInputField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Task Title",
                    placeholder = "e.g. Inspect Zone 4 Booster Station"
                )
                WorkforceInputField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Scope & Field Instructions",
                    singleLine = false,
                    minLines = 2
                )
                ExposedDropdownMenuBox(expanded = deptExpanded, onExpandedChange = { deptExpanded = it }) {
                    OutlinedTextField(
                        value = selectedDept?.name ?: "Select Department",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Responsible Department") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = deptExpanded, onDismissRequest = { deptExpanded = false }) {
                        departments.forEach { dept ->
                            DropdownMenuItem(
                                text = { Text(dept.name) },
                                onClick = {
                                    selectedDept = dept
                                    deptExpanded = false
                                }
                            )
                        }
                    }
                }
                WorkforceInputField(
                    value = location,
                    onValueChange = { location = it },
                    label = "Site / Street / Ward Location",
                    placeholder = "e.g. Ward 7 · Main Feeder Valve"
                )
                ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = it }) {
                    OutlinedTextField(
                        value = selectedCategory.displayLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Task Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                        FieldTaskCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.displayLabel) },
                                onClick = {
                                    selectedCategory = cat
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = priorityExpanded, onExpandedChange = { priorityExpanded = it }) {
                    OutlinedTextField(
                        value = selectedPriority.displayLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Priority") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = priorityExpanded, onDismissRequest = { priorityExpanded = false }) {
                        FieldTaskPriority.entries.forEach { pri ->
                            DropdownMenuItem(
                                text = { Text(pri.displayLabel) },
                                onClick = {
                                    selectedPriority = pri
                                    priorityExpanded = false
                                }
                            )
                        }
                    }
                }
                val parsedDueOffset = dueOffsetText.toLongOrNull() ?: 1L
                WorkforceInputField(
                    value = dueOffsetText,
                    onValueChange = { dueOffsetText = it },
                    label = "Due In +Days (${formatEpochDay(today + parsedDueOffset)})",
                    keyboardType = KeyboardType.Number
                )
                WorkforceInputField(
                    value = teamLabel,
                    onValueChange = { teamLabel = it },
                    label = "Crew / Team Label"
                )
                ExposedDropdownMenuBox(expanded = assigneeExpanded, onExpandedChange = { assigneeExpanded = it }) {
                    OutlinedTextField(
                        value = selectedAssignee?.let { "${it.fullName} (${it.departmentName})" }
                            ?: "Leave Unassigned",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Initial Assignee (Optional)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = assigneeExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = assigneeExpanded, onDismissRequest = { assigneeExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Leave Unassigned") },
                            onClick = {
                                selectedAssignee = null
                                assigneeExpanded = false
                            }
                        )
                        employees.forEach { emp ->
                            DropdownMenuItem(
                                text = { Text("${emp.fullName} · ${emp.roleCode} (${emp.departmentName})") },
                                onClick = {
                                    selectedAssignee = emp
                                    assigneeExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val dept = selectedDept
                val dueOff = dueOffsetText.trim().toLongOrNull()
                if (dept == null) {
                    localError = "Please select a department."
                    return@TextButton
                }
                if (dueOff == null) {
                    localError = "Enter a valid numeric day offset for the due date."
                    return@TextButton
                }
                onCreate(
                    taskReference.trim(),
                    title,
                    description,
                    dept.departmentId,
                    location,
                    selectedPriority,
                    today + dueOff,
                    selectedCategory,
                    teamLabel,
                    selectedAssignee?.userId
                )
            }) {
                Text("Create Task", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
