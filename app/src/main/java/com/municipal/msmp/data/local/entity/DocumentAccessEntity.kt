package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Explicit user- or role-based access grant for a [DocumentEntity].
 */
@Entity(
    tableName = "document_access_controls",
    foreignKeys = [
        ForeignKey(
            entity = DocumentEntity::class,
            parentColumns = ["documentId"],
            childColumns = ["document_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["grantee_user_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["granted_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["document_id"]),
        Index(value = ["grantee_user_id"]),
        Index(value = ["grantee_role_code"]),
        Index(value = ["granted_by_user_id"])
    ]
)
data class DocumentAccessEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "accessId")
    val accessId: Long = 0L,

    @ColumnInfo(name = "document_id")
    val documentId: Long,

    @ColumnInfo(name = "grantee_user_id")
    val granteeUserId: Long? = null,

    @ColumnInfo(name = "grantee_role_code")
    val granteeRoleCode: String? = null,

    @ColumnInfo(name = "access_level", defaultValue = "VIEW")
    val accessLevel: String = "VIEW",

    @ColumnInfo(name = "granted_by_user_id")
    val grantedByUserId: Long,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "granted_at_epoch_millis")
    val grantedAtEpochMillis: Long,

    @ColumnInfo(name = "revoked_at_epoch_millis")
    val revokedAtEpochMillis: Long? = null
)
