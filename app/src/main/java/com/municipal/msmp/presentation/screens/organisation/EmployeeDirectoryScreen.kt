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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.municipal.msmp.domain.model.EmployeeEmploymentStatus
import com.municipal.msmp.domain.model.EmployeeSummaryRecord
import com.municipal.msmp.domain.model.EmploymentType
import com.municipal.msmp.domain.model.JobTitleRecord
import com.municipal.msmp.domain.model.LinkableUserAccountSummary
import com.municipal.msmp.domain.model.UpsertEmployeeInput
import com.municipal.msmp.domain.model.UpsertJobTitleInput
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary
import java.time.LocalDate

@Composable
fun EmployeeDirectoryScreen(
    viewModel: EmployeeDirectoryViewModel,
    onNavigateBack: () -> Unit,
    onEmployeeSelected: (Long) -> Unit,
    onOpenDepartments: () -> Unit,
    onOpenHierarchy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showRegisterDialog by remember { mutableStateOf(false) }
    var showJobTitlesDialog by remember { mutableStateOf(false) }

    if (showRegisterDialog) {
        EmployeeFormDialog(
            existing = null,
            departments = uiState.departments,
            employees = uiState.employees,
            jobTitles = uiState.jobTitles,
            linkableAccounts = uiState.linkableAccounts,
            onDismiss = { showRegisterDialog = false },
            onSave = { input ->
                viewModel.registerOrUpdateEmployee(input)
                showRegisterDialog = false
            }
        )
    }

    if (showJobTitlesDialog) {
        JobTitlesCatalogDialog(
            jobTitles = uiState.jobTitles,
            departments = uiState.departments,
            canManageEmployees = uiState.canManageEmployees,
            onDismiss = { showJobTitlesDialog = false },
            onAddJobTitle = { input -> viewModel.saveJobTitle(input) }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Municipal Staff Directory",
                onNavigateBack = onNavigateBack,
                actions = {
                    if (uiState.canManageEmployees) {
                        IconButton(onClick = { showRegisterDialog = true }) {
                            Icon(Icons.Outlined.Add, contentDescription = "Register Employee")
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
                    extraNote = "Authorised HR Officers and Administrators manage employee records here. " +
                        "Linking a staff profile to an eligible staff account never grants privileged roles."
                )

                uiState.bannerMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Staff Record Saved",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }

                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation or Access Error",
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
                        message = "HR employee directory records are restricted to HR Officers, Administrators, Department Managers, and Auditors. Finance and public accounts cannot freely browse HR records.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpOutlinedButton(
                            text = "Departments",
                            onClick = onOpenDepartments,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Org Chart",
                            onClick = onOpenHierarchy,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    MsmpOutlinedButton(
                        text = "Standard Job Titles Catalog (${uiState.jobTitles.size})",
                        onClick = { showJobTitlesDialog = true }
                    )

                    MsmpTextField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::updateSearchQuery,
                        label = "Search employee #, name, job title, skill, location...",
                        leadingIcon = Icons.Outlined.Search
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedDepartmentId == null,
                            onClick = { viewModel.selectDepartment(null) },
                            label = { Text("All Departments") }
                        )
                        uiState.departments.filter { it.isActive }.forEach { dept ->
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
                            selected = uiState.selectedStatus == null,
                            onClick = { viewModel.selectStatus(null) },
                            label = { Text("All Statuses") }
                        )
                        EmployeeEmploymentStatus.entries.forEach { st ->
                            FilterChip(
                                selected = uiState.selectedStatus == st,
                                onClick = { viewModel.selectStatus(st) },
                                label = { Text(st.displayName) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AccountLinkFilter.entries.forEach { linkFilter ->
                            FilterChip(
                                selected = uiState.linkFilter == linkFilter,
                                onClick = { viewModel.selectLinkFilter(linkFilter) },
                                label = { Text(linkFilter.label) }
                            )
                        }
                    }

                    if (uiState.filteredEmployees.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No municipal employees match the selected filters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        Text(
                            text = "${uiState.filteredEmployees.size} Employee Profile(s)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        uiState.filteredEmployees.forEach { employee ->
                            EmployeeSummaryCard(
                                employee = employee,
                                onClick = { onEmployeeSelected(employee.employeeProfileId) }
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
fun EmployeeFormDialog(
    existing: EmployeeSummaryRecord?,
    departments: List<DepartmentDirectoryItem>,
    employees: List<EmployeeSummaryRecord>,
    jobTitles: List<JobTitleRecord>,
    linkableAccounts: List<LinkableUserAccountSummary>,
    onDismiss: () -> Unit,
    onSave: (UpsertEmployeeInput) -> Unit
) {
    var employeeNumber by remember(existing?.employeeProfileId) {
        mutableStateOf(existing?.employeeNumber.orEmpty())
    }
    var firstName by remember(existing?.employeeProfileId) {
        mutableStateOf(existing?.firstName.orEmpty())
    }
    var lastName by remember(existing?.employeeProfileId) {
        mutableStateOf(existing?.lastName.orEmpty())
    }
    var email by remember(existing?.employeeProfileId) {
        mutableStateOf(existing?.email.orEmpty())
    }
    var phoneNumber by remember(existing?.employeeProfileId) {
        mutableStateOf(existing?.phoneNumber.orEmpty())
    }
    var selectedDepartmentId by remember(existing?.employeeProfileId) {
        mutableStateOf(existing?.departmentId)
    }
    var selectedJobTitleId by remember(existing?.employeeProfileId) {
        mutableStateOf(existing?.jobTitleId)
    }
    var jobTitle by remember(existing?.employeeProfileId) {
        mutableStateOf(existing?.jobTitle.orEmpty())
    }
    var employmentType by remember(existing?.employeeProfileId) {
        mutableStateOf(existing?.employmentType ?: EmploymentType.FULL_TIME)
    }
    var employmentStatus by remember(existing?.employeeProfileId) {
        mutableStateOf(existing?.employmentStatus ?: EmployeeEmploymentStatus.ACTIVE)
    }
    var selectedSupervisorId by remember(existing?.employeeProfileId) {
        mutableStateOf(existing?.supervisorEmployeeId)
    }
    var startDateText by remember(existing?.employeeProfileId) {
        val epochDay = existing?.startDateEpochDay ?: LocalDate.now().toEpochDay()
        mutableStateOf(LocalDate.ofEpochDay(epochDay).toString())
    }
    var workLocation by remember(existing?.employeeProfileId) {
        mutableStateOf(existing?.workLocation.orEmpty())
    }
    var isFieldAvailable by remember(existing?.employeeProfileId) {
        mutableStateOf(existing?.isFieldAvailable ?: true)
    }
    var selectedLinkUserId by remember(existing?.employeeProfileId) {
        mutableStateOf(existing?.userId)
    }
    var dateError by remember { mutableStateOf<String?>(null) }

    val availableSupervisors = employees.filter { it.employeeProfileId != existing?.employeeProfileId }
    val eligibleAccounts = linkableAccounts.filter { acct ->
        acct.isStaffEligibleForLinking &&
            (acct.linkedEmployeeProfileId == null || acct.linkedEmployeeProfileId == existing?.employeeProfileId)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (existing == null) "Register Employee" else "Update Employee · ${existing.employeeNumber}")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MsmpTextField(
                    value = employeeNumber,
                    onValueChange = { employeeNumber = it.uppercase() },
                    label = "Unique Employee Number",
                    placeholder = "e.g., EMP-2026-019",
                    leadingIcon = Icons.Outlined.Badge
                )
                MsmpTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = "First Name",
                    leadingIcon = Icons.Outlined.Person
                )
                MsmpTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = "Last Name",
                    leadingIcon = Icons.Outlined.Person
                )
                MsmpTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Work Email",
                    leadingIcon = Icons.Outlined.Email
                )
                MsmpTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = "Contact Number",
                    leadingIcon = Icons.Outlined.Phone
                )
                MsmpTextField(
                    value = workLocation,
                    onValueChange = { workLocation = it },
                    label = "Primary Work Location",
                    placeholder = "e.g., Civic Centre Block B",
                    leadingIcon = Icons.Outlined.LocationOn
                )
                MsmpTextField(
                    value = startDateText,
                    onValueChange = {
                        startDateText = it
                        dateError = null
                    },
                    label = "Start Date (YYYY-MM-DD)",
                    placeholder = "2026-01-15",
                    errorMessage = dateError,
                    leadingIcon = null
                )

                Text("Department", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    departments.filter { it.isActive || it.departmentId == existing?.departmentId }.forEach { dept ->
                        FilterChip(
                            selected = selectedDepartmentId == dept.departmentId,
                            onClick = { selectedDepartmentId = dept.departmentId },
                            label = { Text(dept.name) }
                        )
                    }
                }

                Text("Standard Job Title Preset (Optional)", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    jobTitles.filter { it.isActive }.take(10).forEach { jt ->
                        FilterChip(
                            selected = selectedJobTitleId == jt.jobTitleId,
                            onClick = {
                                selectedJobTitleId = jt.jobTitleId
                                jobTitle = jt.titleName
                                if (selectedDepartmentId == null && jt.departmentId != null) {
                                    selectedDepartmentId = jt.departmentId
                                }
                            },
                            label = { Text(jt.titleName) }
                        )
                    }
                }

                MsmpTextField(
                    value = jobTitle,
                    onValueChange = {
                        jobTitle = it
                        selectedJobTitleId = null
                    },
                    label = "Job Title",
                    leadingIcon = Icons.Outlined.WorkOutline
                )

                Text("Employment Type", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    EmploymentType.entries.forEach { type ->
                        FilterChip(
                            selected = employmentType == type,
                            onClick = { employmentType = type },
                            label = { Text(type.displayName) }
                        )
                    }
                }

                Text("Employment Status", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    EmployeeEmploymentStatus.entries.forEach { st ->
                        FilterChip(
                            selected = employmentStatus == st,
                            onClick = { employmentStatus = st },
                            label = { Text(st.displayName) }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isFieldAvailable,
                        onCheckedChange = { isFieldAvailable = it }
                    )
                    Text("Available for Field Maintenance Dispatch", style = MaterialTheme.typography.bodyMedium)
                }

                Text("Supervisor / Line Manager (Optional)", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedSupervisorId == null,
                        onClick = { selectedSupervisorId = null },
                        label = { Text("No Supervisor") }
                    )
                    availableSupervisors.take(12).forEach { sup ->
                        FilterChip(
                            selected = selectedSupervisorId == sup.employeeProfileId,
                            onClick = { selectedSupervisorId = sup.employeeProfileId },
                            label = { Text("${sup.fullName} (${sup.employeeNumber})") }
                        )
                    }
                }

                Text(
                    text = "Link Municipal User Account (Staff Accounts Only · Preserves Roles)",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedLinkUserId == null,
                        onClick = { selectedLinkUserId = null },
                        label = { Text("No Account Link") }
                    )
                    eligibleAccounts.forEach { acct ->
                        FilterChip(
                            selected = selectedLinkUserId == acct.userId,
                            onClick = { selectedLinkUserId = acct.userId },
                            label = { Text("${acct.fullName} (${acct.roles.firstOrNull()?.displayName ?: "Staff"})") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsedDate = runCatching { LocalDate.parse(startDateText.trim()).toEpochDay() }.getOrNull()
                    if (parsedDate == null) {
                        dateError = "Use YYYY-MM-DD format (e.g. 2026-01-15)."
                        return@TextButton
                    }
                    onSave(
                        UpsertEmployeeInput(
                            employeeProfileId = existing?.employeeProfileId,
                            employeeNumber = employeeNumber,
                            firstName = firstName,
                            lastName = lastName,
                            email = email,
                            phoneNumber = phoneNumber,
                            departmentId = selectedDepartmentId,
                            jobTitleId = selectedJobTitleId,
                            jobTitle = jobTitle,
                            employmentType = employmentType,
                            startDateEpochDay = parsedDate,
                            employmentStatus = employmentStatus,
                            supervisorEmployeeId = selectedSupervisorId,
                            workLocation = workLocation,
                            isFieldAvailable = isFieldAvailable,
                            linkUserId = selectedLinkUserId
                        )
                    )
                }
            ) {
                Text(if (existing == null) "Register" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JobTitlesCatalogDialog(
    jobTitles: List<JobTitleRecord>,
    departments: List<DepartmentDirectoryItem>,
    canManageEmployees: Boolean,
    onDismiss: () -> Unit,
    onAddJobTitle: (UpsertJobTitleInput) -> Unit
) {
    var titleCode by remember { mutableStateOf("") }
    var titleName by remember { mutableStateOf("") }
    var gradeLevel by remember { mutableStateOf("T10") }
    var selectedDeptId by remember { mutableStateOf<Long?>(null) }
    var isManagement by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Municipal Job Titles Catalog") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                jobTitles.forEach { jt ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${jt.titleName} (${jt.titleCode})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        val meta = listOfNotNull(
                            jt.departmentName,
                            jt.gradeLevel.takeIf { it.isNotBlank() }?.let { "Grade $it" },
                            if (jt.isManagementRole) "Management" else null,
                            if (jt.isDemonstrationData) "Demo" else null
                        ).joinToString(" · ")
                        Text(meta, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    HorizontalDivider()
                }

                if (canManageEmployees) {
                    Text(
                        text = "Add New Job Title",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                    MsmpTextField(
                        value = titleCode,
                        onValueChange = { titleCode = it.uppercase() },
                        label = "Title Code",
                        placeholder = "e.g., CIVIL_INSPECTOR",
                        leadingIcon = null
                    )
                    MsmpTextField(
                        value = titleName,
                        onValueChange = { titleName = it },
                        label = "Job Title Name",
                        leadingIcon = null
                    )
                    MsmpTextField(
                        value = gradeLevel,
                        onValueChange = { gradeLevel = it },
                        label = "Grade Level",
                        leadingIcon = null
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = selectedDeptId == null,
                            onClick = { selectedDeptId = null },
                            label = { Text("All Units") }
                        )
                        departments.filter { it.isActive }.take(8).forEach { dept ->
                            FilterChip(
                                selected = selectedDeptId == dept.departmentId,
                                onClick = { selectedDeptId = dept.departmentId },
                                label = { Text(dept.name) }
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isManagement, onCheckedChange = { isManagement = it })
                        Text("Management / Supervisory Role", style = MaterialTheme.typography.bodyMedium)
                    }
                    MsmpOutlinedButton(
                        text = "Add Job Title",
                        onClick = {
                            onAddJobTitle(
                                UpsertJobTitleInput(
                                    titleCode = titleCode,
                                    titleName = titleName,
                                    departmentId = selectedDeptId,
                                    gradeLevel = gradeLevel,
                                    isManagementRole = isManagement
                                )
                            )
                            titleCode = ""
                            titleName = ""
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
