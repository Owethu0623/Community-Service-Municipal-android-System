package com.municipal.msmp.domain.model

import com.municipal.msmp.data.local.entity.WorkShiftEntity
import com.municipal.msmp.data.local.entity.WorkforceAvailabilityEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class WorkShiftStatus(val code: String, val displayLabel: String) {
    SCHEDULED("SCHEDULED", "Scheduled"),
    IN_PROGRESS("IN_PROGRESS", "In Progress"),
    COMPLETED("COMPLETED", "Completed"),
    CANCELLED("CANCELLED", "Cancelled");

    val isActiveShift: Boolean
        get() = this != CANCELLED

    companion object {
        fun fromCode(code: String?): WorkShiftStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SCHEDULED
    }
}

enum class ShiftAssignmentStatus(val code: String, val displayLabel: String) {
    SCHEDULED("SCHEDULED", "Scheduled"),
    ACKNOWLEDGED("ACKNOWLEDGED", "Acknowledged"),
    ON_DUTY("ON_DUTY", "On Duty"),
    COMPLETED("COMPLETED", "Completed"),
    DECLINED("DECLINED", "Declined"),
    CANCELLED("CANCELLED", "Cancelled");

    val occupiesTimeSlot: Boolean
        get() = this != CANCELLED && this != DECLINED

    companion object {
        fun fromCode(code: String?): ShiftAssignmentStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SCHEDULED
    }
}

enum class ShiftCrewRole(val code: String, val displayLabel: String) {
    SUPERVISOR("SUPERVISOR", "Shift Supervisor"),
    LEAD_TECHNICIAN("LEAD_TECHNICIAN", "Lead Technician"),
    CREW_MEMBER("CREW_MEMBER", "Field Crew Member"),
    DRIVER_OPERATOR("DRIVER_OPERATOR", "Driver / Equipment Operator"),
    INSPECTOR("INSPECTOR", "Field Inspector");

    companion object {
        fun fromCode(code: String?): ShiftCrewRole =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: CREW_MEMBER
    }
}

enum class AttendanceStatus(val code: String, val displayLabel: String) {
    CLOCKED_IN("CLOCKED_IN", "Clocked In (On Duty)"),
    PRESENT("PRESENT", "Present (On Duty)"),
    CLOCKED_OUT("CLOCKED_OUT", "Clocked Out"),
    LATE("LATE", "Late Arrival"),
    ABSENT("ABSENT", "Unscheduled Absent"),
    APPROVED_ABSENCE("APPROVED_ABSENCE", "Approved Absence");

    val isOnDuty: Boolean
        get() = this == CLOCKED_IN || this == PRESENT

    val requiresReasonNote: Boolean
        get() = this == LATE || this == ABSENT || this == APPROVED_ABSENCE

    companion object {
        fun fromCode(code: String?): AttendanceStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PRESENT
    }
}

enum class AvailabilityType(val code: String, val displayLabel: String, val blocksShiftAssignment: Boolean) {
    AVAILABLE("AVAILABLE", "Available / Standby", false),
    APPROVED_LEAVE("APPROVED_LEAVE", "Annual / Planned Leave", true),
    SICK_LEAVE("SICK_LEAVE", "Sick / Medical Absence", true),
    TRAINING("TRAINING", "Safety / Technical Training", true),
    STAND_DOWN("STAND_DOWN", "Operational Stand-Down", true),
    UNAVAILABLE("UNAVAILABLE", "Unavailable", true);

    companion object {
        fun fromCode(code: String?): AvailabilityType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: AVAILABLE
    }
}

enum class AvailabilityApprovalStatus(val code: String, val displayLabel: String) {
    PENDING("PENDING", "Pending Manager Approval"),
    APPROVED("APPROVED", "Approved"),
    REJECTED("REJECTED", "Rejected");

    companion object {
        fun fromCode(code: String?): AvailabilityApprovalStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PENDING
    }
}

