package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "public_announcements",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["published_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["announcement_code"], unique = true),
        Index(value = ["published_by_user_id"]),
        Index(value = ["is_active"])
    ]
)
data class PublicAnnouncementEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "announcementId")
    val announcementId: Long = 0L,

    @ColumnInfo(name = "announcement_code")
    val announcementCode: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "summary")
    val summary: String,

    @ColumnInfo(name = "body")
    val body: String,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "department_name")
    val departmentName: String,

    @ColumnInfo(name = "published_date_label")
    val publishedDateLabel: String,

    @ColumnInfo(name = "published_by_user_id")
    val publishedByUserId: Long? = null,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
