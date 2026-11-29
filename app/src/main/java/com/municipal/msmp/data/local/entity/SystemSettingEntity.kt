package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Authorised platform configuration setting stored locally in Room.
 */
@Entity(
    tableName = "system_settings",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["updated_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["setting_key"], unique = true),
        Index(value = ["setting_category"]),
        Index(value = ["updated_by_user_id"])
    ]
)
data class SystemSettingEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "settingId")
    val settingId: Long = 0L,

    @ColumnInfo(name = "setting_key")
    val settingKey: String,

    @ColumnInfo(name = "setting_category")
    val settingCategory: String,

    @ColumnInfo(name = "setting_label")
    val settingLabel: String,

    @ColumnInfo(name = "setting_value")
    val settingValue: String,

    @ColumnInfo(name = "value_type")
    val valueType: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "is_sensitive", defaultValue = "0")
    val isSensitive: Boolean = false,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "updated_by_user_id")
    val updatedByUserId: Long? = null,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
