package com.municipal.msmp.presentation.screens.organisation

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.operations.KpiMetric
import com.municipal.msmp.presentation.screens.operations.OperationalKpiGrid
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.SurfaceVariantGrey
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrganisationHierarchyScreen(
    viewModel: OrganisationHierarchyViewModel,
    onNavigateBack: () -> Unit,
    onEmployeeSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Organisation & Reporting",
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
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OrganisationPrototypeNotice()

                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Error Loading Hierarchy",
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
                        message = "Organisational structure views are restricted to active municipal staff accounts.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    val s = uiState.overview
                    OperationalKpiGrid(
                        metrics = listOf(
                            KpiMetric("Active Departments", s.activeDepartments, SuccessContainer, SuccessGreen),
                            KpiMetric("Total Departments", s.totalDepartments, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Active Staff", s.activeEmployees, SuccessContainer, SuccessGreen),
                            KpiMetric("Total Employees", s.totalEmployees, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Linked Accounts", s.linkedAccountsCount, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Transfers Logged", s.transfersRecordedCount, AccentBlueSurface, NavyPrimary)
                        )
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !uiState.showTransfersFeed,
                            onClick = { viewModel.setShowTransfersFeed(false) },
                            label = { Text("Department Hierarchy") }
                        )
                        if (uiState.canViewHrTransfers) {
                            FilterChip(
                                selected = uiState.showTransfersFeed,
                                onClick = { viewModel.setShowTransfersFeed(true) },
                                label = { Text("Transfers & Promotions (${uiState.transfers.size})") }
                            )
                        }
                    }

                    if (!uiState.showTransfersFeed) {
                        MsmpTextField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::updateSearchQuery,
                            label = "Filter units, managers, or staff...",
                            leadingIcon = Icons.Outlined.Search
                        )

                        uiState.filteredNodes.forEach { node ->
                            MsmpCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AccountTree,
                                            contentDescription = null,
                                            tint = NavyPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = node.department.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                    }
                                    DepartmentStatusBadge(isActive = node.department.isActive)
                                }

                                node.department.parentDepartmentName?.let { parentName ->
                                    Text(
                                        text = "Parent Unit: $parentName",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }

                                val manager = node.manager
                                if (manager != null) {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onEmployeeSelected(manager.employeeProfileId) },
                                        shape = MaterialTheme.shapes.medium,
                                        color = AccentBlueSurface
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "Department Manager / Head",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = NavyPrimary
                                            )
                                            Text(
                                                text = "${manager.fullName} · ${manager.jobTitle} (${manager.employeeNumber})",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = NavyPrimary
                                            )
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "Department Manager / Head: Not assigned",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }

                                if (node.childDepartments.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        node.childDepartments.forEach { child ->
                                            OrgTagChip(
                                                label = "Sub-unit: ${child.name}",
                                                containerColor = SurfaceVariantGrey,
                                                contentColor = TextSecondary
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "Team Members (${node.members.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NavyPrimary
                                )
                                if (node.members.isEmpty()) {
                                    Text(
                                        text = "No employees currently assigned to this department.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                } else {
                                    node.members.forEach { member ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onEmployeeSelected(member.employeeProfileId) },
                                            shape = MaterialTheme.shapes.small,
                                            color = SurfaceVariantGrey
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${member.fullName} (${member.employeeNumber})",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                    EmploymentStatusBadge(status = member.employmentStatus)
                                                }
                                                Text(
                                                    text = buildString {
                                                        append(member.jobTitle)
                                                        member.supervisorName?.let { append(" · Reports to $it") }
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }

                                if (node.reportingLinks.isNotEmpty()) {
                                    HorizontalDivider()
                                    Text(
                                        text = "Active Reporting Lines (${node.reportingLinks.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NavyPrimary
                                    )
                                    node.reportingLinks.forEach { link ->
                                        Text(
                                            text = "${link.employeeName} -> ${link.supervisorName} (${link.relationshipType.displayName})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        if (uiState.transfers.isEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "No transfers or promotions have been recorded yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        } else {
                            uiState.transfers.forEach { transfer ->
                                MsmpCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.SwapHoriz,
                                                contentDescription = null,
                                                tint = NavyPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "${transfer.transferReference} · ${transfer.actionType.displayName}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = NavyPrimary
                                            )
                                        }
                                        Text(
                                            text = formatEpochDay(transfer.effectiveDateEpochDay),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                    Text(
                                        text = "${transfer.employeeName} (${transfer.employeeNumber})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.clickable {
                                            onEmployeeSelected(transfer.employeeProfileId)
                                        }
                                    )
                                    Text(
                                        text = "${transfer.fromDepartmentName ?: "Unassigned"} (${transfer.fromJobTitle}) -> ${transfer.toDepartmentName ?: "Unassigned"} (${transfer.toJobTitle})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = "Reason: ${transfer.reason}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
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
