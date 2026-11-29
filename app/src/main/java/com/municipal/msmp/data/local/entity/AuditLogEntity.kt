package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Append-only immutable audit trail record across MSMP modules.
 * Updates and deletes are prohibited at both DAO and repository layers.
 */
@Entity(
    tableName = "audit_logs",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["actor_user_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["target_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["actor_user_id"]),
        Index(value = ["target_user_id"]),
        Index(value = ["action_type"]),
        Index(value = ["module_code"]),
        Index(value = ["record_reference"]),
        Index(value = ["created_at_epoch_millis"])
    ]
)
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "auditLogId")
    val auditLogId: Long = 0L,

    @ColumnInfo(name = "actor_user_id")
    val actorUserId: Long? = null,

    @ColumnInfo(name = "actor_name")
    val actorName: String,

    @ColumnInfo(name = "actor_email")
    val actorEmail: String,

    @ColumnInfo(name = "actor_role_code")
    val actorRoleCode: String,

    @ColumnInfo(name = "action_type")
    val actionType: String,

    @ColumnInfo(name = "module_code")
    val moduleCode: String,

    @ColumnInfo(name = "record_reference")
    val recordReference: String,

    @ColumnInfo(name = "target_user_id")
    val targetUserId: Long? = null,

    @ColumnInfo(name = "summary")
    val summary: String,

    @ColumnInfo(name = "details")
    val details: String,

    @ColumnInfo(name = "is_immutable_record", defaultValue = "1")
    val isImmutableRecord: Boolean = true,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
