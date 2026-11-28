package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tracks per-user read and archive state for [NotificationEntity].
 */
@Entity(
    tableName = "notification_read_states",
    foreignKeys = [
        ForeignKey(
            entity = NotificationEntity::class,
            parentColumns = ["notificationId"],
            childColumns = ["notification_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["notification_id", "user_id"], unique = true)
    ]
)
data class NotificationReadStateEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "readStateId")
    val readStateId: Long = 0L,

    @ColumnInfo(name = "notification_id")
    val notificationId: Long,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "is_read", defaultValue = "0")
    val isRead: Boolean = false,

    @ColumnInfo(name = "read_at_epoch_millis")
    val readAtEpochMillis: Long? = null,

    @ColumnInfo(name = "is_archived", defaultValue = "0")
    val isArchived: Boolean = false,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
