package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "project_budgets",
    foreignKeys = [
        ForeignKey(
            entity = MunicipalProjectEntity::class,
            parentColumns = ["projectId"],
            childColumns = ["project_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["approved_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["project_id"]),
        Index(value = ["approved_by_user_id"]),
        Index(value = ["fiscal_year"])
    ]
)
data class ProjectBudgetEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "budgetId")
    val budgetId: Long = 0L,

    @ColumnInfo(name = "project_id")
    val projectId: Long,

    @ColumnInfo(name = "fiscal_year")
    val fiscalYear: String,

    @ColumnInfo(name = "funding_source")
    val fundingSource: String,

    @ColumnInfo(name = "cost_centre_code")
    val costCentreCode: String,

    @ColumnInfo(name = "approved_amount_cents", defaultValue = "0")
    val approvedAmountCents: Long = 0L,

    @ColumnInfo(name = "allocated_amount_cents", defaultValue = "0")
    val allocatedAmountCents: Long = 0L,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "approved_by_user_id")
    val approvedByUserId: Long? = null,

    @ColumnInfo(name = "approved_at_epoch_millis")
    val approvedAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
