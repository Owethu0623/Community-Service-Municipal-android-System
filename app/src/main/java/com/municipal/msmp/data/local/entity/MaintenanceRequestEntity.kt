package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Core municipal maintenance and service request entity (Module 2).
 *
 * Keeps internal [requestId] separate from the human-readable [requestReference]
 * (e.g. MSR-2026-00001). Prepared with optional workflow fields for future employee batches.
 */
@Entity(
    tableName = "maintenance_requests",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["citizen_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = MaintenanceCategoryEntity::class,
            parentColumns = ["categoryId"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["assigned_technician_user_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["assigned_department_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["duplicate_of_request_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["request_reference"], unique = true),
        Index(value = ["citizen_user_id"]),
        Index(value = ["category_id"]),
        Index(value = ["assigned_technician_user_id"]),
        Index(value = ["current_status"]),
        Index(value = ["assigned_department_id"]),
        Index(value = ["duplicate_of_request_id"])
    ]
)
data class MaintenanceRequestEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "requestId")
    val requestId: Long = 0L,

    @ColumnInfo(name = "request_reference")
    val requestReference: String,

    @ColumnInfo(name = "citizen_user_id")
    val citizenUserId: Long,

    @ColumnInfo(name = "category_id")
    val categoryId: Long,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "current_status", defaultValue = "SUBMITTED")
    val currentStatus: String = "SUBMITTED",

    @ColumnInfo(name = "current_priority")
    val currentPriority: String? = null,

    @ColumnInfo(name = "assigned_department_id")
    val assignedDepartmentId: Long? = null,

    @ColumnInfo(name = "assigned_department_name")
    val assignedDepartmentName: String? = null,

    @ColumnInfo(name = "assigned_technician_user_id")
    val assignedTechnicianUserId: Long? = null,

    @ColumnInfo(name = "assigned_technician_public_label")
    val assignedTechnicianPublicLabel: String? = null,

    @ColumnInfo(name = "sla_deadline_epoch_millis")
    val slaDeadlineEpochMillis: Long? = null,

    @ColumnInfo(name = "duplicate_of_request_id")
    val duplicateOfRequestId: Long? = null,

    @ColumnInfo(name = "submitted_at_epoch_millis")
    val submittedAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long,

    @ColumnInfo(name = "closed_at_epoch_millis")
    val closedAtEpochMillis: Long? = null
)
