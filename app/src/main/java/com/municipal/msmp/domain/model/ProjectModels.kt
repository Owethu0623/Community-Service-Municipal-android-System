package com.municipal.msmp.domain.model

import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.Locale
import kotlin.math.abs

enum class ProjectStatus(
    val code: String,
    val displayName: String
) {
    PLANNED("PLANNED", "Planned"),
    ACTIVE("ACTIVE", "Active"),
    DELAYED("DELAYED", "Delayed"),
    ON_HOLD("ON_HOLD", "On Hold"),
    COMPLETED("COMPLETED", "Completed"),
    CANCELLED("CANCELLED", "Cancelled");

    companion object {
        fun fromCode(code: String?): ProjectStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PLANNED
    }
}

enum class ProjectPhaseStatus(
    val code: String,
    val displayName: String
) {
    PLANNED("PLANNED", "Planned"),
    IN_PROGRESS("IN_PROGRESS", "In Progress"),
    DELAYED("DELAYED", "Delayed"),
    COMPLETED("COMPLETED", "Completed");

    companion object {
        fun fromCode(code: String?): ProjectPhaseStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PLANNED
    }
}

enum class ProjectActivityStatus(
    val code: String,
    val displayName: String
) {
    PLANNED("PLANNED", "Planned"),
    IN_PROGRESS("IN_PROGRESS", "In Progress"),
    BLOCKED("BLOCKED", "Blocked"),
    COMPLETED("COMPLETED", "Completed");

    companion object {
        fun fromCode(code: String?): ProjectActivityStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PLANNED
    }
}

enum class ProjectMilestoneStatus(
    val code: String,
    val displayName: String
) {
    PENDING("PENDING", "Pending"),
    IN_PROGRESS("IN_PROGRESS", "In Progress"),
    ACHIEVED("ACHIEVED", "Achieved"),
    MISSED("MISSED", "Missed / Overdue");

    companion object {
        fun fromCode(code: String?): ProjectMilestoneStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PENDING
    }
}

enum class ProjectRiskSeverity(
    val code: String,
    val displayName: String
) {
    LOW("LOW", "Low"),
    MEDIUM("MEDIUM", "Medium"),
    HIGH("HIGH", "High"),
    CRITICAL("CRITICAL", "Critical");

    companion object {
        fun fromCode(code: String?): ProjectRiskSeverity =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MEDIUM
    }
}

enum class ProjectRiskLikelihood(
    val code: String,
    val displayName: String
) {
    LOW("LOW", "Low"),
    MEDIUM("MEDIUM", "Medium"),
    HIGH("HIGH", "High");

    companion object {
        fun fromCode(code: String?): ProjectRiskLikelihood =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MEDIUM
    }
}

enum class ProjectRiskStatus(
    val code: String,
    val displayName: String
) {
    OPEN("OPEN", "Open"),
    MITIGATING("MITIGATING", "Mitigating"),
    ESCALATED("ESCALATED", "Escalated"),
    CLOSED("CLOSED", "Closed");

    companion object {
        fun fromCode(code: String?): ProjectRiskStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OPEN
    }
}

enum class ProjectExpenditureCategory(
    val code: String,
    val displayName: String
) {
    CONTRACTOR_CLAIM("CONTRACTOR_CLAIM", "Contractor Claim"),
    MATERIALS("MATERIALS", "Construction Materials"),
    EQUIPMENT_HIRE("EQUIPMENT_HIRE", "Plant & Equipment Hire"),
    CONSULTING("CONSULTING", "Engineering / Consulting"),
    UTILITY_RELOCATION("UTILITY_RELOCATION", "Utility Relocation"),
    CONTINGENCY("CONTINGENCY", "Approved Contingency");

    companion object {
        fun fromCode(code: String?): ProjectExpenditureCategory =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MATERIALS
    }
}

enum class ProjectAttachmentCategory(
    val code: String,
    val displayName: String
) {
    SITE_PHOTO("SITE_PHOTO", "Site Photograph"),
    PROGRESS_EVIDENCE("PROGRESS_EVIDENCE", "Progress Evidence Document"),
    PLAN_SPEC("PLAN_SPEC", "Engineering Plan / Spec"),
    CONTRACT_CONFIDENTIAL("CONTRACT_CONFIDENTIAL", "Confidential Contract / Bid"),
    RISK_EVIDENCE("RISK_EVIDENCE", "Risk / Delay Evidence");

    companion object {
        fun fromCode(code: String?): ProjectAttachmentCategory =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PROGRESS_EVIDENCE
    }
}

