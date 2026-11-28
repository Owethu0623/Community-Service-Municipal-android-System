package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.municipal.msmp.data.local.entity.BookingCancellationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingCancellationDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCancellationRequest(request: BookingCancellationEntity): Long

    @Update
    suspend fun updateCancellationRequest(request: BookingCancellationEntity): Int

    @Query("SELECT * FROM booking_cancellations WHERE cancellationId = :cancellationId LIMIT 1")
    suspend fun getById(cancellationId: Long): BookingCancellationEntity?

    @Query("SELECT * FROM booking_cancellations WHERE booking_id = :bookingId ORDER BY requested_at_epoch_millis DESC")
    suspend fun getForBooking(bookingId: Long): List<BookingCancellationEntity>

    @Query("SELECT * FROM booking_cancellations WHERE review_decision = 'PENDING' ORDER BY requested_at_epoch_millis ASC")
    fun observePendingChangeRequests(): Flow<List<BookingCancellationEntity>>
}
