package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Join mapping associating seeded municipal roles with granular RBAC permissions.
 */
@Entity(
    tableName = "role_permissions",
    primaryKeys = ["role_id", "permission_id"],
    foreignKeys = [
        ForeignKey(
            entity = RoleEntity::class,
            parentColumns = ["roleId"],
            childColumns = ["role_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PermissionEntity::class,
            parentColumns = ["permissionId"],
            childColumns = ["permission_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["updated_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["role_id"]),
        Index(value = ["permission_id"]),
        Index(value = ["updated_by_user_id"])
    ]
)
data class RolePermissionEntity(
    @ColumnInfo(name = "role_id")
    val roleId: Long,

    @ColumnInfo(name = "permission_id")
    val permissionId: Long,

    @ColumnInfo(name = "is_granted", defaultValue = "1")
    val isGranted: Boolean = true,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "updated_by_user_id")
    val updatedByUserId: Long? = null,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
