package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "project_expenditures",
    foreignKeys = [
        ForeignKey(
            entity = MunicipalProjectEntity::class,
            parentColumns = ["projectId"],
            childColumns = ["project_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProjectBudgetEntity::class,
            parentColumns = ["budgetId"],
            childColumns = ["budget_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["recorded_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = FinanceAuditEntity::class,
            parentColumns = ["auditId"],
            childColumns = ["finance_audit_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["expenditure_reference"], unique = true),
        Index(value = ["project_id"]),
        Index(value = ["budget_id"]),
        Index(value = ["recorded_by_user_id"]),
        Index(value = ["finance_audit_id"]),
        Index(value = ["incurred_epoch_day"])
    ]
)
data class ProjectExpenditureEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "expenditureId")
    val expenditureId: Long = 0L,

    @ColumnInfo(name = "project_id")
    val projectId: Long,

    @ColumnInfo(name = "budget_id")
    val budgetId: Long? = null,

    @ColumnInfo(name = "expenditure_reference")
    val expenditureReference: String,

    @ColumnInfo(name = "expenditure_category")
    val category: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "vendor_or_payee")
    val vendorOrPayee: String,

    @ColumnInfo(name = "amount_cents")
    val amountCents: Long,

    @ColumnInfo(name = "incurred_epoch_day")
    val incurredEpochDay: Long,

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long,

    @ColumnInfo(name = "finance_audit_id")
    val financeAuditId: Long? = null,

    @ColumnInfo(name = "linked_finance_reference")
    val linkedFinanceReference: String? = null,

    @ColumnInfo(name = "approval_notes")
    val approvalNotes: String? = null,

    @ColumnInfo(name = "recorded_at_epoch_millis")
    val recordedAtEpochMillis: Long
)
