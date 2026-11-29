package com.municipal.msmp.presentation.screens.organisation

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
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.operations.KpiMetric
import com.municipal.msmp.presentation.screens.operations.OperationalKpiGrid
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun DepartmentManagerDashboardScreen(
    viewModel: DepartmentManagerDashboardViewModel,
    onOpenDepartments: () -> Unit,
    onOpenEmployeeDirectory: () -> Unit,
    onOpenOrganisationHierarchy: () -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit,
    onOpenComplaintsAppeals: () -> Unit = {},
    onOpenPublicParticipation: () -> Unit = {},
    onOpenGisMap: () -> Unit = {},
    onOpenAssetRegister: () -> Unit = {},
    onOpenFleet: () -> Unit = {},
    onOpenInventory: () -> Unit = {},
    onOpenProjects: () -> Unit = {},
    onOpenProcurement: () -> Unit = {},
    onOpenComplianceRiskPerformance: () -> Unit = {},
    onOpenWorkforceScheduling: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenDocuments: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Department Management",
                actions = {
                    IconButton(onClick = onOpenNotifications) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Notification Centre")
                    }
                    IconButton(onClick = onOpenDocuments) {
                        Icon(Icons.Outlined.FolderOpen, contentDescription = "Document Centre")
                    }
                    IconButton(onClick = onOpenProfile) {
                        Icon(Icons.Outlined.AccountCircle, contentDescription = "Profile")
                    }
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.Outlined.Logout, contentDescription = "Sign Out")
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpCard(containerColor = NavyPrimary, borderColor = NavyPrimary) {
                    Text(
                        text = "Welcome, ${uiState.managerName}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Module 5 Employee & Department Management · Oversee municipal units, team reporting structures, skills readiness, and departmental staffing capacity.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    )
                }

                OrganisationPrototypeNotice()

                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Error Loading Workspace",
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
                        message = "Department Management Dashboard is restricted to active Department Managers, HR Officers, Administrators, and Auditors.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    val s = uiState.overview
                    OperationalKpiGrid(
                        metrics = listOf(
                            KpiMetric("Active Units", s.activeDepartments, SuccessContainer, SuccessGreen),
                            KpiMetric("Total Departments", s.totalDepartments, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Active Staff", s.activeEmployees, SuccessContainer, SuccessGreen),
                            KpiMetric("Linked Accounts", s.linkedAccountsCount, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Transfers Logged", s.transfersRecordedCount, AccentBlueSurface, NavyPrimary)
                        )
                    )

                    MsmpPrimaryButton(
                        text = "View Organisational Hierarchy & Reporting",
                        onClick = onOpenOrganisationHierarchy
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpOutlinedButton(
                            text = "Departments (${s.totalDepartments})",
                            onClick = onOpenDepartments,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Staff (${s.totalEmployees})",
                            onClick = onOpenEmployeeDirectory,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpOutlinedButton(
                            text = "Complaints & Appeals",
                            onClick = onOpenComplaintsAppeals,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Public Participation",
                            onClick = onOpenPublicParticipation,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpOutlinedButton(
                            text = "GIS Map Explorer",
                            onClick = onOpenGisMap,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Asset Register",
                            onClick = onOpenAssetRegister,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpOutlinedButton(
                            text = "Fleet (Mod 11)",
                            onClick = onOpenFleet,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Stores & Inventory",
                            onClick = onOpenInventory,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpOutlinedButton(
                            text = "Projects (Mod 12)",
                            onClick = onOpenProjects,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Procurement (Mod 14)",
                            onClick = onOpenProcurement,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpOutlinedButton(
                            text = "Compliance & Risk (Mod 15)",
                            onClick = onOpenComplianceRiskPerformance,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Workforce & Field Ops (Mod 16)",
                            onClick = onOpenWorkforceScheduling,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "Active Municipal Departments",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )

                    uiState.hierarchyNodes.forEach { node ->
                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = node.department.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "${node.department.activeEmployeeCount} active / ${node.department.employeeCount} total",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                            Text(
                                text = node.manager?.let {
                                    "Manager: ${it.fullName} (${it.employeeNumber})"
                                } ?: "Manager: Not assigned",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "Reporting lines: ${node.reportingLinks.size} · Sub-units: ${node.childDepartments.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }

                    if (uiState.recentTransfers.isNotEmpty()) {
                        Text(
                            text = "Recent Departmental Transfers & Promotions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        uiState.recentTransfers.forEach { t ->
                            MsmpCard {
                                Text(
                                    text = "${t.employeeName} (${t.employeeNumber}) · ${t.actionType.displayName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "${t.fromDepartmentName ?: "Unassigned"} -> ${t.toDepartmentName ?: "Unassigned"} · Effective ${formatEpochDay(t.effectiveDateEpochDay)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
