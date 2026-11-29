package com.municipal.msmp.presentation.screens.operations

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.SurfaceVariantGrey
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun TechnicianDashboardScreen(
    viewModel: TechnicianDashboardViewModel,
    onOpenAssignedJobs: () -> Unit,
    onOpenJobDetail: (Long) -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit,
    onOpenGisMap: () -> Unit = {},
    onOpenAssetRegister: () -> Unit = {},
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
                title = "Technician Field Portal",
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
                        text = "Welcome, ${uiState.technicianName}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Field Execution Workspace · Acknowledge work orders, record progress updates, capture before-and-after evidence, and submit completion checklists.",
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
                            Text("Loading your assigned field jobs...")
                        }
                    }
                } else {
                    MsmpCard {
                        Text(
                            text = "My Field Workload Summary",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        OperationalKpiGrid(
                            metrics = listOf(
                                KpiMetric("Total Assigned", uiState.stats.totalAssigned),
                                KpiMetric("New Assignments", uiState.stats.newAssignments, AccentBlueSurface, NavyPrimary),
                                KpiMetric("Awaiting Ack.", uiState.stats.awaitingAcknowledgement, WarningContainer, WarningAmber),
                                KpiMetric("In Progress", uiState.stats.inProgress, AccentBlueSurface, NavyPrimary),
                                KpiMetric("On Hold", uiState.stats.onHold, WarningContainer, WarningAmber),
                                KpiMetric("Ready to Submit", uiState.stats.awaitingCompletionSubmission, AccentBlueSurface, NavyPrimary),
                                KpiMetric("Completed / Sent", uiState.stats.recentlyCompleted, SuccessContainer, SuccessGreen)
                            )
                        )
                    }

                    MsmpPrimaryButton(
                        text = "Open My Assigned Jobs (${uiState.stats.totalAssigned})",
                        onClick = onOpenAssignedJobs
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
                            text = "Stores & Stock",
                            onClick = onOpenInventory,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Shifts & Field Ops",
                            onClick = onOpenWorkforceScheduling,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (uiState.notifications.isNotEmpty()) {
                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.NotificationsActive,
                                        contentDescription = null,
                                        tint = NavyPrimary
                                    )
                                    Text(
                                        text = "Field Alerts (${uiState.unreadNotificationsCount} unread)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                }
                                if (uiState.unreadNotificationsCount > 0) {
                                    TextButton(onClick = viewModel::markAllNotificationsRead) {
                                        Text("Mark all read")
                                    }
                                }
                            }
                            uiState.notifications.take(5).forEach { notif ->
                                val isRework = notif.notificationType == "REWORK_RETURNED"
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.markNotificationRead(notif.notificationId)
                                            notif.maintenanceRequestId?.let { onOpenJobDetail(it) }
                                        },
                                    shape = MaterialTheme.shapes.medium,
                                    color = when {
                                        isRework && !notif.isRead -> ErrorContainer
                                        !notif.isRead -> AccentBlueSurface
                                        else -> SurfaceVariantGrey
                                    }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = notif.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isRework) ErrorRed else NavyPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = notif.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "Active Assigned Jobs",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (uiState.assignedJobsPreview.isEmpty()) {
                            OperationalSectionEmptyNotice(
                                message = "No active maintenance jobs are currently assigned to your account."
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.assignedJobsPreview.forEach { job ->
                                    OperationalRequestCard(
                                        request = job,
                                        onClick = { onOpenJobDetail(job.requestId) }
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
