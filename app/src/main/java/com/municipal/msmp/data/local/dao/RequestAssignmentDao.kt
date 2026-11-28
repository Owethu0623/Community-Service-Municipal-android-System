package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.RequestAssignmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RequestAssignmentDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAssignment(assignment: RequestAssignmentEntity): Long

    @Query("SELECT * FROM request_assignments WHERE maintenance_request_id = :maintenanceRequestId AND is_active_assignment = 1 LIMIT 1")
    suspend fun getActiveAssignmentForRequest(maintenanceRequestId: Long): RequestAssignmentEntity?

    @Query("SELECT * FROM request_assignments WHERE maintenance_request_id = :maintenanceRequestId ORDER BY assigned_at_epoch_millis DESC, assignmentId DESC")
    suspend fun getAssignmentsForRequest(maintenanceRequestId: Long): List<RequestAssignmentEntity>

    @Query("SELECT * FROM request_assignments WHERE technician_user_id = :technicianUserId AND is_active_assignment = 1")
    fun observeActiveAssignmentsForTechnician(technicianUserId: Long): Flow<List<RequestAssignmentEntity>>

    @Query(
        """
        UPDATE request_assignments
        SET is_active_assignment = 0,
            assignment_status = :newStatus,
            ended_at_epoch_millis = :endedAtEpochMillis
        WHERE maintenance_request_id = :maintenanceRequestId AND is_active_assignment = 1
        """
    )
    suspend fun closeActiveAssignmentsForRequest(
        maintenanceRequestId: Long,
        newStatus: String,
        endedAtEpochMillis: Long
    ): Int

    @Query(
        """
        UPDATE request_assignments
        SET assignment_status = :status,
            acknowledged_at_epoch_millis = COALESCE(acknowledged_at_epoch_millis, :acknowledgedAt),
            started_at_epoch_millis = COALESCE(started_at_epoch_millis, :startedAt),
            completed_submitted_at_epoch_millis = COALESCE(:completedSubmittedAt, completed_submitted_at_epoch_millis),
            ended_at_epoch_millis = COALESCE(:endedAt, ended_at_epoch_millis)
        WHERE assignmentId = :assignmentId
        """
    )
    suspend fun updateAssignmentLifecycle(
        assignmentId: Long,
        status: String,
        acknowledgedAt: Long?,
        startedAt: Long?,
        completedSubmittedAt: Long?,
        endedAt: Long?
    ): Int
}
