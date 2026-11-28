package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.MaintenanceMaterialEntity

@Dao
interface MaintenanceMaterialDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMaterial(material: MaintenanceMaterialEntity): Long

    @Query("SELECT * FROM maintenance_materials WHERE maintenance_request_id = :maintenanceRequestId ORDER BY recorded_at_epoch_millis DESC, materialUsageId DESC")
    suspend fun getMaterialsForRequest(maintenanceRequestId: Long): List<MaintenanceMaterialEntity>
}
