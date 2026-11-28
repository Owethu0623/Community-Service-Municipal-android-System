package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "interview_evaluations",
    foreignKeys = [
        ForeignKey(
            entity = InterviewEntity::class,
            parentColumns = ["interviewId"],
            childColumns = ["interview_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = JobApplicationEntity::class,
            parentColumns = ["applicationId"],
            childColumns = ["application_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["evaluator_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["interview_id"]),
        Index(value = ["application_id"]),
        Index(value = ["evaluator_user_id"])
    ]
)
data class InterviewEvaluationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "evaluationId")
    val evaluationId: Long = 0L,

    @ColumnInfo(name = "interview_id")
    val interviewId: Long,

    @ColumnInfo(name = "application_id")
    val applicationId: Long,

    @ColumnInfo(name = "evaluator_user_id")
    val evaluatorUserId: Long,

    @ColumnInfo(name = "technical_score")
    val technicalScore: Int,

    @ColumnInfo(name = "communication_score")
    val communicationScore: Int,

    @ColumnInfo(name = "overall_score")
    val overallScore: Int,

    @ColumnInfo(name = "recommendation")
    val recommendation: String,

    @ColumnInfo(name = "evaluation_notes")
    val evaluationNotes: String,

    @ColumnInfo(name = "recorded_decision")
    val recordedDecision: String? = null,

    @ColumnInfo(name = "evaluated_at_epoch_millis")
    val evaluatedAtEpochMillis: Long
)
