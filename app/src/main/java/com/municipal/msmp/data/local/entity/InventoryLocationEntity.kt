package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "inventory_locations",
    foreignKeys = [
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["location_code"], unique = true),
        Index(value = ["department_id"])
    ]
)
data class InventoryLocationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "locationId")
    val locationId: Long = 0L,

    @ColumnInfo(name = "location_code")
    val locationCode: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "depot_or_building")
    val depotOrBuilding: String,

    @ColumnInfo(name = "aisle_or_bin")
    val aisleOrBin: String,

    @ColumnInfo(name = "department_id")
    val departmentId: Long? = null,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
