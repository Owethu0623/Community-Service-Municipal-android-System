package com.municipal.msmp.presentation.screens.organisation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.AddEmployeeCertificationInput
import com.municipal.msmp.domain.model.AddEmployeeQualificationInput
import com.municipal.msmp.domain.model.AddEmployeeSkillInput
import com.municipal.msmp.domain.model.CertificationExpiryState
import com.municipal.msmp.domain.model.CertificationStatus
import com.municipal.msmp.domain.model.DepartmentDirectoryItem
import com.municipal.msmp.domain.model.EmployeeDetailRecord
import com.municipal.msmp.domain.model.EmployeeEmploymentStatus
import com.municipal.msmp.domain.model.EmployeeSummaryRecord
import com.municipal.msmp.domain.model.JobTitleRecord
import com.municipal.msmp.domain.model.LinkableUserAccountSummary
import com.municipal.msmp.domain.model.MaintenanceCategory
import com.municipal.msmp.domain.model.RecordTransferOrPromotionInput
import com.municipal.msmp.domain.model.ReportingRelationshipType
import com.municipal.msmp.domain.model.SkillProficiencyLevel
import com.municipal.msmp.domain.model.TransferActionType
import com.municipal.msmp.domain.model.expiryState
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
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
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmployeeDetailScreen(
    viewModel: EmployeeDetailViewModel,
    onNavigateBack: () -> Unit,
    onOpenEmployeeDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val detail = uiState.detail

    var showEditDialog by remember { mutableStateOf(false) }
    var showStatusDialog by remember { mutableStateOf(false) }
    var showTransferDialog by remember { mutableStateOf(false) }
    var showSupervisorDialog by remember { mutableStateOf(false) }
    var showLinkAccountDialog by remember { mutableStateOf(false) }
    var showAddSkillDialog by remember { mutableStateOf(false) }
    var showAddQualificationDialog by remember { mutableStateOf(false) }
    var showAddCertificationDialog by remember { mutableStateOf(false) }

    if (showEditDialog && detail != null) {
        EmployeeFormDialog(
            existing = detail.summary,
            departments = uiState.departments,
            employees = uiState.allEmployees,
            jobTitles = uiState.jobTitles,
            linkableAccounts = uiState.linkableAccounts,
            onDismiss = { showEditDialog = false },
            onSave = { input ->
                viewModel.updateEmployeeProfile(input)
                showEditDialog = false
            }
        )
    }

    if (showStatusDialog && detail != null) {
        StatusChangeDialog(
            summary = detail.summary,
            onDismiss = { showStatusDialog = false },
            onConfirm = { newStatus, isFieldAvailable, reason ->
                viewModel.updateEmployeeStatus(newStatus, isFieldAvailable, reason)
                showStatusDialog = false
            }
        )
    }

    if (showTransferDialog && detail != null) {
        TransferOrPromotionDialog(
            detail = detail,
            departments = uiState.departments,
            jobTitles = uiState.jobTitles,
            employees = uiState.allEmployees,
            onDismiss = { showTransferDialog = false },
            onConfirm = { input ->
                viewModel.recordTransferOrPromotion(input)
                showTransferDialog = false
            }
        )
    }

    if (showSupervisorDialog && detail != null) {
        AssignSupervisorDialog(
            detail = detail,
            employees = uiState.allEmployees,
            onDismiss = { showSupervisorDialog = false },
            onConfirm = { supId, type, effectiveDay, notes ->
                viewModel.assignSupervisor(supId, type, effectiveDay, notes)
                showSupervisorDialog = false
            }
        )
    }

    if (showLinkAccountDialog && detail != null) {
        LinkUserAccountDialog(
            detail = detail,
            linkableAccounts = uiState.linkableAccounts,
            onDismiss = { showLinkAccountDialog = false },
            onConfirm = { targetUserId ->
                viewModel.linkUserAccount(targetUserId)
                showLinkAccountDialog = false
            }
        )
    }

    if (showAddSkillDialog && detail != null) {
        AddSkillDialog(
            employeeProfileId = detail.summary.employeeProfileId,
            categories = uiState.maintenanceCategories,
            onDismiss = { showAddSkillDialog = false },
            onConfirm = { input ->
                viewModel.addSkill(input)
                showAddSkillDialog = false
            }
        )
    }

    if (showAddQualificationDialog && detail != null) {
        AddQualificationDialog(
            employeeProfileId = detail.summary.employeeProfileId,
            onDismiss = { showAddQualificationDialog = false },
            onConfirm = { input ->
                viewModel.addQualification(input)
                showAddQualificationDialog = false
            }
        )
    }

    if (showAddCertificationDialog && detail != null) {
        AddCertificationDialog(
            employeeProfileId = detail.summary.employeeProfileId,
            onDismiss = { showAddCertificationDialog = false },
            onConfirm = { input ->
                viewModel.addCertification(input)
                showAddCertificationDialog = false
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = detail?.summary?.employeeNumber ?: "Employee Profile",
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
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                uiState.bannerMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Employee Record Updated",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }

                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation or Access Error",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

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
                        title = "Access Denied",
                        message = "HR employee profiles are restricted to authorised HR Officers, Administrators, Department Managers, Auditors, or the linked staff member.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else if (detail == null) {
                    MsmpCard {
                        Text(
                            text = "Employee profile could not be found.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                } else {
                    val s = detail.summary
                    val categoriesById = uiState.maintenanceCategories.associateBy { it.categoryId }

                    MsmpCard(containerColor = NavyPrimary, borderColor = NavyPrimary) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.employeeNumber,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                            EmploymentStatusBadge(status = s.employmentStatus)
                        }
                        Text(
                            text = s.fullName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "${s.jobTitle} · ${s.departmentName ?: "Unassigned Department"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AccountLinkBadge(isLinked = s.userId != null)
                            OrgTagChip(
                                label = s.employmentType.displayName,
                                containerColor = AccentBlueSurface,
                                contentColor = NavyPrimary
                            )
                            if (s.isDemonstrationData) {
                                DemonstrationBadge()
                            }
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "Employment & Contact Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        ProfileInfoRow("Email", s.email)
                        ProfileInfoRow("Phone", s.phoneNumber)
                        ProfileInfoRow("Work Location", s.workLocation)
                        ProfileInfoRow("Start Date", formatEpochDay(s.startDateEpochDay))
                        ProfileInfoRow(
                            "Field Dispatch Ready",
                            if (s.isFieldAvailable) "Yes (Eligible if Technician)" else "No"
                        )
                        ProfileInfoRow(
                            "Supervisor",
                            s.supervisorName?.let { "$it (${s.supervisorEmployeeNumber})" } ?: "None assigned"
                        )
                        ProfileInfoRow(
                            "Linked Municipal Account",
                            s.linkedUserEmail?.let { email ->
                                val rolesStr = s.linkedRoles.joinToString(", ") { it.displayName }
                                "$email ($rolesStr)"
                            } ?: "Not linked to a user login account"
                        )
                    }

                    if (uiState.canManageEmployees) {
                        MsmpCard {
                            Text(
                                text = "HR & Organisational Actions",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(onClick = { showEditDialog = true }) {
                                    Text("Edit Details")
                                }
                                OutlinedButton(onClick = { showStatusDialog = true }) {
                                    Text("Change Status")
                                }
                                OutlinedButton(onClick = { showTransferDialog = true }) {
                                    Text("Transfer / Promote")
                                }
                                OutlinedButton(onClick = { showSupervisorDialog = true }) {
                                    Text("Assign Supervisor")
                                }
                                OutlinedButton(onClick = { showLinkAccountDialog = true }) {
                                    Text("Link Account")
                                }
                            }
                        }
                    }

                    MsmpNoticeBanner(
                        icon = Icons.Outlined.Info,
                        title = "Skill & Account Security Boundaries",
                        message = "Skills linked to a Maintenance Category automatically inform Technician assignment without duplicating tables. Account linking never creates or escalates privileged user roles.",
                        containerColor = AccentBlueSurface,
                        contentColor = NavyPrimary
                    )

                    // Skills Card
                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Skills & Trade Competencies (${detail.skills.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (uiState.canManageEmployees) {
                                TextButton(onClick = { showAddSkillDialog = true }) {
                                    Text("+ Add Skill")
                                }
                            }
                        }
                        if (detail.skills.isEmpty()) {
                            Text(
                                text = "No skills recorded yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            detail.skills.forEach { skill ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${skill.skillName} (${skill.skillCode})",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        val catLabel = skill.categoryId?.let { categoriesById[it]?.name }
                                        Text(
                                            text = listOfNotNull(
                                                "Proficiency: ${skill.proficiencyLevel}",
                                                catLabel?.let { "Maintenance Category: $it" }
                                            ).joinToString(" · "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    if (uiState.canManageEmployees) {
                                        IconButton(onClick = { viewModel.removeSkill(skill.employeeSkillId) }) {
                                            Icon(
                                                Icons.Outlined.DeleteOutline,
                                                contentDescription = "Remove Skill",
                                                tint = ErrorRed
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider()
                            }
                        }
                    }

                    // Qualifications Card
                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Qualifications (${detail.qualifications.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (uiState.canManageEmployees) {
                                TextButton(onClick = { showAddQualificationDialog = true }) {
                                    Text("+ Add Qualification")
                                }
                            }
                        }
                        if (detail.qualifications.isEmpty()) {
                            Text(
                                text = "No academic or trade qualifications recorded.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            detail.qualifications.forEach { q ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = q.qualificationTitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${q.institutionName} · ${q.nqfOrLevel} · ${q.fieldOfStudy} (${q.completionYear})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        if (q.isVerified) {
                                            Text(
                                                text = "HR Verified",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SuccessGreen,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    if (uiState.canManageEmployees) {
                                        IconButton(onClick = { viewModel.removeQualification(q.qualificationId) }) {
                                            Icon(
                                                Icons.Outlined.DeleteOutline,
                                                contentDescription = "Remove Qualification",
                                                tint = ErrorRed
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider()
                            }
                        }
                    }

                    // Certifications Card
                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Certifications & Licences (${detail.certifications.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (uiState.canManageEmployees) {
                                TextButton(onClick = { showAddCertificationDialog = true }) {
                                    Text("+ Add Certification")
                                }
                            }
                        }
                        if (detail.certifications.isEmpty()) {
                            Text(
                                text = "No professional certifications or licences recorded.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            detail.certifications.forEach { c ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = c.certificationName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = listOfNotNull(
                                                c.issuingAuthority,
                                                c.certificateNumber?.let { "Ref: $it" },
                                                c.status.displayName
                                            ).joinToString(" · "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        val expState = c.expiryState()
                                        val dateLine = listOfNotNull(
                                            c.issuedDateEpochDay?.let { "Issued: ${formatEpochDay(it)}" },
                                            c.expiryDateEpochDay?.let { "Expires: ${formatEpochDay(it)}" }
                                        ).joinToString(" · ")
                                        if (dateLine.isNotEmpty() || expState == CertificationExpiryState.EXPIRED || expState == CertificationExpiryState.EXPIRING_SOON) {
                                            val stateLabel = when (expState) {
                                                CertificationExpiryState.EXPIRED -> "EXPIRED"
                                                CertificationExpiryState.EXPIRING_SOON -> "EXPIRING SOON"
                                                else -> null
                                            }
                                            val expiryColor = when (expState) {
                                                CertificationExpiryState.EXPIRED -> ErrorRed
                                                CertificationExpiryState.EXPIRING_SOON -> WarningAmber
                                                else -> TextMuted
                                            }
                                            Text(
                                                text = listOfNotNull(
                                                    dateLine.takeIf { it.isNotEmpty() },
                                                    stateLabel
                                                ).joinToString(" · "),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (stateLabel != null) FontWeight.SemiBold else FontWeight.Normal,
                                                color = expiryColor
                                            )
                                        }
                                    }
                                    if (uiState.canManageEmployees) {
                                        IconButton(onClick = { viewModel.removeCertification(c.certificationId) }) {
                                            Icon(
                                                Icons.Outlined.DeleteOutline,
                                                contentDescription = "Remove Certification",
                                                tint = ErrorRed
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider()
                            }
                        }
                    }

                    // Direct Reports & Reporting Relationships
                    MsmpCard {
                        Text(
                            text = "Reporting Structure & Direct Reports (${detail.directReports.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (detail.reportingRelationships.isNotEmpty()) {
                            detail.reportingRelationships.forEach { rel ->
                                Text(
                                    text = "${rel.employeeName} -> ${rel.supervisorName} (${rel.relationshipType.displayName})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        if (detail.directReports.isEmpty()) {
                            Text(
                                text = "No direct reports assigned.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        } else {
                            detail.directReports.forEach { report ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenEmployeeDetail(report.employeeProfileId) },
                                    shape = MaterialTheme.shapes.small,
                                    color = SurfaceVariantGrey
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "${report.fullName} (${report.employeeNumber})",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${report.jobTitle} · ${report.departmentName ?: "Unassigned"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Transfers & Promotions Audit
                    MsmpCard {
                        Text(
                            text = "Transfers & Promotions (${detail.transfers.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (detail.transfers.isEmpty()) {
                            Text(
                                text = "No transfers or promotions recorded.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            detail.transfers.forEach { t ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${t.transferReference} · ${t.actionType.displayName} (${formatEpochDay(t.effectiveDateEpochDay)})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = "${t.fromDepartmentName ?: "Unassigned"} (${t.fromJobTitle}) -> ${t.toDepartmentName ?: "Unassigned"} (${t.toJobTitle})",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Reason: ${t.reason}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                HorizontalDivider()
                            }
                        }
                    }

                    // Employment History
                    MsmpCard {
                        Text(
                            text = "Employment History Audit (${detail.employmentHistory.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (detail.employmentHistory.isEmpty()) {
                            Text(
                                text = "No employment history entries recorded.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            detail.employmentHistory.forEach { h ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${h.eventType} · ${formatEpochDay(h.effectiveDateEpochDay)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = "${h.departmentName} · ${h.jobTitle} · ${h.employmentStatus.displayName}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    h.notes?.takeIf { it.isNotBlank() }?.let { note ->
                                        Text(
                                            text = note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                HorizontalDivider()
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StatusChangeDialog(
    summary: EmployeeSummaryRecord,
    onDismiss: () -> Unit,
    onConfirm: (EmployeeEmploymentStatus, Boolean, String) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(summary.employmentStatus) }
    var isFieldAvailable by remember { mutableStateOf(summary.isFieldAvailable) }
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Employment Status") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    EmployeeEmploymentStatus.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = {
                                selectedStatus = st
                                if (st != EmployeeEmploymentStatus.ACTIVE) {
                                    isFieldAvailable = false
                                }
                            },
                            label = { Text(st.displayName) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isFieldAvailable,
                        enabled = selectedStatus == EmployeeEmploymentStatus.ACTIVE,
                        onCheckedChange = { isFieldAvailable = it }
                    )
                    Text("Available for Field Dispatch", style = MaterialTheme.typography.bodyMedium)
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Audit Reason / Effective Note") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedStatus, isFieldAvailable, reason) }) {
                Text("Update Status")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TransferOrPromotionDialog(
    detail: EmployeeDetailRecord,
    departments: List<DepartmentDirectoryItem>,
    jobTitles: List<JobTitleRecord>,
    employees: List<EmployeeSummaryRecord>,
    onDismiss: () -> Unit,
    onConfirm: (RecordTransferOrPromotionInput) -> Unit
) {
    val current = detail.summary
    var actionType by remember { mutableStateOf(TransferActionType.TRANSFER) }
    var targetDeptId by remember { mutableStateOf(current.departmentId) }
    var targetJobTitleId by remember { mutableStateOf(current.jobTitleId) }
    var targetJobTitle by remember { mutableStateOf(current.jobTitle) }
    var targetLocation by remember { mutableStateOf(current.workLocation) }
    var newSupervisorId by remember { mutableStateOf(current.supervisorEmployeeId) }
    var effectiveDateText by remember { mutableStateOf(LocalDate.now().toString()) }
    var reason by remember { mutableStateOf("") }
    var dateError by remember { mutableStateOf<String?>(null) }

    val eligibleSupervisors = employees.filter { it.employeeProfileId != current.employeeProfileId }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Transfer / Promotion") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Action Type", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TransferActionType.entries.forEach { t ->
                        FilterChip(
                            selected = actionType == t,
                            onClick = { actionType = t },
                            label = { Text(t.displayName) }
                        )
                    }
                }

                Text("Destination Department", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    departments.filter { it.isActive }.forEach { dept ->
                        FilterChip(
                            selected = targetDeptId == dept.departmentId,
                            onClick = { targetDeptId = dept.departmentId },
                            label = { Text(dept.name) }
                        )
                    }
                }

                Text("Job Title Preset (Optional)", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    jobTitles.filter { it.isActive }.take(8).forEach { jt ->
                        FilterChip(
                            selected = targetJobTitleId == jt.jobTitleId,
                            onClick = {
                                targetJobTitleId = jt.jobTitleId
                                targetJobTitle = jt.titleName
                            },
                            label = { Text(jt.titleName) }
                        )
                    }
                }

                MsmpTextField(
                    value = targetJobTitle,
                    onValueChange = {
                        targetJobTitle = it
                        targetJobTitleId = null
                    },
                    label = "New Job Title",
                    leadingIcon = null
                )
                MsmpTextField(
                    value = targetLocation,
                    onValueChange = { targetLocation = it },
                    label = "New Work Location",
                    leadingIcon = null
                )
                MsmpTextField(
                    value = effectiveDateText,
                    onValueChange = {
                        effectiveDateText = it
                        dateError = null
                    },
                    label = "Effective Date (YYYY-MM-DD)",
                    errorMessage = dateError,
                    leadingIcon = null
                )

                Text("New Supervisor (Optional)", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = newSupervisorId == null,
                        onClick = { newSupervisorId = null },
                        label = { Text("None") }
                    )
                    eligibleSupervisors.take(10).forEach { sup ->
                        FilterChip(
                            selected = newSupervisorId == sup.employeeProfileId,
                            onClick = { newSupervisorId = sup.employeeProfileId },
                            label = { Text("${sup.fullName} (${sup.employeeNumber})") }
                        )
                    }
                }

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason / Authorisation Note") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsedDate = runCatching { LocalDate.parse(effectiveDateText.trim()).toEpochDay() }.getOrNull()
                    if (parsedDate == null) {
                        dateError = "Use YYYY-MM-DD format."
                        return@TextButton
                    }
                    onConfirm(
                        RecordTransferOrPromotionInput(
                            employeeProfileId = current.employeeProfileId,
                            actionType = actionType,
                            toDepartmentId = targetDeptId,
                            toJobTitleId = targetJobTitleId,
                            toJobTitle = targetJobTitle,
                            toWorkLocation = targetLocation,
                            newSupervisorEmployeeId = newSupervisorId,
                            effectiveDateEpochDay = parsedDate,
                            reason = reason
                        )
                    )
                }
            ) {
                Text("Record Change")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssignSupervisorDialog(
    detail: EmployeeDetailRecord,
    employees: List<EmployeeSummaryRecord>,
    onDismiss: () -> Unit,
    onConfirm: (Long, ReportingRelationshipType, Long, String?) -> Unit
) {
    val candidates = employees.filter { it.employeeProfileId != detail.summary.employeeProfileId }
    var selectedSupId by remember {
        mutableStateOf(detail.summary.supervisorEmployeeId ?: candidates.firstOrNull()?.employeeProfileId)
    }
    var relType by remember { mutableStateOf(ReportingRelationshipType.DIRECT) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign Supervisor") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Relationship Type", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ReportingRelationshipType.entries.forEach { t ->
                        FilterChip(
                            selected = relType == t,
                            onClick = { relType = t },
                            label = { Text(t.displayName) }
                        )
                    }
                }
                Text("Supervisor", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    candidates.take(15).forEach { sup ->
                        FilterChip(
                            selected = selectedSupId == sup.employeeProfileId,
                            onClick = { selectedSupId = sup.employeeProfileId },
                            label = { Text("${sup.fullName} (${sup.employeeNumber})") }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = selectedSupId != null,
                onClick = {
                    selectedSupId?.let { supId ->
                        onConfirm(
                            supId,
                            relType,
                            LocalDate.now().toEpochDay(),
                            notes.takeIf { it.isNotBlank() }
                        )
                    }
                }
            ) {
                Text("Assign")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LinkUserAccountDialog(
    detail: EmployeeDetailRecord,
    linkableAccounts: List<LinkableUserAccountSummary>,
    onDismiss: () -> Unit,
    onConfirm: (Long?) -> Unit
) {
    val currentUserId = detail.summary.userId
    var selectedUserId by remember { mutableStateOf(currentUserId) }
    val eligibleAccounts = linkableAccounts.filter { acct ->
        acct.isStaffEligibleForLinking &&
            (acct.linkedEmployeeProfileId == null || acct.linkedEmployeeProfileId == detail.summary.employeeProfileId)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Link Municipal Staff Account") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Only internal municipal staff accounts may be linked. Linking never grants or elevates user roles.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedUserId == null,
                        onClick = { selectedUserId = null },
                        label = { Text("Unlink Account") }
                    )
                    eligibleAccounts.forEach { acct ->
                        FilterChip(
                            selected = selectedUserId == acct.userId,
                            onClick = { selectedUserId = acct.userId },
                            label = {
                                Text("${acct.fullName} · ${acct.roles.firstOrNull()?.displayName ?: "Staff"}")
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedUserId) }) {
                Text("Apply Link")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddSkillDialog(
    employeeProfileId: Long,
    categories: List<MaintenanceCategory>,
    onDismiss: () -> Unit,
    onConfirm: (AddEmployeeSkillInput) -> Unit
) {
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var skillCode by remember { mutableStateOf("") }
    var skillName by remember { mutableStateOf("") }
    var proficiency by remember { mutableStateOf(SkillProficiencyLevel.INTERMEDIATE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Employee Skill") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Link to Maintenance Category (Optional)",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { selectedCategoryId = null },
                        label = { Text("General / Non-Trade") }
                    )
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.categoryId,
                            onClick = {
                                selectedCategoryId = cat.categoryId
                                if (skillCode.isBlank()) {
                                    skillCode = "MAINT_${cat.code}"
                                }
                                if (skillName.isBlank()) {
                                    skillName = cat.name
                                }
                            },
                            label = { Text(cat.name) }
                        )
                    }
                }
                MsmpTextField(
                    value = skillCode,
                    onValueChange = { skillCode = it.uppercase() },
                    label = "Skill Code",
                    placeholder = "e.g., MAINT_WATER",
                    leadingIcon = null
                )
                MsmpTextField(
                    value = skillName,
                    onValueChange = { skillName = it },
                    label = "Skill Name",
                    leadingIcon = null
                )
                Text("Proficiency Level", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SkillProficiencyLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = proficiency == lvl,
                            onClick = { proficiency = lvl },
                            label = { Text(lvl.displayName) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        AddEmployeeSkillInput(
                            employeeProfileId = employeeProfileId,
                            skillCode = skillCode,
                            skillName = skillName,
                            categoryId = selectedCategoryId,
                            proficiencyLevel = proficiency
                        )
                    )
                }
            ) {
                Text("Add Skill")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddQualificationDialog(
    employeeProfileId: Long,
    onDismiss: () -> Unit,
    onConfirm: (AddEmployeeQualificationInput) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var institution by remember { mutableStateOf("") }
    var nqfLevel by remember { mutableStateOf("NQF Level 6") }
    var fieldOfStudy by remember { mutableStateOf("") }
    var completionYear by remember { mutableStateOf(LocalDate.now().year.toString()) }
    var isVerified by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Qualification") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MsmpTextField(value = title, onValueChange = { title = it }, label = "Qualification Title", leadingIcon = null)
                MsmpTextField(value = institution, onValueChange = { institution = it }, label = "Institution", leadingIcon = null)
                MsmpTextField(value = nqfLevel, onValueChange = { nqfLevel = it }, label = "NQF / Trade Level", leadingIcon = null)
                MsmpTextField(value = fieldOfStudy, onValueChange = { fieldOfStudy = it }, label = "Field of Study", leadingIcon = null)
                MsmpTextField(value = completionYear, onValueChange = { completionYear = it }, label = "Completion Year", leadingIcon = null)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isVerified, onCheckedChange = { isVerified = it })
                    Text("Verified by HR", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        AddEmployeeQualificationInput(
                            employeeProfileId = employeeProfileId,
                            qualificationTitle = title,
                            institutionName = institution,
                            nqfOrLevel = nqfLevel,
                            fieldOfStudy = fieldOfStudy,
                            completionYear = completionYear,
                            isVerified = isVerified
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCertificationDialog(
    employeeProfileId: Long,
    onDismiss: () -> Unit,
    onConfirm: (AddEmployeeCertificationInput) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var authority by remember { mutableStateOf("") }
    var certNumber by remember { mutableStateOf("") }
    var issuedDateIso by remember { mutableStateOf(LocalDate.now().toString()) }
    var expiryDateIso by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(CertificationStatus.ACTIVE) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Certification / Licence") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MsmpTextField(value = name, onValueChange = { name = it; localError = null }, label = "Certification Name", leadingIcon = null)
                MsmpTextField(value = authority, onValueChange = { authority = it; localError = null }, label = "Issuing Authority", leadingIcon = null)
                MsmpTextField(value = certNumber, onValueChange = { certNumber = it }, label = "Certificate Number (Optional)", leadingIcon = null)
                MsmpTextField(value = issuedDateIso, onValueChange = { issuedDateIso = it; localError = null }, label = "Issued Date (YYYY-MM-DD)", leadingIcon = null)
                MsmpTextField(value = expiryDateIso, onValueChange = { expiryDateIso = it; localError = null }, label = "Expiry Date (YYYY-MM-DD, Optional)", leadingIcon = null)
                localError?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.labelSmall,
                        color = ErrorRed
                    )
                }
                Text("Status", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CertificationStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.displayName) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val issuedDay = if (issuedDateIso.isBlank()) {
                        null
                    } else {
                        runCatching { LocalDate.parse(issuedDateIso.trim()).toEpochDay() }.getOrNull()
                            ?: run {
                                localError = "Use YYYY-MM-DD format for issued date."
                                return@TextButton
                            }
                    }
                    val expiryDay = if (expiryDateIso.isBlank()) {
                        null
                    } else {
                        runCatching { LocalDate.parse(expiryDateIso.trim()).toEpochDay() }.getOrNull()
                            ?: run {
                                localError = "Use YYYY-MM-DD format for expiry date."
                                return@TextButton
                            }
                    }
                    if (issuedDay != null && expiryDay != null && expiryDay < issuedDay) {
                        localError = "Expiry date cannot be earlier than issued date."
                        return@TextButton
                    }
                    onConfirm(
                        AddEmployeeCertificationInput(
                            employeeProfileId = employeeProfileId,
                            certificationName = name,
                            issuingAuthority = authority,
                            certificateNumber = certNumber.takeIf { it.isNotBlank() },
                            issuedDateEpochDay = issuedDay,
                            expiryDateEpochDay = expiryDay,
                            status = status
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
