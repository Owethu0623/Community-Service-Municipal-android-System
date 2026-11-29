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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.VacancyStatus
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.recruitment.VacancySummaryCard
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun HrVacancyManagementScreen(
    viewModel: HrVacancyManagementViewModel,
    onNavigateBack: () -> Unit,
    onCreateVacancy: () -> Unit,
    onEditVacancy: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "HR Vacancy Management",
                onNavigateBack = onNavigateBack,
                actions = {
                    if (uiState.hasAccess) {
                        IconButton(onClick = onCreateVacancy) {
                            Icon(Icons.Outlined.Add, contentDescription = "Create Vacancy")
                        }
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
                                ?: "Vacancy management is restricted to active HR_OFFICER accounts.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        MsmpPrimaryButton(
                            text = "Create New Job Vacancy",
                            onClick = onCreateVacancy
                        )

                        uiState.bannerMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircle,
                                title = "Vacancy Updated",
                                message = msg,
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                        }

                        uiState.errorMessage?.let { err ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Action Error",
                                message = err,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        MsmpTextField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::updateSearchQuery,
                            label = "Search vacancies by title, reference, or department",
                            leadingIcon = Icons.Outlined.Search
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedStatus == null,
                                onClick = { viewModel.selectStatus(null) },
                                label = { Text("All (${uiState.vacancies.size})") }
                            )
                            VacancyStatus.entries.forEach { st ->
                                val count = uiState.vacancies.count { it.status == st }
                                FilterChip(
                                    selected = uiState.selectedStatus == st,
                                    onClick = { viewModel.selectStatus(st) },
                                    label = { Text("${st.displayName} ($count)") }
                                )
                            }
                        }

                        if (uiState.filteredVacancies.isEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "No Vacancies Found",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Create a new vacancy or adjust your status filter.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        } else {
                            uiState.filteredVacancies.forEach { vacancy ->
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    VacancySummaryCard(
                                        vacancy = vacancy,
                                        onClick = { onEditVacancy(vacancy.vacancyId) },
                                        showHrSalaryIfUndisclosed = true
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (vacancy.status != VacancyStatus.ARCHIVED) {
                                            TextButton(onClick = { onEditVacancy(vacancy.vacancyId) }) {
                                                Text("Edit")
                                            }
                                        }
                                        if (vacancy.status == VacancyStatus.DRAFT || vacancy.status == VacancyStatus.CLOSED) {
                                            TextButton(
                                                onClick = {
                                                    viewModel.transitionStatus(vacancy.vacancyId, VacancyStatus.PUBLISHED)
                                                }
                                            ) {
                                                Text("Publish")
                                            }
                                        }
                                        if (vacancy.status == VacancyStatus.PUBLISHED) {
                                            TextButton(
                                                onClick = {
                                                    viewModel.transitionStatus(vacancy.vacancyId, VacancyStatus.CLOSED)
                                                }
                                            ) {
                                                Text("Close")
                                            }
                                        }
                                        if (vacancy.status != VacancyStatus.ARCHIVED) {
                                            TextButton(
                                                onClick = {
                                                    viewModel.transitionStatus(vacancy.vacancyId, VacancyStatus.ARCHIVED)
                                                }
                                            ) {
                                                Text("Archive")
                                            }
                                        }
                                    }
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
