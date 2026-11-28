package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.EmployeeCertificationEntity
import com.municipal.msmp.data.local.entity.EmployeeEmploymentHistoryEntity
import com.municipal.msmp.data.local.entity.EmployeeProfileEntity
import com.municipal.msmp.data.local.entity.EmployeeQualificationEntity
import com.municipal.msmp.data.local.entity.EmployeeSkillEntity
import com.municipal.msmp.data.local.entity.EmployeeTransferEntity
import com.municipal.msmp.data.local.entity.RoleEntity
import com.municipal.msmp.data.local.entity.UserEntity
import com.municipal.msmp.data.local.entity.UserRoleEntity

/**
 * Full Module 5 employee aggregate joining profile, optional linked [UserEntity] & roles,
 * assigned [DepartmentEntity], skills, qualifications, certifications, employment history,
 * and transfers.
 */
data class EmployeeFullRecordRelation(
    @Embedded
    val profile: EmployeeProfileEntity,

    @Relation(
        parentColumn = "userId",
        entityColumn = "userId"
    )
    val user: UserEntity?,

    @Relation(
        parentColumn = "department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?,

    @Relation(
        parentColumn = "employeeProfileId",
        entityColumn = "employee_profile_id"
    )
    val skills: List<EmployeeSkillEntity>,

    @Relation(
        parentColumn = "employeeProfileId",
        entityColumn = "employee_profile_id"
    )
    val qualifications: List<EmployeeQualificationEntity>,

    @Relation(
        parentColumn = "employeeProfileId",
        entityColumn = "employee_profile_id"
    )
    val certifications: List<EmployeeCertificationEntity>,

    @Relation(
        parentColumn = "employeeProfileId",
        entityColumn = "employee_profile_id"
    )
    val employmentHistory: List<EmployeeEmploymentHistoryEntity>,

    @Relation(
        parentColumn = "employeeProfileId",
        entityColumn = "employee_profile_id"
    )
    val transfers: List<EmployeeTransferEntity>,

    @Relation(
        parentColumn = "userId",
        entityColumn = "roleId",
        associateBy = Junction(UserRoleEntity::class)
    )
    val roles: List<RoleEntity>
)
