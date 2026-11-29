package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "inventory_audits",
    foreignKeys = [
        ForeignKey(
            entity = InventoryItemEntity::class,
            parentColumns = ["itemId"],
            childColumns = ["item_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = StockRequestEntity::class,
            parentColumns = ["stockRequestId"],
            childColumns = ["stock_request_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = StockMovementEntity::class,
            parentColumns = ["movementId"],
            childColumns = ["movement_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["actor_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["item_id"]),
        Index(value = ["stock_request_id"]),
        Index(value = ["movement_id"]),
        Index(value = ["action_type"]),
        Index(value = ["actor_user_id"]),
        Index(value = ["created_at_epoch_millis"])
    ]
)
data class InventoryAuditEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "auditId")
    val auditId: Long = 0L,

    @ColumnInfo(name = "item_id")
    val itemId: Long? = null,

    @ColumnInfo(name = "stock_request_id")
    val stockRequestId: Long? = null,

    @ColumnInfo(name = "movement_id")
    val movementId: Long? = null,

    @ColumnInfo(name = "action_type")
    val actionType: String,

    @ColumnInfo(name = "previous_quantity")
    val previousQuantity: Double? = null,

    @ColumnInfo(name = "new_quantity")
    val newQuantity: Double? = null,

    @ColumnInfo(name = "actor_user_id")
    val actorUserId: Long? = null,

    @ColumnInfo(name = "actor_role_code")
    val actorRoleCode: String,

    @ColumnInfo(name = "summary")
    val summary: String,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
