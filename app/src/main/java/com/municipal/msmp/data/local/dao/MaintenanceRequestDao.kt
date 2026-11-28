package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.municipal.msmp.data.local.entity.MaintenanceRequestEntity
import com.municipal.msmp.data.local.relation.MaintenanceOperationalRequestWithDetails
import com.municipal.msmp.data.local.relation.MaintenanceRequestWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface MaintenanceRequestDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRequest(request: MaintenanceRequestEntity): Long

    @Query(
        """
        UPDATE maintenance_requests
        SET category_id = :categoryId,
            title = :title,
            description = :description,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE requestId = :requestId AND citizen_user_id = :citizenUserId
        """
    )
    suspend fun updateCitizenRequestFields(
        requestId: Long,
        citizenUserId: Long,
        categoryId: Long,
        title: String,
        description: String,
        updatedAtEpochMillis: Long
    ): Int

    @Query(
        """
        UPDATE maintenance_requests
        SET current_status = :newStatus,
            updated_at_epoch_millis = :updatedAtEpochMillis,
            closed_at_epoch_millis = :closedAtEpochMillis
        WHERE requestId = :requestId
        """
    )
    suspend fun updateRequestStatus(
        requestId: Long,
        newStatus: String,
        updatedAtEpochMillis: Long,
        closedAtEpochMillis: Long?
    ): Int

    @Query("SELECT MAX(requestId) FROM maintenance_requests")
    suspend fun getMaxRequestId(): Long?

    @Query("SELECT * FROM maintenance_requests WHERE requestId = :requestId LIMIT 1")
    suspend fun getRequestById(requestId: Long): MaintenanceRequestEntity?

    @Query("SELECT * FROM maintenance_requests WHERE request_reference = :reference LIMIT 1")
    suspend fun getRequestByReference(reference: String): MaintenanceRequestEntity?

    @Transaction
    @Query("SELECT * FROM maintenance_requests WHERE requestId = :requestId LIMIT 1")
    suspend fun getRequestWithDetailsById(requestId: Long): MaintenanceRequestWithDetails?

    @Transaction
    @Query("SELECT * FROM maintenance_requests WHERE requestId = :requestId AND citizen_user_id = :citizenUserId LIMIT 1")
    suspend fun getCitizenRequestWithDetailsById(requestId: Long, citizenUserId: Long): MaintenanceRequestWithDetails?

    @Transaction
    @Query("SELECT * FROM maintenance_requests WHERE requestId = :requestId AND citizen_user_id = :citizenUserId LIMIT 1")
    fun observeCitizenRequestWithDetailsById(requestId: Long, citizenUserId: Long): Flow<MaintenanceRequestWithDetails?>

    @Transaction
    @Query("SELECT * FROM maintenance_requests WHERE citizen_user_id = :citizenUserId ORDER BY submitted_at_epoch_millis DESC, requestId DESC")
    fun observeRequestsForCitizenWithDetails(citizenUserId: Long): Flow<List<MaintenanceRequestWithDetails>>

    @Transaction
    @Query("SELECT * FROM maintenance_requests WHERE citizen_user_id = :citizenUserId ORDER BY submitted_at_epoch_millis DESC, requestId DESC")
    suspend fun getRequestsForCitizenWithDetails(citizenUserId: Long): List<MaintenanceRequestWithDetails>

    @Transaction
    @Query("SELECT * FROM maintenance_requests ORDER BY submitted_at_epoch_millis DESC, requestId DESC")
    fun observeAllRequestsOperational(): Flow<List<MaintenanceOperationalRequestWithDetails>>

    @Transaction
    @Query("SELECT * FROM maintenance_requests ORDER BY submitted_at_epoch_millis DESC, requestId DESC")
    suspend fun getAllRequestsOperational(): List<MaintenanceOperationalRequestWithDetails>

    @Transaction
    @Query("SELECT * FROM maintenance_requests WHERE requestId = :requestId LIMIT 1")
    fun observeOperationalRequestById(requestId: Long): Flow<MaintenanceOperationalRequestWithDetails?>

    @Transaction
    @Query("SELECT * FROM maintenance_requests WHERE requestId = :requestId LIMIT 1")
    suspend fun getOperationalRequestById(requestId: Long): MaintenanceOperationalRequestWithDetails?

    @Transaction
    @Query(
        """
        SELECT DISTINCT mr.* FROM maintenance_requests mr
        INNER JOIN request_assignments ra ON ra.maintenance_request_id = mr.requestId
        WHERE ra.technician_user_id = :technicianUserId AND ra.is_active_assignment = 1
        ORDER BY mr.updated_at_epoch_millis DESC, mr.requestId DESC
        """
    )
    fun observeOperationalRequestsForTechnician(technicianUserId: Long): Flow<List<MaintenanceOperationalRequestWithDetails>>

    @Query(
        """
        UPDATE maintenance_requests
        SET current_priority = :priority,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE requestId = :requestId
        """
    )
    suspend fun updateRequestPriority(
        requestId: Long,
        priority: String,
        updatedAtEpochMillis: Long
    ): Int

    @Query(
        """
        UPDATE maintenance_requests
        SET assigned_department_id = :departmentId,
            assigned_department_name = :departmentName,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE requestId = :requestId
        """
    )
    suspend fun updateAssignedDepartment(
        requestId: Long,
        departmentId: Long,
        departmentName: String,
        updatedAtEpochMillis: Long
    ): Int

    @Query(
        """
        UPDATE maintenance_requests
        SET assigned_technician_user_id = :technicianUserId,
            assigned_technician_public_label = :publicLabel,
            current_status = :newStatus,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE requestId = :requestId
        """
    )
    suspend fun updateTechnicianAssignmentOnRequest(
        requestId: Long,
        technicianUserId: Long?,
        publicLabel: String?,
        newStatus: String,
        updatedAtEpochMillis: Long
    ): Int

    @Query(
        """
        UPDATE maintenance_requests
        SET duplicate_of_request_id = :originalRequestId,
            current_status = :newStatus,
            updated_at_epoch_millis = :updatedAtEpochMillis,
            closed_at_epoch_millis = :closedAtEpochMillis
        WHERE requestId = :requestId
        """
    )
    suspend fun markRequestAsDuplicate(
        requestId: Long,
        originalRequestId: Long,
        newStatus: String,
        updatedAtEpochMillis: Long,
        closedAtEpochMillis: Long
    ): Int

    @Query(
        """
        UPDATE maintenance_requests
        SET sla_deadline_epoch_millis = :slaDeadlineEpochMillis,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE requestId = :requestId
        """
    )
    suspend fun updateSlaDeadline(
        requestId: Long,
        slaDeadlineEpochMillis: Long?,
        updatedAtEpochMillis: Long
    ): Int
}
