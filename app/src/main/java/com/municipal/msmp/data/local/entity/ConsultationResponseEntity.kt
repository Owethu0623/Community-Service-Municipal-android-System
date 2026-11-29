package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "consultation_responses",
    foreignKeys = [
        ForeignKey(
            entity = PublicConsultationEntity::class,
            parentColumns = ["consultationId"],
            childColumns = ["consultation_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["respondent_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["consultation_id"]),
        Index(value = ["respondent_user_id"])
    ]
)
data class ConsultationResponseEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "responseId")
    val responseId: Long = 0L,

    @ColumnInfo(name = "consultation_id")
    val consultationId: Long,

    @ColumnInfo(name = "respondent_user_id")
    val respondentUserId: Long,

    @ColumnInfo(name = "stance_or_rating")
    val stanceOrRating: String,

    @ColumnInfo(name = "subject")
    val subject: String,

    @ColumnInfo(name = "response_text")
    val responseText: String,

    @ColumnInfo(name = "ward_label")
    val wardLabel: String? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "submitted_at_epoch_millis")
    val submittedAtEpochMillis: Long
)
