package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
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
import com.municipal.msmp.data.local.relation.WorkShiftWithDetailsRelation
import com.municipal.msmp.data.local.relation.WorkforceAvailabilityWithDetailsRelation
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkforceSchedulingDao {

    // Shifts & Shift Assignments
    @Transaction
    @Query("SELECT * FROM work_shifts ORDER BY shift_date_epoch_day DESC, start_minutes_of_day ASC, shiftId DESC")
    fun observeAllShifts(): Flow<List<WorkShiftWithDetailsRelation>>

    @Transaction
    @Query("SELECT * FROM work_shifts WHERE shiftId = :shiftId LIMIT 1")
    suspend fun getShiftWithDetailsById(shiftId: Long): WorkShiftWithDetailsRelation?

    @Query("SELECT * FROM work_shifts WHERE shiftId = :shiftId LIMIT 1")
    suspend fun getShiftById(shiftId: Long): WorkShiftEntity?

    @Query("SELECT * FROM work_shifts WHERE LOWER(shift_code) = LOWER(:shiftCode) LIMIT 1")
    suspend fun getShiftByCode(shiftCode: String): WorkShiftEntity?

    @Query("SELECT COUNT(*) FROM work_shifts")
    suspend fun getShiftCount(): Int

    @Query("SELECT MAX(shiftId) FROM work_shifts")
    suspend fun getMaxShiftId(): Long?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertShiftStrict(entity: WorkShiftEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertShiftIgnore(entity: WorkShiftEntity): Long

    @Update
    suspend fun updateShift(entity: WorkShiftEntity)

    @Query("SELECT * FROM shift_assignments WHERE shift_id = :shiftId")
    suspend fun getShiftAssignmentsForShift(shiftId: Long): List<ShiftAssignmentEntity>

    @Query("SELECT * FROM shift_assignments WHERE shiftAssignmentId = :shiftAssignmentId LIMIT 1")
    suspend fun getShiftAssignmentById(shiftAssignmentId: Long): ShiftAssignmentEntity?

    @Query("SELECT * FROM shift_assignments WHERE shift_id = :shiftId AND employee_user_id = :employeeUserId LIMIT 1")
    suspend fun getShiftAssignmentForEmployee(shiftId: Long, employeeUserId: Long): ShiftAssignmentEntity?

    @Query(
        """
        SELECT ws.* FROM work_shifts ws
        INNER JOIN shift_assignments sa ON sa.shift_id = ws.shiftId
        WHERE sa.employee_user_id = :employeeUserId
          AND sa.assignment_status NOT IN ('CANCELLED', 'DECLINED')
          AND ws.shift_status != 'CANCELLED'
          AND ws.shift_date_epoch_day = :shiftDateEpochDay
          AND ws.shiftId != :excludeShiftId
        """
    )
    suspend fun getActiveShiftsForEmployeeOnDate(
        employeeUserId: Long,
        shiftDateEpochDay: Long,
        excludeShiftId: Long = -1L
    ): List<WorkShiftEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertShiftAssignmentStrict(entity: ShiftAssignmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertShiftAssignmentIgnore(entity: ShiftAssignmentEntity): Long

    @Update
    suspend fun updateShiftAssignment(entity: ShiftAssignmentEntity)

    // Availability & Approved Absences
    @Transaction
    @Query("SELECT * FROM workforce_availability ORDER BY start_date_epoch_day DESC, availabilityId DESC")
    fun observeAllAvailability(): Flow<List<WorkforceAvailabilityWithDetailsRelation>>

    @Query("SELECT * FROM workforce_availability WHERE availabilityId = :availabilityId LIMIT 1")
    suspend fun getAvailabilityById(availabilityId: Long): WorkforceAvailabilityEntity?

    @Query(
        """
        SELECT * FROM workforce_availability
        WHERE employee_user_id = :employeeUserId
          AND approval_status = 'APPROVED'
          AND start_date_epoch_day <= :targetDateEpochDay
          AND end_date_epoch_day >= :targetDateEpochDay
        """
    )
    suspend fun getApprovedAvailabilityForEmployeeOnDate(
        employeeUserId: Long,
        targetDateEpochDay: Long
    ): List<WorkforceAvailabilityEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAvailabilityStrict(entity: WorkforceAvailabilityEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAvailabilityIgnore(entity: WorkforceAvailabilityEntity): Long

    @Update
    suspend fun updateAvailability(entity: WorkforceAvailabilityEntity)

    // Employee Attendance (Local Prototype Records)
    @Transaction
    @Query("SELECT * FROM employee_attendance ORDER BY attendance_date_epoch_day DESC, created_at_epoch_millis DESC, attendanceId DESC")
    fun observeAllAttendance(): Flow<List<EmployeeAttendanceWithDetailsRelation>>

    @Query("SELECT * FROM employee_attendance WHERE attendanceId = :attendanceId LIMIT 1")
    suspend fun getAttendanceById(attendanceId: Long): EmployeeAttendanceEntity?

    @Query(
        """
        SELECT * FROM employee_attendance
        WHERE employee_user_id = :employeeUserId
          AND attendance_date_epoch_day = :dateEpochDay
          AND (:shiftId IS NULL OR shift_id = :shiftId)
        ORDER BY created_at_epoch_millis DESC
        LIMIT 1
        """
    )
    suspend fun getLatestAttendanceForEmployeeOnDate(
        employeeUserId: Long,
        dateEpochDay: Long,
        shiftId: Long? = null
    ): EmployeeAttendanceEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAttendanceStrict(entity: EmployeeAttendanceEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAttendanceIgnore(entity: EmployeeAttendanceEntity): Long

    @Update
    suspend fun updateAttendance(entity: EmployeeAttendanceEntity)

    // Field Tasks, Assignments, Progress Updates, Evidence & Status History
    @Transaction
    @Query("SELECT * FROM field_tasks ORDER BY due_date_epoch_day ASC, updated_at_epoch_millis DESC, taskId DESC")
    fun observeAllFieldTasks(): Flow<List<FieldTaskWithDetailsRelation>>

    @Transaction
    @Query("SELECT * FROM field_tasks WHERE taskId = :taskId LIMIT 1")
    fun observeFieldTaskById(taskId: Long): Flow<FieldTaskWithDetailsRelation?>

    @Transaction
    @Query("SELECT * FROM field_tasks WHERE taskId = :taskId LIMIT 1")
    suspend fun getFieldTaskWithDetailsById(taskId: Long): FieldTaskWithDetailsRelation?

    @Query("SELECT * FROM field_tasks WHERE taskId = :taskId LIMIT 1")
    suspend fun getFieldTaskById(taskId: Long): FieldTaskEntity?

    @Query("SELECT * FROM field_tasks WHERE LOWER(task_reference) = LOWER(:taskReference) LIMIT 1")
    suspend fun getFieldTaskByReference(taskReference: String): FieldTaskEntity?

    @Query("SELECT MAX(taskId) FROM field_tasks")
    suspend fun getMaxFieldTaskId(): Long?

    @Query("SELECT COUNT(*) FROM field_tasks")
    suspend fun getFieldTaskCount(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFieldTaskStrict(entity: FieldTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFieldTaskIgnore(entity: FieldTaskEntity): Long

    @Update
    suspend fun updateFieldTask(entity: FieldTaskEntity)

    @Query("SELECT * FROM field_task_assignments WHERE task_id = :taskId AND is_active = 1")
    suspend fun getActiveAssignmentsForTask(taskId: Long): List<FieldTaskAssignmentEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFieldTaskAssignmentStrict(entity: FieldTaskAssignmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFieldTaskAssignmentIgnore(entity: FieldTaskAssignmentEntity): Long

    @Update
    suspend fun updateFieldTaskAssignment(entity: FieldTaskAssignmentEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFieldTaskUpdateStrict(entity: FieldTaskUpdateEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFieldTaskUpdateIgnore(entity: FieldTaskUpdateEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFieldTaskEvidenceStrict(entity: FieldTaskEvidenceEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFieldTaskEvidenceIgnore(entity: FieldTaskEvidenceEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFieldTaskStatusHistoryStrict(entity: FieldTaskStatusHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFieldTaskStatusHistoryIgnore(entity: FieldTaskStatusHistoryEntity): Long
}
