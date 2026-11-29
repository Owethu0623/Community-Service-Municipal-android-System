package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "quotation_evaluations",
    foreignKeys = [
        ForeignKey(
            entity = ProcurementRequestEntity::class,
            parentColumns = ["procurementRequestId"],
            childColumns = ["procurement_request_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SupplierQuotationEntity::class,
            parentColumns = ["quotationId"],
            childColumns = ["quotation_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["evaluator_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["procurement_request_id"]),
        Index(value = ["quotation_id"]),
        Index(value = ["evaluator_user_id"]),
        Index(value = ["is_recommended_award"])
    ]
)
data class QuotationEvaluationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "evaluationId")
    val evaluationId: Long = 0L,

    @ColumnInfo(name = "procurement_request_id")
    val procurementRequestId: Long,

    @ColumnInfo(name = "quotation_id")
    val quotationId: Long,

    @ColumnInfo(name = "evaluator_user_id")
    val evaluatorUserId: Long,

    @ColumnInfo(name = "price_score")
    val priceScore: Int,

    @ColumnInfo(name = "compliance_score")
    val complianceScore: Int,

    @ColumnInfo(name = "technical_quality_score")
    val technicalQualityScore: Int,

    @ColumnInfo(name = "delivery_score")
    val deliveryScore: Int,

    @ColumnInfo(name = "total_weighted_score")
    val totalWeightedScore: Double,

    @ColumnInfo(name = "weights_note")
    val weightsNote: String = "Price 40% / Compliance 25% / Technical 20% / Delivery 15%",

    @ColumnInfo(name = "meets_mandatory_compliance", defaultValue = "1")
    val meetsMandatoryCompliance: Boolean = true,

    @ColumnInfo(name = "evaluation_notes")
    val evaluationNotes: String,

    @ColumnInfo(name = "is_recommended_award", defaultValue = "0")
    val isRecommendedAward: Boolean = false,

    @ColumnInfo(name = "evaluated_at_epoch_millis")
    val evaluatedAtEpochMillis: Long
)
