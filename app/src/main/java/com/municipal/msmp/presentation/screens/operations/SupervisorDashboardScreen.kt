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
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PauseCircleOutline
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
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun SupervisorDashboardScreen(
    viewModel: SupervisorDashboardViewModel,
    onOpenVerification: (Long) -> Unit,
    onOpenTechnicianManagement: () -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit,
    onOpenGisMap: () -> Unit = {},
    onOpenAssetRegister: () -> Unit = {},
    onOpenFleet: () -> Unit = {},
    onOpenInventory: () -> Unit = {},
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
                title = "Supervisor Operations",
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
                        text = "Welcome, ${uiState.supervisorName}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Field Oversight & Quality Assurance · Monitor crew assignments, review held jobs, and independently verify submitted maintenance completions.",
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
                            Text("Loading field supervision overview...")
                        }
                    }
                } else {
                    if (uiState.stats.pendingReassignmentRequests > 0) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.PauseCircleOutline,
                            title = "Reassignment Requests Pending",
                            message = "${uiState.stats.pendingReassignmentRequests} technician reassignment request(s) require supervisor action.",
                            containerColor = WarningContainer,
                            contentColor = WarningAmber
                        )
                    }

                    MsmpCard {
                        Text(
                            text = "Supervisory Operational KPIs",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        OperationalKpiGrid(
                            metrics = listOf(
                                KpiMetric("Awaiting Review", uiState.stats.awaitingReview, AccentBlueSurface, NavyPrimary),
                                KpiMetric("Active Assignments", uiState.stats.activeTechnicianAssignments, AccentBlueSurface, NavyPrimary),
                                KpiMetric("Work in Progress", uiState.stats.workInProgress, AccentBlueSurface, NavyPrimary),
                                KpiMetric("Jobs On Hold", uiState.stats.jobsOnHold, WarningContainer, WarningAmber),
                                KpiMetric("Awaiting Verify", uiState.stats.completionSubmissionsAwaitingVerification, WarningContainer, WarningAmber),
                                KpiMetric("Returned Rework", uiState.stats.returnedForRework, ErrorContainer, ErrorRed)
                            )
                        )
                    }

                    MsmpOutlinedButton(
                        text = "Manage Technicians & Reassignments",
                        onClick = onOpenTechnicianManagement
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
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

                    MsmpOutlinedButton(
                        text = "Workforce Scheduling & Field Operations (Mod 16)",
                        onClick = onOpenWorkforceScheduling
                    )

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Completion Submissions Awaiting Verification",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Icon(
                                imageVector = Icons.Outlined.FactCheck,
                                contentDescription = null,
                                tint = NavyPrimary
                            )
                        }
                        if (uiState.verificationQueue.isEmpty()) {
                            OperationalSectionEmptyNotice(
                                message = "No completed jobs are currently awaiting supervisor verification."
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.verificationQueue.forEach { request ->
                                    OperationalRequestCard(
                                        request = request,
                                        onClick = { onOpenVerification(request.requestId) }
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.onHoldOrReassignmentQueue.isNotEmpty()) {
                        MsmpCard {
                            Text(
                                text = "Jobs On Hold, Rework & Reassignment Attention",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = WarningAmber
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.onHoldOrReassignmentQueue.forEach { request ->
                                    OperationalRequestCard(
                                        request = request,
                                        onClick = { onOpenVerification(request.requestId) }
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.activeFieldQueue.isNotEmpty()) {
                        MsmpCard {
                            Text(
                                text = "Active Field Execution Overview",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.activeFieldQueue.forEach { request ->
                                    OperationalRequestCard(
                                        request = request,
                                        onClick = { onOpenVerification(request.requestId) }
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
