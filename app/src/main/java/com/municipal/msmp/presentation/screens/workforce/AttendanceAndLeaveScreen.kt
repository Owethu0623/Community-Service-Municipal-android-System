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
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.AttendanceStatus
import com.municipal.msmp.domain.model.AvailabilityApprovalStatus
import com.municipal.msmp.domain.model.AvailabilityType
import com.municipal.msmp.domain.model.WorkShiftSummary
import com.municipal.msmp.domain.model.WorkforceDepartmentOption
import com.municipal.msmp.domain.model.WorkforceEmployeeOption
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceAndLeaveScreen(
    viewModel: AttendanceAndLeaveViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSupervisorAttendanceDialog by remember { mutableStateOf(false) }
    var showAvailabilityDialog by remember { mutableStateOf(false) }

    var selectedClockShift by remember { mutableStateOf<WorkShiftSummary?>(null) }
    var clockShiftExpanded by remember { mutableStateOf(false) }
    var clockNote by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Attendance & Leave",
                onNavigateBack = onNavigateBack
            )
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
                        title = "Attendance / Availability Saved",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation Error",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = { Text("Attendance Logs (${uiState.attendanceRecords.size})") }
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = { Text("Absences & Leave (${uiState.availabilityRecords.size})") }
                    )
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (selectedTab == 0) {
                    val actorId = uiState.actor?.userId ?: -1L
                    MsmpCard {
                        Text(
                            text = "Local Prototype Self Clock-In",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Records local shift attendance on this device only (prototype mode).",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                        ExposedDropdownMenuBox(
                            expanded = clockShiftExpanded,
                            onExpandedChange = { clockShiftExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedClockShift?.let { "${it.shiftCode} · ${it.title}" }
                                    ?: "Optional Shift Link",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Linked Shift") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = clockShiftExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = clockShiftExpanded,
                                onDismissRequest = { clockShiftExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("No Specific Shift") },
                                    onClick = {
                                        selectedClockShift = null
                                        clockShiftExpanded = false
                                    }
                                )
                                uiState.shifts.forEach { shift ->
                                    DropdownMenuItem(
                                        text = { Text("${shift.shiftCode} (${shift.timeWindowLabel})") },
                                        onClick = {
                                            selectedClockShift = shift
                                            clockShiftExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        WorkforceInputField(
                            value = clockNote,
                            onValueChange = { clockNote = it },
                            label = "Optional Shift Check-In Note"
                        )
                        MsmpPrimaryButton(
                            text = "Clock In Now (Local Prototype)",
                            onClick = {
                                viewModel.performClockInSelf(selectedClockShift?.shiftId, clockNote)
                                clockNote = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (uiState.canManageAttendanceAndLeave) {
                            MsmpOutlinedButton(
                                text = "Supervisor: Log Team Attendance / Absence / Lateness",
                                onClick = { showSupervisorAttendanceDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (uiState.attendanceRecords.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No local prototype attendance logs recorded yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    } else {
                        uiState.attendanceRecords.forEach { record ->
                            AttendanceRecordCard(
                                record = record,
                                canClockOut = record.employeeUserId == actorId || uiState.canManageAttendanceAndLeave,
                                onClockOut = { viewModel.clockOutSelf(record.attendanceId) }
                            )
                        }
                    }
                } else {
                    MsmpPrimaryButton(
                        text = if (uiState.canManageAttendanceAndLeave) {
                            "Record Leave / Approved Absence / Training"
                        } else {
                            "Submit Leave / Absence Request"
                        },
                        onClick = { showAvailabilityDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (uiState.availabilityRecords.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No workforce availability or absence entries recorded yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    } else {
                        uiState.availabilityRecords.forEach { record ->
                            AvailabilityRecordCard(
                                record = record,
                                canDecide = uiState.canManageAttendanceAndLeave,
                                actorUserId = uiState.actor?.userId ?: -1L,
                                onApprove = {
                                    viewModel.decideAvailability(
                                        record.availabilityId,
                                        AvailabilityApprovalStatus.APPROVED
                                    )
                                },
                                onReject = {
                                    viewModel.decideAvailability(
                                        record.availabilityId,
                                        AvailabilityApprovalStatus.REJECTED
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSupervisorAttendanceDialog) {
        SupervisorAttendanceDialog(
            employees = uiState.employees,
            shifts = uiState.shifts,
            onDismiss = { showSupervisorAttendanceDialog = false },
            onSave = { empId, shiftId, dateEpoch, status, reason ->
                viewModel.recordTeamAttendance(empId, shiftId, dateEpoch, status, reason)
                showSupervisorAttendanceDialog = false
            }
        )
    }

    if (showAvailabilityDialog) {
        SubmitAvailabilityDialog(
            actorUserId = uiState.actor?.userId ?: -1L,
            canManage = uiState.canManageAttendanceAndLeave,
            employees = uiState.employees,
            departments = uiState.departments,
            onDismiss = { showAvailabilityDialog = false },
            onSubmit = { empId, deptId, startDay, endDay, type, reason, autoApprove ->
                viewModel.submitAbsenceOrAvailability(
                    employeeUserId = empId,
                    departmentId = deptId,
                    startDateEpochDay = startDay,
                    endDateEpochDay = endDay,
                    availabilityType = type,
                    reason = reason,
                    autoApproveIfManager = autoApprove
                )
                showAvailabilityDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SupervisorAttendanceDialog(
    employees: List<WorkforceEmployeeOption>,
    shifts: List<WorkShiftSummary>,
    onDismiss: () -> Unit,
    onSave: (Long, Long?, Long, AttendanceStatus, String) -> Unit
) {
    val today = LocalDate.now().toEpochDay()
    var selectedEmployee by remember { mutableStateOf(employees.firstOrNull()) }
    var empExpanded by remember { mutableStateOf(false) }
    var selectedShift by remember { mutableStateOf<WorkShiftSummary?>(null) }
    var shiftExpanded by remember { mutableStateOf(false) }
    var selectedStatus by remember { mutableStateOf(AttendanceStatus.LATE) }
    var statusExpanded by remember { mutableStateOf(false) }
    var dateOffsetText by remember { mutableStateOf("0") }
    var reasonNote by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Team Attendance (Local Prototype)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExposedDropdownMenuBox(expanded = empExpanded, onExpandedChange = { empExpanded = it }) {
                    OutlinedTextField(
                        value = selectedEmployee?.fullName ?: "Select Employee",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Employee") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = empExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = empExpanded, onDismissRequest = { empExpanded = false }) {
                        employees.forEach { emp ->
                            DropdownMenuItem(
                                text = { Text("${emp.fullName} (${emp.departmentName})") },
                                onClick = {
                                    selectedEmployee = emp
                                    empExpanded = false
                                }
                            )
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = shiftExpanded, onExpandedChange = { shiftExpanded = it }) {
                    OutlinedTextField(
                        value = selectedShift?.shiftCode ?: "Optional Shift",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Shift") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = shiftExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = shiftExpanded, onDismissRequest = { shiftExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Unlinked") },
                            onClick = {
                                selectedShift = null
                                shiftExpanded = false
                            }
                        )
                        shifts.forEach { sh ->
                            DropdownMenuItem(
                                text = { Text("${sh.shiftCode} · ${sh.title}") },
                                onClick = {
                                    selectedShift = sh
                                    shiftExpanded = false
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
                        label = { Text("Attendance Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                        AttendanceStatus.entries.forEach { st ->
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
                val offset = dateOffsetText.toLongOrNull() ?: 0L
                WorkforceInputField(
                    value = dateOffsetText,
                    onValueChange = { dateOffsetText = it },
                    label = "Days From Today (${formatEpochDay(today + offset)})",
                    keyboardType = KeyboardType.Number
                )
                WorkforceInputField(
                    value = reasonNote,
                    onValueChange = { reasonNote = it },
                    label = "Absence / Lateness Reason or Note",
                    singleLine = false,
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = selectedEmployee != null,
                onClick = {
                    val emp = selectedEmployee ?: return@TextButton
                    val offset = dateOffsetText.toLongOrNull() ?: 0L
                    onSave(emp.userId, selectedShift?.shiftId, today + offset, selectedStatus, reasonNote)
                }
            ) {
                Text("Save Log", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubmitAvailabilityDialog(
    actorUserId: Long,
    canManage: Boolean,
    employees: List<WorkforceEmployeeOption>,
    departments: List<WorkforceDepartmentOption>,
    onDismiss: () -> Unit,
    onSubmit: (Long, Long?, Long, Long, AvailabilityType, String, Boolean) -> Unit
) {
    val today = LocalDate.now().toEpochDay()
    var selectedEmployee by remember {
        mutableStateOf(employees.firstOrNull { it.userId == actorUserId } ?: employees.firstOrNull())
    }
    var empExpanded by remember { mutableStateOf(false) }
    var selectedDept by remember { mutableStateOf(departments.firstOrNull()) }
    var deptExpanded by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf(AvailabilityType.APPROVED_LEAVE) }
    var typeExpanded by remember { mutableStateOf(false) }
    var startOffsetText by remember { mutableStateOf("1") }
    var endOffsetText by remember { mutableStateOf("2") }
    var reason by remember { mutableStateOf("") }
    var autoApprove by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Absence / Availability Notice") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (canManage) {
                    ExposedDropdownMenuBox(expanded = empExpanded, onExpandedChange = { empExpanded = it }) {
                        OutlinedTextField(
                            value = selectedEmployee?.fullName ?: "Select Employee",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Employee") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = empExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = empExpanded, onDismissRequest = { empExpanded = false }) {
                            employees.forEach { emp ->
                                DropdownMenuItem(
                                    text = { Text("${emp.fullName} (${emp.departmentName})") },
                                    onClick = {
                                        selectedEmployee = emp
                                        empExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = deptExpanded, onExpandedChange = { deptExpanded = it }) {
                    OutlinedTextField(
                        value = selectedDept?.name ?: "Department",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Department") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = deptExpanded, onDismissRequest = { deptExpanded = false }) {
                        departments.forEach { d ->
                            DropdownMenuItem(
                                text = { Text(d.name) },
                                onClick = {
                                    selectedDept = d
                                    deptExpanded = false
                                }
                            )
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = it }) {
                    OutlinedTextField(
                        value = selectedType.displayLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Availability / Absence Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                        AvailabilityType.entries.forEach { t ->
                            DropdownMenuItem(
                                text = { Text(t.displayLabel) },
                                onClick = {
                                    selectedType = t
                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }
                val sOff = startOffsetText.toLongOrNull() ?: 1L
                val eOff = endOffsetText.toLongOrNull() ?: 2L
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WorkforceInputField(
                        value = startOffsetText,
                        onValueChange = { startOffsetText = it },
                        label = "Start +Days (${formatEpochDay(today + sOff)})",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    WorkforceInputField(
                        value = endOffsetText,
                        onValueChange = { endOffsetText = it },
                        label = "End +Days (${formatEpochDay(today + eOff)})",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }
                WorkforceInputField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = "Reason / Details",
                    singleLine = false,
                    minLines = 2
                )
                if (canManage && selectedEmployee?.userId != actorUserId) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = autoApprove, onCheckedChange = { autoApprove = it })
                        Text("Approve immediately (blocks overlapping shift assignment)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val empId = if (canManage) (selectedEmployee?.userId ?: actorUserId) else actorUserId
                    val sDay = today + (startOffsetText.toLongOrNull() ?: 0L)
                    val eDay = today + (endOffsetText.toLongOrNull() ?: 0L)
                    onSubmit(empId, selectedDept?.departmentId, sDay, eDay, selectedType, reason, autoApprove)
                }
            ) {
                Text("Submit", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
