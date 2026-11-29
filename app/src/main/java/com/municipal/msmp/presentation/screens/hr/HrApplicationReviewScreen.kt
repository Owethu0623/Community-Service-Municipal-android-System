package com.municipal.msmp.presentation.screens.hr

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
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.municipal.msmp.domain.model.EmploymentType
import com.municipal.msmp.domain.model.HiringRecommendation
import com.municipal.msmp.domain.model.InterviewCandidateResponseStatus
import com.municipal.msmp.domain.model.InterviewMode
import com.municipal.msmp.domain.model.InterviewStatus
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.domain.model.ShortlistDecision
import com.municipal.msmp.domain.model.formatCentsAsPlainRandsInput
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.model.formatSalaryRangeCents
import com.municipal.msmp.domain.model.formatTimeMinutes
import com.municipal.msmp.domain.model.parseRandsAmountToCents
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.recruitment.ApplicationStatusBadge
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
import java.time.LocalDate
import java.util.Date

@Composable
fun HrApplicationReviewScreen(
    viewModel: HrApplicationReviewViewModel,
    onNavigateBack: () -> Unit,
    onOpenEmployeeProfile: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val app = uiState.application

    var privateNotes by remember { mutableStateOf("") }
    var publicFeedback by remember { mutableStateOf("") }
    var correctionReason by remember { mutableStateOf("") }
    var allowResubmit by remember { mutableStateOf(false) }

    var shortlistDecision by remember { mutableStateOf(ShortlistDecision.SHORTLISTED) }
    var screeningScore by remember { mutableStateOf("80") }
    var shortlistRationale by remember { mutableStateOf("") }

    var interviewDateIso by remember { mutableStateOf(LocalDate.now().plusDays(3).toString()) }
    var interviewStartHour by remember { mutableStateOf("09") }
    var interviewEndHour by remember { mutableStateOf("10") }
    var interviewMode by remember { mutableStateOf(InterviewMode.PANEL_BOARDROOM) }
    var interviewVenue by remember { mutableStateOf("Civic Centre HR Boardroom 2") }
    var interviewPanel by remember { mutableStateOf("HR Officer & Department Manager") }
    var interviewInstructions by remember { mutableStateOf("Please bring original ID and certified qualifications.") }
    var interviewInternalNotes by remember { mutableStateOf("") }

    var techScore by remember { mutableStateOf("82") }
    var commScore by remember { mutableStateOf("85") }
    var overallScore by remember { mutableStateOf("84") }
    var recommendation by remember { mutableStateOf(HiringRecommendation.RECOMMEND_APPOINTMENT) }
    var evalNotes by remember { mutableStateOf("") }
    var finalOutcome by remember { mutableStateOf(JobApplicationStatus.SELECTED) }

    var offerSalaryRands by remember { mutableStateOf("") }
    var offerStartDateIso by remember { mutableStateOf(LocalDate.now().plusDays(14).toString()) }
    var offerNotes by remember { mutableStateOf("") }

    var onboardEmpNumber by remember { mutableStateOf("") }
    var onboardDeptId by remember { mutableStateOf<Long?>(null) }
    var onboardJobTitle by remember { mutableStateOf("") }
    var onboardEmpType by remember { mutableStateOf(EmploymentType.FULL_TIME) }
    var onboardWorkLocation by remember { mutableStateOf("Civic Centre") }
    var onboardStartDateIso by remember { mutableStateOf(LocalDate.now().plusDays(14).toString()) }
    var onboardSupervisorId by remember { mutableStateOf<Long?>(null) }
    var onboardNotes by remember { mutableStateOf("") }

    LaunchedEffect(
        app?.applicationId,
        app?.internalHrNotes,
        app?.applicantFeedback,
        app?.allowResubmission,
        app?.offerStatus,
        uiState.departments.size
    ) {
        if (app != null) {
            privateNotes = app.internalHrNotes.orEmpty()
            publicFeedback = app.applicantFeedback.orEmpty()
            allowResubmit = app.allowResubmission
            if (app.correctionRequestReason != null && correctionReason.isBlank()) {
                correctionReason = app.correctionRequestReason
            }
            if (offerSalaryRands.isBlank()) {
                val defaultCents = app.offerSalaryCents ?: app.vacancy?.salaryMinCents
                offerSalaryRands = formatCentsAsPlainRandsInput(defaultCents)
            }
            if (app.offerStartDateEpochDay != null) {
                val iso = LocalDate.ofEpochDay(app.offerStartDateEpochDay).toString()
                offerStartDateIso = iso
                onboardStartDateIso = iso
            }
            if (offerNotes.isBlank()) {
                offerNotes = app.offerNotes ?: "Standard municipal appointment subject to reference and qualification verification."
            }
            if (onboardEmpNumber.isBlank()) {
                onboardEmpNumber = "EMP-APP-${app.applicationId.toString().padStart(4, '0')}"
            }
            if (onboardJobTitle.isBlank()) {
                onboardJobTitle = app.vacancyTitle
            }
            if (onboardDeptId == null) {
                onboardDeptId = app.vacancy?.departmentId
                    ?: uiState.departments.firstOrNull { it.name.equals(app.departmentName, ignoreCase = true) }?.departmentId
                    ?: uiState.departments.firstOrNull()?.departmentId
            }
            app.vacancy?.employmentType?.let { onboardEmpType = it }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "HR Candidate Review",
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

                    !uiState.hasAccess -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.Lock,
                            title = "Access Denied",
                            message = uiState.errorMessage
                                ?: "Candidate CVs, personal contact details, and private HR notes are restricted to active HR_OFFICER accounts.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        uiState.bannerMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircle,
                                title = "HR Record Saved",
                                message = msg,
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                        }

                        uiState.errorMessage?.let { err ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Error / Validation",
                                message = err,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        if (app != null) {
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
                                    text = app.applicantFullName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Post: ${app.vacancyReference} · ${app.vacancyTitle} (${app.departmentName})",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Email: ${app.emailAddress} · Phone: ${app.phoneNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "ID Number: ${app.nationalIdNumber ?: "Not provided"} · Address: ${app.residentialAddress}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }

                            MsmpCard {
                                Text(
                                    text = "Candidate Profile & Protected Documents",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.Lock,
                                    title = "Confidential Applicant Files",
                                    message = "CVs, ID copies, and academic records are stored in private app-managed local storage and restricted to HR_OFFICER and the owning applicant.",
                                    containerColor = AccentBlueSurface,
                                    contentColor = NavyPrimary
                                )
                                Text(
                                    text = "Motivation: ${app.motivationSummary}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (app.qualifications.isNotEmpty()) {
                                    Text(
                                        text = "Qualifications:\n" + app.qualifications.joinToString("\n") {
                                            "• ${it.qualificationTitle} — ${it.institutionName} (${it.nqfOrLevel}, ${it.completionYear})"
                                        },
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (app.employmentHistory.isNotEmpty()) {
                                    Text(
                                        text = "Employment History:\n" + app.employmentHistory.joinToString("\n") {
                                            "• ${it.jobTitle} at ${it.employerName} (${it.startDateLabel} – ${if (it.isCurrentRole) "Present" else it.endDateLabel})"
                                        },
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (app.skills.isNotEmpty()) {
                                    Text(
                                        text = "Skills: ${app.skills.joinToString { "${it.skillName} (${it.yearsExperience}y)" }}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                HorizontalDivider()
                                Text(
                                    text = "Uploaded Candidate Files (${app.documents.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NavyPrimary
                                )
                                app.documents.forEach { doc ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Outlined.AttachFile, contentDescription = null, tint = NavyPrimary)
                                        Text(
                                            text = "${doc.documentType.displayName}: ${doc.fileName} (${doc.fileSizeBytes / 1024} KB · ${doc.mimeType})",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }

                            MsmpCard {
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.Lock,
                                    title = "Private Internal HR Notes & Correction Control",
                                    message = "Internal HR notes below are strictly private and never exposed on the candidate portal.",
                                    containerColor = WarningContainer,
                                    contentColor = WarningAmber
                                )
                                if (app.correctionRequested) {
                                    MsmpNoticeBanner(
                                        icon = Icons.Outlined.Info,
                                        title = "Corrections Currently Requested",
                                        message = app.correctionRequestReason ?: "Candidate has been asked to update and resubmit their application.",
                                        containerColor = AccentBlueSurface,
                                        contentColor = NavyPrimary
                                    )
                                }
                                OutlinedTextField(
                                    value = privateNotes,
                                    onValueChange = { privateNotes = it },
                                    label = { Text("Internal HR Notes (Private)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 2
                                )
                                OutlinedTextField(
                                    value = publicFeedback,
                                    onValueChange = { publicFeedback = it },
                                    label = { Text("Public Feedback to Candidate (Optional)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 2
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MsmpOutlinedButton(
                                        text = "Save Private Notes",
                                        onClick = { viewModel.saveInternalHrNotes(privateNotes) },
                                        modifier = Modifier.weight(1f),
                                        enabled = !uiState.isBusy
                                    )
                                    if (app.status == JobApplicationStatus.SUBMITTED) {
                                        MsmpPrimaryButton(
                                            text = "Mark Under Review",
                                            onClick = { viewModel.markUnderReview(privateNotes, publicFeedback) },
                                            modifier = Modifier.weight(1f),
                                            isLoading = uiState.isBusy
                                        )
                                    }
                                }
                                if (app.status != JobApplicationStatus.DRAFT && !app.status.isTerminal) {
                                    HorizontalDivider()
                                    OutlinedTextField(
                                        value = correctionReason,
                                        onValueChange = { correctionReason = it },
                                        label = { Text("Correction Request Reason (Visible to Candidate)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        minLines = 2
                                    )
                                    MsmpOutlinedButton(
                                        text = "Request Candidate Corrections & Unlock Edit",
                                        onClick = { viewModel.requestCorrection(correctionReason) },
                                        enabled = !uiState.isBusy
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = allowResubmit,
                                        onCheckedChange = { checked ->
                                            allowResubmit = checked
                                            viewModel.toggleResubmission(
                                                allow = checked,
                                                reason = if (checked) "HR allowed candidate resubmission." else "HR revoked resubmission."
                                            )
                                        }
                                    )
                                    Text(
                                        text = "Allow candidate to submit another application for this vacancy",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            if (app.status != JobApplicationStatus.DRAFT &&
                                app.status != JobApplicationStatus.WITHDRAWN &&
                                app.status != JobApplicationStatus.SELECTED
                            ) {
                                MsmpCard {
                                    Text(
                                        text = "Shortlisting Decision",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ShortlistDecision.entries.forEach { d ->
                                            FilterChip(
                                                selected = shortlistDecision == d,
                                                onClick = { shortlistDecision = d },
                                                label = { Text(d.displayName) }
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = screeningScore,
                                        onValueChange = { screeningScore = it },
                                        label = { Text("Screening Score (0-100, Private)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = shortlistRationale,
                                        onValueChange = { shortlistRationale = it },
                                        label = { Text("Internal Shortlisting Rationale (Private)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        minLines = 2
                                    )
                                    MsmpPrimaryButton(
                                        text = "Record Shortlisting Decision",
                                        onClick = {
                                            val parsedScore = if (screeningScore.isBlank()) {
                                                null
                                            } else {
                                                screeningScore.trim().toIntOrNull() ?: run {
                                                    viewModel.reportValidationError("Screening score must be a whole number between 0 and 100.")
                                                    return@MsmpPrimaryButton
                                                }
                                            }
                                            viewModel.submitShortlistDecision(
                                                decision = shortlistDecision,
                                                screeningScore = parsedScore,
                                                internalRationale = shortlistRationale,
                                                applicantFeedback = publicFeedback
                                            )
                                        },
                                        isLoading = uiState.isBusy
                                    )
                                }
                            }

                            if (app.status == JobApplicationStatus.UNDER_REVIEW ||
                                app.status == JobApplicationStatus.SHORTLISTED ||
                                app.status == JobApplicationStatus.INTERVIEW_SCHEDULED
                            ) {
                                MsmpCard {
                                    Text(
                                        text = "Schedule Candidate Interview",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        InterviewMode.entries.forEach { m ->
                                            FilterChip(
                                                selected = interviewMode == m,
                                                onClick = { interviewMode = m },
                                                label = { Text(m.displayName) }
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = interviewDateIso,
                                        onValueChange = { interviewDateIso = it },
                                        label = { Text("Interview Date (YYYY-MM-DD)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = interviewStartHour,
                                            onValueChange = { interviewStartHour = it },
                                            label = { Text("Start Hour (0-23)") },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = interviewEndHour,
                                            onValueChange = { interviewEndHour = it },
                                            label = { Text("End Hour (1-24)") },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                    }
                                    OutlinedTextField(
                                        value = interviewVenue,
                                        onValueChange = { interviewVenue = it },
                                        label = { Text("Venue or Video Link") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = interviewPanel,
                                        onValueChange = { interviewPanel = it },
                                        label = { Text("Interview Panel Members") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = interviewInstructions,
                                        onValueChange = { interviewInstructions = it },
                                        label = { Text("Applicant Instructions (Public)") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = interviewInternalNotes,
                                        onValueChange = { interviewInternalNotes = it },
                                        label = { Text("Internal Panel Prep Notes (Private)") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    MsmpPrimaryButton(
                                        text = "Schedule Interview",
                                        onClick = {
                                            val dateDay = runCatching { LocalDate.parse(interviewDateIso.trim()).toEpochDay() }.getOrNull()
                                                ?: run {
                                                    viewModel.reportValidationError("Use YYYY-MM-DD format for interview date.")
                                                    return@MsmpPrimaryButton
                                                }
                                            val startHourInt = interviewStartHour.trim().toIntOrNull()
                                            val endHourInt = interviewEndHour.trim().toIntOrNull()
                                            if (startHourInt == null || endHourInt == null || startHourInt !in 0..23 || endHourInt !in 1..24) {
                                                viewModel.reportValidationError("Enter valid interview start hour (0–23) and end hour (1–24).")
                                                return@MsmpPrimaryButton
                                            }
                                            viewModel.scheduleInterview(
                                                interviewDateEpochDay = dateDay,
                                                startTimeMinutes = startHourInt * 60,
                                                endTimeMinutes = endHourInt * 60,
                                                mode = interviewMode,
                                                locationOrLink = interviewVenue,
                                                panelMembers = interviewPanel,
                                                applicantInstructions = interviewInstructions,
                                                internalPrepNotes = interviewInternalNotes
                                            )
                                        },
                                        isLoading = uiState.isBusy
                                    )
                                }
                            }

                            val activeInterview = app.interviews.firstOrNull {
                                it.status == InterviewStatus.SCHEDULED
                            } ?: app.interviews.firstOrNull()

                            if (activeInterview != null) {
                                MsmpCard {
                                    Text(
                                        text = "Interview Evaluation & Outcome (Round ${activeInterview.interviewRound})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = "${formatEpochDay(activeInterview.interviewDateEpochDay)} · ${formatTimeMinutes(activeInterview.startTimeMinutes)}–${formatTimeMinutes(activeInterview.endTimeMinutes)} · ${activeInterview.locationOrLink}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    val rsvpColor = when (activeInterview.candidateResponseStatus) {
                                        InterviewCandidateResponseStatus.CONFIRMED -> SuccessGreen
                                        InterviewCandidateResponseStatus.DECLINED -> ErrorRed
                                        InterviewCandidateResponseStatus.RESCHEDULE_REQUESTED -> WarningAmber
                                        InterviewCandidateResponseStatus.PENDING -> TextSecondary
                                    }
                                    Text(
                                        text = "Candidate RSVP: ${activeInterview.candidateResponseStatus.displayName}" +
                                            (activeInterview.candidateResponseNotes?.takeIf { it.isNotBlank() }?.let { " — $it" } ?: ""),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = rsvpColor
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = techScore,
                                            onValueChange = { techScore = it },
                                            label = { Text("Tech (0-100)") },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = commScore,
                                            onValueChange = { commScore = it },
                                            label = { Text("Comm (0-100)") },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = overallScore,
                                            onValueChange = { overallScore = it },
                                            label = { Text("Overall") },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        HiringRecommendation.entries.forEach { rec ->
                                            FilterChip(
                                                selected = recommendation == rec,
                                                onClick = { recommendation = rec },
                                                label = { Text(rec.displayName) }
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(
                                            JobApplicationStatus.INTERVIEWED,
                                            JobApplicationStatus.SELECTED,
                                            JobApplicationStatus.UNSUCCESSFUL
                                        ).forEach { outcome ->
                                            FilterChip(
                                                selected = finalOutcome == outcome,
                                                onClick = { finalOutcome = outcome },
                                                label = { Text("Outcome: ${outcome.displayName}") }
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = evalNotes,
                                        onValueChange = { evalNotes = it },
                                        label = { Text("Panel Evaluation Notes (Private to HR)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        minLines = 2
                                    )
                                    MsmpPrimaryButton(
                                        text = "Record Evaluation & Final Outcome",
                                        onClick = {
                                            val tScore = techScore.trim().toIntOrNull()
                                            val cScore = commScore.trim().toIntOrNull()
                                            val oScore = overallScore.trim().toIntOrNull()
                                            if (tScore == null || cScore == null || oScore == null) {
                                                viewModel.reportValidationError("Technical, communication, and overall scores must be whole numbers between 0 and 100.")
                                                return@MsmpPrimaryButton
                                            }
                                            viewModel.recordEvaluationAndOutcome(
                                                interviewId = activeInterview.interviewId,
                                                technicalScore = tScore,
                                                communicationScore = cScore,
                                                overallScore = oScore,
                                                recommendation = recommendation,
                                                evaluationNotes = evalNotes,
                                                finalOutcome = finalOutcome,
                                                applicantFeedback = publicFeedback
                                            )
                                        },
                                        isLoading = uiState.isBusy
                                    )
                                }
                            }

                            if (app.status == JobApplicationStatus.SELECTED) {
                                MsmpCard {
                                    Text(
                                        text = "Formal Appointment Offer Progress",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = "Current Offer Status: ${app.offerStatus.displayName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = when (app.offerStatus) {
                                            AppointmentOfferStatus.OFFER_ACCEPTED -> SuccessGreen
                                            AppointmentOfferStatus.OFFER_DECLINED -> ErrorRed
                                            AppointmentOfferStatus.OFFER_EXTENDED -> WarningAmber
                                            AppointmentOfferStatus.NONE -> TextSecondary
                                        }
                                    )
                                    app.offerSalaryCents?.let { salary ->
                                        Text(
                                            text = "Offered Remuneration: ${formatSalaryRangeCents(salary, salary)}",
                                            style = MaterialTheme.typography.bodySmall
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
                                    if (app.convertedEmployeeProfileId == null &&
                                        app.offerStatus != AppointmentOfferStatus.OFFER_ACCEPTED
                                    ) {
                                        HorizontalDivider()
                                        OutlinedTextField(
                                            value = offerSalaryRands,
                                            onValueChange = { offerSalaryRands = it },
                                            label = { Text("Offered Annual Salary (ZAR, Optional)") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = offerStartDateIso,
                                            onValueChange = { offerStartDateIso = it },
                                            label = { Text("Proposed Start Date (YYYY-MM-DD)") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = offerNotes,
                                            onValueChange = { offerNotes = it },
                                            label = { Text("Offer Conditions & Summary (Visible to Candidate)") },
                                            modifier = Modifier.fillMaxWidth(),
                                            minLines = 2
                                        )
                                        MsmpPrimaryButton(
                                            text = if (app.offerStatus == AppointmentOfferStatus.NONE) {
                                                "Extend Formal Appointment Offer"
                                            } else {
                                                "Issue Updated Appointment Offer"
                                            },
                                            onClick = {
                                                val parsedSalary = if (offerSalaryRands.isBlank()) {
                                                    null
                                                } else {
                                                    parseRandsAmountToCents(offerSalaryRands) ?: run {
                                                        viewModel.reportValidationError("Offered salary must be a valid ZAR amount.")
                                                        return@MsmpPrimaryButton
                                                    }
                                                }
                                                val startDay = if (offerStartDateIso.isBlank()) {
                                                    null
                                                } else {
                                                    runCatching { LocalDate.parse(offerStartDateIso.trim()).toEpochDay() }.getOrNull()
                                                        ?: run {
                                                            viewModel.reportValidationError("Use YYYY-MM-DD format for proposed offer start date.")
                                                            return@MsmpPrimaryButton
                                                        }
                                                }
                                                viewModel.extendOffer(
                                                    offerSalaryCents = parsedSalary,
                                                    offerStartDateEpochDay = startDay,
                                                    offerNotes = offerNotes
                                                )
                                            },
                                            isLoading = uiState.isBusy
                                        )
                                    }
                                }

                                MsmpCard {
                                    Text(
                                        text = "Onboard Selected Candidate to Employee Directory",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                    if (app.convertedEmployeeProfileId != null) {
                                        MsmpNoticeBanner(
                                            icon = Icons.Outlined.CheckCircle,
                                            title = "Candidate Onboarded",
                                            message = "${app.applicantFullName} has been converted to Employee Profile #${app.convertedEmployeeProfileId}.",
                                            containerColor = SuccessContainer,
                                            contentColor = SuccessGreen
                                        )
                                        MsmpPrimaryButton(
                                            text = "Open Employee Record",
                                            onClick = { onOpenEmployeeProfile(app.convertedEmployeeProfileId) }
                                        )
                                    } else if (app.offerStatus == AppointmentOfferStatus.OFFER_EXTENDED) {
                                        MsmpNoticeBanner(
                                            icon = Icons.Outlined.Info,
                                            title = "Awaiting Candidate Offer Response",
                                            message = "Formal appointment offer is pending candidate acceptance before onboarding conversion.",
                                            containerColor = WarningContainer,
                                            contentColor = WarningAmber
                                        )
                                    } else if (app.offerStatus == AppointmentOfferStatus.OFFER_DECLINED) {
                                        MsmpNoticeBanner(
                                            icon = Icons.Outlined.ErrorOutline,
                                            title = "Appointment Offer Declined",
                                            message = "Candidate declined the offer. Issue an updated offer above if renegotiated.",
                                            containerColor = ErrorContainer,
                                            contentColor = ErrorRed
                                        )
                                    } else {
                                        OutlinedTextField(
                                            value = onboardEmpNumber,
                                            onValueChange = { onboardEmpNumber = it },
                                            label = { Text("Unique Employee Number") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        Text(
                                            text = "Assigned Department",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = NavyPrimary
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            uiState.departments.forEach { dept ->
                                                FilterChip(
                                                    selected = onboardDeptId == dept.departmentId,
                                                    onClick = { onboardDeptId = dept.departmentId },
                                                    label = { Text(dept.name) }
                                                )
                                            }
                                        }
                                        OutlinedTextField(
                                            value = onboardJobTitle,
                                            onValueChange = { onboardJobTitle = it },
                                            label = { Text("Appointed Job Title") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        Text(
                                            text = "Employment Type",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = NavyPrimary
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            EmploymentType.entries.forEach { type ->
                                                FilterChip(
                                                    selected = onboardEmpType == type,
                                                    onClick = { onboardEmpType = type },
                                                    label = { Text(type.displayName) }
                                                )
                                            }
                                        }
                                        OutlinedTextField(
                                            value = onboardWorkLocation,
                                            onValueChange = { onboardWorkLocation = it },
                                            label = { Text("Work Location / Depot") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = onboardStartDateIso,
                                            onValueChange = { onboardStartDateIso = it },
                                            label = { Text("Start Date (YYYY-MM-DD)") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        Text(
                                            text = "Reporting Supervisor (Optional)",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = NavyPrimary
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilterChip(
                                                selected = onboardSupervisorId == null,
                                                onClick = { onboardSupervisorId = null },
                                                label = { Text("None") }
                                            )
                                            uiState.employees.take(15).forEach { emp ->
                                                FilterChip(
                                                    selected = onboardSupervisorId == emp.employeeProfileId,
                                                    onClick = { onboardSupervisorId = emp.employeeProfileId },
                                                    label = { Text("${emp.fullName} (${emp.employeeNumber})") }
                                                )
                                            }
                                        }
                                        OutlinedTextField(
                                            value = onboardNotes,
                                            onValueChange = { onboardNotes = it },
                                            label = { Text("Onboarding / Appointment Notes (Optional)") },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        MsmpPrimaryButton(
                                            text = "Convert Selected Candidate to Employee",
                                            onClick = {
                                                val deptId = onboardDeptId ?: run {
                                                    viewModel.reportValidationError("Select an assigned municipal department for onboarding.")
                                                    return@MsmpPrimaryButton
                                                }
                                                val startDay = runCatching { LocalDate.parse(onboardStartDateIso.trim()).toEpochDay() }.getOrNull()
                                                    ?: run {
                                                        viewModel.reportValidationError("Use YYYY-MM-DD format for employment start date.")
                                                        return@MsmpPrimaryButton
                                                    }
                                                viewModel.convertToEmployee(
                                                    employeeNumber = onboardEmpNumber,
                                                    departmentId = deptId,
                                                    jobTitle = onboardJobTitle,
                                                    employmentType = onboardEmpType,
                                                    workLocation = onboardWorkLocation,
                                                    startDateEpochDay = startDay,
                                                    supervisorEmployeeId = onboardSupervisorId,
                                                    notes = onboardNotes
                                                )
                                            },
                                            isLoading = uiState.isBusy
                                        )
                                    }
                                }
                            }

                            if (app.shortlistings.isNotEmpty() || app.evaluations.isNotEmpty() || app.statusHistory.isNotEmpty()) {
                                MsmpCard {
                                    Text(
                                        text = "Audit Trail (HR View)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                    val dateFmt = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                                    app.shortlistings.forEach { s ->
                                        Text(
                                            text = "Shortlisting (${s.decision.displayName}, Score: ${s.screeningScore ?: "-"}): ${s.internalRationale}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    app.evaluations.forEach { ev ->
                                        Text(
                                            text = "Panel Evaluation (${ev.recommendation.displayName}, Overall ${ev.overallScore}%): ${ev.evaluationNotes}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    HorizontalDivider()
                                    app.statusHistory.forEach { h ->
                                        Text(
                                            text = "${h.newStatus.displayName} (${if (h.isApplicantVisible) "Public" else "Internal"}) · ${dateFmt.format(Date(h.changedAtEpochMillis))}: ${h.changeReason}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
