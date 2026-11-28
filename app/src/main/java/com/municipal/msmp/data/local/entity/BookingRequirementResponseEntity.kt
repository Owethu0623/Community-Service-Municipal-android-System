package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "booking_requirement_responses",
    foreignKeys = [
        ForeignKey(
            entity = FacilityBookingEntity::class,
            parentColumns = ["bookingId"],
            childColumns = ["booking_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BookingRequirementEntity::class,
            parentColumns = ["requirementId"],
            childColumns = ["requirement_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["booking_id"]),
        Index(value = ["requirement_id"])
    ]
)
data class BookingRequirementResponseEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "responseId")
    val responseId: Long = 0L,

    @ColumnInfo(name = "booking_id")
    val bookingId: Long,

    @ColumnInfo(name = "requirement_id")
    val requirementId: Long,

    @ColumnInfo(name = "requirement_title_snapshot")
    val requirementTitleSnapshot: String,

    @ColumnInfo(name = "is_acknowledged", defaultValue = "0")
    val isAcknowledged: Boolean = false,

    @ColumnInfo(name = "applicant_notes")
    val applicantNotes: String? = null,

    @ColumnInfo(name = "responded_at_epoch_millis")
    val respondedAtEpochMillis: Long
)
