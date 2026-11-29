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
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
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
import com.municipal.msmp.domain.model.ComplianceEvidenceStatus
import com.municipal.msmp.domain.model.ComplianceEvidenceSummary
import com.municipal.msmp.domain.model.ComplianceReviewDecision
import com.municipal.msmp.domain.model.ComplianceRiskPerformancePolicy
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
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComplianceRequirementDetailScreen(
    viewModel: ComplianceRequirementDetailViewModel,
    onOpenCorrectiveActions: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showUploadDialog by remember { mutableStateOf(false) }
    var reviewEvidenceTarget by remember { mutableStateOf<ComplianceEvidenceSummary?>(null) }
    var showGeneralReviewDialog by remember { mutableStateOf(false) }
    var showActionDialog by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.attachDocumentFromUri(uri)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Requirement & Evidence Detail",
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
                uiState.feedbackMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Compliance Action Recorded",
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
                } else if (!uiState.hasAccess || uiState.detail == null) {
                    MsmpCard {
                        Text(
                            text = if (!uiState.hasAccess) "Access restricted." else "Compliance requirement not found.",
                            color = TextSecondary
                        )
                    }
                } else {
                    val detail = uiState.detail!!
                    val req = detail.summary
                    val actorId = uiState.actor?.userId ?: -1L

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${req.requirementCode} · ${req.category}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = req.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                            }
                            ComplianceRequirementStatusBadge(req.status, req.isOverdue)
                        }
                        Text(text = req.description, style = MaterialTheme.typography.bodyMedium)
                        HorizontalDivider()
                        Text(
                            text = "Policy / Statutory Reference: ${req.policyReference}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Responsible: ${req.responsibleDepartmentName}" +
                                (req.responsibleEmployeeName?.let { " · $it" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Due Date: ${LocalDate.ofEpochDay(req.dueDateEpochDay)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (req.isOverdue) ErrorRed else TextSecondary
                        )
                        Text(
                            text = "Evidence Requirements: ${req.evidenceRequirements}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }

                    MsmpNoticeBanner(
                        icon = Icons.Outlined.FactCheck,
                        title = "Independent Evidence Review Control",
                        message = "Uploading an evidence file sets status to Pending Independent Review and never automatically marks a requirement Compliant. Uploaders cannot self-approve their own evidence.",
                        containerColor = WarningContainer,
                        contentColor = WarningAmber
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.canUploadEvidence) {
                            MsmpPrimaryButton(
                                text = "Upload Evidence",
                                onClick = {
                                    viewModel.clearFeedback()
                                    showUploadDialog = true
                                }
                            )
                        }
                        if (uiState.canReview) {
                            MsmpOutlinedButton(
                                text = "Record Compliance Review",
                                onClick = {
                                    viewModel.clearFeedback()
                                    showGeneralReviewDialog = true
                                }
                            )
                        }
                        if (uiState.canCreateAction) {
                            MsmpOutlinedButton(
                                text = "Create Corrective Action",
                                onClick = {
                                    viewModel.clearFeedback()
                                    showActionDialog = true
                                }
                            )
                        }
                    }

                    Text(
                        text = "Preserved Evidence History (${detail.evidenceList.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (detail.evidenceList.isEmpty()) {
                        MsmpCard {
                            Text("No evidence documents uploaded yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    } else {
                        detail.evidenceList.forEach { ev ->
                            val selfUpload = ComplianceRiskPerformancePolicy.isSelfReviewProhibited(actorId, ev.uploadedByUserId)
                            MsmpCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ev.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                        Text(
                                            text = "${ev.fileName} (${ev.fileSizeBytes / 1024} KB · ${ev.mimeType})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    ComplianceEvidenceStatusBadge(ev.evidenceStatus)
                                }
                                Text(text = ev.description, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "Uploaded by ${ev.uploadedByName} on ${formatComplianceEpochMillis(ev.uploadedAtEpochMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                if (uiState.canReview && ev.evidenceStatus == ComplianceEvidenceStatus.PENDING_REVIEW) {
                                    if (selfUpload) {
                                        Text(
                                            text = "Separation of duties: another authorised reviewer must verify this upload.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarningAmber
                                        )
                                    } else {
                                        MsmpOutlinedButton(
                                            text = "Review This Evidence",
                                            onClick = { reviewEvidenceTarget = ev }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = "Compliance Review Audit Trail (${detail.reviews.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (detail.reviews.isEmpty()) {
                        MsmpCard {
                            Text("No formal compliance reviews recorded yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    } else {
                        detail.reviews.forEach { rev ->
                            MsmpCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = rev.decision.displayLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                    ComplianceTagChip(
                                        label = "${rev.previousStatus.displayLabel} -> ${rev.resultingStatus.displayLabel}",
                                        backgroundColor = AccentBlueSurface,
                                        textColor = NavyPrimary
                                    )
                                }
                                Text(text = rev.reviewNotes, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "Reviewed by ${rev.reviewerName} (${rev.reviewerRoleCode}) · ${formatComplianceEpochMillis(rev.reviewedAtEpochMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    Text(
                        text = "Linked Corrective Actions (${detail.linkedActions.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (detail.linkedActions.isEmpty()) {
                        MsmpCard {
                            Text("No corrective actions linked to this requirement.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    } else {
                        detail.linkedActions.forEach { action ->
                            CorrectiveActionCard(action = action, onClick = onOpenCorrectiveActions)
                        }
                    }
                }
            }
        }
    }

    if (showUploadDialog) {
        var evTitle by remember { mutableStateOf("") }
        var evDesc by remember { mutableStateOf("") }
        var simulateLocal by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showUploadDialog = false },
            title = { Text("Upload Compliance Evidence") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Uploaded documents enter Pending Independent Review and will not mark the requirement Compliant automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarningAmber
                    )
                    ComplianceInputField(value = evTitle, onValueChange = { evTitle = it }, label = "Evidence Title *")
                    ComplianceInputField(
                        value = evDesc,
                        onValueChange = { evDesc = it },
                        label = "Description *",
                        singleLine = false,
                        minLines = 2
                    )
                    MsmpOutlinedButton(
                        text = uiState.pickedAttachment?.fileName ?: "Pick Document (PDF / Image / TXT)",
                        onClick = { filePicker.launch(arrayOf("application/pdf", "image/*", "text/plain")) }
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = simulateLocal, onCheckedChange = { simulateLocal = it })
                        Text(
                            text = "Simulate local prototype document if no device file picked",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        viewModel.submitEvidence(evTitle, evDesc, simulateLocal)
                        showUploadDialog = false
                    }
                ) { Text("Submit Evidence") }
            },
            dismissButton = {
                TextButton(onClick = { showUploadDialog = false }) { Text("Cancel") }
            }
        )
    }

    val targetEvidence = reviewEvidenceTarget
    if (targetEvidence != null || showGeneralReviewDialog) {
        ReviewComplianceDialog(
            evidence = targetEvidence,
            isSubmitting = uiState.isSubmitting,
            onDismiss = {
                reviewEvidenceTarget = null
                showGeneralReviewDialog = false
            },
            onSubmit = { decision, notes ->
                viewModel.recordReview(targetEvidence?.evidenceId, decision, notes)
                reviewEvidenceTarget = null
                showGeneralReviewDialog = false
            }
        )
    }

    if (showActionDialog && uiState.detail != null) {
        CreateLinkedActionDialog(
            defaultDeptId = uiState.detail!!.summary.responsibleDepartmentId,
            departments = uiState.departments,
            employees = uiState.employees,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showActionDialog = false },
            onSubmit = { title, desc, deptId, empId, dueEpoch ->
                viewModel.createLinkedCorrectiveAction(title, desc, deptId, empId, dueEpoch)
                showActionDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReviewComplianceDialog(
    evidence: ComplianceEvidenceSummary?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (ComplianceReviewDecision, String) -> Unit
) {
    val options = if (evidence != null) {
        listOf(
            ComplianceReviewDecision.APPROVED_COMPLIANT,
            ComplianceReviewDecision.REJECTED_EVIDENCE,
            ComplianceReviewDecision.REQUEST_MORE_EVIDENCE
        )
    } else {
        listOf(
            ComplianceReviewDecision.MARKED_NON_COMPLIANT,
            ComplianceReviewDecision.REQUEST_MORE_EVIDENCE,
            ComplianceReviewDecision.EXEMPTED
        )
    }
    var selectedDecision by remember { mutableStateOf(options.first()) }
    var notes by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (evidence != null) "Review Uploaded Evidence" else "Record Compliance Review") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (evidence != null) {
                    Text(
                        text = "Evidence: ${evidence.title} (${evidence.fileName}) uploaded by ${evidence.uploadedByName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = selectedDecision.displayLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Review Decision *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        options.forEach { d ->
                            DropdownMenuItem(
                                text = { Text(d.displayLabel) },
                                onClick = {
                                    selectedDecision = d
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                ComplianceInputField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Review Findings & Rationale *",
                    singleLine = false,
                    minLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(enabled = !isSubmitting, onClick = { onSubmit(selectedDecision, notes) }) {
                Text("Record Decision")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateLinkedActionDialog(
    defaultDeptId: Long,
    departments: List<com.municipal.msmp.domain.model.ComplianceDepartmentOption>,
    employees: List<com.municipal.msmp.domain.model.ComplianceEmployeeOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, Long, Long?, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedDeptId by remember { mutableStateOf(defaultDeptId) }
    var selectedEmployeeId by remember { mutableStateOf<Long?>(employees.firstOrNull()?.userId) }
    var dueDaysText by remember { mutableStateOf("10") }
    var deptExpanded by remember { mutableStateOf(false) }
    var empExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Corrective Action") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ComplianceInputField(value = title, onValueChange = { title = it }, label = "Action Title *")
                ComplianceInputField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Action Plan & Expected Outcome *",
                    singleLine = false,
                    minLines = 2
                )
                ExposedDropdownMenuBox(expanded = deptExpanded, onExpandedChange = { deptExpanded = !deptExpanded }) {
                    val deptName = departments.firstOrNull { it.departmentId == selectedDeptId }?.name ?: "Select Department"
                    OutlinedTextField(
                        value = deptName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Department *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = deptExpanded, onDismissRequest = { deptExpanded = false }) {
                        departments.forEach { d ->
                            DropdownMenuItem(
                                text = { Text(d.name) },
                                onClick = {
                                    selectedDeptId = d.departmentId
                                    deptExpanded = false
                                }
                            )
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = empExpanded, onExpandedChange = { empExpanded = !empExpanded }) {
                    val empName = employees.firstOrNull { it.userId == selectedEmployeeId }?.fullName ?: "Unassigned"
                    OutlinedTextField(
                        value = empName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Assign Employee") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = empExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = empExpanded, onDismissRequest = { empExpanded = false }) {
                        DropdownMenuItem(text = { Text("Unassigned") }, onClick = { selectedEmployeeId = null; empExpanded = false })
                        employees.forEach { e ->
                            DropdownMenuItem(
                                text = { Text("${e.fullName} (${e.roleLabel})") },
                                onClick = {
                                    selectedEmployeeId = e.userId
                                    empExpanded = false
                                }
                            )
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
                    val offset = dueDaysText.trim().toLongOrNull() ?: 10L
                    onSubmit(title, description, selectedDeptId, selectedEmployeeId, LocalDate.now().toEpochDay() + offset)
                }
            ) { Text("Create Action") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
