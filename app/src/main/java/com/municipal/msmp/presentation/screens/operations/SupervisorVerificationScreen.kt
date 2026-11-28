package com.municipal.msmp.presentation.screens.operations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.municipal.msmp.domain.model.MaintenanceEvidenceRecord
import com.municipal.msmp.domain.model.VerificationDecision
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.maintenance.MaintenancePriorityBadge
import com.municipal.msmp.presentation.screens.maintenance.MaintenanceStatusBadge
import com.municipal.msmp.presentation.screens.maintenance.ManagedAttachmentThumbnail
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
import java.text.DateFormat
import java.util.Date

@Composable
fun SupervisorVerificationScreen(
    viewModel: SupervisorVerificationViewModel,
    attachmentStorageManager: AttachmentStorageManager,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val detail = uiState.detail
    val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

    var verificationComments by remember { mutableStateOf("") }
    var enlargedEvidence by remember { mutableStateOf<MaintenanceEvidenceRecord?>(null) }

    enlargedEvidence?.let { ev ->
        AlertDialog(
            onDismissRequest = { enlargedEvidence = null },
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
                TextButton(onClick = { enlargedEvidence = null }) { Text("Close") }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = detail?.requestReference ?: "Supervisor Verification",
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
                            Text("Loading verification details...")
                        }
                    }
                } else if (detail == null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Not Found",
                        message = "Maintenance request not found.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    if (uiState.actionSuccessMessage != null) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.CheckCircle,
                            title = "Verification Recorded",
                            message = uiState.actionSuccessMessage.orEmpty(),
                            containerColor = SuccessContainer,
                            contentColor = SuccessGreen
                        )
                    }
                    if (uiState.actionErrorMessage != null) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Verification Policy Notice",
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
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            detail.priority?.let { MaintenancePriorityBadge(priority = it) }
                            detail.assignedDepartmentName?.let {
                                Surface(shape = MaterialTheme.shapes.extraSmall, color = AccentBlueSurface) {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NavyPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        detail.activeAssignment?.let { active ->
                            Text(
                                text = "Assigned Technician: ${active.technicianName} (${active.technicianEmployeeNumber ?: ""})",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    OperationalEvidenceSectionCard(
                        evidence = detail.evidence,
                        attachmentStorageManager = attachmentStorageManager,
                        onSelectPhoto = { enlargedEvidence = it }
                    )

                    MsmpCard {
                        Text(
                            text = "Work Notes, Materials & Checklist Responses",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (detail.workNotes.isEmpty() && detail.materials.isEmpty() && detail.checklistResponses.isEmpty()) {
                            Text(
                                text = "No technician work notes, materials, or checklist responses logged yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            detail.workNotes.forEach { note ->
                                Text(
                                    text = "[${note.noteCategory.displayName}] ${note.noteText} — ${note.authorName}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            detail.materials.forEach { mat ->
                                Text(
                                    text = "[Material] ${mat.quantity} ${mat.unitOfMeasurement} · ${mat.materialDescription}" +
                                        (mat.inventoryItemCode?.let { " ($it)" } ?: ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            if (detail.checklistResponses.isNotEmpty()) {
                                HorizontalDivider(color = DividerLight)
                                detail.checklistResponses.forEach { resp ->
                                    Text(
                                        text = "Round ${resp.submissionRound} · [${if (resp.isChecked) "CONFIRMED" else "UNCHECKED"}] ${resp.checklistTitle}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (resp.isChecked) SuccessGreen else ErrorRed
                                    )
                                }
                            }
                        }
                    }

                    val latest = detail.latestVerification
                    if (latest != null) {
                        MsmpCard {
                            Text(
                                text = "Completion Report (Round ${latest.submissionRound})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text(
                                text = "Submitted by ${latest.submittedByName} on ${dateFormat.format(Date(latest.submittedAtEpochMillis))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = latest.workCompletedDescription,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            latest.outstandingIssues?.let {
                                Text(
                                    text = "Outstanding Issues: $it",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarningAmber
                                )
                            }
                            latest.technicianComments?.let {
                                Text(
                                    text = "Technician Comments: $it",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }

                            if (latest.verificationStatus.equals("PENDING_VERIFICATION", ignoreCase = true)) {
                                HorizontalDivider(color = DividerLight)
                                if (uiState.isSelfVerificationBlocked) {
                                    MsmpNoticeBanner(
                                        icon = Icons.Outlined.WarningAmber,
                                        title = "Independent Verification Required",
                                        message = "You cannot verify work that you executed or submitted. Another authorized Supervisor must inspect and verify this completion.",
                                        containerColor = ErrorContainer,
                                        contentColor = ErrorRed
                                    )
                                } else {
                                    OutlinedTextField(
                                        value = verificationComments,
                                        onValueChange = { verificationComments = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Verification Comments (Required if returning for rework)") },
                                        minLines = 2
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        MsmpPrimaryButton(
                                            text = "Approve & Complete",
                                            isLoading = uiState.isSubmittingAction,
                                            onClick = {
                                                viewModel.submitVerificationDecision(
                                                    decision = VerificationDecision.APPROVE_COMPLETION,
                                                    comments = verificationComments
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                viewModel.submitVerificationDecision(
                                                    decision = VerificationDecision.RETURN_FOR_REWORK,
                                                    comments = verificationComments
                                                )
                                            },
                                            enabled = !uiState.isSubmittingAction,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Return for Rework", color = ErrorRed)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (detail.verifications.isNotEmpty()) {
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.VerifiedUser,
                                    contentDescription = null,
                                    tint = NavyPrimary
                                )
                                Text(
                                    text = "Multi-Round Verification History",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                            }
                            detail.verifications.forEach { ver ->
                                Text(
                                    text = "Round ${ver.submissionRound} · ${ver.verificationStatus}" +
                                        (ver.verifiedByName?.let { " by $it" } ?: "") +
                                        (ver.verificationComments?.let { " — $it" } ?: ""),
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
