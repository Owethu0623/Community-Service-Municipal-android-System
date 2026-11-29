package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "municipal_wards",
    indices = [
        Index(value = ["ward_code"], unique = true),
        Index(value = ["ward_name"], unique = true),
        Index(value = ["is_active"])
    ]
)
data class MunicipalWardEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "wardId")
    val wardId: Long = 0L,

    @ColumnInfo(name = "ward_code")
    val wardCode: String,

    @ColumnInfo(name = "ward_name")
    val wardName: String,

    @ColumnInfo(name = "councillor_office_label")
    val councillorOfficeLabel: String? = null,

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
