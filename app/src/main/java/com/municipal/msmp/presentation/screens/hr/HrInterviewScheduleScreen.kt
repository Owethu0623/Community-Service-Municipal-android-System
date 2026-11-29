package com.municipal.msmp.presentation.screens.hr

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.InterviewCandidateResponseStatus
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.model.formatTimeMinutes
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber

@Composable
fun HrInterviewScheduleScreen(
    viewModel: HrInterviewScheduleViewModel,
    onNavigateBack: () -> Unit,
    onOpenApplicationReview: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "HR Interview Schedule",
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                ?: "Interview schedules are restricted to active HR_OFFICER accounts.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        uiState.errorMessage?.let { err ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Error",
                                message = err,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        if (uiState.interviews.isEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "No Interviews Scheduled Yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Shortlist candidates in the Applicant Queue and schedule interview rounds to see them listed here.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        } else {
                            uiState.interviews.forEach { interview ->
                                val app = uiState.applicationsById[interview.applicationId]
                                MsmpCard {
                                    Text(
                                        text = "Round ${interview.interviewRound} · ${interview.status.displayName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = app?.let { "${it.applicantFullName} (${it.applicationReference})" }
                                            ?: "Application #${interview.applicationId}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    app?.let {
                                        Text(
                                            text = "${it.vacancyReference} · ${it.vacancyTitle}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    Text(
                                        text = "${formatEpochDay(interview.interviewDateEpochDay)} · ${formatTimeMinutes(interview.startTimeMinutes)}–${formatTimeMinutes(interview.endTimeMinutes)} · ${interview.mode.displayName}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Location / Link: ${interview.locationOrLink}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "Panel: ${interview.panelMembersSummary}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    val rsvpColor = when (interview.candidateResponseStatus) {
                                        InterviewCandidateResponseStatus.CONFIRMED -> SuccessGreen
                                        InterviewCandidateResponseStatus.DECLINED -> ErrorRed
                                        InterviewCandidateResponseStatus.RESCHEDULE_REQUESTED -> WarningAmber
                                        InterviewCandidateResponseStatus.PENDING -> TextSecondary
                                    }
                                    Text(
                                        text = "Candidate RSVP: ${interview.candidateResponseStatus.displayName}" +
                                            (interview.candidateResponseNotes?.takeIf { it.isNotBlank() }?.let { " — $it" } ?: ""),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = rsvpColor
                                    )
                                    MsmpOutlinedButton(
                                        text = "Open Review & Record Outcome",
                                        onClick = { onOpenApplicationReview(interview.applicationId) }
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
