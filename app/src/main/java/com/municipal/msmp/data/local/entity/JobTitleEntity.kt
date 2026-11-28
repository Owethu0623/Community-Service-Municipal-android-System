package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Standardized municipal job title and grade classification catalog (Module 5).
 */
@Entity(
    tableName = "job_titles",
    foreignKeys = [
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["title_code"], unique = true),
        Index(value = ["department_id"])
    ]
)
data class JobTitleEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "jobTitleId")
    val jobTitleId: Long = 0L,

    @ColumnInfo(name = "title_code")
    val titleCode: String,

    @ColumnInfo(name = "title_name")
    val titleName: String,

    @ColumnInfo(name = "department_id")
    val departmentId: Long? = null,

    @ColumnInfo(name = "grade_level", defaultValue = "")
    val gradeLevel: String = "",

    @ColumnInfo(name = "default_role_code")
    val defaultRoleCode: String? = null,

    @ColumnInfo(name = "description", defaultValue = "")
    val description: String = "",

    @ColumnInfo(name = "is_management_role", defaultValue = "0")
    val isManagementRole: Boolean = false,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
