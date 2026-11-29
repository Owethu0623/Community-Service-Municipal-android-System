package com.municipal.msmp.presentation.screens.recruitment

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.municipal.msmp.domain.model.AppointmentOfferStatus
import com.municipal.msmp.domain.model.InterviewCandidateResponseStatus
import com.municipal.msmp.domain.model.InterviewStatus
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.operations.KpiMetric
import com.municipal.msmp.presentation.screens.operations.OperationalKpiGrid
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun CandidatePortalScreen(
    applicantName: String,
    myApplicationsViewModel: MyJobApplicationsViewModel,
    vacancyDirectoryViewModel: VacancyDirectoryViewModel,
    candidatePortalViewModel: CandidatePortalViewModel,
    onBrowseVacancies: () -> Unit,
    onOpenMyApplications: () -> Unit,
    onOpenCandidateProfile: () -> Unit,
    onOpenVacancyDetail: (Long) -> Unit,
    onOpenApplicationDetail: (Long) -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenNotificationDetail: (Long) -> Unit = {},
    onOpenDocuments: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val appState by myApplicationsViewModel.uiState.collectAsStateWithLifecycle()
    val vacancyState by vacancyDirectoryViewModel.uiState.collectAsStateWithLifecycle()
    val portalState by candidatePortalViewModel.uiState.collectAsStateWithLifecycle()

    val pendingRsvpApp = appState.applications.firstOrNull { app ->
        app.interviews.any {
            it.status == InterviewStatus.SCHEDULED &&
                it.candidateResponseStatus == InterviewCandidateResponseStatus.PENDING
        }
    }
    val pendingOfferApp = appState.applications.firstOrNull { app ->
        app.offerStatus == AppointmentOfferStatus.OFFER_EXTENDED
    }
    val correctionApp = appState.applications.firstOrNull { app ->
        app.correctionRequested && app.allowResubmission
    }

    val activeCount = appState.applications.count { !it.status.isTerminal }
    val interviewCount = appState.applications.count {
        it.status == JobApplicationStatus.INTERVIEW_SCHEDULED ||
            it.status == JobApplicationStatus.SHORTLISTED
    }
    val openVacanciesCount = vacancyState.vacancies.count { it.isOpenForApplications() }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Candidate Portal",
                actions = {
                    IconButton(onClick = onOpenNotifications) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Notification Centre")
                    }
                    IconButton(onClick = onOpenDocuments) {
                        Icon(Icons.Outlined.FolderOpen, contentDescription = "Document Centre")
                    }
                    IconButton(onClick = onOpenProfile) {
                        Icon(Icons.Outlined.AccountCircle, contentDescription = "Profile")
                    }
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.Outlined.Logout, contentDescription = "Sign Out")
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
                    .widthIn(max = 900.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpCard(containerColor = NavyPrimary, borderColor = NavyPrimary) {
                    Text(
                        text = "Welcome, $applicantName",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Municipal Candidate Recruitment Workspace · Complete your candidate profile, check vacancy eligibility, submit applications, and respond to interviews and offers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    )
                }

                if (portalState.accessDeniedMessage != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Candidate Workspace Restricted",
                        message = portalState.accessDeniedMessage!!,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else if (appState.isLoading || vacancyState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    OperationalKpiGrid(
                        metrics = listOf(
                            KpiMetric("Open Vacancies", openVacanciesCount, AccentBlueSurface, NavyPrimary),
                            KpiMetric("My Applications", appState.applications.size, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Active In Pipeline", activeCount, WarningContainer, WarningAmber),
                            KpiMetric("Shortlist / Interview", interviewCount, SuccessContainer, SuccessGreen)
                        )
                    )

                    val profile = portalState.candidateProfile
                    MsmpCard {
                        Text(
                            text = if (profile?.isProfileComplete == true) {
                                "Candidate Profile Ready (${profile.qualifications.size} qualifications · ${profile.licences.size} licences)"
                            } else {
                                "Complete Your Candidate Profile"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        Text(
                            text = if (profile?.isProfileComplete == true) {
                                "${profile.highestQualificationSummary.ifBlank { "Saved qualifications ready" }} · ${profile.yearsExperienceTotal} yrs experience. Pre-fills new applications automatically."
                            } else {
                                "Add contact details, residential address, qualifications, work history, skills, and licences so applications pre-fill cleanly."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        MsmpOutlinedButton(
                            text = "Manage Candidate Profile & Licences",
                            onClick = onOpenCandidateProfile
                        )
                    }

                    if (pendingOfferApp != null) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.Info,
                            title = "Appointment Offer Awaiting Response (${pendingOfferApp.applicationReference})",
                            message = "HR has extended a formal offer for ${pendingOfferApp.vacancyTitle}. Open your application to accept or decline.",
                            containerColor = SuccessContainer,
                            contentColor = SuccessGreen
                        )
                        MsmpPrimaryButton(
                            text = "Review & Respond to Offer",
                            onClick = { onOpenApplicationDetail(pendingOfferApp.applicationId) }
                        )
                    }

                    if (pendingRsvpApp != null) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.Info,
                            title = "Interview Invitation Pending RSVP (${pendingRsvpApp.applicationReference})",
                            message = "Confirm, decline, or request a reschedule for your interview for ${pendingRsvpApp.vacancyTitle}.",
                            containerColor = WarningContainer,
                            contentColor = WarningAmber
                        )
                        MsmpOutlinedButton(
                            text = "Respond to Interview Invitation",
                            onClick = { onOpenApplicationDetail(pendingRsvpApp.applicationId) }
                        )
                    }

                    if (correctionApp != null) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.Info,
                            title = "Corrections Requested (${correctionApp.applicationReference})",
                            message = correctionApp.correctionRequestReason
                                ?: "HR unlocked your application for requested updates.",
                            containerColor = WarningContainer,
                            contentColor = WarningAmber
                        )
                        MsmpOutlinedButton(
                            text = "Open Application to Update & Resubmit",
                            onClick = { onOpenApplicationDetail(correctionApp.applicationId) }
                        )
                    }

                    MsmpPrimaryButton(
                        text = "Browse All Municipal Vacancies",
                        onClick = onBrowseVacancies
                    )
                    MsmpOutlinedButton(
                        text = "Open My Job Applications",
                        onClick = onOpenMyApplications
                    )
                    MsmpOutlinedButton(
                        text = if (portalState.unreadNotificationsCount > 0) {
                            "Notification Centre (${portalState.unreadNotificationsCount} Unread)"
                        } else {
                            "Open Notification Centre"
                        },
                        onClick = onOpenNotifications
                    )

                    if (portalState.recentNotifications.isNotEmpty()) {
                        MsmpCard {
                            Text(
                                text = "Recent Candidate Notifications",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                            portalState.recentNotifications.forEachIndexed { idx, notif ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenNotificationDetail(notif.notificationId) }
                                        .padding(vertical = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = notif.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (notif.isRead) FontWeight.Medium else FontWeight.Bold,
                                            color = NavyPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (!notif.isRead) {
                                            Text(
                                                text = "UNREAD",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = WarningAmber
                                            )
                                        }
                                    }
                                    Text(
                                        text = notif.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                if (idx < portalState.recentNotifications.lastIndex) HorizontalDivider()
                            }
                        }
                    }

                    MsmpNoticeBanner(
                        icon = Icons.Outlined.Info,
                        title = "Local Prototype Privacy Scope",
                        message = "Records are stored locally on this device. You can inspect only your own applications and candidate-visible HR milestones; internal HR scoring and panel notes remain private.",
                        containerColor = AccentBlueSurface,
                        contentColor = NavyPrimary
                    )

                    Text(
                        text = "Recent Applications",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (appState.applications.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No applications submitted yet. Select a municipal vacancy below to apply.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        appState.applications.take(3).forEach { app ->
                            ApplicantApplicationCard(
                                application = app,
                                onClick = { onOpenApplicationDetail(app.applicationId) }
                            )
                        }
                    }

                    Text(
                        text = "Featured Open Vacancies",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (vacancyState.filteredVacancies.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No open municipal vacancies matched right now. Open the full vacancy directory to view upcoming or closed notices.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        vacancyState.filteredVacancies.take(3).forEach { vacancy ->
                            VacancySummaryCard(
                                vacancy = vacancy,
                                onClick = { onOpenVacancyDetail(vacancy.vacancyId) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
