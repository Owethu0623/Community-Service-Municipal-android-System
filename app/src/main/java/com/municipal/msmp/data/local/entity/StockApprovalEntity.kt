package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_approvals",
    foreignKeys = [
        ForeignKey(
            entity = StockRequestEntity::class,
            parentColumns = ["stockRequestId"],
            childColumns = ["stock_request_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["reviewer_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["stock_request_id"]),
        Index(value = ["approval_stage"]),
        Index(value = ["reviewer_user_id"])
    ]
)
data class StockApprovalEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "approvalId")
    val approvalId: Long = 0L,

    @ColumnInfo(name = "stock_request_id")
    val stockRequestId: Long,

    @ColumnInfo(name = "approval_stage")
    val approvalStage: String,

    @ColumnInfo(name = "decision")
    val decision: String,

    @ColumnInfo(name = "reviewer_user_id")
    val reviewerUserId: Long,

    @ColumnInfo(name = "comments")
    val comments: String? = null,

    @ColumnInfo(name = "decided_at_epoch_millis")
    val decidedAtEpochMillis: Long
)
