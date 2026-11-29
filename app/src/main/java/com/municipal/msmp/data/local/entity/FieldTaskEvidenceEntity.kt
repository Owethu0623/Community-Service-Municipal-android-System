package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "field_task_evidence",
    foreignKeys = [
        ForeignKey(
            entity = FieldTaskEntity::class,
            parentColumns = ["taskId"],
            childColumns = ["task_id"],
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
        Index(value = ["task_id"]),
        Index(value = ["uploaded_by_user_id"]),
        Index(value = ["evidence_type"])
    ]
)
data class FieldTaskEvidenceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "taskEvidenceId")
    val taskEvidenceId: Long = 0L,

    @ColumnInfo(name = "task_id")
    val taskId: Long,

    @ColumnInfo(name = "evidence_type")
    val evidenceType: String,

    @ColumnInfo(name = "caption")
    val caption: String,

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
