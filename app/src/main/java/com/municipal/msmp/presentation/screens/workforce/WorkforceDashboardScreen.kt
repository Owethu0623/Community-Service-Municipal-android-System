package com.municipal.msmp.presentation.screens.workforce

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
import com.municipal.msmp.domain.model.IntegratedMaintenanceJobItem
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
fun WorkforceDashboardScreen(
    viewModel: WorkforceDashboardViewModel,
    onOpenShifts: () -> Unit,
    onOpenAttendanceAndLeave: () -> Unit,
    onOpenFieldTasks: () -> Unit,
    onOpenFieldTaskDetail: (Long) -> Unit,
    onOpenIntegratedMaintenanceJob: (IntegratedMaintenanceJobItem) -> Unit,
    onOpenProfile: () -> Unit,
    onNavigateBack: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenDocuments: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Workforce & Field Operations",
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
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Workforce Scheduling & Field Operations",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Module 16 · Manage shifts without overlaps, monitor local prototype attendance, dispatch field crews, review completions, and view live Batch 5 maintenance jobs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                        )
                    }
                }

                WorkforcePrototypeBanner()

                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (!uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Employee Access Required",
                        message = "Workforce scheduling and field operations are restricted to municipal employees, supervisors, and managers.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    val s = uiState.summary
                    val totalUnassigned = s.unassignedFieldTasksCount + s.unassignedMaintenanceJobsCount
                    val totalActive = s.activeFieldTasksCount + s.activeMaintenanceJobsCount

                    if (s.overdueActivitiesCount > 0 || s.awaitingSupervisionCount > 0) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.WarningAmber,
                            title = "Field Supervision Attention Required",
                            message = "${s.overdueActivitiesCount} overdue activity/SLA item(s) and ${s.awaitingSupervisionCount} completion submission(s) awaiting supervisory verification.",
                            containerColor = WarningContainer,
                            contentColor = WarningAmber
                        )
                    }

                    MsmpCard {
                        Text(
                            text = "Live Operational KPIs (Includes Batch 5 Maintenance)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        OperationalKpiGrid(
                            metrics = listOf(
                                KpiMetric("On Duty Today", s.employeesOnDutyCount, SuccessContainer, SuccessGreen),
                                KpiMetric("Shifts Today", s.scheduledShiftsTodayCount, AccentBlueSurface, NavyPrimary),
                                KpiMetric("Unassigned Work", totalUnassigned, WarningContainer, WarningAmber),
                                KpiMetric("Active Field Work", totalActive, AccentBlueSurface, NavyPrimary),
                                KpiMetric("Overdue Items", s.overdueActivitiesCount, ErrorContainer, ErrorRed),
                                KpiMetric("Awaiting Review", s.awaitingSupervisionCount, WarningContainer, WarningAmber),
                                KpiMetric("Completed", s.completedActivitiesCount, SuccessContainer, SuccessGreen),
                                KpiMetric("Pending Absences", s.pendingAbsenceApprovalsCount, AccentBlueSurface, NavyPrimary)
                            )
                        )
                    }

                    MsmpCard {
                        Text(
                            text = "Workforce Operations Shortcuts",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        MsmpPrimaryButton(
                            text = "Field Tasks & Integrated Batch 5 Jobs (${s.activeFieldTasksCount + s.unassignedFieldTasksCount})",
                            onClick = onOpenFieldTasks,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MsmpOutlinedButton(
                                text = "Shifts & Roster (${s.activeShiftsCount})",
                                onClick = onOpenShifts,
                                modifier = Modifier.weight(1f)
                            )
                            MsmpOutlinedButton(
                                text = "Attendance & Leave",
                                onClick = onOpenAttendanceAndLeave,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "Employees Currently On Duty (${s.onDutyEmployees.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (s.onDutyEmployees.isEmpty()) {
                            Text(
                                text = "No employees have clocked in or started an active duty shift today.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                s.onDutyEmployees.forEach { emp ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = emp.employeeName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${emp.departmentName} · ${emp.sourceLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                        WorkforceTagChip("On Duty", SuccessContainer, SuccessGreen)
                                    }
                                    HorizontalDivider()
                                }
                            }
                        }
                    }

                    if (s.awaitingVerificationTasks.isNotEmpty()) {
                        Text(
                            text = "Completion Reports Awaiting Supervision (${s.awaitingVerificationTasks.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        s.awaitingVerificationTasks.forEach { task ->
                            FieldTaskCard(
                                task = task,
                                onClick = { onOpenFieldTaskDetail(task.taskId) }
                            )
                        }
                    }

                    if (s.unassignedWork.isNotEmpty() || s.overdueTasks.isNotEmpty()) {
                        val attentionTasks = (s.overdueTasks + s.unassignedWork)
                            .distinctBy { it.taskId }
                            .take(5)
                        Text(
                            text = "Unassigned & Overdue Field Tasks (${attentionTasks.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        attentionTasks.forEach { task ->
                            FieldTaskCard(
                                task = task,
                                onClick = { onOpenFieldTaskDetail(task.taskId) }
                            )
                        }
                    }

                    Text(
                        text = "Upcoming Shifts (${s.upcomingShifts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (s.upcomingShifts.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No upcoming shifts scheduled. Open Shifts & Roster to create one.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    } else {
                        s.upcomingShifts.take(3).forEach { shift ->
                            WorkShiftCard(
                                shift = shift,
                                actorUserId = uiState.actor?.userId ?: -1L,
                                canManageShifts = false
                            )
                        }
                    }

                    Text(
                        text = "Integrated Batch 5 Maintenance Work Orders (${s.integratedMaintenanceJobs.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (s.integratedMaintenanceJobs.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No maintenance requests currently queued in Batch 5.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    } else {
                        s.integratedMaintenanceJobs.take(4).forEach { job ->
                            IntegratedMaintenanceJobCard(
                                job = job,
                                onClick = { onOpenIntegratedMaintenanceJob(job) }
                            )
                        }
                    }
                }
            }
        }
    }
}
