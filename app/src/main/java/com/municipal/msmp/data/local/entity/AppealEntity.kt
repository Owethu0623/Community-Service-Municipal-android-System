package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "appeals",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["appellant_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["assigned_reviewer_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["appeal_reference"], unique = true),
        Index(value = ["appellant_user_id"]),
        Index(value = ["assigned_reviewer_user_id"]),
        Index(value = ["current_status"]),
        Index(value = ["source_module", "source_record_id"])
    ]
)
data class AppealEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "appealId")
    val appealId: Long = 0L,

    @ColumnInfo(name = "appeal_reference")
    val appealReference: String,

    @ColumnInfo(name = "appellant_user_id")
    val appellantUserId: Long,

    @ColumnInfo(name = "source_module")
    val sourceModule: String,

    @ColumnInfo(name = "source_record_id")
    val sourceRecordId: Long,

    @ColumnInfo(name = "source_reference")
    val sourceReference: String,

    @ColumnInfo(name = "original_decision")
    val originalDecision: String,

    @ColumnInfo(name = "original_decision_summary")
    val originalDecisionSummary: String,

    @ColumnInfo(name = "appeal_reason")
    val appealReason: String,

    @ColumnInfo(name = "requested_outcome")
    val requestedOutcome: String,

    @ColumnInfo(name = "current_status", defaultValue = "SUBMITTED")
    val currentStatus: String = "SUBMITTED",

    @ColumnInfo(name = "assigned_reviewer_user_id")
    val assignedReviewerUserId: Long? = null,

    @ColumnInfo(name = "final_outcome")
    val finalOutcome: String? = null,

    @ColumnInfo(name = "final_outcome_reason")
    val finalOutcomeReason: String? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "submitted_at_epoch_millis")
    val submittedAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long,

    @ColumnInfo(name = "closed_at_epoch_millis")
    val closedAtEpochMillis: Long? = null
)
