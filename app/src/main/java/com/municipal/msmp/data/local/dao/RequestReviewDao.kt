package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.RequestReviewEntity

@Dao
interface RequestReviewDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReview(review: RequestReviewEntity): Long

    @Query("SELECT * FROM request_reviews WHERE maintenance_request_id = :maintenanceRequestId ORDER BY reviewed_at_epoch_millis ASC, reviewId ASC")
    suspend fun getReviewsForRequest(maintenanceRequestId: Long): List<RequestReviewEntity>
}
