package com.municipal.msmp.presentation.screens.operations

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.domain.model.MaintenanceAttachment
import com.municipal.msmp.domain.model.MaintenanceEvidenceRecord
import com.municipal.msmp.domain.model.MaintenancePriority
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.ReviewDecision
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.maintenance.MaintenancePriorityBadge
import com.municipal.msmp.presentation.screens.maintenance.MaintenanceStatusBadge
import com.municipal.msmp.presentation.screens.maintenance.ManagedAttachmentThumbnail
import com.municipal.msmp.presentation.screens.maintenance.formatFileSizeReadable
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
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminRequestDetailScreen(
    viewModel: AdminRequestDetailViewModel,
    attachmentStorageManager: AttachmentStorageManager,
    onNavigateBack: () -> Unit,
    onOpenTechnicianManagement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val detail = uiState.detail
    val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

    var selectedReviewDecision by remember { mutableStateOf(ReviewDecision.APPROVE) }
    var citizenExplanation by remember { mutableStateOf("") }
    var internalReviewNotes by remember { mutableStateOf("") }
    var selectedDuplicateOriginalId by remember { mutableStateOf<Long?>(null) }

    var selectedPriority by remember(detail?.priority) {
        mutableStateOf(detail?.priority ?: MaintenancePriority.MEDIUM)
    }
    var priorityReason by remember { mutableStateOf("") }
    var selectedSlaHours by remember { mutableStateOf<Int?>(null) }

    var selectedDepartmentId by remember(detail?.assignedDepartmentId, uiState.departments) {
        mutableStateOf(detail?.assignedDepartmentId ?: uiState.departments.firstOrNull()?.departmentId)
    }
    var departmentReason by remember { mutableStateOf("") }

    var selectedTechnicianId by remember(detail?.assignedTechnicianUserId) {
        mutableStateOf(detail?.assignedTechnicianUserId)
    }
    var assignmentNotes by remember { mutableStateOf("") }

    var enlargedCitizenPhoto by remember { mutableStateOf<MaintenanceAttachment?>(null) }
    var enlargedEvidencePhoto by remember { mutableStateOf<MaintenanceEvidenceRecord?>(null) }

    enlargedCitizenPhoto?.let { photo ->
        AlertDialog(
            onDismissRequest = { enlargedCitizenPhoto = null },
            title = { Text(photo.fileName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ManagedAttachmentThumbnail(
                        relativeStoragePath = photo.relativeStoragePath,
                        storageManager = attachmentStorageManager,
                        contentDescription = photo.fileName,
                        maxDimensionPx = 1080,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    )
                    Text(
                        text = "${photo.mimeType} · ${formatFileSizeReadable(photo.fileSizeBytes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { enlargedCitizenPhoto = null }) { Text("Close") }
            }
        )
    }

    enlargedEvidencePhoto?.let { ev ->
        AlertDialog(
            onDismissRequest = { enlargedEvidencePhoto = null },
            title = { Text("${ev.evidenceType.displayName} · ${ev.fileName}") },
            text = {
                ManagedAttachmentThumbnail(
                    relativeStoragePath = ev.relativeStoragePath,
                    storageManager = attachmentStorageManager,
                    contentDescription = ev.fileName,
                    maxDimensionPx = 1080,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = { enlargedEvidencePhoto = null }) { Text("Close") }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = detail?.requestReference ?: "Operational Request Detail",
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
                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Loading request operational detail...")
                        }
                    }
                } else if (detail == null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Not Found",
                        message = "Maintenance request could not be loaded.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    if (uiState.actionSuccessMessage != null) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.CheckCircle,
                            title = "Action Recorded",
                            message = uiState.actionSuccessMessage.orEmpty(),
                            containerColor = SuccessContainer,
                            contentColor = SuccessGreen
                        )
                    }
                    if (uiState.actionErrorMessage != null) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Validation / Policy Notice",
                            message = uiState.actionErrorMessage.orEmpty(),
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${detail.requestReference} · ${detail.category.name}",
                                style = MaterialTheme.typography.labelLarge,
                                color = NavyPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            MaintenanceStatusBadge(status = detail.status)
                        }
                        Text(
                            text = detail.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = detail.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            detail.priority?.let { MaintenancePriorityBadge(priority = it) }
                            if (detail.assignedDepartmentName != null) {
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = AccentBlueSurface
                                ) {
                                    Text(
                                        text = detail.assignedDepartmentName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NavyPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        if (detail.duplicateOfRequestId != null) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Linked Duplicate Ticket",
                                message = "This submission is linked as a duplicate of request ID #${detail.duplicateOfRequestId}. Original ticket remains preserved.",
                                containerColor = WarningContainer,
                                contentColor = WarningAmber
                            )
                        }

                        HorizontalDivider(color = DividerLight)
                        Text(
                            text = "Citizen Reporter: ${detail.citizenFullName} (${detail.citizenEmail} · ${detail.citizenPhoneNumber})",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = NavyPrimary
                            )
                            Text(
                                text = "${detail.location.streetName}, ${detail.location.suburbOrArea}" +
                                    (detail.location.municipalWard?.let { " · $it" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = detail.location.locationDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    if (detail.citizenAttachments.isNotEmpty()) {
                        MsmpCard {
                            Text(
                                text = "Citizen Photographs (${detail.citizenAttachments.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                detail.citizenAttachments.forEach { photo ->
                                    Column(
                                        modifier = Modifier
                                            .width(120.dp)
                                            .clickable { enlargedCitizenPhoto = photo },
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        ManagedAttachmentThumbnail(
                                            relativeStoragePath = photo.relativeStoragePath,
                                            storageManager = attachmentStorageManager,
                                            contentDescription = photo.fileName,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(86.dp)
                                        )
                                        Text(
                                            text = photo.fileName,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!detail.status.isTerminal) {
                        MsmpCard {
                            Text(
                                text = "1. Administrative Intake Review",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ReviewDecision.entries.forEach { decision ->
                                    FilterChip(
                                        selected = selectedReviewDecision == decision,
                                        onClick = { selectedReviewDecision = decision },
                                        label = { Text(decision.displayName) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = NavyPrimary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    )
                                }
                            }

                            if (selectedReviewDecision == ReviewDecision.MARK_DUPLICATE) {
                                Text(
                                    text = "Select Original Ticket to Link Duplicate To:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NavyPrimary
                                )
                                if (uiState.duplicateCandidates.isEmpty()) {
                                    Text(
                                        text = "No other non-duplicate requests available in local database.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        uiState.duplicateCandidates.take(15).forEach { cand ->
                                            FilterChip(
                                                selected = selectedDuplicateOriginalId == cand.requestId,
                                                onClick = { selectedDuplicateOriginalId = cand.requestId },
                                                label = { Text("${cand.requestReference} (${cand.title.take(18)})") }
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = citizenExplanation,
                                onValueChange = { citizenExplanation = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text(
                                        if (selectedReviewDecision == ReviewDecision.REJECT ||
                                            selectedReviewDecision == ReviewDecision.REQUEST_INFO
                                        ) {
                                            "Citizen-Facing Explanation *"
                                        } else {
                                            "Citizen-Facing Note (Optional)"
                                        }
                                    )
                                },
                                minLines = 2
                            )

                            OutlinedTextField(
                                value = internalReviewNotes,
                                onValueChange = { internalReviewNotes = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Internal Staff Review Notes (Hidden from Citizens)") },
                                minLines = 2
                            )

                            MsmpPrimaryButton(
                                text = "Save Review Decision",
                                isLoading = uiState.isSubmittingAction,
                                onClick = {
                                    viewModel.submitReview(
                                        decision = selectedReviewDecision,
                                        citizenFacingExplanation = citizenExplanation,
                                        internalNotes = internalReviewNotes,
                                        duplicateOfRequestId = selectedDuplicateOriginalId
                                    )
                                }
                            )
                        }

                        MsmpCard {
                            Text(
                                text = "2. Priority & SLA Target Management",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                MaintenancePriority.entries.forEach { priority ->
                                    FilterChip(
                                        selected = selectedPriority == priority,
                                        onClick = { selectedPriority = priority },
                                        label = { Text(priority.displayName) }
                                    )
                                }
                            }
                            Text(
                                text = "Optional SLA Target Window",
                                style = MaterialTheme.typography.labelLarge
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(null to "No SLA", 4 to "4 hrs", 24 to "24 hrs", 72 to "72 hrs", 168 to "7 days")
                                    .forEach { (hours, label) ->
                                        FilterChip(
                                            selected = selectedSlaHours == hours,
                                            onClick = { selectedSlaHours = hours },
                                            label = { Text(label) }
                                        )
                                    }
                            }
                            OutlinedTextField(
                                value = priorityReason,
                                onValueChange = { priorityReason = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Priority Change Reason *") },
                                placeholder = { Text("e.g. Safety risk near school crossing") }
                            )
                            MsmpOutlinedButton(
                                text = "Apply Priority",
                                enabled = !uiState.isSubmittingAction,
                                onClick = {
                                    viewModel.updatePriority(selectedPriority, priorityReason, selectedSlaHours)
                                    priorityReason = ""
                                }
                            )
                        }

                        MsmpCard {
                            Text(
                                text = "3. Department Assignment",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                uiState.departments.forEach { dept ->
                                    FilterChip(
                                        selected = selectedDepartmentId == dept.departmentId,
                                        onClick = { selectedDepartmentId = dept.departmentId },
                                        label = { Text(dept.name) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = departmentReason,
                                onValueChange = { departmentReason = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Department Assignment Reason *") },
                                placeholder = { Text("e.g. Routed to Roads crew for asphalt repair") }
                            )
                            MsmpOutlinedButton(
                                text = "Assign Department",
                                enabled = !uiState.isSubmittingAction && selectedDepartmentId != null,
                                onClick = {
                                    selectedDepartmentId?.let { deptId ->
                                        viewModel.updateDepartment(deptId, departmentReason)
                                        departmentReason = ""
                                    }
                                }
                            )
                        }

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "4. Technician Dispatch & Assignment",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                TextButton(onClick = onOpenTechnicianManagement) {
                                    Text("Manage Roster")
                                }
                            }

                            if (uiState.technicians.isEmpty()) {
                                OperationalSectionEmptyNotice(
                                    message = "No Technician accounts provisioned yet. Provision a local Technician demo account on the Login screen to assign work."
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    uiState.technicians.forEach { tech ->
                                        val isMatched = tech.matchesCategory(detail.category.categoryId)
                                        val isSelected = selectedTechnicianId == tech.userId
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = tech.isEligibleForAssignment) {
                                                    selectedTechnicianId = tech.userId
                                                },
                                            shape = MaterialTheme.shapes.medium,
                                            color = when {
                                                !tech.isEligibleForAssignment -> SurfaceVariantGrey
                                                isSelected -> AccentBlueSurface
                                                else -> MaterialTheme.colorScheme.surface
                                            },
                                            border = BorderStroke(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) NavyPrimary else MaterialTheme.colorScheme.outlineVariant
                                            )
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "${tech.fullName} (${tech.employeeNumber})",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                    Text(
                                                        text = "Workload: ${tech.activeWorkloadCount}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = NavyPrimary
                                                    )
                                                }
                                                Text(
                                                    text = "${tech.departmentName ?: "Unassigned Dept"} · ${tech.employmentStatus.displayName}" +
                                                        if (isMatched) " · Category Skill Match" else "",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (!tech.isEligibleForAssignment) ErrorRed else if (isMatched) SuccessGreen else TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = assignmentNotes,
                                    onValueChange = { assignmentNotes = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Dispatch / Safety Instructions (Optional)") }
                                )

                                MsmpPrimaryButton(
                                    text = if (detail.activeAssignment != null) "Reassign Selected Technician" else "Assign Selected Technician",
                                    enabled = !uiState.isSubmittingAction && selectedTechnicianId != null,
                                    onClick = {
                                        selectedTechnicianId?.let { techId ->
                                            viewModel.assignTechnician(techId, assignmentNotes)
                                            assignmentNotes = ""
                                        }
                                    }
                                )
                            }
                        }
                    }

                    if (detail.evidence.isNotEmpty()) {
                        OperationalEvidenceSectionCard(
                            evidence = detail.evidence,
                            attachmentStorageManager = attachmentStorageManager,
                            onSelectPhoto = { enlargedEvidencePhoto = it }
                        )
                    }

                    if (detail.reviews.isNotEmpty() || detail.priorityHistory.isNotEmpty() || detail.statusHistory.isNotEmpty()) {
                        MsmpCard {
                            Text(
                                text = "Audit & Operational History",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            detail.reviews.forEach { rev ->
                                Text(
                                    text = "[Review · ${rev.decision.displayName}] by ${rev.reviewedByName} on ${dateFormat.format(Date(rev.reviewedAtEpochMillis))}" +
                                        (rev.internalNotes?.let { "\nInternal note: $it" } ?: ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            detail.priorityHistory.forEach { ph ->
                                Text(
                                    text = "[Priority] ${ph.previousPriority?.displayName ?: "Unset"} -> ${ph.newPriority.displayName} (${ph.changedByName}): ${ph.changeReason}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            HorizontalDivider(color = DividerLight)
                            detail.statusHistory.forEach { st ->
                                Text(
                                    text = "[${st.newStatus.citizenLabel}] ${dateFormat.format(Date(st.changedAtEpochMillis))} — ${st.changeReason}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}
