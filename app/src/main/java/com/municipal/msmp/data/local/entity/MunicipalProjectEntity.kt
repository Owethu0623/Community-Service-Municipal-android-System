package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "municipal_projects",
    foreignKeys = [
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["project_manager_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = MunicipalWardEntity::class,
            parentColumns = ["wardId"],
            childColumns = ["ward_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = MunicipalSuburbEntity::class,
            parentColumns = ["suburbId"],
            childColumns = ["suburb_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["project_reference"], unique = true),
        Index(value = ["department_id"]),
        Index(value = ["project_manager_user_id"]),
        Index(value = ["ward_id"]),
        Index(value = ["suburb_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["project_status"]),
        Index(value = ["is_published_to_citizens"])
    ]
)
data class MunicipalProjectEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "projectId")
    val projectId: Long = 0L,

    @ColumnInfo(name = "project_reference")
    val projectReference: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "objectives")
    val objectives: String,

    @ColumnInfo(name = "department_id")
    val departmentId: Long,

    @ColumnInfo(name = "project_manager_user_id")
    val projectManagerUserId: Long,

    @ColumnInfo(name = "location_summary")
    val locationSummary: String,

    @ColumnInfo(name = "ward_id")
    val wardId: Long? = null,

    @ColumnInfo(name = "suburb_id")
    val suburbId: Long? = null,

    @ColumnInfo(name = "latitude")
    val latitude: Double? = null,

    @ColumnInfo(name = "longitude")
    val longitude: Double? = null,

    @ColumnInfo(name = "start_date_epoch_day")
    val startDateEpochDay: Long,

    @ColumnInfo(name = "planned_completion_epoch_day")
    val plannedCompletionEpochDay: Long,

    @ColumnInfo(name = "actual_completion_epoch_day")
    val actualCompletionEpochDay: Long? = null,

    @ColumnInfo(name = "approved_budget_cents", defaultValue = "0")
    val approvedBudgetCents: Long = 0L,

    @ColumnInfo(name = "allocated_budget_cents", defaultValue = "0")
    val allocatedBudgetCents: Long = 0L,

    @ColumnInfo(name = "project_status", defaultValue = "'PLANNED'")
    val status: String = "PLANNED",

    @ColumnInfo(name = "progress_percentage", defaultValue = "0")
    val progressPercentage: Int = 0,

    @ColumnInfo(name = "is_published_to_citizens", defaultValue = "0")
    val isPublishedToCitizens: Boolean = false,

    @ColumnInfo(name = "public_summary")
    val publicSummary: String? = null,

    @ColumnInfo(name = "public_location_label")
    val publicLocationLabel: String? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
