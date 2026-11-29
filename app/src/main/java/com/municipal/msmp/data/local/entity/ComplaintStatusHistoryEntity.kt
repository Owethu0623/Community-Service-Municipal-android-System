package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "complaint_status_history",
    foreignKeys = [
        ForeignKey(
            entity = ComplaintEntity::class,
            parentColumns = ["complaintId"],
            childColumns = ["complaint_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["changed_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["complaint_id"]),
        Index(value = ["changed_by_user_id"])
    ]
)
data class ComplaintStatusHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "statusHistoryId")
    val statusHistoryId: Long = 0L,

    @ColumnInfo(name = "complaint_id")
    val complaintId: Long,

    @ColumnInfo(name = "previous_status")
    val previousStatus: String? = null,

    @ColumnInfo(name = "new_status")
    val newStatus: String,

    @ColumnInfo(name = "changed_by_user_id")
    val changedByUserId: Long,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "is_citizen_visible", defaultValue = "1")
    val isCitizenVisible: Boolean = true,

    @ColumnInfo(name = "changed_at_epoch_millis")
    val changedAtEpochMillis: Long
)
