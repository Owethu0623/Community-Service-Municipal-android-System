package com.municipal.msmp.domain.model

import java.time.LocalDate

/**
 * Domain enums and models for Batch 8: Employee and Organisational Department Management.
 */
enum class TransferActionType(val code: String, val displayName: String) {
    TRANSFER("TRANSFER", "Department Transfer"),
    PROMOTION("PROMOTION", "Promotion"),
    TRANSFER_AND_PROMOTION("TRANSFER_AND_PROMOTION", "Transfer & Promotion"),
    REDEPLOYMENT("REDEPLOYMENT", "Redeployment");

    companion object {
        fun fromCode(code: String): TransferActionType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: TRANSFER
    }
}

enum class CertificationStatus(val code: String, val displayName: String) {
    ACTIVE("ACTIVE", "Active"),
    EXPIRED("EXPIRED", "Expired"),
    PENDING_RENEWAL("PENDING_RENEWAL", "Pending Renewal");

    companion object {
        fun fromCode(code: String): CertificationStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ACTIVE
    }
}

enum class ReportingRelationshipType(val code: String, val displayName: String) {
    DIRECT("DIRECT", "Direct Line Manager"),
    ACTING("ACTING", "Acting Supervisor"),
    MATRIX("MATRIX", "Functional / Matrix Lead");

    companion object {
        fun fromCode(code: String): ReportingRelationshipType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DIRECT
    }
}

enum class SkillProficiencyLevel(val code: String, val displayName: String) {
    JUNIOR("JUNIOR", "Junior"),
    INTERMEDIATE("INTERMEDIATE", "Intermediate"),
    SENIOR("SENIOR", "Senior"),
    CERTIFIED("CERTIFIED", "Certified"),
    MASTER("MASTER", "Master / Lead");

    companion object {
        fun fromCode(code: String): SkillProficiencyLevel =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: INTERMEDIATE
    }
}

data class DepartmentDirectoryItem(
    val departmentId: Long,
    val departmentCode: String,
    val name: String,
    val description: String,
    val isActive: Boolean,
    val parentDepartmentId: Long?,
    val parentDepartmentName: String?,
    val headEmployeeProfileId: Long?,
    val headEmployeeName: String?,
    val headEmployeeNumber: String?,
    val officeLocation: String,
    val contactEmail: String,
    val employeeCount: Int,
    val activeEmployeeCount: Int,
    val isDemonstrationData: Boolean,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)

data class JobTitleRecord(
    val jobTitleId: Long,
    val titleCode: String,
    val titleName: String,
    val departmentId: Long?,
    val departmentName: String?,
    val gradeLevel: String,
    val defaultRoleCode: String?,
    val description: String,
    val isManagementRole: Boolean,
    val isActive: Boolean,
    val isDemonstrationData: Boolean
)

data class EmployeeQualificationRecord(
    val qualificationId: Long,
    val employeeProfileId: Long,
    val qualificationTitle: String,
    val institutionName: String,
    val nqfOrLevel: String,
    val fieldOfStudy: String,
    val completionYear: String,
    val isVerified: Boolean,
    val verifiedByUserId: Long?,
    val recordedAtEpochMillis: Long
)

data class EmployeeCertificationRecord(
    val certificationId: Long,
    val employeeProfileId: Long,
    val certificationName: String,
    val issuingAuthority: String,
    val certificateNumber: String?,
    val issuedDateEpochDay: Long?,
    val expiryDateEpochDay: Long?,
    val status: CertificationStatus,
    val recordedAtEpochMillis: Long
)

enum class CertificationExpiryState(val label: String) {
    VALID("Valid"),
    EXPIRING_SOON("Expiring Soon"),
    EXPIRED("Expired"),
    NO_EXPIRY("No Expiry Recorded")
}

