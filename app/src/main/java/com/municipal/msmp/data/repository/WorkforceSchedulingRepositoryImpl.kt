package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.EmployeeAttendanceEntity
import com.municipal.msmp.data.local.entity.FieldTaskAssignmentEntity
import com.municipal.msmp.data.local.entity.FieldTaskEntity
import com.municipal.msmp.data.local.entity.FieldTaskEvidenceEntity
import com.municipal.msmp.data.local.entity.FieldTaskStatusHistoryEntity
import com.municipal.msmp.data.local.entity.FieldTaskUpdateEntity
import com.municipal.msmp.data.local.entity.ShiftAssignmentEntity
import com.municipal.msmp.data.local.entity.WorkShiftEntity
import com.municipal.msmp.data.local.entity.WorkforceAvailabilityEntity
import com.municipal.msmp.data.local.relation.EmployeeAttendanceWithDetailsRelation
import com.municipal.msmp.data.local.relation.FieldTaskWithDetailsRelation
import com.municipal.msmp.data.local.relation.MaintenanceOperationalRequestWithDetails
import com.municipal.msmp.data.local.relation.WorkShiftWithDetailsRelation
import com.municipal.msmp.data.local.relation.WorkforceAvailabilityWithDetailsRelation
import com.municipal.msmp.domain.model.AttendanceStatus
import com.municipal.msmp.domain.model.AvailabilityApprovalStatus
import com.municipal.msmp.domain.model.AvailabilityType
import com.municipal.msmp.domain.model.EmployeeAttendanceRecord
import com.municipal.msmp.domain.model.FieldTaskAssignmentSummary
import com.municipal.msmp.domain.model.FieldTaskCategory
import com.municipal.msmp.domain.model.FieldTaskDetailRecord
import com.municipal.msmp.domain.model.FieldTaskEvidenceSummary
import com.municipal.msmp.domain.model.FieldTaskEvidenceType
import com.municipal.msmp.domain.model.FieldTaskPriority
import com.municipal.msmp.domain.model.FieldTaskStatus
import com.municipal.msmp.domain.model.FieldTaskStatusHistorySummary
import com.municipal.msmp.domain.model.FieldTaskSummary
import com.municipal.msmp.domain.model.FieldTaskUpdateSummary
import com.municipal.msmp.domain.model.FieldTaskUpdateType
import com.municipal.msmp.domain.model.IntegratedMaintenanceJobItem
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.OnDutyEmployeeItem
import com.municipal.msmp.domain.model.ShiftAssignmentStatus
import com.municipal.msmp.domain.model.ShiftAssignmentSummary
import com.municipal.msmp.domain.model.ShiftCrewRole
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.WorkShiftStatus
import com.municipal.msmp.domain.model.WorkShiftSummary
import com.municipal.msmp.domain.model.WorkforceAvailabilityRecord
import com.municipal.msmp.domain.model.WorkforceDashboardSummary
import com.municipal.msmp.domain.model.WorkforceDepartmentOption
import com.municipal.msmp.domain.model.WorkforceEmployeeOption
import com.municipal.msmp.domain.model.WorkforceSchedulingPolicy
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.model.formatShiftTimeWindow
import com.municipal.msmp.domain.repository.WorkforceMutationResult
import com.municipal.msmp.domain.repository.WorkforceSchedulingRepository
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class WorkforceSchedulingRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder
) : WorkforceSchedulingRepository {

    private val dao = database.workforceSchedulingDao()
    private val maintenanceDao = database.maintenanceRequestDao()
    private val departmentDao = database.departmentDao()
    private val employeeProfileDao = database.employeeProfileDao()
    private val userDao = database.userDao()

    override suspend fun ensureSeededFoundation() {
        seeder.seedFoundationIfNeeded()
    }

    override fun observeDashboardSummary(
        actorUserId: Long,
        actorRoleCode: String?
    ): Flow<WorkforceDashboardSummary> = combine(
        dao.observeAllShifts(),
        dao.observeAllAttendance(),
        dao.observeAllAvailability(),
        dao.observeAllFieldTasks(),
        maintenanceDao.observeAllRequestsOperational()
    ) { shifts, attendance, availability, fieldTasks, maintenanceRequests ->
        val today = LocalDate.now().toEpochDay()
        val now = System.currentTimeMillis()
        val shiftSummaries = shifts.map { it.toSummary() }
        val attendanceRecords = attendance.map { it.toSummary() }
        val availabilityRecords = availability.map { it.toSummary() }
        val taskSummaries = fieldTasks.map { it.toSummary(today) }
        val maintenanceJobs = maintenanceRequests.map { it.toIntegratedJob(now) }

        val onDutyMap = linkedMapOf<Long, OnDutyEmployeeItem>()
        // 1. Employees clocked in / present today via local prototype attendance
        attendanceRecords
            .filter { it.attendanceDateEpochDay == today && it.attendanceStatus.isOnDuty }
            .forEach { record ->
                onDutyMap[record.employeeUserId] = OnDutyEmployeeItem(
                    employeeUserId = record.employeeUserId,
                    employeeName = record.employeeName,
                    departmentName = shiftSummaries.firstOrNull { it.shiftId == record.shiftId }?.departmentName
                        ?: "Municipal Operations",
                    sourceLabel = if (record.isLocalPrototypeRecord) {
                        "Local Prototype Attendance"
                    } else {
                        "Attendance Log"
                    },
                    attendanceStatus = record.attendanceStatus,
                    shiftCode = record.shiftCode
                )
            }
        // 2. Employees currently ON_DUTY on an active today shift
        shiftSummaries
            .filter {
                it.shiftDateEpochDay == today &&
                    (it.shiftStatus == WorkShiftStatus.IN_PROGRESS || it.shiftStatus == WorkShiftStatus.SCHEDULED)
            }
            .forEach { shift ->
                shift.assignments
                    .filter { it.assignmentStatus == ShiftAssignmentStatus.ON_DUTY }
                    .forEach { assignment ->
                        onDutyMap.putIfAbsent(
                            assignment.employeeUserId,
                            OnDutyEmployeeItem(
                                employeeUserId = assignment.employeeUserId,
                                employeeName = assignment.employeeName,
                                departmentName = shift.departmentName,
                                sourceLabel = "On-Duty Shift (${shift.shiftCode})",
                                attendanceStatus = null,
                                shiftCode = shift.shiftCode
                            )
                        )
                    }
            }

        val unassignedTasks = taskSummaries.filter { it.status == FieldTaskStatus.UNASSIGNED }
        val activeTasks = taskSummaries.filter { it.status.isActiveWork }
        val awaitingVerifyTasks = taskSummaries.filter { it.status == FieldTaskStatus.COMPLETION_SUBMITTED }
        val overdueTasks = taskSummaries.filter { it.isOverdue }
        val completedTasksCount = taskSummaries.count { it.status == FieldTaskStatus.APPROVED_COMPLETED }

        val unassignedMaintenance = maintenanceJobs.filter { job ->
            val st = MaintenanceRequestStatus.fromCode(job.statusCode)
            !st.isTerminal && job.assignedTechnicianUserId == null &&
                st != MaintenanceRequestStatus.COMPLETION_SUBMITTED &&
                st != MaintenanceRequestStatus.VERIFICATION_REQUIRED
        }
        val activeMaintenance = maintenanceJobs.filter { job ->
            val st = MaintenanceRequestStatus.fromCode(job.statusCode)
            st == MaintenanceRequestStatus.ASSIGNED ||
                st == MaintenanceRequestStatus.ACKNOWLEDGED ||
                st == MaintenanceRequestStatus.IN_PROGRESS ||
                st == MaintenanceRequestStatus.ON_HOLD ||
                st == MaintenanceRequestStatus.RETURNED_FOR_REWORK
        }
        val awaitingMaintenanceVerify = maintenanceJobs.count { job ->
            val st = MaintenanceRequestStatus.fromCode(job.statusCode)
            st == MaintenanceRequestStatus.COMPLETION_SUBMITTED ||
                st == MaintenanceRequestStatus.VERIFICATION_REQUIRED
        }
        val overdueMaintenanceCount = maintenanceJobs.count { it.isOverdue }
        val completedMaintenanceCount = maintenanceJobs.count {
            MaintenanceRequestStatus.fromCode(it.statusCode) == MaintenanceRequestStatus.COMPLETED
        }

        WorkforceDashboardSummary(
            employeesOnDutyCount = onDutyMap.size,
            scheduledShiftsTodayCount = shiftSummaries.count {
                it.shiftDateEpochDay == today && it.shiftStatus != WorkShiftStatus.CANCELLED
            },
            activeShiftsCount = shiftSummaries.count {
                it.shiftStatus == WorkShiftStatus.SCHEDULED || it.shiftStatus == WorkShiftStatus.IN_PROGRESS
            },
            unassignedFieldTasksCount = unassignedTasks.size,
            unassignedMaintenanceJobsCount = unassignedMaintenance.size,
            activeFieldTasksCount = activeTasks.size,
            activeMaintenanceJobsCount = activeMaintenance.size,
            overdueActivitiesCount = overdueTasks.size + overdueMaintenanceCount,
            awaitingSupervisionCount = awaitingVerifyTasks.size + awaitingMaintenanceVerify,
            completedActivitiesCount = completedTasksCount + completedMaintenanceCount,
            pendingAbsenceApprovalsCount = availabilityRecords.count {
                it.approvalStatus == AvailabilityApprovalStatus.PENDING
            },
            onDutyEmployees = onDutyMap.values.toList(),
            upcomingShifts = shiftSummaries
                .filter { it.shiftStatus != WorkShiftStatus.CANCELLED && it.shiftDateEpochDay >= today }
                .sortedWith(compareBy<WorkShiftSummary> { it.shiftDateEpochDay }.thenBy { it.startMinutesOfDay }),
            unassignedWork = unassignedTasks,
            overdueTasks = overdueTasks,
            awaitingVerificationTasks = awaitingVerifyTasks,
            integratedMaintenanceJobs = maintenanceJobs
        )
    }

    override fun observeAllShifts(): Flow<List<WorkShiftSummary>> =
        dao.observeAllShifts().map { list -> list.map { it.toSummary() } }

    override fun observeAllAttendance(): Flow<List<EmployeeAttendanceRecord>> =
        dao.observeAllAttendance().map { list -> list.map { it.toSummary() } }

    override fun observeAllAvailability(): Flow<List<WorkforceAvailabilityRecord>> =
        dao.observeAllAvailability().map { list -> list.map { it.toSummary() } }

    override fun observeAllFieldTasks(): Flow<List<FieldTaskSummary>> =
        dao.observeAllFieldTasks().map { list ->
            val today = LocalDate.now().toEpochDay()
            list.map { it.toSummary(today) }
        }

    override fun observeFieldTaskDetail(taskId: Long): Flow<FieldTaskDetailRecord?> =
        dao.observeFieldTaskById(taskId).map { rel ->
            val today = LocalDate.now().toEpochDay()
            rel?.toDetail(today)
        }

    override fun observeIntegratedMaintenanceJobs(): Flow<List<IntegratedMaintenanceJobItem>> =
        maintenanceDao.observeAllRequestsOperational().map { requests ->
            val now = System.currentTimeMillis()
            requests.map { it.toIntegratedJob(now) }
        }

    override suspend fun getDepartments(): List<WorkforceDepartmentOption> {
        return departmentDao.getActiveDepartments().map {
            WorkforceDepartmentOption(
                departmentId = it.departmentId,
                departmentCode = it.departmentCode,
                name = it.name
            )
        }
    }

    override suspend fun getWorkforceEmployees(): List<WorkforceEmployeeOption> {
        val users = userDao.getAllUsersWithRoles()
        val profiles = employeeProfileDao.getAllEmployeeProfilesWithSkills().associateBy { it.profile.userId }
        return users
            .filter { u ->
                u.user.isActive &&
                    u.roles.any { role ->
                        val parsed = UserRoleType.fromCode(role.roleCode)
                        parsed?.isEmployeeRole == true
                    }
            }
            .map { u ->
                val prof = profiles[u.user.userId]
                val primaryRole = u.roles.firstOrNull {
                    UserRoleType.fromCode(it.roleCode)?.isEmployeeRole == true
                }?.roleCode ?: UserRoleType.TECHNICIAN.roleCode
                WorkforceEmployeeOption(
                    userId = u.user.userId,
                    fullName = u.user.fullName,
                    roleCode = primaryRole,
                    departmentId = prof?.profile?.departmentId,
                    departmentName = prof?.department?.name ?: "Unassigned Unit",
                    jobTitle = prof?.profile?.jobTitle ?: primaryRole,
                    employmentStatus = prof?.profile?.employmentStatus ?: "ACTIVE",
                    isFieldAvailable = prof?.profile?.isFieldAvailable ?: true
                )
            }
            .sortedBy { it.fullName.lowercase(Locale.US) }
    }

    override suspend fun createOrUpdateShift(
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
    ): WorkforceMutationResult<Long> {
        if (!WorkforceSchedulingPolicy.canManageShiftsAndAbsences(actorRoleCode)) {
            return WorkforceMutationResult.Error(
                "Only Department Managers, Supervisors, HR Officers, or Administrators may schedule or edit shifts."
            )
        }
        val validationError = WorkforceSchedulingPolicy.validateShiftInput(
            title = title,
            locationName = locationName,
            startMinutesOfDay = startMinutesOfDay,
            endMinutesOfDay = endMinutesOfDay
        )
        if (validationError != null) return WorkforceMutationResult.Error(validationError)

        if (departmentDao.getDepartmentById(departmentId) == null) {
            return WorkforceMutationResult.Error("Selected municipal department was not found.")
        }
        if (supervisorUserId != null && userDao.getUserById(supervisorUserId) == null) {
            return WorkforceMutationResult.Error("Selected shift supervisor account was not found.")
        }

        val now = System.currentTimeMillis()
        return database.withTransaction {
            if (shiftId == null || shiftId <= 0L) {
                val shiftCode = generateUniqueShiftCode()
                val insertedId = dao.insertShiftStrict(
                    WorkShiftEntity(
                        shiftCode = shiftCode,
                        title = title.trim(),
                        departmentId = departmentId,
                        locationName = locationName.trim(),
                        shiftDateEpochDay = shiftDateEpochDay,
                        startMinutesOfDay = startMinutesOfDay,
                        endMinutesOfDay = endMinutesOfDay,
                        shiftStatus = shiftStatus.code,
                        supervisorUserId = supervisorUserId,
                        notes = notes.trim(),
                        isDemonstrationData = false,
                        createdByUserId = actorUserId,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
                WorkforceMutationResult.Success(insertedId, "Shift $shiftCode created.")
            } else {
                val existing = dao.getShiftById(shiftId)
                    ?: return@withTransaction WorkforceMutationResult.Error("Work shift #$shiftId was not found.")

                // If active, validate all currently assigned employees against updated date/time window
                if (shiftStatus.isActiveShift) {
                    val activeAssignments = dao.getShiftAssignmentsForShift(shiftId)
                        .filter { ShiftAssignmentStatus.fromCode(it.assignmentStatus).occupiesTimeSlot }
                    for (assignment in activeAssignments) {
                        val empUser = userDao.getUserById(assignment.employeeUserId)
                        val empName = empUser?.fullName ?: "Employee #${assignment.employeeUserId}"
                        val approvedAbsences = dao.getApprovedAvailabilityForEmployeeOnDate(
                            employeeUserId = assignment.employeeUserId,
                            targetDateEpochDay = shiftDateEpochDay
                        )
                        val blockingAbsence = WorkforceSchedulingPolicy.findBlockingAbsence(
                            targetDateEpochDay = shiftDateEpochDay,
                            availabilityRecords = approvedAbsences
                        )
                        if (blockingAbsence != null) {
                            return@withTransaction WorkforceMutationResult.Error(
                                "Cannot move shift to ${formatEpochDay(shiftDateEpochDay)}: $empName has approved ${AvailabilityType.fromCode(blockingAbsence.availabilityType).displayLabel}."
                            )
                        }
                        val otherShifts = dao.getActiveShiftsForEmployeeOnDate(
                            employeeUserId = assignment.employeeUserId,
                            shiftDateEpochDay = shiftDateEpochDay,
                            excludeShiftId = shiftId
                        )
                        val conflict = WorkforceSchedulingPolicy.findConflictingShift(
                            targetDateEpochDay = shiftDateEpochDay,
                            targetStartMinutes = startMinutesOfDay,
                            targetEndMinutes = endMinutesOfDay,
                            existingActiveShifts = otherShifts
                        )
                        if (conflict != null) {
                            return@withTransaction WorkforceMutationResult.Error(
                                "Shift edit blocked: $empName would overlap with ${conflict.shiftCode} (${formatShiftTimeWindow(conflict.startMinutesOfDay, conflict.endMinutesOfDay)})."
                            )
                        }
                    }
                }

                dao.updateShift(
                    existing.copy(
                        title = title.trim(),
                        departmentId = departmentId,
                        locationName = locationName.trim(),
                        shiftDateEpochDay = shiftDateEpochDay,
                        startMinutesOfDay = startMinutesOfDay,
                        endMinutesOfDay = endMinutesOfDay,
                        shiftStatus = shiftStatus.code,
                        supervisorUserId = supervisorUserId,
                        notes = notes.trim(),
                        updatedAtEpochMillis = now
                    )
                )
                WorkforceMutationResult.Success(shiftId, "Shift ${existing.shiftCode} updated.")
            }
        }
    }

    override suspend fun assignEmployeeToShift(
        actorUserId: Long,
        actorRoleCode: String?,
        shiftId: Long,
        employeeUserId: Long,
        crewRole: ShiftCrewRole,
        notes: String
    ): WorkforceMutationResult<Long> {
        if (!WorkforceSchedulingPolicy.canManageShiftsAndAbsences(actorRoleCode)) {
            return WorkforceMutationResult.Error(
                "Only authorised Supervisors, Department Managers, HR Officers, or Administrators may assign employees to shifts."
            )
        }
        val employee = userDao.getUserById(employeeUserId)
            ?: return WorkforceMutationResult.Error("Selected employee account was not found.")
        if (!employee.isActive) {
            return WorkforceMutationResult.Error("${employee.fullName} is not active and cannot be scheduled.")
        }

        val now = System.currentTimeMillis()
        return database.withTransaction {
            val shift = dao.getShiftById(shiftId)
                ?: return@withTransaction WorkforceMutationResult.Error("Shift #$shiftId was not found.")
            if (WorkShiftStatus.fromCode(shift.shiftStatus) == WorkShiftStatus.CANCELLED) {
                return@withTransaction WorkforceMutationResult.Error("Cannot assign staff to a cancelled shift.")
            }

            // 1. Check approved absences on the shift date
            val approvedAbsences = dao.getApprovedAvailabilityForEmployeeOnDate(
                employeeUserId = employeeUserId,
                targetDateEpochDay = shift.shiftDateEpochDay
            )
            val blockingAbsence = WorkforceSchedulingPolicy.findBlockingAbsence(
                targetDateEpochDay = shift.shiftDateEpochDay,
                availabilityRecords = approvedAbsences
            )
            if (blockingAbsence != null) {
                val typeLabel = AvailabilityType.fromCode(blockingAbsence.availabilityType).displayLabel
                return@withTransaction WorkforceMutationResult.Error(
                    "${employee.fullName} has an approved absence ($typeLabel) covering ${formatEpochDay(shift.shiftDateEpochDay)} and cannot be assigned."
                )
            }

            // 2. Prevent overlapping active shifts on the same day
            val sameDayActiveShifts = dao.getActiveShiftsForEmployeeOnDate(
                employeeUserId = employeeUserId,
                shiftDateEpochDay = shift.shiftDateEpochDay,
                excludeShiftId = shiftId
            )
            val conflictingShift = WorkforceSchedulingPolicy.findConflictingShift(
                targetDateEpochDay = shift.shiftDateEpochDay,
                targetStartMinutes = shift.startMinutesOfDay,
                targetEndMinutes = shift.endMinutesOfDay,
                existingActiveShifts = sameDayActiveShifts
            )
            if (conflictingShift != null) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Shift conflict: ${employee.fullName} is already scheduled on ${conflictingShift.shiftCode} (${formatShiftTimeWindow(conflictingShift.startMinutesOfDay, conflictingShift.endMinutesOfDay)}) on ${formatEpochDay(shift.shiftDateEpochDay)}."
                )
            }

            val existingOnThisShift = dao.getShiftAssignmentForEmployee(shiftId, employeeUserId)
            if (existingOnThisShift != null) {
                if (ShiftAssignmentStatus.fromCode(existingOnThisShift.assignmentStatus).occupiesTimeSlot) {
                    return@withTransaction WorkforceMutationResult.Error(
                        "${employee.fullName} is already assigned to ${shift.shiftCode}."
                    )
                } else {
                    dao.updateShiftAssignment(
                        existingOnThisShift.copy(
                            assignedRoleLabel = crewRole.code,
                            assignmentStatus = ShiftAssignmentStatus.SCHEDULED.code,
                            acknowledgedAtEpochMillis = null,
                            notes = notes.trim(),
                            assignedByUserId = actorUserId,
                            updatedAtEpochMillis = now
                        )
                    )
                    return@withTransaction WorkforceMutationResult.Success(
                        existingOnThisShift.shiftAssignmentId,
                        "${employee.fullName} re-assigned to ${shift.shiftCode}."
                    )
                }
            }

            val insertedId = dao.insertShiftAssignmentStrict(
                ShiftAssignmentEntity(
                    shiftId = shiftId,
                    employeeUserId = employeeUserId,
                    assignedRoleLabel = crewRole.code,
                    assignmentStatus = ShiftAssignmentStatus.SCHEDULED.code,
                    notes = notes.trim(),
                    isDemonstrationData = false,
                    assignedByUserId = actorUserId,
                    assignedAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            WorkforceMutationResult.Success(insertedId, "${employee.fullName} assigned to ${shift.shiftCode}.")
        }
    }

    override suspend fun acknowledgeShiftAssignment(
        actorUserId: Long,
        shiftAssignmentId: Long
    ): WorkforceMutationResult<Unit> {
        val now = System.currentTimeMillis()
        return database.withTransaction {
            val assignment = dao.getShiftAssignmentById(shiftAssignmentId)
                ?: return@withTransaction WorkforceMutationResult.Error("Shift assignment was not found.")
            if (assignment.employeeUserId != actorUserId) {
                return@withTransaction WorkforceMutationResult.Error("You can only acknowledge your own shift assignments.")
            }
            val currentStatus = ShiftAssignmentStatus.fromCode(assignment.assignmentStatus)
            if (currentStatus == ShiftAssignmentStatus.CANCELLED) {
                return@withTransaction WorkforceMutationResult.Error("Cancelled shift assignments cannot be acknowledged.")
            }
            dao.updateShiftAssignment(
                assignment.copy(
                    assignmentStatus = if (currentStatus == ShiftAssignmentStatus.SCHEDULED) {
                        ShiftAssignmentStatus.ACKNOWLEDGED.code
                    } else {
                        assignment.assignmentStatus
                    },
                    acknowledgedAtEpochMillis = assignment.acknowledgedAtEpochMillis ?: now,
                    updatedAtEpochMillis = now
                )
            )
            WorkforceMutationResult.Success(Unit, "Shift assignment acknowledged.")
        }
    }

    override suspend fun cancelShiftAssignment(
        actorUserId: Long,
        actorRoleCode: String?,
        shiftAssignmentId: Long,
        reason: String
    ): WorkforceMutationResult<Unit> {
        if (!WorkforceSchedulingPolicy.canManageShiftsAndAbsences(actorRoleCode)) {
            return WorkforceMutationResult.Error(
                "Only Supervisors, Department Managers, HR Officers, or Administrators may remove shift assignments."
            )
        }
        val now = System.currentTimeMillis()
        return database.withTransaction {
            val assignment = dao.getShiftAssignmentById(shiftAssignmentId)
                ?: return@withTransaction WorkforceMutationResult.Error("Shift assignment was not found.")
            dao.updateShiftAssignment(
                assignment.copy(
                    assignmentStatus = ShiftAssignmentStatus.CANCELLED.code,
                    notes = if (reason.isNotBlank()) "Cancelled: ${reason.trim()}" else assignment.notes,
                    updatedAtEpochMillis = now
                )
            )
            WorkforceMutationResult.Success(Unit, "Shift assignment cancelled.")
        }
    }

    override suspend fun submitAvailabilityOrAbsence(
        actorUserId: Long,
        actorRoleCode: String?,
        employeeUserId: Long,
        departmentId: Long?,
        startDateEpochDay: Long,
        endDateEpochDay: Long,
        availabilityType: AvailabilityType,
        reason: String,
        autoApproveIfManager: Boolean
    ): WorkforceMutationResult<Long> {
        if (employeeUserId != actorUserId && !WorkforceSchedulingPolicy.canManageShiftsAndAbsences(actorRoleCode)) {
            return WorkforceMutationResult.Error(
                "Only Supervisors, Department Managers, HR Officers, or Administrators may log absences for other staff."
            )
        }
        val validationError = WorkforceSchedulingPolicy.validateAvailabilityRange(
            startDateEpochDay = startDateEpochDay,
            endDateEpochDay = endDateEpochDay,
            reason = reason
        )
        if (validationError != null) return WorkforceMutationResult.Error(validationError)
        if (userDao.getUserById(employeeUserId) == null) {
            return WorkforceMutationResult.Error("Employee account was not found.")
        }

        val canAutoApprove = autoApproveIfManager &&
            WorkforceSchedulingPolicy.canManageShiftsAndAbsences(actorRoleCode) &&
            (employeeUserId != actorUserId || actorRoleCode.equals(UserRoleType.DEPARTMENT_MANAGER.roleCode, ignoreCase = true) ||
                actorRoleCode.equals(UserRoleType.HR_OFFICER.roleCode, ignoreCase = true))

        val now = System.currentTimeMillis()
        val id = dao.insertAvailabilityStrict(
            WorkforceAvailabilityEntity(
                employeeUserId = employeeUserId,
                departmentId = departmentId,
                startDateEpochDay = startDateEpochDay,
                endDateEpochDay = endDateEpochDay,
                availabilityType = availabilityType.code,
                approvalStatus = if (canAutoApprove) {
                    AvailabilityApprovalStatus.APPROVED.code
                } else {
                    AvailabilityApprovalStatus.PENDING.code
                },
                reason = reason.trim(),
                approvedByUserId = if (canAutoApprove) actorUserId else null,
                approvedAtEpochMillis = if (canAutoApprove) now else null,
                isDemonstrationData = false,
                createdByUserId = actorUserId,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            )
        )
        val statusMsg = if (canAutoApprove) "recorded and approved" else "submitted for manager approval"
        return WorkforceMutationResult.Success(id, "Availability/absence notice $statusMsg.")
    }

    override suspend fun decideAvailabilityRequest(
        actorUserId: Long,
        actorRoleCode: String?,
        availabilityId: Long,
        decision: AvailabilityApprovalStatus
    ): WorkforceMutationResult<Unit> {
        if (!WorkforceSchedulingPolicy.canManageShiftsAndAbsences(actorRoleCode)) {
            return WorkforceMutationResult.Error(
                "Only authorised Managers, Supervisors, HR Officers, or Administrators may approve or reject absence notices."
            )
        }
        val now = System.currentTimeMillis()
        return database.withTransaction {
            val record = dao.getAvailabilityById(availabilityId)
                ?: return@withTransaction WorkforceMutationResult.Error("Availability record was not found.")
            if (record.employeeUserId == actorUserId && decision == AvailabilityApprovalStatus.APPROVED) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Employees cannot self-approve their own absence request."
                )
            }
            dao.updateAvailability(
                record.copy(
                    approvalStatus = decision.code,
                    approvedByUserId = actorUserId,
                    approvedAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            WorkforceMutationResult.Success(Unit, "Absence notice marked ${decision.displayLabel}.")
        }
    }

    override suspend fun clockInSelf(
        actorUserId: Long,
        actorRoleCode: String?,
        shiftId: Long?,
        note: String
    ): WorkforceMutationResult<Long> {
        if (!WorkforceSchedulingPolicy.canAccessWorkforceModule(actorRoleCode)) {
            return WorkforceMutationResult.Error("Only municipal employees may record shift clock-in.")
        }
        val now = System.currentTimeMillis()
        val today = LocalDate.now().toEpochDay()
        return database.withTransaction {
            val existingOpen = dao.getLatestAttendanceForEmployeeOnDate(
                employeeUserId = actorUserId,
                dateEpochDay = today,
                shiftId = shiftId
            )
            if (existingOpen != null &&
                existingOpen.clockOutEpochMillis == null &&
                AttendanceStatus.fromCode(existingOpen.attendanceStatus).isOnDuty
            ) {
                return@withTransaction WorkforceMutationResult.Error(
                    "You already have an active local prototype clock-in for today. Clock out before starting a new entry."
                )
            }

            if (shiftId != null) {
                val assignment = dao.getShiftAssignmentForEmployee(shiftId, actorUserId)
                if (assignment != null &&
                    ShiftAssignmentStatus.fromCode(assignment.assignmentStatus) != ShiftAssignmentStatus.CANCELLED
                ) {
                    dao.updateShiftAssignment(
                        assignment.copy(
                            assignmentStatus = ShiftAssignmentStatus.ON_DUTY.code,
                            acknowledgedAtEpochMillis = assignment.acknowledgedAtEpochMillis ?: now,
                            updatedAtEpochMillis = now
                        )
                    )
                }
            }

            val id = dao.insertAttendanceStrict(
                EmployeeAttendanceEntity(
                    employeeUserId = actorUserId,
                    shiftId = shiftId,
                    attendanceDateEpochDay = today,
                    clockInEpochMillis = now,
                    clockOutEpochMillis = null,
                    attendanceStatus = AttendanceStatus.CLOCKED_IN.code,
                    reasonNote = note.trim().ifBlank { "Clocked in on local device prototype." },
                    isLocalPrototypeRecord = true,
                    isDemonstrationData = false,
                    recordedByUserId = actorUserId,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            WorkforceMutationResult.Success(id, "Local prototype clock-in recorded.")
        }
    }

    override suspend fun clockOutSelf(
        actorUserId: Long,
        actorRoleCode: String?,
        attendanceId: Long,
        note: String
    ): WorkforceMutationResult<Unit> {
        if (!WorkforceSchedulingPolicy.canAccessWorkforceModule(actorRoleCode)) {
            return WorkforceMutationResult.Error("Only municipal employees may record shift clock-out.")
        }
        val now = System.currentTimeMillis()
        return database.withTransaction {
            val record = dao.getAttendanceById(attendanceId)
                ?: return@withTransaction WorkforceMutationResult.Error("Attendance record was not found.")
            if (record.employeeUserId != actorUserId && !WorkforceSchedulingPolicy.canRecordAttendanceForOthers(actorRoleCode)) {
                return@withTransaction WorkforceMutationResult.Error("You may only clock out your own attendance record.")
            }
            if (record.clockOutEpochMillis != null) {
                return@withTransaction WorkforceMutationResult.Error("This attendance entry is already clocked out.")
            }
            val clockIn = record.clockInEpochMillis ?: now
            if (now < clockIn) {
                return@withTransaction WorkforceMutationResult.Error("Clock-out cannot precede clock-in.")
            }

            val updatedNote = if (note.isBlank()) {
                record.reasonNote
            } else if (record.reasonNote.isBlank()) {
                note.trim()
            } else {
                "${record.reasonNote} · Out: ${note.trim()}"
            }
            dao.updateAttendance(
                record.copy(
                    clockOutEpochMillis = now,
                    attendanceStatus = AttendanceStatus.CLOCKED_OUT.code,
                    reasonNote = updatedNote,
                    updatedAtEpochMillis = now
                )
            )
            record.shiftId?.let { sId ->
                val assignment = dao.getShiftAssignmentForEmployee(sId, record.employeeUserId)
                if (assignment != null &&
                    ShiftAssignmentStatus.fromCode(assignment.assignmentStatus) == ShiftAssignmentStatus.ON_DUTY
                ) {
                    dao.updateShiftAssignment(
                        assignment.copy(
                            assignmentStatus = ShiftAssignmentStatus.COMPLETED.code,
                            updatedAtEpochMillis = now
                        )
                    )
                }
            }
            WorkforceMutationResult.Success(Unit, "Local prototype clock-out recorded.")
        }
    }

    override suspend fun recordSupervisorAttendance(
        actorUserId: Long,
        actorRoleCode: String?,
        employeeUserId: Long,
        shiftId: Long?,
        attendanceDateEpochDay: Long,
        attendanceStatus: AttendanceStatus,
        clockInEpochMillis: Long?,
        clockOutEpochMillis: Long?,
        reasonNote: String
    ): WorkforceMutationResult<Long> {
        if (!WorkforceSchedulingPolicy.canRecordAttendanceForOthers(actorRoleCode)) {
            return WorkforceMutationResult.Error(
                "Only Supervisors, Department Managers, HR Officers, or Administrators may record team attendance or absence logs."
            )
        }
        val employee = userDao.getUserById(employeeUserId)
            ?: return WorkforceMutationResult.Error("Employee account was not found.")
        val validationError = WorkforceSchedulingPolicy.validateAttendanceEntry(
            status = attendanceStatus,
            clockInEpochMillis = clockInEpochMillis,
            clockOutEpochMillis = clockOutEpochMillis,
            reasonNote = reasonNote
        )
        if (validationError != null) return WorkforceMutationResult.Error(validationError)

        val now = System.currentTimeMillis()
        val insertedId = dao.insertAttendanceStrict(
            EmployeeAttendanceEntity(
                employeeUserId = employeeUserId,
                shiftId = shiftId,
                attendanceDateEpochDay = attendanceDateEpochDay,
                clockInEpochMillis = clockInEpochMillis,
                clockOutEpochMillis = clockOutEpochMillis,
                attendanceStatus = attendanceStatus.code,
                reasonNote = reasonNote.trim(),
                isLocalPrototypeRecord = true,
                isDemonstrationData = false,
                recordedByUserId = actorUserId,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            )
        )
        return WorkforceMutationResult.Success(
            insertedId,
            "Attendance (${attendanceStatus.displayLabel}) logged locally for ${employee.fullName}."
        )
    }

    override suspend fun createFieldTask(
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
        linkedMaintenanceRequestId: Long?
    ): WorkforceMutationResult<Long> {
        if (!WorkforceSchedulingPolicy.canManageAndSuperviseFieldTasks(actorRoleCode)) {
            return WorkforceMutationResult.Error(
                "Only Supervisors, Department Managers, Project Managers, or Administrators may create field tasks."
            )
        }
        if (title.trim().length < 4) {
            return WorkforceMutationResult.Error("Task title must be at least 4 characters.")
        }
        if (description.trim().length < 8) {
            return WorkforceMutationResult.Error("Please enter a clear operational task description (at least 8 characters).")
        }
        if (locationDescription.trim().length < 3) {
            return WorkforceMutationResult.Error("Field task location is required.")
        }
        if (departmentDao.getDepartmentById(departmentId) == null) {
            return WorkforceMutationResult.Error("Selected department was not found.")
        }
        if (initialAssigneeUserId != null && userDao.getUserById(initialAssigneeUserId) == null) {
            return WorkforceMutationResult.Error("Selected employee assignee was not found.")
        }
        if (linkedMaintenanceRequestId != null && maintenanceDao.getRequestById(linkedMaintenanceRequestId) == null) {
            return WorkforceMutationResult.Error("Linked maintenance request #$linkedMaintenanceRequestId was not found.")
        }

        val now = System.currentTimeMillis()
        return database.withTransaction {
            val resolvedRef = taskReference?.trim()?.takeIf { it.isNotBlank() }?.uppercase(Locale.US)
                ?: generateUniqueTaskReference()
            if (dao.getFieldTaskByReference(resolvedRef) != null) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Task reference \"$resolvedRef\" already exists. Please use a unique reference."
                )
            }
            val initialStatus = if (initialAssigneeUserId != null) {
                FieldTaskStatus.ASSIGNED
            } else {
                FieldTaskStatus.UNASSIGNED
            }

            val taskId = dao.insertFieldTaskStrict(
                FieldTaskEntity(
                    taskReference = resolvedRef,
                    title = title.trim(),
                    description = description.trim(),
                    departmentId = departmentId,
                    locationDescription = locationDescription.trim(),
                    latitude = latitude,
                    longitude = longitude,
                    priority = priority.code,
                    dueDateEpochDay = dueDateEpochDay,
                    taskCategory = category.code,
                    linkedMaintenanceRequestId = linkedMaintenanceRequestId,
                    requiredTeamLabel = requiredTeamLabel.trim(),
                    taskStatus = initialStatus.code,
                    isDemonstrationData = false,
                    createdByUserId = actorUserId,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )

            if (initialAssigneeUserId != null) {
                dao.insertFieldTaskAssignmentStrict(
                    FieldTaskAssignmentEntity(
                        taskId = taskId,
                        employeeUserId = initialAssigneeUserId,
                        teamName = requiredTeamLabel.trim(),
                        assignmentRole = "LEAD",
                        assignmentStatus = "ACTIVE",
                        isActive = true,
                        isDemonstrationData = false,
                        assignedByUserId = actorUserId,
                        assignedAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
            }

            dao.insertFieldTaskStatusHistoryStrict(
                FieldTaskStatusHistoryEntity(
                    taskId = taskId,
                    previousStatus = FieldTaskStatus.UNASSIGNED.code,
                    newStatus = initialStatus.code,
                    changedByUserId = actorUserId,
                    actorRoleCode = actorRoleCode ?: UserRoleType.SUPERVISOR.roleCode,
                    changeNotes = if (initialAssigneeUserId != null) {
                        "Created and assigned task $resolvedRef."
                    } else {
                        "Created unassigned field task $resolvedRef."
                    },
                    isDemonstrationData = false,
                    changedAtEpochMillis = now
                )
            )

            WorkforceMutationResult.Success(taskId, "Field task $resolvedRef created.")
        }
    }

    override suspend fun assignOrReassignFieldTask(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        employeeUserId: Long,
        teamName: String,
        assignmentRole: String,
        reason: String
    ): WorkforceMutationResult<Unit> {
        if (!WorkforceSchedulingPolicy.canManageAndSuperviseFieldTasks(actorRoleCode)) {
            return WorkforceMutationResult.Error(
                "Only Supervisors, Department Managers, Project Managers, or Administrators may assign or reassign field tasks."
            )
        }
        val assignee = userDao.getUserById(employeeUserId)
            ?: return WorkforceMutationResult.Error("Target employee account was not found.")
        if (!assignee.isActive) {
            return WorkforceMutationResult.Error("${assignee.fullName} is not active and cannot receive tasks.")
        }

        val now = System.currentTimeMillis()
        return database.withTransaction {
            val task = dao.getFieldTaskById(taskId)
                ?: return@withTransaction WorkforceMutationResult.Error("Field task #$taskId was not found.")
            val currentStatus = FieldTaskStatus.fromCode(task.taskStatus)
            if (!currentStatus.isEligibleForReassignment) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Task ${task.taskReference} is ${currentStatus.displayLabel} and is not eligible for reassignment."
                )
            }

            val currentActive = dao.getActiveAssignmentsForTask(taskId)
            val isReassignment = currentActive.isNotEmpty()
            if (isReassignment && reason.trim().length < 4) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Please enter a reassignment reason (minimum 4 characters)."
                )
            }

            // Warn/block if employee has an approved absence on the due date? Wait: due date could be later,
            // check today's approved absence only if task due date is today. Even better: allow if not blocked today or note clearly.
            // Keep reassignment strictly enforcing eligibility and deactivating prior active assignments cleanly.
            currentActive.forEach { old ->
                dao.updateFieldTaskAssignment(
                    old.copy(
                        assignmentStatus = "REASSIGNED",
                        reassignmentReason = reason.trim().ifBlank { "Reassigned by supervisor" },
                        isActive = false,
                        updatedAtEpochMillis = now
                    )
                )
            }

            dao.insertFieldTaskAssignmentStrict(
                FieldTaskAssignmentEntity(
                    taskId = taskId,
                    employeeUserId = employeeUserId,
                    teamName = teamName.trim().ifBlank { task.requiredTeamLabel },
                    assignmentRole = assignmentRole.trim().ifBlank { "LEAD" },
                    assignmentStatus = "ACTIVE",
                    isActive = true,
                    isDemonstrationData = false,
                    assignedByUserId = actorUserId,
                    assignedAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )

            val newStatus = if (currentStatus == FieldTaskStatus.UNASSIGNED || currentStatus == FieldTaskStatus.REWORK_REQUIRED) {
                FieldTaskStatus.ASSIGNED
            } else {
                FieldTaskStatus.ASSIGNED
            }
            dao.updateFieldTask(
                task.copy(
                    taskStatus = newStatus.code,
                    requiredTeamLabel = teamName.trim().ifBlank { task.requiredTeamLabel },
                    updatedAtEpochMillis = now
                )
            )

            if (isReassignment) {
                dao.insertFieldTaskUpdateStrict(
                    FieldTaskUpdateEntity(
                        taskId = taskId,
                        updatedByUserId = actorUserId,
                        updateType = FieldTaskUpdateType.REASSIGNED.code,
                        progressPercentage = 0,
                        progressNote = "Reassigned to ${assignee.fullName}: ${reason.trim()}",
                        isDemonstrationData = false,
                        createdAtEpochMillis = now
                    )
                )
            }

            dao.insertFieldTaskStatusHistoryStrict(
                FieldTaskStatusHistoryEntity(
                    taskId = taskId,
                    previousStatus = currentStatus.code,
                    newStatus = newStatus.code,
                    changedByUserId = actorUserId,
                    actorRoleCode = actorRoleCode ?: UserRoleType.SUPERVISOR.roleCode,
                    changeNotes = if (isReassignment) {
                        "Reassigned to ${assignee.fullName}: ${reason.trim()}"
                    } else {
                        "Assigned to ${assignee.fullName}."
                    },
                    isDemonstrationData = false,
                    changedAtEpochMillis = now
                )
            )

            WorkforceMutationResult.Success(
                Unit,
                "${task.taskReference} ${if (isReassignment) "reassigned" else "assigned"} to ${assignee.fullName}."
            )
        }
    }

    override suspend fun acknowledgeFieldTask(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        note: String
    ): WorkforceMutationResult<Unit> {
        val now = System.currentTimeMillis()
        return database.withTransaction {
            val task = dao.getFieldTaskById(taskId)
                ?: return@withTransaction WorkforceMutationResult.Error("Field task #$taskId was not found.")
            val activeAssignments = dao.getActiveAssignmentsForTask(taskId)
            if (!WorkforceSchedulingPolicy.canEmployeeOperateTask(
                    actorUserId = actorUserId,
                    actorRoleCode = actorRoleCode,
                    activeAssignedEmployeeUserIds = activeAssignments.map { it.employeeUserId }.toSet()
                )
            ) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Only an assigned employee or authorised supervisor may acknowledge this task."
                )
            }

            val currentStatus = FieldTaskStatus.fromCode(task.taskStatus)
            if (currentStatus.isTerminal || currentStatus == FieldTaskStatus.COMPLETION_SUBMITTED) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Task cannot be acknowledged while in ${currentStatus.displayLabel} status."
                )
            }

            activeAssignments.filter { it.employeeUserId == actorUserId }.forEach { assignment ->
                dao.updateFieldTaskAssignment(
                    assignment.copy(
                        acknowledgedAtEpochMillis = assignment.acknowledgedAtEpochMillis ?: now,
                        updatedAtEpochMillis = now
                    )
                )
            }

            val nextStatus = if (currentStatus == FieldTaskStatus.ASSIGNED || currentStatus == FieldTaskStatus.REWORK_REQUIRED) {
                FieldTaskStatus.ACKNOWLEDGED
            } else {
                currentStatus
            }

            dao.updateFieldTask(task.copy(taskStatus = nextStatus.code, updatedAtEpochMillis = now))
            dao.insertFieldTaskUpdateStrict(
                FieldTaskUpdateEntity(
                    taskId = taskId,
                    updatedByUserId = actorUserId,
                    updateType = FieldTaskUpdateType.ACKNOWLEDGED.code,
                    progressPercentage = 5,
                    progressNote = note.trim().ifBlank { "Assignment acknowledged by field operator." },
                    isDemonstrationData = false,
                    createdAtEpochMillis = now
                )
            )
            if (nextStatus != currentStatus) {
                dao.insertFieldTaskStatusHistoryStrict(
                    FieldTaskStatusHistoryEntity(
                        taskId = taskId,
                        previousStatus = currentStatus.code,
                        newStatus = nextStatus.code,
                        changedByUserId = actorUserId,
                        actorRoleCode = actorRoleCode ?: UserRoleType.TECHNICIAN.roleCode,
                        changeNotes = note.trim().ifBlank { "Assignment acknowledged." },
                        isDemonstrationData = false,
                        changedAtEpochMillis = now
                    )
                )
            }
            WorkforceMutationResult.Success(Unit, "Task ${task.taskReference} acknowledged.")
        }
    }

    override suspend fun startFieldTask(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        note: String
    ): WorkforceMutationResult<Unit> {
        val now = System.currentTimeMillis()
        return database.withTransaction {
            val task = dao.getFieldTaskById(taskId)
                ?: return@withTransaction WorkforceMutationResult.Error("Field task #$taskId was not found.")
            val activeAssignments = dao.getActiveAssignmentsForTask(taskId)
            if (!WorkforceSchedulingPolicy.canEmployeeOperateTask(
                    actorUserId = actorUserId,
                    actorRoleCode = actorRoleCode,
                    activeAssignedEmployeeUserIds = activeAssignments.map { it.employeeUserId }.toSet()
                )
            ) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Only an assigned employee or authorised supervisor may start this task."
                )
            }
            val currentStatus = FieldTaskStatus.fromCode(task.taskStatus)
            if (currentStatus.isTerminal || currentStatus == FieldTaskStatus.COMPLETION_SUBMITTED) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Cannot start task while status is ${currentStatus.displayLabel}."
                )
            }

            activeAssignments.filter { it.employeeUserId == actorUserId }.forEach { assignment ->
                if (assignment.acknowledgedAtEpochMillis == null) {
                    dao.updateFieldTaskAssignment(
                        assignment.copy(acknowledgedAtEpochMillis = now, updatedAtEpochMillis = now)
                    )
                }
            }

            dao.updateFieldTask(
                task.copy(
                    taskStatus = FieldTaskStatus.IN_PROGRESS.code,
                    updatedAtEpochMillis = now
                )
            )
            dao.insertFieldTaskUpdateStrict(
                FieldTaskUpdateEntity(
                    taskId = taskId,
                    updatedByUserId = actorUserId,
                    updateType = FieldTaskUpdateType.STARTED.code,
                    progressPercentage = 15,
                    progressNote = note.trim().ifBlank { "Field execution started on site." },
                    isDemonstrationData = false,
                    createdAtEpochMillis = now
                )
            )
            dao.insertFieldTaskStatusHistoryStrict(
                FieldTaskStatusHistoryEntity(
                    taskId = taskId,
                    previousStatus = currentStatus.code,
                    newStatus = FieldTaskStatus.IN_PROGRESS.code,
                    changedByUserId = actorUserId,
                    actorRoleCode = actorRoleCode ?: UserRoleType.TECHNICIAN.roleCode,
                    changeNotes = note.trim().ifBlank { "Field work started." },
                    isDemonstrationData = false,
                    changedAtEpochMillis = now
                )
            )
            WorkforceMutationResult.Success(Unit, "Work started on ${task.taskReference}.")
        }
    }

    override suspend fun recordFieldTaskProgress(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        progressPercentage: Int,
        progressNote: String,
        materialsUsedSummary: String
    ): WorkforceMutationResult<Unit> {
        if (progressNote.trim().length < 5) {
            return WorkforceMutationResult.Error("Please enter a progress update note (at least 5 characters).")
        }
        val clampedProgress = progressPercentage.coerceIn(0, 100)
        val now = System.currentTimeMillis()
        return database.withTransaction {
            val task = dao.getFieldTaskById(taskId)
                ?: return@withTransaction WorkforceMutationResult.Error("Field task #$taskId was not found.")
            val activeAssignments = dao.getActiveAssignmentsForTask(taskId)
            if (!WorkforceSchedulingPolicy.canEmployeeOperateTask(
                    actorUserId = actorUserId,
                    actorRoleCode = actorRoleCode,
                    activeAssignedEmployeeUserIds = activeAssignments.map { it.employeeUserId }.toSet()
                )
            ) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Only an assigned employee or authorised supervisor may record progress updates."
                )
            }
            val currentStatus = FieldTaskStatus.fromCode(task.taskStatus)
            if (currentStatus.isTerminal || currentStatus == FieldTaskStatus.COMPLETION_SUBMITTED) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Progress updates cannot be added while task is ${currentStatus.displayLabel}."
                )
            }

            val nextStatus = if (currentStatus == FieldTaskStatus.ASSIGNED ||
                currentStatus == FieldTaskStatus.ACKNOWLEDGED ||
                currentStatus == FieldTaskStatus.REWORK_REQUIRED
            ) {
                FieldTaskStatus.IN_PROGRESS
            } else {
                currentStatus
            }

            val mergedMaterials = mergeMaterials(task.materialsUsedSummary, materialsUsedSummary)
            dao.updateFieldTask(
                task.copy(
                    taskStatus = nextStatus.code,
                    materialsUsedSummary = mergedMaterials,
                    updatedAtEpochMillis = now
                )
            )
            dao.insertFieldTaskUpdateStrict(
                FieldTaskUpdateEntity(
                    taskId = taskId,
                    updatedByUserId = actorUserId,
                    updateType = if (materialsUsedSummary.isNotBlank()) {
                        FieldTaskUpdateType.MATERIALS_LOGGED.code
                    } else {
                        FieldTaskUpdateType.PROGRESS_UPDATE.code
                    },
                    progressPercentage = clampedProgress,
                    progressNote = progressNote.trim(),
                    materialsUsedSummary = materialsUsedSummary.trim(),
                    isDemonstrationData = false,
                    createdAtEpochMillis = now
                )
            )
            if (nextStatus != currentStatus) {
                dao.insertFieldTaskStatusHistoryStrict(
                    FieldTaskStatusHistoryEntity(
                        taskId = taskId,
                        previousStatus = currentStatus.code,
                        newStatus = nextStatus.code,
                        changedByUserId = actorUserId,
                        actorRoleCode = actorRoleCode ?: UserRoleType.TECHNICIAN.roleCode,
                        changeNotes = "Progressed task to In Progress ($clampedProgress%).",
                        isDemonstrationData = false,
                        changedAtEpochMillis = now
                    )
                )
            }
            WorkforceMutationResult.Success(Unit, "Progress ($clampedProgress%) recorded.")
        }
    }

    override suspend fun attachFieldTaskEvidence(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        evidenceType: FieldTaskEvidenceType,
        caption: String,
        fileName: String,
        relativeStoragePath: String,
        mimeType: String,
        fileSizeBytes: Long
    ): WorkforceMutationResult<Long> {
        if (caption.trim().length < 3) {
            return WorkforceMutationResult.Error("Please enter a brief photograph or evidence caption.")
        }
        val isSimulated = evidenceType == FieldTaskEvidenceType.SIMULATED_SITE_PHOTO
        if (!isSimulated && !AttachmentStorageManager.isValidFieldTaskEvidenceMetadata(mimeType, fileSizeBytes)) {
            return WorkforceMutationResult.Error(
                "Invalid evidence attachment metadata. Choose a JPG, PNG, WEBP, PDF, or TXT file up to 10 MB."
            )
        }

        val now = System.currentTimeMillis()
        return database.withTransaction {
            val task = dao.getFieldTaskById(taskId)
                ?: return@withTransaction WorkforceMutationResult.Error("Field task #$taskId was not found.")
            val activeAssignments = dao.getActiveAssignmentsForTask(taskId)
            if (!WorkforceSchedulingPolicy.canEmployeeOperateTask(
                    actorUserId = actorUserId,
                    actorRoleCode = actorRoleCode,
                    activeAssignedEmployeeUserIds = activeAssignments.map { it.employeeUserId }.toSet()
                )
            ) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Only an assigned employee or authorised supervisor may attach task evidence."
                )
            }

            val id = dao.insertFieldTaskEvidenceStrict(
                FieldTaskEvidenceEntity(
                    taskId = taskId,
                    evidenceType = evidenceType.code,
                    caption = caption.trim(),
                    fileName = fileName.trim(),
                    relativeStoragePath = relativeStoragePath.trim(),
                    mimeType = mimeType.trim(),
                    fileSizeBytes = fileSizeBytes,
                    isDemonstrationData = isSimulated,
                    uploadedByUserId = actorUserId,
                    uploadedAtEpochMillis = now
                )
            )
            dao.updateFieldTask(task.copy(updatedAtEpochMillis = now))
            WorkforceMutationResult.Success(id, "Field evidence attached to ${task.taskReference}.")
        }
    }

    override suspend fun submitFieldTaskCompletion(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        completionSummary: String,
        materialsUsedSummary: String
    ): WorkforceMutationResult<Unit> {
        if (completionSummary.trim().length < 8) {
            return WorkforceMutationResult.Error(
                "Please enter a field completion report summary (minimum 8 characters)."
            )
        }
        val now = System.currentTimeMillis()
        return database.withTransaction {
            val task = dao.getFieldTaskById(taskId)
                ?: return@withTransaction WorkforceMutationResult.Error("Field task #$taskId was not found.")
            val activeAssignments = dao.getActiveAssignmentsForTask(taskId)
            if (!WorkforceSchedulingPolicy.canEmployeeOperateTask(
                    actorUserId = actorUserId,
                    actorRoleCode = actorRoleCode,
                    activeAssignedEmployeeUserIds = activeAssignments.map { it.employeeUserId }.toSet()
                )
            ) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Only an assigned employee or authorised supervisor may submit task completion."
                )
            }
            val currentStatus = FieldTaskStatus.fromCode(task.taskStatus)
            if (currentStatus == FieldTaskStatus.UNASSIGNED || currentStatus.isTerminal) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Task cannot be submitted for completion from ${currentStatus.displayLabel} status."
                )
            }

            val mergedMaterials = mergeMaterials(task.materialsUsedSummary, materialsUsedSummary)
            dao.updateFieldTask(
                task.copy(
                    taskStatus = FieldTaskStatus.COMPLETION_SUBMITTED.code,
                    completionSummary = completionSummary.trim(),
                    materialsUsedSummary = mergedMaterials,
                    updatedAtEpochMillis = now
                )
            )
            dao.insertFieldTaskUpdateStrict(
                FieldTaskUpdateEntity(
                    taskId = taskId,
                    updatedByUserId = actorUserId,
                    updateType = FieldTaskUpdateType.COMPLETION_SUBMITTED.code,
                    progressPercentage = 100,
                    progressNote = completionSummary.trim(),
                    materialsUsedSummary = materialsUsedSummary.trim(),
                    isDemonstrationData = false,
                    createdAtEpochMillis = now
                )
            )
            dao.insertFieldTaskStatusHistoryStrict(
                FieldTaskStatusHistoryEntity(
                    taskId = taskId,
                    previousStatus = currentStatus.code,
                    newStatus = FieldTaskStatus.COMPLETION_SUBMITTED.code,
                    changedByUserId = actorUserId,
                    actorRoleCode = actorRoleCode ?: UserRoleType.TECHNICIAN.roleCode,
                    changeNotes = "Completion report submitted for supervisor verification.",
                    isDemonstrationData = false,
                    changedAtEpochMillis = now
                )
            )
            WorkforceMutationResult.Success(
                Unit,
                "Completion report submitted for ${task.taskReference}. Awaiting supervisor approval."
            )
        }
    }

    override suspend fun addSupervisorTaskNote(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        note: String
    ): WorkforceMutationResult<Unit> {
        if (!WorkforceSchedulingPolicy.canManageAndSuperviseFieldTasks(actorRoleCode)) {
            return WorkforceMutationResult.Error(
                "Only Supervisors, Department Managers, Project Managers, or Administrators may add supervisory review notes."
            )
        }
        if (note.trim().length < 4) {
            return WorkforceMutationResult.Error("Supervisor note must be at least 4 characters.")
        }
        val now = System.currentTimeMillis()
        return database.withTransaction {
            val task = dao.getFieldTaskById(taskId)
                ?: return@withTransaction WorkforceMutationResult.Error("Field task #$taskId was not found.")
            dao.insertFieldTaskUpdateStrict(
                FieldTaskUpdateEntity(
                    taskId = taskId,
                    updatedByUserId = actorUserId,
                    updateType = FieldTaskUpdateType.SUPERVISOR_NOTE.code,
                    progressPercentage = if (task.taskStatus == FieldTaskStatus.COMPLETION_SUBMITTED.code ||
                        task.taskStatus == FieldTaskStatus.APPROVED_COMPLETED.code
                    ) 100 else 0,
                    progressNote = note.trim(),
                    isDemonstrationData = false,
                    createdAtEpochMillis = now
                )
            )
            dao.updateFieldTask(
                task.copy(
                    supervisorReviewNotes = note.trim(),
                    updatedAtEpochMillis = now
                )
            )
            WorkforceMutationResult.Success(Unit, "Supervisor note recorded.")
        }
    }

    override suspend fun reviewFieldTaskCompletion(
        actorUserId: Long,
        actorRoleCode: String?,
        taskId: Long,
        approveCompletion: Boolean,
        reviewNotes: String
    ): WorkforceMutationResult<Unit> {
        if (reviewNotes.trim().length < 5) {
            return WorkforceMutationResult.Error(
                "Please provide supervisor review notes (minimum 5 characters)."
            )
        }
        val now = System.currentTimeMillis()
        return database.withTransaction {
            val details = dao.getFieldTaskWithDetailsById(taskId)
                ?: return@withTransaction WorkforceMutationResult.Error("Field task #$taskId was not found.")
            val task = details.task
            val currentStatus = FieldTaskStatus.fromCode(task.taskStatus)
            if (currentStatus != FieldTaskStatus.COMPLETION_SUBMITTED) {
                return@withTransaction WorkforceMutationResult.Error(
                    "Only tasks in Completion Submitted status can be approved or returned for rework."
                )
            }

            val latestSubmission = details.updates
                .filter { it.update.updateType == FieldTaskUpdateType.COMPLETION_SUBMITTED.code }
                .maxByOrNull { it.update.createdAtEpochMillis }

            val authError = WorkforceSchedulingPolicy.validateSupervisorApproval(
                supervisorUserId = actorUserId,
                supervisorRoleCode = actorRoleCode,
                latestSubmitterUserId = latestSubmission?.update?.updatedByUserId
            )
            if (authError != null) return@withTransaction WorkforceMutationResult.Error(authError)

            val resultingStatus = if (approveCompletion) {
                FieldTaskStatus.APPROVED_COMPLETED
            } else {
                FieldTaskStatus.REWORK_REQUIRED
            }
            val updateType = if (approveCompletion) {
                FieldTaskUpdateType.APPROVED
            } else {
                FieldTaskUpdateType.REWORK_REQUESTED
            }

            dao.updateFieldTask(
                task.copy(
                    taskStatus = resultingStatus.code,
                    supervisorReviewNotes = reviewNotes.trim(),
                    reviewedByUserId = actorUserId,
                    reviewedAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            if (approveCompletion) {
                dao.getActiveAssignmentsForTask(taskId).forEach { assignment ->
                    dao.updateFieldTaskAssignment(
                        assignment.copy(
                            assignmentStatus = "COMPLETED",
                            updatedAtEpochMillis = now
                        )
                    )
                }
            }

            dao.insertFieldTaskUpdateStrict(
                FieldTaskUpdateEntity(
                    taskId = taskId,
                    updatedByUserId = actorUserId,
                    updateType = updateType.code,
                    progressPercentage = if (approveCompletion) 100 else 50,
                    progressNote = reviewNotes.trim(),
                    isDemonstrationData = false,
                    createdAtEpochMillis = now
                )
            )
            dao.insertFieldTaskStatusHistoryStrict(
                FieldTaskStatusHistoryEntity(
                    taskId = taskId,
                    previousStatus = currentStatus.code,
                    newStatus = resultingStatus.code,
                    changedByUserId = actorUserId,
                    actorRoleCode = actorRoleCode ?: UserRoleType.SUPERVISOR.roleCode,
                    changeNotes = reviewNotes.trim(),
                    isDemonstrationData = false,
                    changedAtEpochMillis = now
                )
            )

            val verb = if (approveCompletion) "approved and closed" else "returned for rework"
            WorkforceMutationResult.Success(Unit, "Field task ${task.taskReference} $verb.")
        }
    }

    private suspend fun generateUniqueShiftCode(): String {
        var nextSeq = (dao.getMaxShiftId() ?: 0L) + 1L
        while (true) {
            val candidate = String.format(Locale.US, "SHF-%04d", nextSeq)
            if (dao.getShiftByCode(candidate) == null) return candidate
            nextSeq += 1L
        }
    }

    private suspend fun generateUniqueTaskReference(): String {
        var nextSeq = (dao.getMaxFieldTaskId() ?: 0L) + 1L
        while (true) {
            val candidate = String.format(Locale.US, "FTSK-%04d", nextSeq)
            if (dao.getFieldTaskByReference(candidate) == null) return candidate
            nextSeq += 1L
        }
    }

    private fun mergeMaterials(existing: String?, addition: String): String? {
        val trimmedAddition = addition.trim()
        val trimmedExisting = existing?.trim().orEmpty()
        if (trimmedAddition.isBlank()) return trimmedExisting.takeIf { it.isNotBlank() }
        if (trimmedExisting.isBlank()) return trimmedAddition
        if (trimmedExisting.contains(trimmedAddition, ignoreCase = true)) return trimmedExisting
        return "$trimmedExisting; $trimmedAddition"
    }

    private fun WorkShiftWithDetailsRelation.toSummary(): WorkShiftSummary {
        return WorkShiftSummary(
            shiftId = shift.shiftId,
            shiftCode = shift.shiftCode,
            title = shift.title,
            departmentId = shift.departmentId,
            departmentName = department?.name ?: "Department #${shift.departmentId}",
            locationName = shift.locationName,
            shiftDateEpochDay = shift.shiftDateEpochDay,
            startMinutesOfDay = shift.startMinutesOfDay,
            endMinutesOfDay = shift.endMinutesOfDay,
            shiftStatus = WorkShiftStatus.fromCode(shift.shiftStatus),
            supervisorUserId = shift.supervisorUserId,
            supervisorName = supervisor?.fullName,
            notes = shift.notes,
            isDemonstrationData = shift.isDemonstrationData,
            assignments = assignments
                .map { rel ->
                    ShiftAssignmentSummary(
                        shiftAssignmentId = rel.assignment.shiftAssignmentId,
                        shiftId = rel.assignment.shiftId,
                        employeeUserId = rel.assignment.employeeUserId,
                        employeeName = rel.employee?.fullName ?: "Employee #${rel.assignment.employeeUserId}",
                        assignedRole = ShiftCrewRole.fromCode(rel.assignment.assignedRoleLabel),
                        assignmentStatus = ShiftAssignmentStatus.fromCode(rel.assignment.assignmentStatus),
                        acknowledgedAtEpochMillis = rel.assignment.acknowledgedAtEpochMillis,
                        notes = rel.assignment.notes,
                        isDemonstrationData = rel.assignment.isDemonstrationData,
                        assignedByName = rel.assignedBy?.fullName ?: "Scheduler"
                    )
                }
                .sortedBy { it.employeeName.lowercase(Locale.US) },
            updatedAtEpochMillis = shift.updatedAtEpochMillis
        )
    }

    private fun EmployeeAttendanceWithDetailsRelation.toSummary(): EmployeeAttendanceRecord {
        return EmployeeAttendanceRecord(
            attendanceId = attendance.attendanceId,
            employeeUserId = attendance.employeeUserId,
            employeeName = employee?.fullName ?: "Employee #${attendance.employeeUserId}",
            shiftId = attendance.shiftId,
            shiftCode = shift?.shiftCode,
            shiftTitle = shift?.title,
            attendanceDateEpochDay = attendance.attendanceDateEpochDay,
            clockInEpochMillis = attendance.clockInEpochMillis,
            clockOutEpochMillis = attendance.clockOutEpochMillis,
            attendanceStatus = AttendanceStatus.fromCode(attendance.attendanceStatus),
            reasonNote = attendance.reasonNote,
            isLocalPrototypeRecord = attendance.isLocalPrototypeRecord,
            isDemonstrationData = attendance.isDemonstrationData,
            recordedByName = recordedBy?.fullName ?: "System",
            updatedAtEpochMillis = attendance.updatedAtEpochMillis
        )
    }

    private fun WorkforceAvailabilityWithDetailsRelation.toSummary(): WorkforceAvailabilityRecord {
        return WorkforceAvailabilityRecord(
            availabilityId = availability.availabilityId,
            employeeUserId = availability.employeeUserId,
            employeeName = employee?.fullName ?: "Employee #${availability.employeeUserId}",
            departmentId = availability.departmentId,
            departmentName = department?.name,
            startDateEpochDay = availability.startDateEpochDay,
            endDateEpochDay = availability.endDateEpochDay,
            availabilityType = AvailabilityType.fromCode(availability.availabilityType),
            approvalStatus = AvailabilityApprovalStatus.fromCode(availability.approvalStatus),
            reason = availability.reason,
            approvedByName = approvedBy?.fullName,
            approvedAtEpochMillis = availability.approvedAtEpochMillis,
            isDemonstrationData = availability.isDemonstrationData
        )
    }

    private fun FieldTaskWithDetailsRelation.toSummary(todayEpochDay: Long): FieldTaskSummary {
        val status = FieldTaskStatus.fromCode(task.taskStatus)
        val activeAssignments = assignments.filter { it.assignment.isActive }
        val latestUpdateProgress = updates.maxByOrNull { it.update.createdAtEpochMillis }?.update?.progressPercentage
            ?: when (status) {
                FieldTaskStatus.COMPLETION_SUBMITTED, FieldTaskStatus.APPROVED_COMPLETED -> 100
                FieldTaskStatus.IN_PROGRESS -> 25
                else -> 0
            }
        return FieldTaskSummary(
            taskId = task.taskId,
            taskReference = task.taskReference,
            title = task.title,
            description = task.description,
            departmentId = task.departmentId,
            departmentName = department?.name ?: "Department #${task.departmentId}",
            locationDescription = task.locationDescription,
            latitude = task.latitude,
            longitude = task.longitude,
            priority = FieldTaskPriority.fromCode(task.priority),
            dueDateEpochDay = task.dueDateEpochDay,
            category = FieldTaskCategory.fromCode(task.taskCategory),
            linkedMaintenanceRequestId = task.linkedMaintenanceRequestId,
            linkedMaintenanceReference = linkedMaintenanceRequest?.requestReference,
            requiredTeamLabel = task.requiredTeamLabel,
            status = status,
            activeAssignedUserIds = activeAssignments.map { it.assignment.employeeUserId }.toSet(),
            activeAssignedNames = activeAssignments.map {
                it.employee?.fullName ?: "Employee #${it.assignment.employeeUserId}"
            },
            latestProgressPercentage = latestUpdateProgress,
            materialsUsedSummary = task.materialsUsedSummary,
            completionSummary = task.completionSummary,
            supervisorReviewNotes = task.supervisorReviewNotes,
            reviewedByName = reviewedBy?.fullName,
            evidenceCount = evidenceList.size,
            updatesCount = updates.size,
            isOverdue = WorkforceSchedulingPolicy.isFieldTaskOverdue(status, task.dueDateEpochDay, todayEpochDay),
            isDemonstrationData = task.isDemonstrationData,
            updatedAtEpochMillis = task.updatedAtEpochMillis
        )
    }

    private fun FieldTaskWithDetailsRelation.toDetail(todayEpochDay: Long): FieldTaskDetailRecord {
        return FieldTaskDetailRecord(
            summary = toSummary(todayEpochDay),
            assignments = assignments
                .sortedByDescending { it.assignment.assignedAtEpochMillis }
                .map { rel ->
                    FieldTaskAssignmentSummary(
                        taskAssignmentId = rel.assignment.taskAssignmentId,
                        taskId = rel.assignment.taskId,
                        employeeUserId = rel.assignment.employeeUserId,
                        employeeName = rel.employee?.fullName ?: "Employee #${rel.assignment.employeeUserId}",
                        teamName = rel.assignment.teamName,
                        assignmentRole = rel.assignment.assignmentRole,
                        assignmentStatus = rel.assignment.assignmentStatus,
                        acknowledgedAtEpochMillis = rel.assignment.acknowledgedAtEpochMillis,
                        reassignmentReason = rel.assignment.reassignmentReason,
                        isActive = rel.assignment.isActive,
                        assignedByName = rel.assignedBy?.fullName ?: "Supervisor",
                        assignedAtEpochMillis = rel.assignment.assignedAtEpochMillis
                    )
                },
            updates = updates
                .sortedByDescending { it.update.createdAtEpochMillis }
                .map { rel ->
                    FieldTaskUpdateSummary(
                        taskUpdateId = rel.update.taskUpdateId,
                        taskId = rel.update.taskId,
                        updatedByUserId = rel.update.updatedByUserId,
                        updatedByName = rel.updatedBy?.fullName ?: "Staff #${rel.update.updatedByUserId}",
                        updateType = FieldTaskUpdateType.fromCode(rel.update.updateType),
                        progressPercentage = rel.update.progressPercentage,
                        progressNote = rel.update.progressNote,
                        materialsUsedSummary = rel.update.materialsUsedSummary,
                        isDemonstrationData = rel.update.isDemonstrationData,
                        createdAtEpochMillis = rel.update.createdAtEpochMillis
                    )
                },
            evidenceList = evidenceList
                .sortedByDescending { it.evidence.uploadedAtEpochMillis }
                .map { rel ->
                    FieldTaskEvidenceSummary(
                        taskEvidenceId = rel.evidence.taskEvidenceId,
                        taskId = rel.evidence.taskId,
                        evidenceType = FieldTaskEvidenceType.fromCode(rel.evidence.evidenceType),
                        caption = rel.evidence.caption,
                        fileName = rel.evidence.fileName,
                        relativeStoragePath = rel.evidence.relativeStoragePath,
                        mimeType = rel.evidence.mimeType,
                        fileSizeBytes = rel.evidence.fileSizeBytes,
                        isDemonstrationData = rel.evidence.isDemonstrationData,
                        uploadedByUserId = rel.evidence.uploadedByUserId,
                        uploadedByName = rel.uploadedBy?.fullName ?: "Staff #${rel.evidence.uploadedByUserId}",
                        uploadedAtEpochMillis = rel.evidence.uploadedAtEpochMillis
                    )
                },
            statusHistory = statusHistory
                .sortedByDescending { it.history.changedAtEpochMillis }
                .map { rel ->
                    FieldTaskStatusHistorySummary(
                        historyId = rel.history.historyId,
                        taskId = rel.history.taskId,
                        previousStatus = FieldTaskStatus.fromCode(rel.history.previousStatus),
                        newStatus = FieldTaskStatus.fromCode(rel.history.newStatus),
                        changedByName = rel.changedBy?.fullName ?: "Staff #${rel.history.changedByUserId}",
                        actorRoleCode = rel.history.actorRoleCode,
                        changeNotes = rel.history.changeNotes,
                        isDemonstrationData = rel.history.isDemonstrationData,
                        changedAtEpochMillis = rel.history.changedAtEpochMillis
                    )
                }
        )
    }

    private fun MaintenanceOperationalRequestWithDetails.toIntegratedJob(nowEpochMillis: Long): IntegratedMaintenanceJobItem {
        val statusEnum = MaintenanceRequestStatus.fromCode(request.currentStatus)
        val deadline = request.slaDeadlineEpochMillis
        val isOverdue = !statusEnum.isTerminal && deadline != null && deadline < nowEpochMillis
        val locText = location?.let {
            listOf(it.streetName, it.suburbOrArea, it.locationDescription)
                .filter { s -> s.isNotBlank() }
                .joinToString(", ")
        }.orEmpty().ifBlank { "Location not captured" }

        return IntegratedMaintenanceJobItem(
            requestId = request.requestId,
            requestReference = request.requestReference,
            title = request.title,
            categoryName = category.name,
            departmentName = request.assignedDepartmentName ?: "Maintenance Intake",
            priority = request.currentPriority ?: "MEDIUM",
            statusCode = request.currentStatus,
            assignedTechnicianUserId = request.assignedTechnicianUserId,
            assignedTechnicianName = request.assignedTechnicianPublicLabel,
            addressSummary = locText,
            slaDeadlineEpochMillis = deadline,
            isOverdue = isOverdue
        )
    }
}
