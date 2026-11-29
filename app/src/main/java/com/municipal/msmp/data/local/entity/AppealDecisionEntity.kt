package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "appeal_decisions",
    foreignKeys = [
        ForeignKey(
            entity = AppealEntity::class,
            parentColumns = ["appealId"],
            childColumns = ["appeal_id"],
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
        Index(value = ["appeal_id"]),
        Index(value = ["reviewer_user_id"])
    ]
)
data class AppealDecisionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "decisionId")
    val decisionId: Long = 0L,

    @ColumnInfo(name = "appeal_id")
    val appealId: Long,

    @ColumnInfo(name = "reviewer_user_id")
    val reviewerUserId: Long,

    @ColumnInfo(name = "previous_status")
    val previousStatus: String? = null,

    @ColumnInfo(name = "new_status")
    val newStatus: String,

    @ColumnInfo(name = "decision_outcome")
    val decisionOutcome: String,

    @ColumnInfo(name = "decision_reason")
    val decisionReason: String,

    @ColumnInfo(name = "remedial_instructions")
    val remedialInstructions: String? = null,

    @ColumnInfo(name = "is_citizen_visible", defaultValue = "1")
    val isCitizenVisible: Boolean = true,

    @ColumnInfo(name = "decided_at_epoch_millis")
    val decidedAtEpochMillis: Long
)