enum class ProjectTeamRole(
    val code: String,
    val displayName: String
) {
    PROJECT_MANAGER("PROJECT_MANAGER", "Project Manager"),
    SITE_SUPERVISOR("SITE_SUPERVISOR", "Site Supervisor"),
    FIELD_ENGINEER("FIELD_ENGINEER", "Field Engineer / Technician"),
    FINANCE_CONTROLLER("FINANCE_CONTROLLER", "Finance Controller"),
    COMPLIANCE_LIAISON("COMPLIANCE_LIAISON", "Compliance Liaison");

    companion object {
        fun fromCode(code: String?): ProjectTeamRole =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FIELD_ENGINEER
    }
}

enum class ProjectRegisterFilter(val displayName: String) {
    ALL("All"),
    PLANNED("Planned"),
    ACTIVE("Active"),
    DELAYED("Delayed / Overdue"),
    NEEDS_ATTENTION("Needs Attention"),
    COMPLETED("Completed")
}

data class ProjectDepartmentOption(
    val departmentId: Long,
    val departmentCode: String,
    val name: String
)

data class ProjectUserOption(
    val userId: Long,
    val fullName: String,
    val email: String,
    val primaryRoleCode: String
)

data class ProjectWardOption(
    val wardId: Long,
    val wardCode: String,
    val wardName: String
)

data class ProjectSuburbOption(
    val suburbId: Long,
    val wardId: Long,
    val suburbName: String
)

data class ProjectBudgetCalculation(
    val approvedBudgetCents: Long,
    val allocatedBudgetCents: Long,
    val recordedExpenditureCents: Long,
    val remainingApprovedBudgetCents: Long,
    val remainingAllocatedBudgetCents: Long,
    val utilizationPercent: Int,
    val isOverAllocated: Boolean,
    val isOverExpended: Boolean
)

data class ProjectPhaseRecord(
    val phaseId: Long,
    val projectId: Long,
    val phaseOrder: Int,
    val phaseName: String,
    val objectives: String,
    val deliverables: String,
    val startDateEpochDay: Long,
    val plannedEndEpochDay: Long,
    val actualEndEpochDay: Long?,
    val status: ProjectPhaseStatus,
    val dependencyNote: String?
)

data class ProjectActivityRecord(
    val activityId: Long,
    val projectId: Long,
    val phaseId: Long,
    val phaseName: String,
    val activityCode: String,
    val title: String,
    val deliverable: String,
    val responsibleUserId: Long?,
    val responsibleName: String,
    val dependsOnActivityId: Long?,
    val dependsOnActivityLabel: String?,
    val startDateEpochDay: Long,
    val dueDateEpochDay: Long,
    val completedDateEpochDay: Long?,
    val status: ProjectActivityStatus
)

data class ProjectMilestoneRecord(
    val milestoneId: Long,
    val projectId: Long,
    val phaseId: Long?,
    val phaseName: String?,
    val title: String,
    val deliverable: String,
    val targetDateEpochDay: Long,
    val completedDateEpochDay: Long?,
    val responsibleUserId: Long?,
    val responsibleName: String,
    val status: ProjectMilestoneStatus,
    val isOverdue: Boolean,
    val isPublicVisible: Boolean,
    val verificationNotes: String?
)

data class ProjectProgressUpdateRecord(
    val updateId: Long,
    val projectId: Long,
    val recordedByUserId: Long,
    val recordedByName: String,
    val previousProgressPercentage: Int,
    val newProgressPercentage: Int,
    val summary: String,
    val challengesOrDelays: String?,
    val correctiveAction: String?,
    val delayDaysReported: Int,
    val isSignificantUpdate: Boolean,
    val hasEvidenceAttached: Boolean,
    val isPublicVisible: Boolean,
    val recordedAtEpochMillis: Long
)

