package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * User-specific notification stored locally in Room for Module 6 (Batch 10).
 * Local notifications are persisted per device and do not perform cross-device push sync.
 */
@Entity(
    tableName = "notifications",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["recipient_user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["recipient_user_id"]),
        Index(value = ["category_code"]),
        Index(value = ["created_at_epoch_millis"])
    ]
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "notificationId")
    val notificationId: Long = 0L,

    @ColumnInfo(name = "recipient_user_id")
    val recipientUserId: Long,

    @ColumnInfo(name = "category_code")
    val categoryCode: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "message")
    val message: String,

    @ColumnInfo(name = "priority", defaultValue = "NORMAL")
    val priority: String = "NORMAL",

    @ColumnInfo(name = "related_entity_type")
    val relatedEntityType: String? = null,

    @ColumnInfo(name = "related_entity_id")
    val relatedEntityId: Long? = null,

    @ColumnInfo(name = "action_label")
    val actionLabel: String? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
