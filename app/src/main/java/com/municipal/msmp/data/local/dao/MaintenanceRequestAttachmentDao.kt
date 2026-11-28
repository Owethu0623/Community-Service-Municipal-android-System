package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.MaintenanceRequestAttachmentEntity

@Dao
interface MaintenanceRequestAttachmentDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAttachments(attachments: List<MaintenanceRequestAttachmentEntity>)

    @Query("SELECT * FROM maintenance_request_attachments WHERE maintenance_request_id = :maintenanceRequestId ORDER BY uploaded_at_epoch_millis ASC")
    suspend fun getAttachmentsForRequest(maintenanceRequestId: Long): List<MaintenanceRequestAttachmentEntity>

    @Query("DELETE FROM maintenance_request_attachments WHERE attachmentId = :attachmentId AND maintenance_request_id = :maintenanceRequestId")
    suspend fun deleteAttachmentById(attachmentId: Long, maintenanceRequestId: Long): Int
}
