package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "project_attachments",
    foreignKeys = [
        ForeignKey(
            entity = MunicipalProjectEntity::class,
            parentColumns = ["projectId"],
            childColumns = ["project_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProjectProgressUpdateEntity::class,
            parentColumns = ["updateId"],
            childColumns = ["progress_update_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["uploaded_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["project_id"]),
        Index(value = ["progress_update_id"]),
        Index(value = ["uploaded_by_user_id"]),
        Index(value = ["attachment_category"]),
        Index(value = ["is_confidential"]),
        Index(value = ["is_public_visible"])
    ]
)
data class ProjectAttachmentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "attachmentId")
    val attachmentId: Long = 0L,

    @ColumnInfo(name = "project_id")
    val projectId: Long,

    @ColumnInfo(name = "progress_update_id")
    val progressUpdateId: Long? = null,

    @ColumnInfo(name = "attachment_category")
    val attachmentCategory: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "file_name")
    val fileName: String,

    @ColumnInfo(name = "relative_storage_path")
    val relativeStoragePath: String,

    @ColumnInfo(name = "mime_type")
    val mimeType: String,

    @ColumnInfo(name = "file_size_bytes")
    val fileSizeBytes: Long,

    @ColumnInfo(name = "is_confidential", defaultValue = "0")
    val isConfidential: Boolean = false,

    @ColumnInfo(name = "is_public_visible", defaultValue = "0")
    val isPublicVisible: Boolean = false,

    @ColumnInfo(name = "uploaded_by_user_id")
    val uploadedByUserId: Long? = null,

    @ColumnInfo(name = "uploaded_at_epoch_millis")
    val uploadedAtEpochMillis: Long
)
