package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "project_risks",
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
            childColumns = ["owner_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["project_id"]),
        Index(value = ["owner_user_id"]),
        Index(value = ["risk_severity"]),
        Index(value = ["risk_status"])
    ]
)
data class ProjectRiskEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "riskId")
    val riskId: Long = 0L,

    @ColumnInfo(name = "project_id")
    val projectId: Long,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "risk_severity", defaultValue = "'MEDIUM'")
    val severity: String = "MEDIUM",

    @ColumnInfo(name = "likelihood", defaultValue = "'MEDIUM'")
    val likelihood: String = "MEDIUM",

    @ColumnInfo(name = "mitigation_plan")
    val mitigationPlan: String,

    @ColumnInfo(name = "corrective_action")
    val correctiveAction: String? = null,

    @ColumnInfo(name = "owner_user_id")
    val ownerUserId: Long? = null,

    @ColumnInfo(name = "risk_status", defaultValue = "'OPEN'")
    val status: String = "OPEN",

    @ColumnInfo(name = "identified_epoch_day")
    val identifiedEpochDay: Long,

    @ColumnInfo(name = "resolved_epoch_day")
    val resolvedEpochDay: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
