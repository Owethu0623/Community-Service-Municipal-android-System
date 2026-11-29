package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Batch 17: Reporting-period target linked to a [PerformanceIndicatorEntity].
 */
@Entity(
    tableName = "performance_targets",
    foreignKeys = [
        ForeignKey(
            entity = PerformanceIndicatorEntity::class,
            parentColumns = ["indicatorId"],
            childColumns = ["indicator_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["set_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["indicator_id", "reporting_period"], unique = true),
        Index(value = ["indicator_id"]),
        Index(value = ["set_by_user_id"]),
        Index(value = ["reporting_period"])
    ]
)
data class PerformanceTargetEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "targetId")
    val targetId: Long = 0L,

    @ColumnInfo(name = "indicator_id")
    val indicatorId: Long,

    @ColumnInfo(name = "reporting_period")
    val reportingPeriod: String,

    @ColumnInfo(name = "target_value")
    val targetValue: Double,

    @ColumnInfo(name = "warning_threshold_value")
    val warningThresholdValue: Double,

    @ColumnInfo(name = "period_start_epoch_day")
    val periodStartEpochDay: Long,

    @ColumnInfo(name = "period_end_epoch_day")
    val periodEndEpochDay: Long,

    @ColumnInfo(name = "target_rationale", defaultValue = "")
    val targetRationale: String = "",

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "set_by_user_id")
    val setByUserId: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
