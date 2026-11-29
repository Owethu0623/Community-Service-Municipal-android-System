package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Batch 17: Preserved evidence document submitted against a [ComplianceRequirementEntity].
 * Uploading evidence alone never marks a requirement compliant; an independent review is required.
 */
@Entity(
    tableName = "compliance_evidence",
    foreignKeys = [
        ForeignKey(
            entity = ComplianceRequirementEntity::class,
            parentColumns = ["requirementId"],
            childColumns = ["requirement_id"],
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
        Index(value = ["requirement_id"]),
        Index(value = ["uploaded_by_user_id"]),
        Index(value = ["evidence_status"])
    ]
)
data class ComplianceEvidenceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "evidenceId")
    val evidenceId: Long = 0L,

    @ColumnInfo(name = "requirement_id")
    val requirementId: Long,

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

    @ColumnInfo(name = "evidence_status", defaultValue = "PENDING_REVIEW")
    val evidenceStatus: String = "PENDING_REVIEW",

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "uploaded_by_user_id")
    val uploadedByUserId: Long,

    @ColumnInfo(name = "uploaded_at_epoch_millis")
    val uploadedAtEpochMillis: Long
)
