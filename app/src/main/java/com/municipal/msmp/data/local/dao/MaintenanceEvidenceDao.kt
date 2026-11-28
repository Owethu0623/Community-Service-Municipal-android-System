package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.MaintenanceEvidenceEntity

@Dao
interface MaintenanceEvidenceDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEvidenceList(evidence: List<MaintenanceEvidenceEntity>)

    @Query("SELECT * FROM maintenance_evidence WHERE maintenance_request_id = :maintenanceRequestId ORDER BY uploaded_at_epoch_millis ASC, evidenceId ASC")
    suspend fun getEvidenceForRequest(maintenanceRequestId: Long): List<MaintenanceEvidenceEntity>

    @Query("SELECT * FROM maintenance_evidence WHERE maintenance_request_id = :maintenanceRequestId AND is_citizen_exposed = 1 ORDER BY uploaded_at_epoch_millis ASC, evidenceId ASC")
    suspend fun getCitizenExposedEvidenceForRequest(maintenanceRequestId: Long): List<MaintenanceEvidenceEntity>
}
