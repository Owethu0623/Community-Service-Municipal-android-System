package com.municipal.msmp.presentation.screens.hr

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.AppointmentOfferStatus
import com.municipal.msmp.domain.model.JobApplicationDetail
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.recruitment.ApplicationStatusBadge
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber

@Composable
fun HrApplicantManagementScreen(
    viewModel: HrApplicantManagementViewModel,
    onNavigateBack: () -> Unit,
    onOpenApplicationReview: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "HR Applicant Queue",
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
                                ?: "Applicant review is restricted to active HR_OFFICER accounts.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        MsmpTextField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::updateSearchQuery,
                            label = "Search candidate name, email, reference, or vacancy",
                            leadingIcon = Icons.Outlined.Search
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedVacancyId == null,
                                onClick = { viewModel.selectVacancy(null) },
                                label = { Text("All Vacancies") }
                            )
                            uiState.vacancies.forEach { v ->
                                FilterChip(
                                    selected = uiState.selectedVacancyId == v.vacancyId,
                                    onClick = { viewModel.selectVacancy(v.vacancyId) },
                                    label = { Text(v.vacancyReference) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedStatus == null,
                                onClick = { viewModel.selectStatus(null) },
                                label = { Text("All Statuses (${uiState.applications.size})") }
                            )
                            JobApplicationStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = uiState.selectedStatus == status,
                                    onClick = { viewModel.selectStatus(status) },
                                    label = { Text(status.displayName) }
                                )
                            }
                        }

                        uiState.errorMessage?.let { err ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Error",
                                message = err,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        if (uiState.filteredApplications.isEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "No Applications Match Filters",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Adjust vacancy or status filters to inspect other candidates.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        } else {
                            uiState.filteredApplications.forEach { app ->
                                HrCandidateRowCard(
                                    application = app,
                                    onClick = { onOpenApplicationReview(app.applicationId) }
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

@Composable
private fun HrCandidateRowCard(
    application: JobApplicationDetail,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${application.applicationReference} · ${application.applicantFullName}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                ApplicationStatusBadge(status = application.status)
            }
            Text(
                text = "${application.vacancyReference} · ${application.vacancyTitle}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${application.emailAddress} · ${application.phoneNumber}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Text(
                text = "Qualifications: ${application.qualifications.size} · Experience: ${application.employmentHistory.size} · Docs: ${application.documents.size}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            if (application.correctionRequested) {
                Text(
                    text = "Correction Requested: ${application.correctionRequestReason ?: "Pending candidate update"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarningAmber,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (application.offerStatus != AppointmentOfferStatus.NONE) {
                Text(
                    text = "Offer: ${application.offerStatus.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (application.offerStatus == AppointmentOfferStatus.OFFER_DECLINED) ErrorRed else NavyPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (application.convertedEmployeeProfileId != null) {
                Text(
                    text = "Onboarded to Employee Profile #${application.convertedEmployeeProfileId}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SuccessGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
