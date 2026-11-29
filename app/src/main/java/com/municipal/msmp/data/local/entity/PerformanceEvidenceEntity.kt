package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Batch 17: Supporting documentary evidence attached to a [PerformanceResultEntity].
 */
@Entity(
    tableName = "performance_evidence",
    foreignKeys = [
        ForeignKey(
            entity = PerformanceResultEntity::class,
            parentColumns = ["resultId"],
            childColumns = ["result_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PerformanceIndicatorEntity::class,
            parentColumns = ["indicatorId"],
            childColumns = ["indicator_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["uploaded_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["result_id"]),
        Index(value = ["indicator_id"]),
        Index(value = ["uploaded_by_user_id"])
    ]
)
data class PerformanceEvidenceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "evidenceId")
    val evidenceId: Long = 0L,

    @ColumnInfo(name = "result_id")
    val resultId: Long,

    @ColumnInfo(name = "indicator_id")
    val indicatorId: Long,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "file_name")
    val fileName: String,

    @ColumnInfo(name = "relative_storage_path")
    val relativeStoragePath: String,

    @ColumnInfo(name = "mime_type")
    val mimeType: String,

    @ColumnInfo(name = "file_size_bytes")
    val fileSizeBytes: Long,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "uploaded_by_user_id")
    val uploadedByUserId: Long,

    @ColumnInfo(name = "uploaded_at_epoch_millis")
    val uploadedAtEpochMillis: Long
)
