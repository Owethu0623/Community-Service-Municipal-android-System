package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.AssignmentReassignmentRequestEntity

@Dao
interface AssignmentReassignmentRequestDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReassignmentRequest(request: AssignmentReassignmentRequestEntity): Long

    @Query("SELECT * FROM assignment_reassignment_requests WHERE maintenance_request_id = :maintenanceRequestId ORDER BY requested_at_epoch_millis DESC, reassignmentRequestId DESC")
    suspend fun getForRequest(maintenanceRequestId: Long): List<AssignmentReassignmentRequestEntity>

    @Query(
        """
        UPDATE assignment_reassignment_requests
        SET request_status = :requestStatus,
            reviewed_by_user_id = :reviewedByUserId,
            review_notes = :reviewNotes,
            reviewed_at_epoch_millis = :reviewedAtEpochMillis
        WHERE maintenance_request_id = :maintenanceRequestId AND request_status = 'PENDING'
        """
    )
    suspend fun resolvePendingForRequest(
        maintenanceRequestId: Long,
        requestStatus: String,
        reviewedByUserId: Long,
        reviewNotes: String?,
        reviewedAtEpochMillis: Long
    ): Int
}
