package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Recorded technical or trade skills belonging to an [EmployeeProfileEntity],
 * optionally mapped to a [MaintenanceCategoryEntity] for dispatch skill matching.
 */
@Entity(
    tableName = "employee_skills",
    foreignKeys = [
        ForeignKey(
            entity = EmployeeProfileEntity::class,
            parentColumns = ["employeeProfileId"],
            childColumns = ["employee_profile_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MaintenanceCategoryEntity::class,
            parentColumns = ["categoryId"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["employee_profile_id"]),
        Index(value = ["category_id"])
    ]
)
data class EmployeeSkillEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "employeeSkillId")
    val employeeSkillId: Long = 0L,

    @ColumnInfo(name = "employee_profile_id")
    val employeeProfileId: Long,

    @ColumnInfo(name = "skill_code")
    val skillCode: String,

    @ColumnInfo(name = "skill_name")
    val skillName: String,

    @ColumnInfo(name = "category_id")
    val categoryId: Long? = null,

    @ColumnInfo(name = "proficiency_level", defaultValue = "INTERMEDIATE")
    val proficiencyLevel: String = "INTERMEDIATE",

    @ColumnInfo(name = "verified_at_epoch_millis")
    val verifiedAtEpochMillis: Long
)
