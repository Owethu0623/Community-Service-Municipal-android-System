package com.municipal.msmp.presentation.screens.compliance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ComplianceRegisterScreen(
    viewModel: ComplianceRegisterViewModel,
    onOpenRequirementDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Compliance Register",
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (uiState.canManage) {
                FloatingActionButton(
                    onClick = {
                        viewModel.clearFeedback()
                        showCreateDialog = true
                    },
                    containerColor = NavyPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Register Requirement")
                }
            }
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CompliancePrototypeBanner()

                uiState.feedbackMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Compliance Register Updated",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation Error",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (!uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "You do not have permission to view the compliance register.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    ComplianceInputField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::updateSearchQuery,
                        label = "Search by code, title, policy reference, or department"
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ComplianceFilterMode.entries.forEach { mode ->
                            FilterChip(
                                selected = uiState.filterMode == mode,
                                onClick = { viewModel.updateFilterMode(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }

                    val items = uiState.filteredRequirements
                    if (items.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No compliance requirements match the selected filter.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        items.forEach { req ->
                            ComplianceRequirementCard(
                                item = req,
                                onClick = { onOpenRequirementDetail(req.requirementId) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateRequirementDialog(
            departments = uiState.departments,
            employees = uiState.employees,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showCreateDialog = false },
            onSubmit = { title, desc, policy, cat, deptId, userId, dueEpoch, evReq ->
                viewModel.saveRequirement(
                    editRequirementId = null,
                    title = title,
                    description = desc,
                    policyReference = policy,
                    category = cat,
                    responsibleDepartmentId = deptId,
                    responsibleUserId = userId,
                    dueDateEpochDay = dueEpoch,
                    evidenceRequirements = evReq
                ) {
                    showCreateDialog = false
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateRequirementDialog(
    departments: List<com.municipal.msmp.domain.model.ComplianceDepartmentOption>,
    employees: List<com.municipal.msmp.domain.model.ComplianceEmployeeOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, Long, Long?, Long, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var policyReference by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("STATUTORY_COMPLIANCE") }
    var selectedDeptId by remember { mutableStateOf(departments.firstOrNull()?.departmentId ?: 0L) }
    var selectedEmployeeId by remember { mutableStateOf<Long?>(employees.firstOrNull()?.userId) }
    var dueDaysText by remember { mutableStateOf("14") }
    var evidenceRequirements by remember { mutableStateOf("") }
    var deptExpanded by remember { mutableStateOf(false) }
    var empExpanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Compliance Requirement") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                localError?.let {
                    Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                }
                ComplianceInputField(value = title, onValueChange = { title = it }, label = "Requirement Title *")
                ComplianceInputField(
                    value = policyReference,
                    onValueChange = { policyReference = it },
                    label = "Policy / Legislation Reference *",
                    placeholder = "e.g. MFMA Act 56 of 2003 Sec 71"
                )
                ComplianceInputField(
                    value = category,
                    onValueChange = { category = it },
                    label = "Category *"
                )
                ComplianceInputField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Description *",
                    singleLine = false,
                    minLines = 2
                )

                ExposedDropdownMenuBox(expanded = deptExpanded, onExpandedChange = { deptExpanded = !deptExpanded }) {
                    val deptName = departments.firstOrNull { it.departmentId == selectedDeptId }?.name ?: "Select Department"
                    OutlinedTextField(
                        value = deptName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Responsible Department *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = deptExpanded, onDismissRequest = { deptExpanded = false }) {
                        departments.forEach { d ->
                            DropdownMenuItem(
                                text = { Text(d.name) },
                                onClick = {
                                    selectedDeptId = d.departmentId
                                    deptExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = empExpanded, onExpandedChange = { empExpanded = !empExpanded }) {
                    val empName = employees.firstOrNull { it.userId == selectedEmployeeId }?.let {
                        "${it.fullName} (${it.roleLabel})"
                    } ?: "Unassigned"
                    OutlinedTextField(
                        value = empName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Responsible Officer") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = empExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = empExpanded, onDismissRequest = { empExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Unassigned") },
                            onClick = {
                                selectedEmployeeId = null
                                empExpanded = false
                            }
                        )
                        employees.forEach { e ->
                            DropdownMenuItem(
                                text = { Text("${e.fullName} (${e.roleLabel})") },
                                onClick = {
                                    selectedEmployeeId = e.userId
                                    empExpanded = false
                                }
                            )
                        }
                    }
                }

                ComplianceInputField(
                    value = dueDaysText,
                    onValueChange = { dueDaysText = it },
                    label = "Due in Days from Today (negative = past due) *",
                    keyboardType = KeyboardType.Number
                )
                ComplianceInputField(
                    value = evidenceRequirements,
                    onValueChange = { evidenceRequirements = it },
                    label = "Required Documentary Evidence *",
                    singleLine = false,
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val offset = dueDaysText.trim().toLongOrNull()
                    if (offset == null || selectedDeptId <= 0L) {
                        localError = "Enter a valid day offset and select a responsible department."
                        return@TextButton
                    }
                    onSubmit(
                        title,
                        description,
                        policyReference,
                        category,
                        selectedDeptId,
                        selectedEmployeeId,
                        LocalDate.now().toEpochDay() + offset,
                        evidenceRequirements
                    )
                }
            ) {
                Text(if (isSubmitting) "Saving..." else "Register")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
