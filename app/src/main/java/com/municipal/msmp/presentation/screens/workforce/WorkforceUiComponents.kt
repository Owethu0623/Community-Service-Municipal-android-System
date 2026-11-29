package com.municipal.msmp.presentation.screens.workforce

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.AttendanceStatus
import com.municipal.msmp.domain.model.AvailabilityApprovalStatus
import com.municipal.msmp.domain.model.EmployeeAttendanceRecord
import com.municipal.msmp.domain.model.FieldTaskPriority
import com.municipal.msmp.domain.model.FieldTaskStatus
import com.municipal.msmp.domain.model.FieldTaskSummary
import com.municipal.msmp.domain.model.IntegratedMaintenanceJobItem
import com.municipal.msmp.domain.model.ShiftAssignmentStatus
import com.municipal.msmp.domain.model.WorkShiftStatus
import com.municipal.msmp.domain.model.WorkShiftSummary
import com.municipal.msmp.domain.model.WorkforceAvailabilityRecord
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.model.formatWorkforceTimestamp
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.SurfaceVariantGrey
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun WorkforcePrototypeBanner() {
    MsmpNoticeBanner(
        icon = Icons.Outlined.Info,
        title = "Local Prototype · Single-Device Workforce Persistence",
        message = "Shifts, attendance logs, absences, and field task updates are saved in local Room/SQLite on this phone and do not synchronise between separate devices. Sample records are labelled (Demo); Batch 5 maintenance jobs link directly without duplication.",
        containerColor = AccentBlueSurface,
        contentColor = NavyPrimary
    )
}

