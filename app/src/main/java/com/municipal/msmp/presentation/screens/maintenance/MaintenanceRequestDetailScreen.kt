package com.municipal.msmp.presentation.screens.maintenance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import com.municipal.msmp.domain.model.MaintenanceAttachment
import com.municipal.msmp.domain.model.MaintenanceRequestDetail
import com.municipal.msmp.domain.model.RequestStatusHistoryItem
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSoft
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.DividerLight
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MaintenanceRequestDetailScreen(
    viewModel: MaintenanceRequestDetailViewModel,
    attachmentStorageManager: AttachmentStorageManager,
    onNavigateBack: () -> Unit,
    onEditRequest: (requestId: Long, categoryId: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCancelDialog by remember { mutableStateOf(false) }
    var cancellationReason by remember { mutableStateOf("") }
    var enlargedAttachment by remember { mutableStateOf<MaintenanceAttachment?>(null) }

    val detail = uiState.detail

    if (showCancelDialog && detail != null) {
        val isDirectCancel = detail.canCitizenCancelDirectly
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = {
                Text(
                    text = if (isDirectCancel) "Cancel Service Request" else "Request Cancellation",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isDirectCancel) {
                            "Cancelling ${detail.requestReference} preserves the ticket and status timeline in your history as Cancelled."
                        } else {
                            "Field work is already ${detail.status.citizenLabel.lowercase(Locale.US)}. Submitting this form logs a cancellation request for supervisor review without removing operational status."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = cancellationReason,
                        onValueChange = { cancellationReason = it },
                        label = { Text("Reason *") },
                        placeholder = { Text("e.g. Issue resolved or duplicate submission") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.cancelOrRequestCancellation(cancellationReason)
                        cancellationReason = ""
                        showCancelDialog = false
                    }
                ) {
                    Text(
                        text = if (isDirectCancel) "Confirm Cancellation" else "Submit Request",
                        color = ErrorRed
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("Keep Request")
                }
            }
        )
    }

    enlargedAttachment?.let { attachment ->
        AlertDialog(
            onDismissRequest = { enlargedAttachment = null },
            title = { Text(attachment.fileName, style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ManagedAttachmentThumbnail(
                        relativeStoragePath = attachment.relativeStoragePath,
                        storageManager = attachmentStorageManager,
                        contentDescription = attachment.fileName,
                        maxDimensionPx = 1080,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    )
                    Text(
                        text = "${attachment.mimeType} · ${formatFileSizeReadable(attachment.fileSizeBytes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { enlargedAttachment = null }) {
                    Text("Close")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = detail?.requestReference ?: "Request Details",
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
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(
                                text = "Loading service request details...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                } else if (uiState.errorMessage != null || detail == null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Request Unavailable",
                        message = uiState.errorMessage ?: "Service request could not be found.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    if (uiState.actionSuccessMessage != null) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.CheckCircle,
                            title = "Update Saved",
                            message = uiState.actionSuccessMessage.orEmpty(),
                            containerColor = SuccessContainer,
                            contentColor = SuccessGreen
                        )
                    }

                    if (uiState.actionErrorMessage != null) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Action Notice",
                            message = uiState.actionErrorMessage.orEmpty(),
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    DetailHeaderCard(detail = detail)
                    DetailLocationCard(detail = detail)
                    DetailPhotosCard(
                        detail = detail,
                        attachmentStorageManager = attachmentStorageManager,
                        onPhotoClick = { enlargedAttachment = it }
                    )
                    DetailStatusTimelineCard(history = detail.statusHistory)
                    DetailCommentsCard(
                        detail = detail,
                        followUpText = uiState.followUpCommentText,
                        isSubmitting = uiState.isSubmittingAction,
                        onFollowUpChanged = viewModel::onFollowUpCommentChanged,
                        onSubmitComment = viewModel::submitFollowUpComment
                    )

                    if (detail.canCitizenEdit) {
                        MsmpPrimaryButton(
                            text = "Edit Request Details",
                            onClick = { onEditRequest(detail.requestId, detail.category.categoryId) }
                        )
                    }

                    if (detail.canCitizenCancelDirectly || detail.canCitizenRequestCancellation) {
                        OutlinedButton(
                            onClick = { showCancelDialog = true },
                            enabled = !uiState.isSubmittingAction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.2.dp, ErrorRed),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                        ) {
                            Text(
                                text = if (detail.canCitizenCancelDirectly) {
                                    "Cancel Maintenance Request"
                                } else {
                                    "Request Cancellation"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun DetailHeaderCard(detail: MaintenanceRequestDetail) {
    val dateFormatter = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

    MsmpCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = AccentBlueSurface
            ) {
                Text(
                    text = detail.requestReference,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            MaintenanceStatusBadge(status = detail.status)
        }

        Text(
            text = detail.title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = iconForMaintenanceCategory(detail.category.iconKey),
                contentDescription = null,
                tint = NavyPrimary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = detail.category.name,
                style = MaterialTheme.typography.labelLarge,
                color = NavyPrimary
            )
            detail.priority?.let { priority ->
                MaintenancePriorityBadge(priority = priority)
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = AccentBlueSurface
        ) {
            Text(
                text = detail.status.citizenDescription,
                style = MaterialTheme.typography.bodySmall,
                color = NavyPrimary,
                modifier = Modifier.padding(12.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Problem Description",
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )
            Text(
                text = detail.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (detail.assignedDepartmentName != null || detail.assignedTechnicianPublicLabel != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Engineering,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        detail.assignedDepartmentName?.let { dept ->
                            Text(
                                text = "Assigned Department: $dept",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        detail.assignedTechnicianPublicLabel?.let { techLabel ->
                            Text(
                                text = "Assigned Crew: $techLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "Submitted: ${dateFormatter.format(Date(detail.submittedAtEpochMillis))} · Last Updated: ${dateFormatter.format(Date(detail.updatedAtEpochMillis))}",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@Composable
private fun DetailLocationCard(detail: MaintenanceRequestDetail) {
    MsmpCard {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = NavyPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Location Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = NavyPrimary
            )
        }

        Text(
            text = "${detail.location.streetName}, ${detail.location.suburbOrArea}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = detail.location.locationDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        detail.location.municipalWard?.let { ward ->
            Text(
                text = "Municipal Ward: $ward",
                style = MaterialTheme.typography.bodySmall,
                color = NavyPrimary
            )
        }
        detail.location.additionalInstructions?.let { instructions ->
            Text(
                text = "Access Notes: $instructions",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        if (detail.location.latitude != null && detail.location.longitude != null) {
            Text(
                text = String.format(
                    Locale.US,
                    "GPS Coordinates: %.5f, %.5f",
                    detail.location.latitude,
                    detail.location.longitude
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun DetailPhotosCard(
    detail: MaintenanceRequestDetail,
    attachmentStorageManager: AttachmentStorageManager,
    onPhotoClick: (MaintenanceAttachment) -> Unit
) {
    MsmpCard {
        Text(
            text = "Uploaded Photographs (${detail.attachments.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = NavyPrimary
        )

        if (detail.attachments.isEmpty()) {
            Text(
                text = "No photographs were attached to this service request.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                detail.attachments.forEach { attachment ->
                    Column(
                        modifier = Modifier
                            .width(128.dp)
                            .clickable { onPhotoClick(attachment) },
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ManagedAttachmentThumbnail(
                            relativeStoragePath = attachment.relativeStoragePath,
                            storageManager = attachmentStorageManager,
                            contentDescription = attachment.fileName,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                        )
                        Text(
                            text = attachment.fileName,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailStatusTimelineCard(
    history: List<RequestStatusHistoryItem>
) {
    val dateFormatter = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

    MsmpCard {
        Text(
            text = "Status Progress Timeline",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = NavyPrimary
        )

        if (history.isEmpty()) {
            Text(
                text = "No status transitions recorded yet.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                history.forEachIndexed { index, item ->
                    val isLast = index == history.lastIndex
                    val dotColor = if (isLast) NavyPrimary else AccentBlueSoft

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .size(12.dp)
                                    .background(color = dotColor, shape = CircleShape)
                            )
                            if (!isLast) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(48.dp)
                                        .background(DividerLight)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = if (isLast) 0.dp else 14.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MaintenanceStatusBadge(status = item.newStatus)
                                Text(
                                    text = dateFormatter.format(Date(item.changedAtEpochMillis)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Text(
                                text = item.changeReason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailCommentsCard(
    detail: MaintenanceRequestDetail,
    followUpText: String,
    isSubmitting: Boolean,
    onFollowUpChanged: (String) -> Unit,
    onSubmitComment: () -> Unit
) {
    val dateFormatter = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

    MsmpCard {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = NavyPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Citizen Updates & Follow-Up Notes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = NavyPrimary
            )
        }

        if (detail.publicComments.isEmpty()) {
            Text(
                text = "No citizen-visible comments or updates yet.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                detail.publicComments.forEach { comment ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = if (comment.isCitizenAuthor) AccentBlueSurface else MaterialTheme.colorScheme.surfaceVariant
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
                                    text = if (comment.isCitizenAuthor) "You (Citizen)" else "Municipal Service Update",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = dateFormatter.format(Date(comment.createdAtEpochMillis)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Text(
                                text = comment.commentText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        if (!detail.status.isTerminal) {
            OutlinedTextField(
                value = followUpText,
                onValueChange = onFollowUpChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Add Follow-Up Note") },
                placeholder = { Text("Share access updates or additional context...") },
                minLines = 2,
                maxLines = 4
            )
            MsmpOutlinedButton(
                text = if (isSubmitting) "Posting Note..." else "Post Follow-Up Note",
                onClick = onSubmitComment,
                enabled = !isSubmitting && followUpText.trim().length >= 3
            )
        }
    }
}
