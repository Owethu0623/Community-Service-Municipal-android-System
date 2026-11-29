package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Batch 17: Departmental municipal Key Performance Indicator (KPI) definition.
 */
@Entity(
    tableName = "performance_indicators",
    foreignKeys = [
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["responsible_department_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["owner_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["indicator_code"], unique = true),
        Index(value = ["responsible_department_id"]),
        Index(value = ["owner_user_id"]),
        Index(value = ["is_active"])
    ]
)
data class PerformanceIndicatorEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "indicatorId")
    val indicatorId: Long = 0L,

    @ColumnInfo(name = "indicator_code")
    val indicatorCode: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "responsible_department_id")
    val responsibleDepartmentId: Long,

    @ColumnInfo(name = "owner_user_id")
    val ownerUserId: Long? = null,

    @ColumnInfo(name = "unit_of_measurement")
    val unitOfMeasurement: String,

    @ColumnInfo(name = "direction", defaultValue = "HIGHER_IS_BETTER")
    val direction: String = "HIGHER_IS_BETTER",

    @ColumnInfo(name = "reporting_frequency", defaultValue = "QUARTERLY")
    val reportingFrequency: String = "QUARTERLY",

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
