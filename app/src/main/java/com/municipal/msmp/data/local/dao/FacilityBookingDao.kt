package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.BookingDocumentEntity
import com.municipal.msmp.data.local.entity.BookingRequirementResponseEntity
import com.municipal.msmp.data.local.entity.BookingReviewEntity
import com.municipal.msmp.data.local.entity.BookingStatusHistoryEntity
import com.municipal.msmp.data.local.entity.FacilityBookingEntity
import com.municipal.msmp.data.local.relation.FacilityBookingWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface FacilityBookingDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBooking(booking: FacilityBookingEntity): Long

    @Update
    suspend fun updateBooking(booking: FacilityBookingEntity): Int

    @Query("SELECT MAX(bookingId) FROM facility_bookings")
    suspend fun getMaxBookingId(): Long?

    @Query("SELECT * FROM facility_bookings WHERE bookingId = :bookingId LIMIT 1")
    suspend fun getBookingById(bookingId: Long): FacilityBookingEntity?

    @Query("SELECT * FROM facility_bookings WHERE bookingId = :bookingId AND citizen_user_id = :citizenUserId LIMIT 1")
    suspend fun getCitizenBookingById(bookingId: Long, citizenUserId: Long): FacilityBookingEntity?

    @Transaction
    @Query("SELECT * FROM facility_bookings WHERE bookingId = :bookingId LIMIT 1")
    fun observeBookingWithDetailsById(bookingId: Long): Flow<FacilityBookingWithDetails?>

    @Transaction
    @Query("SELECT * FROM facility_bookings WHERE bookingId = :bookingId LIMIT 1")
    suspend fun getBookingWithDetailsById(bookingId: Long): FacilityBookingWithDetails?

    @Transaction
    @Query("SELECT * FROM facility_bookings WHERE bookingId = :bookingId AND citizen_user_id = :citizenUserId LIMIT 1")
    fun observeCitizenBookingWithDetailsById(
        bookingId: Long,
        citizenUserId: Long
    ): Flow<FacilityBookingWithDetails?>

    @Transaction
    @Query("SELECT * FROM facility_bookings WHERE bookingId = :bookingId AND citizen_user_id = :citizenUserId LIMIT 1")
    suspend fun getCitizenBookingWithDetailsById(
        bookingId: Long,
        citizenUserId: Long
    ): FacilityBookingWithDetails?

    @Transaction
    @Query(
        """
        SELECT * FROM facility_bookings
        WHERE citizen_user_id = :citizenUserId
        ORDER BY updated_at_epoch_millis DESC, bookingId DESC
        """
    )
    fun observeBookingsForCitizen(citizenUserId: Long): Flow<List<FacilityBookingWithDetails>>

    @Transaction
    @Query(
        """
        SELECT * FROM facility_bookings
        WHERE citizen_user_id = :citizenUserId
        ORDER BY updated_at_epoch_millis DESC, bookingId DESC
        """
    )
    suspend fun getBookingsForCitizen(citizenUserId: Long): List<FacilityBookingWithDetails>

    @Transaction
    @Query("SELECT * FROM facility_bookings ORDER BY updated_at_epoch_millis DESC, bookingId DESC")
    fun observeAllBookingsWithDetails(): Flow<List<FacilityBookingWithDetails>>

    @Transaction
    @Query("SELECT * FROM facility_bookings ORDER BY updated_at_epoch_millis DESC, bookingId DESC")
    suspend fun getAllBookingsWithDetails(): List<FacilityBookingWithDetails>

    @Query(
        """
        SELECT * FROM facility_bookings
        WHERE facility_id = :facilityId
          AND booking_date_epoch_day = :epochDay
          AND application_status NOT IN ('DRAFT', 'REJECTED', 'CANCELLED', 'EXPIRED')
          AND confirmation_status != 'CANCELLED'
        ORDER BY start_time_minutes ASC
        """
    )
    suspend fun getActiveBookingsForFacilityOnDate(
        facilityId: Long,
        epochDay: Long
    ): List<FacilityBookingEntity>

    @Query(
        """
        SELECT * FROM facility_bookings
        WHERE facility_id = :facilityId
          AND booking_date_epoch_day BETWEEN :fromEpochDay AND :toEpochDay
          AND application_status NOT IN ('DRAFT', 'REJECTED', 'CANCELLED', 'EXPIRED')
          AND confirmation_status != 'CANCELLED'
        ORDER BY booking_date_epoch_day ASC, start_time_minutes ASC
        """
    )
    suspend fun getActiveBookingsForFacilityInRange(
        facilityId: Long,
        fromEpochDay: Long,
        toEpochDay: Long
    ): List<FacilityBookingEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDocument(document: BookingDocumentEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStatusHistory(history: BookingStatusHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReview(review: BookingReviewEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequirementResponses(responses: List<BookingRequirementResponseEntity>): List<Long>

    @Query("DELETE FROM booking_requirement_responses WHERE booking_id = :bookingId")
    suspend fun deleteRequirementResponsesForBooking(bookingId: Long)

    @Query("SELECT * FROM booking_status_history ORDER BY changed_at_epoch_millis DESC LIMIT :limit")
    fun observeRecentStatusHistory(limit: Int = 100): Flow<List<BookingStatusHistoryEntity>>
}
