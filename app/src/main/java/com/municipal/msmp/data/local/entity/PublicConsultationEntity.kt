package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "public_consultations",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["consultation_reference"], unique = true),
        Index(value = ["participation_type"]),
        Index(value = ["status"]),
        Index(value = ["created_by_user_id"])
    ]
)
data class PublicConsultationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "consultationId")
    val consultationId: Long = 0L,

    @ColumnInfo(name = "consultation_reference")
    val consultationReference: String,

    @ColumnInfo(name = "participation_type")
    val participationType: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "summary")
    val summary: String,

    @ColumnInfo(name = "full_details")
    val fullDetails: String,

    @ColumnInfo(name = "department_name")
    val departmentName: String,

    @ColumnInfo(name = "ward_or_scope")
    val wardOrScope: String,

    @ColumnInfo(name = "meeting_schedule_label")
    val meetingScheduleLabel: String? = null,

    @ColumnInfo(name = "status", defaultValue = "OPEN")
    val status: String = "OPEN",

    @ColumnInfo(name = "allow_citizen_responses", defaultValue = "1")
    val allowCitizenResponses: Boolean = true,

    @ColumnInfo(name = "opens_at_epoch_day")
    val opensAtEpochDay: Long,

    @ColumnInfo(name = "closes_at_epoch_day")
    val closesAtEpochDay: Long,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