enum class FieldTaskPriority(val code: String, val displayLabel: String, val sortWeight: Int) {
    URGENT("URGENT", "Urgent", 4),
    HIGH("HIGH", "High", 3),
    MEDIUM("MEDIUM", "Medium", 2),
    LOW("LOW", "Low", 1);

    companion object {
        fun fromCode(code: String?): FieldTaskPriority =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MEDIUM
    }
}

enum class FieldTaskCategory(val code: String, val displayLabel: String) {
    FIELD_INSPECTION("FIELD_INSPECTION", "Field Inspection"),
    PREVENTIVE_SERVICE("PREVENTIVE_SERVICE", "Preventive Servicing"),
    UTILITY_REPAIR("UTILITY_REPAIR", "Utility / Corridor Operations"),
    SAFETY_SWEEP("SAFETY_SWEEP", "Safety & Compliance Check"),
    METER_AUDIT("METER_AUDIT", "Meter / Zone Audit"),
    INFRASTRUCTURE_CHECK("INFRASTRUCTURE_CHECK", "Infrastructure Inspection");

    companion object {
        fun fromCode(code: String?): FieldTaskCategory =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FIELD_INSPECTION
    }
}

enum class FieldTaskStatus(val code: String, val displayLabel: String) {
    UNASSIGNED("UNASSIGNED", "Unassigned"),
    ASSIGNED("ASSIGNED", "Assigned"),
    ACKNOWLEDGED("ACKNOWLEDGED", "Acknowledged"),
    IN_PROGRESS("IN_PROGRESS", "In Progress"),
    COMPLETION_SUBMITTED("COMPLETION_SUBMITTED", "Completion Submitted"),
    APPROVED_COMPLETED("APPROVED_COMPLETED", "Approved & Completed"),
    REWORK_REQUIRED("REWORK_REQUIRED", "Rework Required"),
    CANCELLED("CANCELLED", "Cancelled");

    val isTerminal: Boolean
        get() = this == APPROVED_COMPLETED || this == CANCELLED

    val isActiveWork: Boolean
        get() = this == ASSIGNED || this == ACKNOWLEDGED || this == IN_PROGRESS || this == REWORK_REQUIRED

    val isEligibleForReassignment: Boolean
        get() = this == UNASSIGNED || this == ASSIGNED || this == ACKNOWLEDGED ||
            this == IN_PROGRESS || this == REWORK_REQUIRED

    companion object {
        fun fromCode(code: String?): FieldTaskStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: UNASSIGNED
    }
}

enum class FieldTaskUpdateType(val code: String, val displayLabel: String) {
    ACKNOWLEDGED("ACKNOWLEDGED", "Assignment Acknowledged"),
    STARTED("STARTED", "Work Started"),
    PROGRESS_UPDATE("PROGRESS_UPDATE", "Progress Update"),
    MATERIALS_LOGGED("MATERIALS_LOGGED", "Materials Recorded"),
    COMPLETION_SUBMITTED("COMPLETION_SUBMITTED", "Completion Report Submitted"),
    SUPERVISOR_NOTE("SUPERVISOR_NOTE", "Supervisor Review Note"),
    REASSIGNED("REASSIGNED", "Task Reassigned"),
    APPROVED("APPROVED", "Completion Approved"),
    REWORK_REQUESTED("REWORK_REQUESTED", "Returned for Rework");

    companion object {
        fun fromCode(code: String?): FieldTaskUpdateType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PROGRESS_UPDATE
    }
}

enum class FieldTaskEvidenceType(val code: String, val displayLabel: String) {
    BEFORE_PHOTO("BEFORE_PHOTO", "Before Work Photo"),
    PROGRESS_PHOTO("PROGRESS_PHOTO", "In-Progress Photo"),
    AFTER_PHOTO("AFTER_PHOTO", "After Completion Photo"),
    SIMULATED_SITE_PHOTO("SIMULATED_SITE_PHOTO", "Simulated Site Photo (Prototype)"),
    FIELD_REPORT_DOC("FIELD_REPORT_DOC", "Field Inspection Document");

