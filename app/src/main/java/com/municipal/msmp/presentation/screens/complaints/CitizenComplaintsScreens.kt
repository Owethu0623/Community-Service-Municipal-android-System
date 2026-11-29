package com.municipal.msmp.presentation.screens.complaints

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.AppealSourceModule
import com.municipal.msmp.domain.model.ComplaintCategoryCode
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
import com.municipal.msmp.presentation.theme.SurfaceVariantGrey
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComplaintsPortalScreen(
    viewModel: ComplaintsPortalViewModel,
    onNavigateBack: () -> Unit,
    onSubmitComplaint: () -> Unit,
    onSubmitAppeal: () -> Unit,
    onOpenComplaintDetail: (Long) -> Unit,
    onOpenAppealDetail: (Long) -> Unit,
    onOpenPublicParticipation: () -> Unit,
    onOpenOfficerComplaintsQueue: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Complaints & Appeals",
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
                    .widthIn(max = 820.dp)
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
                        text = "Submit Complaint",
                        onClick = onSubmitComplaint,
                        modifier = Modifier.weight(1f)
                    )
                    MsmpOutlinedButton(
                        text = "Lodge Appeal",
                        onClick = onSubmitAppeal,
                        modifier = Modifier.weight(1f)
                    )
                }

                MsmpOutlinedButton(
                    text = "Open Public Participation & Consultations",
                    onClick = onOpenPublicParticipation
                )

                if (uiState.canAccessOfficerQueue) {
                    MsmpOutlinedButton(
                        text = "Open Officer Complaints Governance Queue",
                        onClick = onOpenOfficerComplaintsQueue
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PortalTab.entries.forEach { tab ->
                        val count = if (tab == PortalTab.COMPLAINTS) uiState.complaints.size else uiState.appeals.size
                        FilterChip(
                            selected = uiState.selectedTab == tab,
                            onClick = { viewModel.selectTab(tab) },
                            label = { Text("${tab.label} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Loading complaints and appeals records...")
                        }
                    }
                } else if (uiState.selectedTab == PortalTab.COMPLAINTS) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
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

                    val filtered = if (uiState.selectedStatusFilter == null) {
                        uiState.complaints
                    } else {
                        uiState.complaints.filter { it.currentStatus == uiState.selectedStatusFilter }
                    }

                    if (filtered.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No complaints found",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text(
                                text = "You have no logged complaints matching the current filter. Submit a formal municipal complaint if a service, billing query, or staff conduct matter requires investigation.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        filtered.forEach { item ->
                            MsmpCard(
                                modifier = Modifier.clickable { onOpenComplaintDetail(item.complaintId) }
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
                                    text = "${item.categoryDisplayName} · ${item.locationDescription}" +
                                        (item.municipalWard?.let { " · $it" } ?: ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Dept: ${item.assignedDepartmentName ?: "Pending triage"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                    Text(
                                        text = formatBatch11Timestamp(item.updatedAtEpochMillis),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                } else {
                    if (uiState.appeals.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No appeals submitted",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text(
                                text = "You can lodge an appeal against resolved or rejected complaints, rejected facility bookings, unsuccessful recruitment outcomes, or disputed billing decisions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        uiState.appeals.forEach { appeal ->
                            MsmpCard(
                                modifier = Modifier.clickable { onOpenAppealDetail(appeal.appealId) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = appeal.appealReference,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                    AppealStatusChip(status = appeal.currentStatus)
                                }
                                Text(
                                    text = "${appeal.sourceModule.displayName} · ${appeal.sourceReference}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Original decision: ${appeal.originalDecision}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                appeal.finalOutcome?.let { outcome ->
                                    Text(
                                        text = "Outcome: $outcome",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = NavyPrimary
                                    )
                                }
                                Text(
                                    text = "Updated ${formatBatch11Timestamp(appeal.updatedAtEpochMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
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
fun SubmitComplaintScreen(
    viewModel: SubmitComplaintViewModel,
    onNavigateBack: () -> Unit,
    onComplaintSubmitted: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.submittedComplaintId) {
        uiState.submittedComplaintId?.let(onComplaintSubmitted)
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let(viewModel::attachDocumentUri)
    }

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Submit Municipal Complaint",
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
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LocalComplaintsStorageNotice()

                uiState.errorMessage?.let { error ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation Notice",
                        message = error,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                MsmpCard {
                    Text(
                        text = "1. Select Complaint Category",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val codes = if (uiState.categories.isNotEmpty()) {
                            uiState.categories.map { it.categoryCode }
                        } else {
                            ComplaintCategoryCode.entries
                        }
                        codes.forEach { code ->
                            FilterChip(
                                selected = uiState.selectedCategory == code,
                                onClick = { viewModel.selectCategory(code) },
                                label = { Text(code.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NavyPrimary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                    Text(
                        text = uiState.selectedCategory.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                MsmpCard {
                    Text(
                        text = "2. Complaint Details & Location",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    MsmpTextField(
                        value = uiState.title,
                        onValueChange = viewModel::onTitleChange,
                        label = "Complaint Subject / Title",
                        placeholder = "e.g., Unresolved billing query on municipal hall invoice",
                        leadingIcon = Icons.Outlined.ReportProblem
                    )
                    OutlinedTextField(
                        value = uiState.description,
                        onValueChange = viewModel::onDescriptionChange,
                        label = { Text("Detailed Description") },
                        placeholder = { Text("Describe what occurred, dates, officials or services involved, and impact.") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    MsmpTextField(
                        value = uiState.relatedReference,
                        onValueChange = viewModel::onRelatedReferenceChange,
                        label = "Related Reference (Optional)",
                        placeholder = "e.g., INV-2026-00012, MNT-2026-0005, BK-...",
                        leadingIcon = null
                    )
                    MsmpTextField(
                        value = uiState.locationDescription,
                        onValueChange = viewModel::onLocationChange,
                        label = "Location / Facility / Office",
                        placeholder = "e.g., Ward 4 Civic Centre / 18 Main Road",
                        leadingIcon = null
                    )
                    MsmpTextField(
                        value = uiState.municipalWard,
                        onValueChange = viewModel::onWardChange,
                        label = "Municipal Ward (Optional)",
                        placeholder = "e.g., Ward 4",
                        leadingIcon = null
                    )
                }

                MsmpCard {
                    Text(
                        text = "3. Supporting Evidence (Optional)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    Text(
                        text = "Attach photos, PDFs, or correspondence. Files are copied into app-managed private storage.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    MsmpOutlinedButton(
                        text = "Attach Evidence File",
                        onClick = { documentPickerLauncher.launch(arrayOf("application/pdf", "image/*")) }
                    )
                    uiState.attachments.forEach { file ->
                        EvidenceFileRow(
                            fileName = file.fileName,
                            mimeType = file.mimeType,
                            fileSizeBytes = file.fileSizeBytes,
                            onRemove = { viewModel.removeAttachment(file.relativeStoragePath) }
                        )
                    }
                }

                MsmpPrimaryButton(
                    text = "Submit Complaint",
                    isLoading = uiState.isSubmitting,
                    onClick = viewModel::submit
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun ComplaintDetailScreen(
    viewModel: ComplaintDetailViewModel,
    onNavigateBack: () -> Unit,
    onLodgeAppealForComplaint: (Long) -> Unit,
    onOpenAppealDetail: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val replyPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let(viewModel::attachReplyDocument)
    }

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Complaint Tracking",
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
                    .widthIn(max = 820.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                uiState.feedbackMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = if (uiState.isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircleOutline,
                        title = if (uiState.isError) "Action Could Not Complete" else "Update Recorded",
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
                                Text("Loading complaint record...")
                            }
                        }
                    }

                    uiState.detail == null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Complaint Unavailable",
                            message = "This complaint does not exist or you do not have permission to view it.",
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
                                text = "${summary.categoryDisplayName} · Submitted ${formatBatch11Timestamp(summary.submittedAtEpochMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            HorizontalDivider(color = DividerLight)
                            Text(
                                text = "Location: ${summary.locationDescription}" +
                                    (summary.municipalWard?.let { " ($it)" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            summary.relatedReference?.let { ref ->
                                Text(
                                    text = "Related Reference: $ref",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                text = "Assigned Department: ${summary.assignedDepartmentName ?: "Awaiting department routing"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            summary.assignedOfficerName?.let { officer ->
                                Text(
                                    text = "Assigned Officer: $officer",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        if (summary.isEscalated && !detail.escalationReason.isNullOrBlank()) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ReportProblem,
                                title = "Escalated Complaint",
                                message = detail.escalationReason,
                                containerColor = WarningContainer,
                                contentColor = WarningAmber
                            )
                        }

                        MsmpCard {
                            Text(
                                text = "Complaint Details",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text(
                                text = detail.description,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        if (!detail.informationRequestPrompt.isNullOrBlank() || detail.canReplyToInfoRequest || !detail.citizenReplyText.isNullOrBlank()) {
                            MsmpCard {
                                Text(
                                    text = "Information Request & Citizen Response",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                detail.informationRequestPrompt?.let { prompt ->
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = WarningContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Officer Request: $prompt",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarningAmber,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                                detail.citizenReplyText?.let { reply ->
                                    Text(
                                        text = "Citizen Response: $reply",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                if (detail.canReplyToInfoRequest) {
                                    OutlinedTextField(
                                        value = uiState.replyText,
                                        onValueChange = viewModel::onReplyTextChange,
                                        label = { Text("Your Response") },
                                        placeholder = { Text("Provide the requested clarification or supporting details.") },
                                        modifier = Modifier.fillMaxWidth(),
                                        minLines = 3
                                    )
                                    MsmpOutlinedButton(
                                        text = "Attach Supporting File",
                                        onClick = { replyPicker.launch(arrayOf("application/pdf", "image/*")) }
                                    )
                                    uiState.replyAttachments.forEach { file ->
                                        EvidenceFileRow(
                                            fileName = file.fileName,
                                            mimeType = file.mimeType,
                                            fileSizeBytes = file.fileSizeBytes,
                                            onRemove = { viewModel.removeReplyAttachment(file.relativeStoragePath) }
                                        )
                                    }
                                    MsmpPrimaryButton(
                                        text = "Submit Requested Information",
                                        isLoading = uiState.isSubmittingReply,
                                        onClick = viewModel::submitReply
                                    )
                                }
                            }
                        }

                        detail.resolution?.let { res ->
                            MsmpCard(
                                containerColor = if (res.outcomeStatus == ComplaintStatus.REJECTED) ErrorContainer else SuccessContainer
                            ) {
                                Text(
                                    text = "Municipal Outcome: ${res.outcomeStatus.displayName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (res.outcomeStatus == ComplaintStatus.REJECTED) ErrorRed else SuccessGreen
                                )
                                Text(
                                    text = res.resolutionSummary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Reason: ${res.reason}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                res.correctiveAction?.let { action ->
                                    Text(
                                        text = "Corrective Action: $action",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = "Recorded by ${res.resolvedByName} · ${formatBatch11Timestamp(res.resolvedAtEpochMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }

                        if (detail.existingAppealId != null) {
                            MsmpOutlinedButton(
                                text = "View Linked Appeal",
                                onClick = { onOpenAppealDetail(detail.existingAppealId) }
                            )
                        } else if (detail.canAppeal) {
                            MsmpPrimaryButton(
                                text = "Lodge Formal Appeal Against Outcome",
                                onClick = { onLodgeAppealForComplaint(summary.complaintId) }
                            )
                        }

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Evidence Attachments (${detail.attachments.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                Icon(Icons.Outlined.AttachFile, contentDescription = null, tint = NavyPrimary)
                            }
                            if (detail.attachments.isEmpty()) {
                                Text(
                                    text = "No evidence files attached.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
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

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Public Progress Timeline",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                Icon(Icons.Outlined.Visibility, contentDescription = null, tint = NavyPrimary)
                            }
                            detail.statusHistory.forEach { step ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${step.newStatus.displayName} · ${formatBatch11Timestamp(step.changedAtEpochMillis)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = step.reason,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Recorded by ${step.changedByName}",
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

@Composable
fun SubmitAppealScreen(
    viewModel: SubmitAppealViewModel,
    onNavigateBack: () -> Unit,
    onAppealSubmitted: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.submittedAppealId) {
        uiState.submittedAppealId?.let(onAppealSubmitted)
    }

    val evidencePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let(viewModel::attachEvidenceUri)
    }

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Lodge Municipal Appeal",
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
                    .widthIn(max = 800.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpNoticeBanner(
                    icon = Icons.Outlined.Gavel,
                    title = "Independent Appeal Review",
                    message = "Appeals are tracked separately from original records and reviewed by an authorised officer who is not the appellant.",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )

                uiState.errorMessage?.let { error ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation Error",
                        message = error,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Finding eligible municipal decisions...")
                        }
                    }
                } else if (uiState.eligibleTargets.isEmpty()) {
                    MsmpCard {
                        Text(
                            text = "No Eligible Decisions Found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Appeals are available for your resolved/rejected/closed complaints, rejected or completed maintenance requests, rejected/cancelled facility bookings, unsuccessful job applications, rejected payments, or issued/overdue invoices.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                } else {
                    MsmpCard {
                        Text(
                            text = "1. Select Decision to Appeal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        uiState.eligibleTargets.forEach { target ->
                            val isSelected = uiState.selectedTarget?.sourceModule == target.sourceModule &&
                                uiState.selectedTarget?.sourceRecordId == target.sourceRecordId
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = when {
                                    target.hasActiveAppeal -> SurfaceVariantGrey
                                    isSelected -> AccentBlueSurface
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) NavyPrimary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !target.hasActiveAppeal) {
                                        viewModel.selectTarget(target)
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${target.sourceModule.displayName} · ${target.sourceReference}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                        if (target.hasActiveAppeal) {
                                            StatusTagChip(
                                                label = "Appeal Active",
                                                backgroundColor = WarningContainer,
                                                textColor = WarningAmber
                                            )
                                        }
                                    }
                                    Text(
                                        text = target.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Original Decision: ${target.originalDecision} — ${target.originalDecisionSummary}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "2. Grounds of Appeal & Requested Remedy",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        OutlinedTextField(
                            value = uiState.appealReason,
                            onValueChange = viewModel::onReasonChange,
                            label = { Text("Reason & Grounds for Appeal") },
                            placeholder = { Text("Explain why the original decision should be reconsidered.") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )
                        OutlinedTextField(
                            value = uiState.requestedOutcome,
                            onValueChange = viewModel::onRequestedOutcomeChange,
                            label = { Text("Requested Outcome") },
                            placeholder = { Text("State the outcome or corrective action requested.") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                        MsmpOutlinedButton(
                            text = "Attach Supporting Evidence",
                            onClick = { evidencePicker.launch(arrayOf("application/pdf", "image/*")) }
                        )
                        uiState.evidence.forEach { file ->
                            EvidenceFileRow(
                                fileName = file.fileName,
                                mimeType = file.mimeType,
                                fileSizeBytes = file.fileSizeBytes,
                                onRemove = { viewModel.removeEvidence(file.relativeStoragePath) }
                            )
                        }
                    }

                    MsmpPrimaryButton(
                        text = "Submit Formal Appeal",
                        isLoading = uiState.isSubmitting,
                        onClick = viewModel::submit
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun AppealDetailScreen(
    viewModel: AppealDetailViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Appeal Detail",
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
                    .widthIn(max = 820.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when {
                    uiState.isLoading -> {
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator()
                                Text("Loading appeal record...")
                            }
                        }
                    }

                    uiState.detail == null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Appeal Unavailable",
                            message = "This appeal could not be found or you are not authorised to view it.",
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
                                    text = summary.appealReference,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                AppealStatusChip(status = summary.currentStatus)
                            }
                            Text(
                                text = "${summary.sourceModule.displayName} · ${summary.sourceReference}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Original Decision: ${summary.originalDecision}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "Submitted: ${formatBatch11Timestamp(summary.submittedAtEpochMillis)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            summary.assignedReviewerName?.let { reviewer ->
                                Text(
                                    text = "Assigned Reviewer: $reviewer",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyPrimary
                                )
                            }
                            summary.finalOutcome?.let { outcome ->
                                HorizontalDivider(color = DividerLight)
                                Text(
                                    text = "Final Outcome: $outcome",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                detail.finalOutcomeReason?.let { reason ->
                                    Text(
                                        text = reason,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        MsmpCard {
                            Text(
                                text = "Original Decision Context",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text(
                                text = detail.originalDecisionSummary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            HorizontalDivider(color = DividerLight)
                            Text(
                                text = "Appeal Reason",
                                style = MaterialTheme.typography.labelLarge,
                                color = NavyPrimary
                            )
                            Text(
                                text = detail.appealReason,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Requested Outcome",
                                style = MaterialTheme.typography.labelLarge,
                                color = NavyPrimary
                            )
                            Text(
                                text = detail.requestedOutcome,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        MsmpCard {
                            Text(
                                text = "Appeal Evidence (${detail.evidence.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (detail.evidence.isEmpty()) {
                                Text(
                                    text = "No supporting files uploaded.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
                                detail.evidence.forEach { ev ->
                                    EvidenceFileRow(
                                        fileName = ev.fileName,
                                        mimeType = ev.mimeType,
                                        fileSizeBytes = ev.fileSizeBytes
                                    )
                                }
                            }
                        }

                        MsmpCard {
                            Text(
                                text = "Appeal Review History",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            detail.decisions.forEach { step ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${step.newStatus.displayName} · ${step.decisionOutcome}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = step.decisionReason,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    step.remedialInstructions?.let { remedial ->
                                        Text(
                                            text = "Remedial Instructions: $remedial",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SuccessGreen
                                        )
                                    }
                                    Text(
                                        text = "Reviewer: ${step.reviewerName} · ${formatBatch11Timestamp(step.decidedAtEpochMillis)}",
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
