package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "applicant_employment_history",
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
data class ApplicantEmploymentHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "employmentHistoryId")
    val employmentHistoryId: Long = 0L,

    @ColumnInfo(name = "application_id")
    val applicationId: Long,

    @ColumnInfo(name = "employer_name")
    val employerName: String,

    @ColumnInfo(name = "job_title")
    val jobTitle: String,

    @ColumnInfo(name = "start_date_label")
    val startDateLabel: String,

    @ColumnInfo(name = "end_date_label")
    val endDateLabel: String,

    @ColumnInfo(name = "is_current_role", defaultValue = "0")
    val isCurrentRole: Boolean = false,

    @ColumnInfo(name = "key_duties")
    val keyDuties: String
)
