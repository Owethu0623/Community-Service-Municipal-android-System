package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Append-only account status lifecycle history (ACTIVE, SUSPENDED, LOCKED, DEACTIVATED).
 */
@Entity(
    tableName = "account_status_history",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["changed_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["changed_by_user_id"]),
        Index(value = ["changed_at_epoch_millis"])
    ]
)
data class AccountStatusHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "statusHistoryId")
    val statusHistoryId: Long = 0L,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "previous_status")
    val previousStatus: String,

    @ColumnInfo(name = "new_status")
    val newStatus: String,

    @ColumnInfo(name = "previous_is_active")
    val previousIsActive: Boolean,

    @ColumnInfo(name = "new_is_active")
    val newIsActive: Boolean,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "changed_by_user_id")
    val changedByUserId: Long? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "changed_at_epoch_millis")
    val changedAtEpochMillis: Long
)