data class ProjectRiskRecord(
    val riskId: Long,
    val projectId: Long,
    val title: String,
    val description: String,
    val severity: ProjectRiskSeverity,
    val likelihood: ProjectRiskLikelihood,
    val mitigationPlan: String,
    val correctiveAction: String?,
    val ownerUserId: Long?,
    val ownerName: String,
    val status: ProjectRiskStatus,
    val identifiedEpochDay: Long,
    val resolvedEpochDay: Long?
)

data class ProjectBudgetRecord(
    val budgetId: Long,
    val projectId: Long,
    val fiscalYear: String,
    val fundingSource: String,
    val costCentreCode: String,
    val approvedAmountCents: Long,
    val allocatedAmountCents: Long,
    val notes: String?,
    val approvedByName: String?,
    val approvedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)

data class ProjectExpenditureRecord(
    val expenditureId: Long,
    val projectId: Long,
    val projectReference: String,
    val projectTitle: String,
    val budgetId: Long?,
    val expenditureReference: String,
    val category: ProjectExpenditureCategory,
    val description: String,
    val vendorOrPayee: String,
    val amountCents: Long,
    val incurredEpochDay: Long,
    val recordedByUserId: Long,
    val recordedByName: String,
    val financeAuditId: Long?,
    val linkedFinanceReference: String?,
    val approvalNotes: String?,
    val recordedAtEpochMillis: Long
)

data class ProjectAttachmentRecord(
    val attachmentId: Long,
    val projectId: Long,
    val progressUpdateId: Long?,
    val attachmentCategory: ProjectAttachmentCategory,
    val title: String,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val isConfidential: Boolean,
    val isPublicVisible: Boolean,
    val uploadedByName: String?,
    val uploadedAtEpochMillis: Long
)

data class ProjectAssignmentRecord(
    val assignmentId: Long,
    val projectId: Long,
    val employeeUserId: Long,
    val employeeName: String,
    val projectRole: ProjectTeamRole,
    val responsibilities: String,
    val isActive: Boolean,
    val assignedEpochDay: Long,
    val endedEpochDay: Long?
)

data class MunicipalProjectSummary(
    val projectId: Long,
    val projectReference: String,
    val title: String,
    val description: String,
    val objectives: String,
    val departmentId: Long,
    val departmentName: String,
    val projectManagerUserId: Long,
    val projectManagerName: String,
    val locationSummary: String,
    val wardId: Long?,
    val wardName: String?,
    val suburbId: Long?,
    val suburbName: String?,
    val startDateEpochDay: Long,
    val plannedCompletionEpochDay: Long,
    val actualCompletionEpochDay: Long?,
    val status: ProjectStatus,
    val isEffectivelyDelayed: Boolean,
    val delayReasonSummary: String?,
    val needsAttention: Boolean,
    val attentionReasons: List<String>,
    val progressPercentage: Int,
    val budgetSummary: ProjectBudgetCalculation,
    val openRisksCount: Int,
    val highOrCriticalRisksCount: Int,
    val totalMilestonesCount: Int,
    val achievedMilestonesCount: Int,
    val missedOrOverdueMilestonesCount: Int,
    val isPublishedToCitizens: Boolean,
    val isDemonstrationData: Boolean,
    val updatedAtEpochMillis: Long
)

data class MunicipalProjectDetail(
    val summary: MunicipalProjectSummary,
    val publicSummary: String?,
    val publicLocationLabel: String?,
    val phases: List<ProjectPhaseRecord>,
    val activities: List<ProjectActivityRecord>,
    val milestones: List<ProjectMilestoneRecord>,
    val progressUpdates: List<ProjectProgressUpdateRecord>,
    val risks: List<ProjectRiskRecord>,
    val budgets: List<ProjectBudgetRecord>,
    val expenditures: List<ProjectExpenditureRecord>,
    val attachments: List<ProjectAttachmentRecord>,
    val assignments: List<ProjectAssignmentRecord>
)

data class PublicProjectMilestoneItem(
    val title: String,
    val deliverable: String,
    val targetDateEpochDay: Long,
    val completedDateEpochDay: Long?,
    val status: ProjectMilestoneStatus
)

data class PublicProjectUpdateItem(
    val progressPercentage: Int,
    val summary: String,
    val recordedAtEpochMillis: Long
)

