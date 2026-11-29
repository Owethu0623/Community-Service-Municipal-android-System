package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "inventory_items",
    foreignKeys = [
        ForeignKey(
            entity = InventoryCategoryEntity::class,
            parentColumns = ["categoryId"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = InventoryLocationEntity::class,
            parentColumns = ["locationId"],
            childColumns = ["storage_location_id"],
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
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["item_code"], unique = true),
        Index(value = ["category_id"]),
        Index(value = ["storage_location_id"]),
        Index(value = ["department_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["item_status"])
    ]
)
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "itemId")
    val itemId: Long = 0L,

    @ColumnInfo(name = "item_code")
    val itemCode: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "category_id")
    val categoryId: Long,

    @ColumnInfo(name = "unit_of_measurement")
    val unitOfMeasurement: String,

    @ColumnInfo(name = "quantity_on_hand", defaultValue = "0")
    val quantityOnHand: Double = 0.0,

    @ColumnInfo(name = "reorder_level", defaultValue = "0")
    val reorderLevel: Double = 0.0,

    @ColumnInfo(name = "unit_cost_cents", defaultValue = "0")
    val unitCostCents: Long = 0L,

    @ColumnInfo(name = "storage_location_id")
    val storageLocationId: Long,

    @ColumnInfo(name = "department_id")
    val departmentId: Long,

    @ColumnInfo(name = "item_status", defaultValue = "ACTIVE")
    val itemStatus: String = "ACTIVE",

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
