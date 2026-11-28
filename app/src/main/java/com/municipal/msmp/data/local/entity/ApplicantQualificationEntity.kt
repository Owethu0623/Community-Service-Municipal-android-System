package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "applicant_qualifications",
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
data class ApplicantQualificationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "qualificationId")
    val qualificationId: Long = 0L,

    @ColumnInfo(name = "application_id")
    val applicationId: Long,

    @ColumnInfo(name = "qualification_title")
    val qualificationTitle: String,

    @ColumnInfo(name = "institution_name")
    val institutionName: String,

    @ColumnInfo(name = "nqf_or_level")
    val nqfOrLevel: String,

    @ColumnInfo(name = "completion_year")
    val completionYear: String,

    @ColumnInfo(name = "is_completed", defaultValue = "1")
    val isCompleted: Boolean = true
)
