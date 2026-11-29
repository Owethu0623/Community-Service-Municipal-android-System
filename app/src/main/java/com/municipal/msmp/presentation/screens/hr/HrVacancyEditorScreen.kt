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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.EmploymentType
import com.municipal.msmp.domain.model.VacancyStatus
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun HrVacancyEditorScreen(
    viewModel: HrVacancyEditorViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = if (uiState.editingVacancyId == null) "Create Vacancy" else "Edit Vacancy",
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
                                ?: "Vacancy creation and editing require an active HR_OFFICER account.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    uiState.savedVacancy != null -> {
                        val saved = uiState.savedVacancy!!
                        MsmpCard {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircle,
                                title = "Vacancy Saved",
                                message = "${saved.vacancyReference} · ${saved.title} is now ${saved.status.displayName}.",
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                            MsmpPrimaryButton(
                                text = "Return to Vacancy Management",
                                onClick = onNavigateBack
                            )
                        }
                    }

                    else -> {
                        uiState.errorMessage?.let { err ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Validation Error",
                                message = err,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        if (uiState.currentStatus == VacancyStatus.ARCHIVED) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Lock,
                                title = "Archived Vacancy (Read-Only)",
                                message = "Archived vacancies are retained for audit history and cannot be edited or reopened.",
                                containerColor = WarningContainer,
                                contentColor = WarningAmber
                            )
                        }

                        val editable = uiState.currentStatus != VacancyStatus.ARCHIVED

                        MsmpCard {
                            uiState.existingReference?.let { ref ->
                                Text(
                                    text = "$ref · Status: ${uiState.currentStatus.displayName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                            }

                            OutlinedTextField(
                                value = uiState.title,
                                onValueChange = viewModel::updateTitle,
                                label = { Text("Job Title") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = editable
                            )

                            Text(
                                text = "Department",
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
                                        selected = uiState.selectedDepartmentId == dept.departmentId,
                                        onClick = { if (editable) viewModel.selectDepartment(dept.departmentId) },
                                        label = { Text(dept.name) },
                                        enabled = editable
                                    )
                                }
                            }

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
                                        selected = uiState.employmentType == type,
                                        onClick = { if (editable) viewModel.selectEmploymentType(type) },
                                        label = { Text(type.displayName) },
                                        enabled = editable
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = uiState.description,
                                onValueChange = viewModel::updateDescription,
                                label = { Text("Role Description") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                enabled = editable
                            )
                            OutlinedTextField(
                                value = uiState.responsibilities,
                                onValueChange = viewModel::updateResponsibilities,
                                label = { Text("Key Responsibilities") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                enabled = editable
                            )
                            OutlinedTextField(
                                value = uiState.requiredQualifications,
                                onValueChange = viewModel::updateQualifications,
                                label = { Text("Required Qualifications") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                enabled = editable
                            )
                            OutlinedTextField(
                                value = uiState.experienceRequirements,
                                onValueChange = viewModel::updateExperience,
                                label = { Text("Experience Requirements") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                enabled = editable
                            )
                            OutlinedTextField(
                                value = uiState.requiredDocumentsSummary,
                                onValueChange = viewModel::updateRequiredDocs,
                                label = { Text("Required Supporting Documents") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                enabled = editable
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = uiState.openingDateIso,
                                    onValueChange = viewModel::updateOpeningDate,
                                    label = { Text("Opening (YYYY-MM-DD)") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    enabled = editable
                                )
                                OutlinedTextField(
                                    value = uiState.closingDateIso,
                                    onValueChange = viewModel::updateClosingDate,
                                    label = { Text("Closing (YYYY-MM-DD)") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    enabled = editable
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = uiState.salaryMinRands,
                                    onValueChange = viewModel::updateSalaryMin,
                                    label = { Text("Min Salary (ZAR/yr)") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    enabled = editable
                                )
                                OutlinedTextField(
                                    value = uiState.salaryMaxRands,
                                    onValueChange = viewModel::updateSalaryMax,
                                    label = { Text("Max Salary (ZAR/yr)") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    enabled = editable
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = uiState.isSalaryDisclosed,
                                    onCheckedChange = viewModel::setSalaryDisclosed,
                                    enabled = editable
                                )
                                Text(
                                    text = "Disclose salary range on public vacancy listing",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        if (editable) {
                            when (uiState.currentStatus) {
                                VacancyStatus.PUBLISHED -> {
                                    MsmpPrimaryButton(
                                        text = "Save Published Changes",
                                        onClick = { viewModel.saveVacancy(publishImmediately = false) },
                                        isLoading = uiState.isSaving
                                    )
                                }

                                VacancyStatus.CLOSED -> {
                                    MsmpPrimaryButton(
                                        text = "Save & Re-Publish Vacancy",
                                        onClick = { viewModel.saveVacancy(publishImmediately = true) },
                                        isLoading = uiState.isSaving
                                    )
                                    MsmpOutlinedButton(
                                        text = "Save Changes (Keep Closed)",
                                        onClick = { viewModel.saveVacancy(publishImmediately = false) },
                                        enabled = !uiState.isSaving
                                    )
                                }

                                else -> {
                                    MsmpPrimaryButton(
                                        text = if (uiState.editingVacancyId == null) "Save & Publish Vacancy" else "Save & Publish",
                                        onClick = { viewModel.saveVacancy(publishImmediately = true) },
                                        isLoading = uiState.isSaving
                                    )
                                    MsmpOutlinedButton(
                                        text = "Save Draft Only",
                                        onClick = { viewModel.saveVacancy(publishImmediately = false) },
                                        enabled = !uiState.isSaving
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
