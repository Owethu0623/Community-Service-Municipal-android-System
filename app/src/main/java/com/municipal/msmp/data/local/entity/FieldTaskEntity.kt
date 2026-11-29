package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "field_tasks",
    foreignKeys = [
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["linked_maintenance_request_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["reviewed_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["task_reference"], unique = true),
        Index(value = ["department_id"]),
        Index(value = ["linked_maintenance_request_id"]),
        Index(value = ["reviewed_by_user_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["task_status"]),
        Index(value = ["priority"]),
        Index(value = ["due_date_epoch_day"])
    ]
)
data class FieldTaskEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "taskId")
    val taskId: Long = 0L,

    @ColumnInfo(name = "task_reference")
    val taskReference: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "department_id")
    val departmentId: Long,

    @ColumnInfo(name = "location_description")
    val locationDescription: String,

    @ColumnInfo(name = "latitude")
    val latitude: Double? = null,

    @ColumnInfo(name = "longitude")
    val longitude: Double? = null,

    @ColumnInfo(name = "priority", defaultValue = "MEDIUM")
    val priority: String = "MEDIUM",

    @ColumnInfo(name = "due_date_epoch_day")
    val dueDateEpochDay: Long,

    @ColumnInfo(name = "task_category", defaultValue = "FIELD_INSPECTION")
    val taskCategory: String = "FIELD_INSPECTION",

    @ColumnInfo(name = "linked_maintenance_request_id")
    val linkedMaintenanceRequestId: Long? = null,

    @ColumnInfo(name = "required_team_label", defaultValue = "")
    val requiredTeamLabel: String = "",

    @ColumnInfo(name = "task_status", defaultValue = "UNASSIGNED")
    val taskStatus: String = "UNASSIGNED",

    @ColumnInfo(name = "completion_summary")
    val completionSummary: String? = null,

    @ColumnInfo(name = "materials_used_summary")
    val materialsUsedSummary: String? = null,

    @ColumnInfo(name = "supervisor_review_notes")
    val supervisorReviewNotes: String? = null,

    @ColumnInfo(name = "reviewed_by_user_id")
    val reviewedByUserId: Long? = null,

    @ColumnInfo(name = "reviewed_at_epoch_millis")
    val reviewedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
