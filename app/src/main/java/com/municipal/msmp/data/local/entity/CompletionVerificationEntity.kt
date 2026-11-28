package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Technician completion submission and independent supervisor verification record.
 * Multiple records per maintenance request are preserved across rework-resubmit cycles.
 */
@Entity(
    tableName = "completion_verifications",
    foreignKeys = [
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["maintenance_request_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RequestAssignmentEntity::class,
            parentColumns = ["assignmentId"],
            childColumns = ["assignment_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["submitted_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["verified_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["maintenance_request_id"]),
        Index(value = ["assignment_id"]),
        Index(value = ["submitted_by_user_id"]),
        Index(value = ["verified_by_user_id"])
    ]
)
data class CompletionVerificationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "verificationId")
    val verificationId: Long = 0L,

    @ColumnInfo(name = "maintenance_request_id")
    val maintenanceRequestId: Long,

    @ColumnInfo(name = "assignment_id")
    val assignmentId: Long,

    @ColumnInfo(name = "submitted_by_user_id")
    val submittedByUserId: Long,

    @ColumnInfo(name = "work_completed_description")
    val workCompletedDescription: String,

    @ColumnInfo(name = "work_completion_date_epoch_millis")
    val workCompletionDateEpochMillis: Long,

    @ColumnInfo(name = "outstanding_issues")
    val outstandingIssues: String? = null,

    @ColumnInfo(name = "technician_comments")
    val technicianComments: String? = null,

    @ColumnInfo(name = "submitted_at_epoch_millis")
    val submittedAtEpochMillis: Long,

    @ColumnInfo(name = "submission_round", defaultValue = "1")
    val submissionRound: Int = 1,

    @ColumnInfo(name = "verification_status", defaultValue = "PENDING_VERIFICATION")
    val verificationStatus: String = "PENDING_VERIFICATION",

    @ColumnInfo(name = "verified_by_user_id")
    val verifiedByUserId: Long? = null,

    @ColumnInfo(name = "verification_comments")
    val verificationComments: String? = null,

    @ColumnInfo(name = "verified_at_epoch_millis")
    val verifiedAtEpochMillis: Long? = null
)
