package com.municipal.msmp.data.local.relation

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.DocumentAccessEntity
import com.municipal.msmp.data.local.entity.DocumentCategoryEntity
import com.municipal.msmp.data.local.entity.DocumentEntity
import com.municipal.msmp.data.local.entity.DocumentVersionEntity
import com.municipal.msmp.data.local.entity.NotificationEntity
import com.municipal.msmp.data.local.entity.NotificationReadStateEntity

data class NotificationWithReadState(
    @Embedded
    val notification: NotificationEntity,

    @Relation(
        parentColumn = "notificationId",
        entityColumn = "notification_id"
    )
    val readState: NotificationReadStateEntity?
)

data class DocumentWithDetails(
    @Embedded
    val document: DocumentEntity,

    @Relation(
        parentColumn = "category_id",
        entityColumn = "categoryId"
    )
    val category: DocumentCategoryEntity,

    @Relation(
        parentColumn = "documentId",
        entityColumn = "document_id"
    )
    val versions: List<DocumentVersionEntity>,

    @Relation(
        parentColumn = "documentId",
        entityColumn = "document_id"
    )
    val accessGrants: List<DocumentAccessEntity>
)

/**
 * Read-only projection surfacing existing attachment tables from Modules 2, 3, 4, and 7
 * inside the unified Document Centre without duplicating binary files or schemas.
 */
data class LinkedModuleAttachmentTuple(
    @ColumnInfo(name = "source_module")
    val sourceModule: String,
    @ColumnInfo(name = "source_record_id")
    val sourceRecordId: Long,
    @ColumnInfo(name = "source_reference")
    val sourceReference: String,
    @ColumnInfo(name = "owner_user_id")
    val ownerUserId: Long,
    @ColumnInfo(name = "category_code")
    val categoryCode: String,
    @ColumnInfo(name = "document_label")
    val documentLabel: String,
    @ColumnInfo(name = "file_name")
    val fileName: String,
    @ColumnInfo(name = "relative_storage_path")
    val relativeStoragePath: String,
    @ColumnInfo(name = "mime_type")
    val mimeType: String,
    @ColumnInfo(name = "file_size_bytes")
    val fileSizeBytes: Long,
    @ColumnInfo(name = "uploaded_by_user_id")
    val uploadedByUserId: Long,
    @ColumnInfo(name = "uploaded_at_epoch_millis")
    val uploadedAtEpochMillis: Long
)
