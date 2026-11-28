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
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.CircularProgressIndicator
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
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.model.formatTimeMinutes
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.operations.KpiMetric
import com.municipal.msmp.presentation.screens.operations.OperationalKpiGrid
import com.municipal.msmp.presentation.screens.recruitment.ApplicantApplicationCard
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
fun HrDashboardScreen(
    viewModel: HrDashboardViewModel,
    onOpenVacancyManagement: () -> Unit,
    onOpenApplicantManagement: () -> Unit,
    onOpenInterviewSchedule: () -> Unit,
    onOpenApplicationReview: (Long) -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit,
    onOpenEmployeeDirectory: () -> Unit = {},
    onOpenDepartmentDirectory: () -> Unit = {},
    onOpenOrganisationHierarchy: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenDocuments: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "HR Recruitment Workspace",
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
                    .widthIn(max = 920.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpCard(containerColor = NavyPrimary, borderColor = NavyPrimary) {
                    Text(
                        text = "Welcome, ${uiState.officerName}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Module 4 Human Resources & Recruitment · Publish municipal vacancies, screen candidates, shortlist applicants, schedule interviews, and record final appointment outcomes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    )
                }

                MsmpNoticeBanner(
                    icon = Icons.Outlined.Info,
                    title = "Local Prototype Scope & Privacy Control",
                    message = "Candidate personal contact details, internal HR notes, shortlisting rationales, and panel evaluation scores remain restricted to authorised HR_OFFICER accounts on this local Room database.",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )

                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Error Loading Workspace",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    val s = uiState.summary
                    OperationalKpiGrid(
                        metrics = listOf(
                            KpiMetric("Published Vacancies", s.publishedVacanciesCount, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Total Applications", s.totalApplicationsCount, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Pending HR Review", s.pendingReviewCount, WarningContainer, WarningAmber),
                            KpiMetric("Shortlisted", s.shortlistedCount, SuccessContainer, SuccessGreen)
                        )
                    )

                    MsmpPrimaryButton(
                        text = "Manage Job Vacancies (${s.publishedVacanciesCount} Published)",
                        onClick = onOpenVacancyManagement
                    )
                    MsmpOutlinedButton(
                        text = "Review Applicants & Shortlisting (${s.totalApplicationsCount})",
                        onClick = onOpenApplicantManagement
                    )
                    MsmpOutlinedButton(
                        text = "Interview Schedule & Panel Outcomes (${s.scheduledInterviewsCount} Scheduled)",
                        onClick = onOpenInterviewSchedule
                    )
                    MsmpOutlinedButton(
                        text = "Staff & Employee Records (Module 5)",
                        onClick = onOpenEmployeeDirectory
                    )
                    MsmpOutlinedButton(
                        text = "Municipal Departments & Org Chart (Module 5)",
                        onClick = onOpenDepartmentDirectory
                    )
                    MsmpOutlinedButton(
                        text = "Organisational Hierarchy & Transfers",
                        onClick = onOpenOrganisationHierarchy
                    )

                    Text(
                        text = "Recent Candidate Applications",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (uiState.recentApplications.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No candidate applications received yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        uiState.recentApplications.forEach { app ->
                            ApplicantApplicationCard(
                                application = app,
                                onClick = { onOpenApplicationReview(app.applicationId) }
                            )
                        }
                    }

                    if (uiState.upcomingInterviews.isNotEmpty()) {
                        Text(
                            text = "Recent / Scheduled Interviews",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        uiState.upcomingInterviews.forEach { interview ->
                            MsmpCard {
                                Text(
                                    text = "Round ${interview.interviewRound} · ${interview.mode.displayName} (${interview.status.displayName})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "${formatEpochDay(interview.interviewDateEpochDay)} · ${formatTimeMinutes(interview.startTimeMinutes)}–${formatTimeMinutes(interview.endTimeMinutes)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "Panel: ${interview.panelMembersSummary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                MsmpOutlinedButton(
                                    text = "Open Candidate Review",
                                    onClick = { onOpenApplicationReview(interview.applicationId) }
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
