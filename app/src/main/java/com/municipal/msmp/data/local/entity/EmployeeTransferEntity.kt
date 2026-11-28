package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Audit trail of inter-departmental transfers, promotions, and redeployments.
 */
@Entity(
    tableName = "employee_transfers",
    foreignKeys = [
        ForeignKey(
            entity = EmployeeProfileEntity::class,
            parentColumns = ["employeeProfileId"],
            childColumns = ["employee_profile_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["from_department_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["to_department_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["approved_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["transfer_reference"], unique = true),
        Index(value = ["employee_profile_id"]),
        Index(value = ["from_department_id"]),
        Index(value = ["to_department_id"]),
        Index(value = ["approved_by_user_id"])
    ]
)
data class EmployeeTransferEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "transferId")
    val transferId: Long = 0L,

    @ColumnInfo(name = "transfer_reference")
    val transferReference: String,

    @ColumnInfo(name = "employee_profile_id")
    val employeeProfileId: Long,

    @ColumnInfo(name = "action_type")
    val actionType: String,

    @ColumnInfo(name = "from_department_id")
    val fromDepartmentId: Long? = null,

    @ColumnInfo(name = "from_department_name")
    val fromDepartmentName: String? = null,

    @ColumnInfo(name = "to_department_id")
    val toDepartmentId: Long? = null,

    @ColumnInfo(name = "to_department_name")
    val toDepartmentName: String? = null,

    @ColumnInfo(name = "from_job_title")
    val fromJobTitle: String,

    @ColumnInfo(name = "to_job_title")
    val toJobTitle: String,

    @ColumnInfo(name = "from_work_location")
    val fromWorkLocation: String? = null,

    @ColumnInfo(name = "to_work_location")
    val toWorkLocation: String? = null,

    @ColumnInfo(name = "effective_date_epoch_day")
    val effectiveDateEpochDay: Long,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "approved_by_user_id")
    val approvedByUserId: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
