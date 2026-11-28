package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Managed document record metadata stored locally in Room (Batch 10).
 * Binary file payloads live in app-managed internal storage referenced by [DocumentVersionEntity].
 */
@Entity(
    tableName = "documents",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["owner_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = DocumentCategoryEntity::class,
            parentColumns = ["categoryId"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["document_reference"], unique = true),
        Index(value = ["owner_user_id"]),
        Index(value = ["category_id"]),
        Index(value = ["updated_at_epoch_millis"])
    ]
)
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "documentId")
    val documentId: Long = 0L,

    @ColumnInfo(name = "document_reference")
    val documentReference: String,

    @ColumnInfo(name = "owner_user_id")
    val ownerUserId: Long,

    @ColumnInfo(name = "category_id")
    val categoryId: Long,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "confidentiality_level", defaultValue = "CONFIDENTIAL_OWNER_ONLY")
    val confidentialityLevel: String = "CONFIDENTIAL_OWNER_ONLY",

    @ColumnInfo(name = "linked_entity_type")
    val linkedEntityType: String? = null,

    @ColumnInfo(name = "linked_entity_id")
    val linkedEntityId: Long? = null,

    @ColumnInfo(name = "current_version_number", defaultValue = "1")
    val currentVersionNumber: Int = 1,

    @ColumnInfo(name = "is_archived", defaultValue = "0")
    val isArchived: Boolean = false,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
