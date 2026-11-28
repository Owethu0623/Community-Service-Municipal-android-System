package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recruitment_status_history",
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
            childColumns = ["changed_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["application_id"]),
        Index(value = ["changed_by_user_id"])
    ]
)
data class RecruitmentStatusHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "historyId")
    val historyId: Long = 0L,

    @ColumnInfo(name = "application_id")
    val applicationId: Long,

    @ColumnInfo(name = "previous_status")
    val previousStatus: String? = null,

    @ColumnInfo(name = "new_status")
    val newStatus: String,

    @ColumnInfo(name = "changed_by_user_id")
    val changedByUserId: Long,

    @ColumnInfo(name = "change_reason")
    val changeReason: String,

    @ColumnInfo(name = "is_applicant_visible", defaultValue = "1")
    val isApplicantVisible: Boolean = true,

    @ColumnInfo(name = "changed_at_epoch_millis")
    val changedAtEpochMillis: Long
)
