package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Security tracking entity recording authentication attempts without storing passwords.
 */
@Entity(
    tableName = "login_attempts",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["email"]),
        Index(value = ["userId"])
    ]
)
data class LoginAttemptEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "attemptId")
    val attemptId: Long = 0L,

    @ColumnInfo(name = "email")
    val email: String,

    @ColumnInfo(name = "userId")
    val userId: Long? = null,

    @ColumnInfo(name = "was_successful")
    val wasSuccessful: Boolean,

    @ColumnInfo(name = "failure_reason")
    val failureReason: String? = null,

    @ColumnInfo(name = "attempted_at_epoch_millis")
    val attemptedAtEpochMillis: Long
)
