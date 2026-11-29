package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "suppliers",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["supplier_code"], unique = true),
        Index(value = ["status"]),
        Index(value = ["category"]),
        Index(value = ["created_by_user_id"])
    ]
)
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "supplierId")
    val supplierId: Long = 0L,

    @ColumnInfo(name = "supplier_code")
    val supplierCode: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "status", defaultValue = "PENDING_VERIFICATION")
    val status: String = "PENDING_VERIFICATION",

    @ColumnInfo(name = "contact_person")
    val contactPerson: String,

    @ColumnInfo(name = "phone")
    val phone: String,

    @ColumnInfo(name = "email")
    val email: String,

    @ColumnInfo(name = "physical_address")
    val physicalAddress: String,

    @ColumnInfo(name = "postal_address")
    val postalAddress: String? = null,

    @ColumnInfo(name = "registration_number")
    val registrationNumber: String,

    @ColumnInfo(name = "tax_vat_number")
    val taxVatNumber: String,

    @ColumnInfo(name = "csd_number")
    val csdNumber: String,

    @ColumnInfo(name = "bbbee_level")
    val bbbeeLevel: String? = null,

    @ColumnInfo(name = "bank_reference_masked")
    val bankReferenceMasked: String? = null,

    @ColumnInfo(name = "compliance_notes")
    val complianceNotes: String? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
