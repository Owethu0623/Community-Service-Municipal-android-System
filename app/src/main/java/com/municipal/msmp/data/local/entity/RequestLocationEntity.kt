package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Location record for a maintenance request (one current location per request in Batch 4).
 * Includes optional coordinates and [gisParcelCode] for future Module 10 GIS integration.
 */
@Entity(
    tableName = "request_locations",
    foreignKeys = [
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["maintenance_request_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["maintenance_request_id"], unique = true)
    ]
)
data class RequestLocationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "locationId")
    val locationId: Long = 0L,

    @ColumnInfo(name = "maintenance_request_id")
    val maintenanceRequestId: Long,

    @ColumnInfo(name = "location_description")
    val locationDescription: String,

    @ColumnInfo(name = "street_name")
    val streetName: String,

    @ColumnInfo(name = "suburb_or_area")
    val suburbOrArea: String,

    @ColumnInfo(name = "municipal_ward")
    val municipalWard: String? = null,

    @ColumnInfo(name = "additional_instructions")
    val additionalInstructions: String? = null,

    @ColumnInfo(name = "latitude")
    val latitude: Double? = null,

    @ColumnInfo(name = "longitude")
    val longitude: Double? = null,

    @ColumnInfo(name = "location_source", defaultValue = "MANUAL")
    val locationSource: String = "MANUAL",

    @ColumnInfo(name = "gis_parcel_code")
    val gisParcelCode: String? = null,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
