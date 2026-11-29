package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "field_task_updates",
    foreignKeys = [
        ForeignKey(
            entity = FieldTaskEntity::class,
            parentColumns = ["taskId"],
            childColumns = ["task_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["updated_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["task_id"]),
        Index(value = ["updated_by_user_id"]),
        Index(value = ["created_at_epoch_millis"])
    ]
)
data class FieldTaskUpdateEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "taskUpdateId")
    val taskUpdateId: Long = 0L,

    @ColumnInfo(name = "task_id")
    val taskId: Long,

    @ColumnInfo(name = "updated_by_user_id")
    val updatedByUserId: Long,

    @ColumnInfo(name = "update_type")
    val updateType: String,

    @ColumnInfo(name = "progress_percentage", defaultValue = "0")
    val progressPercentage: Int = 0,

    @ColumnInfo(name = "progress_note")
    val progressNote: String,

    @ColumnInfo(name = "materials_used_summary", defaultValue = "")
    val materialsUsedSummary: String = "",

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
