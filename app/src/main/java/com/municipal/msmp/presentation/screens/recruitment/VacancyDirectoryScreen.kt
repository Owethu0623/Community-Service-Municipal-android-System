package com.municipal.msmp.presentation.screens.recruitment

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WorkHistory
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.EmploymentType
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.domain.model.JobVacancy
import com.municipal.msmp.domain.model.VacancyStatus
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSoft
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun VacancyDirectoryScreen(
    viewModel: VacancyDirectoryViewModel,
    onNavigateBack: () -> Unit,
    onVacancySelected: (Long) -> Unit,
    onOpenMyApplications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Municipal Vacancies",
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = onOpenMyApplications) {
                        Icon(
                            imageVector = Icons.Outlined.WorkHistory,
                            contentDescription = "My Job Applications"
                        )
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
                MsmpNoticeBanner(
                    icon = Icons.Outlined.Info,
                    title = "Local Prototype · Municipal Careers Portal",
                    message = "Browse published municipal job openings stored locally in Room. Track your submitted applications and interview invitations anytime under My Job Applications.",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )

                MsmpOutlinedButton(
                    text = "Open My Job Applications",
                    onClick = onOpenMyApplications
                )

                MsmpTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    label = "Search job title, reference, or department",
                    placeholder = "e.g. VAC-2026, Civil Engineering, Electrician...",
                    leadingIcon = Icons.Outlined.Search
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.openOnlyFilter,
                        onClick = viewModel::toggleOpenOnly,
                        label = { Text(if (uiState.openOnlyFilter) "Open Now" else "All Published") }
                    )
                    FilterChip(
                        selected = uiState.selectedDepartmentId == null,
                        onClick = { viewModel.selectDepartment(null) },
                        label = { Text("All Departments") }
                    )
                    uiState.departments.forEach { dept ->
                        FilterChip(
                            selected = uiState.selectedDepartmentId == dept.departmentId,
                            onClick = { viewModel.selectDepartment(dept.departmentId) },
                            label = { Text(dept.name) }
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
                        selected = uiState.selectedEmploymentType == null,
                        onClick = { viewModel.selectEmploymentType(null) },
                        label = { Text("Any Employment Type") }
                    )
                    EmploymentType.entries.forEach { empType ->
                        FilterChip(
                            selected = uiState.selectedEmploymentType == empType,
                            onClick = { viewModel.selectEmploymentType(empType) },
                            label = { Text(empType.displayName) }
                        )
                    }
                }

                uiState.errorMessage?.let { error ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Unable to Load Vacancies",
                        message = error,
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
                } else if (uiState.filteredVacancies.isEmpty()) {
                    MsmpCard {
                        Text(
                            text = "No Vacancies Match Your Filters",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Try clearing your search query or switching department and employment type filters.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                } else {
                    Text(
                        text = "${uiState.filteredVacancies.size} published municipal vacancy(s)",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    uiState.filteredVacancies.forEach { vacancy ->
                        VacancySummaryCard(
                            vacancy = vacancy,
                            onClick = { onVacancySelected(vacancy.vacancyId) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun VacancySummaryCard(
    vacancy: JobVacancy,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showHrSalaryIfUndisclosed: Boolean = false
) {
    val isOpen = vacancy.isOpenForApplications()
    Surface(
        modifier = modifier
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = vacancy.vacancyReference,
                    style = MaterialTheme.typography.labelMedium,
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
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Business,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = vacancy.departmentName,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WorkOutline,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = vacancy.employmentType.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Text(
                text = vacancy.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Closes: ${formatEpochDay(vacancy.closingDateEpochDay)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isOpen) NavyPrimary else ErrorRed
                    )
                }

                Text(
                    text = vacancy.salaryDisplayLabel(showHrSalaryIfUndisclosed),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = NavyPrimary
                )
            }

            if (vacancy.isDemonstrationData) {
                Text(
                    text = "Demonstration Vacancy Record",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
fun VacancyStatusBadge(
    status: VacancyStatus,
    isOpenWindow: Boolean = true
) {
    val (bg, fg, label) = when {
        status == VacancyStatus.PUBLISHED && isOpenWindow ->
            Triple(SuccessContainer, SuccessGreen, "Open · Published")
        status == VacancyStatus.PUBLISHED && !isOpenWindow ->
            Triple(WarningContainer, WarningAmber, "Window Closed")
        status == VacancyStatus.DRAFT ->
            Triple(AccentBlueSoft, NavyPrimary, "Draft")
        status == VacancyStatus.CLOSED ->
            Triple(WarningContainer, WarningAmber, "Closed")
        else ->
            Triple(ErrorContainer, ErrorRed, "Archived")
    }
    RecruitmentStatusPill(text = label, containerColor = bg, contentColor = fg)
}

@Composable
fun ApplicationStatusBadge(status: JobApplicationStatus) {
    val (bg, fg) = when (status) {
        JobApplicationStatus.DRAFT -> AccentBlueSoft to NavyPrimary
        JobApplicationStatus.SUBMITTED,
        JobApplicationStatus.UNDER_REVIEW -> WarningContainer to WarningAmber
        JobApplicationStatus.SHORTLISTED,
        JobApplicationStatus.INTERVIEW_SCHEDULED,
        JobApplicationStatus.INTERVIEWED -> AccentBlueSurface to NavyPrimary
        JobApplicationStatus.SELECTED -> SuccessContainer to SuccessGreen
        JobApplicationStatus.UNSUCCESSFUL,
        JobApplicationStatus.WITHDRAWN -> ErrorContainer to ErrorRed
    }
    RecruitmentStatusPill(text = status.displayName, containerColor = bg, contentColor = fg)
}

@Composable
fun RecruitmentStatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
