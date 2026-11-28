package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.RequestPriorityHistoryEntity

@Dao
interface RequestPriorityHistoryDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPriorityHistory(entry: RequestPriorityHistoryEntity): Long

    @Query("SELECT * FROM request_priority_history WHERE maintenance_request_id = :maintenanceRequestId ORDER BY changed_at_epoch_millis ASC, priorityHistoryId ASC")
    suspend fun getPriorityHistoryForRequest(maintenanceRequestId: Long): List<RequestPriorityHistoryEntity>
}
