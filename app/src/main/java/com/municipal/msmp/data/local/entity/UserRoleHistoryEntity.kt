package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Append-only role assignment, revocation, and blocked escalation history per user account.
 */
@Entity(
    tableName = "user_role_history",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RoleEntity::class,
            parentColumns = ["roleId"],
            childColumns = ["role_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["changed_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["role_id"]),
        Index(value = ["changed_by_user_id"]),
        Index(value = ["change_action"]),
        Index(value = ["changed_at_epoch_millis"])
    ]
)
data class UserRoleHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "roleHistoryId")
    val roleHistoryId: Long = 0L,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "role_id")
    val roleId: Long,

    @ColumnInfo(name = "role_code")
    val roleCode: String,

    @ColumnInfo(name = "change_action")
    val changeAction: String,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "changed_by_user_id")
    val changedByUserId: Long? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "changed_at_epoch_millis")
    val changedAtEpochMillis: Long
)
