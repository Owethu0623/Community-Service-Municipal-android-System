package com.municipal.msmp.presentation.screens.compliance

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
import androidx.compose.material.icons.outlined.Add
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
import androidx.compose.material3.FloatingActionButton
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
import com.municipal.msmp.domain.model.ComplianceRiskPerformancePolicy
import com.municipal.msmp.domain.model.CorrectiveActionReviewDecision
import com.municipal.msmp.domain.model.CorrectiveActionStatus
import com.municipal.msmp.domain.model.CorrectiveActionSummary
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
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CorrectiveActionsScreen(
    viewModel: CorrectiveActionsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var progressTarget by remember { mutableStateOf<CorrectiveActionSummary?>(null) }
    var evidenceTarget by remember { mutableStateOf<CorrectiveActionSummary?>(null) }
    var reviewTarget by remember { mutableStateOf<CorrectiveActionSummary?>(null) }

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
                title = "Corrective Actions",
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (uiState.canCreateActions) {
                FloatingActionButton(
                    onClick = {
                        viewModel.clearFeedback()
                        showCreateDialog = true
                    },
                    containerColor = NavyPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Create Corrective Action")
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
                CompliancePrototypeBanner()

                uiState.feedbackMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Corrective Action Updated",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation / Governance Rule",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (!uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "You do not have permission to view corrective actions.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CorrectiveActionFilter.entries.forEach { mode ->
                            FilterChip(
                                selected = uiState.filter == mode,
                                onClick = { viewModel.updateFilter(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }

                    val items = uiState.filteredActions
                    val actorId = uiState.actor?.userId ?: -1L
                    if (items.isEmpty()) {
                        MsmpCard {
                            Text("No corrective actions match this filter.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    } else {
                        items.forEach { action ->
                            MsmpCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = action.actionCode,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                        Text(
                                            text = action.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = NavyPrimary
                                        )
                                    }
                                    CorrectiveActionStatusBadge(action.status, action.isOverdue)
                                }
                                Text(text = action.description, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "${action.responsibleDepartmentName} · Assigned: ${action.assignedEmployeeName ?: "Unassigned"} · Due ${LocalDate.ofEpochDay(action.dueDateEpochDay)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (action.isOverdue) ErrorRed else TextSecondary
                                )
                                LinearProgressIndicator(
                                    progress = { action.progressPercentage.coerceIn(0, 100) / 100f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ComplianceTagChip("Progress: ${action.progressPercentage}%", AccentBlueSurface, NavyPrimary)
                                    action.linkedRequirementCode?.let { ComplianceTagChip("Req: $it") }
                                    action.linkedRiskCode?.let { ComplianceTagChip("Risk: $it") }
                                    if (action.isDemonstrationData) ComplianceTagChip("Demo Record")
                                }
                                if (action.progressNotes.isNotBlank()) {
                                    Text("Latest Progress: ${action.progressNotes}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                if (!action.evidenceFileName.isNullOrBlank()) {
                                    Text(
                                        text = "Submitted Evidence: ${action.evidenceTitle ?: "Closure Evidence"} (${action.evidenceFileName}) by ${action.evidenceUploadedByName ?: "Staff"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NavyPrimary
                                    )
                                }
                                if (!action.closureNotes.isNullOrBlank()) {
                                    Text(
                                        text = "Closure Note (${action.closedByName ?: "Reviewer"}): ${action.closureNotes}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SuccessGreen
                                    )
                                }
                                if (action.historyEntries.isNotEmpty()) {
                                    HorizontalDivider()
                                    Text("Action History Log", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)
                                    action.historyEntries.takeLast(4).forEach { entry ->
                                        Text("• $entry", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    }
                                }
                                if (!action.status.isClosed) {
                                    HorizontalDivider()
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (uiState.canUpdateProgress) {
                                            MsmpOutlinedButton(
                                                text = "Record Progress",
                                                onClick = {
                                                    viewModel.clearFeedback()
                                                    progressTarget = action
                                                }
                                            )
                                            MsmpOutlinedButton(
                                                text = "Submit Closure Evidence",
                                                onClick = {
                                                    viewModel.clearFeedback()
                                                    viewModel.clearPickedEvidence()
                                                    evidenceTarget = action
                                                }
                                            )
                                        }
                                        if (uiState.canCreateActions && action.status == CorrectiveActionStatus.EVIDENCE_SUBMITTED) {
                                            val selfUpload = ComplianceRiskPerformancePolicy.isSelfReviewProhibited(actorId, action.evidenceUploadedByUserId)
                                            if (selfUpload) {
                                                Text(
                                                    text = "Separation of duties: uploader cannot self-verify closure.",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = WarningAmber
                                                )
                                            } else {
                                                MsmpPrimaryButton(
                                                    text = "Review Evidence & Close",
                                                    onClick = {
                                                        viewModel.clearFeedback()
                                                        reviewTarget = action
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateStandaloneActionDialog(
            requirements = uiState.requirements,
            risks = uiState.risks,
            departments = uiState.departments,
            employees = uiState.employees,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showCreateDialog = false },
            onSubmit = { reqId, riskId, title, desc, deptId, empId, dueEpoch ->
                viewModel.createAction(reqId, riskId, title, desc, deptId, empId, dueEpoch)
                showCreateDialog = false
            }
        )
    }

    progressTarget?.let { target ->
        var pctText by remember(target.actionId) { mutableStateOf(target.progressPercentage.toString()) }
        var notes by remember(target.actionId) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { progressTarget = null },
            title = { Text("Record Action Progress (${target.actionCode})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ComplianceInputField(
                        value = pctText,
                        onValueChange = { pctText = it },
                        label = "Progress % (0–100) *",
                        keyboardType = KeyboardType.Number
                    )
                    ComplianceInputField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = "Progress Update Notes *",
                        singleLine = false,
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        val pct = pctText.trim().toIntOrNull() ?: target.progressPercentage
                        viewModel.updateProgress(target.actionId, pct, notes, CorrectiveActionStatus.IN_PROGRESS)
                        progressTarget = null
                    }
                ) { Text("Save Progress") }
            },
            dismissButton = {
                TextButton(onClick = { progressTarget = null }) { Text("Cancel") }
            }
        )
    }

    evidenceTarget?.let { target ->
        var evTitle by remember(target.actionId) { mutableStateOf("") }
        var notes by remember(target.actionId) { mutableStateOf("") }
        var simulateLocal by remember(target.actionId) { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { evidenceTarget = null },
            title = { Text("Submit Closure Evidence (${target.actionCode})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ComplianceInputField(value = evTitle, onValueChange = { evTitle = it }, label = "Evidence Title *")
                    ComplianceInputField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = "Completion Summary *",
                        singleLine = false,
                        minLines = 2
                    )
                    MsmpOutlinedButton(
                        text = uiState.pickedEvidence?.fileName ?: "Pick Evidence File (PDF / Image / TXT)",
                        onClick = { filePicker.launch(arrayOf("application/pdf", "image/*", "text/plain")) }
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = simulateLocal, onCheckedChange = { simulateLocal = it })
                        Text("Simulate local prototype closure file if no device file picked", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        viewModel.submitClosureEvidence(target.actionId, evTitle, notes, simulateLocal)
                        evidenceTarget = null
                    }
                ) { Text("Submit for Review") }
            },
            dismissButton = {
                TextButton(onClick = { evidenceTarget = null }) { Text("Cancel") }
            }
        )
    }

    reviewTarget?.let { target ->
        var decision by remember(target.actionId) { mutableStateOf(CorrectiveActionReviewDecision.APPROVED_FOR_CLOSURE) }
        var notes by remember(target.actionId) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reviewTarget = null },
            title = { Text("Verify Evidence & Close (${target.actionCode})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Evidence: ${target.evidenceTitle ?: target.evidenceFileName ?: "Submitted"} by ${target.evidenceUploadedByName ?: "Staff"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    CorrectiveActionReviewDecision.entries.forEach { d ->
                        FilterChip(
                            selected = decision == d,
                            onClick = { decision = d },
                            label = { Text(d.displayLabel) }
                        )
                    }
                    ComplianceInputField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = "Verification & Closure Notes *",
                        singleLine = false,
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        viewModel.reviewAndCloseAction(target.actionId, decision, notes)
                        reviewTarget = null
                    }
                ) { Text("Record Review") }
            },
            dismissButton = {
                TextButton(onClick = { reviewTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateStandaloneActionDialog(
    requirements: List<com.municipal.msmp.domain.model.ComplianceRequirementSummary>,
    risks: List<com.municipal.msmp.domain.model.RiskSummary>,
    departments: List<com.municipal.msmp.domain.model.ComplianceDepartmentOption>,
    employees: List<com.municipal.msmp.domain.model.ComplianceEmployeeOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Long?, Long?, String, String, Long, Long?, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedReqId by remember { mutableStateOf<Long?>(null) }
    var selectedRiskId by remember { mutableStateOf<Long?>(null) }
    var selectedDeptId by remember { mutableStateOf(departments.firstOrNull()?.departmentId ?: 0L) }
    var selectedEmpId by remember { mutableStateOf<Long?>(employees.firstOrNull()?.userId) }
    var dueDaysText by remember { mutableStateOf("14") }
    var reqExpanded by remember { mutableStateOf(false) }
    var riskExpanded by remember { mutableStateOf(false) }
    var deptExpanded by remember { mutableStateOf(false) }
    var empExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create & Assign Corrective Action") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ComplianceInputField(value = title, onValueChange = { title = it }, label = "Action Title *")
                ComplianceInputField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Remediation Plan *",
                    singleLine = false,
                    minLines = 2
                )
                ExposedDropdownMenuBox(expanded = deptExpanded, onExpandedChange = { deptExpanded = !deptExpanded }) {
                    val deptName = departments.firstOrNull { it.departmentId == selectedDeptId }?.name ?: "Select Department"
                    OutlinedTextField(
                        value = deptName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Responsible Department *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = deptExpanded, onDismissRequest = { deptExpanded = false }) {
                        departments.forEach { d ->
                            DropdownMenuItem(text = { Text(d.name) }, onClick = { selectedDeptId = d.departmentId; deptExpanded = false })
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = empExpanded, onExpandedChange = { empExpanded = !empExpanded }) {
                    val empName = employees.firstOrNull { it.userId == selectedEmpId }?.fullName ?: "Unassigned"
                    OutlinedTextField(
                        value = empName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Assigned Officer") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = empExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = empExpanded, onDismissRequest = { empExpanded = false }) {
                        DropdownMenuItem(text = { Text("Unassigned") }, onClick = { selectedEmpId = null; empExpanded = false })
                        employees.forEach { e ->
                            DropdownMenuItem(text = { Text(e.fullName) }, onClick = { selectedEmpId = e.userId; empExpanded = false })
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = reqExpanded, onExpandedChange = { reqExpanded = !reqExpanded }) {
                    val reqName = requirements.firstOrNull { it.requirementId == selectedReqId }?.let { "${it.requirementCode}: ${it.title}" } ?: "None"
                    OutlinedTextField(
                        value = reqName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Link Compliance Requirement (Optional)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = reqExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = reqExpanded, onDismissRequest = { reqExpanded = false }) {
                        DropdownMenuItem(text = { Text("None") }, onClick = { selectedReqId = null; reqExpanded = false })
                        requirements.forEach { r ->
                            DropdownMenuItem(text = { Text("${r.requirementCode}: ${r.title}") }, onClick = { selectedReqId = r.requirementId; reqExpanded = false })
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = riskExpanded, onExpandedChange = { riskExpanded = !riskExpanded }) {
                    val riskName = risks.firstOrNull { it.riskId == selectedRiskId }?.let { "${it.riskCode}: ${it.title}" } ?: "None"
                    OutlinedTextField(
                        value = riskName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Link Municipal Risk (Optional)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = riskExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = riskExpanded, onDismissRequest = { riskExpanded = false }) {
                        DropdownMenuItem(text = { Text("None") }, onClick = { selectedRiskId = null; riskExpanded = false })
                        risks.forEach { r ->
                            DropdownMenuItem(text = { Text("${r.riskCode}: ${r.title}") }, onClick = { selectedRiskId = r.riskId; riskExpanded = false })
                        }
                    }
                }
                ComplianceInputField(
                    value = dueDaysText,
                    onValueChange = { dueDaysText = it },
                    label = "Due in Days from Today *",
                    keyboardType = KeyboardType.Number
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val offset = dueDaysText.trim().toLongOrNull() ?: 14L
                    onSubmit(
                        selectedReqId,
                        selectedRiskId,
                        title,
                        description,
                        selectedDeptId,
                        selectedEmpId,
                        LocalDate.now().toEpochDay() + offset
                    )
                }
            ) { Text("Create Action") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