fun EmployeeCertificationRecord.expiryState(
    todayEpochDay: Long = LocalDate.now().toEpochDay(),
    warningWindowDays: Long = 30L
): CertificationExpiryState {
    val expiry = expiryDateEpochDay ?: return if (status == CertificationStatus.EXPIRED) {
        CertificationExpiryState.EXPIRED
    } else {
        CertificationExpiryState.NO_EXPIRY
    }
    return when {
        status == CertificationStatus.EXPIRED || expiry < todayEpochDay -> CertificationExpiryState.EXPIRED
        expiry <= todayEpochDay + warningWindowDays -> CertificationExpiryState.EXPIRING_SOON
        else -> CertificationExpiryState.VALID
    }
}

data class EmployeeEmploymentHistoryRecord(
    val historyId: Long,
    val employeeProfileId: Long,
    val eventType: String,
    val departmentId: Long?,
    val departmentName: String,
    val jobTitle: String,
    val employmentType: EmploymentType,
    val employmentStatus: EmployeeEmploymentStatus,
    val workLocation: String,
    val effectiveDateEpochDay: Long,
    val endDateEpochDay: Long?,
    val notes: String?,
    val createdAtEpochMillis: Long
)

data class EmployeeTransferRecord(
    val transferId: Long,
    val transferReference: String,
    val employeeProfileId: Long,
    val employeeName: String,
    val employeeNumber: String,
    val actionType: TransferActionType,
    val fromDepartmentId: Long?,
    val fromDepartmentName: String?,
    val toDepartmentId: Long?,
    val toDepartmentName: String?,
    val fromJobTitle: String,
    val toJobTitle: String,
    val fromWorkLocation: String?,
    val toWorkLocation: String?,
    val effectiveDateEpochDay: Long,
    val reason: String,
    val approvedByName: String?,
    val createdAtEpochMillis: Long
)

data class ReportingRelationshipRecord(
    val relationshipId: Long,
    val employeeProfileId: Long,
    val employeeName: String,
    val employeeNumber: String,
    val supervisorEmployeeProfileId: Long,
    val supervisorName: String,
    val supervisorEmployeeNumber: String,
    val departmentId: Long?,
    val departmentName: String?,
    val relationshipType: ReportingRelationshipType,
    val effectiveDateEpochDay: Long,
    val endDateEpochDay: Long?,
    val isActive: Boolean,
    val notes: String?
)

data class LinkableUserAccountSummary(
    val userId: Long,
    val email: String,
    val fullName: String,
    val accountStatus: AccountStatus,
    val roles: List<UserRoleType>,
    val linkedEmployeeProfileId: Long?,
    val linkedEmployeeNumber: String?
) {
    val isStaffEligibleForLinking: Boolean
        get() = roles.any { it.isEmployeeRole }
}

data class EmployeeSummaryRecord(
    val employeeProfileId: Long,
    val employeeNumber: String,
    val userId: Long?,
    val linkedUserEmail: String?,
    val linkedRoles: List<UserRoleType>,
    val firstName: String,
    val lastName: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val departmentId: Long?,
    val departmentName: String?,
    val jobTitleId: Long?,
    val jobTitle: String,
    val employmentType: EmploymentType,
    val startDateEpochDay: Long,
    val employmentStatus: EmployeeEmploymentStatus,
    val supervisorEmployeeId: Long?,
    val supervisorName: String?,
    val supervisorEmployeeNumber: String?,
    val workLocation: String,
    val isFieldAvailable: Boolean,
    val isDemonstrationData: Boolean,
    val skills: List<EmployeeSkillSummary>,
    val qualificationsCount: Int,
    val certificationsCount: Int,
    val directReportsCount: Int
)

data class EmployeeDetailRecord(
    val summary: EmployeeSummaryRecord,
    val skills: List<EmployeeSkillSummary>,
    val qualifications: List<EmployeeQualificationRecord>,
    val certifications: List<EmployeeCertificationRecord>,
    val employmentHistory: List<EmployeeEmploymentHistoryRecord>,
    val transfers: List<EmployeeTransferRecord>,
    val reportingRelationships: List<ReportingRelationshipRecord>,
    val directReports: List<EmployeeSummaryRecord>
)

