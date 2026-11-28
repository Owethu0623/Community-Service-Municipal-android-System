package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Municipal role definition entity (e.g., CITIZEN, EMPLOYEE, CANDIDATE, ADMINISTRATOR).
 */
@Entity(
    tableName = "roles",
    indices = [
        Index(value = ["roleCode"], unique = true)
    ]
)
data class RoleEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "roleId")
    val roleId: Long = 0L,

    @ColumnInfo(name = "roleCode")
    val roleCode: String,

    @ColumnInfo(name = "role_name")
    val roleName: String,

    @ColumnInfo(name = "description")
    val description: String
)
