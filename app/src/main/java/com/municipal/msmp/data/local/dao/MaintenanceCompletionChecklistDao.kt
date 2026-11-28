package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.MaintenanceCompletionChecklistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MaintenanceCompletionChecklistDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChecklistItems(items: List<MaintenanceCompletionChecklistEntity>)

    @Query("SELECT * FROM maintenance_completion_checklists WHERE is_active = 1 ORDER BY display_order ASC, checklistItemId ASC")
    fun observeActiveChecklistItems(): Flow<List<MaintenanceCompletionChecklistEntity>>

    @Query("SELECT * FROM maintenance_completion_checklists WHERE is_active = 1 ORDER BY display_order ASC, checklistItemId ASC")
    suspend fun getActiveChecklistItems(): List<MaintenanceCompletionChecklistEntity>
}