data class OrganisationHierarchyNode(
    val department: DepartmentDirectoryItem,
    val manager: EmployeeSummaryRecord?,
    val members: List<EmployeeSummaryRecord>,
    val reportingLinks: List<ReportingRelationshipRecord>,
    val childDepartments: List<DepartmentDirectoryItem>
)

data class OrganisationOverviewSummary(
    val totalDepartments: Int = 0,
    val activeDepartments: Int = 0,
    val totalEmployees: Int = 0,
    val activeEmployees: Int = 0,
    val linkedAccountsCount: Int = 0,
    val transfersRecordedCount: Int = 0
)

data class UpsertDepartmentInput(
    val departmentId: Long? = null,
    val departmentCode: String,
    val name: String,
    val description: String,
    val parentDepartmentId: Long? = null,
    val headEmployeeProfileId: Long? = null,
    val officeLocation: String = "",
    val contactEmail: String = ""
)

data class UpsertEmployeeInput(
    val employeeProfileId: Long? = null,
    val employeeNumber: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phoneNumber: String,
    val departmentId: Long?,
    val jobTitleId: Long? = null,
    val jobTitle: String,
    val employmentType: EmploymentType = EmploymentType.FULL_TIME,
    val startDateEpochDay: Long,
    val employmentStatus: EmployeeEmploymentStatus = EmployeeEmploymentStatus.ACTIVE,
    val supervisorEmployeeId: Long? = null,
    val workLocation: String,
    val isFieldAvailable: Boolean = true,
    val linkUserId: Long? = null
)

data class UpsertJobTitleInput(
    val jobTitleId: Long? = null,
    val titleCode: String,
    val titleName: String,
    val departmentId: Long? = null,
    val gradeLevel: String = "",
    val defaultRoleCode: String? = null,
    val description: String = "",
    val isManagementRole: Boolean = false
)

data class RecordTransferOrPromotionInput(
    val employeeProfileId: Long,
    val actionType: TransferActionType,
    val toDepartmentId: Long?,
    val toJobTitleId: Long? = null,
    val toJobTitle: String,
    val toWorkLocation: String,
    val newSupervisorEmployeeId: Long? = null,
    val effectiveDateEpochDay: Long,
    val reason: String
)

data class AddEmployeeSkillInput(
    val employeeProfileId: Long,
    val skillCode: String,
    val skillName: String,
    val categoryId: Long? = null,
    val proficiencyLevel: SkillProficiencyLevel = SkillProficiencyLevel.INTERMEDIATE
)

data class AddEmployeeQualificationInput(
    val employeeProfileId: Long,
    val qualificationTitle: String,
    val institutionName: String,
    val nqfOrLevel: String,
    val fieldOfStudy: String,
    val completionYear: String,
    val isVerified: Boolean = false
)

data class AddEmployeeCertificationInput(
    val employeeProfileId: Long,
    val certificationName: String,
    val issuingAuthority: String,
    val certificateNumber: String? = null,
    val issuedDateEpochDay: Long? = null,
    val expiryDateEpochDay: Long? = null,
    val status: CertificationStatus = CertificationStatus.ACTIVE
)

data class AssignReportingRelationshipInput(
    val employeeProfileId: Long,
    val supervisorEmployeeProfileId: Long,
    val departmentId: Long? = null,
    val relationshipType: ReportingRelationshipType = ReportingRelationshipType.DIRECT,
    val effectiveDateEpochDay: Long,
    val notes: String? = null
)

sealed class OrganisationActionResult {
    data class Success(val message: String, val recordId: Long? = null) : OrganisationActionResult()
    data class Failure(val message: String) : OrganisationActionResult()
}
