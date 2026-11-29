package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Batch 17: Mitigation control plan or measure linked to a [RiskEntity].
 */
@Entity(
    tableName = "risk_mitigations",
    foreignKeys = [
        ForeignKey(
            entity = RiskEntity::class,
            parentColumns = ["riskId"],
            childColumns = ["risk_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["owner_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["risk_id"]),
        Index(value = ["owner_user_id"]),
        Index(value = ["mitigation_status"])
    ]
)
data class RiskMitigationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "mitigationId")
    val mitigationId: Long = 0L,

    @ColumnInfo(name = "risk_id")
    val riskId: Long,

    @ColumnInfo(name = "control_title")
    val controlTitle: String,

    @ColumnInfo(name = "action_plan")
    val actionPlan: String,

    @ColumnInfo(name = "owner_user_id")
    val ownerUserId: Long? = null,

    @ColumnInfo(name = "target_date_epoch_day")
    val targetDateEpochDay: Long,

    @ColumnInfo(name = "mitigation_status", defaultValue = "PLANNED")
    val mitigationStatus: String = "PLANNED",

    @ColumnInfo(name = "effectiveness_note")
    val effectivenessNote: String? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
