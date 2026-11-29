package com.municipal.msmp.presentation.screens.projects

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.ProjectActivityStatus
import com.municipal.msmp.domain.model.ProjectAttachmentCategory
import com.municipal.msmp.domain.model.ProjectMilestoneRecord
import com.municipal.msmp.domain.model.ProjectMilestoneStatus
import com.municipal.msmp.domain.model.ProjectPhaseStatus
import com.municipal.msmp.domain.model.ProjectPolicy
import com.municipal.msmp.domain.model.ProjectRiskRecord
import com.municipal.msmp.domain.model.ProjectRiskStatus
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

private enum class ProjectDetailTab(val label: String) {
    OVERVIEW("Overview"),
    PLANNING("Planning"),
    PROGRESS("Progress"),
    MONITORING("Risks & Monitoring"),
    FINANCE("Finance"),
    FILES_TEAM("Files & Team")
}

private enum class AttachmentPickPurpose {
    NONE,
    PROGRESS_EVIDENCE,
    DIRECT_ATTACHMENT
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
    viewModel: ProjectDetailViewModel,
    onNavigateBack: () -> Unit,
    onEditProject: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val detail = uiState.detail

    val availableTabs = remember(uiState.canViewFinancials) {
        if (uiState.canViewFinancials) {
            ProjectDetailTab.entries
        } else {
            ProjectDetailTab.entries.filter { it != ProjectDetailTab.FINANCE }
        }
    }
    var selectedTab by remember { mutableStateOf(ProjectDetailTab.OVERVIEW) }

    var showAddPhase by remember { mutableStateOf(false) }
    var showAddActivity by remember { mutableStateOf(false) }
    var showAddMilestone by remember { mutableStateOf(false) }
    var showRecordProgress by remember { mutableStateOf(false) }
    var showSaveRisk by remember { mutableStateOf(false) }
    var showSaveBudget by remember { mutableStateOf(false) }
    var showRecordExpenditure by remember { mutableStateOf(false) }
    var showAssignTeam by remember { mutableStateOf(false) }
    var showUploadAttachment by remember { mutableStateOf(false) }

    var milestoneToVerify by remember { mutableStateOf<ProjectMilestoneRecord?>(null) }
    var riskToMonitor by remember { mutableStateOf<ProjectRiskRecord?>(null) }

