package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Batch 17: Historical review log for a [RiskEntity], preserving likelihood, impact, score, and status changes.
 */
@Entity(
    tableName = "risk_reviews",
    foreignKeys = [
        ForeignKey(
            entity = RiskEntity::class,
            parentColumns = ["riskId"],
            childColumns = ["risk_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["reviewer_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["risk_id"]),
        Index(value = ["reviewer_user_id"]),
        Index(value = ["reviewed_at_epoch_millis"])
    ]
)
data class RiskReviewEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "riskReviewId")
    val riskReviewId: Long = 0L,

    @ColumnInfo(name = "risk_id")
    val riskId: Long,

    @ColumnInfo(name = "reviewer_user_id")
    val reviewerUserId: Long,

    @ColumnInfo(name = "reviewer_role_code")
    val reviewerRoleCode: String,

    @ColumnInfo(name = "previous_rating")
    val previousRating: String,

    @ColumnInfo(name = "new_rating")
    val newRating: String,

    @ColumnInfo(name = "assessed_likelihood")
    val assessedLikelihood: Int,

    @ColumnInfo(name = "assessed_impact")
    val assessedImpact: Int,

    @ColumnInfo(name = "assessed_score")
    val assessedScore: Int,

    @ColumnInfo(name = "scoring_method")
    val scoringMethod: String,

    @ColumnInfo(name = "resulting_status")
    val resultingStatus: String,

    @ColumnInfo(name = "review_notes")
    val reviewNotes: String,

    @ColumnInfo(name = "next_review_date_epoch_day")
    val nextReviewDateEpochDay: Long,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "reviewed_at_epoch_millis")
    val reviewedAtEpochMillis: Long
)
