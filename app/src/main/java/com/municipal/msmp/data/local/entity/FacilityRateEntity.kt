package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "facility_rates",
    foreignKeys = [
        ForeignKey(
            entity = FacilityEntity::class,
            parentColumns = ["facilityId"],
            childColumns = ["facility_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["facility_id"])
    ]
)
data class FacilityRateEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "rateId")
    val rateId: Long = 0L,

    @ColumnInfo(name = "facility_id")
    val facilityId: Long,

    @ColumnInfo(name = "rate_name")
    val rateName: String,

    @ColumnInfo(name = "rate_type")
    val rateType: String,

    @ColumnInfo(name = "amount_cents")
    val amountCents: Long,

    @ColumnInfo(name = "currency_code", defaultValue = "ZAR")
    val currencyCode: String = "ZAR",

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "1")
    val isDemonstrationData: Boolean = true,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