data class PublicProjectAttachmentItem(
    val attachmentId: Long,
    val title: String,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val attachmentCategory: ProjectAttachmentCategory,
    val uploadedAtEpochMillis: Long
)

/**
 * Strictly sanitized citizen-facing projection.
 * Deliberately excludes budgets, expenditures, vendors, confidential contracts, and internal risks.
 */
data class PublicMunicipalProjectRecord(
    val projectId: Long,
    val projectReference: String,
    val title: String,
    val publicDescription: String,
    val departmentName: String,
    val publicLocation: String,
    val wardName: String?,
    val suburbName: String?,
    val status: ProjectStatus,
    val isDelayed: Boolean,
    val progressPercentage: Int,
    val plannedCompletionEpochDay: Long,
    val actualCompletionEpochDay: Long?,
    val publicMilestones: List<PublicProjectMilestoneItem>,
    val publicUpdates: List<PublicProjectUpdateItem>,
    val publicAttachments: List<PublicProjectAttachmentItem>,
    val isDemonstrationData: Boolean,
    val updatedAtEpochMillis: Long
)

data class ProjectDashboardSummary(
    val totalProjects: Int = 0,
    val plannedProjects: Int = 0,
    val activeProjects: Int = 0,
    val completedProjects: Int = 0,
    val delayedProjects: Int = 0,
    val onHoldProjects: Int = 0,
    val projectsNeedingAttention: Int = 0,
    val publishedCitizenProjects: Int = 0,
    val totalApprovedBudgetCents: Long = 0L,
    val totalAllocatedBudgetCents: Long = 0L,
    val totalRecordedExpenditureCents: Long = 0L,
    val totalRemainingBudgetCents: Long = 0L,
    val openHighCriticalRisksCount: Int = 0
)

data class ProjectFinancialPortfolioSummary(
    val projects: List<MunicipalProjectSummary> = emptyList(),
    val allExpenditures: List<ProjectExpenditureRecord> = emptyList(),
    val batch9FinanceAuditCount: Int = 0,
    val totalApprovedBudgetCents: Long = 0L,
    val totalAllocatedBudgetCents: Long = 0L,
    val totalRecordedExpenditureCents: Long = 0L,
    val totalRemainingBudgetCents: Long = 0L
)

data class SaveProjectInput(
    val projectId: Long? = null,
    val projectReference: String,
    val title: String,
    val description: String,
    val objectives: String,
    val departmentId: Long,
    val projectManagerUserId: Long,
    val locationSummary: String,
    val wardId: Long? = null,
    val suburbId: Long? = null,
    val startDateEpochDay: Long,
    val plannedCompletionEpochDay: Long,
    val actualCompletionEpochDay: Long? = null,
    val approvedBudgetCents: Long,
    val allocatedBudgetCents: Long,
    val status: ProjectStatus,
    val isPublishedToCitizens: Boolean = false,
    val publicSummary: String? = null,
    val publicLocationLabel: String? = null
)

data class AddProjectPhaseInput(
    val projectId: Long,
    val phaseOrder: Int,
    val phaseName: String,
    val objectives: String,
    val deliverables: String,
    val startDateEpochDay: Long,
    val plannedEndEpochDay: Long,
    val dependencyNote: String? = null
)

data class AddProjectActivityInput(
    val projectId: Long,
    val phaseId: Long,
    val activityCode: String,
    val title: String,
    val deliverable: String,
    val responsibleUserId: Long? = null,
    val dependsOnActivityId: Long? = null,
    val startDateEpochDay: Long,
    val dueDateEpochDay: Long
)

data class AddProjectMilestoneInput(
    val projectId: Long,
    val phaseId: Long? = null,
    val title: String,
    val deliverable: String,
    val targetDateEpochDay: Long,
    val responsibleUserId: Long? = null,
    val isPublicVisible: Boolean = true
)

data class StagedProjectAttachmentInput(
    val attachmentCategory: ProjectAttachmentCategory,
    val title: String,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val isConfidential: Boolean = false,
    val isPublicVisible: Boolean = false
)