    companion object {
        fun fromCode(code: String?): FieldTaskEvidenceType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PROGRESS_PHOTO
    }
}

object WorkforceSchedulingPolicy {

    const val MIN_SHIFT_DURATION_MINUTES = 30
    const val MAX_MINUTES_OF_DAY = 24 * 60

    private val EMPLOYEE_WORKFORCE_ACCESS_ROLES = setOf(
        UserRoleType.TECHNICIAN.roleCode,
        UserRoleType.SUPERVISOR.roleCode,
        UserRoleType.ADMINISTRATOR.roleCode,
        UserRoleType.DEPARTMENT_MANAGER.roleCode,
        UserRoleType.HR_OFFICER.roleCode,
        UserRoleType.PROJECT_MANAGER.roleCode,
        UserRoleType.FLEET_OFFICER.roleCode,
        UserRoleType.STORES_OFFICER.roleCode,
        UserRoleType.COMPLIANCE_OFFICER.roleCode,
        UserRoleType.AUDITOR.roleCode
    )

    private val SHIFT_AND_ABSENCE_MANAGEMENT_ROLES = setOf(
        UserRoleType.DEPARTMENT_MANAGER.roleCode,
        UserRoleType.SUPERVISOR.roleCode,
        UserRoleType.ADMINISTRATOR.roleCode,
        UserRoleType.HR_OFFICER.roleCode
    )

    private val FIELD_SUPERVISION_AND_DISPATCH_ROLES = setOf(
        UserRoleType.DEPARTMENT_MANAGER.roleCode,
        UserRoleType.SUPERVISOR.roleCode,
        UserRoleType.ADMINISTRATOR.roleCode,
        UserRoleType.PROJECT_MANAGER.roleCode
    )

    private val ATTENDANCE_ADMIN_ROLES = setOf(
        UserRoleType.DEPARTMENT_MANAGER.roleCode,
        UserRoleType.SUPERVISOR.roleCode,
        UserRoleType.ADMINISTRATOR.roleCode,
        UserRoleType.HR_OFFICER.roleCode
    )

    fun canAccessWorkforceModule(roleCode: String?): Boolean =
        roleCode != null && EMPLOYEE_WORKFORCE_ACCESS_ROLES.any { it.equals(roleCode, ignoreCase = true) }

    fun canManageShiftsAndAbsences(roleCode: String?): Boolean =
        roleCode != null && SHIFT_AND_ABSENCE_MANAGEMENT_ROLES.any { it.equals(roleCode, ignoreCase = true) }

    fun canManageAndSuperviseFieldTasks(roleCode: String?): Boolean =
        roleCode != null && FIELD_SUPERVISION_AND_DISPATCH_ROLES.any { it.equals(roleCode, ignoreCase = true) }

    fun canRecordAttendanceForOthers(roleCode: String?): Boolean =
        roleCode != null && ATTENDANCE_ADMIN_ROLES.any { it.equals(roleCode, ignoreCase = true) }

    fun isValidShiftWindow(startMinutesOfDay: Int, endMinutesOfDay: Int): Boolean {
        if (startMinutesOfDay !in 0 until MAX_MINUTES_OF_DAY) return false
        if (endMinutesOfDay !in 1..MAX_MINUTES_OF_DAY) return false
        return (endMinutesOfDay - startMinutesOfDay) >= MIN_SHIFT_DURATION_MINUTES
    }

    fun doTimeWindowsOverlap(
        startA: Int,
        endA: Int,
        startB: Int,
        endB: Int
    ): Boolean = startA < endB && startB < endA

    fun findConflictingShift(
        targetDateEpochDay: Long,
        targetStartMinutes: Int,
        targetEndMinutes: Int,
        existingActiveShifts: List<WorkShiftEntity>
    ): WorkShiftEntity? = existingActiveShifts.firstOrNull { existing ->
        existing.shiftStatus != WorkShiftStatus.CANCELLED.code &&
            existing.shiftDateEpochDay == targetDateEpochDay &&
            doTimeWindowsOverlap(
                targetStartMinutes,
                targetEndMinutes,
                existing.startMinutesOfDay,
                existing.endMinutesOfDay
            )
    }

