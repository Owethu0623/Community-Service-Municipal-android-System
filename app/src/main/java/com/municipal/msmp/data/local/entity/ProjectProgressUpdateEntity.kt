package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "project_progress_updates",
    foreignKeys = [
        ForeignKey(
            entity = MunicipalProjectEntity::class,
            parentColumns = ["projectId"],
            childColumns = ["project_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["recorded_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["project_id"]),
        Index(value = ["recorded_by_user_id"]),
        Index(value = ["recorded_at_epoch_millis"])
    ]
)
data class ProjectProgressUpdateEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "updateId")
    val updateId: Long = 0L,

    @ColumnInfo(name = "project_id")
    val projectId: Long,

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long,

    @ColumnInfo(name = "previous_progress_percentage")
    val previousProgressPercentage: Int,

    @ColumnInfo(name = "new_progress_percentage")
    val newProgressPercentage: Int,

    @ColumnInfo(name = "summary")
    val summary: String,

    @ColumnInfo(name = "challenges_or_delays")
    val challengesOrDelays: String? = null,

    @ColumnInfo(name = "corrective_action")
    val correctiveAction: String? = null,

    @ColumnInfo(name = "delay_days_reported", defaultValue = "0")
    val delayDaysReported: Int = 0,

    @ColumnInfo(name = "is_significant_update", defaultValue = "0")
    val isSignificantUpdate: Boolean = false,

    @ColumnInfo(name = "has_evidence_attached", defaultValue = "0")
    val hasEvidenceAttached: Boolean = false,

    @ColumnInfo(name = "is_public_visible", defaultValue = "0")
    val isPublicVisible: Boolean = false,

    @ColumnInfo(name = "recorded_at_epoch_millis")
    val recordedAtEpochMillis: Long
)
