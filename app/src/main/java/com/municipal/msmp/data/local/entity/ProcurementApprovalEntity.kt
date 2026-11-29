package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "procurement_approvals",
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
            childColumns = ["approver_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["procurement_request_id"]),
        Index(value = ["purchase_order_id"]),
        Index(value = ["approver_user_id"]),
        Index(value = ["approval_stage"])
    ]
)
data class ProcurementApprovalEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "approvalId")
    val approvalId: Long = 0L,

    @ColumnInfo(name = "procurement_request_id")
    val procurementRequestId: Long,

    @ColumnInfo(name = "purchase_order_id")
    val purchaseOrderId: Long? = null,

    @ColumnInfo(name = "approval_stage")
    val approvalStage: String,

    @ColumnInfo(name = "decision")
    val decision: String,

    @ColumnInfo(name = "approver_user_id")
    val approverUserId: Long,

    @ColumnInfo(name = "approver_role_code")
    val approverRoleCode: String,

    @ColumnInfo(name = "comments")
    val comments: String,

    @ColumnInfo(name = "decided_at_epoch_millis")
    val decidedAtEpochMillis: Long
)