    fun findBlockingAbsence(
        targetDateEpochDay: Long,
        availabilityRecords: List<WorkforceAvailabilityEntity>
    ): WorkforceAvailabilityEntity? = availabilityRecords.firstOrNull { record ->
        record.approvalStatus.equals(AvailabilityApprovalStatus.APPROVED.code, ignoreCase = true) &&
            AvailabilityType.fromCode(record.availabilityType).blocksShiftAssignment &&
            targetDateEpochDay in record.startDateEpochDay..record.endDateEpochDay
    }

    fun validateShiftInput(
        title: String,
        locationName: String,
        startMinutesOfDay: Int,
        endMinutesOfDay: Int
    ): String? {
        if (title.trim().length < 3) {
            return "Shift title must be at least 3 characters."
        }
        if (locationName.trim().length < 2) {
            return "Shift location or depot must be specified."
        }
        if (!isValidShiftWindow(startMinutesOfDay, endMinutesOfDay)) {
            return "Shift end time must be at least $MIN_SHIFT_DURATION_MINUTES minutes after start time within the same calendar day (00:00–24:00)."
        }
        return null
    }

    fun validateAttendanceEntry(
        status: AttendanceStatus,
        clockInEpochMillis: Long?,
        clockOutEpochMillis: Long?,
        reasonNote: String
    ): String? {
        if (clockInEpochMillis != null && clockOutEpochMillis != null && clockOutEpochMillis < clockInEpochMillis) {
            return "Clock-out time cannot be earlier than clock-in time."
        }
        if ((status == AttendanceStatus.CLOCKED_IN || status == AttendanceStatus.PRESENT) && clockInEpochMillis == null) {
            return "Clock-in timestamp is required when marking an employee Present or Clocked In."
        }
        if (status == AttendanceStatus.CLOCKED_OUT && (clockInEpochMillis == null || clockOutEpochMillis == null)) {
            return "Both clock-in and clock-out timestamps are required for a Clocked Out attendance entry."
        }
        if (status.requiresReasonNote && reasonNote.trim().length < 5) {
            return "Please provide an absence or lateness reason (minimum 5 characters)."
        }
        return null
    }

    fun validateAvailabilityRange(
        startDateEpochDay: Long,
        endDateEpochDay: Long,
        reason: String
    ): String? {
        if (endDateEpochDay < startDateEpochDay) {
            return "End date cannot be earlier than start date."
        }
        if (reason.trim().length < 5) {
            return "Please enter a clear reason or training/leave note (minimum 5 characters)."
        }
        return null
    }

    fun isFieldTaskOverdue(
        status: FieldTaskStatus,
        dueDateEpochDay: Long,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): Boolean = !status.isTerminal && dueDateEpochDay < todayEpochDay

    fun canEmployeeOperateTask(
        actorUserId: Long,
        actorRoleCode: String?,
        activeAssignedEmployeeUserIds: Set<Long>
    ): Boolean {
        if (activeAssignedEmployeeUserIds.contains(actorUserId)) return true
        return canManageAndSuperviseFieldTasks(actorRoleCode)
    }

    fun validateSupervisorApproval(
        supervisorUserId: Long,
        supervisorRoleCode: String?,
        latestSubmitterUserId: Long?
    ): String? {
        if (!canManageAndSuperviseFieldTasks(supervisorRoleCode)) {
            return "Only Supervisors, Department Managers, Project Managers, or Administrators may approve or return field task completion reports."
        }
        if (latestSubmitterUserId != null && latestSubmitterUserId == supervisorUserId) {
            return "Independent supervision prevents self-approval of your own completion report. Another supervisor or manager must verify."
        }
        return null
    }
}

