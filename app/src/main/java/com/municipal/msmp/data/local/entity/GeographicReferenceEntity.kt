package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "geographic_references",
    indices = [
        Index(value = ["reference_code"], unique = true),
        Index(value = ["entity_type", "entity_id"]),
        Index(value = ["ward_name"]),
        Index(value = ["suburb_name"])
    ]
)
data class GeographicReferenceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "geoRefId")
    val geoRefId: Long = 0L,

    @ColumnInfo(name = "reference_code")
    val referenceCode: String,

    @ColumnInfo(name = "entity_type")
    val entityType: String,

    @ColumnInfo(name = "entity_id")
    val entityId: Long,

    @ColumnInfo(name = "gis_parcel_code")
    val gisParcelCode: String? = null,

    @ColumnInfo(name = "ward_name")
    val wardName: String? = null,

    @ColumnInfo(name = "suburb_name")
    val suburbName: String? = null,

    @ColumnInfo(name = "street_address")
    val streetAddress: String? = null,

    @ColumnInfo(name = "landmark")
    val landmark: String? = null,

    @ColumnInfo(name = "latitude")
    val latitude: Double? = null,

    @ColumnInfo(name = "longitude")
    val longitude: Double? = null,

    @ColumnInfo(name = "coordinate_source", defaultValue = "MANUAL")
    val coordinateSource: String = "MANUAL",

    @ColumnInfo(name = "map_sdk_ready", defaultValue = "0")
    val mapSdkReady: Boolean = false,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
