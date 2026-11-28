package com.municipal.msmp.presentation.screens.operations

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.municipal.msmp.domain.model.EmployeeEmploymentStatus
import com.municipal.msmp.domain.model.TechnicianProfileSummary
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.DividerLight
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.SurfaceVariantGrey
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TechnicianManagementScreen(
    viewModel: TechnicianManagementViewModel,
    onNavigateBack: () -> Unit,
    onOpenRequestDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var editingTech by remember { mutableStateOf<TechnicianProfileSummary?>(null) }

    editingTech?.let { tech ->
        var selectedDeptId by remember(tech.userId) { mutableStateOf(tech.departmentId) }
        var selectedStatus by remember(tech.userId) { mutableStateOf(tech.employmentStatus) }
        var isAvailable by remember(tech.userId) { mutableStateOf(tech.isFieldAvailable) }
        var selectedSkills by remember(tech.userId) {
            mutableStateOf(tech.skills.mapNotNull { it.categoryId }.toSet())
        }

        AlertDialog(
            onDismissRequest = { editingTech = null },
            title = { Text("Manage Technician · ${tech.fullName}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Department", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        uiState.departments.forEach { dept ->
                            FilterChip(
                                selected = selectedDeptId == dept.departmentId,
                                onClick = { selectedDeptId = dept.departmentId },
                                label = { Text(dept.name) }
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
                                selected = selectedStatus == st,
                                onClick = { selectedStatus = st },
                                label = { Text(st.displayName) }
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isAvailable,
                            onCheckedChange = { isAvailable = it }
                        )
                        Text("Field Dispatch Available", style = MaterialTheme.typography.bodyMedium)
                    }

                    Text("Maintenance Category Skills", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        uiState.categories.forEach { cat ->
                            val hasSkill = selectedSkills.contains(cat.categoryId)
                            FilterChip(
                                selected = hasSkill,
                                onClick = {
                                    selectedSkills = if (hasSkill) {
                                        selectedSkills - cat.categoryId
                                    } else {
                                        selectedSkills + cat.categoryId
                                    }
                                },
                                label = { Text(cat.name) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updateTechnicianOperationalProfile(
                            technicianUserId = tech.userId,
                            departmentId = selectedDeptId,
                            employmentStatus = selectedStatus,
                            isFieldAvailable = isAvailable,
                            skillCategoryIds = selectedSkills.toList()
                        )
                        editingTech = null
                    }
                ) {
                    Text("Save Profile")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTech = null }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Technician Management",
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.actionSuccessMessage != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Profile Updated",
                        message = uiState.actionSuccessMessage.orEmpty(),
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                if (uiState.actionErrorMessage != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Action Notice",
                        message = uiState.actionErrorMessage.orEmpty(),
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.pendingReassignments.isNotEmpty()) {
                    MsmpCard {
                        Text(
                            text = "Pending Reassignment Requests (${uiState.pendingReassignments.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = WarningAmber
                        )
                        uiState.pendingReassignments.forEach { req ->
                            val latestReq = req.reassignmentRequests.firstOrNull {
                                it.requestStatus.equals("PENDING", ignoreCase = true)
                            }
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = WarningContainer
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${req.requestReference} · ${req.title}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (latestReq != null) {
                                        Text(
                                            text = "Requested by ${latestReq.requestedByName} (${latestReq.reasonCategory.displayName}): ${latestReq.explanation}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    OutlinedButton(onClick = { onOpenRequestDetail(req.requestId) }) {
                                        Text("Open Ticket to Reassign")
                                    }
                                }
                            }
                        }
                    }
                }

                MsmpCard {
                    Text(
                        text = "Filter Technicians by Category Skill",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedCategoryFilterId == null,
                            onClick = { viewModel.onCategoryFilterSelected(null) },
                            label = { Text("All Technicians") }
                        )
                        uiState.categories.forEach { cat ->
                            FilterChip(
                                selected = uiState.selectedCategoryFilterId == cat.categoryId,
                                onClick = { viewModel.onCategoryFilterSelected(cat.categoryId) },
                                label = { Text(cat.name) }
                            )
                        }
                    }
                }

                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Loading municipal technicians...")
                        }
                    }
                } else {
                    val displayed = uiState.technicians.filter { tech ->
                        uiState.selectedCategoryFilterId == null ||
                            tech.matchesCategory(uiState.selectedCategoryFilterId!!)
                    }

                    if (displayed.isEmpty()) {
                        OperationalSectionEmptyNotice(
                            message = "No technician profiles found for the selected skill filter."
                        )
                    } else {
                        displayed.forEach { tech ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                color = if (tech.isEligibleForAssignment) {
                                    MaterialTheme.colorScheme.surface
                                } else {
                                    SurfaceVariantGrey
                                },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${tech.fullName} (${tech.employeeNumber})",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${tech.departmentName ?: "No Department"} · ${tech.email}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                        Surface(
                                            shape = MaterialTheme.shapes.extraSmall,
                                            color = if (tech.isEligibleForAssignment) SuccessContainer else ErrorContainer
                                        ) {
                                            Text(
                                                text = if (tech.isEligibleForAssignment) "Active" else tech.employmentStatus.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (tech.isEligibleForAssignment) SuccessGreen else ErrorRed,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = DividerLight)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Active Workload: ${tech.activeWorkloadCount} job(s)",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = NavyPrimary
                                        )
                                        OutlinedButton(onClick = { editingTech = tech }) {
                                            Text("Edit Profile & Skills")
                                        }
                                    }

                                    if (tech.skills.isNotEmpty()) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            tech.skills.forEach { skill ->
                                                Surface(
                                                    shape = MaterialTheme.shapes.extraSmall,
                                                    color = AccentBlueSurface
                                                ) {
                                                    Text(
                                                        text = skill.skillName,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = NavyPrimary,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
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
