package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "applicant_skills",
    foreignKeys = [
        ForeignKey(
            entity = JobApplicationEntity::class,
            parentColumns = ["applicationId"],
            childColumns = ["application_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["application_id"])
    ]
)
data class ApplicantSkillEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "skillId")
    val skillId: Long = 0L,

    @ColumnInfo(name = "application_id")
    val applicationId: Long,

    @ColumnInfo(name = "skill_name")
    val skillName: String,

    @ColumnInfo(name = "proficiency_level", defaultValue = "INTERMEDIATE")
    val proficiencyLevel: String = "INTERMEDIATE",

    @ColumnInfo(name = "years_experience", defaultValue = "0")
    val yearsExperience: Int = 0
)
