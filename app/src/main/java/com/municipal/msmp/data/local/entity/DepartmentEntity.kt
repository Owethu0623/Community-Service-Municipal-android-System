package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Canonical municipal department directory shared across Maintenance (Module 2)
 * and future HR / Employee Administration (Module 5).
 */
@Entity(
    tableName = "departments",
    indices = [
        Index(value = ["department_code"], unique = true)
    ]
)
data class DepartmentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "departmentId")
    val departmentId: Long = 0L,

    @ColumnInfo(name = "department_code")
    val departmentCode: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
