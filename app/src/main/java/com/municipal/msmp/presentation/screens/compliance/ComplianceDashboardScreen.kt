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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.WarningAmber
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
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComplianceDashboardScreen(
    viewModel: ComplianceDashboardViewModel,
    onOpenComplianceRegister: () -> Unit,
    onOpenRequirementDetail: (Long) -> Unit,
    onOpenRiskRegister: () -> Unit,
    onOpenRiskDetail: (Long) -> Unit,
    onOpenCorrectiveActions: () -> Unit,
    onOpenPerformanceManagement: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenComplaintsQueue: () -> Unit = {},
    onOpenProfile: () -> Unit,
    onSignOut: (() -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null,
    onOpenNotifications: () -> Unit = {},
    onOpenDocuments: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Compliance, Risk & Performance",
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
                            text = "Module 15 · Compliance, Risk & Performance Governance",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentBlueSoft
                        )
                        Text(
                            text = "Welcome, ${uiState.actor?.fullName ?: "Compliance Officer"}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Monitor statutory compliance obligations, independent evidence reviews, configurable municipal risk scoring, corrective actions, and departmental KPI performance.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentBlueSoft
                        )
                    }
                }

                CompliancePrototypeBanner()

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "Compliance, Risk & Performance records are restricted to authorised municipal employees and governance roles.",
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
                    if (s.overdueRequirementsCount > 0 || s.overdueCorrectiveActionsCount > 0 || s.overdueRiskReviewsCount > 0) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.WarningAmber,
                            title = "Overdue Governance Attention Required",
                            message = "${s.overdueRequirementsCount} overdue compliance item(s), ${s.overdueCorrectiveActionsCount} overdue corrective action(s), and ${s.overdueRiskReviewsCount} overdue risk review(s).",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    OperationalKpiGrid(
                        metrics = listOf(
                            KpiMetric("Compliance Records", s.totalRequirements, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Outstanding Reqs", s.outstandingRequirementsCount, WarningContainer, WarningAmber),
                            KpiMetric("Overdue Items", s.overdueRequirementsCount, ErrorContainer, ErrorRed),
                            KpiMetric("Open Risks", s.openRisksCount, WarningContainer, WarningAmber),
                            KpiMetric("Open Actions", s.openCorrectiveActionsCount, AccentBlueSurface, NavyPrimary),
                            KpiMetric("KPIs On Track", s.onTrackIndicatorsCount, SuccessContainer, SuccessGreen)
                        )
                    )

                    MsmpCard {
                        Text(
                            text = "Active Governance Snapshot",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Risk Scoring Model: ${uiState.activeScoringConfig.method.displayLabel} · " +
                                "Due in ≤14d: ${s.dueSoonRequirementsCount} · Pending Evidence Reviews: ${s.pendingReviewRequirementsCount} · " +
                                "Actions Awaiting Closure: ${s.awaitingActionClosureCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ComplianceTagChip("Compliant: ${s.compliantCount}", SuccessContainer, SuccessGreen)
                            ComplianceTagChip("High/Crit Risks: ${s.highOrCriticalOpenRisksCount}", ErrorContainer, ErrorRed)
                            ComplianceTagChip("Actual KPIs: ${s.actualVerifiedResultsCount}", SuccessContainer, SuccessGreen)
                            ComplianceTagChip("Estimated KPIs: ${s.estimatedResultsCount}", WarningContainer, WarningAmber)
                            ComplianceTagChip("Demo KPIs: ${s.demonstrationResultsCount}")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpPrimaryButton(
                            text = "Compliance Register",
                            onClick = onOpenComplianceRegister,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpPrimaryButton(
                            text = "Risk Register",
                            onClick = onOpenRiskRegister,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpOutlinedButton(
                            text = "Corrective Actions",
                            onClick = onOpenCorrectiveActions,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Performance & KPIs",
                            onClick = onOpenPerformanceManagement,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpOutlinedButton(
                            text = "Governance Reports",
                            onClick = onOpenReports,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Complaints & Appeals",
                            onClick = onOpenComplaintsQueue,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "Department Performance Summaries",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (s.departmentSummaries.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No departmental compliance or KPI summaries recorded yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        s.departmentSummaries.forEach { dept ->
                            MsmpCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = dept.departmentName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                    ComplianceTagChip(
                                        label = "Compliance ${dept.complianceRatePercent}%",
                                        backgroundColor = if (dept.overdueRequirements > 0) ErrorContainer else SuccessContainer,
                                        textColor = if (dept.overdueRequirements > 0) ErrorRed else SuccessGreen
                                    )
                                }
                                HorizontalDivider()
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ComplianceTagChip("Reqs: ${dept.compliantRequirements}/${dept.totalRequirements}")
                                    ComplianceTagChip("Overdue Reqs: ${dept.overdueRequirements}")
                                    ComplianceTagChip("Open Risks: ${dept.openRisksCount} (H/C: ${dept.highOrCriticalRisksCount})")
                                    ComplianceTagChip("Open Actions: ${dept.openCorrectiveActionsCount}")
                                    ComplianceTagChip("KPIs On Track: ${dept.onTrackOrExceededIndicatorsCount}/${dept.indicatorsCount}")
                                }
                            }
                        }
                    }

                    Text(
                        text = "Outstanding & Overdue Requirements",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (uiState.outstandingRequirements.isEmpty()) {
                        MsmpCard {
                            Text("No outstanding compliance requirements.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    } else {
                        uiState.outstandingRequirements.forEach { req ->
                            ComplianceRequirementCard(item = req, onClick = { onOpenRequirementDetail(req.requirementId) })
                        }
                    }

                    Text(
                        text = "Top Open Municipal Risks",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (uiState.urgentRisks.isEmpty()) {
                        MsmpCard {
                            Text("No open risks registered.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    } else {
                        uiState.urgentRisks.forEach { risk ->
                            RiskSummaryCard(risk = risk, onClick = { onOpenRiskDetail(risk.riskId) })
                        }
                    }

                    Text(
                        text = "Active Corrective Actions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (uiState.activeCorrectiveActions.isEmpty()) {
                        MsmpCard {
                            Text("No open corrective actions.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    } else {
                        uiState.activeCorrectiveActions.forEach { action ->
                            CorrectiveActionCard(action = action, onClick = onOpenCorrectiveActions)
                        }
                    }
                }
            }
        }
    }
}
