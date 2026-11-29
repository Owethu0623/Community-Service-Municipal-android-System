package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "candidate_skills",
    foreignKeys = [
        ForeignKey(
            entity = CandidateProfileEntity::class,
            parentColumns = ["candidateProfileId"],
            childColumns = ["candidate_profile_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["candidate_profile_id"])
    ]
)
data class CandidateSkillEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "skillId")
    val skillId: Long = 0L,

    @ColumnInfo(name = "candidate_profile_id")
    val candidateProfileId: Long,

    @ColumnInfo(name = "skill_name")
    val skillName: String,

    @ColumnInfo(name = "proficiency_level", defaultValue = "INTERMEDIATE")
    val proficiencyLevel: String = "INTERMEDIATE",

    @ColumnInfo(name = "years_experience", defaultValue = "0")
    val yearsExperience: Int = 0
)