data class RecordProjectProgressInput(
    val projectId: Long,
    val newProgressPercentage: Int,
    val summary: String,
    val challengesOrDelays: String? = null,
    val correctiveAction: String? = null,
    val delayDaysReported: Int = 0,
    val markAsDelayed: Boolean = false,
    val markAsCompleted: Boolean = false,
    val allowBackwardCorrection: Boolean = false,
    val isPublicVisible: Boolean = false,
    val stagedAttachments: List<StagedProjectAttachmentInput> = emptyList(),
    val linkedExistingEvidenceIds: List<Long> = emptyList()
)

data class SaveProjectRiskInput(
    val riskId: Long? = null,
    val projectId: Long,
    val title: String,
    val description: String,
    val severity: ProjectRiskSeverity,
    val likelihood: ProjectRiskLikelihood,
    val mitigationPlan: String,
    val correctiveAction: String? = null,
    val ownerUserId: Long? = null,
    val status: ProjectRiskStatus = ProjectRiskStatus.OPEN
)

data class SaveProjectBudgetInput(
    val projectId: Long,
    val fiscalYear: String,
    val fundingSource: String,
    val costCentreCode: String,
    val approvedAmountCents: Long,
    val allocatedAmountCents: Long,
    val notes: String? = null
)

data class RecordProjectExpenditureInput(
    val projectId: Long,
    val budgetId: Long? = null,
    val expenditureReference: String? = null,
    val category: ProjectExpenditureCategory,
    val description: String,
    val vendorOrPayee: String,
    val amountCents: Long,
    val incurredEpochDay: Long = LocalDate.now().toEpochDay(),
    val approvalNotes: String? = null
)

data class AddProjectAssignmentInput(
    val projectId: Long,
    val employeeUserId: Long,
    val projectRole: ProjectTeamRole,
    val responsibilities: String
)

sealed interface ProjectActionResult {
    data class Success(
        val message: String,
        val recordId: Long = 0L
    ) : ProjectActionResult

    data class Failure(
        val message: String
    ) : ProjectActionResult
}

object ProjectPolicy {

    const val SIGNIFICANT_PROGRESS_DELTA_THRESHOLD = 15

    private val VIEW_PROJECTS_ROLES = UserRoleType.entries
        .filter { it.isEmployeeRole && it != UserRoleType.SYSTEM_ADMINISTRATOR }
        .toSet()

    private val MANAGE_REGISTER_AND_PLANNING_ROLES = setOf(
        UserRoleType.PROJECT_MANAGER,
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER
    )

    private val RECORD_PROGRESS_ROLES = setOf(
        UserRoleType.PROJECT_MANAGER,
        UserRoleType.SUPERVISOR,
        UserRoleType.TECHNICIAN,
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER
    )

    private val MONITORING_AND_RISK_ROLES = setOf(
        UserRoleType.PROJECT_MANAGER,
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.COMPLIANCE_OFFICER
    )

    private val MANAGE_FINANCIALS_ROLES = setOf(
        UserRoleType.PROJECT_MANAGER,
        UserRoleType.FINANCE_OFFICER,
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER
    )

    private val VIEW_INTERNAL_FINANCIALS_ROLES = setOf(
        UserRoleType.PROJECT_MANAGER,
        UserRoleType.FINANCE_OFFICER,
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.AUDITOR,
        UserRoleType.COMPLIANCE_OFFICER,
        UserRoleType.PROCUREMENT_OFFICER
    )

    fun canViewProjects(roles: Set<UserRoleType>): Boolean =
        roles.any { it in VIEW_PROJECTS_ROLES }

    fun canManageRegisterAndPlanning(roles: Set<UserRoleType>): Boolean =
        roles.any { it in MANAGE_REGISTER_AND_PLANNING_ROLES }

    fun canRecordProgress(roles: Set<UserRoleType>): Boolean =
        roles.any { it in RECORD_PROGRESS_ROLES }

    fun canMonitorAndManageRisks(roles: Set<UserRoleType>): Boolean =
        roles.any { it in MONITORING_AND_RISK_ROLES }

    fun canManageFinancials(roles: Set<UserRoleType>): Boolean =
        roles.any { it in MANAGE_FINANCIALS_ROLES }

    fun canViewInternalFinancials(roles: Set<UserRoleType>): Boolean =
        roles.any { it in VIEW_INTERNAL_FINANCIALS_ROLES }

