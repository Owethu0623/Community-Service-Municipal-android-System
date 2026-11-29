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
import com.municipal.msmp.domain.model.SecurityResolutionStatus
import com.municipal.msmp.domain.model.SecuritySeverity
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
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuditDashboardScreen(
    viewModel: AuditAndSecurityLogViewModel,
    onOpenAuditAndSecurityLogs: () -> Unit,
    onOpenSecurityReview: () -> Unit,
    onOpenComplianceRiskPerformance: () -> Unit,
    onOpenFinanceReports: () -> Unit = {},
    onOpenProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenDocuments: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Audit & Assurance",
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
                        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Sign Out")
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
                            text = "Independent Assurance · Audit, Security & Compliance",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentBlueSoft
                        )
                        Text(
                            text = "Welcome, ${uiState.actor?.fullName ?: "Municipal Auditor"}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Read-only oversight across immutable municipal audit trails, security alerts, RBAC permission matrices, and statutory compliance records.",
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
                        message = "Independent audit trails are restricted to active Auditor and System Administrator accounts.",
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
                    val audits = uiState.filteredAuditLogs
                    val events = uiState.filteredSecurityEvents
                    val openEvents = events.count { it.resolutionStatus == SecurityResolutionStatus.OPEN }
                    val highAlerts = events.count {
                        (it.severity == SecuritySeverity.HIGH || it.severity == SecuritySeverity.CRITICAL) &&
                            it.resolutionStatus != SecurityResolutionStatus.RESOLVED
                    }

                    OperationalKpiGrid(
                        metrics = listOf(
                            KpiMetric(
                                label = "Audit Records",
                                count = audits.size,
                                containerColor = AccentBlueSurface,
                                contentColor = NavyPrimary
                            ),
                            KpiMetric(
                                label = "Open Security Events",
                                count = openEvents,
                                containerColor = if (openEvents > 0) WarningContainer else SuccessContainer,
                                contentColor = if (openEvents > 0) WarningAmber else SuccessGreen
                            ),
                            KpiMetric(
                                label = "High / Critical Alerts",
                                count = highAlerts,
                                containerColor = if (highAlerts > 0) ErrorContainer else SuccessContainer,
                                contentColor = if (highAlerts > 0) ErrorRed else SuccessGreen
                            )
                        )
                    )

                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Assurance Workspaces",
                            subtitle = "Inspect immutable audit evidence without operational mutation authority"
                        )
                        MsmpPrimaryButton(
                            text = "Inspect Audit Trail, Security Events & RBAC (${audits.size})",
                            onClick = onOpenAuditAndSecurityLogs
                        )
                        MsmpOutlinedButton(
                            text = "Security Control Posture Review",
                            onClick = onOpenSecurityReview
                        )
                        MsmpOutlinedButton(
                            text = "Compliance, Risk & Performance Assurance",
                            onClick = onOpenComplianceRiskPerformance
                        )
                        MsmpOutlinedButton(
                            text = "Finance Revenue & Outstanding Reports (Read-Only)",
                            onClick = onOpenFinanceReports
                        )
                    }

                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Latest Audit Entries",
                            subtitle = "Most recent 5 immutable records"
                        )
                        if (audits.isEmpty()) {
                            Text("No audit entries found.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            audits.take(5).forEachIndexed { idx, log ->
                                if (idx > 0) HorizontalDivider()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = log.actionLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        SysAdminTagChip("Immutable", AccentBlueSurface, NavyPrimary)
                                    }
                                    Text(log.summary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        SysAdminTagChip("${log.moduleCode} · ${log.recordReference}")
                                        SysAdminTagChip(formatSysAdminTimestamp(log.createdAtEpochMillis))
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