fun formatShiftMinutes(minutesOfDay: Int): String {
    val clamped = minutesOfDay.coerceIn(0, 24 * 60)
    val hrs = clamped / 60
    val mins = clamped % 60
    return String.format(Locale.US, "%02d:%02d", hrs, mins)
}

fun formatShiftTimeWindow(startMinutes: Int, endMinutes: Int): String =
    "${formatShiftMinutes(startMinutes)} – ${formatShiftMinutes(endMinutes)}"

fun formatWorkforceTimestamp(epochMillis: Long): String {
    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.US)
    return Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .format(formatter)
}

data class WorkforceDepartmentOption(
    val departmentId: Long,
    val departmentCode: String,
    val name: String
)

data class WorkforceEmployeeOption(
    val userId: Long,
    val fullName: String,
    val roleCode: String,
    val departmentId: Long?,
    val departmentName: String,
    val jobTitle: String,
    val employmentStatus: String,
    val isFieldAvailable: Boolean
)

data class ShiftAssignmentSummary(
    val shiftAssignmentId: Long,
    val shiftId: Long,
    val employeeUserId: Long,
    val employeeName: String,
    val assignedRole: ShiftCrewRole,
    val assignmentStatus: ShiftAssignmentStatus,
    val acknowledgedAtEpochMillis: Long?,
    val notes: String,
    val isDemonstrationData: Boolean,
    val assignedByName: String
)

data class WorkShiftSummary(
    val shiftId: Long,
    val shiftCode: String,
    val title: String,
    val departmentId: Long,
    val departmentName: String,
    val locationName: String,
    val shiftDateEpochDay: Long,
    val startMinutesOfDay: Int,
    val endMinutesOfDay: Int,
    val shiftStatus: WorkShiftStatus,
    val supervisorUserId: Long?,
    val supervisorName: String?,
    val notes: String,
    val isDemonstrationData: Boolean,
    val assignments: List<ShiftAssignmentSummary>,
    val updatedAtEpochMillis: Long
) {
    val timeWindowLabel: String
        get() = formatShiftTimeWindow(startMinutesOfDay, endMinutesOfDay)
}

data class EmployeeAttendanceRecord(
    val attendanceId: Long,
    val employeeUserId: Long,
    val employeeName: String,
    val shiftId: Long?,
    val shiftCode: String?,
    val shiftTitle: String?,
    val attendanceDateEpochDay: Long,
    val clockInEpochMillis: Long?,
    val clockOutEpochMillis: Long?,
    val attendanceStatus: AttendanceStatus,
    val reasonNote: String,
    val isLocalPrototypeRecord: Boolean,
    val isDemonstrationData: Boolean,
    val recordedByName: String,
    val updatedAtEpochMillis: Long
)

data class WorkforceAvailabilityRecord(
    val availabilityId: Long,
    val employeeUserId: Long,
    val employeeName: String,
    val departmentId: Long?,
    val departmentName: String?,
    val startDateEpochDay: Long,
    val endDateEpochDay: Long,
    val availabilityType: AvailabilityType,
    val approvalStatus: AvailabilityApprovalStatus,
    val reason: String,
    val approvedByName: String?,
    val approvedAtEpochMillis: Long?,
    val isDemonstrationData: Boolean
)

data class FieldTaskAssignmentSummary(
    val taskAssignmentId: Long,
    val taskId: Long,
    val employeeUserId: Long,
    val employeeName: String,
    val teamName: String,
    val assignmentRole: String,
    val assignmentStatus: String,
    val acknowledgedAtEpochMillis: Long?,
    val reassignmentReason: String?,
    val isActive: Boolean,
    val assignedByName: String,
    val assignedAtEpochMillis: Long
)

data class FieldTaskUpdateSummary(
    val taskUpdateId: Long,
    val taskId: Long,
    val updatedByUserId: Long,
    val updatedByName: String,
    val updateType: FieldTaskUpdateType,
    val progressPercentage: Int,
    val progressNote: String,
    val materialsUsedSummary: String,
    val isDemonstrationData: Boolean,
    val createdAtEpochMillis: Long
)

