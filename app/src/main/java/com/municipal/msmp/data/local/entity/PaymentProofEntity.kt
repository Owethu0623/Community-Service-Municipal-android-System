package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "payment_proofs",
    foreignKeys = [
        ForeignKey(
            entity = PaymentEntity::class,
            parentColumns = ["paymentId"],
            childColumns = ["payment_id"],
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
        Index(value = ["payment_id"]),
        Index(value = ["uploaded_by_user_id"])
    ]
)
data class PaymentProofEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "proofId")
    val proofId: Long = 0L,

    @ColumnInfo(name = "payment_id")
    val paymentId: Long,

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

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "uploaded_at_epoch_millis")
    val uploadedAtEpochMillis: Long
)
