package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "interviews",
    foreignKeys = [
        ForeignKey(
            entity = JobApplicationEntity::class,
            parentColumns = ["applicationId"],
            childColumns = ["application_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["scheduled_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["application_id"]),
        Index(value = ["scheduled_by_user_id"]),
        Index(value = ["interview_date_epoch_day"]),
        Index(value = ["interview_status"])
    ]
)
data class InterviewEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "interviewId")
    val interviewId: Long = 0L,

    @ColumnInfo(name = "application_id")
    val applicationId: Long,

    @ColumnInfo(name = "scheduled_by_user_id")
    val scheduledByUserId: Long,

    @ColumnInfo(name = "interview_round", defaultValue = "1")
    val interviewRound: Int = 1,

    @ColumnInfo(name = "interview_date_epoch_day")
    val interviewDateEpochDay: Long,

    @ColumnInfo(name = "start_time_minutes")
    val startTimeMinutes: Int,

    @ColumnInfo(name = "end_time_minutes")
    val endTimeMinutes: Int,

    @ColumnInfo(name = "interview_mode")
    val interviewMode: String,

    @ColumnInfo(name = "location_or_link")
    val locationOrLink: String,

    @ColumnInfo(name = "panel_members_summary")
    val panelMembersSummary: String,

    @ColumnInfo(name = "interview_status", defaultValue = "SCHEDULED")
    val interviewStatus: String = "SCHEDULED",

    @ColumnInfo(name = "applicant_instructions")
    val applicantInstructions: String? = null,

    @ColumnInfo(name = "internal_prep_notes")
    val internalPrepNotes: String? = null,

    @ColumnInfo(name = "candidate_response_status", defaultValue = "PENDING")
    val candidateResponseStatus: String = "PENDING",

    @ColumnInfo(name = "candidate_response_notes")
    val candidateResponseNotes: String? = null,

    @ColumnInfo(name = "candidate_responded_at_epoch_millis")
    val candidateRespondedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
