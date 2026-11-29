package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Batch 17: Recorded performance measurement against a [PerformanceIndicatorEntity] and optional
 * [PerformanceTargetEntity]. Explicitly classifies ACTUAL_VERIFIED, ESTIMATED, and DEMONSTRATION data.
 */
@Entity(
    tableName = "performance_results",
    foreignKeys = [
        ForeignKey(
            entity = PerformanceIndicatorEntity::class,
            parentColumns = ["indicatorId"],
            childColumns = ["indicator_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PerformanceTargetEntity::class,
            parentColumns = ["targetId"],
            childColumns = ["target_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["recorded_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["indicator_id"]),
        Index(value = ["target_id"]),
        Index(value = ["recorded_by_user_id"]),
        Index(value = ["reporting_period"]),
        Index(value = ["data_classification"]),
        Index(value = ["performance_status"])
    ]
)
data class PerformanceResultEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "resultId")
    val resultId: Long = 0L,

    @ColumnInfo(name = "indicator_id")
    val indicatorId: Long,

    @ColumnInfo(name = "target_id")
    val targetId: Long? = null,

    @ColumnInfo(name = "reporting_period")
    val reportingPeriod: String,

    @ColumnInfo(name = "actual_value")
    val actualValue: Double,

    @ColumnInfo(name = "data_classification", defaultValue = "ACTUAL_VERIFIED")
    val dataClassification: String = "ACTUAL_VERIFIED",

    @ColumnInfo(name = "performance_status", defaultValue = "ON_TRACK")
    val performanceStatus: String = "ON_TRACK",

    @ColumnInfo(name = "calculation_note", defaultValue = "")
    val calculationNote: String = "",

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long,

    @ColumnInfo(name = "recorded_at_epoch_millis")
    val recordedAtEpochMillis: Long
)
