package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Immutable file version entry referencing a validated file copied into app-managed storage.
 */
@Entity(
    tableName = "document_versions",
    foreignKeys = [
        ForeignKey(
            entity = DocumentEntity::class,
            parentColumns = ["documentId"],
            childColumns = ["document_id"],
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
        Index(value = ["document_id", "version_number"], unique = true),
        Index(value = ["uploaded_by_user_id"])
    ]
)
data class DocumentVersionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "versionId")
    val versionId: Long = 0L,

    @ColumnInfo(name = "document_id")
    val documentId: Long,

    @ColumnInfo(name = "version_number")
    val versionNumber: Int,

    @ColumnInfo(name = "file_name")
    val fileName: String,

    @ColumnInfo(name = "relative_storage_path")
    val relativeStoragePath: String,

    @ColumnInfo(name = "mime_type")
    val mimeType: String,

    @ColumnInfo(name = "file_size_bytes")
    val fileSizeBytes: Long,

    @ColumnInfo(name = "uploaded_by_user_id")
    val uploadedByUserId: Long,

    @ColumnInfo(name = "change_notes")
    val changeNotes: String? = null,

    @ColumnInfo(name = "uploaded_at_epoch_millis")
    val uploadedAtEpochMillis: Long
)
