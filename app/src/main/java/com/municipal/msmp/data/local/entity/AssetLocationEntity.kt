package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "asset_locations",
    foreignKeys = [
        ForeignKey(
            entity = MunicipalAssetEntity::class,
            parentColumns = ["assetId"],
            childColumns = ["asset_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MunicipalWardEntity::class,
            parentColumns = ["wardId"],
            childColumns = ["ward_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = MunicipalSuburbEntity::class,
            parentColumns = ["suburbId"],
            childColumns = ["suburb_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["asset_id"], unique = true),
        Index(value = ["ward_id"]),
        Index(value = ["suburb_id"]),
        Index(value = ["ward_name"]),
        Index(value = ["suburb_name"])
    ]
)
data class AssetLocationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "assetLocationId")
    val assetLocationId: Long = 0L,

    @ColumnInfo(name = "asset_id")
    val assetId: Long,

    @ColumnInfo(name = "ward_id")
    val wardId: Long? = null,

    @ColumnInfo(name = "suburb_id")
    val suburbId: Long? = null,

    @ColumnInfo(name = "ward_name")
    val wardName: String,

    @ColumnInfo(name = "suburb_name")
    val suburbName: String,

    @ColumnInfo(name = "street_address")
    val streetAddress: String,

    @ColumnInfo(name = "landmark")
    val landmark: String? = null,

    @ColumnInfo(name = "location_description")
    val locationDescription: String,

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
