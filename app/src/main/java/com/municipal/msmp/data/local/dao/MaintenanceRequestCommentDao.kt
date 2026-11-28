package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.MaintenanceRequestCommentEntity

@Dao
interface MaintenanceRequestCommentDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertComment(comment: MaintenanceRequestCommentEntity): Long

    @Query(
        """
        SELECT * FROM maintenance_request_comments
        WHERE maintenance_request_id = :maintenanceRequestId
          AND comment_visibility = 'CITIZEN_PUBLIC'
        ORDER BY created_at_epoch_millis ASC, commentId ASC
        """
    )
    suspend fun getCitizenVisibleComments(maintenanceRequestId: Long): List<MaintenanceRequestCommentEntity>
}
