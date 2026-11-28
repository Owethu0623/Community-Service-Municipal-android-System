package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.RequestLocationEntity

@Dao
interface RequestLocationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocation(location: RequestLocationEntity): Long

    @Query(
        """
        UPDATE request_locations
        SET location_description = :locationDescription,
            street_name = :streetName,
            suburb_or_area = :suburbOrArea,
            municipal_ward = :municipalWard,
            additional_instructions = :additionalInstructions,
            latitude = :latitude,
            longitude = :longitude,
            location_source = :locationSource,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE maintenance_request_id = :maintenanceRequestId
        """
    )
    suspend fun updateLocationForRequest(
        maintenanceRequestId: Long,
        locationDescription: String,
        streetName: String,
        suburbOrArea: String,
        municipalWard: String?,
        additionalInstructions: String?,
        latitude: Double?,
        longitude: Double?,
        locationSource: String,
        updatedAtEpochMillis: Long
    ): Int

    @Query("SELECT * FROM request_locations WHERE maintenance_request_id = :maintenanceRequestId LIMIT 1")
    suspend fun getLocationForRequest(maintenanceRequestId: Long): RequestLocationEntity?
}
