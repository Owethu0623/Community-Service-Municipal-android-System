package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Document classification category for the MSMP Document Centre (Batch 10).
 */
@Entity(
    tableName = "document_categories",
    indices = [
        Index(value = ["category_code"], unique = true)
    ]
)
data class DocumentCategoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "categoryId")
    val categoryId: Long = 0L,

    @ColumnInfo(name = "category_code")
    val categoryCode: String,

    @ColumnInfo(name = "display_name")
    val displayName: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "default_confidentiality", defaultValue = "ROLE_RESTRICTED")
    val defaultConfidentiality: String = "ROLE_RESTRICTED",

    @ColumnInfo(name = "allowed_roles_csv")
    val allowedRolesCsv: String,

    @ColumnInfo(name = "citizen_upload_allowed", defaultValue = "0")
    val citizenUploadAllowed: Boolean = false,

    @ColumnInfo(name = "display_order", defaultValue = "0")
    val displayOrder: Int = 0,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
