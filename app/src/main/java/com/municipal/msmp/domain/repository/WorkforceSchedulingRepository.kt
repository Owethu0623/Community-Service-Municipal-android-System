package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.AttendanceStatus
import com.municipal.msmp.domain.model.AvailabilityApprovalStatus
import com.municipal.msmp.domain.model.AvailabilityType
import com.municipal.msmp.domain.model.EmployeeAttendanceRecord
import com.municipal.msmp.domain.model.FieldTaskCategory
import com.municipal.msmp.domain.model.FieldTaskDetailRecord
import com.municipal.msmp.domain.model.FieldTaskEvidenceType
import com.municipal.msmp.domain.model.FieldTaskPriority
import com.municipal.msmp.domain.model.FieldTaskSummary
import com.municipal.msmp.domain.model.IntegratedMaintenanceJobItem
import com.municipal.msmp.domain.model.ShiftCrewRole
import com.municipal.msmp.domain.model.WorkShiftStatus
import com.municipal.msmp.domain.model.WorkShiftSummary
import com.municipal.msmp.domain.model.WorkforceAvailabilityRecord
import com.municipal.msmp.domain.model.WorkforceDashboardSummary
import com.municipal.msmp.domain.model.WorkforceDepartmentOption
import com.municipal.msmp.domain.model.WorkforceEmployeeOption
import kotlinx.coroutines.flow.Flow

sealed class WorkforceMutationResult<out T> {
    data class Success<T>(val data: T, val message: String) : WorkforceMutationResult<T>()
    data class Error(val message: String) : WorkforceMutationResult<Nothing>()
}

interface WorkforceSchedulingRepository {

    suspend fun ensureSeededFoundation()

    fun observeDashboardSummary(actorUserId: Long, actorRoleCode: String?): Flow<WorkforceDashboardSummary>
    fun observeAllShifts(): Flow<List<WorkShiftSummary>>
    fun observeAllAttendance(): Flow<List<EmployeeAttendanceRecord>>
    fun observeAllAvailability(): Flow<List<WorkforceAvailabilityRecord>>
    fun observeAllFieldTasks(): Flow<List<FieldTaskSummary>>
    fun observeFieldTaskDetail(taskId: Long): Flow<FieldTaskDetailRecord?>
    fun observeIntegratedMaintenanceJobs(): Flow<List<IntegratedMaintenanceJobItem>>

    suspend fun getDepartments(): List<WorkforceDepartmentOption>
    suspend fun getWorkforceEmployees(): List<WorkforceEmployeeOption>

    // Shifts & Assignments (with overlap + approved absence conflict prevention)
    suspend fun createOrUpdateShift(
        actorUserId: Long,
        actorRoleCode: String?,
        shiftId: Long?,
        title: String,
        departmentId: Long,
        locationName: String,
        shiftDateEpochDay: Long,
        startMinutesOfDay: Int,
        endMinutesOfDay: Int,
        supervisorUserId: Long?,
        shiftStatus: WorkShiftStatus,
        notes: String
    ): WorkforceMutationResult<Long>

    suspend fun assignEmployeeToShift(
        actorUserId: Long,
        actorRoleCode: String?,
        shiftId: Long,
        employeeUserId: Long,
        crewRole: ShiftCrewRole,
        notes: String
    ): WorkforceMutationResult<Long>

    suspend fun acknowledgeShiftAssignment(
        actorUserId: Long,
        shiftAssignmentId: Long
    ): WorkforceMutationResult<Unit>

    suspend fun cancelShiftAssignment(
        actorUserId: Long,
        actorRoleCode: String?,
        shiftAssignmentId: Long,
        reason: String
    ): WorkforceMutationResult<Unit>

    // Availability & Absences
    suspend fun submitAvailabilityOrAbsence(
        actorUserId: Long,
        actorRoleCode: String?,
        employeeUserId: Long,
        departmentId: Long?,
        startDateEpochDay: Long,
        endDateEpochDay: Long,
        availabilityType: AvailabilityType,
        reason: String,
        autoApproveIfManager: Boolean
    ): WorkforceMutationResult<Long>

    suspend fun decideAvailabilityRequest(
        actorUserId: Long,
        actorRoleCode: String?,
        availabilityId: Long,
        decision: AvailabilityApprovalStatus
    ): WorkforceMutationResult<Unit>

    // Attendance (Local Single-Device Prototype)
    suspend fun clockInSelf(
        actorUserId: Long,
        actorRoleCode: String?,
        shiftId: Long?,
        note: String
    ): WorkforceMutationResult<Long>

    suspend fun clockOutSelf(
        actorUserId: Long,
        actorRoleCode: String?,
        attendanceId: Long,
        note: String
    ): WorkforceMutationResult<Unit>

    suspend fun recordSupervisorAttendance(
        actorUserId: Long,
        actorRoleCode: String?,
        employeeUserId: Long,
        shiftId: Long?,
        attendanceDateEpochDay: Long,
        attendanceStatus: AttendanceStatus,
        clockInEpochMillis: Long?,
        clockOutEpochMillis: Long?,
        reasonNote: String
    ): WorkforceMutationResult<Long>

    // Field Tasks & Field Work
    suspend fun createFieldTask(
        actorUserId: Long,
        actorRoleCode: String?,
        taskReference: String?,
        title: String,
        description: String,
        departmentId: Long,
        locationDescription: String,
        latitude: Double?,
        longitude: Double?,
        priority: FieldTaskPriority,
        dueDateEpochDay: Long,
        category: FieldTaskCategory,
        requiredTeamLabel: String,
        initialAssigneeUserId: Long?,
        linkedMaintenanceRequestId: Long? = null
    ): WorkforceMutationResult<Long>

    suspend fun assignOrReassignFieldTask(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        employeeUserId: Long,
        teamName: String,
        assignmentRole: String,
        reason: String
    ): WorkforceMutationResult<Unit>

    suspend fun acknowledgeFieldTask(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        note: String
    ): WorkforceMutationResult<Unit>

    suspend fun startFieldTask(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        note: String
    ): WorkforceMutationResult<Unit>

    suspend fun recordFieldTaskProgress(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        progressPercentage: Int,
        progressNote: String,
        materialsUsedSummary: String
    ): WorkforceMutationResult<Unit>

    suspend fun attachFieldTaskEvidence(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        evidenceType: FieldTaskEvidenceType,
        caption: String,
        fileName: String,
        relativeStoragePath: String,
        mimeType: String,
        fileSizeBytes: Long
    ): WorkforceMutationResult<Long>

    suspend fun submitFieldTaskCompletion(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        completionSummary: String,
        materialsUsedSummary: String
    ): WorkforceMutationResult<Unit>

    suspend fun addSupervisorTaskNote(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        note: String
    ): WorkforceMutationResult<Unit>

    suspend fun reviewFieldTaskCompletion(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        approveCompletion: Boolean,
        reviewNotes: String
    ): WorkforceMutationResult<Unit>
}
