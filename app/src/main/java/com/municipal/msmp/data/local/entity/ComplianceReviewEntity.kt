package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Batch 17: Immutable audit trail of compliance evidence reviews and status decisions.
 */
@Entity(
    tableName = "compliance_reviews",
    foreignKeys = [
        ForeignKey(
            entity = ComplianceRequirementEntity::class,
            parentColumns = ["requirementId"],
            childColumns = ["requirement_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ComplianceEvidenceEntity::class,
            parentColumns = ["evidenceId"],
            childColumns = ["evidence_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["reviewer_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["requirement_id"]),
        Index(value = ["evidence_id"]),
        Index(value = ["reviewer_user_id"]),
        Index(value = ["reviewed_at_epoch_millis"])
    ]
)
data class ComplianceReviewEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "reviewId")
    val reviewId: Long = 0L,

    @ColumnInfo(name = "requirement_id")
    val requirementId: Long,

    @ColumnInfo(name = "evidence_id")
    val evidenceId: Long? = null,

    @ColumnInfo(name = "reviewer_user_id")
    val reviewerUserId: Long,

    @ColumnInfo(name = "reviewer_role_code")
    val reviewerRoleCode: String,

    @ColumnInfo(name = "decision")
    val decision: String,

    @ColumnInfo(name = "previous_requirement_status")
    val previousRequirementStatus: String,

    @ColumnInfo(name = "resulting_requirement_status")
    val resultingRequirementStatus: String,

    @ColumnInfo(name = "review_notes")
    val reviewNotes: String,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "reviewed_at_epoch_millis")
    val reviewedAtEpochMillis: Long
)
