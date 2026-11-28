package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.MaintenanceUpdateEntity

@Dao
interface MaintenanceUpdateDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUpdate(update: MaintenanceUpdateEntity): Long

    @Query("SELECT * FROM maintenance_updates WHERE maintenance_request_id = :maintenanceRequestId ORDER BY created_at_epoch_millis DESC, updateId DESC")
    suspend fun getUpdatesForRequest(maintenanceRequestId: Long): List<MaintenanceUpdateEntity>
}
