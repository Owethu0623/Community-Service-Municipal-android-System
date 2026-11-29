package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "procurement_status_history",
    foreignKeys = [
        ForeignKey(
            entity = ProcurementRequestEntity::class,
            parentColumns = ["procurementRequestId"],
            childColumns = ["procurement_request_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PurchaseOrderEntity::class,
            parentColumns = ["purchaseOrderId"],
            childColumns = ["purchase_order_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["changed_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["procurement_request_id"]),
        Index(value = ["purchase_order_id"]),
        Index(value = ["changed_by_user_id"]),
        Index(value = ["changed_at_epoch_millis"])
    ]
)
data class ProcurementStatusHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "historyId")
    val historyId: Long = 0L,

    @ColumnInfo(name = "procurement_request_id")
    val procurementRequestId: Long,

    @ColumnInfo(name = "purchase_order_id")
    val purchaseOrderId: Long? = null,

    @ColumnInfo(name = "previous_status")
    val previousStatus: String? = null,

    @ColumnInfo(name = "new_status")
    val newStatus: String,

    @ColumnInfo(name = "changed_by_user_id")
    val changedByUserId: Long,

    @ColumnInfo(name = "change_reason")
    val changeReason: String,

    @ColumnInfo(name = "changed_at_epoch_millis")
    val changedAtEpochMillis: Long
)
