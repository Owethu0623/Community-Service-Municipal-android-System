package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Local notification record for municipal staff (technician assignments, rework returns, etc.).
 */
@Entity(
    tableName = "operational_notifications",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["recipient_user_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["maintenance_request_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["recipient_user_id"]),
        Index(value = ["maintenance_request_id"])
    ]
)
data class OperationalNotificationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "notificationId")
    val notificationId: Long = 0L,

    @ColumnInfo(name = "recipient_user_id")
    val recipientUserId: Long,

    @ColumnInfo(name = "maintenance_request_id")
    val maintenanceRequestId: Long? = null,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "message")
    val message: String,

    @ColumnInfo(name = "notification_type")
    val notificationType: String,

    @ColumnInfo(name = "is_read", defaultValue = "0")
    val isRead: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
