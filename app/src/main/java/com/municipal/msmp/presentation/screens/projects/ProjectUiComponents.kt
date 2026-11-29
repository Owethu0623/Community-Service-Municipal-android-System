package com.municipal.msmp.presentation.screens.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.AddProjectActivityInput
import com.municipal.msmp.domain.model.AddProjectAssignmentInput
import com.municipal.msmp.domain.model.AddProjectMilestoneInput
import com.municipal.msmp.domain.model.AddProjectPhaseInput
import com.municipal.msmp.domain.model.ProjectActivityRecord
import com.municipal.msmp.domain.model.ProjectActivityStatus
import com.municipal.msmp.domain.model.ProjectAttachmentCategory
import com.municipal.msmp.domain.model.ProjectAttachmentRecord
import com.municipal.msmp.domain.model.ProjectBudgetCalculation
import com.municipal.msmp.domain.model.ProjectBudgetRecord
import com.municipal.msmp.domain.model.ProjectExpenditureCategory
import com.municipal.msmp.domain.model.ProjectMilestoneStatus
import com.municipal.msmp.domain.model.ProjectPhaseRecord
import com.municipal.msmp.domain.model.ProjectPhaseStatus
import com.municipal.msmp.domain.model.ProjectPolicy
import com.municipal.msmp.domain.model.ProjectRiskLikelihood
import com.municipal.msmp.domain.model.ProjectRiskSeverity
import com.municipal.msmp.domain.model.ProjectRiskStatus
import com.municipal.msmp.domain.model.ProjectStatus
import com.municipal.msmp.domain.model.ProjectTeamRole
import com.municipal.msmp.domain.model.ProjectUserOption
import com.municipal.msmp.domain.model.RecordProjectExpenditureInput
import com.municipal.msmp.domain.model.RecordProjectProgressInput
import com.municipal.msmp.domain.model.SaveProjectBudgetInput
import com.municipal.msmp.domain.model.SaveProjectRiskInput
import com.municipal.msmp.domain.model.StagedProjectAttachmentInput
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.SurfaceVariantGrey
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer
import java.text.DateFormat
import java.time.LocalDate
import java.util.Date

