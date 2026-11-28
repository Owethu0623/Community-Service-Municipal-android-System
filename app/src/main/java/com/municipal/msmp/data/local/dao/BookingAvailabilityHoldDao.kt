package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.BookingAvailabilityHoldEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingAvailabilityHoldDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertHold(hold: BookingAvailabilityHoldEntity): Long

    @Query(
        """
        SELECT * FROM booking_availability_holds
        WHERE facility_id = :facilityId
          AND hold_date_epoch_day = :epochDay
          AND is_active = 1
          AND expires_at_epoch_millis > :nowEpochMillis
        ORDER BY start_time_minutes ASC
        """
    )
    suspend fun getActiveHoldsForFacilityOnDate(
        facilityId: Long,
        epochDay: Long,
        nowEpochMillis: Long
    ): List<BookingAvailabilityHoldEntity>

    @Query(
        """
        SELECT * FROM booking_availability_holds
        WHERE facility_id = :facilityId
          AND hold_date_epoch_day BETWEEN :fromEpochDay AND :toEpochDay
          AND is_active = 1
          AND expires_at_epoch_millis > :nowEpochMillis
        """
    )
    suspend fun getActiveHoldsForFacilityInRange(
        facilityId: Long,
        fromEpochDay: Long,
        toEpochDay: Long,
        nowEpochMillis: Long
    ): List<BookingAvailabilityHoldEntity>

    @Query(
        """
        SELECT * FROM booking_availability_holds
        WHERE is_active = 1 AND expires_at_epoch_millis > :nowEpochMillis
        ORDER BY hold_date_epoch_day ASC, start_time_minutes ASC
        """
    )
    fun observeAllActiveHolds(nowEpochMillis: Long): Flow<List<BookingAvailabilityHoldEntity>>

    @Query("UPDATE booking_availability_holds SET is_active = 0 WHERE holdId = :holdId")
    suspend fun releaseHold(holdId: Long): Int

    @Query("UPDATE booking_availability_holds SET is_active = 0 WHERE booking_id = :bookingId AND is_active = 1")
    suspend fun releaseHoldsForBooking(bookingId: Long): Int
}
