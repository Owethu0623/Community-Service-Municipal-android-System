package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "complaints",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["citizen_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = ComplaintCategoryEntity::class,
            parentColumns = ["categoryId"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["assigned_department_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["assigned_officer_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["complaint_reference"], unique = true),
        Index(value = ["citizen_user_id"]),
        Index(value = ["category_id"]),
        Index(value = ["current_status"]),
        Index(value = ["assigned_department_id"]),
        Index(value = ["assigned_officer_user_id"])
    ]
)
data class ComplaintEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "complaintId")
    val complaintId: Long = 0L,

    @ColumnInfo(name = "complaint_reference")
    val complaintReference: String,

    @ColumnInfo(name = "citizen_user_id")
    val citizenUserId: Long,

    @ColumnInfo(name = "category_id")
    val categoryId: Long,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "related_reference")
    val relatedReference: String? = null,

    @ColumnInfo(name = "related_entity_type")
    val relatedEntityType: String? = null,

    @ColumnInfo(name = "related_entity_id")
    val relatedEntityId: Long? = null,

    @ColumnInfo(name = "location_description")
    val locationDescription: String,

    @ColumnInfo(name = "municipal_ward")
    val municipalWard: String? = null,

    @ColumnInfo(name = "current_status", defaultValue = "SUBMITTED")
    val currentStatus: String = "SUBMITTED",

    @ColumnInfo(name = "assigned_department_id")
    val assignedDepartmentId: Long? = null,

    @ColumnInfo(name = "assigned_officer_user_id")
    val assignedOfficerUserId: Long? = null,

    @ColumnInfo(name = "is_escalated", defaultValue = "0")
    val isEscalated: Boolean = false,

    @ColumnInfo(name = "escalation_reason")
    val escalationReason: String? = null,

    @ColumnInfo(name = "information_request_prompt")
    val informationRequestPrompt: String? = null,

    @ColumnInfo(name = "citizen_reply_text")
    val citizenReplyText: String? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "submitted_at_epoch_millis")
    val submittedAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long,

    @ColumnInfo(name = "closed_at_epoch_millis")
    val closedAtEpochMillis: Long? = null
)
