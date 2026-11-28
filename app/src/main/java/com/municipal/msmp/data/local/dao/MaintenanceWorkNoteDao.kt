package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.MaintenanceWorkNoteEntity

@Dao
interface MaintenanceWorkNoteDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWorkNote(note: MaintenanceWorkNoteEntity): Long

    @Query("SELECT * FROM maintenance_work_notes WHERE maintenance_request_id = :maintenanceRequestId ORDER BY created_at_epoch_millis DESC, workNoteId DESC")
    suspend fun getWorkNotesForRequest(maintenanceRequestId: Long): List<MaintenanceWorkNoteEntity>
}
