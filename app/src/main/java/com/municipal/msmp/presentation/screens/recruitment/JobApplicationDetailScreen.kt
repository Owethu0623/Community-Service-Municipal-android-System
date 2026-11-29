package com.municipal.msmp.presentation.screens.recruitment

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.AppointmentOfferStatus
import com.municipal.msmp.domain.model.InterviewCandidateResponseStatus
import com.municipal.msmp.domain.model.InterviewRecord
import com.municipal.msmp.domain.model.InterviewStatus
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.domain.model.RecruitmentDocumentType
import com.municipal.msmp.domain.model.formatCurrencyCents
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.model.formatTimeMinutes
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
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer
import java.text.DateFormat
import java.util.Date

@Composable
fun JobApplicationDetailScreen(
    viewModel: JobApplicationDetailViewModel,
    onNavigateBack: () -> Unit,
    onResumeDraft: (vacancyId: Long, draftId: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedDocType by remember { mutableStateOf(RecruitmentDocumentType.SUPPORTING_DOCUMENT) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var rsvpTarget by remember { mutableStateOf<Pair<InterviewRecord, InterviewCandidateResponseStatus>?>(null) }
    var rsvpNotes by remember { mutableStateOf("") }
    var offerActionTarget by remember { mutableStateOf<Boolean?>(null) }
    var offerResponseNotes by remember { mutableStateOf("") }

    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.uploadAdditionalDocument(uri, selectedDocType)
        }
    }

    rsvpTarget?.let { (interview, statusChoice) ->
        val requiresRsvpReason = statusChoice != InterviewCandidateResponseStatus.CONFIRMED
        val isRsvpNotesValid = !requiresRsvpReason || rsvpNotes.trim().length >= 4
        AlertDialog(
            onDismissRequest = { rsvpTarget = null },
            title = { Text("${statusChoice.displayName} (Round ${interview.interviewRound})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${formatEpochDay(interview.interviewDateEpochDay)} · ${formatTimeMinutes(interview.startTimeMinutes)}–${formatTimeMinutes(interview.endTimeMinutes)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = rsvpNotes,
                        onValueChange = { rsvpNotes = it },
                        label = {
                            Text(
                                if (statusChoice == InterviewCandidateResponseStatus.CONFIRMED) "Notes (Optional)"
                                else "Reason / Preferred Times *"
                            )
                        },
                        isError = requiresRsvpReason && !isRsvpNotesValid,
                        supportingText = if (requiresRsvpReason && !isRsvpNotesValid) {
                            { Text("Enter at least 4 characters explaining your request or reason.") }
                        } else null,
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.respondToInterviewInvitation(
                            interviewId = interview.interviewId,
                            responseStatus = statusChoice,
                            notes = rsvpNotes.takeIf { it.isNotBlank() }
                        )
                        rsvpNotes = ""
                        rsvpTarget = null
                    },
                    enabled = isRsvpNotesValid
                ) { Text("Submit Response") }
            },
            dismissButton = {
                TextButton(onClick = { rsvpTarget = null }) { Text("Cancel") }
            }
        )
    }

    offerActionTarget?.let { acceptChoice ->
        val requiresOfferDeclineReason = !acceptChoice
        val isOfferNotesValid = !requiresOfferDeclineReason || offerResponseNotes.trim().length >= 4
        AlertDialog(
            onDismissRequest = { offerActionTarget = null },
            title = { Text(if (acceptChoice) "Accept Appointment Offer" else "Decline Appointment Offer") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (acceptChoice) {
                            "Confirm acceptance of this municipal appointment offer."
                        } else {
                            "Provide a brief reason for declining this appointment offer."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = offerResponseNotes,
                        onValueChange = { offerResponseNotes = it },
                        label = { Text(if (acceptChoice) "Acceptance Notes (Optional)" else "Decline Reason *") },
                        isError = requiresOfferDeclineReason && !isOfferNotesValid,
                        supportingText = if (requiresOfferDeclineReason && !isOfferNotesValid) {
                            { Text("Enter at least 4 characters explaining why you are declining.") }
                        } else null,
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.respondToAppointmentOffer(
                            accept = acceptChoice,
                            notes = offerResponseNotes.takeIf { it.isNotBlank() }
                        )
                        offerResponseNotes = ""
                        offerActionTarget = null
                    },
                    enabled = isOfferNotesValid
                ) {
                    Text(
                        text = if (acceptChoice) "Confirm Acceptance" else "Decline Offer",
                        color = if (acceptChoice) SuccessGreen else ErrorRed
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { offerActionTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (showWithdrawDialog) {
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            title = { Text("Withdraw Job Application") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Are you sure you want to withdraw this municipal job application? This action cannot be undone.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.withdrawApplication(reason)
                        showWithdrawDialog = false
                    }
                ) {
                    Text("Confirm Withdrawal", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWithdrawDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Application Tracking",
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
                    .widthIn(max = 880.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                uiState.statusBanner?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Updated",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }

                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Notice",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                when {
                    uiState.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    uiState.application != null -> {
                        val app = uiState.application!!

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = app.applicationReference,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                ApplicationStatusBadge(status = app.status)
                            }
                            Text(
                                text = app.vacancyTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${app.vacancyReference} · ${app.departmentName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = app.status.description,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            app.applicantFeedback?.let { feedback ->
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.Info,
                                    title = "Human Resources Update",
                                    message = feedback,
                                    containerColor = AccentBlueSurface,
                                    contentColor = NavyPrimary
                                )
                            }
                        }

                        if (app.correctionRequested && app.allowResubmission) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Info,
                                title = "Corrections Requested by Human Resources",
                                message = app.correctionRequestReason
                                    ?: "Please review your application details and supporting files, then resubmit.",
                                containerColor = WarningContainer,
                                contentColor = WarningAmber
                            )
                            MsmpPrimaryButton(
                                text = "Edit & Resubmit Requested Corrections",
                                onClick = { onResumeDraft(app.vacancyId, app.applicationId) }
                            )
                        }

                        if (app.offerStatus != AppointmentOfferStatus.NONE) {
                            MsmpCard {
                                Text(
                                    text = "Municipal Appointment Offer · ${app.offerStatus.displayName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (app.offerStatus == AppointmentOfferStatus.OFFER_DECLINED) ErrorRed else SuccessGreen
                                )
                                app.offerSalaryCents?.let { salary ->
                                    Text(
                                        text = "Offered Annual Remuneration: ${formatCurrencyCents(salary)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                }
                                app.offerStartDateEpochDay?.let { startDay ->
                                    Text(
                                        text = "Proposed Start Date: ${formatEpochDay(startDay)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                app.offerNotes?.takeIf { it.isNotBlank() }?.let { notes ->
                                    Text(
                                        text = "Offer Terms: $notes",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                if (app.offerStatus == AppointmentOfferStatus.OFFER_EXTENDED) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MsmpPrimaryButton(
                                            text = "Accept Offer",
                                            onClick = { offerActionTarget = true },
                                            enabled = !uiState.isBusy,
                                            modifier = Modifier.weight(1f)
                                        )
                                        MsmpOutlinedButton(
                                            text = "Decline Offer",
                                            onClick = { offerActionTarget = false },
                                            enabled = !uiState.isBusy,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        app.convertedEmployeeProfileId?.let { empId ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircle,
                                title = "Employee Onboarding Record Created",
                                message = "Your appointment has been onboarded into the Municipal Employee Directory (Employee Profile #$empId). System login role changes remain separately governed by System Administration.",
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                        }

                        if (app.interviews.isNotEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "Scheduled Interviews & Invitations",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                app.interviews.forEachIndexed { idx, interview ->
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Outlined.Event, contentDescription = null, tint = NavyPrimary)
                                            Column {
                                                Text(
                                                    text = "Round ${interview.interviewRound} · ${interview.mode.displayName} (${interview.status.displayName})",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = "${formatEpochDay(interview.interviewDateEpochDay)} · ${formatTimeMinutes(interview.startTimeMinutes)}–${formatTimeMinutes(interview.endTimeMinutes)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = NavyPrimary
                                                )
                                                Text(
                                                    text = "Location / Link: ${interview.locationOrLink}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                                interview.applicantInstructions?.let { instr ->
                                                    Text(
                                                        text = "Instructions: $instr",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextSecondary
                                                    )
                                                }
                                                Text(
                                                    text = "Your RSVP: ${interview.candidateResponseStatus.displayName}" +
                                                        (interview.candidateResponseNotes?.let { " ($it)" } ?: ""),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = when (interview.candidateResponseStatus) {
                                                        InterviewCandidateResponseStatus.CONFIRMED -> SuccessGreen
                                                        InterviewCandidateResponseStatus.DECLINED -> ErrorRed
                                                        InterviewCandidateResponseStatus.RESCHEDULE_REQUESTED -> WarningAmber
                                                        InterviewCandidateResponseStatus.PENDING -> NavyPrimary
                                                    }
                                                )
                                            }
                                        }
                                        if (interview.status == InterviewStatus.SCHEDULED) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                MsmpPrimaryButton(
                                                    text = "Confirm",
                                                    onClick = {
                                                        rsvpNotes = ""
                                                        rsvpTarget = interview to InterviewCandidateResponseStatus.CONFIRMED
                                                    },
                                                    enabled = !uiState.isBusy,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                MsmpOutlinedButton(
                                                    text = "Reschedule",
                                                    onClick = {
                                                        rsvpNotes = ""
                                                        rsvpTarget = interview to InterviewCandidateResponseStatus.RESCHEDULE_REQUESTED
                                                    },
                                                    enabled = !uiState.isBusy,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                MsmpOutlinedButton(
                                                    text = "Decline",
                                                    onClick = {
                                                        rsvpNotes = ""
                                                        rsvpTarget = interview to InterviewCandidateResponseStatus.DECLINED
                                                    },
                                                    enabled = !uiState.isBusy,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                    if (idx < app.interviews.lastIndex) HorizontalDivider()
                                }
                            }
                        }

                        MsmpCard {
                            Text(
                                text = "Submitted Details",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text(
                                text = "Applicant: ${app.applicantFullName} · ${app.emailAddress} · ${app.phoneNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            if (app.qualifications.isNotEmpty()) {
                                Text(
                                    text = "Qualifications: ${app.qualifications.joinToString { "${it.qualificationTitle} (${it.institutionName})" }}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (app.employmentHistory.isNotEmpty()) {
                                Text(
                                    text = "Experience: ${app.employmentHistory.joinToString { "${it.jobTitle} at ${it.employerName}" }}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (app.skills.isNotEmpty()) {
                                Text(
                                    text = "Skills: ${app.skills.joinToString { it.skillName }}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (app.motivationSummary.isNotBlank()) {
                                Text(
                                    text = "Motivation: ${app.motivationSummary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        MsmpCard {
                            Text(
                                text = "Uploaded Documents (${app.documents.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (app.documents.isEmpty()) {
                                Text(
                                    text = "No documents uploaded yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
                                app.documents.forEach { doc ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Outlined.AttachFile, contentDescription = null, tint = NavyPrimary)
                                            Column {
                                                Text(
                                                    text = doc.fileName,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = "${doc.documentType.displayName} · ${doc.fileSizeBytes / 1024} KB",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                        if (app.status == JobApplicationStatus.DRAFT) {
                                            IconButton(
                                                onClick = { viewModel.deleteDraftDocument(doc.documentId) },
                                                enabled = !uiState.isBusy
                                            ) {
                                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete draft document")
                                            }
                                        }
                                    }
                                }
                            }

                            if (app.status.allowsApplicantDocumentUpload) {
                                HorizontalDivider()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RecruitmentDocumentType.entries.forEach { type ->
                                        FilterChip(
                                            selected = selectedDocType == type,
                                            onClick = { selectedDocType = type },
                                            label = { Text(type.displayName) }
                                        )
                                    }
                                }
                                MsmpOutlinedButton(
                                    text = "Upload Additional ${selectedDocType.displayName}",
                                    onClick = {
                                        docPickerLauncher.launch(
                                            arrayOf("application/pdf", "image/jpeg", "image/png", "image/webp", "text/plain")
                                        )
                                    },
                                    enabled = !uiState.isBusy
                                )
                            }
                        }

                        MsmpCard {
                            Text(
                                text = "Public Status Timeline",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            val dateFmt = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                            if (app.statusHistory.isEmpty()) {
                                Text(
                                    text = "No status transitions recorded yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
                                app.statusHistory.forEachIndexed { idx, history ->
                                    val actorLabel = if (history.changedByUserId == app.applicantUserId) "You" else "Municipal HR"
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "${history.newStatus.displayName} · ${dateFmt.format(Date(history.changedAtEpochMillis))}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                        Text(
                                            text = "Recorded by: $actorLabel",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NavyPrimary
                                        )
                                        Text(
                                            text = history.changeReason,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    if (idx < app.statusHistory.lastIndex) HorizontalDivider()
                                }
                            }
                        }

                        if (app.status == JobApplicationStatus.DRAFT) {
                            MsmpPrimaryButton(
                                text = "Resume & Submit Draft",
                                onClick = { onResumeDraft(app.vacancyId, app.applicationId) }
                            )
                        }
                        if (app.status.allowsWithdrawal) {
                            MsmpOutlinedButton(
                                text = "Withdraw Application",
                                onClick = { showWithdrawDialog = true },
                                enabled = !uiState.isBusy
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
