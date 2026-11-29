package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.AddEmployeeCertificationInput
import com.municipal.msmp.domain.model.AddEmployeeQualificationInput
import com.municipal.msmp.domain.model.AddEmployeeSkillInput
import com.municipal.msmp.domain.model.AssignReportingRelationshipInput
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.DepartmentDirectoryItem
import com.municipal.msmp.domain.model.EmployeeDetailRecord
import com.municipal.msmp.domain.model.EmployeeEmploymentStatus
import com.municipal.msmp.domain.model.EmployeeSummaryRecord
import com.municipal.msmp.domain.model.EmployeeTransferRecord
import com.municipal.msmp.domain.model.JobTitleRecord
import com.municipal.msmp.domain.model.LinkableUserAccountSummary
import com.municipal.msmp.domain.model.OrganisationActionResult
import com.municipal.msmp.domain.model.OrganisationHierarchyNode
import com.municipal.msmp.domain.model.OrganisationOverviewSummary
import com.municipal.msmp.domain.model.RecordTransferOrPromotionInput
import com.municipal.msmp.domain.model.UpsertDepartmentInput
import com.municipal.msmp.domain.model.UpsertEmployeeInput
import com.municipal.msmp.domain.model.UpsertJobTitleInput
import com.municipal.msmp.domain.model.UserRoleType
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract for Batch 8: Employee and Municipal Department Management.
 * Enforces role-based permissions and anti-privilege-escalation checks in business logic.
 */
interface EmployeeDepartmentRepository {

    fun observeAllDepartments(): Flow<List<DepartmentDirectoryItem>>

    fun observeAllEmployees(): Flow<List<EmployeeSummaryRecord>>

    fun observeEmployeeDetail(employeeProfileId: Long): Flow<EmployeeDetailRecord?>

    fun observeJobTitles(): Flow<List<JobTitleRecord>>

    fun observeAllTransfers(): Flow<List<EmployeeTransferRecord>>

    fun observeOrganisationHierarchy(): Flow<List<OrganisationHierarchyNode>>

    fun observeOverviewSummary(): Flow<OrganisationOverviewSummary>

    fun observeLinkableUserAccounts(): Flow<List<LinkableUserAccountSummary>>

    fun observeDepartmentsForActor(actor: AuthenticatedUser?): Flow<List<DepartmentDirectoryItem>>

    fun observeEmployeesForActor(actor: AuthenticatedUser?): Flow<List<EmployeeSummaryRecord>>

    fun observeEmployeeDetailForActor(
        actor: AuthenticatedUser?,
        employeeProfileId: Long
    ): Flow<EmployeeDetailRecord?>

    fun observeJobTitlesForActor(actor: AuthenticatedUser?): Flow<List<JobTitleRecord>>

    fun observeTransfersForActor(actor: AuthenticatedUser?): Flow<List<EmployeeTransferRecord>>

    fun observeOrganisationHierarchyForActor(actor: AuthenticatedUser?): Flow<List<OrganisationHierarchyNode>>

    fun observeOverviewSummaryForActor(actor: AuthenticatedUser?): Flow<OrganisationOverviewSummary>

    fun observeLinkableUserAccountsForActor(actor: AuthenticatedUser?): Flow<List<LinkableUserAccountSummary>>

    suspend fun createOrUpdateDepartment(
        actorUserId: Long,
        input: UpsertDepartmentInput
    ): OrganisationActionResult

    suspend fun setDepartmentActiveStatus(
        actorUserId: Long,
        departmentId: Long,
        isActive: Boolean
    ): OrganisationActionResult

    suspend fun upsertJobTitle(
        actorUserId: Long,
        input: UpsertJobTitleInput
    ): OrganisationActionResult

    suspend fun registerOrUpdateEmployee(
        actorUserId: Long,
        input: UpsertEmployeeInput
    ): OrganisationActionResult

    suspend fun updateEmployeeStatus(
        actorUserId: Long,
        employeeProfileId: Long,
        newStatus: EmployeeEmploymentStatus,
        isFieldAvailable: Boolean,
        reason: String
    ): OrganisationActionResult

    suspend fun recordTransferOrPromotion(
        actorUserId: Long,
        input: RecordTransferOrPromotionInput
    ): OrganisationActionResult

    suspend fun assignSupervisor(
        actorUserId: Long,
        input: AssignReportingRelationshipInput
    ): OrganisationActionResult

    suspend fun linkEmployeeToUserAccount(
        actorUserId: Long,
        employeeProfileId: Long,
        targetUserId: Long?
    ): OrganisationActionResult

    suspend fun attemptSelfPrivilegeGrant(
        actorUserId: Long,
        targetUserId: Long,
        requestedRole: UserRoleType
    ): OrganisationActionResult

    suspend fun addEmployeeSkill(
        actorUserId: Long,
        input: AddEmployeeSkillInput
    ): OrganisationActionResult

    suspend fun removeEmployeeSkill(
        actorUserId: Long,
        employeeSkillId: Long
    ): OrganisationActionResult

    suspend fun addEmployeeQualification(
        actorUserId: Long,
        input: AddEmployeeQualificationInput
    ): OrganisationActionResult

    suspend fun removeEmployeeQualification(
        actorUserId: Long,
        qualificationId: Long
    ): OrganisationActionResult

    suspend fun addEmployeeCertification(
        actorUserId: Long,
        input: AddEmployeeCertificationInput
    ): OrganisationActionResult

    suspend fun removeEmployeeCertification(
        actorUserId: Long,
        certificationId: Long
    ): OrganisationActionResult
}
