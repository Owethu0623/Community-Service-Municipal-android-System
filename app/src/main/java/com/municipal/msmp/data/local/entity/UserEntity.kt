package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Shared foundational user account entity.
 * Stores salted cryptographic password hashes; plaintext passwords are never persisted.
 */
@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "userId")
    val userId: Long = 0L,

    @ColumnInfo(name = "email")
    val email: String,

    @ColumnInfo(name = "full_name")
    val fullName: String,

    @ColumnInfo(name = "password_hash")
    val passwordHash: String,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long,

    @ColumnInfo(name = "first_name", defaultValue = "")
    val firstName: String = "",

    @ColumnInfo(name = "last_name", defaultValue = "")
    val lastName: String = "",

    @ColumnInfo(name = "phone_number", defaultValue = "")
    val phoneNumber: String = "",

    @ColumnInfo(name = "account_status", defaultValue = "ACTIVE")
    val accountStatus: String = "ACTIVE",

    @ColumnInfo(name = "failed_login_attempts", defaultValue = "0")
    val failedLoginAttempts: Int = 0,

    @ColumnInfo(name = "locked_until_epoch_millis")
    val lockedUntilEpochMillis: Long? = null,

    @ColumnInfo(name = "last_login_at_epoch_millis")
    val lastLoginAtEpochMillis: Long? = null
)