    var uploadCat by remember { mutableStateOf(ProjectAttachmentCategory.SITE_PHOTO) }
    var uploadTitle by remember { mutableStateOf("") }
    var uploadConfidential by remember { mutableStateOf(false) }
    var uploadPublic by remember { mutableStateOf(true) }
    var pickPurpose by remember { mutableStateOf(AttachmentPickPurpose.NONE) }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            when (pickPurpose) {
                AttachmentPickPurpose.PROGRESS_EVIDENCE -> {
                    viewModel.stagePickedEvidenceForProgress(uri)
                }
                AttachmentPickPurpose.DIRECT_ATTACHMENT -> {
                    viewModel.uploadDirectAttachment(
                        uri = uri,
                        category = uploadCat,
                        title = uploadTitle,
                        isConfidential = uploadConfidential,
                        isPublicVisible = uploadPublic && !uploadConfidential
                    )
                    showUploadAttachment = false
                    uploadTitle = ""
                }
                AttachmentPickPurpose.NONE -> Unit
            }
        }
        pickPurpose = AttachmentPickPurpose.NONE
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = detail?.summary?.projectReference ?: "Project Detail",
                onNavigateBack = onNavigateBack,
                actions = {
                    if (detail != null && uiState.canManageRegisterAndPlanning) {
                        IconButton(onClick = { onEditProject(detail.summary.projectId) }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit Project")
                        }
                    }
                }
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                uiState.actionSuccessMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Saved",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.actionErrorMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Action Rejected",
                        message = msg,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (detail == null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Project Not Found",
                        message = "The requested municipal infrastructure project record could not be loaded.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    val s = detail.summary

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${s.projectReference} · ${s.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "${s.departmentName} · PM: ${s.projectManagerName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            ProjectStatusBadge(s.status)
                        }
                        LinearProgressIndicator(
                            progress = { (s.progressPercentage / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = if (s.isEffectivelyDelayed) ErrorRed else NavyPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Observed Progress: ${s.progressPercentage}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text(
                                text = "Planned Completion: ${formatProjectEpochDay(s.plannedCompletionEpochDay)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                        if (s.needsAttention && s.attentionReasons.isNotEmpty()) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.WarningAmber,
                                title = "Manager Attention Flagged",
                                message = s.attentionReasons.joinToString(" · "),
                                containerColor = WarningContainer,
                                contentColor = WarningAmber
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableTabs.forEach { tab ->
                            FilterChip(
                                selected = selectedTab == tab,
                                onClick = {
                                    viewModel.clearMessages()
                                    selectedTab = tab
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }

                    when (selectedTab) {
                        ProjectDetailTab.OVERVIEW -> {
                            MsmpCard {
                                Text(
                                    text = "Charter, Scope & Location",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(s.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(
                                    text = "Objectives:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                Text(s.objectives, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(
                                    text = "Location: ${s.locationSummary}" +
                                        (s.wardName?.let { " · $it" } ?: "") +
                                        (s.suburbName?.let { " · $it" } ?: ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "Schedule: Start ${formatProjectEpochDay(s.startDateEpochDay)} · Planned ${formatProjectEpochDay(s.plannedCompletionEpochDay)}" +
                                        (s.actualCompletionEpochDay?.let { " · Actual ${formatProjectEpochDay(it)}" } ?: ""),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted
                                )
                                Text(
                                    text = if (s.isPublishedToCitizens) {
                                        "Citizen Visibility: PUBLISHED (Description, public location, planned dates, public milestones/updates & non-confidential files visible)"
                                    } else {
                                        "Citizen Visibility: INTERNAL ONLY (Hidden from Citizen Portal)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (s.isPublishedToCitizens) SuccessGreen else TextMuted
                                )
                            }

                            if (uiState.canViewFinancials) {
                                ProjectBudgetBreakdownCard(budget = s.budgetSummary)
                            }
                        }

                        ProjectDetailTab.PLANNING -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (uiState.canManageRegisterAndPlanning) {
                                    MsmpPrimaryButton(
                                        text = "Add Phase",
                                        onClick = { showAddPhase = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                    MsmpOutlinedButton(
                                        text = "Add Activity",
                                        onClick = { showAddActivity = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                    MsmpOutlinedButton(
                                        text = "Add Milestone",
                                        onClick = { showAddMilestone = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Text(
                                text = "Project Phases (${detail.phases.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (detail.phases.isEmpty()) {
                                MsmpCard {
                                    Text("No project phases planned yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            } else {
                                detail.phases.forEach { phase ->
                                    MsmpCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Phase ${phase.phaseOrder}: ${phase.phaseName}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = NavyPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            ProjectPhaseStatusBadge(phase.status)
                                        }
                                        Text("Objectives: ${phase.objectives}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Text("Deliverables: ${phase.deliverables}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Text(
                                            text = "${formatProjectEpochDay(phase.startDateEpochDay)} -> ${formatProjectEpochDay(phase.plannedEndEpochDay)}" +
                                                (phase.dependencyNote?.let { " · Dep: $it" } ?: ""),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                        if (uiState.canManageRegisterAndPlanning) {
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                ProjectPhaseStatus.entries.forEach { st ->
                                                    if (st != phase.status) {
                                                        OutlinedButton(onClick = { viewModel.updatePhaseStatus(phase.phaseId, st) }) {
                                                            Text(st.displayName, style = MaterialTheme.typography.labelSmall)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Activities & Dependencies (${detail.activities.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (detail.activities.isEmpty()) {
                                MsmpCard {
                                    Text("No workstream activities added yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            } else {
                                detail.activities.forEach { act ->
                                    MsmpCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${act.activityCode} · ${act.title}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = NavyPrimary
                                                )
                                                Text(
                                                    text = "Phase: ${act.phaseName} · Owner: ${act.responsibleName}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                            }
                                            ProjectActivityStatusBadge(act.status)
                                        }
                                        Text("Deliverable: ${act.deliverable}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        act.dependsOnActivityLabel?.let { dep ->
                                            Text("Prerequisite: $dep", style = MaterialTheme.typography.labelSmall, color = WarningAmber)
                                        }
                                        if (uiState.canRecordProgress) {
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                ProjectActivityStatus.entries.forEach { st ->
                                                    if (st != act.status) {
                                                        OutlinedButton(onClick = { viewModel.updateActivityStatus(act.activityId, st) }) {
                                                            Text(st.displayName, style = MaterialTheme.typography.labelSmall)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Milestones (${detail.milestones.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (detail.milestones.isEmpty()) {
                                MsmpCard {
                                    Text("No project milestones defined yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            } else {
                                detail.milestones.forEach { ms ->
                                    MsmpCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = ms.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = NavyPrimary
                                                )
                                                Text(
                                                    text = "Target: ${formatProjectEpochDay(ms.targetDateEpochDay)} · Owner: ${ms.responsibleName}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                            }
                                            ProjectMilestoneStatusBadge(ms.status, ms.isOverdue)
                                        }
                                        Text("Deliverable: ${ms.deliverable}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        ms.verificationNotes?.let {
                                            Text("Verification: $it", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                                        }
                                        if (uiState.canRecordProgress && ms.status != ProjectMilestoneStatus.ACHIEVED) {
                                            OutlinedButton(onClick = { milestoneToVerify = ms }) {
                                                Text("Update / Verify Milestone")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        ProjectDetailTab.PROGRESS -> {
                            if (uiState.canRecordProgress) {
                                MsmpPrimaryButton(
                                    text = "Record Observed Progress Update",
                                    onClick = { showRecordProgress = true }
                                )
                            }
                            Text(
                                text = "Recorded Progress Log (${detail.progressUpdates.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (detail.progressUpdates.isEmpty()) {
                                MsmpCard {
                                    Text("No field progress updates recorded yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            } else {
                                detail.progressUpdates.forEach { upd ->
                                    MsmpCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${upd.previousProgressPercentage}% -> ${upd.newProgressPercentage}%",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = NavyPrimary
                                            )
                                            Text(
                                                text = formatProjectTimestamp(upd.recordedAtEpochMillis),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                        Text(upd.summary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        upd.challengesOrDelays?.let {
                                            Text("Challenges / Delay: $it (${upd.delayDaysReported}d)", style = MaterialTheme.typography.labelSmall, color = ErrorRed)
                                        }
                                        upd.correctiveAction?.let {
                                            Text("Corrective Action: $it", style = MaterialTheme.typography.labelSmall, color = NavyPrimary)
                                        }
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            ProjectTagChip("By ${upd.recordedByName}", AccentBlueSurface, NavyPrimary)
                                            if (upd.isSignificantUpdate) {
                                                ProjectTagChip("Significant Update", WarningContainer, WarningAmber)
                                            }
                                            if (upd.hasEvidenceAttached) {
                                                ProjectTagChip("Evidence Attached", SuccessContainer, SuccessGreen)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        ProjectDetailTab.MONITORING -> {
                            if (uiState.canMonitorRisks) {
                                MsmpPrimaryButton(
                                    text = "Log Project Risk / Delay Issue",
                                    onClick = { showSaveRisk = true }
                                )
                            }

                            MsmpCard {
                                Text(
                                    text = "Manager Schedule & Delay Monitoring",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = if (s.isEffectivelyDelayed) {
                                        "DELAY DETECTED: ${s.delayReasonSummary ?: "Schedule slippage recorded"}"
                                    } else {
                                        "Schedule Status: On Track (${s.achievedMilestonesCount}/${s.totalMilestonesCount} milestones achieved)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (s.isEffectivelyDelayed) ErrorRed else SuccessGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Text(
                                text = "Project Risk Register (${detail.risks.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (detail.risks.isEmpty()) {
                                MsmpCard {
                                    Text("No risks logged for this project.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            } else {
                                detail.risks.forEach { risk ->
                                    MsmpCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = risk.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = NavyPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            ProjectRiskStatusBadge(risk.status)
                                        }
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            ProjectRiskSeverityBadge(risk.severity)
                                            ProjectTagChip("Likelihood: ${risk.likelihood.displayName}", AccentBlueSurface, NavyPrimary)
                                            ProjectTagChip("Owner: ${risk.ownerName}", AccentBlueSurface, NavyPrimary)
                                        }
                                        Text(risk.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Text("Mitigation: ${risk.mitigationPlan}", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                                        risk.correctiveAction?.let {
                                            Text("Corrective Action: $it", style = MaterialTheme.typography.labelMedium, color = SuccessGreen)
                                        }
                                        if (uiState.canMonitorRisks) {
                                            OutlinedButton(onClick = { riskToMonitor = risk }) {
                                                Text("Update Status / Corrective Action")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        ProjectDetailTab.FINANCE -> {
                            ProjectBudgetBreakdownCard(budget = s.budgetSummary)

                            if (uiState.canManageFinancials) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MsmpPrimaryButton(
                                        text = "Add Budget Line",
                                        onClick = { showSaveBudget = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                    MsmpOutlinedButton(
                                        text = "Record Expenditure",
                                        onClick = { showRecordExpenditure = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Text(
                                text = "Budget Allocations (${detail.budgets.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            detail.budgets.forEach { b ->
                                MsmpCard {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(
                                            text = "${b.costCentreCode} · ${b.fundingSource}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                        ProjectTagChip(b.fiscalYear, AccentBlueSurface, NavyPrimary)
                                    }
                                    Text(
                                        text = "Approved: ${ProjectPolicy.formatCurrencyCents(b.approvedAmountCents)} · Allocated: ${ProjectPolicy.formatCurrencyCents(b.allocatedAmountCents)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    b.notes?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = TextMuted) }
                                }
                            }

                            Text(
                                text = "Recorded Expenditures (${detail.expenditures.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (detail.expenditures.isEmpty()) {
                                MsmpCard {
                                    Text("No actual project expenditures recorded yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            } else {
                                detail.expenditures.forEach { exp ->
                                    MsmpCard {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(
                                                text = "${exp.expenditureReference} · ${exp.category.displayName}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = NavyPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = ProjectPolicy.formatCurrencyCents(exp.amountCents),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = SuccessGreen
                                            )
                                        }
                                        Text("${exp.vendorOrPayee} — ${exp.description}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Text(
                                            text = "Incurred ${formatProjectEpochDay(exp.incurredEpochDay)} · By ${exp.recordedByName}" +
                                                (exp.linkedFinanceReference?.let { " · Finance Audit: $it" } ?: ""),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                        }

                        ProjectDetailTab.FILES_TEAM -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (uiState.canRecordProgress) {
                                    MsmpPrimaryButton(
                                        text = "Upload Site Photo / Document",
                                        onClick = { showUploadAttachment = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (uiState.canManageRegisterAndPlanning) {
                                    MsmpOutlinedButton(
                                        text = "Assign Team Member",
                                        onClick = { showAssignTeam = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Text(
                                text = "Documents & Site Photographs (${detail.attachments.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (detail.attachments.isEmpty()) {
                                MsmpCard {
                                    Text("No project attachments uploaded yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            } else {
                                detail.attachments.forEach { att ->
                                    ProjectAttachmentCard(attachment = att)
                                }
                            }

                            Text(
                                text = "Assigned Project Team (${detail.assignments.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (detail.assignments.isEmpty()) {
                                MsmpCard {
                                    Text("No supplementary team members assigned yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            } else {
                                detail.assignments.forEach { member ->
                                    MsmpCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${member.employeeName} · ${member.projectRole.displayName}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = NavyPrimary
                                                )
                                                Text(member.responsibilities, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            }
                                            ProjectTagChip(
                                                label = if (member.isActive) "Active" else "Ended",
                                                backgroundColor = if (member.isActive) SuccessContainer else WarningContainer,
                                                textColor = if (member.isActive) SuccessGreen else WarningAmber
                                            )
                                        }
                                        if (member.isActive && uiState.canManageRegisterAndPlanning) {
                                            OutlinedButton(onClick = { viewModel.deactivateTeamAssignment(member.assignmentId) }) {
                                                Text("End Assignment")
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

    if (detail != null) {
        val projectId = detail.summary.projectId
        if (showAddPhase) {
            AddPhaseDialog(
                projectId = projectId,
                suggestedOrder = detail.phases.size + 1,
                isSubmitting = uiState.isSubmitting,
                onDismiss = { showAddPhase = false },
                onSubmit = { input ->
                    viewModel.addPhase(input) { showAddPhase = false }
                }
            )
        }
        if (showAddActivity) {
            AddActivityDialog(
                projectId = projectId,
                phases = detail.phases,
                activities = detail.activities,
                staffUsers = uiState.staffUsers,
                isSubmitting = uiState.isSubmitting,
                onDismiss = { showAddActivity = false },
                onSubmit = { input ->
                    viewModel.addActivity(input) { showAddActivity = false }
                }
            )
        }
        if (showAddMilestone) {
            AddMilestoneDialog(
                projectId = projectId,
                phases = detail.phases,
                staffUsers = uiState.staffUsers,
                isSubmitting = uiState.isSubmitting,
                onDismiss = { showAddMilestone = false },
                onSubmit = { input ->
                    viewModel.addMilestone(input) { showAddMilestone = false }
                }
            )
        }
        if (showRecordProgress) {
            RecordProgressDialog(
                projectId = projectId,
                currentProgress = detail.summary.progressPercentage,
                stagedAttachments = uiState.stagedProgressAttachments,
                onPickSiteEvidence = {
                    pickPurpose = AttachmentPickPurpose.PROGRESS_EVIDENCE
                    openDocLauncher.launch(arrayOf("image/*", "application/pdf", "text/plain"))
                },
                onRemoveStagedAttachment = viewModel::removeStagedAttachment,
                isSubmitting = uiState.isSubmitting,
                onDismiss = { showRecordProgress = false },
                onSubmit = { input ->
                    viewModel.recordProgressUpdate(input) { showRecordProgress = false }
                }
            )
        }
        if (showSaveRisk) {
            SaveRiskDialog(
                projectId = projectId,
                staffUsers = uiState.staffUsers,
                isSubmitting = uiState.isSubmitting,
                onDismiss = { showSaveRisk = false },
                onSubmit = { input ->
                    viewModel.saveRisk(input) { showSaveRisk = false }
                }
            )
        }
        if (showSaveBudget) {
            SaveProjectBudgetDialog(
                projectId = projectId,
                isSubmitting = uiState.isSubmitting,
                onDismiss = { showSaveBudget = false },
                onSubmit = { input ->
                    viewModel.saveBudget(input) { showSaveBudget = false }
                }
            )
        }
        if (showRecordExpenditure) {
            RecordExpenditureDialog(
                projectId = projectId,
                budgets = detail.budgets,
                isSubmitting = uiState.isSubmitting,
                onDismiss = { showRecordExpenditure = false },
                onSubmit = { input ->
                    viewModel.recordExpenditure(input) { showRecordExpenditure = false }
                }
            )
        }
        if (showAssignTeam) {
            AssignTeamMemberDialog(
                projectId = projectId,
                staffUsers = uiState.staffUsers,
                isSubmitting = uiState.isSubmitting,
                onDismiss = { showAssignTeam = false },
                onSubmit = { input ->
                    viewModel.assignTeamMember(input) { showAssignTeam = false }
                }
            )
        }
        if (showUploadAttachment) {
            var catExp by remember { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = { showUploadAttachment = false },
                title = { Text("Attach Project Document / Photo", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExposedDropdownMenuBox(expanded = catExp, onExpandedChange = { catExp = it }) {
                            OutlinedTextField(
                                value = uploadCat.displayName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Attachment Category") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExp) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(expanded = catExp, onDismissRequest = { catExp = false }) {
                                ProjectAttachmentCategory.entries.forEach { c ->
                                    DropdownMenuItem(
                                        text = { Text(c.displayName) },
                                        onClick = {
                                            uploadCat = c
                                            if (c == ProjectAttachmentCategory.CONTRACT_CONFIDENTIAL) {
                                                uploadConfidential = true
                                                uploadPublic = false
                                            }
                                            catExp = false
                                        }
                                    )
                                }
                            }
                        }
                        ProjectInputField(uploadTitle, { uploadTitle = it }, "Attachment Title (Optional)")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = uploadConfidential,
                                onCheckedChange = {
                                    uploadConfidential = it
                                    if (it) uploadPublic = false
                                }
                            )
                            Text("Confidential (Never expose to Citizens)", style = MaterialTheme.typography.bodySmall)
                        }
                        if (!uploadConfidential) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = uploadPublic, onCheckedChange = { uploadPublic = it })
                                Text("Publicly visible if project is published", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            pickPurpose = AttachmentPickPurpose.DIRECT_ATTACHMENT
                            openDocLauncher.launch(arrayOf("image/*", "application/pdf", "text/plain"))
                        }
                    ) {
                        Icon(Icons.Outlined.AttachFile, contentDescription = null)
                        Text(" Choose File")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showUploadAttachment = false }) { Text("Cancel") }
                }
            )
        }
        milestoneToVerify?.let { ms ->
            var nextStatus by remember(ms) { mutableStateOf(ProjectMilestoneStatus.ACHIEVED) }
            var notes by remember(ms) { mutableStateOf(ms.verificationNotes.orEmpty()) }
            var stExp by remember { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = { milestoneToVerify = null },
                title = { Text("Verify Milestone: ${ms.title}", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExposedDropdownMenuBox(expanded = stExp, onExpandedChange = { stExp = it }) {
                            OutlinedTextField(
                                value = nextStatus.displayName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Milestone Status") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(stExp) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(expanded = stExp, onDismissRequest = { stExp = false }) {
                                ProjectMilestoneStatus.entries.forEach { st ->
                                    DropdownMenuItem(text = { Text(st.displayName) }, onClick = { nextStatus = st; stExp = false })
                                }
                            }
                        }
                        ProjectInputField(notes, { notes = it }, "Verification / Evidence Notes", singleLine = false)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.updateMilestoneStatus(ms.milestoneId, nextStatus, notes.trim().takeIf { it.isNotBlank() })
                        milestoneToVerify = null
                    }) {
                        Text("Save Milestone")
                    }
                },
                dismissButton = { TextButton(onClick = { milestoneToVerify = null }) { Text("Cancel") } }
            )
        }
        riskToMonitor?.let { r ->
            var nextStatus by remember(r) { mutableStateOf(r.status) }
            var action by remember(r) { mutableStateOf(r.correctiveAction.orEmpty()) }
            var stExp by remember { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = { riskToMonitor = null },
                title = { Text("Monitor Risk: ${r.title}", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExposedDropdownMenuBox(expanded = stExp, onExpandedChange = { stExp = it }) {
                            OutlinedTextField(
                                value = nextStatus.displayName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Risk Status") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(stExp) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(expanded = stExp, onDismissRequest = { stExp = false }) {
                                ProjectRiskStatus.entries.forEach { st ->
                                    DropdownMenuItem(text = { Text(st.displayName) }, onClick = { nextStatus = st; stExp = false })
                                }
                            }
                        }
                        ProjectInputField(action, { action = it }, "Corrective Action Recorded", singleLine = false)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.updateRiskStatus(r.riskId, nextStatus, action.trim().takeIf { it.isNotBlank() })
                        riskToMonitor = null
                    }) {
                        Text("Update Risk")
                    }
                },
                dismissButton = { TextButton(onClick = { riskToMonitor = null }) { Text("Cancel") } }
            )
        }
    }
}
