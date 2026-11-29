package com.municipal.msmp.presentation.screens.fleet

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FleetDashboardScreen(
    viewModel: FleetDashboardViewModel,
    onOpenVehicleRegister: () -> Unit,
    onOpenRegisterVehicle: () -> Unit,
    onOpenVehicleDetail: (Long) -> Unit,
    onOpenAssignmentsAndTrips: () -> Unit,
    onOpenFleetReports: () -> Unit,
    onOpenGisMap: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onSignOut: (() -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null,
    onOpenNotifications: () -> Unit = {},
    onOpenDocuments: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showRegisterDriverDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Fleet Management",
                onNavigateBack = onNavigateBack,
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
                    if (onSignOut != null) {
                        IconButton(onClick = onSignOut) {
                            Icon(Icons.Outlined.Logout, contentDescription = "Sign Out")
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
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpCard(containerColor = NavyPrimary, borderColor = NavyPrimary) {
                    Text(
                        text = "Welcome, ${uiState.officerName}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Module 11 Municipal Fleet & Vehicle Management · Monitor fleet availability, assignments, trip logs, servicing, repairs, fuel usage, and statutory expiries.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    )
                }

                LocalFleetPrototypeNotice()

                uiState.actionMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Fleet Action Recorded",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.actionError?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Action Blocked",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "Fleet Management is restricted to active municipal staff accounts.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    val s = uiState.summary
                    OperationalKpiGrid(
                        metrics = listOf(
                            KpiMetric("Total Vehicles", s.totalVehicles, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Available", s.availableVehicles, SuccessContainer, SuccessGreen),
                            KpiMetric("Assigned", s.assignedVehicles, AccentBlueSurface, NavyPrimary),
                            KpiMetric("In Maintenance", s.maintenanceVehicles, WarningContainer, WarningAmber),
                            KpiMetric("Overdue Service", s.overdueServicingCount, ErrorContainer, ErrorRed),
                            KpiMetric("Expiries (30d)", s.upcomingLicenceOrInspectionExpiriesCount, WarningContainer, WarningAmber)
                        )
                    )

                    if (s.overdueServicingCount > 0 || s.upcomingLicenceOrInspectionExpiriesCount > 0) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.WarningAmber,
                            title = "Compliance & Servicing Attention Required",
                            message = "${s.overdueServicingCount} vehicle(s) have overdue servicing and ${s.upcomingLicenceOrInspectionExpiriesCount} licence, insurance, roadworthy, or driver-licence expiry alert(s) fall within 30 days.",
                            containerColor = WarningContainer,
                            contentColor = WarningAmber
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpPrimaryButton(
                            text = "Vehicle Register (${s.totalVehicles})",
                            onClick = onOpenVehicleRegister,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Assignments & Trips",
                            onClick = onOpenAssignmentsAndTrips,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (uiState.canManageVehicles) {
                            MsmpOutlinedButton(
                                text = "Register Vehicle",
                                onClick = onOpenRegisterVehicle,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (uiState.canViewReports) {
                            MsmpOutlinedButton(
                                text = "Fleet Reports",
                                onClick = onOpenFleetReports,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (uiState.canManageAssignments) {
                            MsmpOutlinedButton(
                                text = "Register Driver (${uiState.drivers.size})",
                                onClick = { showRegisterDriverDialog = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        MsmpOutlinedButton(
                            text = "GIS Map Explorer",
                            onClick = onOpenGisMap,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "Overdue Servicing & Upcoming Expiries",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )

                    if (s.expiryAndServiceAlerts.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No overdue servicing or 30-day statutory/driver licence expiries recorded.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        s.expiryAndServiceAlerts.forEach { alert ->
                            MsmpCard(
                                modifier = if (alert.vehicleId != null) {
                                    Modifier.clickable { onOpenVehicleDetail(alert.vehicleId) }
                                } else {
                                    Modifier
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = alert.alertTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (alert.isOverdueOrExpired) ErrorRed else NavyPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    FleetTagChip(
                                        label = when {
                                            alert.daysRemaining < 0L -> "${-alert.daysRemaining}d overdue"
                                            alert.daysRemaining == 0L -> "Due today"
                                            else -> "In ${alert.daysRemaining}d"
                                        },
                                        backgroundColor = if (alert.isOverdueOrExpired) ErrorContainer else WarningContainer,
                                        textColor = if (alert.isOverdueOrExpired) ErrorRed else WarningAmber
                                    )
                                }
                                Text(
                                    text = alert.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Text(
                        text = "Recent Assignments (${s.activeAssignmentsCount} Active)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )

                    if (s.recentAssignments.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No vehicle assignments have been recorded yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        s.recentAssignments.forEach { asg ->
                            MsmpCard(
                                modifier = Modifier.clickable { onOpenVehicleDetail(asg.vehicleId) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${asg.fleetNumber} · ${asg.driverName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    AssignmentStatusBadge(asg.assignmentStatus)
                                }
                                Text(
                                    text = "${asg.assignmentReference} · ${asg.departmentName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted
                                )
                                Text(
                                    text = asg.purpose,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FleetTagChip(
                                        label = "Start: ${asg.startMileageKm} km",
                                        backgroundColor = AccentBlueSurface,
                                        textColor = NavyPrimary
                                    )
                                    asg.endMileageKm?.let { endKm ->
                                        FleetTagChip(
                                            label = "End: $endKm km",
                                            backgroundColor = SuccessContainer,
                                            textColor = SuccessGreen
                                        )
                                    }
                                    asg.expectedReturnEpochDay?.let { expDay ->
                                        FleetTagChip(
                                            label = "Due ${formatEpochDay(expDay)}",
                                            backgroundColor = WarningContainer,
                                            textColor = WarningAmber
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

    if (showRegisterDriverDialog) {
        RegisterDriverDialog(
            departments = uiState.departments,
            employees = uiState.employees,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showRegisterDriverDialog = false },
            onSubmit = { input ->
                viewModel.registerDriver(input) {
                    showRegisterDriverDialog = false
                }
            }
        )
    }
}
