package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Batch 17: Municipal statutory, regulatory, and policy compliance requirement register entry.
 */
@Entity(
    tableName = "compliance_requirements",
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
            childColumns = ["responsible_user_id"],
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
        Index(value = ["requirement_code"], unique = true),
        Index(value = ["responsible_department_id"]),
        Index(value = ["responsible_user_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["status"]),
        Index(value = ["due_date_epoch_day"])
    ]
)
data class ComplianceRequirementEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "requirementId")
    val requirementId: Long = 0L,

    @ColumnInfo(name = "requirement_code")
    val requirementCode: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "policy_reference")
    val policyReference: String,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "responsible_department_id")
    val responsibleDepartmentId: Long,

    @ColumnInfo(name = "responsible_user_id")
    val responsibleUserId: Long? = null,

    @ColumnInfo(name = "due_date_epoch_day")
    val dueDateEpochDay: Long,

    @ColumnInfo(name = "evidence_requirements")
    val evidenceRequirements: String,

    @ColumnInfo(name = "status", defaultValue = "OPEN")
    val status: String = "OPEN",

    @ColumnInfo(name = "last_reviewed_at_epoch_millis")
    val lastReviewedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
