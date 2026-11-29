package com.municipal.msmp.presentation.screens.operations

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
import androidx.compose.material.icons.outlined.AssignmentInd
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.WarningAmber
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
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun AdminMaintenanceDashboardScreen(
    viewModel: AdminMaintenanceDashboardViewModel,
    onOpenRequestManagement: () -> Unit,
    onOpenTechnicianManagement: () -> Unit,
    onOpenRequestDetail: (Long) -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit,
    onOpenFacilityManagement: () -> Unit = {},
    onOpenDepartmentDirectory: () -> Unit = {},
    onOpenEmployeeDirectory: () -> Unit = {},
    onOpenOrganisationHierarchy: () -> Unit = {},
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
                title = "Maintenance Administration",
                actions = {
                    IconButton(onClick = onOpenNotifications) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notification Centre"
                        )
                    }
                    IconButton(onClick = onOpenDocuments) {
                        Icon(
                            imageVector = Icons.Outlined.FolderOpen,
                            contentDescription = "Document Centre"
                        )
                    }
                    IconButton(onClick = onOpenProfile) {
                        Icon(
                            imageVector = Icons.Outlined.AccountCircle,
                            contentDescription = "Profile"
                        )
                    }
                    IconButton(onClick = onSignOut) {
                        Icon(
                            imageVector = Icons.Outlined.Logout,
                            contentDescription = "Sign Out"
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpCard(containerColor = NavyPrimary, borderColor = NavyPrimary) {
                    Text(
                        text = "Welcome, ${uiState.adminName}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Module 2 Operational Control · Review citizen maintenance submissions, assign priorities, route departments, and dispatch qualified field technicians.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    )
                }

                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Loading municipal maintenance metrics...")
                        }
                    }
                } else {
                    if (uiState.stats.overdue > 0) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.WarningAmber,
                            title = "SLA Overdue Attention",
                            message = "${uiState.stats.overdue} active maintenance request(s) have passed their configured SLA target deadline.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    if (uiState.pendingReassignmentsCount > 0) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.AssignmentInd,
                            title = "Pending Technician Reassignment Requests",
                            message = "${uiState.pendingReassignmentsCount} technician reassignment request(s) await review.",
                            containerColor = WarningContainer,
                            contentColor = WarningAmber
                        )
                    }

                    MsmpCard {
                        Text(
                            text = "Municipal Maintenance Overview",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        OperationalKpiGrid(
                            metrics = listOf(
                                KpiMetric("Total Requests", uiState.stats.totalRequests),
                                KpiMetric("Newly Submitted", uiState.stats.newlySubmitted, AccentBlueSurface, NavyPrimary),
                                KpiMetric("Awaiting Review", uiState.stats.awaitingReview, WarningContainer, WarningAmber),
                                KpiMetric("Approved", uiState.stats.approved, AccentBlueSurface, NavyPrimary),
                                KpiMetric("Assigned", uiState.stats.assigned, AccentBlueSurface, NavyPrimary),
                                KpiMetric("In Progress", uiState.stats.inProgress, AccentBlueSurface, NavyPrimary),
                                KpiMetric("On Hold", uiState.stats.onHold, WarningContainer, WarningAmber),
                                KpiMetric("Awaiting Verify", uiState.stats.awaitingVerification, AccentBlueSurface, NavyPrimary),
                                KpiMetric("Completed", uiState.stats.completed, SuccessContainer, SuccessGreen),
                                KpiMetric("Overdue (SLA)", uiState.stats.overdue, ErrorContainer, ErrorRed)
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MsmpPrimaryButton(
                            text = "Manage Requests",
                            onClick = onOpenRequestManagement,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Technicians (${uiState.activeTechnicianCount})",
                            onClick = onOpenTechnicianManagement,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    MsmpOutlinedButton(
                        text = "Manage Municipal Facilities (Module 3)",
                        onClick = onOpenFacilityManagement
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MsmpOutlinedButton(
                            text = "Departments (Mod 5)",
                            onClick = onOpenDepartmentDirectory,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Employees (Mod 5)",
                            onClick = onOpenEmployeeDirectory,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    MsmpOutlinedButton(
                        text = "Organisational Hierarchy & Reporting",
                        onClick = onOpenOrganisationHierarchy
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MsmpOutlinedButton(
                            text = "Complaints & Appeals (Mod 9)",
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MsmpOutlinedButton(
                            text = "GIS Map Explorer (Mod 10)",
                            onClick = onOpenGisMap,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Asset Register (Mod 10)",
                            onClick = onOpenAssetRegister,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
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

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Intake & Triage Queue",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Icon(
                                imageVector = Icons.Outlined.ListAlt,
                                contentDescription = null,
                                tint = NavyPrimary
                            )
                        }
                        if (uiState.intakeQueue.isEmpty()) {
                            OperationalSectionEmptyNotice(
                                message = "No maintenance requests currently awaiting administrative review or dispatch."
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.intakeQueue.forEach { request ->
                                    OperationalRequestCard(
                                        request = request,
                                        onClick = { onOpenRequestDetail(request.requestId) }
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.urgentOrOverdueRequests.isNotEmpty()) {
                        MsmpCard {
                            Text(
                                text = "Urgent & SLA-Flagged Requests",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ErrorRed
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.urgentOrOverdueRequests.forEach { request ->
                                    OperationalRequestCard(
                                        request = request,
                                        onClick = { onOpenRequestDetail(request.requestId) }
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
}
