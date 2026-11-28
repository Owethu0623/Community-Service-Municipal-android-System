package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "booking_availability_holds",
    foreignKeys = [
        ForeignKey(
            entity = FacilityEntity::class,
            parentColumns = ["facilityId"],
            childColumns = ["facility_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FacilityBookingEntity::class,
            parentColumns = ["bookingId"],
            childColumns = ["booking_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["facility_id"]),
        Index(value = ["booking_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["hold_date_epoch_day"])
    ]
)
data class BookingAvailabilityHoldEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "holdId")
    val holdId: Long = 0L,

    @ColumnInfo(name = "facility_id")
    val facilityId: Long,

    @ColumnInfo(name = "booking_id")
    val bookingId: Long? = null,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long,

    @ColumnInfo(name = "hold_date_epoch_day")
    val holdDateEpochDay: Long,

    @ColumnInfo(name = "start_time_minutes")
    val startTimeMinutes: Int,

    @ColumnInfo(name = "end_time_minutes")
    val endTimeMinutes: Int,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "expires_at_epoch_millis")
    val expiresAtEpochMillis: Long,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
