package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Administrative intake review decision record for a maintenance request.
 */
@Entity(
    tableName = "request_reviews",
    foreignKeys = [
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["maintenance_request_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["reviewed_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["duplicate_of_request_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["maintenance_request_id"]),
        Index(value = ["reviewed_by_user_id"]),
        Index(value = ["duplicate_of_request_id"])
    ]
)
data class RequestReviewEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "reviewId")
    val reviewId: Long = 0L,

    @ColumnInfo(name = "maintenance_request_id")
    val maintenanceRequestId: Long,

    @ColumnInfo(name = "reviewed_by_user_id")
    val reviewedByUserId: Long,

    @ColumnInfo(name = "review_decision")
    val reviewDecision: String,

    @ColumnInfo(name = "citizen_facing_explanation")
    val citizenFacingExplanation: String? = null,

    @ColumnInfo(name = "internal_notes")
    val internalNotes: String? = null,

    @ColumnInfo(name = "duplicate_of_request_id")
    val duplicateOfRequestId: Long? = null,

    @ColumnInfo(name = "reviewed_at_epoch_millis")
    val reviewedAtEpochMillis: Long
)