@Composable
fun WorkforceInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun WorkforceTagChip(
    label: String,
    backgroundColor: Color = SurfaceVariantGrey,
    textColor: Color = TextSecondary
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = backgroundColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun WorkShiftStatusBadge(status: WorkShiftStatus) {
    val (bg, fg) = when (status) {
        WorkShiftStatus.SCHEDULED -> AccentBlueSurface to NavyPrimary
        WorkShiftStatus.IN_PROGRESS -> WarningContainer to WarningAmber
        WorkShiftStatus.COMPLETED -> SuccessContainer to SuccessGreen
        WorkShiftStatus.CANCELLED -> ErrorContainer to ErrorRed
    }
    WorkforceTagChip(label = status.displayLabel, backgroundColor = bg, textColor = fg)
}

@Composable
fun FieldTaskPriorityBadge(priority: FieldTaskPriority) {
    val (bg, fg) = when (priority) {
        FieldTaskPriority.LOW -> SurfaceVariantGrey to TextSecondary
        FieldTaskPriority.MEDIUM -> AccentBlueSurface to NavyPrimary
        FieldTaskPriority.HIGH -> WarningContainer to WarningAmber
        FieldTaskPriority.URGENT -> ErrorContainer to ErrorRed
    }
    WorkforceTagChip(label = priority.displayLabel, backgroundColor = bg, textColor = fg)
}

@Composable
fun FieldTaskStatusBadge(status: FieldTaskStatus, isOverdue: Boolean = false) {
    val (bg, fg) = when {
        status == FieldTaskStatus.APPROVED_COMPLETED -> SuccessContainer to SuccessGreen
        status == FieldTaskStatus.CANCELLED || status == FieldTaskStatus.REWORK_REQUIRED -> ErrorContainer to ErrorRed
        isOverdue && !status.isTerminal -> ErrorContainer to ErrorRed
        status == FieldTaskStatus.COMPLETION_SUBMITTED -> WarningContainer to WarningAmber
        status == FieldTaskStatus.IN_PROGRESS || status == FieldTaskStatus.ACKNOWLEDGED -> AccentBlueSurface to NavyPrimary
        else -> SurfaceVariantGrey to TextSecondary
    }
    val text = if (isOverdue && !status.isTerminal) {
        "${status.displayLabel} · OVERDUE"
    } else {
        status.displayLabel
    }
    WorkforceTagChip(label = text, backgroundColor = bg, textColor = fg)
}

@Composable
fun AttendanceStatusBadge(status: AttendanceStatus) {
    val (bg, fg) = when (status) {
        AttendanceStatus.CLOCKED_IN, AttendanceStatus.PRESENT -> SuccessContainer to SuccessGreen
        AttendanceStatus.CLOCKED_OUT -> AccentBlueSurface to NavyPrimary
        AttendanceStatus.LATE -> WarningContainer to WarningAmber
        AttendanceStatus.ABSENT -> ErrorContainer to ErrorRed
        AttendanceStatus.APPROVED_ABSENCE -> SurfaceVariantGrey to TextSecondary
    }
    WorkforceTagChip(label = status.displayLabel, backgroundColor = bg, textColor = fg)
}

@Composable
fun AvailabilityStatusBadge(status: AvailabilityApprovalStatus) {
    val (bg, fg) = when (status) {
        AvailabilityApprovalStatus.PENDING -> WarningContainer to WarningAmber
        AvailabilityApprovalStatus.APPROVED -> SuccessContainer to SuccessGreen
        AvailabilityApprovalStatus.REJECTED -> ErrorContainer to ErrorRed
    }
    WorkforceTagChip(label = status.displayLabel, backgroundColor = bg, textColor = fg)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkShiftCard(
    shift: WorkShiftSummary,
    actorUserId: Long,
    canManageShifts: Boolean,
    onEditShift: (() -> Unit)? = null,
    onAssignEmployee: (() -> Unit)? = null,
    onAcknowledgeAssignment: ((Long) -> Unit)? = null,
    onCancelAssignment: ((Long) -> Unit)? = null
) {
    MsmpCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${shift.shiftCode} · ${shift.departmentName}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )
            WorkShiftStatusBadge(shift.shiftStatus)
        }
        Text(
            text = shift.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "${formatEpochDay(shift.shiftDateEpochDay)} · ${shift.timeWindowLabel} · ${shift.locationName}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        shift.supervisorName?.let { sup ->
            Text(
                text = "Supervisor: $sup",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
        if (shift.notes.isNotBlank()) {
            Text(
                text = shift.notes,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WorkforceTagChip("${shift.assignments.count { it.assignmentStatus.occupiesTimeSlot }} Assigned")
            if (shift.isDemonstrationData) {
                WorkforceTagChip("Demo", AccentBlueSurface, NavyPrimary)
            }
        }
        if (shift.assignments.isNotEmpty()) {
            HorizontalDivider()
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                shift.assignments.forEach { assignment ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${assignment.employeeName} (${assignment.assignedRole.displayLabel})",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Status: ${assignment.assignmentStatus.displayLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (assignment.employeeUserId == actorUserId &&
                                assignment.assignmentStatus == ShiftAssignmentStatus.SCHEDULED &&
                                onAcknowledgeAssignment != null
                            ) {
                                TextButton(onClick = { onAcknowledgeAssignment(assignment.shiftAssignmentId) }) {
                                    Text("Acknowledge")
                                }
                            }
                            if (canManageShifts &&
                                assignment.assignmentStatus.occupiesTimeSlot &&
                                onCancelAssignment != null
                            ) {
                                TextButton(onClick = { onCancelAssignment(assignment.shiftAssignmentId) }) {
                                    Text("Remove", color = ErrorRed)
                                }
                            }
                        }
                    }
                }
            }
        }
        if (canManageShifts && (onEditShift != null || onAssignEmployee != null)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                onAssignEmployee?.let { assignAction ->
                    MsmpOutlinedButton(
                        text = "Assign Staff",
                        onClick = assignAction,
                        modifier = Modifier.weight(1f)
                    )
                }
                onEditShift?.let { editAction ->
                    MsmpOutlinedButton(
                        text = "Edit Shift",
                        onClick = editAction,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FieldTaskCard(
    task: FieldTaskSummary,
    onClick: () -> Unit
) {
    MsmpCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${task.taskReference} · ${task.departmentName}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )
            FieldTaskPriorityBadge(task.priority)
        }
        Text(
            text = task.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "${task.locationDescription} · Due ${formatEpochDay(task.dueDateEpochDay)}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        val assigneeText = if (task.activeAssignedNames.isEmpty()) {
            "Unassigned"
        } else {
            task.activeAssignedNames.joinToString(", ")
        }
        Text(
            text = "Assigned: $assigneeText" +
                (if (task.requiredTeamLabel.isNotBlank()) " · Crew: ${task.requiredTeamLabel}" else ""),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        LinearProgressIndicator(
            progress = { (task.latestProgressPercentage.coerceIn(0, 100)) / 100f },
            modifier = Modifier.fillMaxWidth()
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FieldTaskStatusBadge(status = task.status, isOverdue = task.isOverdue)
            WorkforceTagChip(task.category.displayLabel)
            WorkforceTagChip("${task.latestProgressPercentage}% Complete")
            WorkforceTagChip("${task.evidenceCount} Evidence")
            task.linkedMaintenanceReference?.let { ref ->
                WorkforceTagChip("Linked $ref", AccentBlueSurface, NavyPrimary)
            }
            if (task.isDemonstrationData) {
                WorkforceTagChip("Demo", AccentBlueSurface, NavyPrimary)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IntegratedMaintenanceJobCard(
    job: IntegratedMaintenanceJobItem,
    onClick: () -> Unit
) {
    MsmpCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${job.requestReference} · ${job.categoryName}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )
            WorkforceTagChip("Batch 5 Maintenance", AccentBlueSurface, NavyPrimary)
        }
        Text(
            text = job.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "${job.departmentName} · ${job.addressSummary}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val statusBg = if (job.isOverdue) ErrorContainer else SurfaceVariantGrey
            val statusFg = if (job.isOverdue) ErrorRed else TextSecondary
            WorkforceTagChip(
                label = if (job.isOverdue) "${job.statusCode} · SLA OVERDUE" else job.statusCode,
                backgroundColor = statusBg,
                textColor = statusFg
            )
            WorkforceTagChip("Priority: ${job.priority}")
            WorkforceTagChip(job.assignedTechnicianName?.let { "Tech: $it" } ?: "Unassigned")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AttendanceRecordCard(
    record: EmployeeAttendanceRecord,
    canClockOut: Boolean,
    onClockOut: (() -> Unit)? = null
) {
    MsmpCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.employeeName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = formatEpochDay(record.attendanceDateEpochDay) +
                        (record.shiftCode?.let { " · Shift $it" } ?: " · Unlinked Shift"),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            AttendanceStatusBadge(record.attendanceStatus)
        }
        val clockInText = record.clockInEpochMillis?.let { formatWorkforceTimestamp(it) } ?: "Not clocked in"
        val clockOutText = record.clockOutEpochMillis?.let { formatWorkforceTimestamp(it) } ?: "Open"
        Text(
            text = "In: $clockInText · Out: $clockOutText",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        if (record.reasonNote.isNotBlank()) {
            Text(
                text = "Note: ${record.reasonNote}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (record.isLocalPrototypeRecord) {
                WorkforceTagChip("Local Prototype Record", AccentBlueSurface, NavyPrimary)
            }
            if (record.isDemonstrationData) {
                WorkforceTagChip("Demo", AccentBlueSurface, NavyPrimary)
            }
            WorkforceTagChip("Logged by ${record.recordedByName}")
        }
        if (canClockOut && record.clockOutEpochMillis == null && onClockOut != null) {
            MsmpOutlinedButton(
                text = "Clock Out Now (Local)",
                onClick = onClockOut,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AvailabilityRecordCard(
    record: WorkforceAvailabilityRecord,
    canDecide: Boolean,
    actorUserId: Long,
    onApprove: (() -> Unit)? = null,
    onReject: (() -> Unit)? = null
) {
    MsmpCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${record.employeeName} · ${record.availabilityType.displayLabel}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${formatEpochDay(record.startDateEpochDay)} to ${formatEpochDay(record.endDateEpochDay)}" +
                        (record.departmentName?.let { " · $it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            AvailabilityStatusBadge(record.approvalStatus)
        }
        Text(
            text = record.reason,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            record.approvedByName?.let { approver ->
                WorkforceTagChip("Decided by $approver")
            }
            if (record.isDemonstrationData) {
                WorkforceTagChip("Demo", AccentBlueSurface, NavyPrimary)
            }
        }
        if (canDecide &&
            record.approvalStatus == AvailabilityApprovalStatus.PENDING &&
            record.employeeUserId != actorUserId
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                onApprove?.let { approveAction ->
                    MsmpOutlinedButton(
                        text = "Approve",
                        onClick = approveAction,
                        modifier = Modifier.weight(1f)
                    )
                }
                onReject?.let { rejectAction ->
                    MsmpOutlinedButton(
                        text = "Reject",
                        onClick = rejectAction,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
