package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "project_milestones",
    foreignKeys = [
        ForeignKey(
            entity = MunicipalProjectEntity::class,
            parentColumns = ["projectId"],
            childColumns = ["project_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProjectPhaseEntity::class,
            parentColumns = ["phaseId"],
            childColumns = ["phase_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["responsible_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["project_id"]),
        Index(value = ["phase_id"]),
        Index(value = ["responsible_user_id"]),
        Index(value = ["milestone_status"]),
        Index(value = ["target_date_epoch_day"])
    ]
)
data class ProjectMilestoneEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "milestoneId")
    val milestoneId: Long = 0L,

    @ColumnInfo(name = "project_id")
    val projectId: Long,

    @ColumnInfo(name = "phase_id")
    val phaseId: Long? = null,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "deliverable")
    val deliverable: String,

    @ColumnInfo(name = "target_date_epoch_day")
    val targetDateEpochDay: Long,

    @ColumnInfo(name = "completed_date_epoch_day")
    val completedDateEpochDay: Long? = null,

    @ColumnInfo(name = "responsible_user_id")
    val responsibleUserId: Long? = null,

    @ColumnInfo(name = "milestone_status", defaultValue = "'PENDING'")
    val status: String = "PENDING",

    @ColumnInfo(name = "is_public_visible", defaultValue = "1")
    val isPublicVisible: Boolean = true,

    @ColumnInfo(name = "verification_notes")
    val verificationNotes: String? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
