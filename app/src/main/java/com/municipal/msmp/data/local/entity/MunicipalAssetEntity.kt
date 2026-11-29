package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "municipal_assets",
    foreignKeys = [
        ForeignKey(
            entity = AssetCategoryEntity::class,
            parentColumns = ["categoryId"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["responsible_department_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = FacilityEntity::class,
            parentColumns = ["facilityId"],
            childColumns = ["linked_facility_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["asset_number"], unique = true),
        Index(value = ["category_id"]),
        Index(value = ["responsible_department_id"]),
        Index(value = ["linked_facility_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["condition_rating"]),
        Index(value = ["operational_status"]),
        Index(value = ["is_damaged"])
    ]
)
data class MunicipalAssetEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "assetId")
    val assetId: Long = 0L,

    @ColumnInfo(name = "asset_number")
    val assetNumber: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "category_id")
    val categoryId: Long,

    @ColumnInfo(name = "responsible_department_id")
    val responsibleDepartmentId: Long,

    @ColumnInfo(name = "linked_facility_id")
    val linkedFacilityId: Long? = null,

    @ColumnInfo(name = "acquisition_or_install_date_epoch_day")
    val acquisitionOrInstallDateEpochDay: Long,

    @ColumnInfo(name = "estimated_useful_life_years")
    val estimatedUsefulLifeYears: Int? = null,

    @ColumnInfo(name = "condition_rating", defaultValue = "GOOD")
    val conditionRating: String = "GOOD",

    @ColumnInfo(name = "operational_status", defaultValue = "OPERATIONAL")
    val operationalStatus: String = "OPERATIONAL",

    @ColumnInfo(name = "is_damaged", defaultValue = "0")
    val isDamaged: Boolean = false,

    @ColumnInfo(name = "damage_summary")
    val damageSummary: String? = null,

    @ColumnInfo(name = "last_inspection_at_epoch_millis")
    val lastInspectionAtEpochMillis: Long? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
