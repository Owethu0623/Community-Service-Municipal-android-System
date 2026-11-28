package com.municipal.msmp.presentation.screens.organisation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.LinkOff
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.SupervisorAccount
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.DepartmentDirectoryItem
import com.municipal.msmp.domain.model.EmployeeEmploymentStatus
import com.municipal.msmp.domain.model.EmployeeSummaryRecord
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

@Composable
fun OrganisationPrototypeNotice(
    modifier: Modifier = Modifier,
    extraNote: String? = null
) {
    val baseMessage =
        "Seeded departments, job titles, and sample employee profiles are clearly marked as Demonstration Data. " +
            "Records are stored in local Room/SQLite on this device and do not synchronise between separate phones."
    val fullMessage = if (extraNote.isNullOrBlank()) baseMessage else "$baseMessage $extraNote"
    MsmpNoticeBanner(
        icon = Icons.Outlined.Info,
        title = "Demonstration Data & Local Prototype Scope",
        message = fullMessage,
        containerColor = AccentBlueSurface,
        contentColor = NavyPrimary,
        modifier = modifier
    )
}

@Composable
fun EmploymentStatusBadge(
    status: EmployeeEmploymentStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        EmployeeEmploymentStatus.ACTIVE -> SuccessContainer to SuccessGreen
        EmployeeEmploymentStatus.ON_LEAVE -> WarningContainer to WarningAmber
        EmployeeEmploymentStatus.SECONDED -> AccentBlueSurface to NavyPrimary
        EmployeeEmploymentStatus.SUSPENDED,
        EmployeeEmploymentStatus.TERMINATED -> ErrorContainer to ErrorRed
        EmployeeEmploymentStatus.INACTIVE -> SurfaceVariantGrey to TextSecondary
    }
    OrgTagChip(label = status.displayName, containerColor = bg, contentColor = fg, modifier = modifier)
}

@Composable
fun DepartmentStatusBadge(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (isActive) SuccessContainer else SurfaceVariantGrey
    val fg = if (isActive) SuccessGreen else TextSecondary
    OrgTagChip(
        label = if (isActive) "Active Unit" else "Inactive",
        containerColor = bg,
        contentColor = fg,
        modifier = modifier
    )
}

@Composable
fun DemonstrationBadge(
    label: String = "Demo Data",
    modifier: Modifier = Modifier
) {
    OrgTagChip(
        label = label,
        containerColor = WarningContainer,
        contentColor = WarningAmber,
        modifier = modifier
    )
}

@Composable
fun AccountLinkBadge(
    isLinked: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = if (isLinked) AccentBlueSurface else SurfaceVariantGrey
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isLinked) Icons.Outlined.Link else Icons.Outlined.LinkOff,
                contentDescription = null,
                tint = if (isLinked) NavyPrimary else TextMuted,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = if (isLinked) "Linked Account" else "HR Profile Only",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isLinked) NavyPrimary else TextSecondary
            )
        }
    }
}

@Composable
fun OrgTagChip(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = containerColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DepartmentDirectoryCard(
    department: DepartmentDirectoryItem,
    canManageDepartments: Boolean,
    onEdit: () -> Unit,
    onToggleActive: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (department.isActive) MaterialTheme.colorScheme.outlineVariant else TextMuted.copy(alpha = 0.4f)
        ),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountBalance,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = department.departmentCode,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (department.isDemonstrationData) {
                        DemonstrationBadge()
                    }
                    DepartmentStatusBadge(isActive = department.isActive)
                }
            }

            Text(
                text = department.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = department.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Staff: ${department.activeEmployeeCount} active / ${department.employeeCount} total",
                    style = MaterialTheme.typography.labelMedium,
                    color = NavyPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                department.parentDepartmentName?.let { parentName ->
                    Text(
                        text = "Reports under: $parentName",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }

            department.headEmployeeName?.let { headName ->
                val empNo = department.headEmployeeNumber?.let { " ($it)" }.orEmpty()
                Text(
                    text = "Department Manager / Head: $headName$empNo",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            if (department.officeLocation.isNotBlank() || department.contactEmail.isNotBlank()) {
                val contactText = listOf(department.officeLocation, department.contactEmail)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                Text(
                    text = contactText,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (canManageDepartments) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onEdit) {
                        Text("Edit")
                    }
                    OutlinedButton(onClick = onToggleActive) {
                        Text(if (department.isActive) "Deactivate" else "Activate")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmployeeSummaryCard(
    employee: EmployeeSummaryRecord,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Badge,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = employee.employeeNumber,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                }
                EmploymentStatusBadge(status = employee.employmentStatus)
            }

            Text(
                text = employee.fullName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = listOfNotNull(
                    employee.jobTitle,
                    employee.departmentName ?: "Unassigned Department"
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = NavyPrimary
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AccountLinkBadge(isLinked = employee.userId != null)
                OrgTagChip(
                    label = employee.employmentType.displayName,
                    containerColor = SurfaceVariantGrey,
                    contentColor = TextSecondary
                )
                if (employee.isDemonstrationData) {
                    DemonstrationBadge()
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = employee.workLocation,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (employee.supervisorName != null || employee.directReportsCount > 0) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SupervisorAccount,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    val supervisorLabel = employee.supervisorName?.let { "Reports to: $it" }
                    val reportsLabel = if (employee.directReportsCount > 0) {
                        "${employee.directReportsCount} direct report(s)"
                    } else null
                    Text(
                        text = listOfNotNull(supervisorLabel, reportsLabel).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            if (employee.skills.isNotEmpty() ||
                employee.qualificationsCount > 0 ||
                employee.certificationsCount > 0
            ) {
                Text(
                    text = "Skills: ${employee.skills.size} · Qualifications: ${employee.qualificationsCount} · Certifications: ${employee.certificationsCount}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}
