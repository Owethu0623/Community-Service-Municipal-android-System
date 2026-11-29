package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "municipal_suburbs",
    foreignKeys = [
        ForeignKey(
            entity = MunicipalWardEntity::class,
            parentColumns = ["wardId"],
            childColumns = ["ward_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["suburb_code"], unique = true),
        Index(value = ["ward_id"]),
        Index(value = ["suburb_name"]),
        Index(value = ["is_active"])
    ]
)
data class MunicipalSuburbEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "suburbId")
    val suburbId: Long = 0L,

    @ColumnInfo(name = "suburb_code")
    val suburbCode: String,

    @ColumnInfo(name = "ward_id")
    val wardId: Long,

    @ColumnInfo(name = "suburb_name")
    val suburbName: String,

    @ColumnInfo(name = "postal_code")
    val postalCode: String? = null,

    @ColumnInfo(name = "zone_type", defaultValue = "URBAN_MIXED")
    val zoneType: String = "URBAN_MIXED",

    @ColumnInfo(name = "center_latitude")
    val centerLatitude: Double? = null,

    @ColumnInfo(name = "center_longitude")
    val centerLongitude: Double? = null,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "1")
    val isDemonstrationData: Boolean = true,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
