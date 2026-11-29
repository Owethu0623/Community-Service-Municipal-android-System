package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "supplier_documents",
    foreignKeys = [
        ForeignKey(
            entity = SupplierEntity::class,
            parentColumns = ["supplierId"],
            childColumns = ["supplier_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["uploaded_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["supplier_id"]),
        Index(value = ["document_type"]),
        Index(value = ["uploaded_by_user_id"]),
        Index(value = ["expiry_epoch_day"])
    ]
)
data class SupplierDocumentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "documentId")
    val documentId: Long = 0L,

    @ColumnInfo(name = "supplier_id")
    val supplierId: Long,

    @ColumnInfo(name = "document_type")
    val documentType: String,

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

    @ColumnInfo(name = "expiry_epoch_day")
    val expiryEpochDay: Long? = null,

    @ColumnInfo(name = "is_verified", defaultValue = "0")
    val isVerified: Boolean = false,

    @ColumnInfo(name = "is_confidential", defaultValue = "1")
    val isConfidential: Boolean = true,

    @ColumnInfo(name = "uploaded_by_user_id")
    val uploadedByUserId: Long? = null,

    @ColumnInfo(name = "uploaded_at_epoch_millis")
    val uploadedAtEpochMillis: Long
)
