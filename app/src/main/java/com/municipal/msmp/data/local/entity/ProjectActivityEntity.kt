package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "project_activities",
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
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["responsible_user_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = ProjectActivityEntity::class,
            parentColumns = ["activityId"],
            childColumns = ["depends_on_activity_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["project_id"]),
        Index(value = ["phase_id"]),
        Index(value = ["responsible_user_id"]),
        Index(value = ["depends_on_activity_id"]),
        Index(value = ["activity_status"])
    ]
)
data class ProjectActivityEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "activityId")
    val activityId: Long = 0L,

    @ColumnInfo(name = "project_id")
    val projectId: Long,

    @ColumnInfo(name = "phase_id")
    val phaseId: Long,

    @ColumnInfo(name = "activity_code")
    val activityCode: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "deliverable")
    val deliverable: String,

    @ColumnInfo(name = "responsible_user_id")
    val responsibleUserId: Long? = null,

    @ColumnInfo(name = "depends_on_activity_id")
    val dependsOnActivityId: Long? = null,

    @ColumnInfo(name = "start_date_epoch_day")
    val startDateEpochDay: Long,

    @ColumnInfo(name = "due_date_epoch_day")
    val dueDateEpochDay: Long,

    @ColumnInfo(name = "completed_date_epoch_day")
    val completedDateEpochDay: Long? = null,

    @ColumnInfo(name = "activity_status", defaultValue = "'PLANNED'")
    val status: String = "PLANNED",

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
