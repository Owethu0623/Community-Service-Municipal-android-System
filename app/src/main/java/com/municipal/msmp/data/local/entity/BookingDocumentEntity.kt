package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "booking_documents",
    foreignKeys = [
        ForeignKey(
            entity = FacilityBookingEntity::class,
            parentColumns = ["bookingId"],
            childColumns = ["booking_id"],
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
        Index(value = ["booking_id"]),
        Index(value = ["uploaded_by_user_id"])
    ]
)
data class BookingDocumentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "documentId")
    val documentId: Long = 0L,

    @ColumnInfo(name = "booking_id")
    val bookingId: Long,

    @ColumnInfo(name = "uploaded_by_user_id")
    val uploadedByUserId: Long,

    @ColumnInfo(name = "document_type")
    val documentType: String,

    @ColumnInfo(name = "file_name")
    val fileName: String,

    @ColumnInfo(name = "relative_storage_path")
    val relativeStoragePath: String,

    @ColumnInfo(name = "mime_type")
    val mimeType: String,

    @ColumnInfo(name = "file_size_bytes")
    val fileSizeBytes: Long,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "uploaded_at_epoch_millis")
    val uploadedAtEpochMillis: Long
)
