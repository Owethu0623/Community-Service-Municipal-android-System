package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "complaint_investigations",
    foreignKeys = [
        ForeignKey(
            entity = ComplaintEntity::class,
            parentColumns = ["complaintId"],
            childColumns = ["complaint_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["investigator_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["complaint_id"]),
        Index(value = ["investigator_user_id"])
    ]
)
data class ComplaintInvestigationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "investigationId")
    val investigationId: Long = 0L,

    @ColumnInfo(name = "complaint_id")
    val complaintId: Long,

    @ColumnInfo(name = "investigator_user_id")
    val investigatorUserId: Long,

    @ColumnInfo(name = "finding_summary")
    val findingSummary: String,

    @ColumnInfo(name = "internal_notes")
    val internalNotes: String,

    @ColumnInfo(name = "evidence_reviewed_summary")
    val evidenceReviewedSummary: String? = null,

    @ColumnInfo(name = "recommended_action")
    val recommendedAction: String? = null,

    @ColumnInfo(name = "is_private", defaultValue = "1")
    val isPrivate: Boolean = true,

    @ColumnInfo(name = "recorded_at_epoch_millis")
    val recordedAtEpochMillis: Long
)
