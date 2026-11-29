package com.municipal.msmp.presentation.screens.recruitment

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
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun VacancyDetailScreen(
    viewModel: VacancyDetailViewModel,
    onNavigateBack: () -> Unit,
    onApplyForVacancy: (vacancyId: Long, draftApplicationId: Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Vacancy Details",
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

                    uiState.vacancy == null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Vacancy Unavailable",
                            message = uiState.errorMessage ?: "This vacancy could not be loaded.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        val vacancy = uiState.vacancy!!
                        val isOpen = vacancy.isOpenForApplications()
                        val eligibility = uiState.eligibility
                        val canApply = eligibility?.isEligibleToApply ?: isOpen

                        if (vacancy.isDemonstrationData) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Info,
                                title = "Demonstration Vacancy Record",
                                message = "This posting is demonstration municipal recruitment data stored locally on this device.",
                                containerColor = AccentBlueSurface,
                                contentColor = NavyPrimary
                            )
                        }

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = vacancy.vacancyReference,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                VacancyStatusBadge(
                                    status = vacancy.status,
                                    isOpenWindow = isOpen
                                )
                            }

                            Text(
                                text = vacancy.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )

                            VacancyMetaRow("Department", vacancy.departmentName)
                            VacancyMetaRow("Employment Type", vacancy.employmentType.displayName)
                            VacancyMetaRow("Remuneration", vacancy.salaryDisplayLabel(false))
                            VacancyMetaRow(
                                "Application Window",
                                "${formatEpochDay(vacancy.openingDateEpochDay)} to ${formatEpochDay(vacancy.closingDateEpochDay)}"
                            )
                        }

                        MsmpCard {
                            VacancySectionBlock("Role Overview", vacancy.description)
                            HorizontalDivider()
                            VacancySectionBlock("Key Responsibilities", vacancy.responsibilities)
                            HorizontalDivider()
                            VacancySectionBlock("Minimum Qualifications", vacancy.requiredQualifications)
                            HorizontalDivider()
                            VacancySectionBlock("Experience Requirements", vacancy.experienceRequirements)
                            HorizontalDivider()
                            VacancySectionBlock("Required Supporting Documents", vacancy.requiredDocumentsSummary)
                        }

                        eligibility?.let { el ->
                            MsmpCard {
                                Text(
                                    text = "Eligibility Check",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = el.summaryMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (el.isEligibleToApply) SuccessGreen else ErrorRed,
                                    fontWeight = FontWeight.SemiBold
                                )
                                el.checks.forEach { item ->
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "${if (item.passed) "✓" else "!"} ${item.label}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (item.passed) SuccessGreen else WarningAmber,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = item.detail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        if (!isOpen) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.WarningAmber,
                                title = "Applications Closed",
                                message = "This vacancy is outside its active opening and closing dates and is not accepting submissions.",
                                containerColor = WarningContainer,
                                contentColor = WarningAmber
                            )
                        }

                        MsmpPrimaryButton(
                            text = when {
                                !isOpen -> "Applications Closed"
                                !canApply -> "Already Applied / Ineligible"
                                uiState.resumableDraftId != null && uiState.isCorrectionResubmission ->
                                    "Edit & Resubmit Corrections"
                                uiState.resumableDraftId != null -> "Continue Saved Draft"
                                else -> "Apply for This Position"
                            },
                            onClick = { onApplyForVacancy(vacancy.vacancyId, uiState.resumableDraftId) },
                            enabled = isOpen && canApply
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun VacancyMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = NavyPrimary
        )
    }
}

@Composable
private fun VacancySectionBlock(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = NavyPrimary
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
