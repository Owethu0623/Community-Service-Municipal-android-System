package com.municipal.msmp.presentation.screens.complaints

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.ComplaintStatus
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.DividerLight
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
fun OfficerComplaintsQueueScreen(
    viewModel: OfficerComplaintsQueueViewModel,
    onNavigateBack: () -> Unit,
    onOpenComplaintReview: (Long) -> Unit,
    onOpenAppealsQueue: () -> Unit,
    onOpenPublicParticipation: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Complaints Governance Queue",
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LocalComplaintsStorageNotice()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MsmpPrimaryButton(
                        text = "Appeals Queue",
                        onClick = onOpenAppealsQueue,
                        modifier = Modifier.weight(1f)
                    )
                    MsmpOutlinedButton(
                        text = "Public Participation",
                        onClick = onOpenPublicParticipation,
                        modifier = Modifier.weight(1f)
                    )
                }

                when {
                    uiState.isLoading -> {
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator()
                                Text("Loading municipal complaints queue...")
                            }
                        }
                    }

                    !uiState.hasAccess -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Officer Access Required",
                            message = "Only authorised municipal officers and auditors may access the complaints governance queue.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        MsmpTextField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::onSearchQueryChange,
                            label = "Search Complaints",
                            placeholder = "Reference, title, citizen name, ward...",
                            leadingIcon = Icons.Outlined.Search
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = uiState.escalatedOnly,
                                onClick = viewModel::toggleEscalatedOnly,
                                label = { Text("Escalated Only") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ErrorRed,
                                    selectedLabelColor = MaterialTheme.colorScheme.onError
                                )
                            )
                            FilterChip(
                                selected = uiState.selectedStatusFilter == null,
                                onClick = { viewModel.selectStatusFilter(null) },
                                label = { Text("All (${uiState.complaints.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NavyPrimary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                            ComplaintStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = uiState.selectedStatusFilter == status,
                                    onClick = { viewModel.selectStatusFilter(status) },
                                    label = { Text(status.displayName) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NavyPrimary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }

                        val q = uiState.searchQuery.trim().lowercase()
                        val filtered = uiState.complaints.filter { item ->
                            val matchesStatus = uiState.selectedStatusFilter == null || item.currentStatus == uiState.selectedStatusFilter
                            val matchesEscalated = !uiState.escalatedOnly || item.isEscalated
                            val matchesQuery = q.isBlank() ||
                                item.complaintReference.lowercase().contains(q) ||
                                item.title.lowercase().contains(q) ||
                                item.citizenDisplayName.lowercase().contains(q) ||
                                (item.municipalWard?.lowercase()?.contains(q) == true)
                            matchesStatus && matchesEscalated && matchesQuery
                        }

                        if (filtered.isEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "No matching complaints",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "Adjust status or search filters to view other logged municipal complaints.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        } else {
                            filtered.forEach { item ->
                                MsmpCard(
                                    modifier = Modifier.clickable { onOpenComplaintReview(item.complaintId) }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.complaintReference,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                        ComplaintStatusChip(status = item.currentStatus)
                                    }
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Citizen: ${item.citizenDisplayName} · ${item.categoryDisplayName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "Dept: ${item.assignedDepartmentName ?: "Unassigned"} · Updated ${formatBatch11Timestamp(item.updatedAtEpochMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfficerComplaintReviewScreen(
    viewModel: OfficerComplaintReviewViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var reviewNotes by rememberSaveable { mutableStateOf("") }
    var selectedDepartmentId by rememberSaveable { mutableStateOf<Long?>(null) }
    var assignmentReason by rememberSaveable { mutableStateOf("") }
    var infoPrompt by rememberSaveable { mutableStateOf("") }
    var escalationReason by rememberSaveable { mutableStateOf("") }
    var findingSummary by rememberSaveable { mutableStateOf("") }
    var internalNoteText by rememberSaveable { mutableStateOf("") }
    var evidenceReviewed by rememberSaveable { mutableStateOf("") }
    var recommendedAction by rememberSaveable { mutableStateOf("") }
    var resolveAsApproved by rememberSaveable { mutableStateOf(true) }
    var resolutionSummary by rememberSaveable { mutableStateOf("") }
    var resolutionReason by rememberSaveable { mutableStateOf("") }
    var correctiveAction by rememberSaveable { mutableStateOf("") }
    var isAppealable by rememberSaveable { mutableStateOf(true) }
    var closingNotes by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Officer Complaint Review",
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
                    .widthIn(max = 900.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                uiState.feedbackMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = if (uiState.isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircleOutline,
                        title = if (uiState.isError) "Action Error" else "Governance Update Recorded",
                        message = msg,
                        containerColor = if (uiState.isError) ErrorContainer else SuccessContainer,
                        contentColor = if (uiState.isError) ErrorRed else SuccessGreen
                    )
                }

                when {
                    uiState.isLoading -> {
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator()
                                Text("Loading complaint investigation file...")
                            }
                        }
                    }

                    uiState.detail == null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Complaint Not Accessible",
                            message = "This complaint does not exist or your role cannot review it.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        val detail = uiState.detail!!
                        val summary = detail.summary

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = summary.complaintReference,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                ComplaintStatusChip(status = summary.currentStatus)
                            }
                            Text(
                                text = summary.title,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "Citizen: ${summary.citizenDisplayName} · Category: ${summary.categoryDisplayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "Location: ${summary.locationDescription}" +
                                    (summary.municipalWard?.let { " · $it" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            summary.relatedReference?.let {
                                Text(
                                    text = "Related Ref: $it",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyPrimary
                                )
                            }
                            HorizontalDivider(color = DividerLight)
                            Text(
                                text = detail.description,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            detail.citizenReplyText?.let { reply ->
                                HorizontalDivider(color = DividerLight)
                                Text(
                                    text = "Citizen Information Reply: $reply",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyPrimary
                                )
                            }
                        }

                        if (detail.attachments.isNotEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "Evidence Attachments (${detail.attachments.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                detail.attachments.forEach { att ->
                                    EvidenceFileRow(
                                        fileName = att.fileName,
                                        mimeType = att.mimeType,
                                        fileSizeBytes = att.fileSizeBytes,
                                        stageLabel = att.attachmentStage
                                    )
                                }
                            }
                        }

                        if (detail.canViewInternalNotes) {
                            MsmpCard(
                                containerColor = AccentBlueSurface,
                                borderColor = NavyPrimary
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = NavyPrimary)
                                    Text(
                                        text = "PRIVATE INTERNAL INVESTIGATION — NEVER SHOWN TO CITIZENS",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                }
                                if (detail.investigations.isEmpty()) {
                                    Text(
                                        text = "No internal investigation notes recorded yet.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                } else {
                                    detail.investigations.forEach { inv ->
                                        Surface(
                                            shape = MaterialTheme.shapes.small,
                                            color = MaterialTheme.colorScheme.surface,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = inv.findingSummary,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = NavyPrimary
                                                )
                                                Text(
                                                    text = inv.internalNotes,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                                inv.evidenceReviewedSummary?.let {
                                                    Text(
                                                        text = "Evidence reviewed: $it",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextSecondary
                                                    )
                                                }
                                                inv.recommendedAction?.let {
                                                    Text(
                                                        text = "Recommended action: $it",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = NavyPrimary
                                                    )
                                                }
                                                Text(
                                                    text = "${inv.investigatorName} · ${formatBatch11Timestamp(inv.recordedAtEpochMillis)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextMuted
                                                )
                                            }
                                        }
                                    }
                                }

                                if (detail.canManageComplaint && !summary.currentStatus.isTerminal) {
                                    HorizontalDivider(color = DividerLight)
                                    Text(
                                        text = "Record Confidential Investigation Note",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                    MsmpTextField(
                                        value = findingSummary,
                                        onValueChange = { findingSummary = it },
                                        label = "Finding Summary",
                                        leadingIcon = null
                                    )
                                    OutlinedTextField(
                                        value = internalNoteText,
                                        onValueChange = { internalNoteText = it },
                                        label = { Text("Internal Investigation Notes (Private)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        minLines = 3
                                    )
                                    MsmpTextField(
                                        value = evidenceReviewed,
                                        onValueChange = { evidenceReviewed = it },
                                        label = "Evidence Reviewed (Optional)",
                                        leadingIcon = null
                                    )
                                    MsmpTextField(
                                        value = recommendedAction,
                                        onValueChange = { recommendedAction = it },
                                        label = "Recommended Internal Action (Optional)",
                                        leadingIcon = null
                                    )
                                    MsmpPrimaryButton(
                                        text = "Save Private Investigation Note",
                                        isLoading = uiState.isProcessing,
                                        onClick = {
                                            viewModel.addInternalInvestigationNote(
                                                findingSummary = findingSummary,
                                                internalNotes = internalNoteText,
                                                evidenceReviewed = evidenceReviewed,
                                                recommendedAction = recommendedAction
                                            )
                                            findingSummary = ""
                                            internalNoteText = ""
                                            evidenceReviewed = ""
                                            recommendedAction = ""
                                        }
                                    )
                                }
                            }
                        }

                        if (detail.canManageComplaint && !summary.currentStatus.isTerminal) {
                            if (summary.currentStatus in setOf(ComplaintStatus.SUBMITTED, ComplaintStatus.ACKNOWLEDGED)) {
                                MsmpCard {
                                    Text(
                                        text = "Acknowledge & Begin Formal Review",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                    MsmpTextField(
                                        value = reviewNotes,
                                        onValueChange = { reviewNotes = it },
                                        label = "Public Review Update Note",
                                        placeholder = "Complaint acknowledged and assigned for investigation",
                                        leadingIcon = null
                                    )
                                    MsmpPrimaryButton(
                                        text = if (summary.currentStatus == ComplaintStatus.SUBMITTED) {
                                            "Acknowledge & Start Review"
                                        } else {
                                            "Move to Under Review"
                                        },
                                        isLoading = uiState.isProcessing,
                                        onClick = {
                                            viewModel.acknowledgeOrReview(reviewNotes)
                                            reviewNotes = ""
                                        }
                                    )
                                }
                            }

                            MsmpCard {
                                Text(
                                    text = "Assign Municipal Department",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    uiState.departments.forEach { dept ->
                                        FilterChip(
                                            selected = selectedDepartmentId == dept.departmentId,
                                            onClick = { selectedDepartmentId = dept.departmentId },
                                            label = { Text(dept.name) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = NavyPrimary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        )
                                    }
                                }
                                MsmpTextField(
                                    value = assignmentReason,
                                    onValueChange = { assignmentReason = it },
                                    label = "Department Routing Reason",
                                    leadingIcon = null
                                )
                                MsmpOutlinedButton(
                                    text = "Assign Selected Department",
                                    enabled = selectedDepartmentId != null && !uiState.isProcessing,
                                    onClick = {
                                        selectedDepartmentId?.let { deptId ->
                                            viewModel.assignDepartment(deptId, assignmentReason)
                                            assignmentReason = ""
                                        }
                                    }
                                )
                            }

                            if (summary.currentStatus !in setOf(ComplaintStatus.RESOLVED, ComplaintStatus.REJECTED)) {
                                MsmpCard {
                                    Text(
                                        text = "Request Citizen Clarification or Escalate",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                    MsmpTextField(
                                        value = infoPrompt,
                                        onValueChange = { infoPrompt = it },
                                        label = "Information Requested from Citizen",
                                        leadingIcon = null
                                    )
                                    MsmpOutlinedButton(
                                        text = "Request Additional Information",
                                        enabled = !uiState.isProcessing,
                                        onClick = {
                                            viewModel.requestInformation(infoPrompt)
                                            infoPrompt = ""
                                        }
                                    )
                                    if (!summary.isEscalated) {
                                        HorizontalDivider(color = DividerLight)
                                        MsmpTextField(
                                            value = escalationReason,
                                            onValueChange = { escalationReason = it },
                                            label = "Escalation Reason",
                                            leadingIcon = null
                                        )
                                        MsmpOutlinedButton(
                                            text = "Escalate Complaint",
                                            enabled = !uiState.isProcessing,
                                            onClick = {
                                                viewModel.escalate(escalationReason)
                                                escalationReason = ""
                                            }
                                        )
                                    }
                                }

                                MsmpCard {
                                    Text(
                                        text = "Resolve or Reject Complaint",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = resolveAsApproved,
                                            onClick = { resolveAsApproved = true },
                                            label = { Text("Resolve") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = SuccessGreen,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        )
                                        FilterChip(
                                            selected = !resolveAsApproved,
                                            onClick = { resolveAsApproved = false },
                                            label = { Text("Reject") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = ErrorRed,
                                                selectedLabelColor = MaterialTheme.colorScheme.onError
                                            )
                                        )
                                    }
                                    MsmpTextField(
                                        value = resolutionSummary,
                                        onValueChange = { resolutionSummary = it },
                                        label = "Outcome Summary",
                                        leadingIcon = null
                                    )
                                    OutlinedTextField(
                                        value = resolutionReason,
                                        onValueChange = { resolutionReason = it },
                                        label = { Text("Formal Decision Reason") },
                                        modifier = Modifier.fillMaxWidth(),
                                        minLines = 3
                                    )
                                    MsmpTextField(
                                        value = correctiveAction,
                                        onValueChange = { correctiveAction = it },
                                        label = "Corrective Action (Optional)",
                                        leadingIcon = null
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Allow citizen to appeal this outcome",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Switch(
                                            checked = isAppealable,
                                            onCheckedChange = { isAppealable = it }
                                        )
                                    }
                                    MsmpPrimaryButton(
                                        text = if (resolveAsApproved) "Record Resolution" else "Record Rejection",
                                        isLoading = uiState.isProcessing,
                                        onClick = {
                                            viewModel.resolveOrReject(
                                                isResolved = resolveAsApproved,
                                                summary = resolutionSummary,
                                                reason = resolutionReason,
                                                correctiveAction = correctiveAction,
                                                isAppealable = isAppealable
                                            )
                                        }
                                    )
                                }
                            } else {
                                MsmpCard {
                                    Text(
                                        text = "Close Completed Complaint",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                    MsmpTextField(
                                        value = closingNotes,
                                        onValueChange = { closingNotes = it },
                                        label = "Closure Remarks",
                                        leadingIcon = null
                                    )
                                    MsmpPrimaryButton(
                                        text = "Close Complaint Record",
                                        isLoading = uiState.isProcessing,
                                        onClick = {
                                            viewModel.closeComplaint(closingNotes)
                                            closingNotes = ""
                                        }
                                    )
                                }
                            }
                        }

                        MsmpCard {
                            Text(
                                text = "Full Status History (${detail.statusHistory.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            detail.statusHistory.forEach { step ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = step.newStatus.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = NavyPrimary
                                        )
                                        StatusTagChip(
                                            label = if (step.isCitizenVisible) "Citizen Visible" else "Officer Internal",
                                            backgroundColor = if (step.isCitizenVisible) AccentBlueSurface else WarningContainer,
                                            textColor = if (step.isCitizenVisible) NavyPrimary else WarningAmber
                                        )
                                    }
                                    Text(text = step.reason, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = "${step.changedByName} · ${formatBatch11Timestamp(step.changedAtEpochMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                HorizontalDivider(color = DividerLight)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
