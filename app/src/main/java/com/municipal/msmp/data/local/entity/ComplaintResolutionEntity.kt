package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "complaint_resolutions",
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
            childColumns = ["resolved_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["complaint_id"], unique = true),
        Index(value = ["resolved_by_user_id"])
    ]
)
data class ComplaintResolutionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "resolutionId")
    val resolutionId: Long = 0L,

    @ColumnInfo(name = "complaint_id")
    val complaintId: Long,

    @ColumnInfo(name = "resolved_by_user_id")
    val resolvedByUserId: Long,

    @ColumnInfo(name = "outcome_status")
    val outcomeStatus: String,

    @ColumnInfo(name = "resolution_summary")
    val resolutionSummary: String,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "corrective_action")
    val correctiveAction: String? = null,

    @ColumnInfo(name = "is_appealable", defaultValue = "1")
    val isAppealable: Boolean = true,

    @ColumnInfo(name = "resolved_at_epoch_millis")
    val resolvedAtEpochMillis: Long
)
