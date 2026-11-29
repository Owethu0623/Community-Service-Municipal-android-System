package com.municipal.msmp.presentation.screens.workforce

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.municipal.msmp.domain.model.FieldTaskEvidenceType
import com.municipal.msmp.domain.model.FieldTaskStatus
import com.municipal.msmp.domain.model.WorkforceEmployeeOption
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.model.formatWorkforceTimestamp
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FieldTaskDetailScreen(
    viewModel: FieldTaskDetailViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showAcknowledgeDialog by remember { mutableStateOf(false) }
    var showStartDialog by remember { mutableStateOf(false) }
    var showProgressDialog by remember { mutableStateOf(false) }
    var showEvidenceDialog by remember { mutableStateOf(false) }
    var showCompletionDialog by remember { mutableStateOf(false) }
    var showReassignDialog by remember { mutableStateOf(false) }
    var showSupervisorNoteDialog by remember { mutableStateOf(false) }
    var reviewApproveTarget by remember { mutableStateOf<Boolean?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.attachEvidenceFromUri(uri)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Field Task Execution & Supervision",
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
                        title = "Field Record Saved",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation / Supervision Rule",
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
                } else if (!uiState.hasAccess || uiState.detail == null) {
                    MsmpCard {
                        Text(
                            text = if (!uiState.hasAccess) "Employee access required." else "Field task record not found.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                } else {
                    val detail = uiState.detail!!
                    val task = detail.summary

                    MsmpCard {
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
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = task.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Location: ${task.locationDescription} · Due: ${formatEpochDay(task.dueDateEpochDay)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        if (task.requiredTeamLabel.isNotBlank()) {
                            Text(
                                text = "Crew / Team: ${task.requiredTeamLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        val activeAssignees = if (task.activeAssignedNames.isEmpty()) {
                            "Unassigned"
                        } else {
                            task.activeAssignedNames.joinToString(", ")
                        }
                        Text(
                            text = "Active Assignee(s): $activeAssignees",
                            style = MaterialTheme.typography.labelSmall,
                            color = NavyPrimary,
                            fontWeight = FontWeight.Medium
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
                            task.linkedMaintenanceReference?.let { ref ->
                                WorkforceTagChip("Maintenance Ref $ref", AccentBlueSurface, NavyPrimary)
                            }
                            if (task.isDemonstrationData) {
                                WorkforceTagChip("Demo", AccentBlueSurface, NavyPrimary)
                            }
                        }
                        task.materialsUsedSummary?.takeIf { it.isNotBlank() }?.let { mats ->
                            Text(
                                text = "Materials Logged: $mats",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        task.completionSummary?.takeIf { it.isNotBlank() }?.let { summaryText ->
                            Text(
                                text = "Completion Report: $summaryText",
                                style = MaterialTheme.typography.bodySmall,
                                color = NavyPrimary
                            )
                        }
                        task.supervisorReviewNotes?.takeIf { it.isNotBlank() }?.let { reviewNote ->
                            Text(
                                text = "Supervisor Review (${task.reviewedByName ?: "Supervisor"}): $reviewNote",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (task.status == FieldTaskStatus.REWORK_REQUIRED) ErrorRed else SuccessGreen
                            )
                        }
                    }

                    if (uiState.canOperateTask && !task.status.isTerminal && task.status != FieldTaskStatus.UNASSIGNED) {
                        MsmpCard {
                            Text(
                                text = "Field Crew Actions",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (task.status == FieldTaskStatus.ASSIGNED || task.status == FieldTaskStatus.REWORK_REQUIRED) {
                                    MsmpOutlinedButton(
                                        text = "Acknowledge",
                                        onClick = { showAcknowledgeDialog = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (task.status == FieldTaskStatus.ASSIGNED ||
                                    task.status == FieldTaskStatus.ACKNOWLEDGED ||
                                    task.status == FieldTaskStatus.REWORK_REQUIRED
                                ) {
                                    MsmpPrimaryButton(
                                        text = "Start Work",
                                        onClick = { showStartDialog = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            if (task.status != FieldTaskStatus.COMPLETION_SUBMITTED) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MsmpOutlinedButton(
                                        text = "Log Progress & Materials",
                                        onClick = { showProgressDialog = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                    MsmpOutlinedButton(
                                        text = "Add Photo / Evidence",
                                        onClick = { showEvidenceDialog = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            if (task.status == FieldTaskStatus.ACKNOWLEDGED ||
                                task.status == FieldTaskStatus.IN_PROGRESS ||
                                task.status == FieldTaskStatus.REWORK_REQUIRED
                            ) {
                                MsmpPrimaryButton(
                                    text = "Submit Completion Report",
                                    onClick = { showCompletionDialog = true },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    if (uiState.canSupervise) {
                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Supervisory Controls",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                Icon(Icons.Outlined.FactCheck, contentDescription = null, tint = NavyPrimary)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (task.status.isEligibleForReassignment) {
                                    MsmpOutlinedButton(
                                        text = "Assign / Reassign",
                                        onClick = { showReassignDialog = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                MsmpOutlinedButton(
                                    text = "Add Supervisor Note",
                                    onClick = { showSupervisorNoteDialog = true },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (task.status == FieldTaskStatus.COMPLETION_SUBMITTED) {
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.FactCheck,
                                    title = "Completion Report Awaiting Supervisory Verification",
                                    message = "Independent verification enforces that the employee who submitted the completion report cannot approve their own work.",
                                    containerColor = WarningContainer,
                                    contentColor = WarningAmber
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MsmpPrimaryButton(
                                        text = "Approve Completion",
                                        onClick = { reviewApproveTarget = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                    MsmpOutlinedButton(
                                        text = "Return for Rework",
                                        onClick = { reviewApproveTarget = false },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "Crew Assignment History (${detail.assignments.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (detail.assignments.isEmpty()) {
                            Text("No crew assignments recorded yet.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        } else {
                            detail.assignments.forEach { a ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${a.employeeName} · ${a.teamName} (${a.assignmentRole})",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Status: ${a.assignmentStatus} · Active: ${if (a.isActive) "Yes" else "Superseded"} · By ${a.assignedByName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    a.reassignmentReason?.takeIf { it.isNotBlank() }?.let { reason ->
                                        Text(
                                            text = "Dispatch / Reassignment Note: $reason",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(top = 6.dp))
                                }
                            }
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "Field Progress & Materials Log (${detail.updates.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (detail.updates.isEmpty()) {
                            Text("No progress updates logged yet.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        } else {
                            detail.updates.forEach { upd ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${upd.updateType.displayLabel} · ${upd.progressPercentage}% (${formatWorkforceTimestamp(upd.createdAtEpochMillis)})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = upd.progressNote,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (upd.materialsUsedSummary.isNotBlank()) {
                                        Text(
                                            text = "Materials: ${upd.materialsUsedSummary}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                    Text(
                                        text = "By ${upd.updatedByName}" + if (upd.isDemonstrationData) " · Demo" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                    HorizontalDivider(modifier = Modifier.padding(top = 6.dp))
                                }
                            }
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "Photographic & Field Evidence (${detail.evidenceList.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (detail.evidenceList.isEmpty()) {
                            Text("No site photographs or documents attached yet.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        } else {
                            detail.evidenceList.forEach { ev ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = ev.fileName,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        WorkforceTagChip(ev.evidenceType.displayLabel, AccentBlueSurface, NavyPrimary)
                                    }
                                    Text(
                                        text = ev.caption,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "Uploaded by ${ev.uploadedByName} · ${formatWorkforceTimestamp(ev.uploadedAtEpochMillis)}" +
                                            if (ev.isDemonstrationData) " · Demo" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                    HorizontalDivider(modifier = Modifier.padding(top = 6.dp))
                                }
                            }
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "Status Audit Trail (${detail.statusHistory.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        detail.statusHistory.forEach { item ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${item.previousStatus.displayLabel} -> ${item.newStatus.displayLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = item.changeNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "${item.changedByName} (${item.actorRoleCode}) · ${formatWorkforceTimestamp(item.changedAtEpochMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                HorizontalDivider(modifier = Modifier.padding(top = 6.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAcknowledgeDialog) {
        SingleNoteDialog(
            title = "Acknowledge Field Assignment",
            label = "Acknowledgement Note",
            defaultText = "Assignment received; reviewing equipment & site route.",
            confirmText = "Acknowledge",
            onDismiss = { showAcknowledgeDialog = false },
            onConfirm = { note ->
                viewModel.acknowledgeTask(note)
                showAcknowledgeDialog = false
            }
        )
    }

    if (showStartDialog) {
        SingleNoteDialog(
            title = "Start Field Work",
            label = "Site Mobilisation Note",
            defaultText = "Crew arrived on site and commenced field work.",
            confirmText = "Start Task",
            onDismiss = { showStartDialog = false },
            onConfirm = { note ->
                viewModel.startTask(note)
                showStartDialog = false
            }
        )
    }

    if (showProgressDialog) {
        ProgressUpdateDialog(
            initialProgress = uiState.detail?.summary?.latestProgressPercentage ?: 25,
            onDismiss = { showProgressDialog = false },
            onSave = { pct, note, materials ->
                viewModel.recordProgress(pct, note, materials)
                showProgressDialog = false
            }
        )
    }

    if (showEvidenceDialog) {
        AttachFieldEvidenceDialog(
            pendingFileName = uiState.pendingAttachment?.fileName,
            onPickFile = {
                filePicker.launch(arrayOf("image/*", "application/pdf", "*/*"))
            },
            onDismiss = { showEvidenceDialog = false },
            onSubmitPicked = { type, caption ->
                viewModel.submitPickedEvidence(type, caption)
                showEvidenceDialog = false
            },
            onSubmitSimulated = { caption ->
                viewModel.attachSimulatedPrototypePhoto(caption)
                showEvidenceDialog = false
            }
        )
    }

    if (showCompletionDialog) {
        CompletionSubmissionDialog(
            initialMaterials = uiState.detail?.summary?.materialsUsedSummary ?: "",
            onDismiss = { showCompletionDialog = false },
            onSubmit = { summaryText, materials ->
                viewModel.submitCompletion(summaryText, materials)
                showCompletionDialog = false
            }
        )
    }

    if (showReassignDialog) {
        ReassignFieldTaskDialog(
            employees = uiState.employees,
            initialTeamName = uiState.detail?.summary?.requiredTeamLabel ?: "Field Operations Crew",
            onDismiss = { showReassignDialog = false },
            onReassign = { empId, team, reason ->
                viewModel.reassignTask(empId, team, reason)
                showReassignDialog = false
            }
        )
    }

    if (showSupervisorNoteDialog) {
        SingleNoteDialog(
            title = "Add Supervisory Review Note",
            label = "Supervisor Field Note",
            defaultText = "",
            confirmText = "Save Note",
            onDismiss = { showSupervisorNoteDialog = false },
            onConfirm = { note ->
                viewModel.addSupervisorNote(note)
                showSupervisorNoteDialog = false
            }
        )
    }

    reviewApproveTarget?.let { approve ->
        SingleNoteDialog(
            title = if (approve) "Approve Completion Report" else "Return Task for Rework",
            label = if (approve) "Supervisory Verification Notes" else "Rework Instructions (Required)",
            defaultText = if (approve) "Verified against site evidence and materials log." else "",
            confirmText = if (approve) "Approve & Close" else "Return for Rework",
            onDismiss = { reviewApproveTarget = null },
            onConfirm = { note ->
                viewModel.reviewCompletion(approve, note)
                reviewApproveTarget = null
            }
        )
    }
}

@Composable
private fun SingleNoteDialog(
    title: String,
    label: String,
    defaultText: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var note by remember { mutableStateOf(defaultText) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            WorkforceInputField(
                value = note,
                onValueChange = { note = it },
                label = label,
                singleLine = false,
                minLines = 3
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(note) }) {
                Text(confirmText, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ProgressUpdateDialog(
    initialProgress: Int,
    onDismiss: () -> Unit,
    onSave: (Int, String, String) -> Unit
) {
    var progressText by remember { mutableStateOf(initialProgress.coerceIn(10, 99).toString()) }
    var note by remember { mutableStateOf("") }
    var materials by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Progress & Materials") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                WorkforceInputField(
                    value = progressText,
                    onValueChange = { progressText = it },
                    label = "Completion Progress (% 0–100)",
                    keyboardType = KeyboardType.Number
                )
                WorkforceInputField(
                    value = note,
                    onValueChange = { note = it },
                    label = "Field Progress Note",
                    singleLine = false,
                    minLines = 2
                )
                WorkforceInputField(
                    value = materials,
                    onValueChange = { materials = it },
                    label = "Materials / Parts Used (Optional)",
                    placeholder = "e.g. 2x Brass Compression Couplers, 4m Pipe",
                    singleLine = false,
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val pct = progressText.trim().toIntOrNull()
                if (pct == null || pct !in 0..100) {
                    localError = "Enter a progress percentage between 0 and 100."
                    return@TextButton
                }
                onSave(pct, note, materials)
            }) {
                Text("Save Progress", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AttachFieldEvidenceDialog(
    pendingFileName: String?,
    onPickFile: () -> Unit,
    onDismiss: () -> Unit,
    onSubmitPicked: (FieldTaskEvidenceType, String) -> Unit,
    onSubmitSimulated: (String) -> Unit
) {
    var selectedType by remember { mutableStateOf(FieldTaskEvidenceType.PROGRESS_PHOTO) }
    var typeExpanded by remember { mutableStateOf(false) }
    var caption by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Attach Field Evidence") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MsmpOutlinedButton(
                    text = if (pendingFileName != null) "Selected: $pendingFileName" else "Choose Device Photo / Document",
                    onClick = onPickFile,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = it }) {
                    OutlinedTextField(
                        value = selectedType.displayLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Evidence Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                        FieldTaskEvidenceType.entries.forEach { t ->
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
                WorkforceInputField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = "Site Photo / Document Caption",
                    singleLine = false,
                    minLines = 2
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.AttachFile, contentDescription = null, tint = NavyPrimary)
                    Text(
                        text = "Prototype option: if no camera file is picked, log a clearly labelled simulated site photo record.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = { onSubmitSimulated(caption) }) {
                    Text("Simulated Photo")
                }
                TextButton(
                    enabled = pendingFileName != null,
                    onClick = { onSubmitPicked(selectedType, caption) }
                ) {
                    Text("Upload Picked", fontWeight = FontWeight.SemiBold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun CompletionSubmissionDialog(
    initialMaterials: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var summary by remember { mutableStateOf("") }
    var materials by remember { mutableStateOf(initialMaterials) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submit Field Completion Report") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkforceInputField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = "Completion Summary & Site Readings",
                    singleLine = false,
                    minLines = 3
                )
                WorkforceInputField(
                    value = materials,
                    onValueChange = { materials = it },
                    label = "Final Materials Used Summary",
                    singleLine = false,
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSubmit(summary, materials) }) {
                Text("Submit Report", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReassignFieldTaskDialog(
    employees: List<WorkforceEmployeeOption>,
    initialTeamName: String,
    onDismiss: () -> Unit,
    onReassign: (Long, String, String) -> Unit
) {
    var selectedEmployee by remember { mutableStateOf(employees.firstOrNull()) }
    var empExpanded by remember { mutableStateOf(false) }
    var teamName by remember { mutableStateOf(initialTeamName) }
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign / Reassign Eligible Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(expanded = empExpanded, onExpandedChange = { empExpanded = it }) {
                    OutlinedTextField(
                        value = selectedEmployee?.let { "${it.fullName} (${it.departmentName})" } ?: "Select Employee",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Assign To Employee") },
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
                WorkforceInputField(
                    value = teamName,
                    onValueChange = { teamName = it },
                    label = "Crew / Team Name"
                )
                WorkforceInputField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = "Dispatch / Reassignment Reason",
                    singleLine = false,
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = selectedEmployee != null,
                onClick = { selectedEmployee?.let { onReassign(it.userId, teamName, reason) } }
            ) {
                Text("Confirm Assignment", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
