package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "job_applications",
    foreignKeys = [
        ForeignKey(
            entity = JobVacancyEntity::class,
            parentColumns = ["vacancyId"],
            childColumns = ["vacancy_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["applicant_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["application_reference"], unique = true),
        Index(value = ["vacancy_id"]),
        Index(value = ["applicant_user_id"]),
        Index(value = ["application_status"]),
        Index(value = ["vacancy_id", "applicant_user_id"]),
        Index(value = ["converted_employee_profile_id"])
    ]
)
data class JobApplicationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "applicationId")
    val applicationId: Long = 0L,

    @ColumnInfo(name = "application_reference")
    val applicationReference: String,

    @ColumnInfo(name = "vacancy_id")
    val vacancyId: Long,

    @ColumnInfo(name = "vacancy_reference_snapshot")
    val vacancyReferenceSnapshot: String,

    @ColumnInfo(name = "vacancy_title_snapshot")
    val vacancyTitleSnapshot: String,

    @ColumnInfo(name = "department_name_snapshot")
    val departmentNameSnapshot: String,

    @ColumnInfo(name = "applicant_user_id")
    val applicantUserId: Long,

    @ColumnInfo(name = "applicant_full_name")
    val applicantFullName: String,

    @ColumnInfo(name = "email_address")
    val emailAddress: String,

    @ColumnInfo(name = "phone_number")
    val phoneNumber: String,

    @ColumnInfo(name = "national_id_number")
    val nationalIdNumber: String? = null,

    @ColumnInfo(name = "residential_address")
    val residentialAddress: String,

    @ColumnInfo(name = "motivation_summary")
    val motivationSummary: String,

    @ColumnInfo(name = "application_status", defaultValue = "DRAFT")
    val applicationStatus: String = "DRAFT",

    @ColumnInfo(name = "allow_resubmission", defaultValue = "0")
    val allowResubmission: Boolean = false,

    @ColumnInfo(name = "internal_hr_notes")
    val internalHrNotes: String? = null,

    @ColumnInfo(name = "applicant_feedback")
    val applicantFeedback: String? = null,

    @ColumnInfo(name = "correction_requested", defaultValue = "0")
    val correctionRequested: Boolean = false,

    @ColumnInfo(name = "correction_request_reason")
    val correctionRequestReason: String? = null,

    @ColumnInfo(name = "offer_status", defaultValue = "NONE")
    val offerStatus: String = "NONE",

    @ColumnInfo(name = "offer_salary_cents")
    val offerSalaryCents: Long? = null,

    @ColumnInfo(name = "offer_start_date_epoch_day")
    val offerStartDateEpochDay: Long? = null,

    @ColumnInfo(name = "offer_notes")
    val offerNotes: String? = null,

    @ColumnInfo(name = "offer_issued_at_epoch_millis")
    val offerIssuedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "offer_responded_at_epoch_millis")
    val offerRespondedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "converted_employee_profile_id")
    val convertedEmployeeProfileId: Long? = null,

    @ColumnInfo(name = "submitted_at_epoch_millis")
    val submittedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
