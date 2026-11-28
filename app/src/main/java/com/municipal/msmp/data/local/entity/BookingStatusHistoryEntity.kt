package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "booking_status_history",
    foreignKeys = [
        ForeignKey(
            entity = FacilityBookingEntity::class,
            parentColumns = ["bookingId"],
            childColumns = ["booking_id"],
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
        Index(value = ["booking_id"]),
        Index(value = ["changed_by_user_id"])
    ]
)
data class BookingStatusHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "historyId")
    val historyId: Long = 0L,

    @ColumnInfo(name = "booking_id")
    val bookingId: Long,

    @ColumnInfo(name = "previous_status")
    val previousStatus: String? = null,

    @ColumnInfo(name = "new_status")
    val newStatus: String,

    @ColumnInfo(name = "changed_by_user_id")
    val changedByUserId: Long,

    @ColumnInfo(name = "change_reason")
    val changeReason: String,

    @ColumnInfo(name = "is_citizen_visible", defaultValue = "1")
    val isCitizenVisible: Boolean = true,

    @ColumnInfo(name = "changed_at_epoch_millis")
    val changedAtEpochMillis: Long
)
