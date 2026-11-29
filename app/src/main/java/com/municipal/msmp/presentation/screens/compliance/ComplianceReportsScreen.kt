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
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import com.municipal.msmp.presentation.components.MsmpTopBar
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
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComplianceReportsScreen(
    viewModel: ComplianceReportsViewModel,
    onOpenRequirementDetail: (Long) -> Unit,
    onOpenRiskDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Governance & Performance Reports",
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CompliancePrototypeBanner()

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (!uiState.hasAccess || uiState.bundle == null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "You do not have permission to view governance reports.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    val b = uiState.bundle!!

                    Text(
                        text = "Generated ${formatComplianceEpochMillis(b.generatedAtEpochMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )

                    // 1. Compliance Summary
                    MsmpCard {
                        Text(
                            text = "1. Statutory & Policy Compliance Summary",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ComplianceTagChip("Total: ${b.totalRequirements}", AccentBlueSurface, NavyPrimary)
                            ComplianceTagChip("Compliant: ${b.compliantRequirements}", SuccessContainer, SuccessGreen)
                            ComplianceTagChip("Pending Review: ${b.pendingReviewRequirements}", WarningContainer, WarningAmber)
                            ComplianceTagChip("Non-Compliant: ${b.nonCompliantRequirements}", ErrorContainer, ErrorRed)
                            ComplianceTagChip("Open: ${b.openRequirements}")
                            ComplianceTagChip("Exempt: ${b.exemptRequirements}")
                        }
                    }

                    // 2. Overdue Requirements & Upcoming Deadlines
                    MsmpCard {
                        Text(
                            text = "2. Overdue Requirements (${b.overdueRequirements.size}) & Upcoming Deadlines (${b.upcomingDeadlines.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        if (b.overdueRequirements.isEmpty()) {
                            Text("No overdue compliance requirements.", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                        } else {
                            b.overdueRequirements.forEach { req ->
                                Text(
                                    text = "• OVERDUE ${req.requirementCode}: ${req.title} (${req.responsibleDepartmentName}) · Due ${LocalDate.ofEpochDay(req.dueDateEpochDay)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ErrorRed
                                )
                            }
                        }
                        if (b.upcomingDeadlines.isNotEmpty()) {
                            HorizontalDivider()
                            b.upcomingDeadlines.forEach { req ->
                                Text(
                                    text = "• DUE SOON ${req.requirementCode}: ${req.title} · Due ${LocalDate.ofEpochDay(req.dueDateEpochDay)} [${req.status.displayLabel}]",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                    b.overdueRequirements.forEach { req ->
                        ComplianceRequirementCard(item = req, onClick = { onOpenRequirementDetail(req.requirementId) })
                    }

                    // 3. Risk Summary Report
                    MsmpCard {
                        Text(
                            text = "3. Municipal Risk Summary (${b.activeScoringConfig.method.displayLabel})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ComplianceTagChip("Critical: ${b.criticalRisksCount}", ErrorContainer, ErrorRed)
                            ComplianceTagChip("High: ${b.highRisksCount}", WarningContainer, WarningAmber)
                            ComplianceTagChip("Medium: ${b.mediumRisksCount}", AccentBlueSurface, NavyPrimary)
                            ComplianceTagChip("Low: ${b.lowRisksCount}", SuccessContainer, SuccessGreen)
                            ComplianceTagChip("Overdue Reviews: ${b.overdueRiskReviews.size}", ErrorContainer, ErrorRed)
                        }
                    }
                    b.openRisks.forEach { risk ->
                        RiskSummaryCard(risk = risk, onClick = { onOpenRiskDetail(risk.riskId) })
                    }

                    // 4. Corrective Action Report
                    MsmpCard {
                        Text(
                            text = "4. Corrective Action Status Report",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ComplianceTagChip("Open / Active: ${b.openCorrectiveActions.size}", AccentBlueSurface, NavyPrimary)
                            ComplianceTagChip("Overdue: ${b.overdueCorrectiveActions.size}", ErrorContainer, ErrorRed)
                            ComplianceTagChip("Verified Closed: ${b.closedCorrectiveActions.size}", SuccessContainer, SuccessGreen)
                        }
                        b.overdueCorrectiveActions.forEach { action ->
                            Text(
                                text = "• OVERDUE ${action.actionCode}: ${action.title} (${action.responsibleDepartmentName}) · ${action.progressPercentage}% · Due ${LocalDate.ofEpochDay(action.dueDateEpochDay)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed
                            )
                        }
                    }

                    // 5. Department Performance Report
                    MsmpCard {
                        Text(
                            text = "5. Department Performance & Data Classification Report",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ComplianceTagChip("Actual (Verified): ${b.actualVerifiedCount}", SuccessContainer, SuccessGreen)
                            ComplianceTagChip("Estimated: ${b.estimatedCount}", WarningContainer, WarningAmber)
                            ComplianceTagChip("Demonstration: ${b.demonstrationCount}")
                        }
                        if (b.departmentPerformanceReports.isEmpty()) {
                            Text("No department performance data available.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            b.departmentPerformanceReports.forEach { dept ->
                                HorizontalDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(dept.departmentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = NavyPrimary)
                                    Text("Compliance ${dept.complianceRatePercent}%", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                                }
                                Text(
                                    text = "Reqs ${dept.compliantRequirements}/${dept.totalRequirements} (Overdue ${dept.overdueRequirements}) · Open Risks ${dept.openRisksCount} (H/C ${dept.highOrCriticalRisksCount}) · Open Actions ${dept.openCorrectiveActionsCount} · KPIs On Track ${dept.onTrackOrExceededIndicatorsCount}/${dept.indicatorsCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
