package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.RequestStatusHistoryEntity

@Dao
interface RequestStatusHistoryDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStatusHistory(entry: RequestStatusHistoryEntity): Long

    @Query("SELECT * FROM request_status_history WHERE maintenance_request_id = :maintenanceRequestId ORDER BY changed_at_epoch_millis ASC, statusHistoryId ASC")
    suspend fun getStatusHistoryForRequest(maintenanceRequestId: Long): List<RequestStatusHistoryEntity>
}
