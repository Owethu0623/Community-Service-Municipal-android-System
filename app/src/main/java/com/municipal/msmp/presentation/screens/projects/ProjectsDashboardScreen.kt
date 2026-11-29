package com.municipal.msmp.presentation.screens.projects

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
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.municipal.msmp.domain.model.MunicipalProjectSummary
import com.municipal.msmp.domain.model.ProjectPolicy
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

@Composable
fun ProjectsDashboardScreen(
    viewModel: ProjectsDashboardViewModel,
    onOpenRegister: () -> Unit,
    onOpenCreateProject: () -> Unit,
    onOpenProjectDetail: (Long) -> Unit,
    onOpenFinancials: () -> Unit,
    onOpenPublicView: () -> Unit,
    onOpenProfile: () -> Unit = {},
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
                title = "Projects & Infrastructure",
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
                        text = "Module 12 Municipal Capital Projects & Infrastructure · Plan project phases, track verified site progress, control budgets against recorded expenditure, monitor risks, and publish citizen disclosures.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    )
                }

                LocalProjectPrototypeNotice()

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "Municipal project management is restricted to authorised municipal personnel.",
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
                            KpiMetric("Total Projects", s.totalProjects, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Planned", s.plannedProjects, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Active", s.activeProjects, SuccessContainer, SuccessGreen),
                            KpiMetric("Delayed / Overdue", s.delayedProjects, ErrorContainer, ErrorRed),
                            KpiMetric("Needs Attention", s.projectsNeedingAttention, WarningContainer, WarningAmber),
                            KpiMetric("Completed", s.completedProjects, SuccessContainer, SuccessGreen)
                        )
                    )

                    if (uiState.canViewFinancials) {
                        MsmpCard {
                            Text(
                                text = "Portfolio Capital Expenditure Summary",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                            Text(
                                text = "Council-approved budget authority is separated from allocated tranches and recorded actual expenditure.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Approved Portfolio:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(
                                    ProjectPolicy.formatCurrencyCents(s.totalApprovedBudgetCents),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Allocated Tranches:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(
                                    ProjectPolicy.formatCurrencyCents(s.totalAllocatedBudgetCents),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyPrimary
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Recorded Expenditure (Actual):", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(
                                    ProjectPolicy.formatCurrencyCents(s.totalRecordedExpenditureCents),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Remaining Approved Budget:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(
                                    ProjectPolicy.formatCurrencyCents(s.totalRemainingBudgetCents),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (s.totalRemainingBudgetCents < 0L) ErrorRed else NavyPrimary
                                )
                            }
                        }
                    }

                    if (s.projectsNeedingAttention > 0) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.WarningAmber,
                            title = "${s.projectsNeedingAttention} Project(s) Need Attention",
                            message = "${s.delayedProjects} delayed/overdue project(s) and ${s.openHighCriticalRisksCount} open High/Critical risk(s) require manager monitoring.",
                            containerColor = WarningContainer,
                            contentColor = WarningAmber
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpPrimaryButton(
                            text = "Project Register (${s.totalProjects})",
                            onClick = onOpenRegister,
                            modifier = Modifier.weight(1f)
                        )
                        if (uiState.canViewFinancials) {
                            MsmpOutlinedButton(
                                text = "Financial Tracking",
                                onClick = onOpenFinancials,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (uiState.canManageRegister) {
                            MsmpOutlinedButton(
                                text = "Register New Project",
                                onClick = onOpenCreateProject,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        MsmpOutlinedButton(
                            text = "Citizen View (${s.publishedCitizenProjects})",
                            onClick = onOpenPublicView,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "Projects Needing Attention",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (uiState.attentionProjects.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No infrastructure projects currently flagged for delays, overdue milestones, or high/critical risks.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        uiState.attentionProjects.forEach { project ->
                            DashboardProjectCard(
                                project = project,
                                showFinancials = uiState.canViewFinancials,
                                onClick = { onOpenProjectDetail(project.projectId) }
                            )
                        }
                    }

                    Text(
                        text = "Recent Infrastructure Projects",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (uiState.recentProjects.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No municipal infrastructure projects registered yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        uiState.recentProjects.forEach { project ->
                            DashboardProjectCard(
                                project = project,
                                showFinancials = uiState.canViewFinancials,
                                onClick = { onOpenProjectDetail(project.projectId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DashboardProjectCard(
    project: MunicipalProjectSummary,
    showFinancials: Boolean,
    onClick: () -> Unit
) {
    MsmpCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${project.projectReference} · ${project.title}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = "${project.departmentName} · PM: ${project.projectManagerName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            ProjectStatusBadge(project.status)
        }
        Text(
            text = "${project.locationSummary} · Target ${formatProjectEpochDay(project.plannedCompletionEpochDay)}",
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted
        )
        LinearProgressIndicator(
            progress = { (project.progressPercentage / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
            color = if (project.isEffectivelyDelayed) ErrorRed else NavyPrimary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Progress: ${project.progressPercentage}% · Milestones: ${project.achievedMilestonesCount}/${project.totalMilestonesCount}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            if (showFinancials) {
                Text(
                    text = "Spent: ${ProjectPolicy.formatCurrencyCents(project.budgetSummary.recordedExpenditureCents)} / ${ProjectPolicy.formatCurrencyCents(project.budgetSummary.approvedBudgetCents)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrimary
                )
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (project.isEffectivelyDelayed) {
                ProjectTagChip("Delayed", ErrorContainer, ErrorRed)
            }
            if (project.needsAttention && project.attentionReasons.isNotEmpty()) {
                ProjectTagChip(project.attentionReasons.first(), WarningContainer, WarningAmber)
            }
            if (project.isPublishedToCitizens) {
                ProjectTagChip("Published to Citizens", SuccessContainer, SuccessGreen)
            }
        }
    }
}
