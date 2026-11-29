package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Batch 17: Corrective and preventive action linked optionally to a compliance requirement or risk,
 * with assignment, progress updates, closure evidence, independent evidence review, and preserved history.
 */
@Entity(
    tableName = "corrective_actions",
    foreignKeys = [
        ForeignKey(
            entity = ComplianceRequirementEntity::class,
            parentColumns = ["requirementId"],
            childColumns = ["compliance_requirement_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = RiskEntity::class,
            parentColumns = ["riskId"],
            childColumns = ["risk_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["responsible_department_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["assigned_employee_user_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["evidence_uploaded_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["evidence_reviewed_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["closed_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["action_code"], unique = true),
        Index(value = ["compliance_requirement_id"]),
        Index(value = ["risk_id"]),
        Index(value = ["responsible_department_id"]),
        Index(value = ["assigned_employee_user_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["evidence_uploaded_by_user_id"]),
        Index(value = ["evidence_reviewed_by_user_id"]),
        Index(value = ["closed_by_user_id"]),
        Index(value = ["status"]),
        Index(value = ["due_date_epoch_day"])
    ]
)
data class CorrectiveActionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "actionId")
    val actionId: Long = 0L,

    @ColumnInfo(name = "action_code")
    val actionCode: String,

    @ColumnInfo(name = "compliance_requirement_id")
    val complianceRequirementId: Long? = null,

    @ColumnInfo(name = "risk_id")
    val riskId: Long? = null,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "responsible_department_id")
    val responsibleDepartmentId: Long,

    @ColumnInfo(name = "assigned_employee_user_id")
    val assignedEmployeeUserId: Long? = null,

    @ColumnInfo(name = "due_date_epoch_day")
    val dueDateEpochDay: Long,

    @ColumnInfo(name = "progress_percentage", defaultValue = "0")
    val progressPercentage: Int = 0,

    @ColumnInfo(name = "progress_notes", defaultValue = "")
    val progressNotes: String = "",

    @ColumnInfo(name = "status", defaultValue = "OPEN")
    val status: String = "OPEN",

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

    @ColumnInfo(name = "evidence_uploaded_by_user_id")
    val evidenceUploadedByUserId: Long? = null,

    @ColumnInfo(name = "evidence_uploaded_at_epoch_millis")
    val evidenceUploadedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "evidence_review_decision")
    val evidenceReviewDecision: String? = null,

    @ColumnInfo(name = "evidence_review_notes")
    val evidenceReviewNotes: String? = null,

    @ColumnInfo(name = "evidence_reviewed_by_user_id")
    val evidenceReviewedByUserId: Long? = null,

    @ColumnInfo(name = "evidence_reviewed_at_epoch_millis")
    val evidenceReviewedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "closure_notes")
    val closureNotes: String? = null,

    @ColumnInfo(name = "closed_by_user_id")
    val closedByUserId: Long? = null,

    @ColumnInfo(name = "closed_at_epoch_millis")
    val closedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "action_history_log", defaultValue = "")
    val actionHistoryLog: String = "",

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
