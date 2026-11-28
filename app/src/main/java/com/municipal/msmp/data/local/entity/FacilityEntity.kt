package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "facilities",
    foreignKeys = [
        ForeignKey(
            entity = FacilityCategoryEntity::class,
            parentColumns = ["categoryId"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["facility_code"], unique = true),
        Index(value = ["category_id"]),
        Index(value = ["is_active"]),
        Index(value = ["availability_status"])
    ]
)
data class FacilityEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "facilityId")
    val facilityId: Long = 0L,

    @ColumnInfo(name = "facility_code")
    val facilityCode: String,

    @ColumnInfo(name = "category_id")
    val categoryId: Long,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "physical_address")
    val physicalAddress: String,

    @ColumnInfo(name = "suburb_or_area")
    val suburbOrArea: String,

    @ColumnInfo(name = "municipal_ward")
    val municipalWard: String? = null,

    @ColumnInfo(name = "capacity")
    val capacity: Int,

    @ColumnInfo(name = "features_summary")
    val featuresSummary: String,

    @ColumnInfo(name = "availability_status", defaultValue = "AVAILABLE")
    val availabilityStatus: String = "AVAILABLE",

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "1")
    val isDemonstrationData: Boolean = true,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
