package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vehicle_assignments",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["vehicleId"],
            childColumns = ["vehicle_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = VehicleDriverEntity::class,
            parentColumns = ["driverId"],
            childColumns = ["driver_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["assigned_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["returned_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["assignment_reference"], unique = true),
        Index(value = ["vehicle_id"]),
        Index(value = ["driver_id"]),
        Index(value = ["department_id"]),
        Index(value = ["assigned_by_user_id"]),
        Index(value = ["returned_by_user_id"]),
        Index(value = ["assignment_status"])
    ]
)
data class VehicleAssignmentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "assignmentId")
    val assignmentId: Long = 0L,

    @ColumnInfo(name = "assignment_reference")
    val assignmentReference: String,

    @ColumnInfo(name = "vehicle_id")
    val vehicleId: Long,

    @ColumnInfo(name = "driver_id")
    val driverId: Long,

    @ColumnInfo(name = "department_id")
    val departmentId: Long,

    @ColumnInfo(name = "assigned_by_user_id")
    val assignedByUserId: Long? = null,

    @ColumnInfo(name = "returned_by_user_id")
    val returnedByUserId: Long? = null,

    @ColumnInfo(name = "purpose")
    val purpose: String,

    @ColumnInfo(name = "assigned_at_epoch_millis")
    val assignedAtEpochMillis: Long,

    @ColumnInfo(name = "expected_return_epoch_day")
    val expectedReturnEpochDay: Long? = null,

    @ColumnInfo(name = "returned_at_epoch_millis")
    val returnedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "start_mileage_km")
    val startMileageKm: Long,

    @ColumnInfo(name = "end_mileage_km")
    val endMileageKm: Long? = null,

    @ColumnInfo(name = "assignment_status", defaultValue = "ACTIVE")
    val assignmentStatus: String = "ACTIVE",

    @ColumnInfo(name = "return_condition_notes")
    val returnConditionNotes: String? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
