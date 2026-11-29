package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Security event entity tracking failed logins, lockouts, denied access,
 * blocked self-escalation attempts, password reset initiations, and backup exports.
 */
@Entity(
    tableName = "security_events",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["actor_user_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["reviewed_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["actor_user_id"]),
        Index(value = ["reviewed_by_user_id"]),
        Index(value = ["event_type"]),
        Index(value = ["severity"]),
        Index(value = ["module_code"]),
        Index(value = ["resolution_status"]),
        Index(value = ["created_at_epoch_millis"])
    ]
)
data class SecurityEventEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "securityEventId")
    val securityEventId: Long = 0L,

    @ColumnInfo(name = "event_type")
    val eventType: String,

    @ColumnInfo(name = "severity")
    val severity: String,

    @ColumnInfo(name = "actor_user_id")
    val actorUserId: Long? = null,

    @ColumnInfo(name = "actor_identifier")
    val actorIdentifier: String,

    @ColumnInfo(name = "actor_role_code")
    val actorRoleCode: String,

    @ColumnInfo(name = "module_code")
    val moduleCode: String,

    @ColumnInfo(name = "record_reference")
    val recordReference: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "resolution_status", defaultValue = "OPEN")
    val resolutionStatus: String = "OPEN",

    @ColumnInfo(name = "reviewed_by_user_id")
    val reviewedByUserId: Long? = null,

    @ColumnInfo(name = "review_notes")
    val reviewNotes: String? = null,

    @ColumnInfo(name = "reviewed_at_epoch_millis")
    val reviewedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
