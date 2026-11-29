package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Persistent applicant profile owned 1-to-1 by a user (primarily [UserRoleType.CANDIDATE] or
 * job-seeking [UserRoleType.CITIZEN]) so contact, ID, address, summary, qualifications, employment
 * history, skills, and licences pre-fill municipal job applications.
 */
@Entity(
    tableName = "candidate_profiles",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["user_id"], unique = true),
        Index(value = ["national_id_number"])
    ]
)
data class CandidateProfileEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "candidateProfileId")
    val candidateProfileId: Long = 0L,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "national_id_number")
    val nationalIdNumber: String? = null,

    @ColumnInfo(name = "residential_address", defaultValue = "")
    val residentialAddress: String = "",

    @ColumnInfo(name = "preferred_city_or_ward", defaultValue = "")
    val preferredCityOrWard: String = "",

    @ColumnInfo(name = "professional_summary", defaultValue = "")
    val professionalSummary: String = "",

    @ColumnInfo(name = "highest_qualification_summary", defaultValue = "")
    val highestQualificationSummary: String = "",

    @ColumnInfo(name = "years_experience_total", defaultValue = "0")
    val yearsExperienceTotal: Int = 0,

    @ColumnInfo(name = "is_profile_complete", defaultValue = "0")
    val isProfileComplete: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
