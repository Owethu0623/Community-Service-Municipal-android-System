package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "facility_closures",
    foreignKeys = [
        ForeignKey(
            entity = FacilityEntity::class,
            parentColumns = ["facilityId"],
            childColumns = ["facility_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["facility_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["start_date_epoch_day", "end_date_epoch_day"])
    ]
)
data class FacilityClosureEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "closureId")
    val closureId: Long = 0L,

    @ColumnInfo(name = "facility_id")
    val facilityId: Long,

    @ColumnInfo(name = "closure_type")
    val closureType: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "start_date_epoch_day")
    val startDateEpochDay: Long,

    @ColumnInfo(name = "end_date_epoch_day")
    val endDateEpochDay: Long,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
