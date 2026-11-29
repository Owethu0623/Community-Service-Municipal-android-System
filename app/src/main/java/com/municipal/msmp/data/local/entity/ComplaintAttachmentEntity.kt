package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "complaint_attachments",
    foreignKeys = [
        ForeignKey(
            entity = ComplaintEntity::class,
            parentColumns = ["complaintId"],
            childColumns = ["complaint_id"],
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
        Index(value = ["complaint_id"]),
        Index(value = ["uploaded_by_user_id"])
    ]
)
data class ComplaintAttachmentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "attachmentId")
    val attachmentId: Long = 0L,

    @ColumnInfo(name = "complaint_id")
    val complaintId: Long,

    @ColumnInfo(name = "uploaded_by_user_id")
    val uploadedByUserId: Long,

    @ColumnInfo(name = "file_name")
    val fileName: String,

    @ColumnInfo(name = "relative_storage_path")
    val relativeStoragePath: String,

    @ColumnInfo(name = "mime_type")
    val mimeType: String,

    @ColumnInfo(name = "file_size_bytes")
    val fileSizeBytes: Long,

    @ColumnInfo(name = "attachment_stage", defaultValue = "INITIAL_SUBMISSION")
    val attachmentStage: String = "INITIAL_SUBMISSION",

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "uploaded_at_epoch_millis")
    val uploadedAtEpochMillis: Long
)
