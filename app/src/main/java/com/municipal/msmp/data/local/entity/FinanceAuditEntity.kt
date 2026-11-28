package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "finance_audit_logs",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["actor_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["entity_type", "entity_id"]),
        Index(value = ["actor_user_id"]),
        Index(value = ["created_at_epoch_millis"])
    ]
)
data class FinanceAuditEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "auditId")
    val auditId: Long = 0L,

    @ColumnInfo(name = "entity_type")
    val entityType: String,

    @ColumnInfo(name = "entity_id")
    val entityId: Long,

    @ColumnInfo(name = "action")
    val action: String,

    @ColumnInfo(name = "actor_user_id")
    val actorUserId: Long? = null,

    @ColumnInfo(name = "actor_role_code")
    val actorRoleCode: String? = null,

    @ColumnInfo(name = "summary")
    val summary: String,

    @ColumnInfo(name = "details")
    val details: String? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
