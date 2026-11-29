package com.municipal.msmp.presentation.screens.workforce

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
import com.municipal.msmp.domain.model.ShiftCrewRole
import com.municipal.msmp.domain.model.WorkShiftStatus
import com.municipal.msmp.domain.model.WorkShiftSummary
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
import java.time.LocalDate

@Composable
fun ShiftSchedulingScreen(
    viewModel: ShiftSchedulingViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var editingShift by remember { mutableStateOf<WorkShiftSummary?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var assignTargetShift by remember { mutableStateOf<WorkShiftSummary?>(null) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Shift Scheduling & Roster",
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (uiState.canManageShifts) {
                FloatingActionButton(
                    onClick = {
                        editingShift = null
                        showCreateDialog = true
                    },
                    containerColor = NavyPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Create Shift")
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
                        title = "Schedule Updated",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Schedule Conflict / Validation",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = !uiState.myShiftsOnly,
                            onClick = { viewModel.toggleMyShiftsOnly(false) },
                            label = { Text("All Shifts (${uiState.shifts.size})") }
                        )
                        FilterChip(
                            selected = uiState.myShiftsOnly,
                            onClick = { viewModel.toggleMyShiftsOnly(true) },
                            label = { Text("My Shifts") }
                        )
                    }

                    val displayed = uiState.displayedShifts
                    if (displayed.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No shifts match the selected view.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    } else {
                        displayed.forEach { shift ->
                            WorkShiftCard(
                                shift = shift,
                                actorUserId = uiState.actor?.userId ?: -1L,
                                canManageShifts = uiState.canManageShifts,
                                onEditShift = {
                                    editingShift = shift
                                    showCreateDialog = true
                                },
                                onAssignEmployee = { assignTargetShift = shift },
                                onAcknowledgeAssignment = { viewModel.acknowledgeShiftAssignment(it) },
                                onCancelAssignment = { viewModel.cancelShiftAssignment(it) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        ShiftEditorDialog(
            existingShift = editingShift,
            departments = uiState.departments,
            employees = uiState.employees,
            onDismiss = { showCreateDialog = false },
            onSave = { title, deptId, location, dateEpoch, startMin, endMin, supId, status, notes ->
                viewModel.saveShift(
                    shiftId = editingShift?.shiftId,
                    title = title,
                    departmentId = deptId,
                    locationName = location,
                    shiftDateEpochDay = dateEpoch,
                    startMinutesOfDay = startMin,
                    endMinutesOfDay = endMin,
                    supervisorUserId = supId,
                    shiftStatus = status,
                    notes = notes
                )
                showCreateDialog = false
            }
        )
    }

    assignTargetShift?.let { targetShift ->
        AssignEmployeeToShiftDialog(
            shift = targetShift,
            employees = uiState.employees,
            onDismiss = { assignTargetShift = null },
            onAssign = { employeeId, role, notes ->
                viewModel.assignEmployee(
                    shiftId = targetShift.shiftId,
                    employeeUserId = employeeId,
                    crewRole = role,
                    notes = notes
                )
                assignTargetShift = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShiftEditorDialog(
    existingShift: WorkShiftSummary?,
    departments: List<WorkforceDepartmentOption>,
    employees: List<WorkforceEmployeeOption>,
    onDismiss: () -> Unit,
    onSave: (String, Long, String, Long, Int, Int, Long?, WorkShiftStatus, String) -> Unit
) {
    val today = LocalDate.now().toEpochDay()
    var title by remember { mutableStateOf(existingShift?.title ?: "") }
    var location by remember { mutableStateOf(existingShift?.locationName ?: "") }
    var dateOffsetText by remember {
        mutableStateOf(
            ((existingShift?.shiftDateEpochDay ?: today) - today).toString()
        )
    }
    var startTimeText by remember {
        mutableStateOf(
            existingShift?.let {
                String.format("%02d:%02d", it.startMinutesOfDay / 60, it.startMinutesOfDay % 60)
            } ?: "08:00"
        )
    }
    var endTimeText by remember {
        mutableStateOf(
            existingShift?.let {
                String.format("%02d:%02d", it.endMinutesOfDay / 60, it.endMinutesOfDay % 60)
            } ?: "16:30"
        )
    }
    var selectedDept by remember {
        mutableStateOf(
            departments.firstOrNull { it.departmentId == existingShift?.departmentId }
                ?: departments.firstOrNull()
        )
    }
    var deptExpanded by remember { mutableStateOf(false) }

    var selectedSup by remember {
        mutableStateOf(employees.firstOrNull { it.userId == existingShift?.supervisorUserId })
    }
    var supExpanded by remember { mutableStateOf(false) }

    var selectedStatus by remember {
        mutableStateOf(existingShift?.shiftStatus ?: WorkShiftStatus.SCHEDULED)
    }
    var statusExpanded by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf(existingShift?.notes ?: "") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existingShift == null) "Schedule Work Shift" else "Edit ${existingShift.shiftCode}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                localError?.let { err ->
                    Text(err, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                }
                WorkforceInputField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Shift Title",
                    placeholder = "e.g. Morning Water Reticulation Crew"
                )
                ExposedDropdownMenuBox(expanded = deptExpanded, onExpandedChange = { deptExpanded = it }) {
                    OutlinedTextField(
                        value = selectedDept?.name ?: "Select Department",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Department") },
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
                    label = "Depot / Work Location",
                    placeholder = "e.g. Northern Depot"
                )
                val parsedOffset = dateOffsetText.toLongOrNull() ?: 0L
                WorkforceInputField(
                    value = dateOffsetText,
                    onValueChange = { dateOffsetText = it },
                    label = "Days From Today (Date: ${formatEpochDay(today + parsedOffset)})",
                    keyboardType = KeyboardType.Number
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WorkforceInputField(
                        value = startTimeText,
                        onValueChange = { startTimeText = it },
                        label = "Start (HH:mm)",
                        modifier = Modifier.weight(1f)
                    )
                    WorkforceInputField(
                        value = endTimeText,
                        onValueChange = { endTimeText = it },
                        label = "End (HH:mm)",
                        modifier = Modifier.weight(1f)
                    )
                }
                ExposedDropdownMenuBox(expanded = supExpanded, onExpandedChange = { supExpanded = it }) {
                    OutlinedTextField(
                        value = selectedSup?.fullName ?: "Optional Shift Supervisor",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Shift Supervisor") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = supExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = supExpanded, onDismissRequest = { supExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("None") },
                            onClick = {
                                selectedSup = null
                                supExpanded = false
                            }
                        )
                        employees.forEach { emp ->
                            DropdownMenuItem(
                                text = { Text("${emp.fullName} (${emp.roleCode})") },
                                onClick = {
                                    selectedSup = emp
                                    supExpanded = false
                                }
                            )
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = statusExpanded, onExpandedChange = { statusExpanded = it }) {
                    OutlinedTextField(
                        value = selectedStatus.displayLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Shift Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                        WorkShiftStatus.entries.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st.displayLabel) },
                                onClick = {
                                    selectedStatus = st
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }
                WorkforceInputField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Roster Notes",
                    singleLine = false,
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val deptId = selectedDept?.departmentId
                val startMins = parseHhMm(startTimeText)
                val endMins = parseHhMm(endTimeText)
                val dayOffset = dateOffsetText.trim().toLongOrNull()
                if (deptId == null) {
                    localError = "Please select a municipal department."
                    return@TextButton
                }
                if (dayOffset == null) {
                    localError = "Enter a valid day offset (0 for today, 1 for tomorrow)."
                    return@TextButton
                }
                if (startMins == null || endMins == null) {
                    localError = "Use 24-hour HH:mm times (e.g. 07:30 and 15:30)."
                    return@TextButton
                }
                onSave(
                    title,
                    deptId,
                    location,
                    today + dayOffset,
                    startMins,
                    endMins,
                    selectedSup?.userId,
                    selectedStatus,
                    notes
                )
            }) {
                Text("Save Shift", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssignEmployeeToShiftDialog(
    shift: WorkShiftSummary,
    employees: List<WorkforceEmployeeOption>,
    onDismiss: () -> Unit,
    onAssign: (Long, ShiftCrewRole, String) -> Unit
) {
    var selectedEmployee by remember { mutableStateOf(employees.firstOrNull()) }
    var empExpanded by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf(ShiftCrewRole.CREW_MEMBER) }
    var roleExpanded by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign Employee to ${shift.shiftCode}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${formatEpochDay(shift.shiftDateEpochDay)} · ${shift.timeWindowLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NavyPrimary
                )
                ExposedDropdownMenuBox(expanded = empExpanded, onExpandedChange = { empExpanded = it }) {
                    OutlinedTextField(
                        value = selectedEmployee?.let { "${it.fullName} (${it.departmentName})" } ?: "Select Employee",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Employee") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = empExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = empExpanded, onDismissRequest = { empExpanded = false }) {
                        employees.forEach { emp ->
                            DropdownMenuItem(
                                text = { Text("${emp.fullName} · ${emp.roleCode} (${emp.departmentName})") },
                                onClick = {
                                    selectedEmployee = emp
                                    empExpanded = false
                                }
                            )
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = roleExpanded, onExpandedChange = { roleExpanded = it }) {
                    OutlinedTextField(
                        value = selectedRole.displayLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Crew Role") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = roleExpanded, onDismissRequest = { roleExpanded = false }) {
                        ShiftCrewRole.entries.forEach { role ->
                            DropdownMenuItem(
                                text = { Text(role.displayLabel) },
                                onClick = {
                                    selectedRole = role
                                    roleExpanded = false
                                }
                            )
                        }
                    }
                }
                WorkforceInputField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Assignment Notes",
                    singleLine = false,
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = selectedEmployee != null,
                onClick = {
                    selectedEmployee?.let { onAssign(it.userId, selectedRole, notes) }
                }
            ) {
                Text("Assign Crew", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun parseHhMm(input: String): Int? {
    val parts = input.trim().split(":")
    if (parts.size != 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    if (h == 24 && m == 0) return 24 * 60
    if (h !in 0..23 || m !in 0..59) return null
    return h * 60 + m
}
