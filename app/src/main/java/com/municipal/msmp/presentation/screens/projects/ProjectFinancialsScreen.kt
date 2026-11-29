package com.municipal.msmp.presentation.screens.projects

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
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
import com.municipal.msmp.domain.model.ProjectPolicy
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun ProjectFinancialsScreen(
    viewModel: ProjectFinancialsViewModel,
    onNavigateBack: () -> Unit,
    onOpenProjectDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var targetProjectIdForSpend by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Project Financial Tracking",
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
                LocalProjectPrototypeNotice()

                uiState.actionSuccessMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Recorded",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.actionErrorMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation Error",
                        message = msg,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (!uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Finance Access Restricted",
                        message = "Project capital budgets and expenditures are restricted to authorised Finance, Project Management, Audit, and Leadership roles.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    val p = uiState.portfolio
                    val portfolioCalc = ProjectPolicy.calculateBudget(
                        approvedBudgetCents = p.totalApprovedBudgetCents,
                        allocatedBudgetCents = p.totalAllocatedBudgetCents,
                        recordedExpendituresCents = listOf(p.totalRecordedExpenditureCents)
                    )
                    ProjectBudgetBreakdownCard(
                        budget = portfolioCalc,
                        title = "Municipal Capital Projects Portfolio Totals"
                    )

                    MsmpNoticeBanner(
                        icon = Icons.Outlined.Info,
                        title = "Municipal Finance Audit Integration Active",
                        message = "${p.batch9FinanceAuditCount} capital expenditure audit trail entry/entries linked to Municipal Finance audit logs without creating duplicate citizen invoices or ledger transactions.",
                        containerColor = AccentBlueSurface,
                        contentColor = NavyPrimary
                    )

                    Text(
                        text = "Project Budget & Spend Register (${p.projects.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    p.projects.forEach { project ->
                        val b = project.budgetSummary
                        val pct = if (b.approvedBudgetCents > 0L) {
                            (b.recordedExpenditureCents.toFloat() / b.approvedBudgetCents.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        MsmpCard(modifier = Modifier.clickable { onOpenProjectDetail(project.projectId) }) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = "${project.projectReference} · ${project.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                ProjectStatusBadge(project.status)
                            }
                            Text(
                                text = "Approved: ${ProjectPolicy.formatCurrencyCents(b.approvedBudgetCents)} · Allocated: ${ProjectPolicy.formatCurrencyCents(b.allocatedBudgetCents)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "Recorded Expenditure: ${ProjectPolicy.formatCurrencyCents(b.recordedExpenditureCents)} · Remaining: ${ProjectPolicy.formatCurrencyCents(b.remainingApprovedBudgetCents)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (b.isOverExpended) ErrorRed else SuccessGreen
                            )
                            LinearProgressIndicator(
                                progress = { pct },
                                modifier = Modifier.fillMaxWidth(),
                                color = if (b.isOverExpended) ErrorRed else NavyPrimary
                            )
                            if (uiState.canManageFinancials) {
                                MsmpOutlinedButton(
                                    text = "Record Expenditure",
                                    onClick = { targetProjectIdForSpend = project.projectId }
                                )
                            }
                        }
                    }

                    Text(
                        text = "Capital Expenditure Audit Ledger (${p.allExpenditures.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (p.allExpenditures.isEmpty()) {
                        MsmpCard {
                            Text("No project expenditures recorded yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    } else {
                        p.allExpenditures.forEach { exp ->
                            MsmpCard(modifier = Modifier.clickable { onOpenProjectDetail(exp.projectId) }) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        text = "${exp.expenditureReference} · ${exp.projectReference}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = ProjectPolicy.formatCurrencyCents(exp.amountCents),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen
                                    )
                                }
                                Text(
                                    text = "${exp.category.displayName} · ${exp.vendorOrPayee}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(exp.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(
                                    text = "Incurred ${formatProjectEpochDay(exp.incurredEpochDay)} · Recorded by ${exp.recordedByName}" +
                                        (exp.linkedFinanceReference?.let { " · Audit: $it" } ?: ""),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    targetProjectIdForSpend?.let { projId ->
        RecordExpenditureDialog(
            projectId = projId,
            budgets = emptyList(),
            isSubmitting = uiState.isSubmitting,
            onDismiss = { targetProjectIdForSpend = null },
            onSubmit = { input ->
                viewModel.recordExpenditure(input) {
                    targetProjectIdForSpend = null
                }
            }
        )
    }
}
