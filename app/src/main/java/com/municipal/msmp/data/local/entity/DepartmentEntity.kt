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
        Index(value = ["department_code"], unique = true),
        Index(value = ["parent_department_id"]),
        Index(value = ["head_employee_profile_id"])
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

    @ColumnInfo(name = "parent_department_id")
    val parentDepartmentId: Long? = null,

    @ColumnInfo(name = "head_employee_profile_id")
    val headEmployeeProfileId: Long? = null,

    @ColumnInfo(name = "office_location", defaultValue = "")
    val officeLocation: String = "",

    @ColumnInfo(name = "contact_email", defaultValue = "")
    val contactEmail: String = "",

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis", defaultValue = "0")
    val updatedAtEpochMillis: Long = 0L
)
