package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Seeded quality and safety checklist items required before submitting maintenance completion.
 */
@Entity(
    tableName = "maintenance_completion_checklists",
    indices = [
        Index(value = ["item_code"], unique = true)
    ]
)
data class MaintenanceCompletionChecklistEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "checklistItemId")
    val checklistItemId: Long = 0L,

    @ColumnInfo(name = "item_code")
    val itemCode: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "is_mandatory", defaultValue = "1")
    val isMandatory: Boolean = true,

    @ColumnInfo(name = "display_order", defaultValue = "0")
    val displayOrder: Int = 0,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true
)
