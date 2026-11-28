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
import com.municipal.msmp.domain.model.HiringRecommendation
import com.municipal.msmp.domain.model.InterviewMode
import com.municipal.msmp.domain.model.InterviewStatus
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.domain.model.ShortlistDecision
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.model.formatTimeMinutes
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.recruitment.ApplicationStatusBadge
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
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val app = uiState.application

    var privateNotes by remember { mutableStateOf("") }
    var publicFeedback by remember { mutableStateOf("") }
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

    LaunchedEffect(app?.applicationId, app?.internalHrNotes, app?.applicantFeedback, app?.allowResubmission) {
        if (app != null) {
            privateNotes = app.internalHrNotes.orEmpty()
            publicFeedback = app.applicantFeedback.orEmpty()
            allowResubmit = app.allowResubmission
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
                        title = "Error / Restriction",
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

                    app != null -> {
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
                                text = "Candidate Profile & Documents",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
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
                                        text = "${doc.documentType.displayName}: ${doc.fileName} (${doc.fileSizeBytes / 1024} KB)",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        MsmpCard {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Lock,
                                title = "Private Internal HR Notes & Resubmission Control",
                                message = "Internal HR notes below are strictly private and never shown to candidates.",
                                containerColor = WarningContainer,
                                contentColor = WarningAmber
                            )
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
                                        viewModel.submitShortlistDecision(
                                            decision = shortlistDecision,
                                            screeningScore = screeningScore.toIntOrNull(),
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
                                            ?: LocalDate.now().plusDays(1).toEpochDay()
                                        val startMin = (interviewStartHour.toIntOrNull() ?: 9) * 60
                                        val endMin = (interviewEndHour.toIntOrNull() ?: 10) * 60
                                        viewModel.scheduleInterview(
                                            interviewDateEpochDay = dateDay,
                                            startTimeMinutes = startMin,
                                            endTimeMinutes = endMin,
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
                                        viewModel.recordEvaluationAndOutcome(
                                            interviewId = activeInterview.interviewId,
                                            technicalScore = techScore.toIntOrNull() ?: -1,
                                            communicationScore = commScore.toIntOrNull() ?: -1,
                                            overallScore = overallScore.toIntOrNull() ?: -1,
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
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
