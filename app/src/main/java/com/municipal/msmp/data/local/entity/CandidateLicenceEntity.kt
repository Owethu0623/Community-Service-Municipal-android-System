package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "candidate_licences",
    foreignKeys = [
        ForeignKey(
            entity = CandidateProfileEntity::class,
            parentColumns = ["candidateProfileId"],
            childColumns = ["candidate_profile_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["candidate_profile_id"])
    ]
)
data class CandidateLicenceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "licenceId")
    val licenceId: Long = 0L,

    @ColumnInfo(name = "candidate_profile_id")
    val candidateProfileId: Long,

    @ColumnInfo(name = "licence_name")
    val licenceName: String,

    @ColumnInfo(name = "licence_code", defaultValue = "")
    val licenceCode: String = "",

    @ColumnInfo(name = "issuing_authority")
    val issuingAuthority: String,

    @ColumnInfo(name = "licence_number")
    val licenceNumber: String? = null,

    @ColumnInfo(name = "issued_date_epoch_day")
    val issuedDateEpochDay: Long? = null,

    @ColumnInfo(name = "expiry_date_epoch_day")
    val expiryDateEpochDay: Long? = null,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true
)
