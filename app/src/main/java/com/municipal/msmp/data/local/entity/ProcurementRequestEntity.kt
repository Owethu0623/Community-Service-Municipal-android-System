package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "procurement_requests",
    foreignKeys = [
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["requested_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = SupplierEntity::class,
            parentColumns = ["supplierId"],
            childColumns = ["awarded_supplier_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["request_reference"], unique = true),
        Index(value = ["department_id"]),
        Index(value = ["requested_by_user_id"]),
        Index(value = ["awarded_supplier_id"]),
        Index(value = ["workflow_status"]),
        Index(value = ["required_date_epoch_day"])
    ]
)
data class ProcurementRequestEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "procurementRequestId")
    val procurementRequestId: Long = 0L,

    @ColumnInfo(name = "request_reference")
    val requestReference: String,

    @ColumnInfo(name = "department_id")
    val departmentId: Long,

    @ColumnInfo(name = "requested_by_user_id")
    val requestedByUserId: Long,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "motivation")
    val motivation: String,

    @ColumnInfo(name = "required_date_epoch_day")
    val requiredDateEpochDay: Long,

    @ColumnInfo(name = "estimated_total_cents", defaultValue = "0")
    val estimatedTotalCents: Long = 0L,

    @ColumnInfo(name = "workflow_status", defaultValue = "DRAFT")
    val workflowStatus: String = "DRAFT",

    @ColumnInfo(name = "linked_reorder_item_ids_csv")
    val linkedReorderItemIdsCsv: String? = null,

    @ColumnInfo(name = "evidence_title")
    val evidenceTitle: String? = null,

    @ColumnInfo(name = "evidence_file_name")
    val evidenceFileName: String? = null,

    @ColumnInfo(name = "evidence_relative_path")
    val evidenceRelativePath: String? = null,

    @ColumnInfo(name = "evidence_mime_type")
    val evidenceMimeType: String? = null,

    @ColumnInfo(name = "evidence_size_bytes")
    val evidenceSizeBytes: Long? = null,

    @ColumnInfo(name = "awarded_supplier_id")
    val awardedSupplierId: Long? = null,

    @ColumnInfo(name = "award_justification")
    val awardJustification: String? = null,

    @ColumnInfo(name = "rejection_or_cancel_reason")
    val rejectionOrCancelReason: String? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "submitted_at_epoch_millis")
    val submittedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
