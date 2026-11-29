package com.municipal.msmp.presentation.screens.compliance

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
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.municipal.msmp.domain.model.ComplianceEmployeeOption
import com.municipal.msmp.domain.model.ComplianceRiskPerformancePolicy
import com.municipal.msmp.domain.model.RiskMitigationStatus
import com.municipal.msmp.domain.model.RiskScoringConfig
import com.municipal.msmp.domain.model.RiskStatus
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
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RiskDetailScreen(
    viewModel: RiskDetailViewModel,
    onOpenCorrectiveActions: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showMitigationDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var showActionDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Risk Assessment & Mitigations",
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
                        title = "Risk Record Updated",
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

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (!uiState.hasAccess || uiState.detail == null) {
                    MsmpCard {
                        Text(
                            text = if (!uiState.hasAccess) "Access restricted." else "Risk record not found.",
                            color = TextSecondary
                        )
                    }
                } else {
                    val detail = uiState.detail!!
                    val risk = detail.summary

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${risk.riskCode} · ${risk.category}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = risk.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                            }
                            RiskRatingBadge(risk.rating, risk.scoreValue)
                        }
                        Text(text = risk.description, style = MaterialTheme.typography.bodyMedium)
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Calculate, contentDescription = null, tint = NavyPrimary)
                            Column {
                                Text(
                                    text = "Scoring Calculation Explanation (${risk.scoringMethod.displayLabel})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = risk.calculationExplanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        HorizontalDivider()
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            RiskStatusBadge(risk.status)
                            ComplianceTagChip("Likelihood: ${risk.likelihood}/5")
                            ComplianceTagChip("Impact: ${risk.impact}/5")
                            ComplianceTagChip(
                                label = "Next Review: ${LocalDate.ofEpochDay(risk.reviewDateEpochDay)}",
                                backgroundColor = if (risk.isReviewOverdue) ErrorContainer else AccentBlueSurface,
                                textColor = if (risk.isReviewOverdue) ErrorRed else NavyPrimary
                            )
                            if (risk.isDemonstrationData) {
                                ComplianceTagChip("Demo Record")
                            }
                        }
                        Text(
                            text = "Department: ${risk.responsibleDepartmentName}" +
                                (risk.ownerName?.let { " · Owner: $it" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Mitigation Summary: ${risk.mitigationSummary}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.canManageRisks) {
                            MsmpPrimaryButton(
                                text = "Add Mitigation Control",
                                onClick = {
                                    viewModel.clearFeedback()
                                    showMitigationDialog = true
                                }
                            )
                            MsmpOutlinedButton(
                                text = "Record Risk Review",
                                onClick = {
                                    viewModel.clearFeedback()
                                    showReviewDialog = true
                                }
                            )
                        }
                        if (uiState.canCreateActions) {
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
                        text = "Mitigation Controls (${detail.mitigations.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (detail.mitigations.isEmpty()) {
                        MsmpCard {
                            Text("No mitigation controls captured yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    } else {
                        detail.mitigations.forEach { m ->
                            MsmpCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = m.controlTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    RiskMitigationStatusBadge(m.mitigationStatus)
                                }
                                Text(text = m.actionPlan, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "Target: ${LocalDate.ofEpochDay(m.targetDateEpochDay)}" +
                                        (m.ownerName?.let { " · Owner: $it" } ?: ""),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                m.effectivenessNote?.takeIf { it.isNotBlank() }?.let { note ->
                                    Text(text = "Effectiveness Note: $note", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                if (uiState.canManageRisks && m.mitigationStatus != RiskMitigationStatus.VERIFIED) {
                                    val nextStatus = when (m.mitigationStatus) {
                                        RiskMitigationStatus.PLANNED -> RiskMitigationStatus.IN_PROGRESS
                                        RiskMitigationStatus.IN_PROGRESS -> RiskMitigationStatus.IMPLEMENTED
                                        RiskMitigationStatus.IMPLEMENTED -> RiskMitigationStatus.VERIFIED
                                        RiskMitigationStatus.VERIFIED -> RiskMitigationStatus.VERIFIED
                                    }
                                    MsmpOutlinedButton(
                                        text = "Advance to ${nextStatus.displayLabel}",
                                        onClick = {
                                            viewModel.updateMitigationStatus(
                                                mitigationId = m.mitigationId,
                                                controlTitle = m.controlTitle,
                                                actionPlan = m.actionPlan,
                                                ownerUserId = m.ownerUserId,
                                                targetDateEpochDay = m.targetDateEpochDay,
                                                newStatus = nextStatus,
                                                effectivenessNote = m.effectivenessNote
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Risk Review History (${detail.reviews.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (detail.reviews.isEmpty()) {
                        MsmpCard {
                            Text("No periodic risk reviews recorded yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    } else {
                        detail.reviews.forEach { rev ->
                            MsmpCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${rev.previousRating.displayLabel} -> ${rev.newRating.displayLabel} (Score ${rev.assessedScore})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                    RiskStatusBadge(rev.resultingStatus)
                                }
                                Text(
                                    text = "Assessed L=${rev.assessedLikelihood}, I=${rev.assessedImpact} (${rev.scoringMethod.displayLabel})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(text = rev.reviewNotes, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "Reviewed by ${rev.reviewerName} (${rev.reviewerRoleCode}) · ${formatComplianceEpochMillis(rev.reviewedAtEpochMillis)} · Next review ${LocalDate.ofEpochDay(rev.nextReviewDateEpochDay)}",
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
                            Text("No corrective actions linked to this risk.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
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

    if (showMitigationDialog) {
        AddMitigationDialog(
            employees = uiState.employees,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showMitigationDialog = false },
            onSubmit = { title, plan, ownerId, targetEpoch, status, note ->
                viewModel.addMitigation(title, plan, ownerId, targetEpoch, status, note)
                showMitigationDialog = false
            }
        )
    }

    if (showReviewDialog && uiState.detail != null) {
        RecordRiskReviewDialog(
            currentLikelihood = uiState.detail!!.summary.likelihood,
            currentImpact = uiState.detail!!.summary.impact,
            currentStatus = uiState.detail!!.summary.status,
            scoringConfig = uiState.scoringConfig,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showReviewDialog = false },
            onSubmit = { l, i, status, notes, nextReviewEpoch ->
                viewModel.recordRiskReview(l, i, status, notes, nextReviewEpoch)
                showReviewDialog = false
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
                viewModel.createLinkedAction(title, desc, deptId, empId, dueEpoch)
                showActionDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddMitigationDialog(
    employees: List<ComplianceEmployeeOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, Long?, Long, RiskMitigationStatus, String?) -> Unit
) {
    var controlTitle by remember { mutableStateOf("") }
    var actionPlan by remember { mutableStateOf("") }
    var selectedOwnerId by remember { mutableStateOf<Long?>(employees.firstOrNull()?.userId) }
    var targetDaysText by remember { mutableStateOf("21") }
    var selectedStatus by remember { mutableStateOf(RiskMitigationStatus.PLANNED) }
    var effectivenessNote by remember { mutableStateOf("") }
    var ownerExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Risk Mitigation Control") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ComplianceInputField(value = controlTitle, onValueChange = { controlTitle = it }, label = "Control Title *")
                ComplianceInputField(
                    value = actionPlan,
                    onValueChange = { actionPlan = it },
                    label = "Mitigation Action Plan *",
                    singleLine = false,
                    minLines = 2
                )
                ExposedDropdownMenuBox(expanded = ownerExpanded, onExpandedChange = { ownerExpanded = !ownerExpanded }) {
                    val ownerName = employees.firstOrNull { it.userId == selectedOwnerId }?.fullName ?: "Unassigned"
                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Control Owner") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = ownerExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = ownerExpanded, onDismissRequest = { ownerExpanded = false }) {
                        DropdownMenuItem(text = { Text("Unassigned") }, onClick = { selectedOwnerId = null; ownerExpanded = false })
                        employees.forEach { e ->
                            DropdownMenuItem(text = { Text(e.fullName) }, onClick = { selectedOwnerId = e.userId; ownerExpanded = false })
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = statusExpanded, onExpandedChange = { statusExpanded = !statusExpanded }) {
                    OutlinedTextField(
                        value = selectedStatus.displayLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Control Status *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                        RiskMitigationStatus.entries.forEach { st ->
                            DropdownMenuItem(text = { Text(st.displayLabel) }, onClick = { selectedStatus = st; statusExpanded = false })
                        }
                    }
                }
                ComplianceInputField(
                    value = targetDaysText,
                    onValueChange = { targetDaysText = it },
                    label = "Target Completion in Days *",
                    keyboardType = KeyboardType.Number
                )
                ComplianceInputField(
                    value = effectivenessNote,
                    onValueChange = { effectivenessNote = it },
                    label = "Effectiveness Note (Optional)",
                    singleLine = false,
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val offset = targetDaysText.trim().toLongOrNull() ?: 21L
                    onSubmit(
                        controlTitle,
                        actionPlan,
                        selectedOwnerId,
                        LocalDate.now().toEpochDay() + offset,
                        selectedStatus,
                        effectivenessNote.takeIf { it.isNotBlank() }
                    )
                }
            ) { Text("Save Mitigation") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordRiskReviewDialog(
    currentLikelihood: Int,
    currentImpact: Int,
    currentStatus: RiskStatus,
    scoringConfig: RiskScoringConfig,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Int, Int, RiskStatus, String, Long) -> Unit
) {
    var likelihood by remember { mutableIntStateOf(currentLikelihood) }
    var impact by remember { mutableIntStateOf(currentImpact) }
    var resultingStatus by remember { mutableStateOf(currentStatus) }
    var reviewNotes by remember { mutableStateOf("") }
    var nextReviewDaysText by remember { mutableStateOf("30") }
    var statusExpanded by remember { mutableStateOf(false) }

    val liveCalc = ComplianceRiskPerformancePolicy.calculateRiskScore(likelihood, impact, scoringConfig)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Periodic Risk Review") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Re-assessed Likelihood (1–5): $likelihood", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { lvl ->
                        FilterChip(selected = likelihood == lvl, onClick = { likelihood = lvl }, label = { Text("$lvl") })
                    }
                }
                Text("Re-assessed Impact (1–5): $impact", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { lvl ->
                        FilterChip(selected = impact == lvl, onClick = { impact = lvl }, label = { Text("$lvl") })
                    }
                }
                MsmpCard(containerColor = AccentBlueSurface) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recalculated Score", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)
                        RiskRatingBadge(liveCalc.rating, liveCalc.scoreValue)
                    }
                    Text(liveCalc.explanation, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                ExposedDropdownMenuBox(expanded = statusExpanded, onExpandedChange = { statusExpanded = !statusExpanded }) {
                    OutlinedTextField(
                        value = resultingStatus.displayLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Resulting Risk Status *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                        RiskStatus.entries.forEach { st ->
                            DropdownMenuItem(text = { Text(st.displayLabel) }, onClick = { resultingStatus = st; statusExpanded = false })
                        }
                    }
                }
                ComplianceInputField(
                    value = reviewNotes,
                    onValueChange = { reviewNotes = it },
                    label = "Review Findings & Residual Risk Notes *",
                    singleLine = false,
                    minLines = 3
                )
                ComplianceInputField(
                    value = nextReviewDaysText,
                    onValueChange = { nextReviewDaysText = it },
                    label = "Next Review in Days *",
                    keyboardType = KeyboardType.Number
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val offset = nextReviewDaysText.trim().toLongOrNull() ?: 30L
                    onSubmit(likelihood, impact, resultingStatus, reviewNotes, LocalDate.now().toEpochDay() + offset)
                }
            ) { Text("Record Review") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
