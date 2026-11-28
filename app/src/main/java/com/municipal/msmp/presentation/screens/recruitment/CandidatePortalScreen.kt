package com.municipal.msmp.presentation.screens.recruitment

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
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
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
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.operations.KpiMetric
import com.municipal.msmp.presentation.screens.operations.OperationalKpiGrid
import com.municipal.msmp.presentation.theme.AccentBlueSurface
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
    onBrowseVacancies: () -> Unit,
    onOpenMyApplications: () -> Unit,
    onOpenVacancyDetail: (Long) -> Unit,
    onOpenApplicationDetail: (Long) -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenDocuments: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val appState by myApplicationsViewModel.uiState.collectAsStateWithLifecycle()
    val vacancyState by vacancyDirectoryViewModel.uiState.collectAsStateWithLifecycle()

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
                        text = "Module 4 Candidate Recruitment Workspace · Browse published municipal vacancies, manage applications, and follow interview invitations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    )
                }

                OperationalKpiGrid(
                    metrics = listOf(
                        KpiMetric("Open Vacancies", openVacanciesCount, AccentBlueSurface, NavyPrimary),
                        KpiMetric("My Applications", appState.applications.size, AccentBlueSurface, NavyPrimary),
                        KpiMetric("Active In Pipeline", activeCount, WarningContainer, WarningAmber),
                        KpiMetric("Shortlist / Interview", interviewCount, SuccessContainer, SuccessGreen)
                    )
                )

                MsmpPrimaryButton(
                    text = "Browse All Municipal Vacancies",
                    onClick = onBrowseVacancies
                )
                MsmpOutlinedButton(
                    text = "Open My Job Applications",
                    onClick = onOpenMyApplications
                )

                MsmpNoticeBanner(
                    icon = Icons.Outlined.Info,
                    title = "Local Prototype Privacy Scope",
                    message = "You can inspect only your own applications and applicant-visible HR milestones. Internal HR scoring and panel notes remain restricted to HR Officers.",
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
                vacancyState.filteredVacancies.take(3).forEach { vacancy ->
                    VacancySummaryCard(
                        vacancy = vacancy,
                        onClick = { onOpenVacancyDetail(vacancy.vacancyId) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
