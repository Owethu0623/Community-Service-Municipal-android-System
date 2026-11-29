package com.municipal.msmp.presentation.screens.sysadmin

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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.operations.KpiMetric
import com.municipal.msmp.presentation.screens.operations.OperationalKpiGrid
import com.municipal.msmp.presentation.theme.AccentBlueSoft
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SystemAdminDashboardScreen(
    viewModel: SystemAdminDashboardViewModel,
    onOpenUserManagement: () -> Unit,
    onOpenAuditAndSecurityLogs: () -> Unit,
    onOpenSystemConfiguration: () -> Unit,
    onOpenSecurityReviewAndBackup: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenDocuments: () -> Unit,
    onSignOut: (() -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "System Administration",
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
                            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Sign Out")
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
                    .widthIn(max = 960.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = NavyPrimary
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Module 8 · Identity, Security & Platform Governance",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentBlueSoft
                        )
                        Text(
                            text = "Welcome, ${uiState.actor?.fullName ?: "System Administrator"}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Manage user lifecycle, role assignments, RBAC policies, system configuration, immutable audit trails, security events, and sanitized local backups. Technical admin duties remain strictly separated from financial and procurement approvals.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentBlueSoft
                        )
                    }
                }

                SystemAdminPrototypeBanner()

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Denied",
                        message = "System Administration controls are restricted strictly to active System Administrator accounts.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else if (uiState.isLoading || uiState.summary == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    val summary = uiState.summary!!

                    OperationalKpiGrid(
                        metrics = listOf(
                            KpiMetric(
                                label = "Registered Users",
                                count = summary.totalUsers,
                                containerColor = AccentBlueSurface,
                                contentColor = NavyPrimary
                            ),
                            KpiMetric(
                                label = "Active Users",
                                count = summary.activeUsers,
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            ),
                            KpiMetric(
                                label = "Inactive / Disabled",
                                count = summary.inactiveOrDisabledUsers,
                                containerColor = if (summary.inactiveOrDisabledUsers > 0) WarningContainer else SurfaceVariantGrey,
                                contentColor = if (summary.inactiveOrDisabledUsers > 0) WarningAmber else TextSecondary
                            ),
                            KpiMetric(
                                label = "Active Sessions",
                                count = summary.activeSessionsCount,
                                containerColor = AccentBlueSurface,
                                contentColor = NavyPrimary
                            ),
                            KpiMetric(
                                label = "Active Departments",
                                count = summary.activeDepartmentsCount,
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            ),
                            KpiMetric(
                                label = "Open Security Events",
                                count = summary.openSecurityEventsCount,
                                containerColor = if (summary.openSecurityEventsCount > 0) ErrorContainer else SuccessContainer,
                                contentColor = if (summary.openSecurityEventsCount > 0) ErrorRed else SuccessGreen
                            )
                        )
                    )

                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Administration Workspaces",
                            subtitle = "${summary.totalRolesCount} municipal roles · ${summary.totalDepartmentsCount} configured departments · ${summary.totalAuditLogsCount} immutable audit entries"
                        )
                        MsmpPrimaryButton(
                            text = "User Management, Roles & Resets (${summary.totalUsers})",
                            onClick = onOpenUserManagement
                        )
                        MsmpPrimaryButton(
                            text = "Audit Trail, Security Events & RBAC Matrix",
                            onClick = onOpenAuditAndSecurityLogs
                        )
                        MsmpOutlinedButton(
                            text = "System & Department Configuration",
                            onClick = onOpenSystemConfiguration
                        )
                        MsmpOutlinedButton(
                            text = "Security Review & Sanitized Backup Export",
                            onClick = onOpenSecurityReviewAndBackup
                        )
                    }

                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Account Lifecycle Breakdown",
                            subtitle = "Active vs suspended, locked, and deactivated accounts across this local device"
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SysAdminTagChip("Active: ${summary.activeUsers}", SuccessContainer, SuccessGreen)
                            SysAdminTagChip("Suspended: ${summary.suspendedUsers}", WarningContainer, WarningAmber)
                            SysAdminTagChip("Locked: ${summary.lockedUsers}", ErrorContainer, ErrorRed)
                            SysAdminTagChip("Deactivated: ${summary.deactivatedUsers}", SurfaceVariantGrey, TextSecondary)
                            SysAdminTagChip(
                                "High/Critical Alerts: ${summary.highOrCriticalEventsCount}",
                                if (summary.highOrCriticalEventsCount > 0) ErrorContainer else SurfaceVariantGrey,
                                if (summary.highOrCriticalEventsCount > 0) ErrorRed else TextSecondary
                            )
                        }
                    }

                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Role Distribution (${summary.totalRolesCount} Roles)",
                            subtitle = "Registered users assigned to each municipal role"
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            summary.roleCounts.forEach { roleCount ->
                                SysAdminTagChip(
                                    label = "${roleCount.role.displayName}: ${roleCount.userCount}",
                                    backgroundColor = if (roleCount.userCount > 0) AccentBlueSurface else SurfaceVariantGrey,
                                    textColor = if (roleCount.userCount > 0) NavyPrimary else TextSecondary
                                )
                            }
                        }
                    }

                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Recent Security Events",
                            subtitle = "Latest security alerts, lockouts, access denials, and account lifecycle actions"
                        )
                        if (summary.recentSecurityEvents.isEmpty()) {
                            Text(
                                text = "No security events recorded yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            summary.recentSecurityEvents.forEachIndexed { index, event ->
                                if (index > 0) HorizontalDivider()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = event.eventLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            SysAdminSeverityBadge(event.severity)
                                            SysAdminResolutionBadge(event.resolutionStatus)
                                        }
                                    }
                                    Text(
                                        text = event.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        SysAdminTagChip("${event.moduleCode} · ${event.recordReference}")
                                        SysAdminTagChip("Actor: ${event.actorIdentifier}")
                                        SysAdminTagChip(formatSysAdminTimestamp(event.createdAtEpochMillis))
                                        if (event.isDemonstrationData) {
                                            SysAdminTagChip("Demo Record", WarningContainer, WarningAmber)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Recent Immutable Audit Activity",
                            subtitle = "Append-only ledger across authentication, finance, bookings, procurement, compliance, and administration"
                        )
                        if (summary.recentAuditLogs.isEmpty()) {
                            Text(
                                text = "No audit log entries recorded yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            summary.recentAuditLogs.forEachIndexed { index, log ->
                                if (index > 0) HorizontalDivider()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = log.actionLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        SysAdminTagChip("Immutable", AccentBlueSurface, NavyPrimary)
                                    }
                                    Text(
                                        text = log.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        SysAdminTagChip("${log.moduleCode} · ${log.recordReference}")
                                        SysAdminTagChip("${log.actorName} (${log.actorRoleCode})")
                                        SysAdminTagChip(formatSysAdminTimestamp(log.createdAtEpochMillis))
                                        if (log.isDemonstrationData) {
                                            SysAdminTagChip("Demo", WarningContainer, WarningAmber)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
