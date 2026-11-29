package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_movements",
    foreignKeys = [
        ForeignKey(
            entity = InventoryItemEntity::class,
            parentColumns = ["itemId"],
            childColumns = ["item_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["responsible_employee_user_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = InventoryLocationEntity::class,
            parentColumns = ["locationId"],
            childColumns = ["source_location_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = InventoryLocationEntity::class,
            parentColumns = ["locationId"],
            childColumns = ["destination_location_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = StockRequestEntity::class,
            parentColumns = ["stockRequestId"],
            childColumns = ["linked_stock_request_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["linked_maintenance_request_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = MaintenanceMaterialEntity::class,
            parentColumns = ["materialUsageId"],
            childColumns = ["linked_material_usage_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["movement_reference"], unique = true),
        Index(value = ["item_id"]),
        Index(value = ["movement_type"]),
        Index(value = ["movement_date_epoch_day"]),
        Index(value = ["recorded_at_epoch_millis"]),
        Index(value = ["responsible_employee_user_id"]),
        Index(value = ["source_location_id"]),
        Index(value = ["destination_location_id"]),
        Index(value = ["linked_stock_request_id"]),
        Index(value = ["linked_maintenance_request_id"]),
        Index(value = ["linked_material_usage_id"])
    ]
)
data class StockMovementEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "movementId")
    val movementId: Long = 0L,

    @ColumnInfo(name = "movement_reference")
    val movementReference: String,

    @ColumnInfo(name = "item_id")
    val itemId: Long,

    @ColumnInfo(name = "movement_type")
    val movementType: String,

    @ColumnInfo(name = "quantity")
    val quantity: Double,

    @ColumnInfo(name = "quantity_before")
    val quantityBefore: Double,

    @ColumnInfo(name = "quantity_after")
    val quantityAfter: Double,

    @ColumnInfo(name = "unit_cost_cents", defaultValue = "0")
    val unitCostCents: Long = 0L,

    @ColumnInfo(name = "movement_date_epoch_day")
    val movementDateEpochDay: Long,

    @ColumnInfo(name = "recorded_at_epoch_millis")
    val recordedAtEpochMillis: Long,

    @ColumnInfo(name = "responsible_employee_user_id")
    val responsibleEmployeeUserId: Long? = null,

    @ColumnInfo(name = "source_location_id")
    val sourceLocationId: Long? = null,

    @ColumnInfo(name = "destination_location_id")
    val destinationLocationId: Long? = null,

    @ColumnInfo(name = "linked_stock_request_id")
    val linkedStockRequestId: Long? = null,

    @ColumnInfo(name = "linked_maintenance_request_id")
    val linkedMaintenanceRequestId: Long? = null,

    @ColumnInfo(name = "linked_material_usage_id")
    val linkedMaterialUsageId: Long? = null,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "notes")
    val notes: String? = null
)
