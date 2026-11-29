package com.municipal.msmp.presentation.screens.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.ProjectDepartmentOption
import com.municipal.msmp.domain.model.ProjectPolicy
import com.municipal.msmp.domain.model.ProjectStatus
import com.municipal.msmp.domain.model.ProjectSuburbOption
import com.municipal.msmp.domain.model.ProjectUserOption
import com.municipal.msmp.domain.model.ProjectWardOption
import com.municipal.msmp.domain.model.SaveProjectInput
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextMuted
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterOrEditProjectScreen(
    viewModel: RegisterOrEditProjectViewModel,
    onNavigateBack: () -> Unit,
    onSavedProject: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val today = remember { LocalDate.now() }

    var projectReference by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var objectives by remember { mutableStateOf("") }
    var selectedDept by remember { mutableStateOf<ProjectDepartmentOption?>(null) }
    var selectedManager by remember { mutableStateOf<ProjectUserOption?>(null) }
    var locationSummary by remember { mutableStateOf("") }
    var selectedWard by remember { mutableStateOf<ProjectWardOption?>(null) }
    var selectedSuburb by remember { mutableStateOf<ProjectSuburbOption?>(null) }
    var startDate by remember { mutableStateOf(today.toString()) }
    var plannedCompletionDate by remember { mutableStateOf(today.plusDays(120).toString()) }
    var actualCompletionDate by remember { mutableStateOf("") }
    var approvedBudgetRands by remember { mutableStateOf("") }
    var allocatedBudgetRands by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(ProjectStatus.PLANNED) }
    var publishToCitizens by remember { mutableStateOf(false) }
    var publicSummary by remember { mutableStateOf("") }
    var publicLocationLabel by remember { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    var deptExp by remember { mutableStateOf(false) }
    var mgrExp by remember { mutableStateOf(false) }
    var wardExp by remember { mutableStateOf(false) }
    var suburbExp by remember { mutableStateOf(false) }
    var statusExp by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isLoading, uiState.existingProject) {
        if (!uiState.isLoading && !initialized) {
            val existing = uiState.existingProject
            if (existing != null) {
                val s = existing.summary
                projectReference = s.projectReference
                title = s.title
                description = s.description
                objectives = s.objectives
                selectedDept = uiState.departments.firstOrNull { it.departmentId == s.departmentId }
                selectedManager = uiState.staffUsers.firstOrNull { it.userId == s.projectManagerUserId }
                locationSummary = s.locationSummary
                selectedWard = uiState.wards.firstOrNull { it.wardId == s.wardId }
                selectedSuburb = uiState.suburbs.firstOrNull { it.suburbId == s.suburbId }
                startDate = formatProjectEpochDay(s.startDateEpochDay)
                plannedCompletionDate = formatProjectEpochDay(s.plannedCompletionEpochDay)
                actualCompletionDate = s.actualCompletionEpochDay?.let(::formatProjectEpochDay).orEmpty()
                approvedBudgetRands = String.format(java.util.Locale.US, "%.2f", s.budgetSummary.approvedBudgetCents / 100.0)
                allocatedBudgetRands = String.format(java.util.Locale.US, "%.2f", s.budgetSummary.allocatedBudgetCents / 100.0)
                status = s.status
                publishToCitizens = s.isPublishedToCitizens
                publicSummary = existing.publicSummary.orEmpty()
                publicLocationLabel = existing.publicLocationLabel.orEmpty()
            } else {
                selectedDept = uiState.departments.firstOrNull()
                selectedManager = uiState.staffUsers.firstOrNull()
                selectedWard = uiState.wards.firstOrNull()
            }
            initialized = true
        }
    }

    val filteredSuburbs = remember(selectedWard, uiState.suburbs) {
        if (selectedWard == null) uiState.suburbs else uiState.suburbs.filter { it.wardId == selectedWard!!.wardId }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = if (uiState.isEditing) "Edit Municipal Project" else "Register Municipal Project",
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
                    .widthIn(max = 820.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (!uiState.canManageRegister) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Permission Required",
                        message = "Only Project Managers, Administrators, or Department Managers can register or edit municipal projects.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    (localError ?: uiState.errorMessage)?.let { msg ->
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Validation Error",
                            message = msg,
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    MsmpCard {
                        Text(
                            text = "Core Project Identification",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        ProjectInputField(
                            value = projectReference,
                            onValueChange = { projectReference = it },
                            label = "Unique Project Reference *",
                            placeholder = "e.g. PRJ-INF-2026-01"
                        )
                        ProjectInputField(
                            value = title,
                            onValueChange = { title = it },
                            label = "Project Title *"
                        )
                        ProjectInputField(
                            value = description,
                            onValueChange = { description = it },
                            label = "Scope & Description *",
                            singleLine = false
                        )
                        ProjectInputField(
                            value = objectives,
                            onValueChange = { objectives = it },
                            label = "Municipal Strategic Objectives *",
                            singleLine = false
                        )

                        ExposedDropdownMenuBox(expanded = deptExp, onExpandedChange = { deptExp = it }) {
                            OutlinedTextField(
                                value = selectedDept?.name ?: "Select Department",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Responsible Department *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(deptExp) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(expanded = deptExp, onDismissRequest = { deptExp = false }) {
                                uiState.departments.forEach { dept ->
                                    DropdownMenuItem(
                                        text = { Text("${dept.departmentCode} · ${dept.name}") },
                                        onClick = { selectedDept = dept; deptExp = false }
                                    )
                                }
                            }
                        }

                        ExposedDropdownMenuBox(expanded = mgrExp, onExpandedChange = { mgrExp = it }) {
                            OutlinedTextField(
                                value = selectedManager?.let { "${it.fullName} (${it.primaryRoleCode})" } ?: "Select Project Manager",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Assigned Project Manager *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(mgrExp) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(expanded = mgrExp, onDismissRequest = { mgrExp = false }) {
                                uiState.staffUsers.forEach { staff ->
                                    DropdownMenuItem(
                                        text = { Text("${staff.fullName} (${staff.primaryRoleCode})") },
                                        onClick = { selectedManager = staff; mgrExp = false }
                                    )
                                }
                            }
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "Location, Schedule & Approved Capital Authority",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        ProjectInputField(
                            value = locationSummary,
                            onValueChange = { locationSummary = it },
                            label = "Site / Street / Corridor Location *"
                        )

                        if (uiState.wards.isNotEmpty()) {
                            ExposedDropdownMenuBox(expanded = wardExp, onExpandedChange = { wardExp = it }) {
                                OutlinedTextField(
                                    value = selectedWard?.wardName ?: "All Wards / Unspecified",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Municipal Ward (Optional)") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(wardExp) },
                                    modifier = Modifier.fillMaxWidth().menuAnchor()
                                )
                                ExposedDropdownMenu(expanded = wardExp, onDismissRequest = { wardExp = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Unspecified") },
                                        onClick = { selectedWard = null; selectedSuburb = null; wardExp = false }
                                    )
                                    uiState.wards.forEach { w ->
                                        DropdownMenuItem(
                                            text = { Text("${w.wardCode} · ${w.wardName}") },
                                            onClick = {
                                                selectedWard = w
                                                if (selectedSuburb?.wardId != w.wardId) selectedSuburb = null
                                                wardExp = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        if (filteredSuburbs.isNotEmpty()) {
                            ExposedDropdownMenuBox(expanded = suburbExp, onExpandedChange = { suburbExp = it }) {
                                OutlinedTextField(
                                    value = selectedSuburb?.suburbName ?: "Select Suburb (Optional)",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Suburb (Optional)") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(suburbExp) },
                                    modifier = Modifier.fillMaxWidth().menuAnchor()
                                )
                                ExposedDropdownMenu(expanded = suburbExp, onDismissRequest = { suburbExp = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Unspecified") },
                                        onClick = { selectedSuburb = null; suburbExp = false }
                                    )
                                    filteredSuburbs.forEach { sub ->
                                        DropdownMenuItem(
                                            text = { Text(sub.suburbName) },
                                            onClick = { selectedSuburb = sub; suburbExp = false }
                                        )
                                    }
                                }
                            }
                        }

                        ProjectInputField(startDate, { startDate = it }, "Start Date (YYYY-MM-DD) *")
                        ProjectInputField(plannedCompletionDate, { plannedCompletionDate = it }, "Planned Completion Date (YYYY-MM-DD) *")
                        ProjectInputField(actualCompletionDate, { actualCompletionDate = it }, "Actual Completion Date (YYYY-MM-DD, Optional)")

                        ProjectInputField(
                            value = approvedBudgetRands,
                            onValueChange = { approvedBudgetRands = it },
                            label = "Council-Approved Budget (Rands) *",
                            keyboardType = KeyboardType.Decimal
                        )
                        ProjectInputField(
                            value = allocatedBudgetRands,
                            onValueChange = { allocatedBudgetRands = it },
                            label = "Allocated Tranche (Rands) *",
                            keyboardType = KeyboardType.Decimal
                        )
                        Text(
                            text = "Note: Approved budget represents council spending authority only—it is never treated as spent expenditure.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )

                        ExposedDropdownMenuBox(expanded = statusExp, onExpandedChange = { statusExp = it }) {
                            OutlinedTextField(
                                value = status.displayName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Project Status *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(statusExp) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(expanded = statusExp, onDismissRequest = { statusExp = false }) {
                                ProjectStatus.entries.forEach { item ->
                                    DropdownMenuItem(
                                        text = { Text(item.displayName) },
                                        onClick = { status = item; statusExp = false }
                                    )
                                }
                            }
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "Citizen Public Transparency Settings",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Only sanitized description, public location, planned completion, public updates, and non-confidential attachments are published. Budgets, contracts, vendors, and internal risks remain hidden.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = publishToCitizens,
                                enabled = uiState.canPublishToCitizens,
                                onCheckedChange = { publishToCitizens = it }
                            )
                            Text("Publish summary to Citizen Infrastructure Tracker", style = MaterialTheme.typography.bodySmall)
                        }
                        if (publishToCitizens) {
                            ProjectInputField(
                                value = publicSummary,
                                onValueChange = { publicSummary = it },
                                label = "Citizen-Friendly Description (Optional override)",
                                singleLine = false
                            )
                            ProjectInputField(
                                value = publicLocationLabel,
                                onValueChange = { publicLocationLabel = it },
                                label = "Public Location Label (Optional override)"
                            )
                        }
                    }

                    MsmpPrimaryButton(
                        text = when {
                            uiState.isSubmitting -> "Saving Project..."
                            uiState.isEditing -> "Save Project Updates"
                            else -> "Register Municipal Project"
                        },
                        enabled = !uiState.isSubmitting,
                        onClick = {
                            localError = null
                            val dept = selectedDept
                            val mgr = selectedManager
                            val startEpoch = ProjectPolicy.parseIsoDateEpochDay(startDate)
                            val plannedEpoch = ProjectPolicy.parseIsoDateEpochDay(plannedCompletionDate)
                            val actualEpoch = if (actualCompletionDate.isBlank()) null else ProjectPolicy.parseIsoDateEpochDay(actualCompletionDate)
                            val approvedCents = ProjectPolicy.parseCurrencyRandsToCents(approvedBudgetRands)
                            val allocatedCents = ProjectPolicy.parseCurrencyRandsToCents(allocatedBudgetRands)

                            when {
                                projectReference.trim().length < 3 -> localError = "Enter a unique project reference."
                                title.trim().length < 4 -> localError = "Enter a clear project title."
                                description.trim().length < 8 -> localError = "Enter a project description."
                                objectives.trim().length < 5 -> localError = "Enter measurable project objectives."
                                dept == null -> localError = "Select a responsible department."
                                mgr == null -> localError = "Select an assigned project manager."
                                locationSummary.trim().length < 3 -> localError = "Enter a project location summary."
                                startEpoch == null || plannedEpoch == null || plannedEpoch < startEpoch ->
                                    localError = "Enter valid YYYY-MM-DD dates with planned completion >= start."
                                actualCompletionDate.isNotBlank() && actualEpoch == null ->
                                    localError = "Enter actual completion date in YYYY-MM-DD format."
                                approvedCents == null || approvedCents <= 0L ->
                                    localError = "Approved budget must be greater than zero."
                                allocatedCents == null || allocatedCents > approvedCents ->
                                    localError = "Allocated budget cannot exceed approved budget."
                                else -> {
                                    viewModel.saveProject(
                                        input = SaveProjectInput(
                                            projectId = uiState.existingProject?.summary?.projectId,
                                            projectReference = projectReference.trim(),
                                            title = title.trim(),
                                            description = description.trim(),
                                            objectives = objectives.trim(),
                                            departmentId = dept.departmentId,
                                            projectManagerUserId = mgr.userId,
                                            locationSummary = locationSummary.trim(),
                                            wardId = selectedWard?.wardId,
                                            suburbId = selectedSuburb?.suburbId,
                                            startDateEpochDay = startEpoch,
                                            plannedCompletionEpochDay = plannedEpoch,
                                            actualCompletionEpochDay = actualEpoch,
                                            approvedBudgetCents = approvedCents,
                                            allocatedBudgetCents = allocatedCents,
                                            status = status,
                                            isPublishedToCitizens = publishToCitizens,
                                            publicSummary = publicSummary.trim().takeIf { it.isNotBlank() },
                                            publicLocationLabel = publicLocationLabel.trim().takeIf { it.isNotBlank() }
                                        ),
                                        onSaved = onSavedProject
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
