package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "asset_categories",
    indices = [
        Index(value = ["category_code"], unique = true),
        Index(value = ["is_active"])
    ]
)
data class AssetCategoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "categoryId")
    val categoryId: Long = 0L,

    @ColumnInfo(name = "category_code")
    val categoryCode: String,

    @ColumnInfo(name = "display_name")
    val displayName: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "default_department_code")
    val defaultDepartmentCode: String? = null,

    @ColumnInfo(name = "map_layer_key")
    val mapLayerKey: String,

    @ColumnInfo(name = "display_order", defaultValue = "0")
    val displayOrder: Int = 0,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
