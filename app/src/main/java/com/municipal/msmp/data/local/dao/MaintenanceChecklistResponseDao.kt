package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.MaintenanceChecklistResponseEntity

@Dao
interface MaintenanceChecklistResponseDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertResponses(responses: List<MaintenanceChecklistResponseEntity>)

    @Query("SELECT * FROM maintenance_checklist_responses WHERE maintenance_request_id = :maintenanceRequestId ORDER BY submission_round DESC, responseId ASC")
    suspend fun getResponsesForRequest(maintenanceRequestId: Long): List<MaintenanceChecklistResponseEntity>
}
