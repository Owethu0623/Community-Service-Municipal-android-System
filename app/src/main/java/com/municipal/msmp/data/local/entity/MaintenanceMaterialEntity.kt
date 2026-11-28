package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Operational materials used log per assignment.
 * Structured with optional [inventoryItemCode] for later central inventory integration without
 * mutating stock balances in Batch 5.
 */
@Entity(
    tableName = "maintenance_materials",
    foreignKeys = [
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["maintenance_request_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RequestAssignmentEntity::class,
            parentColumns = ["assignmentId"],
            childColumns = ["assignment_id"],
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
        Index(value = ["maintenance_request_id"]),
        Index(value = ["assignment_id"]),
        Index(value = ["recorded_by_user_id"])
    ]
)
data class MaintenanceMaterialEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "materialUsageId")
    val materialUsageId: Long = 0L,

    @ColumnInfo(name = "maintenance_request_id")
    val maintenanceRequestId: Long,

    @ColumnInfo(name = "assignment_id")
    val assignmentId: Long,

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long,

    @ColumnInfo(name = "material_description")
    val materialDescription: String,

    @ColumnInfo(name = "quantity")
    val quantity: Double,

    @ColumnInfo(name = "unit_of_measurement")
    val unitOfMeasurement: String,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "inventory_item_code")
    val inventoryItemCode: String? = null,

    @ColumnInfo(name = "recorded_at_epoch_millis")
    val recordedAtEpochMillis: Long
)
