package com.municipal.msmp.presentation.screens.organisation

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.DepartmentDirectoryItem
import com.municipal.msmp.domain.model.EmployeeSummaryRecord
import com.municipal.msmp.domain.model.UpsertDepartmentInput
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun DepartmentDirectoryScreen(
    viewModel: DepartmentDirectoryViewModel,
    onNavigateBack: () -> Unit,
    onOpenHierarchy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingDepartment by remember { mutableStateOf<DepartmentDirectoryItem?>(null) }

    if (showCreateDialog || editingDepartment != null) {
        DepartmentEditorDialog(
            existing = editingDepartment,
            allDepartments = uiState.departments,
            allEmployees = uiState.employees,
            onDismiss = {
                showCreateDialog = false
                editingDepartment = null
            },
            onSave = { input ->
                viewModel.saveDepartment(input)
                showCreateDialog = false
                editingDepartment = null
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Municipal Departments",
                onNavigateBack = onNavigateBack,
                actions = {
                    if (uiState.canManageDepartments) {
                        IconButton(onClick = { showCreateDialog = true }) {
                            Icon(Icons.Outlined.Add, contentDescription = "Create Department")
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
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OrganisationPrototypeNotice(
                    extraNote = if (uiState.canManageDepartments) {
                        "Authorised Administrators can create, edit, activate, and deactivate municipal departments."
                    } else {
                        "Read-only view: creating or editing departments requires ADMINISTRATOR or SYSTEM_ADMINISTRATOR privileges."
                    }
                )

                uiState.bannerMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Department Updated",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }

                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Action Blocked or Invalid",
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
                } else if (!uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Denied",
                        message = "Department directory records are restricted to active municipal staff accounts.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    MsmpOutlinedButton(
                        text = "View Organisational Hierarchy & Reporting",
                        onClick = onOpenHierarchy
                    )

                    MsmpTextField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::updateSearchQuery,
                        label = "Search departments, codes, managers, locations...",
                        leadingIcon = Icons.Outlined.Search
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DepartmentActiveFilter.entries.forEach { filter ->
                            FilterChip(
                                selected = uiState.activeFilter == filter,
                                onClick = { viewModel.updateActiveFilter(filter) },
                                label = { Text(filter.label) }
                            )
                        }
                    }

                    if (uiState.filteredDepartments.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No municipal departments match the selected filters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        Text(
                            text = "${uiState.filteredDepartments.size} Municipal Unit(s)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        uiState.filteredDepartments.forEach { department ->
                            DepartmentDirectoryCard(
                                department = department,
                                canManageDepartments = uiState.canManageDepartments,
                                onEdit = { editingDepartment = department },
                                onToggleActive = {
                                    viewModel.toggleDepartmentActive(
                                        departmentId = department.departmentId,
                                        targetActive = !department.isActive
                                    )
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DepartmentEditorDialog(
    existing: DepartmentDirectoryItem?,
    allDepartments: List<DepartmentDirectoryItem>,
    allEmployees: List<EmployeeSummaryRecord>,
    onDismiss: () -> Unit,
    onSave: (UpsertDepartmentInput) -> Unit
) {
    var code by remember(existing?.departmentId) { mutableStateOf(existing?.departmentCode.orEmpty()) }
    var name by remember(existing?.departmentId) { mutableStateOf(existing?.name.orEmpty()) }
    var description by remember(existing?.departmentId) { mutableStateOf(existing?.description.orEmpty()) }
    var officeLocation by remember(existing?.departmentId) { mutableStateOf(existing?.officeLocation.orEmpty()) }
    var contactEmail by remember(existing?.departmentId) { mutableStateOf(existing?.contactEmail.orEmpty()) }
    var parentDepartmentId by remember(existing?.departmentId) { mutableStateOf(existing?.parentDepartmentId) }
    var headEmployeeProfileId by remember(existing?.departmentId) { mutableStateOf(existing?.headEmployeeProfileId) }

    val eligibleParents = allDepartments.filter { it.departmentId != existing?.departmentId }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (existing == null) "Create Municipal Department" else "Edit Department · ${existing.name}")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MsmpTextField(
                    value = code,
                    onValueChange = { code = it.uppercase() },
                    label = "Department Code",
                    placeholder = "e.g., ROADS_TRANSPORT",
                    leadingIcon = Icons.Outlined.AccountBalance
                )
                MsmpTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Department Name",
                    placeholder = "e.g., Roads and Transport",
                    leadingIcon = null
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Mandate & Responsibilities") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4
                )
                MsmpTextField(
                    value = officeLocation,
                    onValueChange = { officeLocation = it },
                    label = "Office / Depot Location",
                    leadingIcon = Icons.Outlined.LocationOn
                )
                MsmpTextField(
                    value = contactEmail,
                    onValueChange = { contactEmail = it },
                    label = "Department Contact Email (Optional)",
                    leadingIcon = Icons.Outlined.Email
                )

                Text(
                    text = "Parent Department (Optional)",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = parentDepartmentId == null,
                        onClick = { parentDepartmentId = null },
                        label = { Text("Top-Level") }
                    )
                    eligibleParents.forEach { parent ->
                        FilterChip(
                            selected = parentDepartmentId == parent.departmentId,
                            onClick = { parentDepartmentId = parent.departmentId },
                            label = { Text(parent.name) }
                        )
                    }
                }

                Text(
                    text = "Department Manager / Head (Optional)",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = headEmployeeProfileId == null,
                        onClick = { headEmployeeProfileId = null },
                        label = { Text("Unassigned") }
                    )
                    allEmployees.take(15).forEach { emp ->
                        FilterChip(
                            selected = headEmployeeProfileId == emp.employeeProfileId,
                            onClick = { headEmployeeProfileId = emp.employeeProfileId },
                            label = { Text("${emp.fullName} (${emp.employeeNumber})") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        UpsertDepartmentInput(
                            departmentId = existing?.departmentId,
                            departmentCode = code,
                            name = name,
                            description = description,
                            parentDepartmentId = parentDepartmentId,
                            headEmployeeProfileId = headEmployeeProfileId,
                            officeLocation = officeLocation,
                            contactEmail = contactEmail
                        )
                    )
                }
            ) {
                Text(if (existing == null) "Create" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
