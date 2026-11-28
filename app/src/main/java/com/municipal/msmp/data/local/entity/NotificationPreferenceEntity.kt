package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Per-user, per-category notification delivery preference for Batch 10.
 */
@Entity(
    tableName = "notification_preferences",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["user_id", "category_code"], unique = true)
    ]
)
data class NotificationPreferenceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "preferenceId")
    val preferenceId: Long = 0L,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "category_code")
    val categoryCode: String,

    @ColumnInfo(name = "in_app_enabled", defaultValue = "1")
    val inAppEnabled: Boolean = true,

    @ColumnInfo(name = "digest_summary_enabled", defaultValue = "0")
    val digestSummaryEnabled: Boolean = false,

    @ColumnInfo(name = "urgent_only", defaultValue = "0")
    val urgentOnly: Boolean = false,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
