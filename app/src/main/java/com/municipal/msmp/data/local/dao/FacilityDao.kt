package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.BookingRequirementEntity
import com.municipal.msmp.data.local.entity.FacilityEntity
import com.municipal.msmp.data.local.entity.FacilityImageEntity
import com.municipal.msmp.data.local.entity.FacilityOperatingHoursEntity
import com.municipal.msmp.data.local.entity.FacilityRateEntity
import com.municipal.msmp.data.local.relation.FacilityWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface FacilityDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFacilityIgnore(facility: FacilityEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFacility(facility: FacilityEntity): Long

    @Update
    suspend fun updateFacility(facility: FacilityEntity): Int

    @Query("SELECT COUNT(*) FROM facilities")
    suspend fun countFacilities(): Int

    @Query("SELECT * FROM facilities WHERE facilityId = :facilityId LIMIT 1")
    suspend fun getFacilityById(facilityId: Long): FacilityEntity?

    @Query("SELECT * FROM facilities WHERE facility_code = :code LIMIT 1")
    suspend fun getFacilityByCode(code: String): FacilityEntity?

    @Transaction
    @Query("SELECT * FROM facilities WHERE is_active = 1 ORDER BY name ASC")
    fun observeActiveFacilitiesWithDetails(): Flow<List<FacilityWithDetails>>

    @Transaction
    @Query("SELECT * FROM facilities ORDER BY name ASC")
    fun observeAllFacilitiesWithDetails(): Flow<List<FacilityWithDetails>>

    @Transaction
    @Query("SELECT * FROM facilities WHERE facilityId = :facilityId LIMIT 1")
    fun observeFacilityWithDetailsById(facilityId: Long): Flow<FacilityWithDetails?>

    @Transaction
    @Query("SELECT * FROM facilities WHERE facilityId = :facilityId LIMIT 1")
    suspend fun getFacilityWithDetailsById(facilityId: Long): FacilityWithDetails?

    @Query(
        """
        UPDATE facilities
        SET is_active = :isActive,
            availability_status = :availabilityStatus,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE facilityId = :facilityId
        """
    )
    suspend fun updateFacilityActiveAndAvailability(
        facilityId: Long,
        isActive: Boolean,
        availabilityStatus: String,
        updatedAtEpochMillis: Long
    ): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImages(images: List<FacilityImageEntity>): List<Long>

    @Query("DELETE FROM facility_images WHERE facility_id = :facilityId")
    suspend fun deleteImagesForFacility(facilityId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOperatingHours(hours: List<FacilityOperatingHoursEntity>): List<Long>

    @Query("SELECT * FROM facility_operating_hours WHERE facility_id = :facilityId ORDER BY day_of_week ASC")
    suspend fun getOperatingHoursForFacility(facilityId: Long): List<FacilityOperatingHoursEntity>

    @Query("SELECT * FROM facility_operating_hours WHERE facility_id = :facilityId AND day_of_week = :dayOfWeek LIMIT 1")
    suspend fun getOperatingHoursForDay(facilityId: Long, dayOfWeek: Int): FacilityOperatingHoursEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRates(rates: List<FacilityRateEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRate(rate: FacilityRateEntity): Long

    @Update
    suspend fun updateRate(rate: FacilityRateEntity): Int

    @Query("SELECT * FROM facility_rates WHERE facility_id = :facilityId AND is_active = 1 ORDER BY rateId ASC")
    suspend fun getActiveRatesForFacility(facilityId: Long): List<FacilityRateEntity>

    @Query("UPDATE facility_rates SET is_active = 0, updated_at_epoch_millis = :updatedAt WHERE rateId = :rateId")
    suspend fun deactivateRate(rateId: Long, updatedAt: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequirements(requirements: List<BookingRequirementEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRequirement(requirement: BookingRequirementEntity): Long

    @Update
    suspend fun updateRequirement(requirement: BookingRequirementEntity): Int

    @Query("SELECT * FROM booking_requirements WHERE facility_id = :facilityId AND is_active = 1 ORDER BY display_order ASC, requirementId ASC")
    suspend fun getActiveRequirementsForFacility(facilityId: Long): List<BookingRequirementEntity>

    @Query("UPDATE booking_requirements SET is_active = 0, updated_at_epoch_millis = :updatedAt WHERE requirementId = :requirementId")
    suspend fun deactivateRequirement(requirementId: Long, updatedAt: Long): Int
}
