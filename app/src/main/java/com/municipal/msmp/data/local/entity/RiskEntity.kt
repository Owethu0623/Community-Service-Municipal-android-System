package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Batch 17: Enterprise & departmental municipal risk register entry with explicit configurable scoring.
 */
@Entity(
    tableName = "risks",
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
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["risk_code"], unique = true),
        Index(value = ["responsible_department_id"]),
        Index(value = ["owner_user_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["rating"]),
        Index(value = ["status"]),
        Index(value = ["review_date_epoch_day"])
    ]
)
data class RiskEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "riskId")
    val riskId: Long = 0L,

    @ColumnInfo(name = "risk_code")
    val riskCode: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "likelihood")
    val likelihood: Int,

    @ColumnInfo(name = "impact")
    val impact: Int,

    @ColumnInfo(name = "scoring_method")
    val scoringMethod: String,

    @ColumnInfo(name = "score_value")
    val scoreValue: Int,

    @ColumnInfo(name = "rating")
    val rating: String,

    @ColumnInfo(name = "calculation_explanation")
    val calculationExplanation: String,

    @ColumnInfo(name = "responsible_department_id")
    val responsibleDepartmentId: Long,

    @ColumnInfo(name = "owner_user_id")
    val ownerUserId: Long? = null,

    @ColumnInfo(name = "mitigation_summary")
    val mitigationSummary: String,

    @ColumnInfo(name = "review_date_epoch_day")
    val reviewDateEpochDay: Long,

    @ColumnInfo(name = "status", defaultValue = "OPEN")
    val status: String = "OPEN",

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
