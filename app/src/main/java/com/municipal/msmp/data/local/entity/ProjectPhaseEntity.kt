package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "project_phases",
    foreignKeys = [
        ForeignKey(
            entity = MunicipalProjectEntity::class,
            parentColumns = ["projectId"],
            childColumns = ["project_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["project_id"]),
        Index(value = ["project_id", "phase_order"])
    ]
)
data class ProjectPhaseEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "phaseId")
    val phaseId: Long = 0L,

    @ColumnInfo(name = "project_id")
    val projectId: Long,

    @ColumnInfo(name = "phase_order", defaultValue = "1")
    val phaseOrder: Int = 1,

    @ColumnInfo(name = "phase_name")
    val phaseName: String,

    @ColumnInfo(name = "objectives")
    val objectives: String,

    @ColumnInfo(name = "deliverables")
    val deliverables: String,

    @ColumnInfo(name = "start_date_epoch_day")
    val startDateEpochDay: Long,

    @ColumnInfo(name = "planned_end_epoch_day")
    val plannedEndEpochDay: Long,

    @ColumnInfo(name = "actual_end_epoch_day")
    val actualEndEpochDay: Long? = null,

    @ColumnInfo(name = "phase_status", defaultValue = "'PLANNED'")
    val status: String = "PLANNED",

    @ColumnInfo(name = "dependency_note")
    val dependencyNote: String? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
