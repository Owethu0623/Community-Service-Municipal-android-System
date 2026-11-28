package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "shortlistings",
    foreignKeys = [
        ForeignKey(
            entity = JobApplicationEntity::class,
            parentColumns = ["applicationId"],
            childColumns = ["application_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["reviewed_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["application_id"]),
        Index(value = ["reviewed_by_user_id"])
    ]
)
data class ShortlistingEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "shortlistingId")
    val shortlistingId: Long = 0L,

    @ColumnInfo(name = "application_id")
    val applicationId: Long,

    @ColumnInfo(name = "reviewed_by_user_id")
    val reviewedByUserId: Long,

    @ColumnInfo(name = "shortlist_decision")
    val shortlistDecision: String,

    @ColumnInfo(name = "screening_score")
    val screeningScore: Int? = null,

    @ColumnInfo(name = "internal_rationale")
    val internalRationale: String,

    @ColumnInfo(name = "reviewed_at_epoch_millis")
    val reviewedAtEpochMillis: Long
)
