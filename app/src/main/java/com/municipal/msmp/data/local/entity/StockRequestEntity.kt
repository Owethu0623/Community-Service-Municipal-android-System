package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_requests",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["requested_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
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
        )
    ],
    indices = [
        Index(value = ["request_reference"], unique = true),
        Index(value = ["requested_by_user_id"]),
        Index(value = ["department_id"]),
        Index(value = ["linked_maintenance_request_id"]),
        Index(value = ["request_status"]),
        Index(value = ["requested_at_epoch_millis"])
    ]
)
data class StockRequestEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "stockRequestId")
    val stockRequestId: Long = 0L,

    @ColumnInfo(name = "request_reference")
    val requestReference: String,

    @ColumnInfo(name = "requested_by_user_id")
    val requestedByUserId: Long,

    @ColumnInfo(name = "department_id")
    val departmentId: Long,

    @ColumnInfo(name = "linked_maintenance_request_id")
    val linkedMaintenanceRequestId: Long? = null,

    @ColumnInfo(name = "purpose")
    val purpose: String,

    @ColumnInfo(name = "urgency_level", defaultValue = "NORMAL")
    val urgencyLevel: String = "NORMAL",

    @ColumnInfo(name = "request_status", defaultValue = "SUBMITTED")
    val requestStatus: String = "SUBMITTED",

    @ColumnInfo(name = "required_by_epoch_day")
    val requiredByEpochDay: Long? = null,

    @ColumnInfo(name = "requested_at_epoch_millis")
    val requestedAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