data class FieldTaskEvidenceSummary(
    val taskEvidenceId: Long,
    val taskId: Long,
    val evidenceType: FieldTaskEvidenceType,
    val caption: String,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val isDemonstrationData: Boolean,
    val uploadedByUserId: Long,
    val uploadedByName: String,
    val uploadedAtEpochMillis: Long
)

data class FieldTaskStatusHistorySummary(
    val historyId: Long,
    val taskId: Long,
    val previousStatus: FieldTaskStatus,
    val newStatus: FieldTaskStatus,
    val changedByName: String,
    val actorRoleCode: String,
    val changeNotes: String,
    val isDemonstrationData: Boolean,
    val changedAtEpochMillis: Long
)

data class FieldTaskSummary(
    val taskId: Long,
    val taskReference: String,
    val title: String,
    val description: String,
    val departmentId: Long,
    val departmentName: String,
    val locationDescription: String,
    val latitude: Double?,
    val longitude: Double?,
    val priority: FieldTaskPriority,
    val dueDateEpochDay: Long,
    val category: FieldTaskCategory,
    val linkedMaintenanceRequestId: Long?,
    val linkedMaintenanceReference: String?,
    val requiredTeamLabel: String,
    val status: FieldTaskStatus,
    val activeAssignedUserIds: Set<Long>,
    val activeAssignedNames: List<String>,
    val latestProgressPercentage: Int,
    val materialsUsedSummary: String?,
    val completionSummary: String?,
    val supervisorReviewNotes: String?,
    val reviewedByName: String?,
    val evidenceCount: Int,
    val updatesCount: Int,
    val isOverdue: Boolean,
    val isDemonstrationData: Boolean,
    val updatedAtEpochMillis: Long
)

data class FieldTaskDetailRecord(
    val summary: FieldTaskSummary,
    val assignments: List<FieldTaskAssignmentSummary>,
    val updates: List<FieldTaskUpdateSummary>,
    val evidenceList: List<FieldTaskEvidenceSummary>,
    val statusHistory: List<FieldTaskStatusHistorySummary>
)

data class OnDutyEmployeeItem(
    val employeeUserId: Long,
    val employeeName: String,
    val departmentName: String,
    val sourceLabel: String,
    val attendanceStatus: AttendanceStatus?,
    val shiftCode: String?
)

/**
 * Direct read-only projection of Batch 5 [MaintenanceRequestEntity] jobs so Batch 18
 * integrates maintenance work orders without duplicating them into `field_tasks`.
 */
data class IntegratedMaintenanceJobItem(
    val requestId: Long,
    val requestReference: String,
    val title: String,
    val categoryName: String,
    val departmentName: String,
    val priority: String,
    val statusCode: String,
    val assignedTechnicianUserId: Long?,
    val assignedTechnicianName: String?,
    val addressSummary: String,
    val slaDeadlineEpochMillis: Long?,
    val isOverdue: Boolean
)

data class WorkforceDashboardSummary(
    val employeesOnDutyCount: Int,
    val scheduledShiftsTodayCount: Int,
    val activeShiftsCount: Int,
    val unassignedFieldTasksCount: Int,
    val unassignedMaintenanceJobsCount: Int,
    val activeFieldTasksCount: Int,
    val activeMaintenanceJobsCount: Int,
    val overdueActivitiesCount: Int,
    val awaitingSupervisionCount: Int,
    val completedActivitiesCount: Int,
    val pendingAbsenceApprovalsCount: Int,
    val onDutyEmployees: List<OnDutyEmployeeItem>,
    val upcomingShifts: List<WorkShiftSummary>,
    val unassignedWork: List<FieldTaskSummary>,
    val overdueTasks: List<FieldTaskSummary>,
    val awaitingVerificationTasks: List<FieldTaskSummary>,
    val integratedMaintenanceJobs: List<IntegratedMaintenanceJobItem>
)