@Composable
fun ProjectInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        maxLines = if (singleLine) 1 else 5,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun ProjectTagChip(
    label: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = backgroundColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ProjectStatusBadge(status: ProjectStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        ProjectStatus.PLANNED -> AccentBlueSurface to NavyPrimary
        ProjectStatus.ACTIVE -> SuccessContainer to SuccessGreen
        ProjectStatus.DELAYED -> ErrorContainer to ErrorRed
        ProjectStatus.ON_HOLD -> WarningContainer to WarningAmber
        ProjectStatus.COMPLETED -> SuccessContainer to SuccessGreen
        ProjectStatus.CANCELLED -> SurfaceVariantGrey to TextSecondary
    }
    ProjectTagChip(label = status.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun ProjectPhaseStatusBadge(status: ProjectPhaseStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        ProjectPhaseStatus.PLANNED -> AccentBlueSurface to NavyPrimary
        ProjectPhaseStatus.IN_PROGRESS -> AccentBlueSurface to NavyPrimary
        ProjectPhaseStatus.DELAYED -> ErrorContainer to ErrorRed
        ProjectPhaseStatus.COMPLETED -> SuccessContainer to SuccessGreen
    }
    ProjectTagChip(label = status.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun ProjectActivityStatusBadge(status: ProjectActivityStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        ProjectActivityStatus.PLANNED -> SurfaceVariantGrey to TextSecondary
        ProjectActivityStatus.IN_PROGRESS -> AccentBlueSurface to NavyPrimary
        ProjectActivityStatus.BLOCKED -> ErrorContainer to ErrorRed
        ProjectActivityStatus.COMPLETED -> SuccessContainer to SuccessGreen
    }
    ProjectTagChip(label = status.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun ProjectMilestoneStatusBadge(
    status: ProjectMilestoneStatus,
    isOverdue: Boolean = false,
    modifier: Modifier = Modifier
) {
    val (bg, fg, label) = when {
        status == ProjectMilestoneStatus.ACHIEVED -> Triple(SuccessContainer, SuccessGreen, status.displayName)
        status == ProjectMilestoneStatus.MISSED || isOverdue -> Triple(ErrorContainer, ErrorRed, "Overdue / Missed")
        status == ProjectMilestoneStatus.IN_PROGRESS -> Triple(AccentBlueSurface, NavyPrimary, status.displayName)
        else -> Triple(SurfaceVariantGrey, TextSecondary, status.displayName)
    }
    ProjectTagChip(label = label, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun ProjectRiskSeverityBadge(severity: ProjectRiskSeverity, modifier: Modifier = Modifier) {
    val (bg, fg) = when (severity) {
        ProjectRiskSeverity.LOW -> SuccessContainer to SuccessGreen
        ProjectRiskSeverity.MEDIUM -> WarningContainer to WarningAmber
        ProjectRiskSeverity.HIGH -> ErrorContainer to ErrorRed
        ProjectRiskSeverity.CRITICAL -> ErrorRed to Color.White
    }
    ProjectTagChip(label = "${severity.displayName} Risk", backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun ProjectRiskStatusBadge(status: ProjectRiskStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        ProjectRiskStatus.OPEN -> WarningContainer to WarningAmber
        ProjectRiskStatus.MITIGATING -> AccentBlueSurface to NavyPrimary
        ProjectRiskStatus.ESCALATED -> ErrorContainer to ErrorRed
        ProjectRiskStatus.CLOSED -> SuccessContainer to SuccessGreen
    }
    ProjectTagChip(label = status.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun LocalProjectPrototypeNotice(modifier: Modifier = Modifier) {
    MsmpNoticeBanner(
        icon = Icons.Outlined.Info,
        title = "Local Single-Device Infrastructure Prototype",
        message = "Entries marked (Demo) are demonstration municipal projects. Budgets, recorded expenditures linked to Municipal Finance audit logs, progress evidence, and citizen disclosures are stored locally in Room on this device and do not synchronise between separate phones.",
        containerColor = AccentBlueSurface,
        contentColor = NavyPrimary,
        modifier = modifier
    )
}

@Composable
fun ProjectBudgetBreakdownCard(
    budget: ProjectBudgetCalculation,
    title: String = "Capital Financial Tracking",
    modifier: Modifier = Modifier
) {
    val fraction = if (budget.approvedBudgetCents > 0L) {
        (budget.recordedExpenditureCents.toFloat() / budget.approvedBudgetCents.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    MsmpCard(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = NavyPrimary
        )
        Text(
            text = "Approved budget is council authority only and is separated from allocated funds and actual recorded expenditure.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Approved Budget:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
                ProjectPolicy.formatCurrencyCents(budget.approvedBudgetCents),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = NavyPrimary
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Allocated Budget:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
                ProjectPolicy.formatCurrencyCents(budget.allocatedBudgetCents),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = NavyPrimary
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Recorded Expenditure (Actual):", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
                ProjectPolicy.formatCurrencyCents(budget.recordedExpenditureCents),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = if (budget.isOverExpended) ErrorRed else SuccessGreen
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Remaining Approved Budget:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
                ProjectPolicy.formatCurrencyCents(budget.remainingApprovedBudgetCents),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = if (budget.remainingApprovedBudgetCents < 0L) ErrorRed else NavyPrimary
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Remaining Allocated Tranche:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
                ProjectPolicy.formatCurrencyCents(budget.remainingAllocatedBudgetCents),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            color = if (budget.isOverExpended) ErrorRed else NavyPrimary
        )
        Text(
            text = "Budget utilization: ${budget.utilizationPercent}%",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
    }
}

@Composable
fun ProjectAttachmentCard(
    attachment: ProjectAttachmentRecord,
    modifier: Modifier = Modifier
) {
    MsmpCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = attachment.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrimary
                )
                Text(
                    text = "${attachment.attachmentCategory.displayName} · ${attachment.fileName} (${attachment.fileSizeBytes / 1024L} KB)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            if (attachment.isConfidential || attachment.attachmentCategory == ProjectAttachmentCategory.CONTRACT_CONFIDENTIAL) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = ErrorRed)
                    ProjectTagChip("Confidential", ErrorContainer, ErrorRed)
                }
            } else if (attachment.isPublicVisible) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.Public, contentDescription = null, tint = SuccessGreen)
                    ProjectTagChip("Citizen Visible", SuccessContainer, SuccessGreen)
                }
            } else {
                ProjectTagChip("Internal Only", SurfaceVariantGrey, TextSecondary)
            }
        }
    }
}

fun formatProjectTimestamp(epochMillis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(epochMillis))

fun formatProjectEpochDay(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).toString()

@Composable
fun AddPhaseDialog(
    projectId: Long,
    suggestedOrder: Int,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AddProjectPhaseInput) -> Unit
) {
    val today = remember { LocalDate.now() }
    var orderText by remember(suggestedOrder) { mutableStateOf(suggestedOrder.toString()) }
    var name by remember { mutableStateOf("") }
    var objectives by remember { mutableStateOf("") }
    var deliverables by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(today.toString()) }
    var endDate by remember { mutableStateOf(today.plusDays(30).toString()) }
    var dependencyNote by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Project Phase", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                ProjectInputField(orderText, { orderText = it }, "Phase Sequence Order *", keyboardType = KeyboardType.Number)
                ProjectInputField(name, { name = it }, "Phase Title *")
                ProjectInputField(objectives, { objectives = it }, "Phase Objectives *", singleLine = false)
                ProjectInputField(deliverables, { deliverables = it }, "Expected Deliverables *", singleLine = false)
                ProjectInputField(startDate, { startDate = it }, "Start Date (YYYY-MM-DD) *")
                ProjectInputField(endDate, { endDate = it }, "Planned End Date (YYYY-MM-DD) *")
                ProjectInputField(dependencyNote, { dependencyNote = it }, "Dependency Note (Optional)")
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val ord = orderText.trim().toIntOrNull()
                    val startEpoch = ProjectPolicy.parseIsoDateEpochDay(startDate)
                    val endEpoch = ProjectPolicy.parseIsoDateEpochDay(endDate)
                    if (ord == null || ord <= 0) {
                        localError = "Enter a valid phase order (>= 1)."
                        return@TextButton
                    }
                    if (startEpoch == null || endEpoch == null || endEpoch < startEpoch) {
                        localError = "Enter valid YYYY-MM-DD dates with end >= start."
                        return@TextButton
                    }
                    if (name.trim().length < 3 || objectives.isBlank() || deliverables.isBlank()) {
                        localError = "Phase title, objectives, and deliverables are required."
                        return@TextButton
                    }
                    onSubmit(
                        AddProjectPhaseInput(
                            projectId = projectId,
                            phaseOrder = ord,
                            phaseName = name.trim(),
                            objectives = objectives.trim(),
                            deliverables = deliverables.trim(),
                            startDateEpochDay = startEpoch,
                            plannedEndEpochDay = endEpoch,
                            dependencyNote = dependencyNote.trim().takeIf { it.isNotBlank() }
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Saving..." else "Add Phase")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddActivityDialog(
    projectId: Long,
    phases: List<ProjectPhaseRecord>,
    activities: List<ProjectActivityRecord>,
    staffUsers: List<ProjectUserOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AddProjectActivityInput) -> Unit
) {
    val today = remember { LocalDate.now() }
    var selectedPhase by remember(phases) { mutableStateOf(phases.firstOrNull()) }
    var code by remember { mutableStateOf("ACT-${(activities.size + 1) * 10}") }
    var title by remember { mutableStateOf("") }
    var deliverable by remember { mutableStateOf("") }
    var selectedStaff by remember { mutableStateOf<ProjectUserOption?>(staffUsers.firstOrNull()) }
    var selectedDep by remember { mutableStateOf<ProjectActivityRecord?>(null) }
    var startDate by remember { mutableStateOf(today.toString()) }
    var dueDate by remember { mutableStateOf(today.plusDays(14).toString()) }
    var phaseExp by remember { mutableStateOf(false) }
    var staffExp by remember { mutableStateOf(false) }
    var depExp by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Planned Activity", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }

                ExposedDropdownMenuBox(expanded = phaseExp, onExpandedChange = { phaseExp = it }) {
                    OutlinedTextField(
                        value = selectedPhase?.let { "P${it.phaseOrder}: ${it.phaseName}" } ?: "Add a Phase first",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Project Phase *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(phaseExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = phaseExp, onDismissRequest = { phaseExp = false }) {
                        phases.forEach { ph ->
                            DropdownMenuItem(
                                text = { Text("P${ph.phaseOrder}: ${ph.phaseName}") },
                                onClick = { selectedPhase = ph; phaseExp = false }
                            )
                        }
                    }
                }

                ProjectInputField(code, { code = it }, "Activity Code *")
                ProjectInputField(title, { title = it }, "Activity Title *")
                ProjectInputField(deliverable, { deliverable = it }, "Deliverable *", singleLine = false)

                ExposedDropdownMenuBox(expanded = staffExp, onExpandedChange = { staffExp = it }) {
                    OutlinedTextField(
                        value = selectedStaff?.fullName ?: "Unassigned",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Responsible Staff") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(staffExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = staffExp, onDismissRequest = { staffExp = false }) {
                        staffUsers.forEach { u ->
                            DropdownMenuItem(
                                text = { Text("${u.fullName} (${u.primaryRoleCode})") },
                                onClick = { selectedStaff = u; staffExp = false }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = depExp, onExpandedChange = { depExp = it }) {
                    OutlinedTextField(
                        value = selectedDep?.let { "${it.activityCode} · ${it.title}" } ?: "No Prerequisite Dependency",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Depends On Activity (Optional)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(depExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = depExp, onDismissRequest = { depExp = false }) {
                        DropdownMenuItem(
                            text = { Text("None") },
                            onClick = { selectedDep = null; depExp = false }
                        )
                        activities.forEach { act ->
                            DropdownMenuItem(
                                text = { Text("${act.activityCode} · ${act.title}") },
                                onClick = { selectedDep = act; depExp = false }
                            )
                        }
                    }
                }

                ProjectInputField(startDate, { startDate = it }, "Start Date (YYYY-MM-DD) *")
                ProjectInputField(dueDate, { dueDate = it }, "Due Date (YYYY-MM-DD) *")
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val ph = selectedPhase
                    if (ph == null) {
                        localError = "Create a project phase before adding activities."
                        return@TextButton
                    }
                    val startEpoch = ProjectPolicy.parseIsoDateEpochDay(startDate)
                    val dueEpoch = ProjectPolicy.parseIsoDateEpochDay(dueDate)
                    if (startEpoch == null || dueEpoch == null || dueEpoch < startEpoch) {
                        localError = "Enter valid YYYY-MM-DD dates with due >= start."
                        return@TextButton
                    }
                    if (code.isBlank() || title.trim().length < 3 || deliverable.isBlank()) {
                        localError = "Activity code, title, and deliverable are required."
                        return@TextButton
                    }
                    onSubmit(
                        AddProjectActivityInput(
                            projectId = projectId,
                            phaseId = ph.phaseId,
                            activityCode = code.trim(),
                            title = title.trim(),
                            deliverable = deliverable.trim(),
                            responsibleUserId = selectedStaff?.userId,
                            dependsOnActivityId = selectedDep?.activityId,
                            startDateEpochDay = startEpoch,
                            dueDateEpochDay = dueEpoch
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Saving..." else "Add Activity")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMilestoneDialog(
    projectId: Long,
    phases: List<ProjectPhaseRecord>,
    staffUsers: List<ProjectUserOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AddProjectMilestoneInput) -> Unit
) {
    val today = remember { LocalDate.now() }
    var selectedPhase by remember { mutableStateOf<ProjectPhaseRecord?>(phases.firstOrNull()) }
    var selectedStaff by remember { mutableStateOf<ProjectUserOption?>(staffUsers.firstOrNull()) }
    var title by remember { mutableStateOf("") }
    var deliverable by remember { mutableStateOf("") }
    var targetDate by remember { mutableStateOf(today.plusDays(21).toString()) }
    var isPublicVisible by remember { mutableStateOf(true) }
    var phaseExp by remember { mutableStateOf(false) }
    var staffExp by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Project Milestone", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                ProjectInputField(title, { title = it }, "Milestone Title *")
                ProjectInputField(deliverable, { deliverable = it }, "Verified Deliverable *", singleLine = false)
                ProjectInputField(targetDate, { targetDate = it }, "Target Date (YYYY-MM-DD) *")

                if (phases.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = phaseExp, onExpandedChange = { phaseExp = it }) {
                        OutlinedTextField(
                            value = selectedPhase?.phaseName ?: "Project-wide Milestone",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Linked Phase (Optional)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(phaseExp) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(expanded = phaseExp, onDismissRequest = { phaseExp = false }) {
                            DropdownMenuItem(
                                text = { Text("Project-wide") },
                                onClick = { selectedPhase = null; phaseExp = false }
                            )
                            phases.forEach { ph ->
                                DropdownMenuItem(
                                    text = { Text(ph.phaseName) },
                                    onClick = { selectedPhase = ph; phaseExp = false }
                                )
                            }
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = staffExp, onExpandedChange = { staffExp = it }) {
                    OutlinedTextField(
                        value = selectedStaff?.fullName ?: "Project Team",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Responsible Employee") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(staffExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = staffExp, onDismissRequest = { staffExp = false }) {
                        staffUsers.forEach { u ->
                            DropdownMenuItem(
                                text = { Text(u.fullName) },
                                onClick = { selectedStaff = u; staffExp = false }
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPublicVisible, onCheckedChange = { isPublicVisible = it })
                    Text("Visible to Citizens when project is published", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val dateEpoch = ProjectPolicy.parseIsoDateEpochDay(targetDate)
                    if (dateEpoch == null) {
                        localError = "Enter a valid YYYY-MM-DD target date."
                        return@TextButton
                    }
                    if (title.trim().length < 3 || deliverable.isBlank()) {
                        localError = "Milestone title and deliverable are required."
                        return@TextButton
                    }
                    onSubmit(
                        AddProjectMilestoneInput(
                            projectId = projectId,
                            phaseId = selectedPhase?.phaseId,
                            title = title.trim(),
                            deliverable = deliverable.trim(),
                            targetDateEpochDay = dateEpoch,
                            responsibleUserId = selectedStaff?.userId,
                            isPublicVisible = isPublicVisible
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Saving..." else "Add Milestone")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecordProgressDialog(
    projectId: Long,
    currentProgress: Int,
    stagedAttachments: List<StagedProjectAttachmentInput>,
    onPickSiteEvidence: () -> Unit,
    onRemoveStagedAttachment: (Int) -> Unit,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (RecordProjectProgressInput) -> Unit
) {
    var progressText by remember(currentProgress) { mutableStateOf(currentProgress.toString()) }
    var summary by remember { mutableStateOf("") }
    var challenges by remember { mutableStateOf("") }
    var correctiveAction by remember { mutableStateOf("") }
    var delayDaysText by remember { mutableStateOf("0") }
    var markAsDelayed by remember { mutableStateOf(false) }
    var markAsCompleted by remember { mutableStateOf(false) }
    var allowBackward by remember { mutableStateOf(false) }
    var isPublicVisible by remember { mutableStateOf(true) }
    var localError by remember { mutableStateOf<String?>(null) }

    val parsedPct = progressText.trim().toIntOrNull() ?: currentProgress
    val parsedDelayDays = delayDaysText.trim().toIntOrNull() ?: 0
    val isSignificant = ProjectPolicy.isSignificantProgressUpdate(
        previousProgress = currentProgress,
        newProgress = parsedPct,
        delayDaysReported = parsedDelayDays,
        markAsDelayed = markAsDelayed,
        markAsCompleted = markAsCompleted
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Progress Update", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                Text(
                    text = "Current recorded progress: $currentProgress%. Progress is never estimated automatically—enter observed percentage and evidence.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                if (isSignificant) {
                    Surface(color = WarningContainer, shape = MaterialTheme.shapes.small) {
                        Text(
                            text = "Significant update (>= 15% change, delay, or completion): detailed explanation AND attached site photo or evidence document required.",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarningAmber,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                ProjectInputField(
                    value = progressText,
                    onValueChange = { progressText = it },
                    label = "Observed Progress % (0–100) *",
                    keyboardType = KeyboardType.Number
                )
                ProjectInputField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = "Progress Explanation & Site Work Completed *",
                    singleLine = false
                )
                ProjectInputField(
                    value = delayDaysText,
                    onValueChange = { delayDaysText = it },
                    label = "Delay Days Reported",
                    keyboardType = KeyboardType.Number
                )
                ProjectInputField(
                    value = challenges,
                    onValueChange = { challenges = it },
                    label = "Challenges / Delay Cause",
                    singleLine = false
                )
                ProjectInputField(
                    value = correctiveAction,
                    onValueChange = { correctiveAction = it },
                    label = "Corrective Action Plan",
                    singleLine = false
                )

                OutlinedButton(
                    onClick = onPickSiteEvidence,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.AttachFile, contentDescription = null)
                    Text(" Attach Site Photo / Evidence Document", modifier = Modifier.padding(start = 6.dp))
                }

                if (stagedAttachments.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        stagedAttachments.forEachIndexed { idx, att ->
                            Surface(color = SuccessContainer, shape = MaterialTheme.shapes.small) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(att.fileName, style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                                    TextButton(onClick = { onRemoveStagedAttachment(idx) }) {
                                        Text("Remove", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = markAsDelayed, onCheckedChange = { markAsDelayed = it })
                    Text("Flag project as Delayed", style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = markAsCompleted, onCheckedChange = {
                        markAsCompleted = it
                        if (it) progressText = "100"
                    })
                    Text("Mark project Completed (100%)", style = MaterialTheme.typography.bodySmall)
                }
                if (parsedPct < currentProgress) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = allowBackward, onCheckedChange = { allowBackward = it })
                        Text("Confirm downward progress correction", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPublicVisible, onCheckedChange = { isPublicVisible = it })
                    Text("Include summary in Citizen View (if published)", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val pct = progressText.trim().toIntOrNull()
                    val delay = delayDaysText.trim().toIntOrNull() ?: 0
                    if (pct == null || pct !in 0..100) {
                        localError = "Progress percentage must be 0 to 100."
                        return@TextButton
                    }
                    if (delay < 0) {
                        localError = "Delay days cannot be negative."
                        return@TextButton
                    }
                    onSubmit(
                        RecordProjectProgressInput(
                            projectId = projectId,
                            newProgressPercentage = pct,
                            summary = summary.trim(),
                            challengesOrDelays = challenges.trim().takeIf { it.isNotBlank() },
                            correctiveAction = correctiveAction.trim().takeIf { it.isNotBlank() },
                            delayDaysReported = delay,
                            markAsDelayed = markAsDelayed,
                            markAsCompleted = markAsCompleted,
                            allowBackwardCorrection = allowBackward,
                            isPublicVisible = isPublicVisible,
                            stagedAttachments = stagedAttachments
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Recording..." else "Save Progress")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaveRiskDialog(
    projectId: Long,
    staffUsers: List<ProjectUserOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (SaveProjectRiskInput) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var severity by remember { mutableStateOf(ProjectRiskSeverity.MEDIUM) }
    var likelihood by remember { mutableStateOf(ProjectRiskLikelihood.MEDIUM) }
    var status by remember { mutableStateOf(ProjectRiskStatus.OPEN) }
    var mitigation by remember { mutableStateOf("") }
    var correctiveAction by remember { mutableStateOf("") }
    var owner by remember { mutableStateOf<ProjectUserOption?>(staffUsers.firstOrNull()) }

    var sevExp by remember { mutableStateOf(false) }
    var likExp by remember { mutableStateOf(false) }
    var statusExp by remember { mutableStateOf(false) }
    var ownerExp by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Project Risk / Issue", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                ProjectInputField(title, { title = it }, "Risk Title *")
                ProjectInputField(description, { description = it }, "Risk Description *", singleLine = false)

                ExposedDropdownMenuBox(expanded = sevExp, onExpandedChange = { sevExp = it }) {
                    OutlinedTextField(
                        value = severity.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Severity *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(sevExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = sevExp, onDismissRequest = { sevExp = false }) {
                        ProjectRiskSeverity.entries.forEach { item ->
                            DropdownMenuItem(text = { Text(item.displayName) }, onClick = { severity = item; sevExp = false })
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = likExp, onExpandedChange = { likExp = it }) {
                    OutlinedTextField(
                        value = likelihood.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Likelihood *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(likExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = likExp, onDismissRequest = { likExp = false }) {
                        ProjectRiskLikelihood.entries.forEach { item ->
                            DropdownMenuItem(text = { Text(item.displayName) }, onClick = { likelihood = item; likExp = false })
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = statusExp, onExpandedChange = { statusExp = it }) {
                    OutlinedTextField(
                        value = status.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Monitoring Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(statusExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = statusExp, onDismissRequest = { statusExp = false }) {
                        ProjectRiskStatus.entries.forEach { item ->
                            DropdownMenuItem(text = { Text(item.displayName) }, onClick = { status = item; statusExp = false })
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = ownerExp, onExpandedChange = { ownerExp = it }) {
                    OutlinedTextField(
                        value = owner?.fullName ?: "Project Manager",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Risk Owner") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(ownerExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = ownerExp, onDismissRequest = { ownerExp = false }) {
                        staffUsers.forEach { u ->
                            DropdownMenuItem(text = { Text(u.fullName) }, onClick = { owner = u; ownerExp = false })
                        }
                    }
                }

                ProjectInputField(mitigation, { mitigation = it }, "Mitigation Plan *", singleLine = false)
                ProjectInputField(correctiveAction, { correctiveAction = it }, "Immediate Corrective Action", singleLine = false)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    if (title.trim().length < 3 || description.trim().length < 5 || mitigation.trim().length < 5) {
                        localError = "Title, description, and mitigation plan are required."
                        return@TextButton
                    }
                    onSubmit(
                        SaveProjectRiskInput(
                            projectId = projectId,
                            title = title.trim(),
                            description = description.trim(),
                            severity = severity,
                            likelihood = likelihood,
                            mitigationPlan = mitigation.trim(),
                            correctiveAction = correctiveAction.trim().takeIf { it.isNotBlank() },
                            ownerUserId = owner?.userId,
                            status = status
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Saving..." else "Save Risk")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun SaveProjectBudgetDialog(
    projectId: Long,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (SaveProjectBudgetInput) -> Unit
) {
    var fiscalYear by remember { mutableStateOf("2025/2026") }
    var fundingSource by remember { mutableStateOf("Municipal Capital Grant") }
    var costCentre by remember { mutableStateOf("CC-INF-1001") }
    var approvedRands by remember { mutableStateOf("") }
    var allocatedRands by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add / Update Budget Line", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                ProjectInputField(fiscalYear, { fiscalYear = it }, "Fiscal Year *")
                ProjectInputField(fundingSource, { fundingSource = it }, "Funding Source *")
                ProjectInputField(costCentre, { costCentre = it }, "Cost Centre Code *")
                ProjectInputField(approvedRands, { approvedRands = it }, "Approved Amount (Rands) *", keyboardType = KeyboardType.Decimal)
                ProjectInputField(allocatedRands, { allocatedRands = it }, "Allocated Tranche (Rands) *", keyboardType = KeyboardType.Decimal)
                ProjectInputField(notes, { notes = it }, "Council / Treasury Notes", singleLine = false)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val appCents = ProjectPolicy.parseCurrencyRandsToCents(approvedRands)
                    val allocCents = ProjectPolicy.parseCurrencyRandsToCents(allocatedRands)
                    if (appCents == null || appCents <= 0L || allocCents == null || allocCents > appCents) {
                        localError = "Enter valid amounts with Allocated <= Approved."
                        return@TextButton
                    }
                    if (fiscalYear.isBlank() || fundingSource.isBlank() || costCentre.isBlank()) {
                        localError = "Fiscal year, funding source, and cost centre code are required."
                        return@TextButton
                    }
                    onSubmit(
                        SaveProjectBudgetInput(
                            projectId = projectId,
                            fiscalYear = fiscalYear.trim(),
                            fundingSource = fundingSource.trim(),
                            costCentreCode = costCentre.trim(),
                            approvedAmountCents = appCents,
                            allocatedAmountCents = allocCents,
                            notes = notes.trim().takeIf { it.isNotBlank() }
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Saving..." else "Save Budget")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordExpenditureDialog(
    projectId: Long,
    budgets: List<ProjectBudgetRecord>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (RecordProjectExpenditureInput) -> Unit
) {
    var selectedBudget by remember(budgets) { mutableStateOf(budgets.firstOrNull()) }
    var selectedCategory by remember { mutableStateOf(ProjectExpenditureCategory.CONTRACTOR_CLAIM) }
    var reference by remember { mutableStateOf("") }
    var vendor by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var amountRands by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var catExp by remember { mutableStateOf(false) }
    var bdgExp by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Project Expenditure", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                Text(
                    text = "Records actual capital spend once and logs a traceable entry in Municipal Finance Audit without duplicating citizen billing transactions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                if (budgets.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = bdgExp, onExpandedChange = { bdgExp = it }) {
                        OutlinedTextField(
                            value = selectedBudget?.let { "${it.costCentreCode} (${it.fiscalYear})" } ?: "General Project Allocation",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Budget Line (Optional)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(bdgExp) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(expanded = bdgExp, onDismissRequest = { bdgExp = false }) {
                            budgets.forEach { b ->
                                DropdownMenuItem(
                                    text = { Text("${b.costCentreCode} · ${b.fundingSource} (${b.fiscalYear})") },
                                    onClick = { selectedBudget = b; bdgExp = false }
                                )
                            }
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = catExp, onExpandedChange = { catExp = it }) {
                    OutlinedTextField(
                        value = selectedCategory.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Expenditure Category *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = catExp, onDismissRequest = { catExp = false }) {
                        ProjectExpenditureCategory.entries.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c.displayName) },
                                onClick = { selectedCategory = c; catExp = false }
                            )
                        }
                    }
                }

                ProjectInputField(reference, { reference = it }, "Payment / Claim Reference (Auto if blank)")
                ProjectInputField(vendor, { vendor = it }, "Vendor / Contractor / Payee *")
                ProjectInputField(amountRands, { amountRands = it }, "Expenditure Amount (Rands) *", keyboardType = KeyboardType.Decimal)
                ProjectInputField(description, { description = it }, "Description / Certificate Details *", singleLine = false)
                ProjectInputField(notes, { notes = it }, "Finance Verification Notes", singleLine = false)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val cents = ProjectPolicy.parseCurrencyRandsToCents(amountRands)
                    if (cents == null || cents <= 0L) {
                        localError = "Enter a valid positive expenditure amount."
                        return@TextButton
                    }
                    if (vendor.trim().isBlank() || description.trim().length < 4) {
                        localError = "Vendor/payee and description are required."
                        return@TextButton
                    }
                    onSubmit(
                        RecordProjectExpenditureInput(
                            projectId = projectId,
                            budgetId = selectedBudget?.budgetId,
                            expenditureReference = reference.trim().takeIf { it.isNotBlank() },
                            category = selectedCategory,
                            description = description.trim(),
                            vendorOrPayee = vendor.trim(),
                            amountCents = cents,
                            approvalNotes = notes.trim().takeIf { it.isNotBlank() }
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Recording..." else "Post Expenditure")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignTeamMemberDialog(
    projectId: Long,
    staffUsers: List<ProjectUserOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AddProjectAssignmentInput) -> Unit
) {
    var selectedUser by remember(staffUsers) { mutableStateOf(staffUsers.firstOrNull()) }
    var selectedRole by remember { mutableStateOf(ProjectTeamRole.FIELD_ENGINEER) }
    var responsibilities by remember { mutableStateOf("") }
    var userExp by remember { mutableStateOf(false) }
    var roleExp by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign Project Team Member", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }

                ExposedDropdownMenuBox(expanded = userExp, onExpandedChange = { userExp = it }) {
                    OutlinedTextField(
                        value = selectedUser?.let { "${it.fullName} (${it.primaryRoleCode})" } ?: "Select Staff",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Employee *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(userExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = userExp, onDismissRequest = { userExp = false }) {
                        staffUsers.forEach { u ->
                            DropdownMenuItem(
                                text = { Text("${u.fullName} (${u.primaryRoleCode})") },
                                onClick = { selectedUser = u; userExp = false }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = roleExp, onExpandedChange = { roleExp = it }) {
                    OutlinedTextField(
                        value = selectedRole.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Project Role *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(roleExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = roleExp, onDismissRequest = { roleExp = false }) {
                        ProjectTeamRole.entries.forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r.displayName) },
                                onClick = { selectedRole = r; roleExp = false }
                            )
                        }
                    }
                }

                ProjectInputField(responsibilities, { responsibilities = it }, "Responsibilities *", singleLine = false)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val user = selectedUser
                    if (user == null) {
                        localError = "Select an employee."
                        return@TextButton
                    }
                    if (responsibilities.isBlank()) {
                        localError = "Enter responsibilities for this assignment."
                        return@TextButton
                    }
                    onSubmit(
                        AddProjectAssignmentInput(
                            projectId = projectId,
                            employeeUserId = user.userId,
                            projectRole = selectedRole,
                            responsibilities = responsibilities.trim()
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Assigning..." else "Assign")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
