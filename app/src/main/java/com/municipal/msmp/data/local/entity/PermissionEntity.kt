package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Granular permission entity scoped by module code for future RBAC across all 15 MSMP modules.
 */
@Entity(
    tableName = "permissions",
    indices = [
        Index(value = ["permissionCode"], unique = true)
    ]
)
data class PermissionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "permissionId")
    val permissionId: Long = 0L,

    @ColumnInfo(name = "permissionCode")
    val permissionCode: String,

    @ColumnInfo(name = "permission_name")
    val permissionName: String,

    @ColumnInfo(name = "module_code")
    val moduleCode: String,

    @ColumnInfo(name = "description")
    val description: String
)
