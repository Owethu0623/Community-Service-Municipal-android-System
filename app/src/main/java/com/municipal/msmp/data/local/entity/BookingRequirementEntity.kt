package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "booking_requirements",
    foreignKeys = [
        ForeignKey(
            entity = FacilityEntity::class,
            parentColumns = ["facilityId"],
            childColumns = ["facility_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["facility_id"])
    ]
)
data class BookingRequirementEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "requirementId")
    val requirementId: Long = 0L,

    @ColumnInfo(name = "facility_id")
    val facilityId: Long,

    @ColumnInfo(name = "requirement_code")
    val requirementCode: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "is_mandatory", defaultValue = "1")
    val isMandatory: Boolean = true,

    @ColumnInfo(name = "requires_document_upload", defaultValue = "0")
    val requiresDocumentUpload: Boolean = false,

    @ColumnInfo(name = "display_order", defaultValue = "0")
    val displayOrder: Int = 0,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
