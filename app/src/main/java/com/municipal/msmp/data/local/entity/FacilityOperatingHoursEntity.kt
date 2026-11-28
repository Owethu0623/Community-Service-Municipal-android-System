package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "facility_operating_hours",
    foreignKeys = [
        ForeignKey(
            entity = FacilityEntity::class,
            parentColumns = ["facilityId"],
            childColumns = ["facility_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["facility_id", "day_of_week"], unique = true),
        Index(value = ["facility_id"])
    ]
)
data class FacilityOperatingHoursEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "operatingHoursId")
    val operatingHoursId: Long = 0L,

    @ColumnInfo(name = "facility_id")
    val facilityId: Long,

    /**
     * ISO day of week: 1 = Monday .. 7 = Sunday.
     */
    @ColumnInfo(name = "day_of_week")
    val dayOfWeek: Int,

    @ColumnInfo(name = "is_closed", defaultValue = "0")
    val isClosed: Boolean = false,

    @ColumnInfo(name = "open_time_minutes")
    val openTimeMinutes: Int,

    @ColumnInfo(name = "close_time_minutes")
    val closeTimeMinutes: Int,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