    fun canPublishToCitizens(roles: Set<UserRoleType>): Boolean =
        roles.any { it in MANAGE_REGISTER_AND_PLANNING_ROLES }

    fun calculateBudget(
        approvedBudgetCents: Long,
        allocatedBudgetCents: Long,
        recordedExpendituresCents: List<Long>
    ): ProjectBudgetCalculation {
        val safeApproved = approvedBudgetCents.coerceAtLeast(0L)
        val safeAllocated = allocatedBudgetCents.coerceAtLeast(0L)
        val spent = recordedExpendituresCents.filter { it > 0L }.sum()
        val remainingApproved = safeApproved - spent
        val remainingAllocated = safeAllocated - spent
        val utilPct = if (safeApproved > 0L) {
            ((spent.toDouble() / safeApproved.toDouble()) * 100.0).toInt().coerceAtLeast(0)
        } else {
            0
        }
        return ProjectBudgetCalculation(
            approvedBudgetCents = safeApproved,
            allocatedBudgetCents = safeAllocated,
            recordedExpenditureCents = spent,
            remainingApprovedBudgetCents = remainingApproved,
            remainingAllocatedBudgetCents = remainingAllocated,
            utilizationPercent = utilPct,
            isOverAllocated = safeAllocated > safeApproved,
            isOverExpended = spent > safeApproved
        )
    }

    fun isMilestoneOverdue(
        status: ProjectMilestoneStatus,
        targetDateEpochDay: Long,
        todayEpochDay: Long
    ): Boolean = status != ProjectMilestoneStatus.ACHIEVED &&
        (status == ProjectMilestoneStatus.MISSED || todayEpochDay > targetDateEpochDay)

    fun detectDelay(
        status: ProjectStatus,
        plannedCompletionEpochDay: Long,
        todayEpochDay: Long,
        overdueMilestonesCount: Int,
        latestDelayDaysReported: Int
    ): Pair<Boolean, String?> {
        if (status == ProjectStatus.COMPLETED || status == ProjectStatus.CANCELLED) {
            return false to null
        }
        val reasons = mutableListOf<String>()
        if (status == ProjectStatus.DELAYED) {
            reasons += "Flagged Delayed"
        }
        if (todayEpochDay > plannedCompletionEpochDay) {
            val daysPast = todayEpochDay - plannedCompletionEpochDay
            reasons += "${daysPast}d past planned completion"
        }
        if (overdueMilestonesCount > 0) {
            reasons += "$overdueMilestonesCount overdue milestone(s)"
        }
        if (latestDelayDaysReported > 0) {
            reasons += "${latestDelayDaysReported}d delay reported"
        }
        return reasons.isNotEmpty() to reasons.takeIf { it.isNotEmpty() }?.joinToString(" · ")
    }

    fun isSignificantProgressUpdate(
        previousProgress: Int,
        newProgress: Int,
        delayDaysReported: Int,
        markAsDelayed: Boolean,
        markAsCompleted: Boolean
    ): Boolean {
        val delta = abs(newProgress - previousProgress)
        return delta >= SIGNIFICANT_PROGRESS_DELTA_THRESHOLD ||
            delayDaysReported > 0 ||
            markAsDelayed ||
            markAsCompleted ||
            newProgress == 100
    }

    fun formatCurrencyCents(cents: Long): String {
        val rands = cents / 100.0
        return String.format(Locale.US, "R %.2f", rands)
    }

    fun parseIsoDateEpochDay(raw: String?): Long? {
        val cleaned = raw?.trim().orEmpty()
        if (cleaned.isEmpty()) return null
        return try {
            LocalDate.parse(cleaned).toEpochDay()
        } catch (_: DateTimeParseException) {
            null
        }
    }

    fun parseCurrencyRandsToCents(raw: String?): Long? {
        val cleaned = raw?.trim()?.replace(",", "").orEmpty()
        if (cleaned.isEmpty()) return null
        val parsed = cleaned.toDoubleOrNull() ?: return null
        if (parsed.isNaN() || parsed.isInfinite() || parsed < 0.0) return null
        return kotlin.math.round(parsed * 100.0).toLong()
    }
}
