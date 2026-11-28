package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Comments and updates attached to a maintenance request.
 *
 * [commentVisibility] separates citizen-visible updates (`CITIZEN_PUBLIC`) from internal
 * administrative/technician operational notes (`INTERNAL_ADMIN`, `TECHNICIAN_NOTE`) so
 * restricted notes are never surfaced in citizen screens.
 */
@Entity(
    tableName = "maintenance_request_comments",
    foreignKeys = [
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["maintenance_request_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["author_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["maintenance_request_id"]),
        Index(value = ["author_user_id"])
    ]
)
data class MaintenanceRequestCommentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "commentId")
    val commentId: Long = 0L,

    @ColumnInfo(name = "maintenance_request_id")
    val maintenanceRequestId: Long,

    @ColumnInfo(name = "author_user_id")
    val authorUserId: Long,

    @ColumnInfo(name = "comment_text")
    val commentText: String,

    @ColumnInfo(name = "comment_visibility", defaultValue = "CITIZEN_PUBLIC")
    val commentVisibility: String = VISIBILITY_CITIZEN_PUBLIC,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
) {
    companion object {
        const val VISIBILITY_CITIZEN_PUBLIC = "CITIZEN_PUBLIC"
        const val VISIBILITY_INTERNAL_ADMIN = "INTERNAL_ADMIN"
        const val VISIBILITY_TECHNICIAN_NOTE = "TECHNICIAN_NOTE"
    }
}
