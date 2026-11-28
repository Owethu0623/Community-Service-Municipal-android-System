package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "facility_images",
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
data class FacilityImageEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "imageId")
    val imageId: Long = 0L,

    @ColumnInfo(name = "facility_id")
    val facilityId: Long,

    @ColumnInfo(name = "image_title")
    val imageTitle: String,

    @ColumnInfo(name = "image_caption")
    val imageCaption: String,

    @ColumnInfo(name = "relative_storage_path")
    val relativeStoragePath: String? = null,

    @ColumnInfo(name = "placeholder_key")
    val placeholderKey: String,

    @ColumnInfo(name = "display_order", defaultValue = "0")
    val displayOrder: Int = 0,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "1")
    val isDemonstrationData: Boolean = true,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
