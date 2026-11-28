package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "job_vacancies",
    foreignKeys = [
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["vacancy_reference"], unique = true),
        Index(value = ["department_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["vacancy_status"]),
        Index(value = ["closing_date_epoch_day"])
    ]
)
data class JobVacancyEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "vacancyId")
    val vacancyId: Long = 0L,

    @ColumnInfo(name = "vacancy_reference")
    val vacancyReference: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "department_id")
    val departmentId: Long,

    @ColumnInfo(name = "department_name_snapshot")
    val departmentNameSnapshot: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "responsibilities")
    val responsibilities: String,

    @ColumnInfo(name = "required_qualifications")
    val requiredQualifications: String,

    @ColumnInfo(name = "experience_requirements")
    val experienceRequirements: String,

    @ColumnInfo(name = "employment_type")
    val employmentType: String,

    @ColumnInfo(name = "salary_min_cents")
    val salaryMinCents: Long? = null,

    @ColumnInfo(name = "salary_max_cents")
    val salaryMaxCents: Long? = null,

    @ColumnInfo(name = "is_salary_disclosed", defaultValue = "0")
    val isSalaryDisclosed: Boolean = false,

    @ColumnInfo(name = "opening_date_epoch_day")
    val openingDateEpochDay: Long,

    @ColumnInfo(name = "closing_date_epoch_day")
    val closingDateEpochDay: Long,

    @ColumnInfo(name = "required_documents_summary")
    val requiredDocumentsSummary: String,

    @ColumnInfo(name = "vacancy_status", defaultValue = "DRAFT")
    val vacancyStatus: String = "DRAFT",

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long? = null,

    @ColumnInfo(name = "published_at_epoch_millis")
    val publishedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "closed_at_epoch_millis")
    val closedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
