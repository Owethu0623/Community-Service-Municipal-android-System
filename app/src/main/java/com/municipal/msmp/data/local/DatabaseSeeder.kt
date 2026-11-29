package com.municipal.msmp.data.local

import androidx.room.withTransaction
import com.municipal.msmp.data.local.entity.AssetCategoryEntity
import com.municipal.msmp.data.local.entity.AssetConditionHistoryEntity
import com.municipal.msmp.data.local.entity.AssetLocationEntity
import com.municipal.msmp.data.local.entity.BookingRequirementEntity
import com.municipal.msmp.data.local.entity.ComplaintCategoryEntity
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.DocumentCategoryEntity
import com.municipal.msmp.data.local.entity.EmployeeCertificationEntity
import com.municipal.msmp.data.local.entity.EmployeeEmploymentHistoryEntity
import com.municipal.msmp.data.local.entity.EmployeeProfileEntity
import com.municipal.msmp.data.local.entity.EmployeeQualificationEntity
import com.municipal.msmp.data.local.entity.EmployeeSkillEntity
import com.municipal.msmp.data.local.entity.FacilityCategoryEntity
import com.municipal.msmp.data.local.entity.FacilityClosureEntity
import com.municipal.msmp.data.local.entity.FacilityEntity
import com.municipal.msmp.data.local.entity.FacilityImageEntity
import com.municipal.msmp.data.local.entity.FacilityOperatingHoursEntity
import com.municipal.msmp.data.local.entity.FacilityRateEntity
import com.municipal.msmp.data.local.entity.FinanceAuditEntity
import com.municipal.msmp.data.local.entity.FuelTransactionEntity
import com.municipal.msmp.data.local.entity.GeographicReferenceEntity
import com.municipal.msmp.data.local.entity.InventoryAuditEntity
import com.municipal.msmp.data.local.entity.InventoryCategoryEntity
import com.municipal.msmp.data.local.entity.InventoryItemEntity
import com.municipal.msmp.data.local.entity.InventoryLocationEntity
import com.municipal.msmp.data.local.entity.JobTitleEntity
import com.municipal.msmp.data.local.entity.JobVacancyEntity
import com.municipal.msmp.data.local.entity.MaintenanceCategoryEntity
import com.municipal.msmp.data.local.entity.MaintenanceCompletionChecklistEntity
import com.municipal.msmp.data.local.entity.MunicipalAssetEntity
import com.municipal.msmp.data.local.entity.MunicipalProjectEntity
import com.municipal.msmp.data.local.entity.MunicipalSuburbEntity
import com.municipal.msmp.data.local.entity.MunicipalWardEntity
import com.municipal.msmp.data.local.entity.PermissionEntity
import com.municipal.msmp.data.local.entity.ProjectActivityEntity
import com.municipal.msmp.data.local.entity.ProjectAssignmentEntity
import com.municipal.msmp.data.local.entity.ProjectAttachmentEntity
import com.municipal.msmp.data.local.entity.ProjectBudgetEntity
import com.municipal.msmp.data.local.entity.ProjectExpenditureEntity
import com.municipal.msmp.data.local.entity.ProjectMilestoneEntity
import com.municipal.msmp.data.local.entity.ProjectPhaseEntity
import com.municipal.msmp.data.local.entity.ProjectProgressUpdateEntity
import com.municipal.msmp.data.local.entity.ProjectRiskEntity
import com.municipal.msmp.data.local.entity.PublicAnnouncementEntity
import com.municipal.msmp.data.local.entity.PublicConsultationEntity
import com.municipal.msmp.data.local.entity.ReportingRelationshipEntity
import com.municipal.msmp.data.local.entity.RoleEntity
import com.municipal.msmp.data.local.entity.StockMovementEntity
import com.municipal.msmp.data.local.entity.StockReorderLevelEntity
import com.municipal.msmp.data.local.entity.StockSupplierLinkEntity
import com.municipal.msmp.data.local.entity.VehicleAssignmentEntity
import com.municipal.msmp.data.local.entity.VehicleDriverEntity
import com.municipal.msmp.data.local.entity.VehicleEntity
import com.municipal.msmp.data.local.entity.VehicleMaintenanceEntity
import com.municipal.msmp.data.local.entity.VehicleServiceEntity
import com.municipal.msmp.data.local.entity.VehicleStatusHistoryEntity
import com.municipal.msmp.data.local.entity.VehicleTripEntity
import com.municipal.msmp.data.local.entity.GoodsReceiptEntity
import com.municipal.msmp.data.local.entity.GoodsReceiptItemEntity
import com.municipal.msmp.data.local.entity.ProcurementApprovalEntity
import com.municipal.msmp.data.local.entity.ProcurementRequestEntity
import com.municipal.msmp.data.local.entity.ProcurementRequestItemEntity
import com.municipal.msmp.data.local.entity.ProcurementStatusHistoryEntity
import com.municipal.msmp.data.local.entity.PurchaseOrderEntity
import com.municipal.msmp.data.local.entity.PurchaseOrderItemEntity
import com.municipal.msmp.data.local.entity.QuotationEvaluationEntity
import com.municipal.msmp.data.local.entity.QuotationItemEntity
import com.municipal.msmp.data.local.entity.SupplierDocumentEntity
import com.municipal.msmp.data.local.entity.SupplierEntity
import com.municipal.msmp.data.local.entity.SupplierQuotationEntity
import com.municipal.msmp.data.local.entity.ComplianceEvidenceEntity
import com.municipal.msmp.data.local.entity.ComplianceRequirementEntity
import com.municipal.msmp.data.local.entity.ComplianceReviewEntity
import com.municipal.msmp.data.local.entity.CorrectiveActionEntity
import com.municipal.msmp.data.local.entity.PerformanceEvidenceEntity
import com.municipal.msmp.data.local.entity.PerformanceIndicatorEntity
import com.municipal.msmp.data.local.entity.PerformanceResultEntity
import com.municipal.msmp.data.local.entity.PerformanceTargetEntity
import com.municipal.msmp.data.local.entity.RiskEntity
import com.municipal.msmp.data.local.entity.RiskMitigationEntity
import com.municipal.msmp.data.local.entity.RiskReviewEntity
import com.municipal.msmp.data.local.entity.AuditLogEntity
import com.municipal.msmp.data.local.entity.EmployeeAttendanceEntity
import com.municipal.msmp.data.local.entity.FieldTaskAssignmentEntity
import com.municipal.msmp.data.local.entity.FieldTaskEntity
import com.municipal.msmp.data.local.entity.FieldTaskEvidenceEntity
import com.municipal.msmp.data.local.entity.FieldTaskStatusHistoryEntity
import com.municipal.msmp.data.local.entity.FieldTaskUpdateEntity
import com.municipal.msmp.data.local.entity.RolePermissionEntity
import com.municipal.msmp.data.local.entity.SecurityEventEntity
import com.municipal.msmp.data.local.entity.ShiftAssignmentEntity
import com.municipal.msmp.data.local.entity.SystemSettingEntity
import com.municipal.msmp.data.local.entity.WorkShiftEntity
import com.municipal.msmp.data.local.entity.WorkforceAvailabilityEntity
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AssetCategoryCode
import com.municipal.msmp.domain.model.AssetConditionRating
import com.municipal.msmp.domain.model.AssetOperationalStatus
import com.municipal.msmp.domain.model.AuditActionType
import com.municipal.msmp.domain.model.ComplaintCategoryCode
import com.municipal.msmp.domain.model.ComplianceRiskPerformancePolicy
import com.municipal.msmp.domain.model.DocumentCategoryCode
import com.municipal.msmp.domain.model.IndicatorDirection
import com.municipal.msmp.domain.model.LocationCaptureSource
import com.municipal.msmp.domain.model.MsmpAccessControl
import com.municipal.msmp.domain.model.RiskScoringConfig
import com.municipal.msmp.domain.model.RiskScoringMethod
import com.municipal.msmp.domain.model.SecurityEventType
import com.municipal.msmp.domain.model.SecurityResolutionStatus
import com.municipal.msmp.domain.model.SecuritySeverity
import com.municipal.msmp.domain.model.SystemAdminPermissionCodes
import com.municipal.msmp.domain.model.SystemSettingCategory
import com.municipal.msmp.domain.model.SystemSettingValueType
import com.municipal.msmp.domain.model.UserRoleType
import java.time.LocalDate
import java.util.Locale

/**
 * Seeds all 16 municipal roles, baseline + Modules 2–5 permissions, the 7 municipal
 * maintenance categories, 12 canonical municipal departments (plus Public Facilities),
 * mandatory completion checklist items, Module 3 demonstration facilities, Module 4 vacancies,
 * and Module 5 demonstration organisational hierarchy safely using IGNORE conflict strategy.
 *
 * Intentionally does NOT seed hardcoded user passwords or default administrator credentials.
 */
class DatabaseSeeder(
    private val database: MsmpDatabase
) {

    suspend fun seedFoundationIfNeeded() {
        val now = System.currentTimeMillis()
        database.withTransaction {
            database.roleDao().insertRoles(defaultRoles())
            database.permissionDao().insertPermissions(defaultPermissions())
            database.maintenanceCategoryDao().insertCategories(defaultMaintenanceCategories(now))
            database.departmentDao().insertDepartments(defaultDepartments(now))
            database.maintenanceCompletionChecklistDao().insertChecklistItems(defaultCompletionChecklist())
            backfillMissingEmployeeProfiles(now)
            seedFacilityBookingFoundationIfNeeded(now)
            seedHrRecruitmentFoundationIfNeeded(now)
            seedEmployeeAndDepartmentFoundationIfNeeded(now)
            seedDocumentCategoriesIfNeeded(now)
            seedComplaintsAppealsAndParticipationIfNeeded(now)
            seedGisAndAssetsFoundationIfNeeded(now)
            seedFleetFoundationIfNeeded(now)
            seedInventoryFoundationIfNeeded(now)
            seedProjectsFoundationIfNeeded(now)
            seedProcurementFoundationIfNeeded(now)
            seedComplianceRiskPerformanceFoundationIfNeeded(now)
            seedWorkforceSchedulingFoundationIfNeeded(now)
            seedSystemAdminFoundationIfNeeded(now)
        }
    }

    private suspend fun backfillMissingEmployeeProfiles(now: Long) {
        val allUsers = database.userDao().getAllUsersWithRoles()
        if (allUsers.isEmpty()) return
        val departments = database.departmentDao().getActiveDepartments()
        val defaultDepartment = departments.firstOrNull()
        val todayEpochDay = LocalDate.now().toEpochDay()
        var nextSeq = (database.employeeProfileDao().getMaxProfileId() ?: 0L) + 1L

        allUsers.forEach { relation ->
            val employeeRoles = relation.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }
                .filter { it.isEmployeeRole }
            if (employeeRoles.isNotEmpty()) {
                val existing = database.employeeProfileDao().getByUserId(relation.user.userId)
                if (existing == null) {
                    val primary = employeeRoles.first()
                    val status = when (AccountStatus.fromCode(relation.user.accountStatus)) {
                        AccountStatus.ACTIVE -> "ACTIVE"
                        AccountStatus.SUSPENDED -> "SUSPENDED"
                        else -> "INACTIVE"
                    }
                    val empNumber = generateUniqueEmployeeNumber(nextSeq)
                    nextSeq += 1L
                    database.employeeProfileDao().insertProfile(
                        EmployeeProfileEntity(
                            userId = relation.user.userId,
                            employeeNumber = empNumber,
                            firstName = relation.user.firstName.ifBlank {
                                relation.user.fullName.substringBefore(' ', relation.user.fullName)
                            },
                            lastName = relation.user.lastName.ifBlank {
                                relation.user.fullName.substringAfter(' ', "")
                            },
                            fullName = relation.user.fullName,
                            email = relation.user.email,
                            phoneNumber = relation.user.phoneNumber,
                            departmentId = defaultDepartment?.departmentId,
                            jobTitle = primary.displayName,
                            employmentType = "FULL_TIME",
                            startDateEpochDay = todayEpochDay,
                            employmentStatus = status,
                            workLocation = defaultDepartment?.officeLocation?.ifBlank { "Civic Precinct" } ?: "Civic Precinct",
                            isFieldAvailable = status == "ACTIVE" && relation.user.isActive,
                            isDemonstrationData = true,
                            createdAtEpochMillis = now,
                            updatedAtEpochMillis = now
                        )
                    )
                }
            }
        }
    }

    private suspend fun generateUniqueEmployeeNumber(startSeq: Long): String {
        var seq = startSeq
        while (true) {
            val candidate = String.format(Locale.US, "EMP-%04d", seq)
            if (database.employeeProfileDao().getByEmployeeNumber(candidate) == null) {
                return candidate
            }
            seq += 1L
        }
    }

    private fun defaultRoles(): List<RoleEntity> =
        UserRoleType.entries.map { roleType ->
            RoleEntity(
                roleCode = roleType.roleCode,
                roleName = roleType.displayName,
                description = roleType.description
            )
        }

    private fun defaultPermissions(): List<PermissionEntity> = listOf(
        PermissionEntity(
            permissionCode = "IDENTITY_SELF_VIEW",
            permissionName = "View Own Profile",
            moduleCode = MODULE_IDENTITY,
            description = "Allows an authenticated user to view and update permitted personal profile fields."
        ),
        PermissionEntity(
            permissionCode = "IDENTITY_ADMIN_MANAGE",
            permissionName = "Manage Platform Accounts",
            moduleCode = MODULE_IDENTITY,
            description = "Authorizes technical identity account lifecycle management without granting business approvals."
        ),
        PermissionEntity(
            permissionCode = "SYSTEM_SECURITY_CONFIG",
            permissionName = "Configure System Security",
            moduleCode = MODULE_SYSTEM_ADMIN,
            description = "Authorizes System Administrators to manage platform technical security configuration."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_CITIZEN_VIEW",
            permissionName = "Access Citizen Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the Citizen Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_CANDIDATE_VIEW",
            permissionName = "Access Candidate Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the Candidate Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_TECHNICIAN_VIEW",
            permissionName = "Access Technician Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the Technician Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_SUPERVISOR_VIEW",
            permissionName = "Access Supervisor Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the Supervisor Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_ADMIN_VIEW",
            permissionName = "Access Administrator Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the Administrator Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_HR_VIEW",
            permissionName = "Access HR Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the HR Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_FINANCE_VIEW",
            permissionName = "Access Finance Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the Finance Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_BOOKING_VIEW",
            permissionName = "Access Facility Booking Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the Facility Booking Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_PROCUREMENT_VIEW",
            permissionName = "Access Procurement Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the Procurement Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_PROJECTS_VIEW",
            permissionName = "Access Projects Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the Projects Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_COMPLIANCE_VIEW",
            permissionName = "Access Compliance Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the Compliance Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_AUDIT_VIEW",
            permissionName = "Access Audit Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the Audit Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_DEPARTMENT_VIEW",
            permissionName = "Access Department Management Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the Department Management Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_FLEET_VIEW",
            permissionName = "Access Fleet Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the Fleet Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_STORES_VIEW",
            permissionName = "Access Stores and Inventory Dashboard",
            moduleCode = MODULE_IDENTITY,
            description = "Grants access to the Stores and Inventory Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "DASHBOARD_SYSTEM_ADMIN_VIEW",
            permissionName = "Access System Administration Dashboard",
            moduleCode = MODULE_SYSTEM_ADMIN,
            description = "Grants access to the System Administration Dashboard workspace."
        ),
        PermissionEntity(
            permissionCode = "MAINTENANCE_ADMIN_REVIEW",
            permissionName = "Review Maintenance Requests",
            moduleCode = MODULE_MAINTENANCE,
            description = "Authorizes municipal Administrators to review, approve, reject, and link duplicate requests."
        ),
        PermissionEntity(
            permissionCode = "MAINTENANCE_PRIORITY_MANAGE",
            permissionName = "Manage Request Priority",
            moduleCode = MODULE_MAINTENANCE,
            description = "Authorizes municipal Administrators to assign and update maintenance request priority."
        ),
        PermissionEntity(
            permissionCode = "MAINTENANCE_DEPARTMENT_ASSIGN",
            permissionName = "Assign Maintenance Departments",
            moduleCode = MODULE_MAINTENANCE,
            description = "Authorizes municipal Administrators to assign or reassign requests to departments."
        ),
        PermissionEntity(
            permissionCode = "MAINTENANCE_TECHNICIAN_ASSIGN",
            permissionName = "Assign & Reassign Technicians",
            moduleCode = MODULE_MAINTENANCE,
            description = "Authorizes Administrators and Supervisors to dispatch active technicians."
        ),
        PermissionEntity(
            permissionCode = "MAINTENANCE_TECH_EXECUTE",
            permissionName = "Execute Assigned Maintenance Work",
            moduleCode = MODULE_MAINTENANCE,
            description = "Authorizes Technicians to acknowledge jobs, update progress, log notes/materials, and submit completion."
        ),
        PermissionEntity(
            permissionCode = "MAINTENANCE_SUPERVISOR_VERIFY",
            permissionName = "Verify Maintenance Completion",
            moduleCode = MODULE_MAINTENANCE,
            description = "Authorizes Supervisors to independently verify completed work or return it for rework."
        ),
        PermissionEntity(
            permissionCode = "FACILITY_BOOKING_APPLY",
            permissionName = "Apply for Municipal Facility Booking",
            moduleCode = MODULE_FACILITY_BOOKING,
            description = "Allows citizens to browse facilities and submit booking applications."
        ),
        PermissionEntity(
            permissionCode = "FACILITY_BOOKING_REVIEW",
            permissionName = "Review Facility Booking Applications",
            moduleCode = MODULE_FACILITY_BOOKING,
            description = "Authorizes Booking Officers to review, request info, approve, reject, and hold facility bookings without verifying payments."
        ),
        PermissionEntity(
            permissionCode = "FACILITY_ADMIN_MANAGE",
            permissionName = "Manage Municipal Facilities & Schedules",
            moduleCode = MODULE_FACILITY_BOOKING,
            description = "Authorizes Booking Officers and Administrators to manage facilities, rates, operating hours, closures, and requirements."
        ),
        PermissionEntity(
            permissionCode = "FINANCE_PAYMENT_VERIFY_HOOK",
            permissionName = "Verify Booking Payments (Finance Workflow)",
            moduleCode = MODULE_FINANCE,
            description = "Reserved for Finance Officers to verify received payments before bookings become confirmed."
        ),
        PermissionEntity(
            permissionCode = "FINANCE_INVOICE_MANAGE",
            permissionName = "Create, Issue & Cancel Municipal Invoices",
            moduleCode = MODULE_FINANCE,
            description = "Authorizes Finance Officers to create draft invoices, issue invoices, and perform authorized cancellations with reasons."
        ),
        PermissionEntity(
            permissionCode = "FINANCE_PAYMENT_RECORD",
            permissionName = "Record Municipal Payments",
            moduleCode = MODULE_FINANCE,
            description = "Authorizes Finance Officers to record EFT, card, and cash counter payments against invoices."
        ),
        PermissionEntity(
            permissionCode = "FINANCE_PAYMENT_VERIFY",
            permissionName = "Verify or Reject Payment Proofs",
            moduleCode = MODULE_FINANCE,
            description = "Restricts payment proof inspection and payment verification or rejection strictly to Finance Officers."
        ),
        PermissionEntity(
            permissionCode = "FINANCE_REFUND_MANAGE",
            permissionName = "Approve & Process Refund Requests",
            moduleCode = MODULE_FINANCE,
            description = "Authorizes Finance Officers to review refund requests linked to verified payments and record simulated processing references."
        ),
        PermissionEntity(
            permissionCode = "FINANCE_REPORTS_VIEW",
            permissionName = "View Municipal Finance Reports",
            moduleCode = MODULE_FINANCE,
            description = "Authorizes Finance Officers to run date-filtered revenue, outstanding invoice, payment, and refund reports."
        ),
        PermissionEntity(
            permissionCode = "HR_VACANCY_MANAGE",
            permissionName = "Manage Municipal Job Vacancies",
            moduleCode = MODULE_HR_RECRUITMENT,
            description = "Authorizes HR Officers to draft, edit, publish, close, and archive municipal job vacancies."
        ),
        PermissionEntity(
            permissionCode = "HR_RECRUITMENT_REVIEW",
            permissionName = "Review Candidate Applications & Interviews",
            moduleCode = MODULE_HR_RECRUITMENT,
            description = "Authorizes HR Officers to inspect candidate PII, shortlist candidates, schedule interviews, and record outcomes."
        ),
        PermissionEntity(
            permissionCode = "HR_APPLICATION_SUBMIT",
            permissionName = "Apply for Municipal Vacancies",
            moduleCode = MODULE_HR_RECRUITMENT,
            description = "Allows registered citizens and candidates to browse published vacancies and submit job applications."
        ),
        PermissionEntity(
            permissionCode = "ORG_DEPARTMENT_MANAGE",
            permissionName = "Manage Municipal Departments",
            moduleCode = MODULE_EMPLOYEE_ORG,
            description = "Authorizes Administrators to create, edit, activate, and deactivate municipal departments."
        ),
        PermissionEntity(
            permissionCode = "ORG_EMPLOYEE_MANAGE",
            permissionName = "Manage Municipal Employee Profiles",
            moduleCode = MODULE_EMPLOYEE_ORG,
            description = "Authorizes HR Officers and Administrators to manage employee records, transfers, job titles, skills, qualifications, certifications, and reporting lines."
        ),
        PermissionEntity(
            permissionCode = "ORG_HIERARCHY_VIEW",
            permissionName = "View Organisational Structure & Reporting Lines",
            moduleCode = MODULE_EMPLOYEE_ORG,
            description = "Allows authorised staff to inspect municipal departments, managers, supervisors, and reporting relationships."
        ),
        PermissionEntity(
            permissionCode = "NOTIFICATIONS_INBOX_VIEW",
            permissionName = "Access Personal Notification Centre",
            moduleCode = MODULE_NOTIFICATIONS_DOCUMENTS,
            description = "Allows authenticated users to view their own local notifications, mark items read, and manage category preferences."
        ),
        PermissionEntity(
            permissionCode = "DOCUMENT_CENTRE_VIEW",
            permissionName = "Access Role-Scoped Document Centre",
            moduleCode = MODULE_NOTIFICATIONS_DOCUMENTS,
            description = "Allows users to view documents owned by them or permitted via category confidentiality and explicit access grants."
        ),
        PermissionEntity(
            permissionCode = "DOCUMENT_CENTRE_UPLOAD",
            permissionName = "Upload & Version Managed Documents",
            moduleCode = MODULE_NOTIFICATIONS_DOCUMENTS,
            description = "Allows authorized users to copy validated documents into app-managed internal storage and publish new versions."
        ),
        PermissionEntity(
            permissionCode = "DOCUMENT_ACCESS_MANAGE",
            permissionName = "Manage Document Access Grants",
            moduleCode = MODULE_NOTIFICATIONS_DOCUMENTS,
            description = "Allows document owners and delegated managers to grant or revoke per-user and per-role access."
        ),
        PermissionEntity(
            permissionCode = "COMPLAINT_SUBMIT",
            permissionName = "Submit Municipal Complaints",
            moduleCode = MODULE_COMPLAINTS_APPEALS,
            description = "Allows registered users to submit complaints and track public updates on their own cases."
        ),
        PermissionEntity(
            permissionCode = "COMPLAINT_REVIEW_MANAGE",
            permissionName = "Review, Assign & Resolve Complaints",
            moduleCode = MODULE_COMPLAINTS_APPEALS,
            description = "Authorizes designated municipal officers to assign departments, request information, record private internal investigation notes, escalate, and resolve complaints."
        ),
        PermissionEntity(
            permissionCode = "APPEAL_SUBMIT",
            permissionName = "Submit Administrative Appeals",
            moduleCode = MODULE_COMPLAINTS_APPEALS,
            description = "Allows users to appeal eligible municipal complaint, maintenance, booking, recruitment, or finance decisions."
        ),
        PermissionEntity(
            permissionCode = "APPEAL_DECIDE",
            permissionName = "Review & Decide Appeals",
            moduleCode = MODULE_COMPLAINTS_APPEALS,
            description = "Authorizes Administrators, Compliance Officers, and Department Managers to review and decide independent appeals."
        ),
        PermissionEntity(
            permissionCode = "PUBLIC_PARTICIPATION_RESPOND",
            permissionName = "Participate in Public Consultations",
            moduleCode = MODULE_COMPLAINTS_APPEALS,
            description = "Allows citizens to view municipal notices and submit feedback or survey responses on open consultations."
        ),
        PermissionEntity(
            permissionCode = "PUBLIC_PARTICIPATION_MANAGE",
            permissionName = "Publish Consultations & Announcements",
            moduleCode = MODULE_COMPLAINTS_APPEALS,
            description = "Authorizes designated governance officers to publish civic announcements, meetings, surveys, and consultations."
        ),
        PermissionEntity(
            permissionCode = "ASSET_REGISTER_MANAGE",
            permissionName = "Register & Update Municipal Assets",
            moduleCode = MODULE_GIS_ASSETS,
            description = "Authorizes designated staff to register new municipal assets, edit specifications, and update GIS locations."
        ),
        PermissionEntity(
            permissionCode = "ASSET_INSPECT",
            permissionName = "Record Municipal Asset Inspections",
            moduleCode = MODULE_GIS_ASSETS,
            description = "Authorizes operational and technical staff to record field inspections against municipal assets."
        ),
        PermissionEntity(
            permissionCode = "ASSET_DAMAGE_REPORT",
            permissionName = "Report Municipal Asset Damage",
            moduleCode = MODULE_GIS_ASSETS,
            description = "Authorizes municipal staff to report asset damage and update condition ratings and operational status."
        ),
        PermissionEntity(
            permissionCode = "ASSET_MAINTENANCE_LINK",
            permissionName = "Record Asset Maintenance & Link Requests",
            moduleCode = MODULE_GIS_ASSETS,
            description = "Authorizes municipal staff to record asset maintenance work and link existing maintenance requests without duplicating requests."
        ),
        PermissionEntity(
            permissionCode = "GIS_REPORTS_VIEW",
            permissionName = "View Municipal GIS & Asset Reports",
            moduleCode = MODULE_GIS_ASSETS,
            description = "Authorizes staff and auditors to inspect ward/category asset breakdowns, damaged asset lists, and maintenance hotspots."
        ),
        PermissionEntity(
            permissionCode = "FLEET_REGISTER_MANAGE",
            permissionName = "Manage Municipal Vehicle & Driver Register",
            moduleCode = MODULE_FLEET,
            description = "Authorizes designated Fleet Officers and managers to register/update municipal vehicles and drivers."
        ),
        PermissionEntity(
            permissionCode = "FLEET_ASSIGNMENTS_MANAGE",
            permissionName = "Assign Vehicles & Log Returns/Trips",
            moduleCode = MODULE_FLEET,
            description = "Authorizes Fleet Officers and supervisors to assign vehicles/drivers, record returns, and verify trip logs."
        ),
        PermissionEntity(
            permissionCode = "FLEET_MAINTENANCE_MANAGE",
            permissionName = "Record Vehicle Servicing & Repairs",
            moduleCode = MODULE_FLEET,
            description = "Authorizes Fleet Officers and technicians to log scheduled vehicle servicing, repairs, downtime, and maintenance costs."
        ),
        PermissionEntity(
            permissionCode = "FLEET_FUEL_MANAGE",
            permissionName = "Record Fleet Fuel Transactions",
            moduleCode = MODULE_FLEET,
            description = "Authorizes Fleet Officers and field staff to record municipal fuel purchases and odometer readings."
        ),
        PermissionEntity(
            permissionCode = "FLEET_REPORTS_VIEW",
            permissionName = "View Fleet Utilisation & Cost Reports",
            moduleCode = MODULE_FLEET,
            description = "Authorizes Fleet Officers, managers, finance, and auditors to inspect fleet availability, fuel, maintenance, and expiry reports."
        ),
        PermissionEntity(
            permissionCode = "INVENTORY_VIEW",
            permissionName = "View Municipal Stores & Inventory Register",
            moduleCode = MODULE_INVENTORY,
            description = "Allows municipal staff to inspect stores catalogue items, stock balances, and movement logs."
        ),
        PermissionEntity(
            permissionCode = "INVENTORY_REGISTER_MANAGE",
            permissionName = "Manage Inventory Item Register",
            moduleCode = MODULE_INVENTORY,
            description = "Authorizes Stores Officers, Administrators, and Department Managers to register and update inventory items."
        ),
        PermissionEntity(
            permissionCode = "INVENTORY_MOVEMENTS_MANAGE",
            permissionName = "Record Stock Receipts, Issues, Returns, Adjustments & Transfers",
            moduleCode = MODULE_INVENTORY,
            description = "Authorizes Stores Officers and Administrators to record stock ledger movements with transactional balance updates."
        ),
        PermissionEntity(
            permissionCode = "INVENTORY_STOCK_REQUEST_SUBMIT",
            permissionName = "Submit Departmental Stock Requests",
            moduleCode = MODULE_INVENTORY,
            description = "Allows field and departmental staff to submit stock requisitions without deducting stock at submission."
        ),
        PermissionEntity(
            permissionCode = "INVENTORY_STOCK_REQUEST_APPROVE",
            permissionName = "Review Stock Requests (Supervisor)",
            moduleCode = MODULE_INVENTORY,
            description = "Authorizes Supervisors, Department Managers, and Administrators to review departmental stock requests."
        ),
        PermissionEntity(
            permissionCode = "INVENTORY_STOCK_ISSUE",
            permissionName = "Approve Availability & Issue Stock Requests",
            moduleCode = MODULE_INVENTORY,
            description = "Authorizes Stores Officers and Administrators to check store availability, approve or reject requests, and issue stock."
        ),
        PermissionEntity(
            permissionCode = "INVENTORY_PROCUREMENT_PREP_VIEW",
            permissionName = "View Low-Stock Alerts & Procurement Preparation",
            moduleCode = MODULE_INVENTORY,
            description = "Authorizes Stores, Procurement, Finance, Audit, and management roles to inspect reorder recommendations prepared for Batch 16."
        ),
        PermissionEntity(
            permissionCode = "PROJECT_REGISTER_MANAGE",
            permissionName = "Create & Manage Municipal Infrastructure Projects",
            moduleCode = MODULE_PROJECTS,
            description = "Authorizes Project Managers, Administrators, and Department Managers to register projects, manage phases/activities/milestones, and control citizen publishing."
        ),
        PermissionEntity(
            permissionCode = "PROJECT_PROGRESS_RECORD",
            permissionName = "Record Project Progress & Site Evidence",
            moduleCode = MODULE_PROJECTS,
            description = "Authorizes Project Managers, Supervisors, and assigned Engineers/Technicians to record verified project progress updates with explanations and site photographs."
        ),
        PermissionEntity(
            permissionCode = "PROJECT_RISK_MONITOR",
            permissionName = "Monitor Project Delays, Risks & Corrective Actions",
            moduleCode = MODULE_PROJECTS,
            description = "Authorizes Project Managers, Compliance Officers, Administrators, and Department Managers to manage project risks and corrective measures."
        ),
        PermissionEntity(
            permissionCode = "PROJECT_FINANCE_MANAGE",
            permissionName = "Manage Project Budgets & Record Project Expenditure",
            moduleCode = MODULE_PROJECTS,
            description = "Authorizes Project Managers, Finance Officers, Administrators, and Department Managers to allocate budgets and record expenditure linked to Batch 9 finance audit controls."
        ),
        PermissionEntity(
            permissionCode = "PROCUREMENT_SUPPLIER_MANAGE",
            permissionName = "Manage Supplier Master & Compliance Records",
            moduleCode = MODULE_PROCUREMENT,
            description = "Authorizes Procurement Officers, Administrators, and Department Managers to onboard suppliers, verify compliance docs, and update supplier operational status."
        ),
        PermissionEntity(
            permissionCode = "PROCUREMENT_SENSITIVE_VIEW",
            permissionName = "View Confidential Supplier Compliance & Tax Records",
            moduleCode = MODULE_PROCUREMENT,
            description = "Restricts supplier tax/VAT, registration, CSD, bank reference, and compliance documents to authorized Procurement, Finance, Compliance, Audit, and Management roles."
        ),
        PermissionEntity(
            permissionCode = "PROCUREMENT_REQUEST_SUBMIT",
            permissionName = "Submit Departmental Procurement Requests",
            moduleCode = MODULE_PROCUREMENT,
            description = "Authorizes operational municipal departments and Stores Officers to draft and submit procurement requisitions."
        ),
        PermissionEntity(
            permissionCode = "PROCUREMENT_APPROVE_AND_AWARD",
            permissionName = "Review, Evaluate Quotations & Authorise Procurement Awards",
            moduleCode = MODULE_PROCUREMENT,
            description = "Authorizes independent reviewers, Finance Officers, Department Managers, and Procurement Officers to approve requisitions, evaluate quotations, and authorise awards/POs without self-approval."
        ),
        PermissionEntity(
            permissionCode = "PROCUREMENT_GOODS_RECEIPT",
            permissionName = "Receive Goods & Integrate Accepted Stock into Inventory",
            moduleCode = MODULE_PROCUREMENT,
            description = "Authorizes Stores Officers, Procurement Officers, Supervisors, and Administrators to record partial/full deliveries and post accepted items into Batch 14 Inventory."
        ),
        PermissionEntity(
            permissionCode = "PROCUREMENT_FINANCE_HANDOFF",
            permissionName = "Prepare Accepted Supplier Invoices for Finance Processing",
            moduleCode = MODULE_PROCUREMENT,
            description = "Authorizes Finance Officers and Procurement Officers to hand off verified goods receipts and supplier invoices into Batch 9 finance controls."
        ),
        PermissionEntity(
            permissionCode = "COMPLIANCE_REGISTER_MANAGE",
            permissionName = "Manage Compliance Requirements & Independent Evidence Reviews",
            moduleCode = MODULE_COMPLIANCE_RISK_PERF,
            description = "Authorizes Compliance Officers, Department Managers, and Administrators to register requirements and conduct independent evidence reviews."
        ),
        PermissionEntity(
            permissionCode = "COMPLIANCE_EVIDENCE_UPLOAD",
            permissionName = "Upload Compliance & Performance Supporting Evidence",
            moduleCode = MODULE_COMPLIANCE_RISK_PERF,
            description = "Authorizes municipal staff to upload documentary evidence against assigned compliance requirements, corrective actions, and performance metrics."
        ),
        PermissionEntity(
            permissionCode = "RISK_REGISTER_MANAGE",
            permissionName = "Manage Municipal Risk Register, Scoring & Mitigations",
            moduleCode = MODULE_COMPLIANCE_RISK_PERF,
            description = "Authorizes Compliance Officers, Department Managers, and Administrators to configure risk scoring, log risks, mitigations, and risk reviews."
        ),
        PermissionEntity(
            permissionCode = "CORRECTIVE_ACTION_GOVERNANCE",
            permissionName = "Assign, Track & Independently Verify Corrective Actions",
            moduleCode = MODULE_COMPLIANCE_RISK_PERF,
            description = "Authorizes authorised governance roles to create corrective actions and verify closure evidence with full history."
        ),
        PermissionEntity(
            permissionCode = "PERFORMANCE_KPI_MANAGE",
            permissionName = "Manage Departmental KPIs, Targets & Performance Results",
            moduleCode = MODULE_COMPLIANCE_RISK_PERF,
            description = "Authorizes Compliance Officers, Department Managers, Administrators, and contributors to monitor municipal KPIs and classify actual, estimated, and demonstration results."
        ),
        PermissionEntity(
            permissionCode = "WORKFORCE_SCHEDULE_MANAGE",
            permissionName = "Manage Work Shifts, Crew Allocations & Approved Absences",
            moduleCode = MODULE_WORKFORCE_FIELD,
            description = "Authorizes Department Managers, Supervisors, Administrators, and HR Officers to schedule shifts, prevent overlaps, and approve workforce absences."
        ),
        PermissionEntity(
            permissionCode = "WORKFORCE_ATTENDANCE_RECORD",
            permissionName = "Record Local Prototype Shift Attendance & Absences",
            moduleCode = MODULE_WORKFORCE_FIELD,
            description = "Authorizes employees to clock in/out locally and Supervisors or Managers to log attendance, lateness, or absence reasons."
        ),
        PermissionEntity(
            permissionCode = "FIELD_TASK_DISPATCH",
            permissionName = "Create, Assign & Reassign Municipal Field Tasks",
            moduleCode = MODULE_WORKFORCE_FIELD,
            description = "Authorizes Supervisors, Department Managers, Project Managers, and Administrators to create field tasks and reassign eligible workloads."
        ),
        PermissionEntity(
            permissionCode = "FIELD_WORK_EXECUTE",
            permissionName = "Acknowledge, Execute & Submit Field Task Completion",
            moduleCode = MODULE_WORKFORCE_FIELD,
            description = "Authorizes assigned technicians and field crew members to acknowledge tasks, record progress, log materials, upload evidence, and submit completions."
        ),
        PermissionEntity(
            permissionCode = "FIELD_WORK_SUPERVISE",
            permissionName = "Supervise Field Schedules, Review Notes & Approve Completions",
            moduleCode = MODULE_WORKFORCE_FIELD,
            description = "Authorizes independent Supervisors and Managers to inspect field evidence, add supervisory review notes, and approve or return completion reports."
        ),
        PermissionEntity(
            permissionCode = SystemAdminPermissionCodes.SYS_ADMIN_USERS_MANAGE,
            permissionName = "Manage User Accounts & Reset Workflows",
            moduleCode = MODULE_SYSTEM_ADMIN,
            description = "Authorizes System Administrators to suspend, lock, deactivate, or reactivate accounts and initiate local password reset workflows."
        ),
        PermissionEntity(
            permissionCode = SystemAdminPermissionCodes.SYS_ADMIN_ROLES_MANAGE,
            permissionName = "Assign & Revoke Authorised User Roles",
            moduleCode = MODULE_SYSTEM_ADMIN,
            description = "Authorizes System Administrators to manage municipal user role assignments and permission mappings with full history."
        ),
        PermissionEntity(
            permissionCode = SystemAdminPermissionCodes.SYS_ADMIN_CONFIG_MANAGE,
            permissionName = "Manage Municipal System Configuration",
            moduleCode = MODULE_SYSTEM_ADMIN,
            description = "Authorizes System Administrators to manage municipal settings, departments, reference numbering, allowed document types, and demo flags."
        ),
        PermissionEntity(
            permissionCode = SystemAdminPermissionCodes.SYS_ADMIN_AUDIT_VIEW,
            permissionName = "Inspect Immutable Audit Trail",
            moduleCode = MODULE_SYSTEM_ADMIN,
            description = "Authorizes System Administrators and Auditors to inspect immutable cross-module audit records."
        ),
        PermissionEntity(
            permissionCode = SystemAdminPermissionCodes.SYS_ADMIN_SECURITY_REVIEW,
            permissionName = "Review Security Events & Control Posture",
            moduleCode = MODULE_SYSTEM_ADMIN,
            description = "Authorizes System Administrators and Auditors to review security alerts, failed logins, and local security control verification."
        ),
        PermissionEntity(
            permissionCode = SystemAdminPermissionCodes.SYS_ADMIN_BACKUP_EXPORT,
            permissionName = "Export Sanitized Local Backup",
            moduleCode = MODULE_SYSTEM_ADMIN,
            description = "Authorizes System Administrators to export a local JSON backup excluding password hashes and active session tokens."
        )
    )

    private fun defaultMaintenanceCategories(
        createdAtEpochMillis: Long
    ): List<MaintenanceCategoryEntity> = listOf(
        MaintenanceCategoryEntity(
            categoryCode = "ROAD_MAINTENANCE",
            name = "Road Maintenance",
            description = "Report potholes, damaged road surfaces, kerb deterioration, or damaged traffic and street signs.",
            subTypesSummary = "Potholes · Damaged roads · Damaged road signs",
            iconKey = "ROAD",
            displayOrder = 1,
            isActive = true,
            createdAtEpochMillis = createdAtEpochMillis
        ),
        MaintenanceCategoryEntity(
            categoryCode = "WATER_SERVICES",
            name = "Water Services",
            description = "Report burst mains, water leaks, supply outages, low pressure, or damaged municipal water pipes.",
            subTypesSummary = "Water leaks · Water outages · Damaged water pipes",
            iconKey = "WATER",
            displayOrder = 2,
            isActive = true,
            createdAtEpochMillis = createdAtEpochMillis
        ),
        MaintenanceCategoryEntity(
            categoryCode = "ELECTRICITY",
            name = "Electricity",
            description = "Report non-working streetlights, neighborhood electrical faults, exposed wiring, or damaged distribution boxes.",
            subTypesSummary = "Streetlight problems · Electrical faults · Damaged electrical infrastructure",
            iconKey = "ELECTRICITY",
            displayOrder = 3,
            isActive = true,
            createdAtEpochMillis = createdAtEpochMillis
        ),
        MaintenanceCategoryEntity(
            categoryCode = "SEWERAGE",
            name = "Sewerage",
            description = "Report blocked stormwater or sewer drains, sewer leaks, and overflowing municipal manholes.",
            subTypesSummary = "Blocked drains · Sewer leaks · Overflowing manholes",
            iconKey = "SEWERAGE",
            displayOrder = 4,
            isActive = true,
            createdAtEpochMillis = createdAtEpochMillis
        ),
        MaintenanceCategoryEntity(
            categoryCode = "WASTE_MANAGEMENT",
            name = "Waste Management",
            description = "Report missed refuse collection schedules, illegal dumping sites, or damaged municipal refuse bins.",
            subTypesSummary = "Missed refuse collection · Illegal dumping · Damaged refuse bins",
            iconKey = "WASTE",
            displayOrder = 5,
            isActive = true,
            createdAtEpochMillis = createdAtEpochMillis
        ),
        MaintenanceCategoryEntity(
            categoryCode = "PUBLIC_FACILITIES",
            name = "Public Facilities",
            description = "Report damaged community halls, park structures, public toilets, or municipal building maintenance faults.",
            subTypesSummary = "Damaged community facilities · Broken public infrastructure · Municipal buildings",
            iconKey = "FACILITIES",
            displayOrder = 6,
            isActive = true,
            createdAtEpochMillis = createdAtEpochMillis
        ),
        MaintenanceCategoryEntity(
            categoryCode = "OTHER_MUNICIPAL_SERVICES",
            name = "Other Municipal Services",
            description = "Report civic maintenance hazards, fallen municipal trees, fencing damage, or issues outside listed categories.",
            subTypesSummary = "Fallen trees · Civic parks · Unclassified municipal service faults",
            iconKey = "OTHER",
            displayOrder = 7,
            isActive = true,
            createdAtEpochMillis = createdAtEpochMillis
        )
    )

    private fun defaultDepartments(
        createdAtEpochMillis: Long
    ): List<DepartmentEntity> = listOf(
        DepartmentEntity(
            departmentCode = "ADMINISTRATION",
            name = "Administration",
            description = "Office of the Municipal Manager, executive secretariat, governance, and corporate records.",
            isActive = true,
            officeLocation = "Civic Centre · Block A, Floor 3",
            contactEmail = "admin@msmp.local",
            isDemonstrationData = true,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "HR",
            name = "HR",
            description = "Human Resources, talent acquisition, workforce planning, employee relations, and skills development.",
            isActive = true,
            officeLocation = "Civic Centre · Block B, Floor 2",
            contactEmail = "hr@msmp.local",
            isDemonstrationData = true,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "FINANCE",
            name = "Finance",
            description = "Municipal revenue, billing, treasury, expenditure control, and financial reporting.",
            isActive = true,
            officeLocation = "Civic Centre · Block A, Floor 1",
            contactEmail = "finance@msmp.local",
            isDemonstrationData = true,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "ROADS_TRANSPORT",
            name = "Roads and Transport",
            description = "Road surfacing, pothole repairs, kerbing, stormwater culverts, and traffic signage.",
            isActive = true,
            officeLocation = "Works Yard East · Depot 1",
            contactEmail = "roads@msmp.local",
            isDemonstrationData = true,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "WATER_SANITATION",
            name = "Water and Sanitation",
            description = "Potable water mains, leak repairs, pump stations, sewer lines, and municipal drains.",
            isActive = true,
            officeLocation = "Waterworks Depot · Sector 2",
            contactEmail = "water@msmp.local",
            isDemonstrationData = true,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "ELECTRICITY",
            name = "Electricity",
            description = "Public street lighting, low-voltage distribution faults, and municipal electrical infrastructure.",
            isActive = true,
            officeLocation = "Electrical Control Yard · Northgate",
            contactEmail = "electricity@msmp.local",
            isDemonstrationData = true,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "WASTE_MANAGEMENT",
            name = "Waste Management",
            description = "Refuse collection routes, illegal dumping clearance, and municipal bin maintenance.",
            isActive = true,
            officeLocation = "Environmental Services Depot · South",
            contactEmail = "waste@msmp.local",
            isDemonstrationData = true,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "COMMUNITY_SERVICES",
            name = "Community Services",
            description = "Community halls, libraries, social development programmes, parks, and public amenities.",
            isActive = true,
            officeLocation = "Civic Square · Community Hub",
            contactEmail = "community@msmp.local",
            isDemonstrationData = true,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "INFRASTRUCTURE",
            name = "Infrastructure",
            description = "Capital engineering works, municipal asset planning, and structural project delivery.",
            isActive = true,
            officeLocation = "Technical Directorate · Floor 2",
            contactEmail = "infrastructure@msmp.local",
            isDemonstrationData = true,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "PLANNING",
            name = "Planning",
            description = "Town planning, land-use zoning, building plan compliance, and spatial development.",
            isActive = true,
            officeLocation = "Civic Centre · Block C, Floor 2",
            contactEmail = "planning@msmp.local",
            isDemonstrationData = true,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "PROCUREMENT",
            name = "Procurement",
            description = "Supply chain management, municipal tenders, vendor vetting, and contract administration.",
            isActive = true,
            officeLocation = "Civic Centre · Block A, Floor 2",
            contactEmail = "procurement@msmp.local",
            isDemonstrationData = true,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "IT",
            name = "IT",
            description = "Enterprise ICT infrastructure, municipal service systems, cybersecurity, and user support.",
            isActive = true,
            officeLocation = "Civic Centre · Digital Hub, Floor 4",
            contactEmail = "it@msmp.local",
            isDemonstrationData = true,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "PUBLIC_FACILITIES",
            name = "Public Facilities",
            description = "Community halls, civic buildings, parks, and public recreational infrastructure.",
            isActive = true,
            officeLocation = "Civic Square · Facilities Office",
            contactEmail = "facilities@msmp.local",
            isDemonstrationData = true,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = createdAtEpochMillis
        )
    )

    private fun defaultCompletionChecklist(): List<MaintenanceCompletionChecklistEntity> = listOf(
        MaintenanceCompletionChecklistEntity(
            itemCode = "SAFETY_SITE_SECURED",
            title = "Worksite safety perimeter secured & cleared",
            description = "Confirm all warning cones, barriers, and temporary hazards have been safely handled.",
            isMandatory = true,
            displayOrder = 1,
            isActive = true
        ),
        MaintenanceCompletionChecklistEntity(
            itemCode = "ROOT_CAUSE_RESOLVED",
            title = "Primary maintenance defect repaired",
            description = "Verify the reported municipal fault has been fixed according to technical standards.",
            isMandatory = true,
            displayOrder = 2,
            isActive = true
        ),
        MaintenanceCompletionChecklistEntity(
            itemCode = "POST_REPAIR_TEST",
            title = "Post-repair operational test completed",
            description = "Confirm pressure, voltage, drainage flow, or structural stability was tested on site.",
            isMandatory = true,
            displayOrder = 3,
            isActive = true
        ),
        MaintenanceCompletionChecklistEntity(
            itemCode = "MATERIALS_AND_NOTES_LOGGED",
            title = "Work notes & materials used recorded",
            description = "Ensure technical observations and any consumed materials are documented on the job.",
            isMandatory = true,
            displayOrder = 4,
            isActive = true
        ),
        MaintenanceCompletionChecklistEntity(
            itemCode = "AFTER_EVIDENCE_ATTACHED",
            title = "After-work photographic evidence captured",
            description = "Attach clear after-work photographs demonstrating completed repairs for supervisor verification.",
            isMandatory = true,
            displayOrder = 5,
            isActive = true
        )
    )

    private suspend fun seedFacilityBookingFoundationIfNeeded(now: Long) {
        val categoryDao = database.facilityCategoryDao()
        val facilityDao = database.facilityDao()
        val closureDao = database.facilityClosureDao()

        if (categoryDao.countCategories() == 0) {
            categoryDao.insertCategories(defaultFacilityCategories(now))
        }

        if (facilityDao.countFacilities() > 0) {
            return
        }

        val categoriesByCode = categoryDao.getAllCategories().associateBy { it.categoryCode }
        val hallCatId = categoriesByCode["COMMUNITY_HALLS"]?.categoryId ?: return
        val sportCatId = categoriesByCode["SPORTS_FACILITIES"]?.categoryId ?: hallCatId
        val recCatId = categoriesByCode["RECREATIONAL_FACILITIES"]?.categoryId ?: hallCatId
        val centreCatId = categoriesByCode["COMMUNITY_CENTRES"]?.categoryId ?: hallCatId
        val eventCatId = categoriesByCode["EVENT_VENUES"]?.categoryId ?: hallCatId
        val meetingCatId = categoriesByCode["MUNICIPAL_MEETING_VENUES"]?.categoryId ?: hallCatId

        val todayEpochDay = LocalDate.now().toEpochDay()

        data class SeedFacilitySpec(
            val code: String,
            val categoryId: Long,
            val name: String,
            val description: String,
            val address: String,
            val suburb: String,
            val ward: String,
            val capacity: Int,
            val features: String,
            val availabilityStatus: String,
            val openMinutes: Int,
            val closeMinutes: Int,
            val sundayClosed: Boolean,
            val hourlyCents: Long,
            val fullDayCents: Long,
            val depositCents: Long,
            val placeholderKey: String
        )

        val specs = listOf(
            SeedFacilitySpec(
                code = "FAC-HALL-001",
                categoryId = hallCatId,
                name = "Civic Square Community Hall (Demo)",
                description = "Multi-purpose municipal hall suitable for ward meetings, graduations, cultural gatherings, and civic banquets.",
                address = "14 Civic Square Boulevard, Central District",
                suburb = "Central District",
                ward = "Ward 4",
                capacity = 250,
                features = "Stage & PA System, Commercial Prep Kitchen, 250 Chairs, 30 Banquet Tables, Wheelchair Ramp, Backup Generator",
                availabilityStatus = "AVAILABLE",
                openMinutes = 8 * 60,
                closeMinutes = 22 * 60,
                sundayClosed = false,
                hourlyCents = 45000L,
                fullDayCents = 320000L,
                depositCents = 150000L,
                placeholderKey = "HALL"
            ),
            SeedFacilitySpec(
                code = "FAC-SPORT-001",
                categoryId = sportCatId,
                name = "Riverside Municipal Sports Complex (Demo)",
                description = "Floodlit turf pitch, netball courts, and changing pavilion for leagues, school tournaments, and community athletics.",
                address = "88 Riverbend Road, Riverside",
                suburb = "Riverside",
                ward = "Ward 7",
                capacity = 500,
                features = "Floodlit Main Pitch, 2 Netball Courts, Changing Rooms, First-Aid Bay, Spectator Bleachers, Scoreboard",
                availabilityStatus = "AVAILABLE",
                openMinutes = 6 * 60,
                closeMinutes = 21 * 60,
                sundayClosed = false,
                hourlyCents = 60000L,
                fullDayCents = 420000L,
                depositCents = 200000L,
                placeholderKey = "SPORTS"
            ),
            SeedFacilitySpec(
                code = "FAC-REC-001",
                categoryId = recCatId,
                name = "Greenbelt Botanical Pavilion (Demo)",
                description = "Open-air timber pavilion and manicured park lawn ideal for family days, wellness workshops, and outdoor exhibitions.",
                address = "5 Parkside Drive, North Park",
                suburb = "North Park",
                ward = "Ward 2",
                capacity = 180,
                features = "Covered Timber Pavilion, Public Ablutions, Picnic Lawn, Water Points, Security Perimeter",
                availabilityStatus = "AVAILABLE",
                openMinutes = 7 * 60,
                closeMinutes = 19 * 60,
                sundayClosed = false,
                hourlyCents = 30000L,
                fullDayCents = 210000L,
                depositCents = 100000L,
                placeholderKey = "RECREATION"
            ),
            SeedFacilitySpec(
                code = "FAC-CENTRE-001",
                categoryId = centreCatId,
                name = "Ubuntu Multi-Purpose Community Centre (Demo)",
                description = "Neighborhood resource centre featuring training rooms, youth activity hall, and digital literacy breakout space.",
                address = "210 Freedom Avenue, Meadowlands",
                suburb = "Meadowlands",
                ward = "Ward 9",
                capacity = 120,
                features = "Training Projector, Wi-Fi Access Point, 2 Breakout Rooms, Kitchenette, Accessible Restrooms",
                availabilityStatus = "AVAILABLE",
                openMinutes = 8 * 60,
                closeMinutes = 20 * 60,
                sundayClosed = true,
                hourlyCents = 25000L,
                fullDayCents = 175000L,
                depositCents = 80000L,
                placeholderKey = "CENTRE"
            ),
            SeedFacilitySpec(
                code = "FAC-EVENT-001",
                categoryId = eventCatId,
                name = "Town Hall Amphitheatre & Event Plaza (Demo)",
                description = "Flagship civic amphitheatre for municipal festivals, concerts, public showcases, and large cultural ceremonies.",
                address = "1 Town Hall Plaza, Civic Precinct",
                suburb = "Civic Precinct",
                ward = "Ward 1",
                capacity = 400,
                features = "Covered Amphitheatre Stage, 3-Phase Event Power, Green Room, Ticket Kiosk, Marshalling Area",
                availabilityStatus = "LIMITED",
                openMinutes = 8 * 60,
                closeMinutes = 22 * 60,
                sundayClosed = false,
                hourlyCents = 85000L,
                fullDayCents = 580000L,
                depositCents = 300000L,
                placeholderKey = "EVENT"
            ),
            SeedFacilitySpec(
                code = "FAC-MEET-001",
                categoryId = meetingCatId,
                name = "Council Chamber Annex & Seminar Suite (Demo)",
                description = "Formal municipal boardroom and seminar suite for NGO workshops, stakeholder forums, and civic committee sessions.",
                address = "3 Civic Precinct Way, Civic Precinct",
                suburb = "Civic Precinct",
                ward = "Ward 1",
                capacity = 60,
                features = "4K Conference Display, Hybrid Audio Bar, Lectern & Microphones, Tea/Coffee Station, Air Conditioning",
                availabilityStatus = "AVAILABLE",
                openMinutes = 8 * 60,
                closeMinutes = 17 * 60,
                sundayClosed = true,
                hourlyCents = 35000L,
                fullDayCents = 240000L,
                depositCents = 75000L,
                placeholderKey = "MEETING"
            )
        )

        specs.forEach { spec ->
            val facilityId = facilityDao.insertFacilityIgnore(
                FacilityEntity(
                    facilityCode = spec.code,
                    categoryId = spec.categoryId,
                    name = spec.name,
                    description = spec.description,
                    physicalAddress = spec.address,
                    suburbOrArea = spec.suburb,
                    municipalWard = spec.ward,
                    capacity = spec.capacity,
                    featuresSummary = spec.features,
                    availabilityStatus = spec.availabilityStatus,
                    isActive = true,
                    isDemonstrationData = true,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            if (facilityId <= 0L) return@forEach

            facilityDao.insertImages(
                listOf(
                    FacilityImageEntity(
                        facilityId = facilityId,
                        imageTitle = "Main Exterior & Entrance (Demo)",
                        imageCaption = "Demonstration venue overview showing accessible civic entrance.",
                        placeholderKey = spec.placeholderKey,
                        displayOrder = 1,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    ),
                    FacilityImageEntity(
                        facilityId = facilityId,
                        imageTitle = "Interior Floor & Layout (Demo)",
                        imageCaption = "Demonstration layout showing seating capacity up to ${spec.capacity} guests.",
                        placeholderKey = "${spec.placeholderKey}_INTERIOR",
                        displayOrder = 2,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    )
                )
            )

            val hoursList = (1..7).map { day ->
                val isClosedDay = spec.sundayClosed && day == 7
                FacilityOperatingHoursEntity(
                    facilityId = facilityId,
                    dayOfWeek = day,
                    isClosed = isClosedDay,
                    openTimeMinutes = spec.openMinutes,
                    closeTimeMinutes = spec.closeMinutes,
                    updatedAtEpochMillis = now
                )
            }
            facilityDao.upsertOperatingHours(hoursList)

            facilityDao.insertRates(
                listOf(
                    FacilityRateEntity(
                        facilityId = facilityId,
                        rateName = "Standard Hourly Tariff (Demo)",
                        rateType = "HOURLY",
                        amountCents = spec.hourlyCents,
                        currencyCode = "ZAR",
                        notes = "Demonstration municipal tariff per booked hour.",
                        isActive = true,
                        isDemonstrationData = true,
                        updatedAtEpochMillis = now
                    ),
                    FacilityRateEntity(
                        facilityId = facilityId,
                        rateName = "Full-Day Community Rate (Demo)",
                        rateType = "FULL_DAY",
                        amountCents = spec.fullDayCents,
                        currencyCode = "ZAR",
                        notes = "Capped full-day rate for bookings of 8+ hours (demo data).",
                        isActive = true,
                        isDemonstrationData = true,
                        updatedAtEpochMillis = now
                    ),
                    FacilityRateEntity(
                        facilityId = facilityId,
                        rateName = "Refundable Security Deposit (Demo)",
                        rateType = "DEPOSIT",
                        amountCents = spec.depositCents,
                        currencyCode = "ZAR",
                        notes = "Subject to post-event inspection and Batch 9 Finance refund workflow.",
                        isActive = true,
                        isDemonstrationData = true,
                        updatedAtEpochMillis = now
                    )
                )
            )

            facilityDao.insertRequirements(
                listOf(
                    BookingRequirementEntity(
                        facilityId = facilityId,
                        requirementCode = "ID_AND_CONTACT",
                        title = "Applicant Identity & Responsible Person",
                        description = "A responsible adult applicant (18+) must be present on site for the full booking period.",
                        isMandatory = true,
                        requiresDocumentUpload = true,
                        displayOrder = 1,
                        isActive = true,
                        updatedAtEpochMillis = now
                    ),
                    BookingRequirementEntity(
                        facilityId = facilityId,
                        requirementCode = "NOISE_AND_CURFEW",
                        title = "Municipal Noise By-Law & Curfew Compliance",
                        description = "Amplified sound must remain within municipal decibel limits and cease 30 minutes before closing.",
                        isMandatory = true,
                        requiresDocumentUpload = false,
                        displayOrder = 2,
                        isActive = true,
                        updatedAtEpochMillis = now
                    ),
                    BookingRequirementEntity(
                        facilityId = facilityId,
                        requirementCode = "CLEANUP_INDEMNITY",
                        title = "Post-Event Clean-Up & Venue Handover",
                        description = "Venue must be vacated in clean condition; municipal fixtures and equipment may not be altered.",
                        isMandatory = true,
                        requiresDocumentUpload = false,
                        displayOrder = 3,
                        isActive = true,
                        updatedAtEpochMillis = now
                    )
                )
            )

            if (spec.code == "FAC-EVENT-001") {
                closureDao.insertClosures(
                    listOf(
                        FacilityClosureEntity(
                            facilityId = facilityId,
                            closureType = "MAINTENANCE",
                            title = "Stage Lighting & Audio Rigging Inspection (Demo)",
                            reason = "Scheduled municipal electrical safety maintenance on main amphitheatre truss.",
                            startDateEpochDay = todayEpochDay + 3L,
                            endDateEpochDay = todayEpochDay + 4L,
                            isActive = true,
                            createdAtEpochMillis = now
                        )
                    )
                )
            } else if (spec.code == "FAC-HALL-001") {
                closureDao.insertClosures(
                    listOf(
                        FacilityClosureEntity(
                            facilityId = facilityId,
                            closureType = "OFFICIAL_CLOSURE",
                            title = "Municipal Council Civic Briefing (Demo)",
                            reason = "Reserved for official municipal public budget assembly.",
                            startDateEpochDay = todayEpochDay + 5L,
                            endDateEpochDay = todayEpochDay + 5L,
                            isActive = true,
                            createdAtEpochMillis = now
                        )
                    )
                )
            }
        }
    }

    private fun defaultFacilityCategories(now: Long): List<FacilityCategoryEntity> = listOf(
        FacilityCategoryEntity(
            categoryCode = "COMMUNITY_HALLS",
            name = "Community Halls",
            description = "Civic and neighborhood halls for public assemblies, celebrations, and cultural events.",
            iconKey = "HALL",
            displayOrder = 1,
            isActive = true,
            isDemonstrationData = true,
            createdAtEpochMillis = now
        ),
        FacilityCategoryEntity(
            categoryCode = "SPORTS_FACILITIES",
            name = "Sports Facilities",
            description = "Municipal pitches, courts, athletics tracks, and sporting pavilions.",
            iconKey = "SPORTS",
            displayOrder = 2,
            isActive = true,
            isDemonstrationData = true,
            createdAtEpochMillis = now
        ),
        FacilityCategoryEntity(
            categoryCode = "RECREATIONAL_FACILITIES",
            name = "Recreational Facilities",
            description = "Parks, botanical pavilions, picnic grounds, and outdoor community spaces.",
            iconKey = "RECREATION",
            displayOrder = 3,
            isActive = true,
            isDemonstrationData = true,
            createdAtEpochMillis = now
        ),
        FacilityCategoryEntity(
            categoryCode = "COMMUNITY_CENTRES",
            name = "Community Centres",
            description = "Multi-purpose neighborhood hubs with training rooms and youth activity spaces.",
            iconKey = "CENTRE",
            displayOrder = 4,
            isActive = true,
            isDemonstrationData = true,
            createdAtEpochMillis = now
        ),
        FacilityCategoryEntity(
            categoryCode = "EVENT_VENUES",
            name = "Event Venues",
            description = "Amphitheatres, civic plazas, and large-scale municipal performance spaces.",
            iconKey = "EVENT",
            displayOrder = 5,
            isActive = true,
            isDemonstrationData = true,
            createdAtEpochMillis = now
        ),
        FacilityCategoryEntity(
            categoryCode = "MUNICIPAL_MEETING_VENUES",
            name = "Municipal Meeting Venues",
            description = "Council seminar suites, boardrooms, and formal civic consultation venues.",
            iconKey = "MEETING",
            displayOrder = 6,
            isActive = true,
            isDemonstrationData = true,
            createdAtEpochMillis = now
        )
    )

    private suspend fun seedHrRecruitmentFoundationIfNeeded(now: Long) {
        val vacancyDao = database.jobVacancyDao()
        if (vacancyDao.countVacancies() > 0) return

        val departmentsByCode = database.departmentDao().getActiveDepartments()
            .associateBy { it.departmentCode }
        val waterDept = departmentsByCode["WATER_SANITATION"] ?: return
        val roadsDept = departmentsByCode["ROADS_TRANSPORT"] ?: waterDept
        val electricityDept = departmentsByCode["ELECTRICITY"] ?: waterDept
        val facilitiesDept = departmentsByCode["PUBLIC_FACILITIES"] ?: waterDept
        val wasteDept = departmentsByCode["WASTE_MANAGEMENT"] ?: waterDept

        val todayEpochDay = LocalDate.now().toEpochDay()

        val demoVacancies = listOf(
            JobVacancyEntity(
                vacancyReference = "VAC-2026-00001",
                title = "Civil Engineering Technician — Water Mains (Demo)",
                departmentId = waterDept.departmentId,
                departmentNameSnapshot = waterDept.name,
                description = "Coordinate preventative water reticulation inspections, pressure management tests, and municipal trunk-main repair supervision across urban wards (demonstration vacancy).",
                responsibilities = "Inspect burst main repair work; prepare field technical sketches; coordinate with depot supervisors on valve shutdowns; verify contractor compliance.",
                requiredQualifications = "National Diploma in Civil Engineering (NQF Level 6) and valid Code B driver's licence.",
                experienceRequirements = "Minimum 3 years post-qualification municipal water reticulation experience.",
                employmentType = "FULL_TIME",
                salaryMinCents = 34000000L,
                salaryMaxCents = 42000000L,
                isSalaryDisclosed = true,
                openingDateEpochDay = todayEpochDay - 5L,
                closingDateEpochDay = todayEpochDay + 25L,
                requiredDocumentsSummary = "Updated CV, Motivation Letter, Certified Qualification Certificate, Copy of ID",
                vacancyStatus = "PUBLISHED",
                isDemonstrationData = true,
                createdByUserId = null,
                publishedAtEpochMillis = now,
                closedAtEpochMillis = null,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            ),
            JobVacancyEntity(
                vacancyReference = "VAC-2026-00002",
                title = "Qualified Municipal Electrician — Streetlighting (Demo)",
                departmentId = electricityDept.departmentId,
                departmentNameSnapshot = electricityDept.name,
                description = "Maintain public streetlighting corridors, low-voltage feeder pillars, and municipal building electrical panels in accordance with SANS wiring standards (demonstration vacancy).",
                responsibilities = "Diagnose streetlight feeder faults; perform safe isolation and lock-out procedures; replace damaged luminaires and relays; complete job card safety checklists.",
                requiredQualifications = "Red Seal Trade Test Certificate (Electrician) and Wireman's Licence.",
                experienceRequirements = "At least 2 years experience on municipal LV reticulation or public lighting networks.",
                employmentType = "FULL_TIME",
                salaryMinCents = 29000000L,
                salaryMaxCents = 36000000L,
                isSalaryDisclosed = true,
                openingDateEpochDay = todayEpochDay - 3L,
                closingDateEpochDay = todayEpochDay + 18L,
                requiredDocumentsSummary = "Updated CV, Trade Test Certificate, Copy of ID, Motivation Letter",
                vacancyStatus = "PUBLISHED",
                isDemonstrationData = true,
                createdByUserId = null,
                publishedAtEpochMillis = now,
                closedAtEpochMillis = null,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            ),
            JobVacancyEntity(
                vacancyReference = "VAC-2026-00003",
                title = "Road Maintenance Foreman — Surfacing & Culverts (Demo)",
                departmentId = roadsDept.departmentId,
                departmentNameSnapshot = roadsDept.name,
                description = "Lead municipal road patching crews, stormwater culvert clearing teams, and traffic signage maintenance squads (demonstration vacancy).",
                responsibilities = "Supervise daily asphalt patching crews; enforce roadside safety cones and signage; log material quantities; sign off completed ward road repairs.",
                requiredQualifications = "NQF Level 4 / Matric plus Roadworks Construction Supervision certificate.",
                experienceRequirements = "4 years road surfacing or civil maintenance team leadership.",
                employmentType = "CONTRACT",
                salaryMinCents = 26000000L,
                salaryMaxCents = 31000000L,
                isSalaryDisclosed = false,
                openingDateEpochDay = todayEpochDay - 2L,
                closingDateEpochDay = todayEpochDay + 14L,
                requiredDocumentsSummary = "Updated CV, Motivation Letter, Competency Certificates",
                vacancyStatus = "PUBLISHED",
                isDemonstrationData = true,
                createdByUserId = null,
                publishedAtEpochMillis = now,
                closedAtEpochMillis = null,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            ),
            JobVacancyEntity(
                vacancyReference = "VAC-2026-00004",
                title = "Community Facilities Operations Intern (Demo)",
                departmentId = facilitiesDept.departmentId,
                departmentNameSnapshot = facilitiesDept.name,
                description = "12-month municipal workplace experiential internship supporting hall scheduling readiness, venue handover inspections, and citizen booking enquiries (demonstration vacancy).",
                responsibilities = "Assist venue coordinators with pre-event facility checks; update cleanliness checklists; support citizen enquiries during civic events.",
                requiredQualifications = "National Diploma or Bachelor's Degree in Public Administration, Hospitality, or Facilities Management.",
                experienceRequirements = "0–1 years experience; recent graduates encouraged to apply.",
                employmentType = "INTERNSHIP",
                salaryMinCents = 10500000L,
                salaryMaxCents = 12000000L,
                isSalaryDisclosed = true,
                openingDateEpochDay = todayEpochDay - 1L,
                closingDateEpochDay = todayEpochDay + 30L,
                requiredDocumentsSummary = "Updated CV, Academic Transcript / Qualification, Motivation Letter, Copy of ID",
                vacancyStatus = "PUBLISHED",
                isDemonstrationData = true,
                createdByUserId = null,
                publishedAtEpochMillis = now,
                closedAtEpochMillis = null,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            ),
            JobVacancyEntity(
                vacancyReference = "VAC-2026-00005",
                title = "Waste Fleet Route Coordinator (Demo)",
                departmentId = wasteDept.departmentId,
                departmentNameSnapshot = wasteDept.name,
                description = "Draft municipal waste route optimization and refuse collection depot scheduling position awaiting HR publication sign-off (demonstration vacancy).",
                responsibilities = "Plan weekly kerbside refuse zones; track missed-collection escalations; liaise with depot dispatchers.",
                requiredQualifications = "Diploma in Logistics, Supply Chain, or Environmental Management.",
                experienceRequirements = "Minimum 2 years fleet or waste route coordination.",
                employmentType = "FULL_TIME",
                salaryMinCents = 25000000L,
                salaryMaxCents = 29500000L,
                isSalaryDisclosed = false,
                openingDateEpochDay = todayEpochDay + 2L,
                closingDateEpochDay = todayEpochDay + 35L,
                requiredDocumentsSummary = "Updated CV, Motivation Letter, Qualification Certificate",
                vacancyStatus = "DRAFT",
                isDemonstrationData = true,
                createdByUserId = null,
                publishedAtEpochMillis = null,
                closedAtEpochMillis = null,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            )
        )

        vacancyDao.insertVacanciesIgnore(demoVacancies)
    }

    private suspend fun seedEmployeeAndDepartmentFoundationIfNeeded(now: Long) {
        val jobTitleDao = database.jobTitleDao()
        val departmentDao = database.departmentDao()
        val employeeDao = database.employeeProfileDao()
        val orgRecordsDao = database.employeeOrgRecordsDao()
        val skillDao = database.employeeSkillDao()

        val departmentsByCode = departmentDao.getAllDepartments().associateBy { it.departmentCode }
        val adminDept = departmentsByCode["ADMINISTRATION"]
        val hrDept = departmentsByCode["HR"]
        val financeDept = departmentsByCode["FINANCE"]
        val roadsDept = departmentsByCode["ROADS_TRANSPORT"]
        val waterDept = departmentsByCode["WATER_SANITATION"]
        val electricityDept = departmentsByCode["ELECTRICITY"]
        val wasteDept = departmentsByCode["WASTE_MANAGEMENT"]
        val communityDept = departmentsByCode["COMMUNITY_SERVICES"]
        val infraDept = departmentsByCode["INFRASTRUCTURE"]
        val planningDept = departmentsByCode["PLANNING"]
        val procurementDept = departmentsByCode["PROCUREMENT"]
        val itDept = departmentsByCode["IT"]

        if (jobTitleDao.countJobTitles() == 0) {
            jobTitleDao.insertJobTitles(
                listOf(
                    JobTitleEntity(
                        titleCode = "MUNICIPAL_MANAGER",
                        titleName = "Municipal Manager",
                        departmentId = adminDept?.departmentId,
                        gradeLevel = "E1",
                        defaultRoleCode = UserRoleType.ADMINISTRATOR.roleCode,
                        description = "Accounting officer overseeing all municipal directorates (demo).",
                        isManagementRole = true,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    ),
                    JobTitleEntity(
                        titleCode = "DEPT_MANAGER",
                        titleName = "Department Manager",
                        departmentId = infraDept?.departmentId,
                        gradeLevel = "D2",
                        defaultRoleCode = UserRoleType.DEPARTMENT_MANAGER.roleCode,
                        description = "Head of a municipal service department (demo).",
                        isManagementRole = true,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    ),
                    JobTitleEntity(
                        titleCode = "HR_DIRECTOR",
                        titleName = "HR Director",
                        departmentId = hrDept?.departmentId,
                        gradeLevel = "D2",
                        defaultRoleCode = UserRoleType.HR_OFFICER.roleCode,
                        description = "Leads municipal human resources, recruitment, and workforce governance (demo).",
                        isManagementRole = true,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    ),
                    JobTitleEntity(
                        titleCode = "HR_OFFICER",
                        titleName = "Senior HR Officer",
                        departmentId = hrDept?.departmentId,
                        gradeLevel = "C4",
                        defaultRoleCode = UserRoleType.HR_OFFICER.roleCode,
                        description = "Manages employee records, onboarding, and recruitment workflows (demo).",
                        isManagementRole = false,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    ),
                    JobTitleEntity(
                        titleCode = "MAINTENANCE_SUPERVISOR",
                        titleName = "Field Operations Supervisor",
                        departmentId = waterDept?.departmentId,
                        gradeLevel = "C5",
                        defaultRoleCode = UserRoleType.SUPERVISOR.roleCode,
                        description = "Supervises field technicians and verifies completed maintenance work orders (demo).",
                        isManagementRole = true,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    ),
                    JobTitleEntity(
                        titleCode = "WATER_TECH",
                        titleName = "Water & Sanitation Technician",
                        departmentId = waterDept?.departmentId,
                        gradeLevel = "C2",
                        defaultRoleCode = UserRoleType.TECHNICIAN.roleCode,
                        description = "Performs water main, valve, and municipal sewer repairs (demo).",
                        isManagementRole = false,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    ),
                    JobTitleEntity(
                        titleCode = "ELECTRICIAN",
                        titleName = "Qualified Municipal Electrician",
                        departmentId = electricityDept?.departmentId,
                        gradeLevel = "C3",
                        defaultRoleCode = UserRoleType.TECHNICIAN.roleCode,
                        description = "Maintains public streetlighting and LV electrical reticulation (demo).",
                        isManagementRole = false,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    ),
                    JobTitleEntity(
                        titleCode = "ROADS_FOREMAN",
                        titleName = "Roads Maintenance Foreman",
                        departmentId = roadsDept?.departmentId,
                        gradeLevel = "C4",
                        defaultRoleCode = UserRoleType.SUPERVISOR.roleCode,
                        description = "Leads road surfacing, pothole repair, and culvert crews (demo).",
                        isManagementRole = true,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    ),
                    JobTitleEntity(
                        titleCode = "ICT_LEAD",
                        titleName = "ICT Systems Lead",
                        departmentId = itDept?.departmentId,
                        gradeLevel = "D1",
                        defaultRoleCode = UserRoleType.SYSTEM_ADMINISTRATOR.roleCode,
                        description = "Oversees municipal systems, security controls, and platform operations (demo).",
                        isManagementRole = true,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    ),
                    JobTitleEntity(
                        titleCode = "FINANCE_MANAGER",
                        titleName = "Finance & Revenue Manager",
                        departmentId = financeDept?.departmentId,
                        gradeLevel = "D2",
                        defaultRoleCode = UserRoleType.FINANCE_OFFICER.roleCode,
                        description = "Directs municipal billing, collections, and financial compliance (demo).",
                        isManagementRole = true,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    ),
                    JobTitleEntity(
                        titleCode = "COMMUNITY_COORDINATOR",
                        titleName = "Community Services Coordinator",
                        departmentId = communityDept?.departmentId,
                        gradeLevel = "C3",
                        defaultRoleCode = UserRoleType.BOOKING_OFFICER.roleCode,
                        description = "Coordinates municipal halls, amenities, and community programmes (demo).",
                        isManagementRole = false,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    ),
                    JobTitleEntity(
                        titleCode = "TOWN_PLANNER",
                        titleName = "Municipal Town Planner",
                        departmentId = planningDept?.departmentId,
                        gradeLevel = "C5",
                        defaultRoleCode = UserRoleType.PROJECT_MANAGER.roleCode,
                        description = "Manages spatial planning, zoning reviews, and development applications (demo).",
                        isManagementRole = false,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    ),
                    JobTitleEntity(
                        titleCode = "PROCUREMENT_SPECIALIST",
                        titleName = "Procurement & Tenders Specialist",
                        departmentId = procurementDept?.departmentId,
                        gradeLevel = "C4",
                        defaultRoleCode = UserRoleType.PROCUREMENT_OFFICER.roleCode,
                        description = "Administers municipal tenders, vendor compliance, and requisitions (demo).",
                        isManagementRole = false,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    ),
                    JobTitleEntity(
                        titleCode = "WASTE_COORDINATOR",
                        titleName = "Waste Operations Coordinator",
                        departmentId = wasteDept?.departmentId,
                        gradeLevel = "C3",
                        defaultRoleCode = UserRoleType.SUPERVISOR.roleCode,
                        description = "Schedules refuse routes and illegal dumping clearance teams (demo).",
                        isManagementRole = false,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    )
                )
            )
        }

        // Seed clearly labeled demonstration organisation personnel (unlinked profiles without login secrets)
        if (employeeDao.getByEmployeeNumber("DEMO-EMP-001") != null) {
            return
        }

        val todayEpochDay = LocalDate.now().toEpochDay()
        val titlesByCode = jobTitleDao.getAllJobTitles().associateBy { it.titleCode }
        val categoriesByCode = database.maintenanceCategoryDao().getActiveCategories().associateBy { it.categoryCode }

        suspend fun insertDemoEmployee(
            empNo: String,
            firstName: String,
            lastName: String,
            email: String,
            phone: String,
            dept: DepartmentEntity?,
            titleCode: String,
            fallbackTitle: String,
            employmentType: String,
            startOffsetDays: Long,
            supervisorId: Long?,
            workLocation: String,
            isFieldAvailable: Boolean
        ): Long {
            val title = titlesByCode[titleCode]
            val profileId = employeeDao.insertProfile(
                EmployeeProfileEntity(
                    userId = null,
                    employeeNumber = empNo,
                    firstName = firstName,
                    lastName = lastName,
                    fullName = "$firstName $lastName (Demo)",
                    email = email,
                    phoneNumber = phone,
                    departmentId = dept?.departmentId,
                    jobTitleId = title?.jobTitleId,
                    jobTitle = title?.titleName ?: fallbackTitle,
                    employmentType = employmentType,
                    startDateEpochDay = todayEpochDay - startOffsetDays,
                    employmentStatus = "ACTIVE",
                    supervisorEmployeeId = supervisorId,
                    workLocation = workLocation,
                    isFieldAvailable = isFieldAvailable,
                    isDemonstrationData = true,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            if (profileId > 0L) {
                orgRecordsDao.insertEmploymentHistory(
                    EmployeeEmploymentHistoryEntity(
                        employeeProfileId = profileId,
                        eventType = "APPOINTED",
                        departmentId = dept?.departmentId,
                        departmentNameSnapshot = dept?.name ?: "Unassigned",
                        jobTitleSnapshot = title?.titleName ?: fallbackTitle,
                        employmentTypeSnapshot = employmentType,
                        employmentStatusSnapshot = "ACTIVE",
                        workLocationSnapshot = workLocation,
                        effectiveDateEpochDay = todayEpochDay - startOffsetDays,
                        recordedByUserId = null,
                        notes = "Seeded demonstration municipal appointment record.",
                        createdAtEpochMillis = now
                    )
                )
                if (supervisorId != null) {
                    orgRecordsDao.insertReportingRelationship(
                        ReportingRelationshipEntity(
                            employeeProfileId = profileId,
                            supervisorEmployeeProfileId = supervisorId,
                            departmentId = dept?.departmentId,
                            relationshipType = "DIRECT",
                            effectiveDateEpochDay = todayEpochDay - startOffsetDays,
                            isActive = true,
                            assignedByUserId = null,
                            notes = "Seeded demonstration reporting line.",
                            createdAtEpochMillis = now
                        )
                    )
                }
            }
            return profileId
        }

        val mmId = insertDemoEmployee(
            empNo = "DEMO-EMP-001",
            firstName = "Nomvula",
            lastName = "Khumalo",
            email = "n.khumalo.demo@msmp.local",
            phone = "011-555-0101",
            dept = adminDept,
            titleCode = "MUNICIPAL_MANAGER",
            fallbackTitle = "Municipal Manager",
            employmentType = "FULL_TIME",
            startOffsetDays = 1460L,
            supervisorId = null,
            workLocation = "Civic Centre · Executive Wing",
            isFieldAvailable = false
        )

        val hrDirectorId = insertDemoEmployee(
            empNo = "DEMO-EMP-002",
            firstName = "Sipho",
            lastName = "Dlamini",
            email = "s.dlamini.demo@msmp.local",
            phone = "011-555-0102",
            dept = hrDept,
            titleCode = "HR_DIRECTOR",
            fallbackTitle = "HR Director",
            employmentType = "FULL_TIME",
            startOffsetDays = 1095L,
            supervisorId = mmId.takeIf { it > 0L },
            workLocation = "Civic Centre · Block B, Floor 2",
            isFieldAvailable = false
        )

        val infraDirectorId = insertDemoEmployee(
            empNo = "DEMO-EMP-003",
            firstName = "Pieter",
            lastName = "Van der Merwe",
            email = "p.vandermerwe.demo@msmp.local",
            phone = "011-555-0103",
            dept = infraDept,
            titleCode = "DEPT_MANAGER",
            fallbackTitle = "Department Manager",
            employmentType = "FULL_TIME",
            startOffsetDays = 1200L,
            supervisorId = mmId.takeIf { it > 0L },
            workLocation = "Technical Directorate · Floor 2",
            isFieldAvailable = false
        )

        val waterSupId = insertDemoEmployee(
            empNo = "DEMO-EMP-004",
            firstName = "Thabo",
            lastName = "Mokoena",
            email = "t.mokoena.demo@msmp.local",
            phone = "011-555-0104",
            dept = waterDept,
            titleCode = "MAINTENANCE_SUPERVISOR",
            fallbackTitle = "Field Operations Supervisor",
            employmentType = "FULL_TIME",
            startOffsetDays = 820L,
            supervisorId = infraDirectorId.takeIf { it > 0L },
            workLocation = "Waterworks Depot · Sector 2",
            isFieldAvailable = true
        )

        val waterTechId = insertDemoEmployee(
            empNo = "DEMO-EMP-005",
            firstName = "Bongani",
            lastName = "Ndlovu",
            email = "b.ndlovu.demo@msmp.local",
            phone = "011-555-0105",
            dept = waterDept,
            titleCode = "WATER_TECH",
            fallbackTitle = "Water & Sanitation Technician",
            employmentType = "FULL_TIME",
            startOffsetDays = 430L,
            supervisorId = waterSupId.takeIf { it > 0L },
            workLocation = "Waterworks Depot · Mobile Crew A",
            isFieldAvailable = true
        )

        val elecMgrId = insertDemoEmployee(
            empNo = "DEMO-EMP-006",
            firstName = "Amina",
            lastName = "Patel",
            email = "a.patel.demo@msmp.local",
            phone = "011-555-0106",
            dept = electricityDept,
            titleCode = "ELECTRICIAN",
            fallbackTitle = "Qualified Municipal Electrician",
            employmentType = "FULL_TIME",
            startOffsetDays = 650L,
            supervisorId = infraDirectorId.takeIf { it > 0L },
            workLocation = "Electrical Control Yard · Northgate",
            isFieldAvailable = true
        )

        val roadsSupId = insertDemoEmployee(
            empNo = "DEMO-EMP-007",
            firstName = "Johan",
            lastName = "Botha",
            email = "j.botha.demo@msmp.local",
            phone = "011-555-0107",
            dept = roadsDept,
            titleCode = "ROADS_FOREMAN",
            fallbackTitle = "Roads Maintenance Foreman",
            employmentType = "FULL_TIME",
            startOffsetDays = 760L,
            supervisorId = infraDirectorId.takeIf { it > 0L },
            workLocation = "Works Yard East · Depot 1",
            isFieldAvailable = true
        )

        val itLeadId = insertDemoEmployee(
            empNo = "DEMO-EMP-008",
            firstName = "Lerato",
            lastName = "Mahlangu",
            email = "l.mahlangu.demo@msmp.local",
            phone = "011-555-0108",
            dept = itDept,
            titleCode = "ICT_LEAD",
            fallbackTitle = "ICT Systems Lead",
            employmentType = "FULL_TIME",
            startOffsetDays = 540L,
            supervisorId = mmId.takeIf { it > 0L },
            workLocation = "Civic Centre · Digital Hub, Floor 4",
            isFieldAvailable = false
        )

        // Assign department heads and parent structure cleanly if not yet configured
        adminDept?.let { if (it.headEmployeeProfileId == null && mmId > 0L) departmentDao.updateDepartmentHead(it.departmentId, mmId, now) }
        hrDept?.let { if (it.headEmployeeProfileId == null && hrDirectorId > 0L) departmentDao.updateDepartmentHead(it.departmentId, hrDirectorId, now) }
        infraDept?.let { if (it.headEmployeeProfileId == null && infraDirectorId > 0L) departmentDao.updateDepartmentHead(it.departmentId, infraDirectorId, now) }
        waterDept?.let { if (it.headEmployeeProfileId == null && waterSupId > 0L) departmentDao.updateDepartmentHead(it.departmentId, waterSupId, now) }
        electricityDept?.let { if (it.headEmployeeProfileId == null && elecMgrId > 0L) departmentDao.updateDepartmentHead(it.departmentId, elecMgrId, now) }
        roadsDept?.let { if (it.headEmployeeProfileId == null && roadsSupId > 0L) departmentDao.updateDepartmentHead(it.departmentId, roadsSupId, now) }
        itDept?.let { if (it.headEmployeeProfileId == null && itLeadId > 0L) departmentDao.updateDepartmentHead(it.departmentId, itLeadId, now) }

        // Seed representative skills (mapped to Batch 5 Maintenance Categories where relevant), qualifications & certifications
        val waterCat = categoriesByCode["WATER_SERVICES"]
        val sewerCat = categoriesByCode["SEWERAGE"]
        val elecCat = categoriesByCode["ELECTRICITY"]
        val roadCat = categoriesByCode["ROAD_MAINTENANCE"]

        if (waterTechId > 0L) {
            val techSkills = buildList {
                waterCat?.let {
                    add(EmployeeSkillEntity(employeeProfileId = waterTechId, skillCode = it.categoryCode, skillName = it.name, categoryId = it.categoryId, proficiencyLevel = "SENIOR", verifiedAtEpochMillis = now))
                }
                sewerCat?.let {
                    add(EmployeeSkillEntity(employeeProfileId = waterTechId, skillCode = it.categoryCode, skillName = it.name, categoryId = it.categoryId, proficiencyLevel = "INTERMEDIATE", verifiedAtEpochMillis = now))
                }
                add(EmployeeSkillEntity(employeeProfileId = waterTechId, skillCode = "VALVE_ISOLATION", skillName = "High-Pressure Valve Isolation", categoryId = null, proficiencyLevel = "CERTIFIED", verifiedAtEpochMillis = now))
            }
            if (techSkills.isNotEmpty()) skillDao.insertSkills(techSkills)

            orgRecordsDao.insertQualifications(
                listOf(
                    EmployeeQualificationEntity(
                        employeeProfileId = waterTechId,
                        qualificationTitle = "National Certificate: Water & Wastewater Reticulation (Demo)",
                        institutionName = "Ekurhuleni Technical TVET",
                        nqfOrLevel = "NQF Level 4",
                        fieldOfStudy = "Civil & Water Reticulation",
                        completionYear = "2021",
                        isVerified = true,
                        verifiedByUserId = null,
                        recordedAtEpochMillis = now
                    )
                )
            )
            orgRecordsDao.insertCertifications(
                listOf(
                    EmployeeCertificationEntity(
                        employeeProfileId = waterTechId,
                        certificationName = "Confined Space Entry & Trench Safety (Demo)",
                        issuingAuthority = "Municipal Safety Institute",
                        certificateNumber = "CERT-WTR-2025-11",
                        issuedDateEpochDay = todayEpochDay - 180L,
                        expiryDateEpochDay = todayEpochDay + 550L,
                        certificationStatus = "ACTIVE",
                        recordedByUserId = null,
                        recordedAtEpochMillis = now
                    )
                )
            )
        }

        if (elecMgrId > 0L) {
            elecCat?.let {
                skillDao.insertSkills(
                    listOf(
                        EmployeeSkillEntity(employeeProfileId = elecMgrId, skillCode = it.categoryCode, skillName = it.name, categoryId = it.categoryId, proficiencyLevel = "MASTER", verifiedAtEpochMillis = now)
                    )
                )
            }
            orgRecordsDao.insertCertifications(
                listOf(
                    EmployeeCertificationEntity(
                        employeeProfileId = elecMgrId,
                        certificationName = "Red Seal Electrician & Wireman's Licence (Demo)",
                        issuingAuthority = "Department of Employment & Labour",
                        certificateNumber = "WIRE-2024-8842",
                        issuedDateEpochDay = todayEpochDay - 400L,
                        expiryDateEpochDay = todayEpochDay + 1000L,
                        certificationStatus = "ACTIVE",
                        recordedByUserId = null,
                        recordedAtEpochMillis = now
                    )
                )
            )
        }

        if (roadsSupId > 0L) {
            roadCat?.let {
                skillDao.insertSkills(
                    listOf(
                        EmployeeSkillEntity(employeeProfileId = roadsSupId, skillCode = it.categoryCode, skillName = it.name, categoryId = it.categoryId, proficiencyLevel = "SENIOR", verifiedAtEpochMillis = now)
                    )
                )
            }
        }

        if (hrDirectorId > 0L) {
            orgRecordsDao.insertQualifications(
                listOf(
                    EmployeeQualificationEntity(
                        employeeProfileId = hrDirectorId,
                        qualificationTitle = "BCom Honours in Human Resource Management (Demo)",
                        institutionName = "University of Johannesburg",
                        nqfOrLevel = "NQF Level 8",
                        fieldOfStudy = "Human Resources & Public Administration",
                        completionYear = "2018",
                        isVerified = true,
                        verifiedByUserId = null,
                        recordedAtEpochMillis = now
                    )
                )
            )
        }
    }

    private suspend fun seedDocumentCategoriesIfNeeded(now: Long) {
        val categories = DocumentCategoryCode.entries.map { cat ->
            DocumentCategoryEntity(
                categoryCode = cat.code,
                displayName = cat.displayName,
                description = cat.description,
                defaultConfidentiality = cat.defaultConfidentiality.code,
                allowedRolesCsv = cat.allowedStaffRoles.joinToString(",") { it.roleCode },
                citizenUploadAllowed = cat.citizenUploadAllowed,
                displayOrder = cat.displayOrder,
                isActive = true,
                createdAtEpochMillis = now
            )
        }
        database.documentManagementDao().insertCategories(categories)
    }

    private suspend fun seedComplaintsAppealsAndParticipationIfNeeded(now: Long) {
        val dao = database.complaintsAppealsDao()
        val categories = ComplaintCategoryCode.entries.map { cat ->
            ComplaintCategoryEntity(
                categoryCode = cat.code,
                displayName = cat.displayName,
                description = cat.description,
                defaultDepartmentCode = cat.defaultDepartmentCode,
                displayOrder = cat.displayOrder,
                isActive = true,
                createdAtEpochMillis = now
            )
        }
        dao.insertCategories(categories)

        if (dao.countPublicAnnouncements() == 0) {
            dao.insertPublicAnnouncements(
                listOf(
                    PublicAnnouncementEntity(
                        announcementCode = "DEMO-ANN-001",
                        title = "Scheduled Reservoir Valve Maintenance (Demo)",
                        summary = "Water & Sanitation crews will replace main isolation valves in Sector 4 this Thursday from 09:00 to 14:00.",
                        body = "Demonstration municipal service notice: Water pressure may fluctuate across Ward 4, Ward 5, and adjacent commercial blocks during scheduled valve replacement. Water tankers will be stationed at the Ward 4 Civic Hall forecourt.",
                        category = "Water Services",
                        departmentName = "Water & Sanitation",
                        publishedDateLabel = "Today",
                        publishedByUserId = null,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now - 3_600_000L,
                        updatedAtEpochMillis = now - 3_600_000L
                    ),
                    PublicAnnouncementEntity(
                        announcementCode = "DEMO-ANN-002",
                        title = "Annual Budget & Tariff Consultation Schedule (Demo)",
                        summary = "Residents are invited to review proposed municipal rates and utility tariffs and submit feedback via Public Participation.",
                        body = "Demonstration municipal governance notice: The Draft Integrated Development Plan (IDP) and Municipal Budget are open for written public comment for 30 days. Submissions are stored locally in this offline prototype.",
                        category = "Public Participation",
                        departmentName = "Administration & Finance",
                        publishedDateLabel = "This Week",
                        publishedByUserId = null,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now - 86_400_000L,
                        updatedAtEpochMillis = now - 86_400_000L
                    ),
                    PublicAnnouncementEntity(
                        announcementCode = "DEMO-ANN-003",
                        title = "Community Facility Extended Operating Hours (Demo)",
                        summary = "Municipal halls and sports grounds now accept evening community bookings until 22:00 on Fridays and Saturdays.",
                        body = "Demonstration facility operations notice: Updated venue tariff schedules and safety conditions apply to evening reservations submitted through the Facility Bookings portal.",
                        category = "Community Facilities",
                        departmentName = "Community Services",
                        publishedDateLabel = "May 2026",
                        publishedByUserId = null,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now - 172_800_000L,
                        updatedAtEpochMillis = now - 172_800_000L
                    ),
                    PublicAnnouncementEntity(
                        announcementCode = "DEMO-ANN-004",
                        title = "Digital Service Desk & Appeals Charter Update (Demo)",
                        summary = "Citizens can now lodge formal service complaints, upload supporting evidence, and submit independent administrative appeals.",
                        body = "Demonstration governance notice: Service complaints follow an eight-stage lifecycle from submission through investigation and resolution. Eligible municipal decisions may be appealed with supporting evidence.",
                        category = "Governance & Compliance",
                        departmentName = "Compliance & Governance",
                        publishedDateLabel = "Current",
                        publishedByUserId = null,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now - 259_200_000L,
                        updatedAtEpochMillis = now - 259_200_000L
                    )
                )
            )
        }

        if (dao.countPublicConsultations() == 0) {
            val today = LocalDate.now().toEpochDay()
            dao.insertPublicConsultations(
                listOf(
                    PublicConsultationEntity(
                        consultationReference = "DEMO-PART-001",
                        participationType = "CONSULTATION",
                        title = "Draft 2026/27 Municipal Budget & Utility Tariff Review (Demo)",
                        summary = "Public comment period on proposed water, electricity, and municipal property rate adjustments.",
                        fullDetails = "Demonstration public consultation: The Municipality invites residents, ratepayers, and civic organisations to submit written comments on proposed service tariff bands, indigent subsidy thresholds, and capital ward allocations.",
                        departmentName = "Finance & Administration",
                        wardOrScope = "All Municipal Wards",
                        meetingScheduleLabel = null,
                        status = "OPEN",
                        allowCitizenResponses = true,
                        opensAtEpochDay = today - 5L,
                        closesAtEpochDay = today + 30L,
                        createdByUserId = null,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now - 432_000_000L,
                        updatedAtEpochMillis = now - 432_000_000L
                    ),
                    PublicConsultationEntity(
                        consultationReference = "DEMO-PART-002",
                        participationType = "MEETING",
                        title = "Ward 4 & 5 Infrastructure & Stormwater Town Hall Meeting (Demo)",
                        summary = "Public ward meeting covering stormwater drainage upgrades, pothole rehabilitation, and streetlighting rollout.",
                        fullDetails = "Demonstration public meeting notice: Engineering Services and Ward Committees will present project timelines at Civic Hall Auditorium (18:00–20:00). Residents unable to attend in person can log agenda questions or comments below.",
                        departmentName = "Infrastructure & Roads",
                        wardOrScope = "Wards 4 & 5",
                        meetingScheduleLabel = "Next Thursday · 18:00 · Main Civic Hall",
                        status = "OPEN",
                        allowCitizenResponses = true,
                        opensAtEpochDay = today - 2L,
                        closesAtEpochDay = today + 14L,
                        createdByUserId = null,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now - 172_800_000L,
                        updatedAtEpochMillis = now - 172_800_000L
                    ),
                    PublicConsultationEntity(
                        consultationReference = "DEMO-PART-003",
                        participationType = "SURVEY",
                        title = "Municipal Refuse Collection & Cleansing Satisfaction Survey (Demo)",
                        summary = "Short resident survey on kerbside refuse pickup reliability, recycling drop-off points, and street cleansing.",
                        fullDetails = "Demonstration community survey: Responses help Waste Management reprioritise collection routes and illegal dumping hotspot monitoring. No personal identity details are displayed publicly.",
                        departmentName = "Waste Management",
                        wardOrScope = "Municipal-Wide",
                        meetingScheduleLabel = null,
                        status = "OPEN",
                        allowCitizenResponses = true,
                        opensAtEpochDay = today - 7L,
                        closesAtEpochDay = today + 21L,
                        createdByUserId = null,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now - 604_800_000L,
                        updatedAtEpochMillis = now - 604_800_000L
                    ),
                    PublicConsultationEntity(
                        consultationReference = "DEMO-PART-004",
                        participationType = "FEEDBACK",
                        title = "Community Parks & Sports Facility Upgrade Feedback (Demo)",
                        summary = "Share maintenance priorities, accessibility suggestions, and lighting feedback for public parks and halls.",
                        fullDetails = "Demonstration service feedback portal: Community Services collects resident observations on park playground safety, ablution upkeep, and community hall booking accessibility.",
                        departmentName = "Community Services",
                        wardOrScope = "Wards 1–8 Parks & Halls",
                        meetingScheduleLabel = null,
                        status = "OPEN",
                        allowCitizenResponses = true,
                        opensAtEpochDay = today - 3L,
                        closesAtEpochDay = today + 25L,
                        createdByUserId = null,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now - 259_200_000L,
                        updatedAtEpochMillis = now - 259_200_000L
                    ),
                    PublicConsultationEntity(
                        consultationReference = "DEMO-PART-005",
                        participationType = "PROPOSAL",
                        title = "Pedestrian Crossings & School Zone Traffic Calming Proposal (Demo)",
                        summary = "Civic proposal to install raised pedestrian tables and solar flashing beacons near six municipal primary schools.",
                        fullDetails = "Demonstration civic proposal: Transport & Town Planning invites residents to endorse, suggest alternate intersections, or raise safety concerns prior to Council committee approval.",
                        departmentName = "Roads & Transport",
                        wardOrScope = "School Zones · All Wards",
                        meetingScheduleLabel = null,
                        status = "OPEN",
                        allowCitizenResponses = true,
                        opensAtEpochDay = today - 1L,
                        closesAtEpochDay = today + 20L,
                        createdByUserId = null,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now - 86_400_000L,
                        updatedAtEpochMillis = now - 86_400_000L
                    ),
                    PublicConsultationEntity(
                        consultationReference = "DEMO-PART-006",
                        participationType = "CONSULTATION",
                        title = "2025/26 Municipal Street Naming Policy Review (Closed Demo)",
                        summary = "Archived public consultation on municipal street and public facility naming criteria.",
                        fullDetails = "Demonstration closed consultation: The public comment window has closed and Council adopted the updated naming policy criteria.",
                        departmentName = "Administration",
                        wardOrScope = "Municipal-Wide",
                        meetingScheduleLabel = null,
                        status = "CLOSED",
                        allowCitizenResponses = false,
                        opensAtEpochDay = today - 60L,
                        closesAtEpochDay = today - 10L,
                        createdByUserId = null,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now - 5_184_000_000L,
                        updatedAtEpochMillis = now - 864_000_000L
                    )
                )
            )
        }
    }

    private suspend fun seedGisAndAssetsFoundationIfNeeded(now: Long) {
        val gisDao = database.gisAssetDao()

        val categories = AssetCategoryCode.entries.map { cat ->
            AssetCategoryEntity(
                categoryCode = cat.code,
                displayName = cat.displayName,
                description = cat.description,
                defaultDepartmentCode = cat.defaultDepartmentCode,
                mapLayerKey = cat.mapLayer.code,
                displayOrder = cat.displayOrder,
                isActive = true,
                createdAtEpochMillis = now
            )
        }
        gisDao.insertAssetCategories(categories)

        if (gisDao.countWards() == 0) {
            val demoWardSpecs = listOf(
                Triple("WARD-01", "Ward 1", -26.20410 to 28.04730),
                Triple("WARD-02", "Ward 2", -26.19150 to 28.05320),
                Triple("WARD-03", "Ward 3", -26.18520 to 28.03410),
                Triple("WARD-04", "Ward 4", -26.20890 to 28.04190),
                Triple("WARD-05", "Ward 5", -26.21640 to 28.05810),
                Triple("WARD-06", "Ward 6", -26.22410 to 28.03150),
                Triple("WARD-07", "Ward 7", -26.23120 to 28.06480),
                Triple("WARD-08", "Ward 8", -26.19980 to 28.07540),
                Triple("WARD-09", "Ward 9", -26.24050 to 28.01960),
                Triple("WARD-10", "Ward 10", -26.24820 to 28.05220),
                Triple("WARD-11", "Ward 11", -26.17830 to 28.06210),
                Triple("WARD-12", "Ward 12", -26.21240 to 28.08190)
            )
            gisDao.insertWards(
                demoWardSpecs.mapIndexed { idx, (code, name, coords) ->
                    MunicipalWardEntity(
                        wardCode = code,
                        wardName = name,
                        councillorOfficeLabel = "$name Civic Desk (Demo)",
                        centerLatitude = coords.first,
                        centerLongitude = coords.second,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    )
                }
            )
        }

        val wardsByName = gisDao.getActiveWards().associateBy { it.wardName }

        if (gisDao.countSuburbs() == 0) {
            data class SeedSuburbSpec(
                val code: String,
                val wardName: String,
                val name: String,
                val postal: String,
                val zone: String,
                val lat: Double,
                val lon: Double
            )
            val suburbSpecs = listOf(
                SeedSuburbSpec("SUB-01", "Ward 1", "Civic Precinct", "2001", "CIVIC_CORE", -26.20410, 28.04730),
                SeedSuburbSpec("SUB-02", "Ward 2", "North Park", "2092", "RESIDENTIAL_PARK", -26.19150, 28.05320),
                SeedSuburbSpec("SUB-03", "Ward 3", "Westridge", "2093", "RESIDENTIAL", -26.18520, 28.03410),
                SeedSuburbSpec("SUB-04", "Ward 4", "Central District", "2000", "COMMERCIAL_MIXED", -26.20890, 28.04190),
                SeedSuburbSpec("SUB-05", "Ward 5", "Eastleigh", "2094", "MIXED_USE", -26.21640, 28.05810),
                SeedSuburbSpec("SUB-06", "Ward 6", "Hillside", "2095", "RESIDENTIAL", -26.22410, 28.03150),
                SeedSuburbSpec("SUB-07", "Ward 7", "Riverside", "2096", "RECREATIONAL_MIXED", -26.23120, 28.06480),
                SeedSuburbSpec("SUB-08", "Ward 8", "Sunnyside", "2097", "RESIDENTIAL", -26.19980, 28.07540),
                SeedSuburbSpec("SUB-09", "Ward 9", "Meadowlands", "1852", "RESIDENTIAL", -26.24050, 28.01960),
                SeedSuburbSpec("SUB-10", "Ward 10", "Southgate", "2091", "INDUSTRIAL_UTILITY", -26.24820, 28.05220),
                SeedSuburbSpec("SUB-11", "Ward 11", "Oaklands", "2192", "RESIDENTIAL", -26.17830, 28.06210),
                SeedSuburbSpec("SUB-12", "Ward 12", "Industrial Sector", "2098", "INDUSTRIAL", -26.21240, 28.08190)
            )
            gisDao.insertSuburbs(
                suburbSpecs.mapNotNull { spec ->
                    val ward = wardsByName[spec.wardName] ?: return@mapNotNull null
                    MunicipalSuburbEntity(
                        suburbCode = spec.code,
                        wardId = ward.wardId,
                        suburbName = spec.name,
                        postalCode = spec.postal,
                        zoneType = spec.zone,
                        centerLatitude = spec.lat,
                        centerLongitude = spec.lon,
                        isActive = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now
                    )
                }
            )
        }

        if (gisDao.countAssets() > 0) return

        val categoriesByCode = gisDao.getActiveAssetCategories().associateBy { it.categoryCode }
        val departmentsByCode = database.departmentDao().getAllDepartments().associateBy { it.departmentCode }
        val suburbsByName = gisDao.getActiveSuburbsWithWard().associateBy { it.suburb.suburbName }
        val hallFacility = database.facilityDao().getFacilityByCode("FAC-HALL-001")
        val parkFacility = database.facilityDao().getFacilityByCode("FAC-REC-001")
        val todayEpochDay = LocalDate.now().toEpochDay()

        data class SeedAssetSpec(
            val number: String,
            val name: String,
            val description: String,
            val categoryCode: AssetCategoryCode,
            val deptCode: String,
            val linkedFacilityId: Long?,
            val installAgeDays: Long,
            val lifeYears: Int,
            val condition: AssetConditionRating,
            val status: AssetOperationalStatus,
            val isDamaged: Boolean,
            val damageSummary: String?,
            val wardName: String,
            val suburbName: String,
            val street: String,
            val landmark: String,
            val locDesc: String,
            val lat: Double?,
            val lon: Double?,
            val parcelCode: String
        )

        val assetSpecs = listOf(
            SeedAssetSpec(
                number = "AST-DEMO-RD-001",
                name = "Civic Square Boulevard Arterial Roadway (Demo)",
                description = "Four-lane asphalt municipal arterial corridor including kerbing and stormwater catchpits.",
                categoryCode = AssetCategoryCode.ROADS,
                deptCode = "ROADS_TRANSPORT",
                linkedFacilityId = null,
                installAgeDays = 1800L,
                lifeYears = 25,
                condition = AssetConditionRating.GOOD,
                status = AssetOperationalStatus.OPERATIONAL,
                isDamaged = false,
                damageSummary = null,
                wardName = "Ward 4",
                suburbName = "Central District",
                street = "Civic Square Boulevard",
                landmark = "Opposite Civic Square Community Hall",
                locDesc = "Main east-west carriageway between 1st Street and Market Avenue.",
                lat = -26.20892,
                lon = 28.04215,
                parcelCode = "GIS-RD-W04-011"
            ),
            SeedAssetSpec(
                number = "AST-DEMO-SL-002",
                name = "Riverbend Road Streetlight Circuit 4B (Demo)",
                description = "18-pole solar-assisted LED streetlighting feeder line along Riverbend Road.",
                categoryCode = AssetCategoryCode.STREETLIGHTS,
                deptCode = "ELECTRICITY",
                linkedFacilityId = null,
                installAgeDays = 900L,
                lifeYears = 15,
                condition = AssetConditionRating.POOR,
                status = AssetOperationalStatus.MAINTENANCE_REQUIRED,
                isDamaged = true,
                damageSummary = "Three poles damaged by storm winds; feeder relay requires replacement (Demo).",
                wardName = "Ward 7",
                suburbName = "Riverside",
                street = "88 Riverbend Road",
                landmark = "Adjacent to Riverside Sports Complex entrance",
                locDesc = "Northern lighting strip from Riverbend Bridge to Sports Complex Gate 1.",
                lat = -26.23140,
                lon = 28.06510,
                parcelCode = "GIS-EL-W07-042"
            ),
            SeedAssetSpec(
                number = "AST-DEMO-WT-003",
                name = "North Park 300mm Potable Trunk Main & Valve (Demo)",
                description = "Primary potable water supply steel pipeline and pressure isolation chamber serving Ward 2.",
                categoryCode = AssetCategoryCode.WATER_PIPES,
                deptCode = "WATER_SANITATION",
                linkedFacilityId = null,
                installAgeDays = 2400L,
                lifeYears = 40,
                condition = AssetConditionRating.FAIR,
                status = AssetOperationalStatus.OPERATIONAL,
                isDamaged = false,
                damageSummary = null,
                wardName = "Ward 2",
                suburbName = "North Park",
                street = "12 Reservoir Way",
                landmark = "North Park Reservoir Gate",
                locDesc = "Subsurface trunk chamber 30m west of Parkside Drive intersection.",
                lat = -26.19125,
                lon = 28.05360,
                parcelCode = "GIS-WT-W02-007"
            ),
            SeedAssetSpec(
                number = "AST-DEMO-SW-004",
                name = "Riverside Sewer Pump Station PS-02 (Demo)",
                description = "Dual-impeller municipal sewerage lift station and emergency overflow screen.",
                categoryCode = AssetCategoryCode.SEWERAGE,
                deptCode = "WATER_SANITATION",
                linkedFacilityId = null,
                installAgeDays = 1400L,
                lifeYears = 30,
                condition = AssetConditionRating.DAMAGED,
                status = AssetOperationalStatus.MAINTENANCE_REQUIRED,
                isDamaged = true,
                damageSummary = "Primary pump #2 seal failure reported during flood surge (Demo).",
                wardName = "Ward 7",
                suburbName = "Riverside",
                street = "4 Riverbank Service Lane",
                landmark = "Below Riverside Weir",
                locDesc = "Fenced municipal pump compound on lower riverbank access road.",
                lat = -26.23280,
                lon = 28.06620,
                parcelCode = "GIS-SW-W07-019"
            ),
            SeedAssetSpec(
                number = "AST-DEMO-EL-005",
                name = "Meadowlands Mini-Substation MS-14 (Demo)",
                description = "11kV/400V step-down municipal distribution mini-substation serving Ward 9.",
                categoryCode = AssetCategoryCode.ELECTRICITY,
                deptCode = "ELECTRICITY",
                linkedFacilityId = null,
                installAgeDays = 1100L,
                lifeYears = 30,
                condition = AssetConditionRating.GOOD,
                status = AssetOperationalStatus.OPERATIONAL,
                isDamaged = false,
                damageSummary = null,
                wardName = "Ward 9",
                suburbName = "Meadowlands",
                street = "204 Freedom Avenue",
                landmark = "100m south of Ubuntu Community Centre",
                locDesc = "Pad-mounted steel enclosure on municipal servitude corner.",
                lat = -26.24085,
                lon = 28.02010,
                parcelCode = "GIS-EL-W09-014"
            ),
            SeedAssetSpec(
                number = "AST-DEMO-BL-006",
                name = "Civic Square Community Hall Building (Demo)",
                description = "Registered municipal building asset for Civic Square Community Hall structural envelope and roof.",
                categoryCode = AssetCategoryCode.BUILDINGS,
                deptCode = "PUBLIC_FACILITIES",
                linkedFacilityId = hallFacility?.facilityId,
                installAgeDays = 3200L,
                lifeYears = 50,
                condition = AssetConditionRating.GOOD,
                status = AssetOperationalStatus.OPERATIONAL,
                isDamaged = false,
                damageSummary = null,
                wardName = "Ward 4",
                suburbName = "Central District",
                street = "14 Civic Square Boulevard",
                landmark = "Main Civic Square Precinct",
                locDesc = "Stand 142, Civic Square public assembly complex.",
                lat = -26.20875,
                lon = 28.04170,
                parcelCode = "GIS-BL-W04-142"
            ),
            SeedAssetSpec(
                number = "AST-DEMO-PK-007",
                name = "Greenbelt Botanical Pavilion & Park Irrigation (Demo)",
                description = "Municipal park pavilion structure, pathways, and automated parkland irrigation system.",
                categoryCode = AssetCategoryCode.PARKS,
                deptCode = "COMMUNITY_SERVICES",
                linkedFacilityId = parkFacility?.facilityId,
                installAgeDays = 760L,
                lifeYears = 20,
                condition = AssetConditionRating.EXCELLENT,
                status = AssetOperationalStatus.OPERATIONAL,
                isDamaged = false,
                damageSummary = null,
                wardName = "Ward 2",
                suburbName = "North Park",
                street = "5 Parkside Drive",
                landmark = "Greenbelt Main Arboretum Entrance",
                locDesc = "Central botanical lawns and timber pavilion precinct.",
                lat = -26.19205,
                lon = 28.05285,
                parcelCode = "GIS-PK-W02-005"
            ),
            SeedAssetSpec(
                number = "AST-DEMO-WS-008",
                name = "Southgate Municipal Waste Transfer Station (Demo)",
                description = "Public drop-off recycling bay, skip loading ramp, and weighbridge facility.",
                categoryCode = AssetCategoryCode.WASTE_FACILITIES,
                deptCode = "WASTE_MANAGEMENT",
                linkedFacilityId = null,
                installAgeDays = 1600L,
                lifeYears = 25,
                condition = AssetConditionRating.FAIR,
                status = AssetOperationalStatus.OPERATIONAL,
                isDamaged = false,
                damageSummary = null,
                wardName = "Ward 10",
                suburbName = "Southgate",
                street = "33 Depot Access Road",
                landmark = "Southgate Environmental Services Yard",
                locDesc = "Industrial waste handling compound off Southgate Arterial.",
                lat = -26.24840,
                lon = 28.05290,
                parcelCode = "GIS-WS-W10-033"
            ),
            SeedAssetSpec(
                number = "AST-DEMO-EQ-009",
                name = "Civic Precinct Standby Generator GEN-01 (Demo)",
                description = "250kVA diesel emergency power generator backing up Civic Precinct control rooms.",
                categoryCode = AssetCategoryCode.EQUIPMENT,
                deptCode = "INFRASTRUCTURE",
                linkedFacilityId = null,
                installAgeDays = 420L,
                lifeYears = 15,
                condition = AssetConditionRating.GOOD,
                status = AssetOperationalStatus.OPERATIONAL,
                isDamaged = false,
                damageSummary = null,
                wardName = "Ward 1",
                suburbName = "Civic Precinct",
                street = "1 Town Hall Plaza",
                landmark = "Civic Centre Plant Enclosure North",
                locDesc = "Acoustic plant bay adjacent to Town Hall service entrance.",
                lat = -26.20415,
                lon = 28.04755,
                parcelCode = "GIS-EQ-W01-001"
            )
        )

        val defaultDept = departmentsByCode["INFRASTRUCTURE"] ?: departmentsByCode.values.firstOrNull() ?: return
        assetSpecs.forEach { spec ->
            val category = categoriesByCode[spec.categoryCode.code] ?: return@forEach
            val dept = departmentsByCode[spec.deptCode] ?: defaultDept
            val ward = wardsByName[spec.wardName]
            val suburb = suburbsByName[spec.suburbName]?.suburb

            val assetId = gisDao.insertAssetIgnore(
                MunicipalAssetEntity(
                    assetNumber = spec.number,
                    name = spec.name,
                    description = spec.description,
                    categoryId = category.categoryId,
                    responsibleDepartmentId = dept.departmentId,
                    linkedFacilityId = spec.linkedFacilityId,
                    acquisitionOrInstallDateEpochDay = todayEpochDay - spec.installAgeDays,
                    estimatedUsefulLifeYears = spec.lifeYears,
                    conditionRating = spec.condition.code,
                    operationalStatus = spec.status.code,
                    isDamaged = spec.isDamaged,
                    damageSummary = spec.damageSummary,
                    lastInspectionAtEpochMillis = null,
                    isDemonstrationData = true,
                    createdByUserId = null,
                    createdAtEpochMillis = now - 86_400_000L,
                    updatedAtEpochMillis = now - 86_400_000L
                )
            )
            if (assetId <= 0L) return@forEach

            gisDao.upsertAssetLocation(
                AssetLocationEntity(
                    assetId = assetId,
                    wardId = ward?.wardId,
                    suburbId = suburb?.suburbId,
                    wardName = spec.wardName,
                    suburbName = spec.suburbName,
                    streetAddress = spec.street,
                    landmark = spec.landmark,
                    locationDescription = spec.locDesc,
                    latitude = spec.lat,
                    longitude = spec.lon,
                    locationSource = if (spec.lat != null && spec.lon != null) {
                        LocationCaptureSource.MANUAL_WITH_GPS.code
                    } else {
                        LocationCaptureSource.MANUAL.code
                    },
                    gisParcelCode = spec.parcelCode,
                    updatedAtEpochMillis = now - 86_400_000L
                )
            )

            gisDao.insertConditionHistory(
                AssetConditionHistoryEntity(
                    assetId = assetId,
                    previousCondition = null,
                    newCondition = spec.condition.code,
                    previousOperationalStatus = null,
                    newOperationalStatus = spec.status.code,
                    changedByUserId = null,
                    changeSource = "REGISTRATION",
                    reason = "Initial demonstration asset register baseline.",
                    changedAtEpochMillis = now - 86_400_000L
                )
            )

            gisDao.insertGeographicReferencesIgnore(
                listOf(
                    GeographicReferenceEntity(
                        referenceCode = "GEO-${spec.number}",
                        entityType = "ASSET",
                        entityId = assetId,
                        gisParcelCode = spec.parcelCode,
                        wardName = spec.wardName,
                        suburbName = spec.suburbName,
                        streetAddress = spec.street,
                        landmark = spec.landmark,
                        latitude = spec.lat,
                        longitude = spec.lon,
                        coordinateSource = LocationCaptureSource.MANUAL_WITH_GPS.code,
                        mapSdkReady = false,
                        notes = "Seeded demonstration GIS coordinate reference.",
                        updatedAtEpochMillis = now - 86_400_000L
                    )
                )
            )
        }
    }

    private suspend fun seedFleetFoundationIfNeeded(now: Long) {
        val fleetDao = database.fleetDao()
        if (fleetDao.countVehicles() > 0) return

        val todayEpochDay = LocalDate.now().toEpochDay()
        val departmentsByCode = database.departmentDao().getAllDepartments().associateBy { it.departmentCode }
        val defaultDept = departmentsByCode["ROADS_TRANSPORT"] ?: departmentsByCode.values.firstOrNull() ?: return
        val waterDept = departmentsByCode["WATER_SANITATION"] ?: defaultDept
        val elecDept = departmentsByCode["ELECTRICITY"] ?: defaultDept
        val wasteDept = departmentsByCode["WASTE_MANAGEMENT"] ?: defaultDept
        val adminDept = departmentsByCode["ADMINISTRATION"] ?: defaultDept

        val driverSpecs = listOf(
            VehicleDriverEntity(
                driverCode = "DRV-DEMO-001",
                departmentId = defaultDept.departmentId,
                fullName = "Mandla Khumalo (Demo)",
                phoneNumber = "082 555 4101",
                licenceNumber = "EC-448910-GP",
                licenceCode = "C1",
                licenceExpiryEpochDay = todayEpochDay + 420L,
                prdpExpiryEpochDay = todayEpochDay + 240L,
                driverStatus = "ACTIVE",
                isDemonstrationData = true,
                createdAtEpochMillis = now - 86_400_000L,
                updatedAtEpochMillis = now - 86_400_000L
            ),
            VehicleDriverEntity(
                driverCode = "DRV-DEMO-002",
                departmentId = waterDept.departmentId,
                fullName = "Pieter van der Merwe (Demo)",
                phoneNumber = "082 555 4102",
                licenceNumber = "B-781203-GP",
                licenceCode = "B",
                licenceExpiryEpochDay = todayEpochDay + 22L,
                prdpExpiryEpochDay = null,
                driverStatus = "ACTIVE",
                isDemonstrationData = true,
                createdAtEpochMillis = now - 86_400_000L,
                updatedAtEpochMillis = now - 86_400_000L
            ),
            VehicleDriverEntity(
                driverCode = "DRV-DEMO-003",
                departmentId = wasteDept.departmentId,
                fullName = "Zanele Sithole (Demo)",
                phoneNumber = "082 555 4103",
                licenceNumber = "EC-990124-GP",
                licenceCode = "EC",
                licenceExpiryEpochDay = todayEpochDay + 310L,
                prdpExpiryEpochDay = todayEpochDay + 190L,
                driverStatus = "ACTIVE",
                isDemonstrationData = true,
                createdAtEpochMillis = now - 86_400_000L,
                updatedAtEpochMillis = now - 86_400_000L
            ),
            VehicleDriverEntity(
                driverCode = "DRV-DEMO-004",
                departmentId = elecDept.departmentId,
                fullName = "Sibusiso Dlamini (Demo)",
                phoneNumber = "082 555 4104",
                licenceNumber = "C1-552019-GP",
                licenceCode = "C1",
                licenceExpiryEpochDay = todayEpochDay + 185L,
                prdpExpiryEpochDay = todayEpochDay + 90L,
                driverStatus = "ACTIVE",
                isDemonstrationData = true,
                createdAtEpochMillis = now - 86_400_000L,
                updatedAtEpochMillis = now - 86_400_000L
            )
        )

        val driverIds = driverSpecs.map { spec ->
            val inserted = fleetDao.insertDriverIgnore(spec)
            if (inserted > 0L) inserted else fleetDao.getDriverByCode(spec.driverCode)?.driverId ?: 0L
        }
        val driver1Id = driverIds.getOrNull(0)?.takeIf { it > 0L }
        val driver2Id = driverIds.getOrNull(1)?.takeIf { it > 0L }

        // Seed 5 demo vehicles covering Available, Assigned, In Maintenance, Overdue Service, and Expiring Licence
        val v1Id = fleetDao.insertVehicleIgnore(
            VehicleEntity(
                fleetNumber = "FLT-DEMO-001",
                registrationNumber = "MP-RD-101GP",
                vehicleType = "BAKKIE",
                make = "Toyota",
                model = "Hilux 2.4 GD-6 Single Cab",
                modelYear = 2023,
                vinNumber = "AHTBB3CD001901001",
                departmentId = defaultDept.departmentId,
                assignedDriverId = driver1Id,
                currentMileageKm = 48_620L,
                fuelType = "DIESEL",
                tankCapacityLitres = 80.0,
                licenceExpiryEpochDay = todayEpochDay + 195L,
                insuranceExpiryEpochDay = todayEpochDay + 260L,
                roadworthyExpiryEpochDay = todayEpochDay + 180L,
                serviceIntervalKm = 15_000L,
                serviceIntervalDays = 180,
                lastServiceDateEpochDay = todayEpochDay - 90L,
                lastServiceMileageKm = 42_000L,
                nextServiceDueDateEpochDay = todayEpochDay + 90L,
                nextServiceDueMileageKm = 57_000L,
                conditionRating = "GOOD",
                operationalStatus = "ASSIGNED",
                homeDepot = "Works Yard East · Depot 1",
                notes = "Demonstration assigned roads inspection bakkie with 2 full fuel logs.",
                isDemonstrationData = true,
                createdAtEpochMillis = now - 60L * 86_400_000L,
                updatedAtEpochMillis = now - 86_400_000L
            )
        )
        if (v1Id > 0L) {
            fleetDao.insertStatusHistoryIgnore(
                VehicleStatusHistoryEntity(
                    vehicleId = v1Id,
                    previousStatus = "AVAILABLE",
                    newStatus = "ASSIGNED",
                    previousCondition = "GOOD",
                    newCondition = "GOOD",
                    mileageAtChangeKm = 48_100L,
                    changeSource = "ASSIGNMENT",
                    reason = "Assigned to Roads & Transport patrol crew (Demo).",
                    changedAtEpochMillis = now - 3L * 86_400_000L
                )
            )
            if (driver1Id != null) {
                val asg1 = fleetDao.insertAssignmentIgnore(
                    VehicleAssignmentEntity(
                        assignmentReference = "FLT-ASG-DEMO-001",
                        vehicleId = v1Id,
                        driverId = driver1Id,
                        departmentId = defaultDept.departmentId,
                        purpose = "Ward 1–4 pothole inspection & signage patrol (Demo)",
                        assignedAtEpochMillis = now - 3L * 86_400_000L,
                        expectedReturnEpochDay = todayEpochDay + 4L,
                        startMileageKm = 48_100L,
                        assignmentStatus = "ACTIVE",
                        createdAtEpochMillis = now - 3L * 86_400_000L,
                        updatedAtEpochMillis = now - 3L * 86_400_000L
                    )
                )
                if (asg1 > 0L) {
                    fleetDao.insertTripIgnore(
                        VehicleTripEntity(
                            tripReference = "FLT-TRP-DEMO-001",
                            assignmentId = asg1,
                            vehicleId = v1Id,
                            driverId = driver1Id,
                            purpose = "Elm Street & Commissioner Road patching verification (Demo)",
                            originLocation = "Works Yard East Depot",
                            destinationLocation = "Ward 4 Elm Street",
                            startedAtEpochMillis = now - 2L * 86_400_000L,
                            endedAtEpochMillis = now - 2L * 86_400_000L + 10_800_000L,
                            startMileageKm = 48_100L,
                            endMileageKm = 48_360L,
                            distanceKm = 260L,
                            tripStatus = "COMPLETED",
                            notes = "Completed route with no vehicle faults.",
                            createdAtEpochMillis = now - 2L * 86_400_000L
                        )
                    )
                }
                // 3 chronological fuel transactions on v1 so consumption L/100km has sufficient data
                fleetDao.insertFuelTransactionIgnore(
                    FuelTransactionEntity(
                        vehicleId = v1Id,
                        driverId = driver1Id,
                        receiptReference = "FUEL-DEMO-1001",
                        fuelType = "DIESEL",
                        quantityLitres = 58.0,
                        costCents = 133_400L,
                        odometerMileageKm = 47_500L,
                        stationName = "Civic Municipal Depot Pump A",
                        transactionDateEpochDay = todayEpochDay - 14L,
                        isFullTank = true,
                        notes = "Baseline full-tank demonstration fill.",
                        createdAtEpochMillis = now - 14L * 86_400_000L
                    )
                )
                fleetDao.insertFuelTransactionIgnore(
                    FuelTransactionEntity(
                        vehicleId = v1Id,
                        driverId = driver1Id,
                        receiptReference = "FUEL-DEMO-1002",
                        fuelType = "DIESEL",
                        quantityLitres = 52.4,
                        costCents = 120_520L,
                        odometerMileageKm = 48_060L,
                        stationName = "Northgate Engen Fleet Card",
                        transactionDateEpochDay = todayEpochDay - 5L,
                        isFullTank = true,
                        notes = "Mid-week refuel (Demo).",
                        createdAtEpochMillis = now - 5L * 86_400_000L
                    )
                )
                fleetDao.insertFuelTransactionIgnore(
                    FuelTransactionEntity(
                        vehicleId = v1Id,
                        driverId = driver1Id,
                        receiptReference = "FUEL-DEMO-1003",
                        fuelType = "DIESEL",
                        quantityLitres = 54.0,
                        costCents = 124_200L,
                        odometerMileageKm = 48_620L,
                        stationName = "Civic Municipal Depot Pump A",
                        transactionDateEpochDay = todayEpochDay - 1L,
                        isFullTank = true,
                        notes = "Latest full-tank demonstration fill.",
                        createdAtEpochMillis = now - 86_400_000L
                    )
                )
            }
            fleetDao.insertServiceIgnore(
                VehicleServiceEntity(
                    vehicleId = v1Id,
                    serviceType = "SCHEDULED_MINOR",
                    serviceDateEpochDay = todayEpochDay - 90L,
                    serviceMileageKm = 42_000L,
                    providerName = "Municipal Central Workshop (Demo)",
                    costCents = 485_000L,
                    downtimeDays = 1,
                    nextServiceDateEpochDay = todayEpochDay + 90L,
                    nextServiceMileageKm = 57_000L,
                    notes = "42,000km oil, filters, and brake inspection.",
                    createdAtEpochMillis = now - 90L * 86_400_000L
                )
            )
        }

        val v2Id = fleetDao.insertVehicleIgnore(
            VehicleEntity(
                fleetNumber = "FLT-DEMO-002",
                registrationNumber = "MP-WS-204GP",
                vehicleType = "VACUUM_TANKER",
                make = "Isuzu",
                model = "FTR 850 Sewer Vacuum Tanker",
                modelYear = 2021,
                vinNumber = "JAANPR75L2021002",
                departmentId = waterDept.departmentId,
                assignedDriverId = null,
                currentMileageKm = 94_300L,
                fuelType = "DIESEL",
                tankCapacityLitres = 200.0,
                licenceExpiryEpochDay = todayEpochDay + 14L, // Upcoming licence expiry within 30 days
                insuranceExpiryEpochDay = todayEpochDay + 120L,
                roadworthyExpiryEpochDay = todayEpochDay + 14L,
                serviceIntervalKm = 15_000L,
                serviceIntervalDays = 180,
                lastServiceDateEpochDay = todayEpochDay - 205L,
                lastServiceMileageKm = 78_000L,
                nextServiceDueDateEpochDay = todayEpochDay - 25L, // Overdue service
                nextServiceDueMileageKm = 93_000L, // Overdue by mileage too
                conditionRating = "FAIR",
                operationalStatus = "AVAILABLE",
                homeDepot = "Waterworks Depot · Sector 2",
                notes = "Demonstration tanker flagged for overdue servicing and upcoming licence renewal.",
                isDemonstrationData = true,
                createdAtEpochMillis = now - 60L * 86_400_000L,
                updatedAtEpochMillis = now - 86_400_000L
            )
        )
        if (v2Id > 0L) {
            fleetDao.insertStatusHistoryIgnore(
                VehicleStatusHistoryEntity(
                    vehicleId = v2Id,
                    previousStatus = null,
                    newStatus = "AVAILABLE",
                    previousCondition = null,
                    newCondition = "FAIR",
                    mileageAtChangeKm = 94_300L,
                    changeSource = "REGISTRATION",
                    reason = "Initial demonstration fleet baseline.",
                    changedAtEpochMillis = now - 60L * 86_400_000L
                )
            )
            // Single fuel transaction on v2 (insufficient for L/100km consumption summary)
            fleetDao.insertFuelTransactionIgnore(
                FuelTransactionEntity(
                    vehicleId = v2Id,
                    driverId = driver2Id,
                    receiptReference = "FUEL-DEMO-2001",
                    fuelType = "DIESEL",
                    quantityLitres = 145.0,
                    costCents = 333_500L,
                    odometerMileageKm = 94_300L,
                    stationName = "Southgate Bulk Diesel",
                    transactionDateEpochDay = todayEpochDay - 6L,
                    isFullTank = true,
                    notes = "Single baseline fuel entry (insufficient data for L/100km).",
                    createdAtEpochMillis = now - 6L * 86_400_000L
                )
            )
        }

        val v3Id = fleetDao.insertVehicleIgnore(
            VehicleEntity(
                fleetNumber = "FLT-DEMO-003",
                registrationNumber = "MP-EL-309GP",
                vehicleType = "AERIAL_BUCKET_TRUCK",
                make = "UD Trucks",
                model = "Croner MKE Streetlight Hoist",
                modelYear = 2020,
                vinNumber = "JPCZK30A0202003",
                departmentId = elecDept.departmentId,
                assignedDriverId = null,
                currentMileageKm = 112_800L,
                fuelType = "DIESEL",
                tankCapacityLitres = 180.0,
                licenceExpiryEpochDay = todayEpochDay + 110L,
                insuranceExpiryEpochDay = todayEpochDay + 19L, // Upcoming insurance expiry
                roadworthyExpiryEpochDay = todayEpochDay + 110L,
                serviceIntervalKm = 15_000L,
                serviceIntervalDays = 180,
                lastServiceDateEpochDay = todayEpochDay - 60L,
                lastServiceMileageKm = 109_000L,
                nextServiceDueDateEpochDay = todayEpochDay + 120L,
                nextServiceDueMileageKm = 124_000L,
                conditionRating = "POOR",
                operationalStatus = "IN_MAINTENANCE",
                homeDepot = "Electrical Control Yard · Northgate",
                notes = "Demonstration bucket truck currently in workshop for hydraulic boom cylinder reseal.",
                isDemonstrationData = true,
                createdAtEpochMillis = now - 60L * 86_400_000L,
                updatedAtEpochMillis = now - 86_400_000L
            )
        )
        if (v3Id > 0L) {
            fleetDao.insertMaintenanceIgnore(
                VehicleMaintenanceEntity(
                    vehicleId = v3Id,
                    maintenanceType = "CORRECTIVE_REPAIR",
                    issueSummary = "Hydraulic elevation cylinder oil weep (Demo)",
                    workPerformed = "Stripping boom seal kit and pressure-testing relief valves.",
                    providerName = "Highveld Hydraulics & Fleet Workshop",
                    costCents = 1_850_000L,
                    odometerMileageKm = 112_800L,
                    startedDateEpochDay = todayEpochDay - 4L,
                    completedDateEpochDay = null,
                    downtimeDays = 4,
                    maintenanceStatus = "IN_PROGRESS",
                    createdAtEpochMillis = now - 4L * 86_400_000L,
                    updatedAtEpochMillis = now - 86_400_000L
                )
            )
            fleetDao.insertStatusHistoryIgnore(
                VehicleStatusHistoryEntity(
                    vehicleId = v3Id,
                    previousStatus = "AVAILABLE",
                    newStatus = "IN_MAINTENANCE",
                    previousCondition = "FAIR",
                    newCondition = "POOR",
                    mileageAtChangeKm = 112_800L,
                    changeSource = "MAINTENANCE",
                    reason = "Booked into hydraulic workshop (Demo).",
                    changedAtEpochMillis = now - 4L * 86_400_000L
                )
            )
        }

        val v4Id = fleetDao.insertVehicleIgnore(
            VehicleEntity(
                fleetNumber = "FLT-DEMO-004",
                registrationNumber = "MP-AD-412GP",
                vehicleType = "SEDAN",
                make = "Volkswagen",
                model = "Polo Sedan 1.6 Inspector Pool",
                modelYear = 2024,
                vinNumber = "AAVZZZ60Z2024004",
                departmentId = adminDept.departmentId,
                assignedDriverId = null,
                currentMileageKm = 18_450L,
                fuelType = "PETROL",
                tankCapacityLitres = 45.0,
                licenceExpiryEpochDay = todayEpochDay + 240L,
                insuranceExpiryEpochDay = todayEpochDay + 240L,
                roadworthyExpiryEpochDay = todayEpochDay + 300L,
                serviceIntervalKm = 15_000L,
                serviceIntervalDays = 365,
                lastServiceDateEpochDay = todayEpochDay - 45L,
                lastServiceMileageKm = 15_000L,
                nextServiceDueDateEpochDay = todayEpochDay + 320L,
                nextServiceDueMileageKm = 30_000L,
                conditionRating = "EXCELLENT",
                operationalStatus = "AVAILABLE",
                homeDepot = "Civic Centre Basement Pool",
                notes = "Available demonstration pool sedan for building & compliance inspections.",
                isDemonstrationData = true,
                createdAtEpochMillis = now - 60L * 86_400_000L,
                updatedAtEpochMillis = now - 86_400_000L
            )
        )
        if (v4Id > 0L) {
            fleetDao.insertStatusHistoryIgnore(
                VehicleStatusHistoryEntity(
                    vehicleId = v4Id,
                    previousStatus = null,
                    newStatus = "AVAILABLE",
                    previousCondition = null,
                    newCondition = "EXCELLENT",
                    mileageAtChangeKm = 18_450L,
                    changeSource = "REGISTRATION",
                    reason = "Initial demonstration fleet baseline.",
                    changedAtEpochMillis = now - 60L * 86_400_000L
                )
            )
        }
    }

    private suspend fun seedInventoryFoundationIfNeeded(now: Long) {
        val inventoryDao = database.inventoryDao()
        val departmentsByCode = database.departmentDao().getAllDepartments().associateBy { it.departmentCode }
        val roadsDept = departmentsByCode["ROADS_TRANSPORT"] ?: departmentsByCode.values.firstOrNull() ?: return
        val waterDept = departmentsByCode["WATER_SANITATION"] ?: roadsDept
        val elecDept = departmentsByCode["ELECTRICITY"] ?: roadsDept
        val adminDept = departmentsByCode["ADMINISTRATION"] ?: roadsDept

        val categories = listOf(
            InventoryCategoryEntity(
                categoryCode = "ROAD_MATERIALS",
                name = "Road Surfacing & Civil Materials",
                description = "Cold-mix asphalt, bitumen tack coat, aggregate, kerbs, and traffic signage.",
                displayOrder = 1,
                isActive = true,
                isDemonstrationData = true,
                createdAtEpochMillis = now
            ),
            InventoryCategoryEntity(
                categoryCode = "WATER_PLUMBING",
                name = "Water & Sanitation Fittings",
                description = "uPVC pipes, repair couplings, brass gate valves, meters, and manhole seals.",
                displayOrder = 2,
                isActive = true,
                isDemonstrationData = true,
                createdAtEpochMillis = now
            ),
            InventoryCategoryEntity(
                categoryCode = "ELECTRICAL_SPARES",
                name = "Electrical & Streetlight Spares",
                description = "LED luminaires, armoured cable joints, MCB breakers, and photocell relays.",
                displayOrder = 3,
                isActive = true,
                isDemonstrationData = true,
                createdAtEpochMillis = now
            ),
            InventoryCategoryEntity(
                categoryCode = "SAFETY_PPE",
                name = "Safety & Field PPE",
                description = "Traffic cones, reflective bibs, waterproof gloves, and worksite barriers.",
                displayOrder = 4,
                isActive = true,
                isDemonstrationData = true,
                createdAtEpochMillis = now
            ),
            InventoryCategoryEntity(
                categoryCode = "GENERAL_CONSUMABLES",
                name = "General Workshop Consumables",
                description = "Fasteners, lubricants, sealants, and general depot maintenance supplies.",
                displayOrder = 5,
                isActive = true,
                isDemonstrationData = true,
                createdAtEpochMillis = now
            )
        )
        inventoryDao.insertCategoriesIgnore(categories)

        val locations = listOf(
            InventoryLocationEntity(
                locationCode = "STR-MAIN-01",
                name = "Central Municipal Warehouse (Demo)",
                depotOrBuilding = "Civic Works Complex · Main Stores",
                aisleOrBin = "Aisle A1–A4",
                departmentId = adminDept.departmentId,
                isActive = true,
                isDemonstrationData = true,
                createdAtEpochMillis = now
            ),
            InventoryLocationEntity(
                locationCode = "STR-ROADS-02",
                name = "Works Yard East Depot Store (Demo)",
                depotOrBuilding = "Works Yard East · Bay 2",
                aisleOrBin = "Bulk Pallet Rack R1",
                departmentId = roadsDept.departmentId,
                isActive = true,
                isDemonstrationData = true,
                createdAtEpochMillis = now
            ),
            InventoryLocationEntity(
                locationCode = "STR-WATER-03",
                name = "Waterworks Pipe & Valve Yard (Demo)",
                depotOrBuilding = "Waterworks Depot · Sector 2",
                aisleOrBin = "Pipe Rack W3 / Bin 09",
                departmentId = waterDept.departmentId,
                isActive = true,
                isDemonstrationData = true,
                createdAtEpochMillis = now
            ),
            InventoryLocationEntity(
                locationCode = "STR-ELEC-04",
                name = "Electrical Control Store (Demo)",
                depotOrBuilding = "Northgate Electrical Yard",
                aisleOrBin = "Secure Cage E2",
                departmentId = elecDept.departmentId,
                isActive = true,
                isDemonstrationData = true,
                createdAtEpochMillis = now
            )
        )
        inventoryDao.insertLocationsIgnore(locations)

        if (inventoryDao.countItems() > 0) return

        val catsByCode = inventoryDao.getAllCategories().associateBy { it.categoryCode }
        val locsByCode = inventoryDao.getAllLocations().associateBy { it.locationCode }
        val mainLoc = locsByCode["STR-MAIN-01"] ?: locsByCode.values.first()
        val roadsLoc = locsByCode["STR-ROADS-02"] ?: mainLoc
        val waterLoc = locsByCode["STR-WATER-03"] ?: mainLoc
        val elecLoc = locsByCode["STR-ELEC-04"] ?: mainLoc

        val todayEpochDay = LocalDate.now().toEpochDay()

        data class SeedItemSpec(
            val code: String,
            val name: String,
            val description: String,
            val catCode: String,
            val unit: String,
            val qty: Double,
            val minLevel: Double,
            val reorder: Double,
            val targetMax: Double,
            val recOrderQty: Double,
            val unitCostCents: Long,
            val locId: Long,
            val deptId: Long,
            val status: String,
            val supplierCode: String,
            val supplierName: String,
            val supplierPhone: String,
            val leadDays: Int
        )

        val specs = listOf(
            SeedItemSpec(
                code = "MAT-ASP-25",
                name = "Cold-Mix Asphalt 25kg Bag (Demo)",
                description = "All-weather bitumen cold-mix pothole repair bags stocked for Roads & Transport patching crews.",
                catCode = "ROAD_MATERIALS",
                unit = "bags",
                qty = 48.0,
                minLevel = 10.0,
                reorder = 20.0,
                targetMax = 100.0,
                recOrderQty = 60.0,
                unitCostCents = 18_500L,
                locId = roadsLoc.locationId,
                deptId = roadsDept.departmentId,
                status = "ACTIVE",
                supplierCode = "SUP-CIV-01",
                supplierName = "Highveld Road Surfacing Supplies (Demo)",
                supplierPhone = "011-555-0141",
                leadDays = 5
            ),
            SeedItemSpec(
                code = "INV-WTR-110",
                name = "110mm uPVC Pipe Repair Coupling (Demo)",
                description = "Heavy-duty Class 9 slip coupling for burst municipal water mains and reticulation leaks.",
                catCode = "WATER_PLUMBING",
                unit = "units",
                qty = 12.0,
                minLevel = 6.0,
                reorder = 15.0,
                targetMax = 60.0,
                recOrderQty = 48.0,
                unitCostCents = 14_200L,
                locId = waterLoc.locationId,
                deptId = waterDept.departmentId,
                status = "LOW_STOCK",
                supplierCode = "SUP-WTR-02",
                supplierName = "AquaFlow Municipal Piping (Demo)",
                supplierPhone = "011-555-0188",
                leadDays = 4
            ),
            SeedItemSpec(
                code = "INV-ELC-LED",
                name = "75W Municipal Streetlight LED Luminaire (Demo)",
                description = "IP66 surge-protected municipal roadway LED luminaire assembly with NEMA photocell socket.",
                catCode = "ELECTRICAL_SPARES",
                unit = "units",
                qty = 0.0,
                minLevel = 4.0,
                reorder = 8.0,
                targetMax = 30.0,
                recOrderQty = 30.0,
                unitCostCents = 125_000L,
                locId = elecLoc.locationId,
                deptId = elecDept.departmentId,
                status = "OUT_OF_STOCK",
                supplierCode = "SUP-ELC-03",
                supplierName = "GridLite Public Lighting Co. (Demo)",
                supplierPhone = "011-555-0193",
                leadDays = 10
            ),
            SeedItemSpec(
                code = "INV-WTR-VALVE",
                name = "50mm Brass Gate Valve (Demo)",
                description = "PN16 isolation brass gate valve for municipal water meter chambers and service standpipes.",
                catCode = "WATER_PLUMBING",
                unit = "units",
                qty = 6.0,
                minLevel = 4.0,
                reorder = 10.0,
                targetMax = 35.0,
                recOrderQty = 29.0,
                unitCostCents = 38_500L,
                locId = waterLoc.locationId,
                deptId = waterDept.departmentId,
                status = "LOW_STOCK",
                supplierCode = "SUP-WTR-02",
                supplierName = "AquaFlow Municipal Piping (Demo)",
                supplierPhone = "011-555-0188",
                leadDays = 6
            ),
            SeedItemSpec(
                code = "INV-SFT-CONE",
                name = "750mm Reflective Traffic Safety Cone (Demo)",
                description = "High-visibility PVC road safety cone with dual reflective sleeves for field maintenance perimeters.",
                catCode = "SAFETY_PPE",
                unit = "units",
                qty = 65.0,
                minLevel = 15.0,
                reorder = 25.0,
                targetMax = 120.0,
                recOrderQty = 55.0,
                unitCostCents = 16_000L,
                locId = mainLoc.locationId,
                deptId = adminDept.departmentId,
                status = "ACTIVE",
                supplierCode = "SUP-SFT-04",
                supplierName = "CivicSafe Workzone Gear (Demo)",
                supplierPhone = "011-555-0162",
                leadDays = 3
            ),
            SeedItemSpec(
                code = "INV-GEN-GLOVES",
                name = "Heavy-Duty Waterproof Work Gloves (Demo)",
                description = "Reinforced nitrile-coated field safety gloves for sanitation, waste, and civil crews.",
                catCode = "SAFETY_PPE",
                unit = "pairs",
                qty = 40.0,
                minLevel = 12.0,
                reorder = 20.0,
                targetMax = 100.0,
                recOrderQty = 60.0,
                unitCostCents = 6_500L,
                locId = mainLoc.locationId,
                deptId = adminDept.departmentId,
                status = "ACTIVE",
                supplierCode = "SUP-SFT-04",
                supplierName = "CivicSafe Workzone Gear (Demo)",
                supplierPhone = "011-555-0162",
                leadDays = 3
            )
        )

        val defaultCat = catsByCode.values.first()
        specs.forEachIndexed { idx, spec ->
            val catId = catsByCode[spec.catCode]?.categoryId ?: defaultCat.categoryId
            val itemId = inventoryDao.insertItemIgnore(
                InventoryItemEntity(
                    itemCode = spec.code,
                    name = spec.name,
                    description = spec.description,
                    categoryId = catId,
                    unitOfMeasurement = spec.unit,
                    quantityOnHand = spec.qty,
                    reorderLevel = spec.reorder,
                    unitCostCents = spec.unitCostCents,
                    storageLocationId = spec.locId,
                    departmentId = spec.deptId,
                    itemStatus = spec.status,
                    isDemonstrationData = true,
                    createdAtEpochMillis = now - 30L * 86_400_000L,
                    updatedAtEpochMillis = now - 86_400_000L
                )
            )
            if (itemId > 0L) {
                inventoryDao.insertReorderLevelIgnore(
                    StockReorderLevelEntity(
                        itemId = itemId,
                        minimumLevel = spec.minLevel,
                        reorderPoint = spec.reorder,
                        targetMaxLevel = spec.targetMax,
                        recommendedReorderQty = spec.recOrderQty,
                        leadTimeDays = spec.leadDays,
                        autoFlagForProcurement = true,
                        updatedAtEpochMillis = now - 15L * 86_400_000L
                    )
                )
                inventoryDao.insertSupplierLinkIgnore(
                    StockSupplierLinkEntity(
                        itemId = itemId,
                        supplierCode = spec.supplierCode,
                        supplierName = spec.supplierName,
                        supplierSku = "${spec.supplierCode}-${spec.code}",
                        contactPhone = spec.supplierPhone,
                        contactEmail = "orders@${spec.supplierCode.lowercase(Locale.US)}.demo",
                        quotedUnitCostCents = spec.unitCostCents,
                        leadTimeDays = spec.leadDays,
                        isPreferred = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now - 30L * 86_400_000L
                    )
                )
                if (spec.qty > 0.0) {
                    val movId = inventoryDao.insertMovementIgnore(
                        StockMovementEntity(
                            movementReference = String.format(Locale.US, "MOV-DEMO-OPEN-%03d", idx + 1),
                            itemId = itemId,
                            movementType = "RECEIPT",
                            quantity = spec.qty,
                            quantityBefore = 0.0,
                            quantityAfter = spec.qty,
                            unitCostCents = spec.unitCostCents,
                            movementDateEpochDay = todayEpochDay - 14L,
                            recordedAtEpochMillis = now - 14L * 86_400_000L,
                            destinationLocationId = spec.locId,
                            reason = "Opening demonstration municipal store balance.",
                            notes = "Seeded local prototype baseline."
                        )
                    )
                    inventoryDao.insertAuditIgnore(
                        InventoryAuditEntity(
                            itemId = itemId,
                            movementId = movId.takeIf { it > 0L },
                            actionType = "OPENING_BALANCE",
                            previousQuantity = 0.0,
                            newQuantity = spec.qty,
                            actorRoleCode = "SYSTEM_SEED",
                            summary = "Seeded ${spec.code} (${spec.name}) with opening balance ${spec.qty} ${spec.unit} (Demo).",
                            createdAtEpochMillis = now - 14L * 86_400_000L
                        )
                    )
                }
            }
        }
    }

    private suspend fun seedProjectsFoundationIfNeeded(now: Long) {
        val projectDao = database.projectDao()
        if (projectDao.countProjects() > 0) return

        val allUsers = database.userDao().getAllUsersWithRoles()
        if (allUsers.isEmpty()) return

        val departments = database.departmentDao().getActiveDepartments()
        if (departments.isEmpty()) return

        val managerUser = allUsers.firstOrNull { user ->
            user.roles.any { it.roleCode == UserRoleType.PROJECT_MANAGER.roleCode }
        } ?: allUsers.firstOrNull { user ->
            user.roles.any {
                it.roleCode == UserRoleType.DEPARTMENT_MANAGER.roleCode ||
                    it.roleCode == UserRoleType.ADMINISTRATOR.roleCode
            }
        } ?: allUsers.first()

        val supervisorUser = allUsers.firstOrNull { user ->
            user.roles.any {
                it.roleCode == UserRoleType.SUPERVISOR.roleCode ||
                    it.roleCode == UserRoleType.TECHNICIAN.roleCode
            }
        } ?: managerUser

        val financeUser = allUsers.firstOrNull { user ->
            user.roles.any { it.roleCode == UserRoleType.FINANCE_OFFICER.roleCode }
        } ?: managerUser

        val roadsDept = departments.firstOrNull { it.departmentCode == "ROADS_TRANSPORT" } ?: departments.first()
        val waterDept = departments.firstOrNull { it.departmentCode == "WATER_SANITATION" } ?: departments.first()
        val elecDept = departments.firstOrNull { it.departmentCode == "ELECTRICITY_ENERGY" } ?: departments.first()
        val facilitiesDept = departments.firstOrNull { it.departmentCode == "PUBLIC_FACILITIES" } ?: departments.first()

        val wards = database.gisAssetDao().getActiveWards()
        val suburbs = database.gisAssetDao().getActiveSuburbsWithWard()
        val ward1 = wards.firstOrNull()
        val suburb1 = suburbs.firstOrNull { it.suburb.wardId == ward1?.wardId }?.suburb ?: suburbs.firstOrNull()?.suburb
        val ward2 = wards.getOrNull(1) ?: ward1
        val suburb2 = suburbs.firstOrNull { it.suburb.wardId == ward2?.wardId }?.suburb ?: suburb1

        val todayEpochDay = LocalDate.now().toEpochDay()
        val financeDao = database.financeDao()

        // 1. Active & Published Roads Rehabilitation Project
        val p1Id = projectDao.insertProjectIgnore(
            MunicipalProjectEntity(
                projectReference = "PRJ-DEMO-001",
                title = "Elm Street & Civic Corridor Resurfacing (Demo)",
                description = "Full asphalt overlay, stormwater kerb inlet upgrades, and pedestrian crosswalk markings along the Civic Precinct arterial road.",
                objectives = "Eliminate chronic pothole corridors, improve stormwater runoff capacity by 35%, and restore safe bus lane markings.",
                departmentId = roadsDept.departmentId,
                projectManagerUserId = managerUser.user.userId,
                locationSummary = "Elm Street between Civic Boulevard and Market Square",
                wardId = ward1?.wardId,
                suburbId = suburb1?.suburbId,
                startDateEpochDay = todayEpochDay - 60L,
                plannedCompletionEpochDay = todayEpochDay + 60L,
                approvedBudgetCents = 420_000_000L, // R 4,200,000.00
                allocatedBudgetCents = 380_000_000L, // R 3,800,000.00
                status = "ACTIVE",
                progressPercentage = 55,
                isPublishedToCitizens = true,
                publicSummary = "Resurfacing 2.8 km of Elm Street with new stormwater inlets and pedestrian crossings.",
                publicLocationLabel = "Elm Street Corridor · ${ward1?.wardName ?: "Central Ward"}",
                isDemonstrationData = true,
                createdByUserId = managerUser.user.userId,
                createdAtEpochMillis = now - 60L * 86_400_000L,
                updatedAtEpochMillis = now - 2L * 86_400_000L
            )
        )
        if (p1Id > 0L) {
            val ph1 = projectDao.insertPhaseIgnore(
                ProjectPhaseEntity(
                    projectId = p1Id,
                    phaseOrder = 1,
                    phaseName = "Phase 1: Milling & Stormwater Kerb Prep",
                    objectives = "Mill worn surface and replace damaged stormwater inlets.",
                    deliverables = "Milled base layer & 14 new kerb inlets.",
                    startDateEpochDay = todayEpochDay - 60L,
                    plannedEndEpochDay = todayEpochDay - 20L,
                    actualEndEpochDay = todayEpochDay - 18L,
                    status = "COMPLETED",
                    dependencyNote = "Initial mobilization complete",
                    createdAtEpochMillis = now - 60L * 86_400_000L,
                    updatedAtEpochMillis = now - 18L * 86_400_000L
                )
            )
            val ph2 = projectDao.insertPhaseIgnore(
                ProjectPhaseEntity(
                    projectId = p1Id,
                    phaseOrder = 2,
                    phaseName = "Phase 2: Hot-Mix Asphalt Overlay & Markings",
                    objectives = "Apply 50mm asphalt wearing course and thermoplastic road markings.",
                    deliverables = "Compacted 2.8 km carriageway and signage.",
                    startDateEpochDay = todayEpochDay - 17L,
                    plannedEndEpochDay = todayEpochDay + 60L,
                    status = "IN_PROGRESS",
                    dependencyNote = "Depends on Phase 1 kerb inlet sign-off",
                    createdAtEpochMillis = now - 17L * 86_400_000L,
                    updatedAtEpochMillis = now - 2L * 86_400_000L
                )
            )
            val act1Id = projectDao.insertActivityIgnore(
                ProjectActivityEntity(
                    projectId = p1Id,
                    phaseId = ph1,
                    activityCode = "ACT-101",
                    title = "Kerb Inlet Excavation & Concrete Pour",
                    deliverable = "14 precast kerb inlet chambers cured",
                    responsibleUserId = supervisorUser.user.userId,
                    startDateEpochDay = todayEpochDay - 55L,
                    dueDateEpochDay = todayEpochDay - 22L,
                    completedDateEpochDay = todayEpochDay - 20L,
                    status = "COMPLETED",
                    createdAtEpochMillis = now - 55L * 86_400_000L,
                    updatedAtEpochMillis = now - 20L * 86_400_000L
                )
            )
            projectDao.insertActivityIgnore(
                ProjectActivityEntity(
                    projectId = p1Id,
                    phaseId = ph2,
                    activityCode = "ACT-201",
                    title = "Asphalt Wearing Course Laying (Eastbound)",
                    deliverable = "1.4 km compacted asphalt layer passing density tests",
                    responsibleUserId = supervisorUser.user.userId,
                    dependsOnActivityId = act1Id.takeIf { it > 0L },
                    startDateEpochDay = todayEpochDay - 15L,
                    dueDateEpochDay = todayEpochDay + 20L,
                    status = "IN_PROGRESS",
                    createdAtEpochMillis = now - 15L * 86_400_000L,
                    updatedAtEpochMillis = now - 2L * 86_400_000L
                )
            )
            projectDao.insertMilestoneIgnore(
                ProjectMilestoneEntity(
                    projectId = p1Id,
                    phaseId = ph1,
                    title = "Stormwater Kerb Upgrades Signed Off",
                    deliverable = "Civil inspector certificate for all 14 inlets",
                    targetDateEpochDay = todayEpochDay - 20L,
                    completedDateEpochDay = todayEpochDay - 18L,
                    responsibleUserId = managerUser.user.userId,
                    status = "ACHIEVED",
                    isPublicVisible = true,
                    verificationNotes = "Passed pressure & flow clearance check.",
                    createdAtEpochMillis = now - 55L * 86_400_000L,
                    updatedAtEpochMillis = now - 18L * 86_400_000L
                )
            )
            projectDao.insertMilestoneIgnore(
                ProjectMilestoneEntity(
                    projectId = p1Id,
                    phaseId = ph2,
                    title = "Full Eastbound Lane Reopened",
                    deliverable = "Safety signage & reflective lane studs certified",
                    targetDateEpochDay = todayEpochDay + 25L,
                    responsibleUserId = supervisorUser.user.userId,
                    status = "IN_PROGRESS",
                    isPublicVisible = true,
                    createdAtEpochMillis = now - 15L * 86_400_000L,
                    updatedAtEpochMillis = now - 2L * 86_400_000L
                )
            )
            projectDao.insertProgressUpdateIgnore(
                ProjectProgressUpdateEntity(
                    projectId = p1Id,
                    recordedByUserId = supervisorUser.user.userId,
                    previousProgressPercentage = 35,
                    newProgressPercentage = 55,
                    summary = "Completed stormwater kerb inlet tying-in and laid first 1.2 km of eastbound binder course (Demo).",
                    challengesOrDelays = "Morning school-zone traffic required staggered stop-and-go control.",
                    correctiveAction = "Shifted haulage deliveries outside 07:00–08:30 peak window.",
                    delayDaysReported = 0,
                    isSignificantUpdate = true,
                    hasEvidenceAttached = false,
                    isPublicVisible = true,
                    recordedAtEpochMillis = now - 2L * 86_400_000L
                )
            )
            projectDao.insertRiskIgnore(
                ProjectRiskEntity(
                    projectId = p1Id,
                    title = "Rainy-day Asphalt Paving Window",
                    description = "Heavy afternoon thunderstorms can halt hot-mix laying if sub-base moisture exceeds spec.",
                    severity = "MEDIUM",
                    likelihood = "MEDIUM",
                    mitigationPlan = "Stage tack-coat spraying in 300m segments with tarpaulin standby.",
                    ownerUserId = supervisorUser.user.userId,
                    status = "MITIGATING",
                    identifiedEpochDay = todayEpochDay - 25L,
                    createdAtEpochMillis = now - 25L * 86_400_000L,
                    updatedAtEpochMillis = now - 2L * 86_400_000L
                )
            )
            val b1Id = projectDao.insertBudgetIgnore(
                ProjectBudgetEntity(
                    projectId = p1Id,
                    fiscalYear = "2025/2026",
                    fundingSource = "Municipal Infrastructure Grant (MIG)",
                    costCentreCode = "CC-RDS-4410",
                    approvedAmountCents = 420_000_000L,
                    allocatedAmountCents = 380_000_000L,
                    notes = "Approved council capex allocation for Elm Street arterial upgrade (Demo).",
                    approvedByUserId = financeUser.user.userId,
                    approvedAtEpochMillis = now - 60L * 86_400_000L,
                    updatedAtEpochMillis = now - 60L * 86_400_000L
                )
            )
            val audit1 = financeDao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = "PROJECT_EXPENDITURE",
                    entityId = p1Id,
                    action = "RECORD_PROJECT_EXPENDITURE",
                    actorUserId = financeUser.user.userId,
                    actorRoleCode = UserRoleType.FINANCE_OFFICER.roleCode,
                    summary = "Recorded PRJ-EXP-DEMO-101 (R 1,450,000.00) on PRJ-DEMO-001",
                    details = "Contractor claim #1 for milling & kerb inlets (Demo)",
                    createdAtEpochMillis = now - 16L * 86_400_000L
                )
            )
            projectDao.insertExpenditureIgnore(
                ProjectExpenditureEntity(
                    projectId = p1Id,
                    budgetId = b1Id.takeIf { it > 0L },
                    expenditureReference = "PRJ-EXP-DEMO-101",
                    category = "CONTRACTOR_CLAIM",
                    description = "Progress Certificate #1: Road milling and 14 kerb inlets (Demo)",
                    vendorOrPayee = "CivicTar Civil Engineering (Demo)",
                    amountCents = 145_000_000L,
                    incurredEpochDay = todayEpochDay - 16L,
                    recordedByUserId = financeUser.user.userId,
                    financeAuditId = audit1.takeIf { it > 0L },
                    linkedFinanceReference = "FIN-AUD-$audit1",
                    approvalNotes = "Verified by municipal roads engineer.",
                    recordedAtEpochMillis = now - 16L * 86_400_000L
                )
            )
            projectDao.insertAttachmentIgnore(
                ProjectAttachmentEntity(
                    projectId = p1Id,
                    attachmentCategory = "CONTRACT_CONFIDENTIAL",
                    title = "Signed Tender SLA & Pricing Schedule (Confidential Demo)",
                    fileName = "PRJ-DEMO-001-Tender-SLA.pdf",
                    relativeStoragePath = "project_attachments/demo_confidential_sla_001.pdf",
                    mimeType = "application/pdf",
                    fileSizeBytes = 248_000L,
                    isConfidential = true,
                    isPublicVisible = false,
                    uploadedByUserId = managerUser.user.userId,
                    uploadedAtEpochMillis = now - 58L * 86_400_000L
                )
            )
            projectDao.insertAssignmentIgnore(
                ProjectAssignmentEntity(
                    projectId = p1Id,
                    employeeUserId = managerUser.user.userId,
                    projectRole = "PROJECT_MANAGER",
                    responsibilities = "Overall schedule, contractor certificates, and ward liaison.",
                    isActive = true,
                    assignedByUserId = managerUser.user.userId,
                    assignedEpochDay = todayEpochDay - 60L,
                    createdAtEpochMillis = now - 60L * 86_400_000L
                )
            )
        }

        // 2. Delayed & Published Water Main Replacement (Needs Attention + High Open Risk + Missed Milestone)
        val p2Id = projectDao.insertProjectIgnore(
            MunicipalProjectEntity(
                projectReference = "PRJ-DEMO-002",
                title = "Northgate High-Pressure Water Main Replacement (Demo)",
                description = "Replace 1.6 km of ageing asbestos-cement 250mm distribution main with HDPE Class 16 pipework and isolation chambers.",
                objectives = "Eliminate recurring burst mains in Northgate and stabilize residential pressure above 3.2 bar.",
                departmentId = waterDept.departmentId,
                projectManagerUserId = managerUser.user.userId,
                locationSummary = "Main Road East, Northgate Reservoir Feeder Line",
                wardId = ward2?.wardId,
                suburbId = suburb2?.suburbId,
                startDateEpochDay = todayEpochDay - 95L,
                plannedCompletionEpochDay = todayEpochDay - 5L, // Past planned completion!
                approvedBudgetCents = 285_000_000L, // R 2,850,000.00
                allocatedBudgetCents = 265_000_000L,
                status = "DELAYED",
                progressPercentage = 68,
                isPublishedToCitizens = true,
                publicSummary = "Replacing ageing water trunk pipes along Main Road East to reduce supply interruptions.",
                publicLocationLabel = "Northgate Feeder Corridor · ${ward2?.wardName ?: "North Ward"}",
                isDemonstrationData = true,
                createdByUserId = managerUser.user.userId,
                createdAtEpochMillis = now - 95L * 86_400_000L,
                updatedAtEpochMillis = now - 1L * 86_400_000L
            )
        )
        if (p2Id > 0L) {
            val ph21 = projectDao.insertPhaseIgnore(
                ProjectPhaseEntity(
                    projectId = p2Id,
                    phaseOrder = 1,
                    phaseName = "Trenching & HDPE Pipe Fusion",
                    objectives = "Excavate pipe trench and butt-weld 1.6 km HDPE trunk main.",
                    deliverables = "1.6 km fused pipeline & pressure-test log",
                    startDateEpochDay = todayEpochDay - 90L,
                    plannedEndEpochDay = todayEpochDay - 15L,
                    status = "DELAYED",
                    dependencyNote = "Delayed by unmapped telco fibre duct crossing.",
                    createdAtEpochMillis = now - 90L * 86_400_000L,
                    updatedAtEpochMillis = now - 1L * 86_400_000L
                )
            )
            projectDao.insertMilestoneIgnore(
                ProjectMilestoneEntity(
                    projectId = p2Id,
                    phaseId = ph21,
                    title = "Hydrostatic Pressure Test Certification",
                    deliverable = "24-hour 12 bar hold test with zero leakage",
                    targetDateEpochDay = todayEpochDay - 12L,
                    responsibleUserId = supervisorUser.user.userId,
                    status = "MISSED",
                    isPublicVisible = true,
                    verificationNotes = "Rescheduled pending valve chamber concrete curing.",
                    createdAtEpochMillis = now - 60L * 86_400_000L,
                    updatedAtEpochMillis = now - 3L * 86_400_000L
                )
            )
            projectDao.insertProgressUpdateIgnore(
                ProjectProgressUpdateEntity(
                    projectId = p2Id,
                    recordedByUserId = managerUser.user.userId,
                    previousProgressPercentage = 55,
                    newProgressPercentage = 68,
                    summary = "Completed bypass valve relocation around unmapped telecom duct at Station 1+150 (Demo).",
                    challengesOrDelays = "Uncharted fibre-optic duct required hand excavation and utility wayleave clearance.",
                    correctiveAction = "Added second trenching crew on weekends and fast-tracked pressure-test chamber.",
                    delayDaysReported = 14,
                    isSignificantUpdate = true,
                    hasEvidenceAttached = false,
                    isPublicVisible = true,
                    recordedAtEpochMillis = now - 1L * 86_400_000L
                )
            )
            projectDao.insertRiskIgnore(
                ProjectRiskEntity(
                    projectId = p2Id,
                    title = "Unmapped Underground Services Crossing",
                    description = "Legacy service drawings omit shallow MV cable and fibre conduits along Station 1+200.",
                    severity = "HIGH",
                    likelihood = "HIGH",
                    mitigationPlan = "Deploy ground-penetrating radar scanning ahead of mechanical excavator.",
                    correctiveAction = "Hand-digging trial pits 50m ahead of trencher.",
                    ownerUserId = managerUser.user.userId,
                    status = "ESCALATED",
                    identifiedEpochDay = todayEpochDay - 20L,
                    createdAtEpochMillis = now - 20L * 86_400_000L,
                    updatedAtEpochMillis = now - 1L * 86_400_000L
                )
            )
            val b2Id = projectDao.insertBudgetIgnore(
                ProjectBudgetEntity(
                    projectId = p2Id,
                    fiscalYear = "2025/2026",
                    fundingSource = "Water Services Infrastructure Grant (WSIG)",
                    costCentreCode = "CC-WTR-2208",
                    approvedAmountCents = 285_000_000L,
                    allocatedAmountCents = 265_000_000L,
                    notes = "Ring-fenced trunk water replacement capex (Demo).",
                    approvedByUserId = financeUser.user.userId,
                    approvedAtEpochMillis = now - 95L * 86_400_000L,
                    updatedAtEpochMillis = now - 95L * 86_400_000L
                )
            )
            val audit2 = financeDao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = "PROJECT_EXPENDITURE",
                    entityId = p2Id,
                    action = "RECORD_PROJECT_EXPENDITURE",
                    actorUserId = financeUser.user.userId,
                    actorRoleCode = UserRoleType.FINANCE_OFFICER.roleCode,
                    summary = "Recorded PRJ-EXP-DEMO-201 (R 1,720,000.00) on PRJ-DEMO-002",
                    details = "HDPE pipe supply & isolation valves batch delivery (Demo)",
                    createdAtEpochMillis = now - 30L * 86_400_000L
                )
            )
            projectDao.insertExpenditureIgnore(
                ProjectExpenditureEntity(
                    projectId = p2Id,
                    budgetId = b2Id.takeIf { it > 0L },
                    expenditureReference = "PRJ-EXP-DEMO-201",
                    category = "MATERIALS",
                    description = "HDPE 250mm Class 16 pipework and flanged gate valves (Demo)",
                    vendorOrPayee = "AquaFlow Municipal Piping (Demo)",
                    amountCents = 172_000_000L,
                    incurredEpochDay = todayEpochDay - 30L,
                    recordedByUserId = financeUser.user.userId,
                    financeAuditId = audit2.takeIf { it > 0L },
                    linkedFinanceReference = "FIN-AUD-$audit2",
                    approvalNotes = "Verified against depot delivery note #WTR-882.",
                    recordedAtEpochMillis = now - 30L * 86_400_000L
                )
            )
        }

        // 3. Planned Internal Substation Transformer Project (Not yet published to citizens)
        val p3Id = projectDao.insertProjectIgnore(
            MunicipalProjectEntity(
                projectReference = "PRJ-DEMO-003",
                title = "South Industrial Mini-Substation Transformer Upgrade (Demo)",
                description = "Replace 11kV/400V 500kVA oil-cooled mini-substation unit and upgrade feeder protection relays.",
                objectives = "Provide N-1 redundancy for the industrial zone pump station and reduce outage turnaround times.",
                departmentId = elecDept.departmentId,
                projectManagerUserId = managerUser.user.userId,
                locationSummary = "Erf 412, Industrial Park Substation Site B",
                wardId = ward1?.wardId,
                suburbId = suburb1?.suburbId,
                startDateEpochDay = todayEpochDay + 14L,
                plannedCompletionEpochDay = todayEpochDay + 110L,
                approvedBudgetCents = 195_000_000L, // R 1,950,000.00
                allocatedBudgetCents = 120_000_000L,
                status = "PLANNED",
                progressPercentage = 0,
                isPublishedToCitizens = false,
                isDemonstrationData = true,
                createdByUserId = managerUser.user.userId,
                createdAtEpochMillis = now - 10L * 86_400_000L,
                updatedAtEpochMillis = now - 10L * 86_400_000L
            )
        )
        if (p3Id > 0L) {
            projectDao.insertBudgetIgnore(
                ProjectBudgetEntity(
                    projectId = p3Id,
                    fiscalYear = "2025/2026",
                    fundingSource = "Internal Electricity Capex Reserve",
                    costCentreCode = "CC-ELC-3102",
                    approvedAmountCents = 195_000_000L,
                    allocatedAmountCents = 120_000_000L,
                    notes = "Initial tranche released for switchgear tender (Demo).",
                    approvedByUserId = financeUser.user.userId,
                    approvedAtEpochMillis = now - 10L * 86_400_000L,
                    updatedAtEpochMillis = now - 10L * 86_400_000L
                )
            )
            projectDao.insertPhaseIgnore(
                ProjectPhaseEntity(
                    projectId = p3Id,
                    phaseOrder = 1,
                    phaseName = "Switchgear Procurement & Plinth Civil Works",
                    objectives = "Order 500kVA unit and cast concrete plinth.",
                    deliverables = "Factory acceptance certificate and cured plinth.",
                    startDateEpochDay = todayEpochDay + 14L,
                    plannedEndEpochDay = todayEpochDay + 55L,
                    status = "PLANNED",
                    createdAtEpochMillis = now - 10L * 86_400_000L,
                    updatedAtEpochMillis = now - 10L * 86_400_000L
                )
            )
        }

        // 4. Completed & Published Public Facility Solar Backup Project
        val p4Id = projectDao.insertProjectIgnore(
            MunicipalProjectEntity(
                projectReference = "PRJ-DEMO-004",
                title = "Community Hall & Library Solar Backup Installation (Demo)",
                description = "Installed 40kWp rooftop solar PV array with 80kWh LFP battery inverter backup for uninterrupted community services.",
                objectives = "Keep municipal customer helpdesk, Wi-Fi hub, and community hall lighting operational during grid interruptions.",
                departmentId = facilitiesDept.departmentId,
                projectManagerUserId = managerUser.user.userId,
                locationSummary = "Civic Community Hall & Public Library",
                wardId = ward1?.wardId,
                suburbId = suburb1?.suburbId,
                startDateEpochDay = todayEpochDay - 140L,
                plannedCompletionEpochDay = todayEpochDay - 20L,
                actualCompletionEpochDay = todayEpochDay - 22L,
                approvedBudgetCents = 148_000_000L, // R 1,480,000.00
                allocatedBudgetCents = 148_000_000L,
                status = "COMPLETED",
                progressPercentage = 100,
                isPublishedToCitizens = true,
                publicSummary = "Solar PV and battery backup commissioned at Civic Community Hall & Library (100% complete).",
                publicLocationLabel = "Civic Community Precinct · ${ward1?.wardName ?: "Central Ward"}",
                isDemonstrationData = true,
                createdByUserId = managerUser.user.userId,
                createdAtEpochMillis = now - 140L * 86_400_000L,
                updatedAtEpochMillis = now - 22L * 86_400_000L
            )
        )
        if (p4Id > 0L) {
            val b4Id = projectDao.insertBudgetIgnore(
                ProjectBudgetEntity(
                    projectId = p4Id,
                    fiscalYear = "2025/2026",
                    fundingSource = "Energy Efficiency Demand Side Grant",
                    costCentreCode = "CC-FAC-1120",
                    approvedAmountCents = 148_000_000L,
                    allocatedAmountCents = 148_000_000L,
                    notes = "Completed within approved capex budget (Demo).",
                    approvedByUserId = financeUser.user.userId,
                    approvedAtEpochMillis = now - 140L * 86_400_000L,
                    updatedAtEpochMillis = now - 22L * 86_400_000L
                )
            )
            val audit4 = financeDao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = "PROJECT_EXPENDITURE",
                    entityId = p4Id,
                    action = "RECORD_PROJECT_EXPENDITURE",
                    actorUserId = financeUser.user.userId,
                    actorRoleCode = UserRoleType.FINANCE_OFFICER.roleCode,
                    summary = "Recorded final closeout PRJ-EXP-DEMO-401 (R 1,412,500.00) on PRJ-DEMO-004",
                    details = "Final turnkey solar PV & LFP battery commissioning certificate (Demo)",
                    createdAtEpochMillis = now - 22L * 86_400_000L
                )
            )
            projectDao.insertExpenditureIgnore(
                ProjectExpenditureEntity(
                    projectId = p4Id,
                    budgetId = b4Id.takeIf { it > 0L },
                    expenditureReference = "PRJ-EXP-DEMO-401",
                    category = "CONTRACTOR_CLAIM",
                    description = "Turnkey solar PV installation & CoC commissioning certificate (Demo)",
                    vendorOrPayee = "SunCivic Renewables (Demo)",
                    amountCents = 141_250_000L,
                    incurredEpochDay = todayEpochDay - 22L,
                    recordedByUserId = financeUser.user.userId,
                    financeAuditId = audit4.takeIf { it > 0L },
                    linkedFinanceReference = "FIN-AUD-$audit4",
                    approvalNotes = "Project closed under budget by R 67,500.00.",
                    recordedAtEpochMillis = now - 22L * 86_400_000L
                )
            )
            projectDao.insertMilestoneIgnore(
                ProjectMilestoneEntity(
                    projectId = p4Id,
                    title = "Electrical CoC & Final Handover",
                    deliverable = "Signed SANS 10142-1 Certificate of Compliance",
                    targetDateEpochDay = todayEpochDay - 20L,
                    completedDateEpochDay = todayEpochDay - 22L,
                    responsibleUserId = managerUser.user.userId,
                    status = "ACHIEVED",
                    isPublicVisible = true,
                    verificationNotes = "Handed over to Facilities operations team.",
                    createdAtEpochMillis = now - 100L * 86_400_000L,
                    updatedAtEpochMillis = now - 22L * 86_400_000L
                )
            )
            projectDao.insertProgressUpdateIgnore(
                ProjectProgressUpdateEntity(
                    projectId = p4Id,
                    recordedByUserId = managerUser.user.userId,
                    previousProgressPercentage = 85,
                    newProgressPercentage = 100,
                    summary = "Completed load-shedding failover acceptance test and issued final electrical CoC (Demo).",
                    delayDaysReported = 0,
                    isSignificantUpdate = true,
                    hasEvidenceAttached = false,
                    isPublicVisible = true,
                    recordedAtEpochMillis = now - 22L * 86_400_000L
                )
            )
        }
    }

    private suspend fun seedProcurementFoundationIfNeeded(now: Long) {
        val procurementDao = database.procurementDao()
        if (procurementDao.getSupplierCount() > 0) return

        val allUsers = database.userDao().getAllUsersWithRoles()
        if (allUsers.isEmpty()) return

        val departments = database.departmentDao().getActiveDepartments()
        if (departments.isEmpty()) return

        val procurementOfficer = allUsers.firstOrNull { u ->
            u.roles.any { it.roleCode == UserRoleType.PROCUREMENT_OFFICER.roleCode }
        } ?: allUsers.firstOrNull { u ->
            u.roles.any {
                it.roleCode == UserRoleType.ADMINISTRATOR.roleCode ||
                    it.roleCode == UserRoleType.DEPARTMENT_MANAGER.roleCode
            }
        } ?: allUsers.first()

        val storesUser = allUsers.firstOrNull { u ->
            u.roles.any { it.roleCode == UserRoleType.STORES_OFFICER.roleCode }
        } ?: procurementOfficer

        val financeUser = allUsers.firstOrNull { u ->
            u.roles.any { it.roleCode == UserRoleType.FINANCE_OFFICER.roleCode }
        } ?: procurementOfficer

        val managerUser = allUsers.firstOrNull { u ->
            u.roles.any {
                it.roleCode == UserRoleType.DEPARTMENT_MANAGER.roleCode ||
                    it.roleCode == UserRoleType.ADMINISTRATOR.roleCode
            }
        } ?: allUsers.lastOrNull() ?: procurementOfficer

        val waterDept = departments.firstOrNull { it.departmentCode == "WATER_SANITATION" } ?: departments.first()
        val roadsDept = departments.firstOrNull { it.departmentCode == "ROADS_TRANSPORT" } ?: departments.first()
        val elecDept = departments.firstOrNull { it.departmentCode == "ELECTRICITY" } ?: departments.first()
        val todayEpochDay = LocalDate.now().toEpochDay()
        val inventoryItems = database.inventoryDao().getAllItems()
        val waterPipeItem = inventoryItems.firstOrNull { it.itemCode.contains("WTR", ignoreCase = true) || it.name.contains("Pipe", ignoreCase = true) }
            ?: inventoryItems.firstOrNull()
        val elecItem = inventoryItems.firstOrNull { it.itemCode.contains("ELC", ignoreCase = true) || it.name.contains("Cable", ignoreCase = true) || it.name.contains("Lamp", ignoreCase = true) }
            ?: inventoryItems.getOrNull(1) ?: waterPipeItem

        // 1. Seed Suppliers (Demo)
        val sup1Id = procurementDao.insertSupplierIgnore(
            SupplierEntity(
                supplierCode = "SUP-DEMO-001",
                name = "AquaFlow Municipal Piping (Demo)",
                category = "WATER_PLUMBING",
                status = "ACTIVE",
                contactPerson = "Thabo Mokoena",
                phone = "011-555-0141",
                email = "tenders@aquaflow-demo.local",
                physicalAddress = "14 Hydrant Industrial Park, Northgate",
                postalAddress = "PO Box 412, Civic Central",
                registrationNumber = "2016/441892/07",
                taxVatNumber = "4920188731",
                csdNumber = "MAAA0081429",
                bbbeeLevel = "Level 1 Contributor",
                bankReferenceMasked = "FNB Cheque ****4821",
                complianceNotes = "CSD & Tax Clearance verified for FY 2025/2026 (Demo).",
                isDemonstrationData = true,
                createdByUserId = procurementOfficer.user.userId,
                createdAtEpochMillis = now - 90L * 86_400_000L,
                updatedAtEpochMillis = now - 10L * 86_400_000L
            )
        )
        val sup2Id = procurementDao.insertSupplierIgnore(
            SupplierEntity(
                supplierCode = "SUP-DEMO-002",
                name = "CivicTar Civil & Roads Supply (Demo)",
                category = "CIVIL_ROADS",
                status = "ACTIVE",
                contactPerson = "Lindiwe Khumalo",
                phone = "011-555-0188",
                email = "quotes@civictar-demo.local",
                physicalAddress = "88 Quarry Access Road, East Works",
                postalAddress = "PO Box 902, East Works",
                registrationNumber = "2018/210945/07",
                taxVatNumber = "4180229044",
                csdNumber = "MAAA0094511",
                bbbeeLevel = "Level 2 Contributor",
                bankReferenceMasked = "Standard Bank ****9910",
                complianceNotes = "Approved cold-mix asphalt & aggregates vendor (Demo).",
                isDemonstrationData = true,
                createdByUserId = procurementOfficer.user.userId,
                createdAtEpochMillis = now - 85L * 86_400_000L,
                updatedAtEpochMillis = now - 8L * 86_400_000L
            )
        )
        val sup3Id = procurementDao.insertSupplierIgnore(
            SupplierEntity(
                supplierCode = "SUP-DEMO-003",
                name = "VoltGrid Switchgear & Lighting (Demo)",
                category = "ELECTRICAL_ENERGY",
                status = "ACTIVE",
                contactPerson = "Deon van der Merwe",
                phone = "011-555-0193",
                email = "sales@voltgrid-demo.local",
                physicalAddress = "27 Edison Crescent, South Industrial",
                postalAddress = null,
                registrationNumber = "2014/109388/07",
                taxVatNumber = "4450177620",
                csdNumber = "MAAA0062304",
                bbbeeLevel = "Level 1 Contributor",
                bankReferenceMasked = "Nedbank ****3104",
                complianceNotes = "SABS certified municipal streetlight & MV supplier (Demo).",
                isDemonstrationData = true,
                createdByUserId = procurementOfficer.user.userId,
                createdAtEpochMillis = now - 70L * 86_400_000L,
                updatedAtEpochMillis = now - 5L * 86_400_000L
            )
        )
        val sup4Id = procurementDao.insertSupplierIgnore(
            SupplierEntity(
                supplierCode = "SUP-DEMO-004",
                name = "MetroQuick Bargain Hardware (Demo)",
                category = "GENERAL_HARDWARE",
                status = "PENDING_VERIFICATION",
                contactPerson = "Rohan Naidoo",
                phone = "011-555-0211",
                email = "bids@metroquick-demo.local",
                physicalAddress = "5 Depot Lane, Market Ward",
                postalAddress = null,
                registrationNumber = "2023/772011/07",
                taxVatNumber = "PENDING-SARS-PIN",
                csdNumber = "MAAA0140992",
                bbbeeLevel = "Level 4 Contributor",
                bankReferenceMasked = "ABSA ****7740",
                complianceNotes = "Awaiting valid SARS Tax Clearance PIN verification before award eligibility (Demo).",
                isDemonstrationData = true,
                createdByUserId = procurementOfficer.user.userId,
                createdAtEpochMillis = now - 15L * 86_400_000L,
                updatedAtEpochMillis = now - 2L * 86_400_000L
            )
        )

        if (sup1Id > 0L) {
            procurementDao.insertSupplierDocumentIgnore(
                SupplierDocumentEntity(
                    supplierId = sup1Id,
                    documentType = "TAX_CLEARANCE",
                    title = "SARS Tax Compliance PIN Certificate (Demo)",
                    fileName = "SUP-DEMO-001-Tax-Clearance.pdf",
                    relativeStoragePath = "procurement_documents/demo_tax_sup1.pdf",
                    mimeType = "application/pdf",
                    fileSizeBytes = 142_000L,
                    expiryEpochDay = todayEpochDay + 210L,
                    isVerified = true,
                    isConfidential = true,
                    uploadedByUserId = procurementOfficer.user.userId,
                    uploadedAtEpochMillis = now - 60L * 86_400_000L
                )
            )
            procurementDao.insertSupplierDocumentIgnore(
                SupplierDocumentEntity(
                    supplierId = sup1Id,
                    documentType = "CSD_REPORT",
                    title = "National Treasury CSD Registration Report (Demo)",
                    fileName = "SUP-DEMO-001-CSD.pdf",
                    relativeStoragePath = "procurement_documents/demo_csd_sup1.pdf",
                    mimeType = "application/pdf",
                    fileSizeBytes = 198_400L,
                    expiryEpochDay = todayEpochDay + 180L,
                    isVerified = true,
                    isConfidential = true,
                    uploadedByUserId = procurementOfficer.user.userId,
                    uploadedAtEpochMillis = now - 60L * 86_400_000L
                )
            )
        }
        if (sup3Id > 0L) {
            procurementDao.insertSupplierDocumentIgnore(
                SupplierDocumentEntity(
                    supplierId = sup3Id,
                    documentType = "BBBEE_CERT",
                    title = "Verified B-BBEE Affidavit & SANS 475 Certificate (Demo)",
                    fileName = "SUP-DEMO-003-BBBEE.pdf",
                    relativeStoragePath = "procurement_documents/demo_bbbee_sup3.pdf",
                    mimeType = "application/pdf",
                    fileSizeBytes = 165_000L,
                    expiryEpochDay = todayEpochDay + 240L,
                    isVerified = true,
                    isConfidential = true,
                    uploadedByUserId = procurementOfficer.user.userId,
                    uploadedAtEpochMillis = now - 45L * 86_400_000L
                )
            )
        }

        val reviewerUser = if (managerUser.user.userId != storesUser.user.userId) managerUser else financeUser

        // 2. PRQ-DEMO-001: PARTIALLY_DELIVERED with active Purchase Order & 1 Partial Goods Receipt
        val req1Id = procurementDao.insertRequestIgnore(
            ProcurementRequestEntity(
                requestReference = "PRQ-DEMO-001",
                departmentId = waterDept.departmentId,
                requestedByUserId = storesUser.user.userId,
                title = "Water Distribution HDPE Pipes & Couplers Replenishment (Demo)",
                description = "Emergency restocking of high-pressure HDPE pipes and brass isolation valves for Northgate leak response teams.",
                motivation = "Stores balance dropped below reorder threshold following winter burst-main callouts (Demo).",
                requiredDateEpochDay = todayEpochDay + 7L,
                estimatedTotalCents = 4_850_000L, // R 48,500.00
                workflowStatus = "PARTIALLY_DELIVERED",
                linkedReorderItemIdsCsv = waterPipeItem?.itemId?.toString(),
                awardedSupplierId = sup1Id.takeIf { it > 0L },
                awardJustification = "AquaFlow scored highest weighted total (91.5/100) with verified SARS Tax & SABS pipe pressure certification.",
                isDemonstrationData = true,
                submittedAtEpochMillis = now - 20L * 86_400_000L,
                createdAtEpochMillis = now - 21L * 86_400_000L,
                updatedAtEpochMillis = now - 2L * 86_400_000L
            )
        )
        if (req1Id > 0L && sup1Id > 0L) {
            val r1Item1Id = procurementDao.insertRequestItemIgnore(
                ProcurementRequestItemEntity(
                    procurementRequestId = req1Id,
                    inventoryItemId = waterPipeItem?.itemId,
                    itemCode = waterPipeItem?.itemCode ?: "WTR-PIPE-110",
                    description = waterPipeItem?.name ?: "110mm HDPE Class 12 Pipe (6m lengths)",
                    unitOfMeasurement = waterPipeItem?.unitOfMeasurement ?: "Lengths",
                    quantity = 40.0,
                    estimatedUnitCostCents = 85_000L,
                    estimatedLineTotalCents = 3_400_000L,
                    specifications = "SANS 4427 PE100 PN12.5 compliant"
                )
            )
            val r1Item2Id = procurementDao.insertRequestItemIgnore(
                ProcurementRequestItemEntity(
                    procurementRequestId = req1Id,
                    inventoryItemId = null,
                    itemCode = "WTR-CPL-110",
                    description = "110mm Compression Repair Couplers",
                    unitOfMeasurement = "Units",
                    quantity = 20.0,
                    estimatedUnitCostCents = 72_500L,
                    estimatedLineTotalCents = 1_450_000L,
                    specifications = "PN16 brass-reinforced municipal coupling"
                )
            )
            val q1Id = procurementDao.insertQuotationIgnore(
                SupplierQuotationEntity(
                    procurementRequestId = req1Id,
                    supplierId = sup1Id,
                    quotationReference = "QTN-AQF-2026-18",
                    quotedTotalCents = 4_680_000L,
                    deliveryLeadDays = 5,
                    validUntilEpochDay = todayEpochDay + 30L,
                    warrantyTerms = "24-month manufacturer defect warranty",
                    complianceNotes = "Tax Clearance & CSD active; SABS test cert attached.",
                    evaluationStatus = "SELECTED",
                    isDemonstrationData = true,
                    recordedByUserId = procurementOfficer.user.userId,
                    receivedAtEpochMillis = now - 14L * 86_400_000L
                )
            )
            if (q1Id > 0L) {
                procurementDao.insertQuotationItemIgnore(
                    QuotationItemEntity(
                        quotationId = q1Id,
                        requestItemId = r1Item1Id.takeIf { it > 0L },
                        description = waterPipeItem?.name ?: "110mm HDPE Class 12 Pipe (6m lengths)",
                        quantity = 40.0,
                        unitPriceCents = 82_000L,
                        lineTotalCents = 3_280_000L
                    )
                )
                procurementDao.insertQuotationItemIgnore(
                    QuotationItemEntity(
                        quotationId = q1Id,
                        requestItemId = r1Item2Id.takeIf { it > 0L },
                        description = "110mm Compression Repair Couplers",
                        quantity = 20.0,
                        unitPriceCents = 70_000L,
                        lineTotalCents = 1_400_000L
                    )
                )
                procurementDao.insertQuotationEvaluationIgnore(
                    QuotationEvaluationEntity(
                        procurementRequestId = req1Id,
                        quotationId = q1Id,
                        evaluatorUserId = reviewerUser.user.userId,
                        priceScore = 88,
                        complianceScore = 96,
                        technicalQualityScore = 92,
                        deliveryScore = 92,
                        totalWeightedScore = 91.4,
                        meetsMandatoryCompliance = true,
                        evaluationNotes = "Verified CSD, SARS clearance, and immediate 5-day delivery capacity (Demo).",
                        isRecommendedAward = true,
                        evaluatedAtEpochMillis = now - 11L * 86_400_000L
                    )
                )
            }
            val po1Id = procurementDao.insertPurchaseOrderIgnore(
                PurchaseOrderEntity(
                    poNumber = "PO-DEMO-001",
                    procurementRequestId = req1Id,
                    supplierId = sup1Id,
                    selectedQuotationId = q1Id.takeIf { it > 0L },
                    departmentId = waterDept.departmentId,
                    orderDateEpochDay = todayEpochDay - 9L,
                    expectedDeliveryEpochDay = todayEpochDay + 3L,
                    totalAmountCents = 4_680_000L,
                    poStatus = "PARTIALLY_DELIVERED",
                    deliveryAddress = "Waterworks Central Stores · Sector 2",
                    paymentTerms = "30 Days from Verified Goods Receipt",
                    notes = "Partial batch #1 received; remaining 15 pipes & 10 couplers on backorder (Demo).",
                    createdByUserId = procurementOfficer.user.userId,
                    authorisedByUserId = reviewerUser.user.userId,
                    authorisedAtEpochMillis = now - 9L * 86_400_000L,
                    financeHandoffStatus = "READY_FOR_PREP",
                    isDemonstrationData = true,
                    createdAtEpochMillis = now - 10L * 86_400_000L,
                    updatedAtEpochMillis = now - 2L * 86_400_000L
                )
            )
            if (po1Id > 0L) {
                val po1Item1 = procurementDao.insertPurchaseOrderItemIgnore(
                    PurchaseOrderItemEntity(
                        purchaseOrderId = po1Id,
                        inventoryItemId = waterPipeItem?.itemId,
                        description = waterPipeItem?.name ?: "110mm HDPE Class 12 Pipe (6m lengths)",
                        unitOfMeasurement = waterPipeItem?.unitOfMeasurement ?: "Lengths",
                        orderedQuantity = 40.0,
                        receivedAcceptedQuantity = 25.0,
                        damagedQuantity = 2.0,
                        missingQuantity = 13.0,
                        unitPriceCents = 82_000L,
                        lineTotalCents = 3_280_000L
                    )
                )
                val po1Item2 = procurementDao.insertPurchaseOrderItemIgnore(
                    PurchaseOrderItemEntity(
                        purchaseOrderId = po1Id,
                        inventoryItemId = null,
                        description = "110mm Compression Repair Couplers",
                        unitOfMeasurement = "Units",
                        orderedQuantity = 20.0,
                        receivedAcceptedQuantity = 10.0,
                        damagedQuantity = 0.0,
                        missingQuantity = 10.0,
                        unitPriceCents = 70_000L,
                        lineTotalCents = 1_400_000L
                    )
                )
                val grn1Id = procurementDao.insertGoodsReceiptIgnore(
                    GoodsReceiptEntity(
                        receiptReference = "GRN-DEMO-001",
                        purchaseOrderId = po1Id,
                        receivingOfficerUserId = storesUser.user.userId,
                        receivedDateEpochDay = todayEpochDay - 2L,
                        deliveryNoteReference = "DN-AQF-7741",
                        overallCondition = "PARTIAL_WITH_DAMAGED_UNITS",
                        notes = "25 pipe lengths accepted into stores; 2 lengths cracked on transit & rejected; 10 couplers accepted (Demo).",
                        inventoryUpdatedCount = if (waterPipeItem != null) 1 else 0,
                        recordedAtEpochMillis = now - 2L * 86_400_000L
                    )
                )
                if (grn1Id > 0L && po1Item1 > 0L && po1Item2 > 0L) {
                    procurementDao.insertGoodsReceiptItemIgnore(
                        GoodsReceiptItemEntity(
                            goodsReceiptId = grn1Id,
                            purchaseOrderItemId = po1Item1,
                            inventoryItemId = waterPipeItem?.itemId,
                            description = waterPipeItem?.name ?: "110mm HDPE Class 12 Pipe (6m lengths)",
                            receivedQuantity = 27.0,
                            acceptedQuantity = 25.0,
                            damagedQuantity = 2.0,
                            missingQuantity = 13.0,
                            unitCostCents = 82_000L,
                            notes = "Only 25 intact lengths accepted to stock."
                        )
                    )
                    procurementDao.insertGoodsReceiptItemIgnore(
                        GoodsReceiptItemEntity(
                            goodsReceiptId = grn1Id,
                            purchaseOrderItemId = po1Item2,
                            inventoryItemId = null,
                            description = "110mm Compression Repair Couplers",
                            receivedQuantity = 10.0,
                            acceptedQuantity = 10.0,
                            damagedQuantity = 0.0,
                            missingQuantity = 10.0,
                            unitCostCents = 70_000L,
                            notes = "Balance of 10 couplers scheduled within 48 hours."
                        )
                    )
                }
                procurementDao.insertApprovalIgnore(
                    ProcurementApprovalEntity(
                        procurementRequestId = req1Id,
                        purchaseOrderId = po1Id,
                        approvalStage = "PO_AUTHORISATION",
                        decision = "APPROVED",
                        approverUserId = reviewerUser.user.userId,
                        approverRoleCode = reviewerUser.roles.firstOrNull()?.roleCode ?: UserRoleType.DEPARTMENT_MANAGER.roleCode,
                        comments = "Independent authorisation verified against water budget.",
                        decidedAtEpochMillis = now - 9L * 86_400_000L
                    )
                )
            }
            procurementDao.insertApprovalIgnore(
                ProcurementApprovalEntity(
                    procurementRequestId = req1Id,
                    approvalStage = "DEPARTMENT_REVIEW",
                    decision = "APPROVED",
                    approverUserId = reviewerUser.user.userId,
                    approverRoleCode = reviewerUser.roles.firstOrNull()?.roleCode ?: UserRoleType.DEPARTMENT_MANAGER.roleCode,
                    comments = "Approved for urgent leak repair replenishment (Demo).",
                    decidedAtEpochMillis = now - 18L * 86_400_000L
                )
            )
            procurementDao.insertStatusHistoryIgnore(
                ProcurementStatusHistoryEntity(
                    procurementRequestId = req1Id,
                    previousStatus = "SUBMITTED",
                    newStatus = "PARTIALLY_DELIVERED",
                    changedByUserId = storesUser.user.userId,
                    changeReason = "First partial delivery GRN-DEMO-001 recorded with 25/40 pipes accepted (Demo).",
                    changedAtEpochMillis = now - 2L * 86_400_000L
                )
            )
        }

        // 3. PRQ-DEMO-002: EVALUATION with 2 competing quotations (Cheapest fails compliance vs Evaluated Winner)
        val req2Id = procurementDao.insertRequestIgnore(
            ProcurementRequestEntity(
                requestReference = "PRQ-DEMO-002",
                departmentId = elecDept.departmentId,
                requestedByUserId = storesUser.user.userId,
                title = "High-Mast LED Streetlight Luminaires & Surge Arresters (Demo)",
                description = "Replace failed 150W sodium streetlamp heads along Northgate feeder roads with LED SABS-certified units.",
                motivation = "Reduce night-time outage SLA backlog and cut streetlighting energy draw by 42% (Demo).",
                requiredDateEpochDay = todayEpochDay + 14L,
                estimatedTotalCents = 6_200_000L, // R 62,000.00
                workflowStatus = "EVALUATION",
                linkedReorderItemIdsCsv = elecItem?.itemId?.toString(),
                isDemonstrationData = true,
                submittedAtEpochMillis = now - 7L * 86_400_000L,
                createdAtEpochMillis = now - 8L * 86_400_000L,
                updatedAtEpochMillis = now - 1L * 86_400_000L
            )
        )
        if (req2Id > 0L) {
            val r2Item1 = procurementDao.insertRequestItemIgnore(
                ProcurementRequestItemEntity(
                    procurementRequestId = req2Id,
                    inventoryItemId = elecItem?.itemId,
                    itemCode = elecItem?.itemCode ?: "ELC-LED-150",
                    description = elecItem?.name ?: "150W Municipal LED Roadway Luminaire",
                    unitOfMeasurement = elecItem?.unitOfMeasurement ?: "Units",
                    quantity = 25.0,
                    estimatedUnitCostCents = 248_000L,
                    estimatedLineTotalCents = 6_200_000L,
                    specifications = "IP66 surge-protected 10kV, SANS 475 certified"
                )
            )
            if (sup3Id > 0L) {
                val q3Id = procurementDao.insertQuotationIgnore(
                    SupplierQuotationEntity(
                        procurementRequestId = req2Id,
                        supplierId = sup3Id,
                        quotationReference = "QTN-VLT-904",
                        quotedTotalCents = 5_950_000L,
                        deliveryLeadDays = 6,
                        validUntilEpochDay = todayEpochDay + 28L,
                        warrantyTerms = "5-year municipal luminaire warranty",
                        complianceNotes = "Full SANS 475 test report, valid SARS PIN & Level 1 B-BBEE.",
                        evaluationStatus = "SHORTLISTED",
                        isDemonstrationData = true,
                        recordedByUserId = procurementOfficer.user.userId,
                        receivedAtEpochMillis = now - 3L * 86_400_000L
                    )
                )
                if (q3Id > 0L) {
                    procurementDao.insertQuotationItemIgnore(
                        QuotationItemEntity(
                            quotationId = q3Id,
                            requestItemId = r2Item1.takeIf { it > 0L },
                            description = elecItem?.name ?: "150W Municipal LED Roadway Luminaire",
                            quantity = 25.0,
                            unitPriceCents = 238_000L,
                            lineTotalCents = 5_950_000L
                        )
                    )
                    procurementDao.insertQuotationEvaluationIgnore(
                        QuotationEvaluationEntity(
                            procurementRequestId = req2Id,
                            quotationId = q3Id,
                            evaluatorUserId = procurementOfficer.user.userId,
                            priceScore = 86,
                            complianceScore = 98,
                            technicalQualityScore = 95,
                            deliveryScore = 90,
                            totalWeightedScore = 91.4,
                            meetsMandatoryCompliance = true,
                            evaluationNotes = "Compliant with SANS 475 & valid SARS PIN; strong warranty & delivery lead time (Demo).",
                            isRecommendedAward = true,
                            evaluatedAtEpochMillis = now - 1L * 86_400_000L
                        )
                    )
                }
            }
            if (sup4Id > 0L) {
                val q4Id = procurementDao.insertQuotationIgnore(
                    SupplierQuotationEntity(
                        procurementRequestId = req2Id,
                        supplierId = sup4Id,
                        quotationReference = "QTN-MQB-112",
                        quotedTotalCents = 4_900_000L, // Cheaper price, but non-compliant!
                        deliveryLeadDays = 21,
                        validUntilEpochDay = todayEpochDay + 14L,
                        warrantyTerms = "6-month limited warranty",
                        complianceNotes = "Missing SARS Tax Clearance PIN and no SANS 475 test certificate.",
                        evaluationStatus = "DISQUALIFIED",
                        isDemonstrationData = true,
                        recordedByUserId = procurementOfficer.user.userId,
                        receivedAtEpochMillis = now - 2L * 86_400_000L
                    )
                )
                if (q4Id > 0L) {
                    procurementDao.insertQuotationItemIgnore(
                        QuotationItemEntity(
                            quotationId = q4Id,
                            requestItemId = r2Item1.takeIf { it > 0L },
                            description = elecItem?.name ?: "150W Municipal LED Roadway Luminaire",
                            quantity = 25.0,
                            unitPriceCents = 196_000L,
                            lineTotalCents = 4_900_000L
                        )
                    )
                    procurementDao.insertQuotationEvaluationIgnore(
                        QuotationEvaluationEntity(
                            procurementRequestId = req2Id,
                            quotationId = q4Id,
                            evaluatorUserId = procurementOfficer.user.userId,
                            priceScore = 96,
                            complianceScore = 20,
                            technicalQualityScore = 45,
                            deliveryScore = 50,
                            totalWeightedScore = 59.9,
                            meetsMandatoryCompliance = false,
                            evaluationNotes = "Cheapest quoted price, but disqualified: supplier pending verification & lacks SARS/SANS compliance (Demo).",
                            isRecommendedAward = false,
                            evaluatedAtEpochMillis = now - 1L * 86_400_000L
                        )
                    )
                }
            }
            procurementDao.insertStatusHistoryIgnore(
                ProcurementStatusHistoryEntity(
                    procurementRequestId = req2Id,
                    previousStatus = "REQUEST_FOR_QUOTATION",
                    newStatus = "EVALUATION",
                    changedByUserId = procurementOfficer.user.userId,
                    changeReason = "Two quotations received and scored against weighted criteria (Demo).",
                    changedAtEpochMillis = now - 1L * 86_400_000L
                )
            )
        }

        // 4. PRQ-DEMO-003: SUBMITTED awaiting independent approval
        val req3Id = procurementDao.insertRequestIgnore(
            ProcurementRequestEntity(
                requestReference = "PRQ-DEMO-003",
                departmentId = roadsDept.departmentId,
                requestedByUserId = procurementOfficer.user.userId,
                title = "Cold-Mix Asphalt Bags & Road Marking Paint (Demo)",
                description = "Quarterly replenishment of 25kg cold-mix pothole patch bags and reflective white road-marking paint.",
                motivation = "Prevent pothole repair crew stand-downs during Civic Corridor rehabilitation (Demo).",
                requiredDateEpochDay = todayEpochDay + 10L,
                estimatedTotalCents = 3_150_000L,
                workflowStatus = "SUBMITTED",
                isDemonstrationData = true,
                submittedAtEpochMillis = now - 86_400_000L,
                createdAtEpochMillis = now - 2L * 86_400_000L,
                updatedAtEpochMillis = now - 86_400_000L
            )
        )
        if (req3Id > 0L) {
            procurementDao.insertRequestItemIgnore(
                ProcurementRequestItemEntity(
                    procurementRequestId = req3Id,
                    description = "25kg Rapid-Cure Cold Mix Asphalt Bags",
                    unitOfMeasurement = "Bags",
                    quantity = 150.0,
                    estimatedUnitCostCents = 15_000L,
                    estimatedLineTotalCents = 2_250_000L
                )
            )
            procurementDao.insertRequestItemIgnore(
                ProcurementRequestItemEntity(
                    procurementRequestId = req3Id,
                    description = "20L Reflective Road Marking Paint (White)",
                    unitOfMeasurement = "Drums",
                    quantity = 10.0,
                    estimatedUnitCostCents = 90_000L,
                    estimatedLineTotalCents = 900_000L
                )
            )
            procurementDao.insertStatusHistoryIgnore(
                ProcurementStatusHistoryEntity(
                    procurementRequestId = req3Id,
                    previousStatus = "DRAFT",
                    newStatus = "SUBMITTED",
                    changedByUserId = procurementOfficer.user.userId,
                    changeReason = "Submitted for independent managerial / finance review (Demo).",
                    changedAtEpochMillis = now - 86_400_000L
                )
            )
        }

        // 5. PRQ-DEMO-004: COMPLETED with PO-DEMO-002 & Batch 9 Finance Handoff completed
        val req4Id = procurementDao.insertRequestIgnore(
            ProcurementRequestEntity(
                requestReference = "PRQ-DEMO-004",
                departmentId = roadsDept.departmentId,
                requestedByUserId = storesUser.user.userId,
                title = "Stormwater Safety Barriers & Cones Replenishment (Demo)",
                description = "High-visibility municipal roadworks cones, barrier tape, and reflective vests.",
                motivation = "Mandatory site safety compliance for field maintenance crews (Demo).",
                requiredDateEpochDay = todayEpochDay - 12L,
                estimatedTotalCents = 1_850_000L,
                workflowStatus = "COMPLETED",
                awardedSupplierId = sup2Id.takeIf { it > 0L },
                awardJustification = "Lowest compliant evaluated bidder (93.0/100 weighted criteria).",
                isDemonstrationData = true,
                submittedAtEpochMillis = now - 30L * 86_400_000L,
                createdAtEpochMillis = now - 32L * 86_400_000L,
                updatedAtEpochMillis = now - 14L * 86_400_000L
            )
        )
        if (req4Id > 0L && sup2Id > 0L) {
            procurementDao.insertRequestItemIgnore(
                ProcurementRequestItemEntity(
                    procurementRequestId = req4Id,
                    description = "750mm Heavy-Duty Reflective Traffic Cones",
                    unitOfMeasurement = "Units",
                    quantity = 100.0,
                    estimatedUnitCostCents = 18_500L,
                    estimatedLineTotalCents = 1_850_000L
                )
            )
            val financeAuditId = database.financeDao().insertAuditLog(
                FinanceAuditEntity(
                    entityType = "PROCUREMENT_PAYABLE",
                    entityId = req4Id,
                    action = "PREPARE_SUPPLIER_INVOICE_FOR_FINANCE",
                    actorUserId = financeUser.user.userId,
                    actorRoleCode = UserRoleType.FINANCE_OFFICER.roleCode,
                    summary = "Prepared PO-DEMO-002 / Inv INV-CT-4410 (R 18,000.00) for Finance processing",
                    details = "100/100 cones accepted via GRN-DEMO-002; matched to CivicTar Civil & Roads Supply (Demo).",
                    createdAtEpochMillis = now - 13L * 86_400_000L
                )
            )
            val po2Id = procurementDao.insertPurchaseOrderIgnore(
                PurchaseOrderEntity(
                    poNumber = "PO-DEMO-002",
                    procurementRequestId = req4Id,
                    supplierId = sup2Id,
                    departmentId = roadsDept.departmentId,
                    orderDateEpochDay = todayEpochDay - 20L,
                    expectedDeliveryEpochDay = todayEpochDay - 15L,
                    totalAmountCents = 1_800_000L,
                    poStatus = "COMPLETED",
                    deliveryAddress = "East Works Depot · Roads Yard",
                    paymentTerms = "30 Days from Verified Goods Receipt",
                    createdByUserId = procurementOfficer.user.userId,
                    authorisedByUserId = reviewerUser.user.userId,
                    authorisedAtEpochMillis = now - 20L * 86_400_000L,
                    supplierInvoiceNumber = "INV-CT-4410",
                    supplierInvoiceAmountCents = 1_800_000L,
                    financeHandoffStatus = "PREPARED_FOR_FINANCE",
                    financeAuditId = financeAuditId.takeIf { it > 0L },
                    financePreparedByUserId = financeUser.user.userId,
                    financePreparedAtEpochMillis = now - 13L * 86_400_000L,
                    financeNotes = "Matched 3-way (PO-DEMO-002 + GRN-DEMO-002 + Supplier Invoice INV-CT-4410) in Batch 9 Finance Audit (Demo).",
                    isDemonstrationData = true,
                    createdAtEpochMillis = now - 21L * 86_400_000L,
                    updatedAtEpochMillis = now - 13L * 86_400_000L
                )
            )
            if (po2Id > 0L) {
                val po2Item1 = procurementDao.insertPurchaseOrderItemIgnore(
                    PurchaseOrderItemEntity(
                        purchaseOrderId = po2Id,
                        description = "750mm Heavy-Duty Reflective Traffic Cones",
                        unitOfMeasurement = "Units",
                        orderedQuantity = 100.0,
                        receivedAcceptedQuantity = 100.0,
                        damagedQuantity = 0.0,
                        missingQuantity = 0.0,
                        unitPriceCents = 18_000L,
                        lineTotalCents = 1_800_000L
                    )
                )
                val grn2Id = procurementDao.insertGoodsReceiptIgnore(
                    GoodsReceiptEntity(
                        receiptReference = "GRN-DEMO-002",
                        purchaseOrderId = po2Id,
                        receivingOfficerUserId = storesUser.user.userId,
                        receivedDateEpochDay = todayEpochDay - 15L,
                        deliveryNoteReference = "DN-CT-901",
                        overallCondition = "ACCEPTED_IN_FULL",
                        notes = "All 100 heavy-duty reflective cones inspected and accepted in full (Demo).",
                        inventoryUpdatedCount = 0,
                        recordedAtEpochMillis = now - 15L * 86_400_000L
                    )
                )
                if (grn2Id > 0L && po2Item1 > 0L) {
                    procurementDao.insertGoodsReceiptItemIgnore(
                        GoodsReceiptItemEntity(
                            goodsReceiptId = grn2Id,
                            purchaseOrderItemId = po2Item1,
                            description = "750mm Heavy-Duty Reflective Traffic Cones",
                            receivedQuantity = 100.0,
                            acceptedQuantity = 100.0,
                            damagedQuantity = 0.0,
                            missingQuantity = 0.0,
                            unitCostCents = 18_000L
                        )
                    )
                }
            }
            procurementDao.insertStatusHistoryIgnore(
                ProcurementStatusHistoryEntity(
                    procurementRequestId = req4Id,
                    previousStatus = "ORDERED",
                    newStatus = "COMPLETED",
                    changedByUserId = storesUser.user.userId,
                    changeReason = "Full goods receipt GRN-DEMO-002 verified and prepared for Finance (Demo).",
                    changedAtEpochMillis = now - 14L * 86_400_000L
                )
            )
        }
    }

    private suspend fun seedComplianceRiskPerformanceFoundationIfNeeded(now: Long) {
        val dao = database.complianceRiskPerformanceDao()
        if (dao.getRequirementCount() > 0) return

        val allUsers = database.userDao().getAllUsersWithRoles()
        if (allUsers.isEmpty()) return

        val departments = database.departmentDao().getActiveDepartments()
        if (departments.isEmpty()) return

        val complianceUser = allUsers.firstOrNull { u ->
            u.roles.any { it.roleCode == UserRoleType.COMPLIANCE_OFFICER.roleCode }
        } ?: allUsers.firstOrNull { u ->
            u.roles.any {
                it.roleCode == UserRoleType.DEPARTMENT_MANAGER.roleCode ||
                    it.roleCode == UserRoleType.ADMINISTRATOR.roleCode
            }
        } ?: allUsers.first()

        val managerUser = allUsers.firstOrNull { u ->
            u.roles.any { it.roleCode == UserRoleType.DEPARTMENT_MANAGER.roleCode } &&
                u.user.userId != complianceUser.user.userId
        } ?: allUsers.firstOrNull { it.user.userId != complianceUser.user.userId } ?: complianceUser

        val financeUser = allUsers.firstOrNull { u ->
            u.roles.any { it.roleCode == UserRoleType.FINANCE_OFFICER.roleCode }
        } ?: managerUser

        val supervisorUser = allUsers.firstOrNull { u ->
            u.roles.any { it.roleCode == UserRoleType.SUPERVISOR.roleCode || it.roleCode == UserRoleType.TECHNICIAN.roleCode }
        } ?: managerUser

        val waterDept = departments.firstOrNull { it.departmentCode == "WATER_SANITATION" } ?: departments.first()
        val financeDept = departments.firstOrNull { it.departmentCode == "FINANCE" } ?: departments.first()
        val roadsDept = departments.firstOrNull { it.departmentCode == "ROADS_TRANSPORT" } ?: departments.first()
        val elecDept = departments.firstOrNull { it.departmentCode == "ELECTRICITY" } ?: departments.first()
        val todayEpochDay = LocalDate.now().toEpochDay()

        // 1. Seed Compliance Requirements (Demo)
        val req1Id = dao.insertComplianceRequirementIgnore(
            ComplianceRequirementEntity(
                requirementCode = "CMP-DEMO-001",
                title = "MFMA Section 71 Monthly Budget Statement Submission (Demo)",
                description = "Submit verified monthly municipal budget revenue, expenditure, and conditional grant performance return within 10 working days of month end.",
                policyReference = "MFMA Act 56 of 2003 · Section 71",
                category = "STATUTORY_FINANCE",
                responsibleDepartmentId = financeDept.departmentId,
                responsibleUserId = financeUser.user.userId,
                dueDateEpochDay = todayEpochDay + 10L,
                evidenceRequirements = "Signed CFO Section 71 schedule, bank reconciliation certificate, and Treasury submission receipt PDF.",
                status = "COMPLIANT",
                lastReviewedAtEpochMillis = now - 3L * 86_400_000L,
                isDemonstrationData = true,
                createdByUserId = complianceUser.user.userId,
                createdAtEpochMillis = now - 25L * 86_400_000L,
                updatedAtEpochMillis = now - 3L * 86_400_000L
            )
        )
        if (req1Id > 0L) {
            val ev1Id = dao.insertComplianceEvidenceIgnore(
                ComplianceEvidenceEntity(
                    requirementId = req1Id,
                    title = "Signed Section 71 Return & Bank Recon Pack (Demo)",
                    description = "Verified monthly budget statement countersigned by Finance Officer (Demo sample evidence).",
                    fileName = "mfma_sec71_demo_pack.pdf",
                    relativeStoragePath = "compliance_evidence/demo_sec71_pack.pdf",
                    mimeType = "application/pdf",
                    fileSizeBytes = 248_120L,
                    evidenceStatus = "ACCEPTED",
                    isDemonstrationData = true,
                    uploadedByUserId = financeUser.user.userId,
                    uploadedAtEpochMillis = now - 4L * 86_400_000L
                )
            )
            dao.insertComplianceReviewIgnore(
                ComplianceReviewEntity(
                    requirementId = req1Id,
                    evidenceId = ev1Id.takeIf { it > 0L },
                    reviewerUserId = complianceUser.user.userId,
                    reviewerRoleCode = UserRoleType.COMPLIANCE_OFFICER.roleCode,
                    decision = "APPROVED_COMPLIANT",
                    previousRequirementStatus = "PENDING_REVIEW",
                    resultingRequirementStatus = "COMPLIANT",
                    reviewNotes = "All reconciliations complete and signed before statutory deadline (Demo).",
                    isDemonstrationData = true,
                    reviewedAtEpochMillis = now - 3L * 86_400_000L
                )
            )
        }

        val req2Id = dao.insertComplianceRequirementIgnore(
            ComplianceRequirementEntity(
                requirementCode = "CMP-DEMO-002",
                title = "Blue Drop Drinking Water Microbiological Quality Sampling (Demo)",
                description = "Weekly potable water E. coli and turbidity laboratory testing across all municipal reservoir zones and treatment works.",
                policyReference = "Water Services Act 108 of 1997 · SANS 241",
                category = "ENVIRONMENTAL_HEALTH",
                responsibleDepartmentId = waterDept.departmentId,
                responsibleUserId = supervisorUser.user.userId,
                dueDateEpochDay = todayEpochDay + 5L,
                evidenceRequirements = "Accredited laboratory sample batch certificate and chlorination log sheet.",
                status = "PENDING_REVIEW",
                lastReviewedAtEpochMillis = null,
                isDemonstrationData = true,
                createdByUserId = complianceUser.user.userId,
                createdAtEpochMillis = now - 14L * 86_400_000L,
                updatedAtEpochMillis = now - 1L * 86_400_000L
            )
        )
        if (req2Id > 0L) {
            dao.insertComplianceEvidenceIgnore(
                ComplianceEvidenceEntity(
                    requirementId = req2Id,
                    title = "Reservoir Zone B Lab Microbiological Certificate (Demo)",
                    description = "Uploaded lab report awaiting independent Compliance Officer review (Demo).",
                    fileName = "sans241_water_lab_demo.pdf",
                    relativeStoragePath = "compliance_evidence/demo_sans241_lab.pdf",
                    mimeType = "application/pdf",
                    fileSizeBytes = 192_400L,
                    evidenceStatus = "PENDING_REVIEW",
                    isDemonstrationData = true,
                    uploadedByUserId = supervisorUser.user.userId,
                    uploadedAtEpochMillis = now - 1L * 86_400_000L
                )
            )
        }

        val req3Id = dao.insertComplianceRequirementIgnore(
            ComplianceRequirementEntity(
                requirementCode = "CMP-DEMO-003",
                title = "Annual Electrical Substation Arc-Flash & Lockout Safety Audit (Demo)",
                description = "Mandatory occupational health and safety inspection of high-voltage municipal distribution substations and PPE compliance.",
                policyReference = "OHSA Act 85 of 1993 · Electrical Machinery Regs",
                category = "OCCUPATIONAL_SAFETY",
                responsibleDepartmentId = elecDept.departmentId,
                responsibleUserId = supervisorUser.user.userId,
                dueDateEpochDay = todayEpochDay - 6L, // Overdue
                evidenceRequirements = "Signed electrical engineer inspection checklist, thermal scan summary, and lockout tag log.",
                status = "OPEN",
                lastReviewedAtEpochMillis = null,
                isDemonstrationData = true,
                createdByUserId = complianceUser.user.userId,
                createdAtEpochMillis = now - 35L * 86_400_000L,
                updatedAtEpochMillis = now - 35L * 86_400_000L
            )
        )

        val req4Id = dao.insertComplianceRequirementIgnore(
            ComplianceRequirementEntity(
                requirementCode = "CMP-DEMO-004",
                title = "Roadworks Temporary Traffic Management Signage Inspection (Demo)",
                description = "Quarterly safety verification that active municipal road repair sites comply with SARTSM Chapter 13 temporary signage rules.",
                policyReference = "National Road Traffic Act · SARTSM Vol 2 Ch 13",
                category = "SERVICE_DELIVERY_SAFETY",
                responsibleDepartmentId = roadsDept.departmentId,
                responsibleUserId = managerUser.user.userId,
                dueDateEpochDay = todayEpochDay - 3L, // Overdue Non-Compliant
                evidenceRequirements = "Site inspection photo log and supervisor safety sign-off sheet.",
                status = "NON_COMPLIANT",
                lastReviewedAtEpochMillis = now - 2L * 86_400_000L,
                isDemonstrationData = true,
                createdByUserId = complianceUser.user.userId,
                createdAtEpochMillis = now - 28L * 86_400_000L,
                updatedAtEpochMillis = now - 2L * 86_400_000L
            )
        )
        if (req4Id > 0L) {
            val ev4Id = dao.insertComplianceEvidenceIgnore(
                ComplianceEvidenceEntity(
                    requirementId = req4Id,
                    title = "Incomplete Corridor B Signage Checklist (Demo)",
                    description = "Missing reflective night barrier confirmation for two active arterial work zones (Demo).",
                    fileName = "road_signage_audit_incomplete.txt",
                    relativeStoragePath = "compliance_evidence/demo_road_signage.txt",
                    mimeType = "text/plain",
                    fileSizeBytes = 4_250L,
                    evidenceStatus = "REJECTED",
                    isDemonstrationData = true,
                    uploadedByUserId = supervisorUser.user.userId,
                    uploadedAtEpochMillis = now - 3L * 86_400_000L
                )
            )
            dao.insertComplianceReviewIgnore(
                ComplianceReviewEntity(
                    requirementId = req4Id,
                    evidenceId = ev4Id.takeIf { it > 0L },
                    reviewerUserId = complianceUser.user.userId,
                    reviewerRoleCode = UserRoleType.COMPLIANCE_OFFICER.roleCode,
                    decision = "MARKED_NON_COMPLIANT",
                    previousRequirementStatus = "PENDING_REVIEW",
                    resultingRequirementStatus = "NON_COMPLIANT",
                    reviewNotes = "Evidence omitted night-time reflective signage photos on Main Arterial Site 4; corrective action issued (Demo).",
                    isDemonstrationData = true,
                    reviewedAtEpochMillis = now - 2L * 86_400_000L
                )
            )
        }

        // 2. Seed Risks with explicit configurable calculation explanation (Demo)
        val defaultConfig = RiskScoringConfig.defaultFor(RiskScoringMethod.MULTIPLICATIVE_5X5)

        val calc1 = ComplianceRiskPerformancePolicy.calculateRiskScore(likelihood = 4, impact = 5, config = defaultConfig)
        val risk1Id = dao.insertRiskIgnore(
            RiskEntity(
                riskCode = "RSK-DEMO-001",
                title = "Ageing Bulk Water Pump Station Failure Risk (Demo)",
                description = "Primary booster pump bearings and ageing AC switchgear risk unplanned outage affecting northern municipal reservoirs.",
                category = "INFRASTRUCTURE",
                likelihood = calc1.likelihood,
                impact = calc1.impact,
                scoringMethod = calc1.scoringMethod.code,
                scoreValue = calc1.scoreValue,
                rating = calc1.rating.code,
                calculationExplanation = calc1.explanation,
                responsibleDepartmentId = waterDept.departmentId,
                ownerUserId = managerUser.user.userId,
                mitigationSummary = "Procure standby motor assembly, enforce weekly vibration checks, and schedule phased switchgear refurbishment.",
                reviewDateEpochDay = todayEpochDay + 14L,
                status = "MITIGATING",
                isDemonstrationData = true,
                createdByUserId = complianceUser.user.userId,
                createdAtEpochMillis = now - 20L * 86_400_000L,
                updatedAtEpochMillis = now - 5L * 86_400_000L
            )
        )
        if (risk1Id > 0L) {
            dao.insertRiskMitigationIgnore(
                RiskMitigationEntity(
                    riskId = risk1Id,
                    controlTitle = "Standby Booster Pump & Weekly Vibration Telemetry (Demo)",
                    actionPlan = "Install refurbished standby pump unit and run weekly bearing temperature/vibration checks.",
                    ownerUserId = supervisorUser.user.userId,
                    targetDateEpochDay = todayEpochDay + 12L,
                    mitigationStatus = "IN_PROGRESS",
                    effectivenessNote = "Weekly monitoring active; standby unit procurement progressing (Demo).",
                    isDemonstrationData = true,
                    createdAtEpochMillis = now - 18L * 86_400_000L,
                    updatedAtEpochMillis = now - 5L * 86_400_000L
                )
            )
            dao.insertRiskReviewIgnore(
                RiskReviewEntity(
                    riskId = risk1Id,
                    reviewerUserId = complianceUser.user.userId,
                    reviewerRoleCode = UserRoleType.COMPLIANCE_OFFICER.roleCode,
                    previousRating = "CRITICAL",
                    newRating = calc1.rating.code,
                    assessedLikelihood = calc1.likelihood,
                    assessedImpact = calc1.impact,
                    assessedScore = calc1.scoreValue,
                    scoringMethod = calc1.scoringMethod.code,
                    resultingStatus = "MITIGATING",
                    reviewNotes = "Confirmed critical exposure remains until standby pump installation completes (Demo).",
                    nextReviewDateEpochDay = todayEpochDay + 14L,
                    isDemonstrationData = true,
                    reviewedAtEpochMillis = now - 5L * 86_400_000L
                )
            )
        }

        val calc2 = ComplianceRiskPerformancePolicy.calculateRiskScore(likelihood = 3, impact = 4, config = defaultConfig)
        val risk2Id = dao.insertRiskIgnore(
            RiskEntity(
                riskCode = "RSK-DEMO-002",
                title = "Substation Protection & Arc-Flash Non-Compliance Exposure (Demo)",
                description = "Delayed annual safety audits at two 11kV substations create safety and regulatory non-compliance exposure.",
                category = "SAFETY_REGULATORY",
                likelihood = calc2.likelihood,
                impact = calc2.impact,
                scoringMethod = calc2.scoringMethod.code,
                scoreValue = calc2.scoreValue,
                rating = calc2.rating.code,
                calculationExplanation = calc2.explanation,
                responsibleDepartmentId = elecDept.departmentId,
                ownerUserId = supervisorUser.user.userId,
                mitigationSummary = "Complete thermal imaging inspection, update lockout register, and verify insulated PPE kits.",
                reviewDateEpochDay = todayEpochDay - 2L, // Review overdue
                status = "OPEN",
                isDemonstrationData = true,
                createdByUserId = complianceUser.user.userId,
                createdAtEpochMillis = now - 30L * 86_400_000L,
                updatedAtEpochMillis = now - 30L * 86_400_000L
            )
        )

        val calc3 = ComplianceRiskPerformancePolicy.calculateRiskScore(likelihood = 2, impact = 4, config = defaultConfig)
        dao.insertRiskIgnore(
            RiskEntity(
                riskCode = "RSK-DEMO-003",
                title = "Supplier Invoice Duplicate & Segregation Bypass Risk (Demo)",
                description = "Manual reconciliation exceptions between Stores goods receipts and Finance payment batches could cause delayed or duplicate settlements.",
                category = "FINANCIAL_GOVERNANCE",
                likelihood = calc3.likelihood,
                impact = calc3.impact,
                scoringMethod = calc3.scoringMethod.code,
                scoreValue = calc3.scoreValue,
                rating = calc3.rating.code,
                calculationExplanation = calc3.explanation,
                responsibleDepartmentId = financeDept.departmentId,
                ownerUserId = financeUser.user.userId,
                mitigationSummary = "Enforce mandatory 3-way PO/GRN/Invoice match and independent approval checks.",
                reviewDateEpochDay = todayEpochDay + 21L,
                status = "MONITORED",
                isDemonstrationData = true,
                createdByUserId = complianceUser.user.userId,
                createdAtEpochMillis = now - 16L * 86_400_000L,
                updatedAtEpochMillis = now - 7L * 86_400_000L
            )
        )

        // 3. Seed Corrective Actions with full history (Demo)
        dao.insertCorrectiveActionIgnore(
            CorrectiveActionEntity(
                actionCode = "CAP-DEMO-001",
                complianceRequirementId = req4Id.takeIf { it > 0L },
                riskId = null,
                title = "Install Night Reflective Barriers & Re-Audit Corridor B (Demo)",
                description = "Deploy reflective channelising drums and flashing warning beacons at Arterial Site 4 and upload night-time verification photos.",
                responsibleDepartmentId = roadsDept.departmentId,
                assignedEmployeeUserId = supervisorUser.user.userId,
                dueDateEpochDay = todayEpochDay - 1L, // Overdue
                progressPercentage = 65,
                progressNotes = "Reflective signage delivered to site; night photo audit pending tonight.",
                status = "IN_PROGRESS",
                actionHistoryLog = "[Day -3] ${complianceUser.fullName} — CREATED (CAP-DEMO-001) linked to CMP-DEMO-004\n" +
                    "[Day -1] ${supervisorUser.fullName} — PROGRESS 65% (In Progress): Signage delivered to Depot B; awaiting night installation photos.",
                isDemonstrationData = true,
                createdByUserId = complianceUser.user.userId,
                createdAtEpochMillis = now - 3L * 86_400_000L,
                updatedAtEpochMillis = now - 1L * 86_400_000L
            )
        )

        dao.insertCorrectiveActionIgnore(
            CorrectiveActionEntity(
                actionCode = "CAP-DEMO-002",
                complianceRequirementId = req3Id.takeIf { it > 0L },
                riskId = risk2Id.takeIf { it > 0L },
                title = "Complete 11kV Substation Thermal Scan & Lockout Sign-Off (Demo)",
                description = "Execute thermographic scan and verify lockout tags for Westview and Central 11kV substations.",
                responsibleDepartmentId = elecDept.departmentId,
                assignedEmployeeUserId = supervisorUser.user.userId,
                dueDateEpochDay = todayEpochDay + 4L,
                progressPercentage = 100,
                progressNotes = "Thermal inspection report uploaded for independent verification.",
                status = "EVIDENCE_SUBMITTED",
                evidenceTitle = "11kV Substation Thermography & Lockout Pack (Demo)",
                evidenceFileName = "substation_thermography_demo.pdf",
                evidenceRelativePath = "compliance_evidence/demo_substation_scan.pdf",
                evidenceMimeType = "application/pdf",
                evidenceSizeBytes = 158_200L,
                evidenceUploadedByUserId = supervisorUser.user.userId,
                evidenceUploadedAtEpochMillis = now - 12L * 3_600_000L,
                actionHistoryLog = "[Day -6] ${complianceUser.fullName} — CREATED (CAP-DEMO-002) linked to CMP-DEMO-003 & RSK-DEMO-002\n" +
                    "[12h ago] ${supervisorUser.fullName} — EVIDENCE SUBMITTED (\"11kV Substation Thermography & Lockout Pack (Demo)\") — awaiting independent review",
                isDemonstrationData = true,
                createdByUserId = complianceUser.user.userId,
                createdAtEpochMillis = now - 6L * 86_400_000L,
                updatedAtEpochMillis = now - 12L * 3_600_000L
            )
        )

        dao.insertCorrectiveActionIgnore(
            CorrectiveActionEntity(
                actionCode = "CAP-DEMO-003",
                complianceRequirementId = req1Id.takeIf { it > 0L },
                riskId = null,
                title = "Automate Section 71 Conditional Grant Roll-Up Check (Demo)",
                description = "Standardize pre-submission verification sheet for monthly Treasury conditional grant reconciliation.",
                responsibleDepartmentId = financeDept.departmentId,
                assignedEmployeeUserId = financeUser.user.userId,
                dueDateEpochDay = todayEpochDay - 5L,
                progressPercentage = 100,
                progressNotes = "Checklist deployed and verified in current monthly return.",
                status = "VERIFIED_CLOSED",
                evidenceTitle = "Signed Grant Recon Template (Demo)",
                evidenceFileName = "grant_recon_template_demo.txt",
                evidenceRelativePath = "compliance_evidence/demo_grant_recon.txt",
                evidenceMimeType = "text/plain",
                evidenceSizeBytes = 3_120L,
                evidenceUploadedByUserId = financeUser.user.userId,
                evidenceUploadedAtEpochMillis = now - 7L * 86_400_000L,
                evidenceReviewDecision = "APPROVED_FOR_CLOSURE",
                evidenceReviewNotes = "Verified against Treasury return pack; control embedded.",
                evidenceReviewedByUserId = complianceUser.user.userId,
                evidenceReviewedAtEpochMillis = now - 6L * 86_400_000L,
                closureNotes = "Closed with verified template and audit trail (Demo).",
                closedByUserId = complianceUser.user.userId,
                closedAtEpochMillis = now - 6L * 86_400_000L,
                actionHistoryLog = "[Day -12] ${complianceUser.fullName} — CREATED (CAP-DEMO-003)\n" +
                    "[Day -7] ${financeUser.fullName} — EVIDENCE SUBMITTED (\"Signed Grant Recon Template (Demo)\")\n" +
                    "[Day -6] ${complianceUser.fullName} — VERIFIED & CLOSED (CAP-DEMO-003): Verified against Treasury return pack.",
                isDemonstrationData = true,
                createdByUserId = complianceUser.user.userId,
                createdAtEpochMillis = now - 12L * 86_400_000L,
                updatedAtEpochMillis = now - 6L * 86_400_000L
            )
        )

        // 4. Seed Performance Indicators, Targets, Actual/Estimated/Demonstration Results & Evidence (Demo)
        val ind1Id = dao.insertPerformanceIndicatorIgnore(
            PerformanceIndicatorEntity(
                indicatorCode = "KPI-DEMO-001",
                title = "Water Leak & Burst Pipe Repair Resolution Within 48h (Demo)",
                description = "Percentage of urgent water service disruption tickets resolved within the 48-hour municipal SLA.",
                category = "SERVICE_DELIVERY",
                responsibleDepartmentId = waterDept.departmentId,
                ownerUserId = managerUser.user.userId,
                unitOfMeasurement = "%",
                direction = IndicatorDirection.HIGHER_IS_BETTER.code,
                reportingFrequency = "QUARTERLY",
                isActive = true,
                isDemonstrationData = true,
                createdAtEpochMillis = now - 30L * 86_400_000L,
                updatedAtEpochMillis = now - 2L * 86_400_000L
            )
        )
        if (ind1Id > 0L) {
            val tgt1Id = dao.insertPerformanceTargetIgnore(
                PerformanceTargetEntity(
                    indicatorId = ind1Id,
                    reportingPeriod = "2026-Q4",
                    targetValue = 90.0,
                    warningThresholdValue = 82.0,
                    periodStartEpochDay = todayEpochDay - 60L,
                    periodEndEpochDay = todayEpochDay + 30L,
                    targetRationale = "SDBIP target: ≥90% urgent water bursts restored within 48 hours (Demo).",
                    isDemonstrationData = true,
                    setByUserId = complianceUser.user.userId,
                    createdAtEpochMillis = now - 30L * 86_400_000L,
                    updatedAtEpochMillis = now - 30L * 86_400_000L
                )
            )
            val eval1 = ComplianceRiskPerformancePolicy.evaluatePerformance(
                actualValue = 92.5,
                targetValue = 90.0,
                warningThresholdValue = 82.0,
                direction = IndicatorDirection.HIGHER_IS_BETTER,
                unitOfMeasurement = "%"
            )
            val res1Id = dao.insertPerformanceResultIgnore(
                PerformanceResultEntity(
                    indicatorId = ind1Id,
                    targetId = tgt1Id.takeIf { it > 0L },
                    reportingPeriod = "2026-Q4",
                    actualValue = 92.5,
                    dataClassification = "ACTUAL_VERIFIED",
                    performanceStatus = eval1.status.code,
                    calculationNote = eval1.explanation,
                    isDemonstrationData = false,
                    recordedByUserId = managerUser.user.userId,
                    recordedAtEpochMillis = now - 2L * 86_400_000L
                )
            )
            if (res1Id > 0L) {
                dao.insertPerformanceEvidenceIgnore(
                    PerformanceEvidenceEntity(
                        resultId = res1Id,
                        indicatorId = ind1Id,
                        title = "Q4 Water Dispatch SLA Completion Extract (Demo)",
                        description = "Verified job completion log summary supporting 92.5% 48-hour SLA compliance.",
                        fileName = "water_sla_q4_extract_demo.pdf",
                        relativeStoragePath = "performance_evidence/demo_water_sla_q4.pdf",
                        mimeType = "application/pdf",
                        fileSizeBytes = 142_800L,
                        isDemonstrationData = true,
                        uploadedByUserId = managerUser.user.userId,
                        uploadedAtEpochMillis = now - 2L * 86_400_000L
                    )
                )
            }
        }

        val ind2Id = dao.insertPerformanceIndicatorIgnore(
            PerformanceIndicatorEntity(
                indicatorCode = "KPI-DEMO-002",
                title = "Unplanned Electricity Feeder Outage Hours (Demo)",
                description = "Average cumulative unplanned feeder outage duration per ward during the reporting period.",
                category = "RELIABILITY",
                responsibleDepartmentId = elecDept.departmentId,
                ownerUserId = supervisorUser.user.userId,
                unitOfMeasurement = "hrs",
                direction = IndicatorDirection.LOWER_IS_BETTER.code,
                reportingFrequency = "QUARTERLY",
                isActive = true,
                isDemonstrationData = true,
                createdAtEpochMillis = now - 25L * 86_400_000L,
                updatedAtEpochMillis = now - 4L * 86_400_000L
            )
        )
        if (ind2Id > 0L) {
            val tgt2Id = dao.insertPerformanceTargetIgnore(
                PerformanceTargetEntity(
                    indicatorId = ind2Id,
                    reportingPeriod = "2026-Q4",
                    targetValue = 12.0,
                    warningThresholdValue = 16.0,
                    periodStartEpochDay = todayEpochDay - 60L,
                    periodEndEpochDay = todayEpochDay + 30L,
                    targetRationale = "Keep average unplanned outage ≤12 hours; alert band above 16 hours (Demo).",
                    isDemonstrationData = true,
                    setByUserId = complianceUser.user.userId,
                    createdAtEpochMillis = now - 25L * 86_400_000L,
                    updatedAtEpochMillis = now - 25L * 86_400_000L
                )
            )
            val eval2 = ComplianceRiskPerformancePolicy.evaluatePerformance(
                actualValue = 14.5,
                targetValue = 12.0,
                warningThresholdValue = 16.0,
                direction = IndicatorDirection.LOWER_IS_BETTER,
                unitOfMeasurement = "hrs"
            )
            dao.insertPerformanceResultIgnore(
                PerformanceResultEntity(
                    indicatorId = ind2Id,
                    targetId = tgt2Id.takeIf { it > 0L },
                    reportingPeriod = "2026-Q4",
                    actualValue = 14.5,
                    dataClassification = "ESTIMATED",
                    performanceStatus = eval2.status.code,
                    calculationNote = "${eval2.explanation} · Provisional SCADA estimate pending substation meter audit.",
                    isDemonstrationData = false,
                    recordedByUserId = supervisorUser.user.userId,
                    recordedAtEpochMillis = now - 4L * 86_400_000L
                )
            )
        }

        val ind3Id = dao.insertPerformanceIndicatorIgnore(
            PerformanceIndicatorEntity(
                indicatorCode = "KPI-DEMO-003",
                title = "Supplier Invoice Settlement Within 30 Days (Demo)",
                description = "Percentage of compliant supplier invoices paid within the statutory 30-day MFMA threshold.",
                category = "FINANCIAL_COMPLIANCE",
                responsibleDepartmentId = financeDept.departmentId,
                ownerUserId = financeUser.user.userId,
                unitOfMeasurement = "%",
                direction = IndicatorDirection.HIGHER_IS_BETTER.code,
                reportingFrequency = "MONTHLY",
                isActive = true,
                isDemonstrationData = true,
                createdAtEpochMillis = now - 20L * 86_400_000L,
                updatedAtEpochMillis = now - 1L * 86_400_000L
            )
        )
        if (ind3Id > 0L) {
            val tgt3Id = dao.insertPerformanceTargetIgnore(
                PerformanceTargetEntity(
                    indicatorId = ind3Id,
                    reportingPeriod = "2026-11",
                    targetValue = 95.0,
                    warningThresholdValue = 88.0,
                    periodStartEpochDay = todayEpochDay - 28L,
                    periodEndEpochDay = todayEpochDay + 2L,
                    targetRationale = "MFMA Section 65(2)(e) 30-day creditor settlement benchmark (Demo).",
                    isDemonstrationData = true,
                    setByUserId = complianceUser.user.userId,
                    createdAtEpochMillis = now - 20L * 86_400_000L,
                    updatedAtEpochMillis = now - 20L * 86_400_000L
                )
            )
            val eval3 = ComplianceRiskPerformancePolicy.evaluatePerformance(
                actualValue = 84.0,
                targetValue = 95.0,
                warningThresholdValue = 88.0,
                direction = IndicatorDirection.HIGHER_IS_BETTER,
                unitOfMeasurement = "%"
            )
            dao.insertPerformanceResultIgnore(
                PerformanceResultEntity(
                    indicatorId = ind3Id,
                    targetId = tgt3Id.takeIf { it > 0L },
                    reportingPeriod = "2026-11",
                    actualValue = 84.0,
                    dataClassification = "DEMONSTRATION",
                    performanceStatus = eval3.status.code,
                    calculationNote = "${eval3.explanation} · Sample demonstration baseline record.",
                    isDemonstrationData = true,
                    recordedByUserId = financeUser.user.userId,
                    recordedAtEpochMillis = now - 1L * 86_400_000L
                )
            )
        }
    }

    private suspend fun seedWorkforceSchedulingFoundationIfNeeded(now: Long) {
        val dao = database.workforceSchedulingDao()
        if (dao.getShiftCount() > 0 || dao.getFieldTaskCount() > 0) return

        val departments = database.departmentDao().getActiveDepartments()
        if (departments.isEmpty()) return
        val allUsers = database.userDao().getAllUsersWithRoles()
        if (allUsers.isEmpty()) return

        val managerUser = allUsers.firstOrNull { u ->
            u.roles.any {
                it.roleCode == UserRoleType.DEPARTMENT_MANAGER.roleCode ||
                    it.roleCode == UserRoleType.ADMINISTRATOR.roleCode
            }
        } ?: allUsers.first()

        val supervisorUser = allUsers.firstOrNull { u ->
            u.roles.any { it.roleCode == UserRoleType.SUPERVISOR.roleCode }
        } ?: allUsers.firstOrNull { it.user.userId != managerUser.user.userId } ?: managerUser

        val technicianUser = allUsers.firstOrNull { u ->
            u.roles.any { it.roleCode == UserRoleType.TECHNICIAN.roleCode }
        } ?: allUsers.lastOrNull { it.user.userId != supervisorUser.user.userId } ?: supervisorUser

        val waterDept = departments.firstOrNull { it.departmentCode == "WATER_SANITATION" } ?: departments.first()
        val elecDept = departments.firstOrNull { it.departmentCode == "ELECTRICITY" } ?: departments.first()
        val roadsDept = departments.firstOrNull { it.departmentCode == "ROADS_TRANSPORT" } ?: departments.first()
        val todayEpochDay = LocalDate.now().toEpochDay()

        // 1. Work Shifts & Non-Overlapping Shift Assignments (Demo)
        val shift1Id = dao.insertShiftIgnore(
            WorkShiftEntity(
                shiftCode = "SHF-DEMO-001",
                title = "Morning Bulk Water & Reticulation Shift (Demo)",
                departmentId = waterDept.departmentId,
                locationName = "Northern Water Works Depot",
                shiftDateEpochDay = todayEpochDay,
                startMinutesOfDay = 7 * 60 + 30,
                endMinutesOfDay = 15 * 60 + 30,
                shiftStatus = "IN_PROGRESS",
                supervisorUserId = supervisorUser.user.userId,
                notes = "Primary valve inspection and emergency main crew roster (Demo).",
                isDemonstrationData = true,
                createdByUserId = managerUser.user.userId,
                createdAtEpochMillis = now - 24L * 3_600_000L,
                updatedAtEpochMillis = now - 2L * 3_600_000L
            )
        )
        if (shift1Id > 0L) {
            dao.insertShiftAssignmentIgnore(
                ShiftAssignmentEntity(
                    shiftId = shift1Id,
                    employeeUserId = technicianUser.user.userId,
                    assignedRoleLabel = "LEAD_TECHNICIAN",
                    assignmentStatus = "ON_DUTY",
                    acknowledgedAtEpochMillis = now - 3L * 3_600_000L,
                    notes = "Assigned to Northern Depot Zone A response crew (Demo).",
                    isDemonstrationData = true,
                    assignedByUserId = managerUser.user.userId,
                    assignedAtEpochMillis = now - 20L * 3_600_000L,
                    updatedAtEpochMillis = now - 3L * 3_600_000L
                )
            )
            if (supervisorUser.user.userId != technicianUser.user.userId) {
                dao.insertShiftAssignmentIgnore(
                    ShiftAssignmentEntity(
                        shiftId = shift1Id,
                        employeeUserId = supervisorUser.user.userId,
                        assignedRoleLabel = "SUPERVISOR",
                        assignmentStatus = "ON_DUTY",
                        acknowledgedAtEpochMillis = now - 3L * 3_600_000L,
                        notes = "Field oversight lead (Demo).",
                        isDemonstrationData = true,
                        assignedByUserId = managerUser.user.userId,
                        assignedAtEpochMillis = now - 20L * 3_600_000L,
                        updatedAtEpochMillis = now - 3L * 3_600_000L
                    )
                )
            }
        }

        val shift2Id = dao.insertShiftIgnore(
            WorkShiftEntity(
                shiftCode = "SHF-DEMO-002",
                title = "Evening Substation Standby Shift (Demo)",
                departmentId = elecDept.departmentId,
                locationName = "Westview 11kV Control Yard",
                shiftDateEpochDay = todayEpochDay,
                startMinutesOfDay = 16 * 60,
                endMinutesOfDay = 22 * 60,
                shiftStatus = "SCHEDULED",
                supervisorUserId = supervisorUser.user.userId,
                notes = "Non-overlapping evening standby switching team (Demo).",
                isDemonstrationData = true,
                createdByUserId = managerUser.user.userId,
                createdAtEpochMillis = now - 18L * 3_600_000L,
                updatedAtEpochMillis = now - 18L * 3_600_000L
            )
        )
        if (shift2Id > 0L) {
            dao.insertShiftAssignmentIgnore(
                ShiftAssignmentEntity(
                    shiftId = shift2Id,
                    employeeUserId = managerUser.user.userId,
                    assignedRoleLabel = "SUPERVISOR",
                    assignmentStatus = "SCHEDULED",
                    notes = "Evening duty standby officer (Demo).",
                    isDemonstrationData = true,
                    assignedByUserId = managerUser.user.userId,
                    assignedAtEpochMillis = now - 18L * 3_600_000L,
                    updatedAtEpochMillis = now - 18L * 3_600_000L
                )
            )
        }

        dao.insertShiftIgnore(
            WorkShiftEntity(
                shiftCode = "SHF-DEMO-003",
                title = "Tomorrow Arterial Road Patching Roster (Demo)",
                departmentId = roadsDept.departmentId,
                locationName = "Central Asphalt Yard",
                shiftDateEpochDay = todayEpochDay + 1L,
                startMinutesOfDay = 8 * 60,
                endMinutesOfDay = 16 * 60 + 30,
                shiftStatus = "SCHEDULED",
                supervisorUserId = supervisorUser.user.userId,
                notes = "Scheduled daytime resurfacing and signage crew (Demo).",
                isDemonstrationData = true,
                createdByUserId = managerUser.user.userId,
                createdAtEpochMillis = now - 10L * 3_600_000L,
                updatedAtEpochMillis = now - 10L * 3_600_000L
            )
        )

        // 2. Approved Workforce Availability / Absence Block (Demo)
        dao.insertAvailabilityIgnore(
            WorkforceAvailabilityEntity(
                employeeUserId = technicianUser.user.userId,
                departmentId = waterDept.departmentId,
                startDateEpochDay = todayEpochDay + 3L,
                endDateEpochDay = todayEpochDay + 4L,
                availabilityType = "TRAINING",
                approvalStatus = "APPROVED",
                reason = "Confined-space safety & pressure testing refresher course (Demo).",
                approvedByUserId = managerUser.user.userId,
                approvedAtEpochMillis = now - 48L * 3_600_000L,
                isDemonstrationData = true,
                createdByUserId = technicianUser.user.userId,
                createdAtEpochMillis = now - 72L * 3_600_000L,
                updatedAtEpochMillis = now - 48L * 3_600_000L
            )
        )

        // 3. Local Single-Device Prototype Attendance Records (Demo)
        dao.insertAttendanceIgnore(
            EmployeeAttendanceEntity(
                employeeUserId = technicianUser.user.userId,
                shiftId = shift1Id.takeIf { it > 0L },
                attendanceDateEpochDay = todayEpochDay,
                clockInEpochMillis = now - 3L * 3_600_000L,
                clockOutEpochMillis = null,
                attendanceStatus = "CLOCKED_IN",
                reasonNote = "Morning depot briefing completed on time (Local Prototype Demo).",
                isLocalPrototypeRecord = true,
                isDemonstrationData = true,
                recordedByUserId = technicianUser.user.userId,
                createdAtEpochMillis = now - 3L * 3_600_000L,
                updatedAtEpochMillis = now - 3L * 3_600_000L
            )
        )
        if (supervisorUser.user.userId != technicianUser.user.userId) {
            dao.insertAttendanceIgnore(
                EmployeeAttendanceEntity(
                    employeeUserId = supervisorUser.user.userId,
                    shiftId = shift1Id.takeIf { it > 0L },
                    attendanceDateEpochDay = todayEpochDay,
                    clockInEpochMillis = now - 3L * 3_600_000L,
                    clockOutEpochMillis = null,
                    attendanceStatus = "PRESENT",
                    reasonNote = "On-site field inspection roster supervision (Local Prototype Demo).",
                    isLocalPrototypeRecord = true,
                    isDemonstrationData = true,
                    recordedByUserId = managerUser.user.userId,
                    createdAtEpochMillis = now - 3L * 3_600_000L,
                    updatedAtEpochMillis = now - 3L * 3_600_000L
                )
            )
        }

        // 4. Field Tasks + Assignments + Progress Updates + Evidence + Status History (Demo)
        val task1Id = dao.insertFieldTaskIgnore(
            FieldTaskEntity(
                taskReference = "FTSK-DEMO-001",
                title = "Zone A Bulk Water Pressure & Valve Pit Inspection (Demo)",
                description = "Inspect PRV chambers along Main Road North, flush air release valves, and record residual pressure readings.",
                departmentId = waterDept.departmentId,
                locationDescription = "Main Road North · PRV Chambers 1–4",
                latitude = -26.1952,
                longitude = 28.0341,
                priority = "HIGH",
                dueDateEpochDay = todayEpochDay + 1L,
                taskCategory = "FIELD_INSPECTION",
                requiredTeamLabel = "Water Ops Crew Alpha",
                taskStatus = "IN_PROGRESS",
                materialsUsedSummary = "2x 50mm flange gaskets, PTFE tape, valve chamber grease",
                isDemonstrationData = true,
                createdByUserId = supervisorUser.user.userId,
                createdAtEpochMillis = now - 20L * 3_600_000L,
                updatedAtEpochMillis = now - 2L * 3_600_000L
            )
        )
        if (task1Id > 0L) {
            dao.insertFieldTaskAssignmentIgnore(
                FieldTaskAssignmentEntity(
                    taskId = task1Id,
                    employeeUserId = technicianUser.user.userId,
                    teamName = "Water Ops Crew Alpha",
                    assignmentRole = "LEAD",
                    assignmentStatus = "ACTIVE",
                    acknowledgedAtEpochMillis = now - 4L * 3_600_000L,
                    isActive = true,
                    isDemonstrationData = true,
                    assignedByUserId = supervisorUser.user.userId,
                    assignedAtEpochMillis = now - 19L * 3_600_000L,
                    updatedAtEpochMillis = now - 4L * 3_600_000L
                )
            )
            dao.insertFieldTaskUpdateIgnore(
                FieldTaskUpdateEntity(
                    taskId = task1Id,
                    updatedByUserId = technicianUser.user.userId,
                    updateType = "STARTED",
                    progressPercentage = 30,
                    progressNote = "Arrived at PRV Chamber 1, isolated bypass and checked strainer.",
                    materialsUsedSummary = "PTFE tape",
                    isDemonstrationData = true,
                    createdAtEpochMillis = now - 3L * 3_600_000L
                )
            )
            dao.insertFieldTaskUpdateIgnore(
                FieldTaskUpdateEntity(
                    taskId = task1Id,
                    updatedByUserId = technicianUser.user.userId,
                    updateType = "PROGRESS_UPDATE",
                    progressPercentage = 65,
                    progressNote = "Chambers 1–3 serviced and pressure tested at 4.2 bar; Chamber 4 underway.",
                    materialsUsedSummary = "2x 50mm flange gaskets, PTFE tape, valve chamber grease",
                    isDemonstrationData = true,
                    createdAtEpochMillis = now - 2L * 3_600_000L
                )
            )
            dao.insertFieldTaskEvidenceIgnore(
                FieldTaskEvidenceEntity(
                    taskId = task1Id,
                    evidenceType = "SIMULATED_SITE_PHOTO",
                    caption = "PRV Chamber 2 flange replacement & pressure gauge check (Demo)",
                    fileName = "prv_chamber2_demo.jpg",
                    relativeStoragePath = "field_task_evidence/demo_prv_chamber2.jpg",
                    mimeType = "image/jpeg",
                    fileSizeBytes = 128_400L,
                    isDemonstrationData = true,
                    uploadedByUserId = technicianUser.user.userId,
                    uploadedAtEpochMillis = now - 2L * 3_600_000L
                )
            )
            dao.insertFieldTaskStatusHistoryIgnore(
                FieldTaskStatusHistoryEntity(
                    taskId = task1Id,
                    previousStatus = "ASSIGNED",
                    newStatus = "IN_PROGRESS",
                    changedByUserId = technicianUser.user.userId,
                    actorRoleCode = UserRoleType.TECHNICIAN.roleCode,
                    changeNotes = "Acknowledged and started scheduled PRV inspection route (Demo).",
                    isDemonstrationData = true,
                    changedAtEpochMillis = now - 3L * 3_600_000L
                )
            )
        }

        val task2Id = dao.insertFieldTaskIgnore(
            FieldTaskEntity(
                taskReference = "FTSK-DEMO-002",
                title = "Westview Mini-Substation Lockout & Thermal Verification (Demo)",
                description = "Perform infrared thermal imaging across feeder pillars 1–6 and verify danger signage.",
                departmentId = elecDept.departmentId,
                locationDescription = "Westview Extension 3 · Feeders 1–6",
                priority = "HIGH",
                dueDateEpochDay = todayEpochDay,
                taskCategory = "SAFETY_SWEEP",
                requiredTeamLabel = "Electrical Protection Unit",
                taskStatus = "COMPLETION_SUBMITTED",
                completionSummary = "All 6 mini-substation pillars scanned; normal operating temperatures under 46°C; damaged padlock replaced on Pillar 4 (Demo).",
                materialsUsedSummary = "1x Heavy-duty brass substation padlock, 6x warning decals",
                isDemonstrationData = true,
                createdByUserId = managerUser.user.userId,
                createdAtEpochMillis = now - 36L * 3_600_000L,
                updatedAtEpochMillis = now - 1L * 3_600_000L
            )
        )
        if (task2Id > 0L) {
            dao.insertFieldTaskAssignmentIgnore(
                FieldTaskAssignmentEntity(
                    taskId = task2Id,
                    employeeUserId = technicianUser.user.userId,
                    teamName = "Electrical Protection Unit",
                    assignmentRole = "LEAD",
                    assignmentStatus = "ACTIVE",
                    acknowledgedAtEpochMillis = now - 26L * 3_600_000L,
                    isActive = true,
                    isDemonstrationData = true,
                    assignedByUserId = managerUser.user.userId,
                    assignedAtEpochMillis = now - 34L * 3_600_000L,
                    updatedAtEpochMillis = now - 26L * 3_600_000L
                )
            )
            dao.insertFieldTaskUpdateIgnore(
                FieldTaskUpdateEntity(
                    taskId = task2Id,
                    updatedByUserId = technicianUser.user.userId,
                    updateType = "COMPLETION_SUBMITTED",
                    progressPercentage = 100,
                    progressNote = "Completed thermal scan and replaced Pillar 4 padlock; ready for supervisor sign-off.",
                    materialsUsedSummary = "1x Heavy-duty brass substation padlock, 6x warning decals",
                    isDemonstrationData = true,
                    createdAtEpochMillis = now - 1L * 3_600_000L
                )
            )
            dao.insertFieldTaskStatusHistoryIgnore(
                FieldTaskStatusHistoryEntity(
                    taskId = task2Id,
                    previousStatus = "IN_PROGRESS",
                    newStatus = "COMPLETION_SUBMITTED",
                    changedByUserId = technicianUser.user.userId,
                    actorRoleCode = UserRoleType.TECHNICIAN.roleCode,
                    changeNotes = "Completion report submitted for independent supervisor review (Demo).",
                    isDemonstrationData = true,
                    changedAtEpochMillis = now - 1L * 3_600_000L
                )
            )
        }

        dao.insertFieldTaskIgnore(
            FieldTaskEntity(
                taskReference = "FTSK-DEMO-003",
                title = "Stormwater Culvert Desilting & Guardrail Check (Demo)",
                description = "Inspect silt build-up and clear debris screens ahead of weekend rainfall forecast.",
                departmentId = roadsDept.departmentId,
                locationDescription = "Civic Creek Crossing · Ward 4",
                priority = "URGENT",
                dueDateEpochDay = todayEpochDay - 1L, // Overdue & Unassigned
                taskCategory = "INFRASTRUCTURE_CHECK",
                requiredTeamLabel = "Roads Drainage Crew",
                taskStatus = "UNASSIGNED",
                isDemonstrationData = true,
                createdByUserId = managerUser.user.userId,
                createdAtEpochMillis = now - 48L * 3_600_000L,
                updatedAtEpochMillis = now - 48L * 3_600_000L
            )
        )

        val task4Id = dao.insertFieldTaskIgnore(
            FieldTaskEntity(
                taskReference = "FTSK-DEMO-004",
                title = "Civic Depot Fire Hydrant Flow Audit (Demo)",
                description = "Verify static pressure and flush test results for municipal depot perimeter hydrants.",
                departmentId = waterDept.departmentId,
                locationDescription = "Civic Operations Depot",
                priority = "MEDIUM",
                dueDateEpochDay = todayEpochDay - 2L,
                taskCategory = "METER_AUDIT",
                requiredTeamLabel = "Water Ops Crew Alpha",
                taskStatus = "APPROVED_COMPLETED",
                completionSummary = "All 4 perimeter hydrants tested clear with 5.1 bar static pressure (Demo).",
                materialsUsedSummary = "2x Hydrant cap chains",
                supervisorReviewNotes = "Verified pressure log and cap installations on site (Demo).",
                reviewedByUserId = supervisorUser.user.userId,
                reviewedAtEpochMillis = now - 12L * 3_600_000L,
                isDemonstrationData = true,
                createdByUserId = managerUser.user.userId,
                createdAtEpochMillis = now - 96L * 3_600_000L,
                updatedAtEpochMillis = now - 12L * 3_600_000L
            )
        )
        if (task4Id > 0L) {
            dao.insertFieldTaskStatusHistoryIgnore(
                FieldTaskStatusHistoryEntity(
                    taskId = task4Id,
                    previousStatus = "COMPLETION_SUBMITTED",
                    newStatus = "APPROVED_COMPLETED",
                    changedByUserId = supervisorUser.user.userId,
                    actorRoleCode = UserRoleType.SUPERVISOR.roleCode,
                    changeNotes = "Supervisor verified flow readings and closed task (Demo).",
                    isDemonstrationData = true,
                    changedAtEpochMillis = now - 12L * 3_600_000L
                )
            )
        }
    }

    private suspend fun seedSystemAdminFoundationIfNeeded(now: Long) {
        val sysAdminDao = database.systemAdminDao()
        val rolesByCode = database.roleDao().getAllRoles().associateBy { it.roleCode }
        val permissionsByCode = database.permissionDao().getAllPermissions().associateBy { it.permissionCode }

        val rolePermissionsToSeed = buildList {
            UserRoleType.entries.forEach { roleType ->
                val roleEntity = rolesByCode[roleType.roleCode] ?: return@forEach
                MsmpAccessControl.defaultPermissionCodesForRole(roleType).forEach { permCode ->
                    val permEntity = permissionsByCode[permCode] ?: return@forEach
                    add(
                        RolePermissionEntity(
                            roleId = roleEntity.roleId,
                            permissionId = permEntity.permissionId,
                            isGranted = true,
                            isDemonstrationData = true,
                            updatedByUserId = null,
                            updatedAtEpochMillis = now
                        )
                    )
                }
            }
        }
        if (rolePermissionsToSeed.isNotEmpty()) {
            sysAdminDao.insertRolePermissionsIgnore(rolePermissionsToSeed)
        }

        sysAdminDao.insertSettingsIgnore(
            listOf(
                SystemSettingEntity(
                    settingKey = "MUNICIPAL_NAME",
                    settingCategory = SystemSettingCategory.MUNICIPAL_DETAILS.code,
                    settingLabel = "Municipality Display Name",
                    settingValue = "Civic Metropolitan Municipality (Demo)",
                    valueType = SystemSettingValueType.TEXT.code,
                    description = "Official municipal name displayed across reports and platform headers.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                ),
                SystemSettingEntity(
                    settingKey = "MUNICIPAL_REGISTRATION_CODE",
                    settingCategory = SystemSettingCategory.MUNICIPAL_DETAILS.code,
                    settingLabel = "Municipal Code",
                    settingValue = "MUN-ZA-001",
                    valueType = SystemSettingValueType.TEXT.code,
                    description = "Statutory local authority identifier used on local prototype outputs.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                ),
                SystemSettingEntity(
                    settingKey = "MUNICIPAL_SUPPORT_EMAIL",
                    settingCategory = SystemSettingCategory.MUNICIPAL_DETAILS.code,
                    settingLabel = "Support Contact Email",
                    settingValue = "support@msmp.local",
                    valueType = SystemSettingValueType.TEXT.code,
                    description = "Internal prototype municipal helpdesk email shown in user guidance.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                ),
                SystemSettingEntity(
                    settingKey = "DEPARTMENT_DEFAULT_OFFICE",
                    settingCategory = SystemSettingCategory.DEPARTMENTS.code,
                    settingLabel = "Default Department Precinct",
                    settingValue = "Civic Centre · Operations Wing",
                    valueType = SystemSettingValueType.TEXT.code,
                    description = "Default work location assigned when creating new municipal departments.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                ),
                SystemSettingEntity(
                    settingKey = "DEPARTMENT_REQUIRE_HEAD_APPROVAL",
                    settingCategory = SystemSettingCategory.DEPARTMENTS.code,
                    settingLabel = "Require Department Manager Oversight",
                    settingValue = "true",
                    valueType = SystemSettingValueType.BOOLEAN.code,
                    description = "Indicates departmental operational sign-off policy for workforce and procurement.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                ),
                SystemSettingEntity(
                    settingKey = "NOTIFICATIONS_IN_APP_ENABLED",
                    settingCategory = SystemSettingCategory.NOTIFICATIONS.code,
                    settingLabel = "In-App Notification Centre Enabled",
                    settingValue = "true",
                    valueType = SystemSettingValueType.BOOLEAN.code,
                    description = "Enables local in-app notifications stored on this device.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                ),
                SystemSettingEntity(
                    settingKey = "NOTIFICATIONS_RETENTION_DAYS",
                    settingCategory = SystemSettingCategory.NOTIFICATIONS.code,
                    settingLabel = "Notification Retention Window (Days)",
                    settingValue = "180",
                    valueType = SystemSettingValueType.INTEGER.code,
                    description = "Recommended retention period for local prototype notification records.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                ),
                SystemSettingEntity(
                    settingKey = "REF_PREFIX_MAINTENANCE",
                    settingCategory = SystemSettingCategory.REFERENCE_NUMBERING.code,
                    settingLabel = "Maintenance Request Prefix",
                    settingValue = "MNT",
                    valueType = SystemSettingValueType.TEXT.code,
                    description = "Standard reference prefix for citizen maintenance service requests.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                ),
                SystemSettingEntity(
                    settingKey = "REF_PREFIX_INVOICE",
                    settingCategory = SystemSettingCategory.REFERENCE_NUMBERING.code,
                    settingLabel = "Finance Invoice Prefix",
                    settingValue = "INV",
                    valueType = SystemSettingValueType.TEXT.code,
                    description = "Standard reference prefix for municipal billing invoices.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                ),
                SystemSettingEntity(
                    settingKey = "REF_PREFIX_PURCHASE_ORDER",
                    settingCategory = SystemSettingCategory.REFERENCE_NUMBERING.code,
                    settingLabel = "Purchase Order Prefix",
                    settingValue = "PO",
                    valueType = SystemSettingValueType.TEXT.code,
                    description = "Standard reference prefix for procurement purchase orders.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                ),
                SystemSettingEntity(
                    settingKey = "DOCUMENT_ALLOWED_EXTENSIONS",
                    settingCategory = SystemSettingCategory.DOCUMENT_TYPES.code,
                    settingLabel = "Allowed Document Extensions",
                    settingValue = "pdf,jpg,jpeg,png,webp,txt",
                    valueType = SystemSettingValueType.CSV.code,
                    description = "Comma-separated extensions enforced alongside MIME checks by AttachmentStorageManager.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                ),
                SystemSettingEntity(
                    settingKey = "DOCUMENT_MAX_FILE_SIZE_MB",
                    settingCategory = SystemSettingCategory.DOCUMENT_TYPES.code,
                    settingLabel = "Max Document Size (MB)",
                    settingValue = "10",
                    valueType = SystemSettingValueType.INTEGER.code,
                    description = "Maximum allowed attachment size in megabytes for managed documents.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                ),
                SystemSettingEntity(
                    settingKey = "DEMO_MODE_BANNER_ENABLED",
                    settingCategory = SystemSettingCategory.DEMO_DATA.code,
                    settingLabel = "Display Prototype / Demo Disclaimers",
                    settingValue = "true",
                    valueType = SystemSettingValueType.BOOLEAN.code,
                    description = "Displays clear local single-device Room prototype and demonstration-data notices.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                ),
                SystemSettingEntity(
                    settingKey = "AUTH_MAX_FAILED_ATTEMPTS",
                    settingCategory = SystemSettingCategory.SECURITY_POLICY.code,
                    settingLabel = "Lockout Failed Sign-In Threshold",
                    settingValue = "5",
                    valueType = SystemSettingValueType.INTEGER.code,
                    description = "Consecutive failed login attempts before local demo account lockout activates.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                ),
                SystemSettingEntity(
                    settingKey = "AUTH_LOCKOUT_MINUTES",
                    settingCategory = SystemSettingCategory.SECURITY_POLICY.code,
                    settingLabel = "Lockout Duration (Minutes)",
                    settingValue = "5",
                    valueType = SystemSettingValueType.INTEGER.code,
                    description = "Minutes a locked demonstration account remains blocked after exceeding threshold.",
                    isSensitive = false,
                    isDemonstrationData = true,
                    updatedAtEpochMillis = now
                )
            )
        )

        if (sysAdminDao.countAuditLogs() == 0) {
            sysAdminDao.insertAuditLogsIgnore(
                listOf(
                    AuditLogEntity(
                        actorUserId = null,
                        actorName = "MSMP Local Seeder (Demo)",
                        actorEmail = "system@msmp.local",
                        actorRoleCode = "SYSTEM",
                        actionType = AuditActionType.SYSTEM_CONFIG_UPDATED.code,
                        moduleCode = MODULE_SYSTEM_ADMIN,
                        recordReference = "RBAC-MATRIX-16",
                        targetUserId = null,
                        summary = "Initialised centralised RBAC matrix across all 16 municipal roles (Demo).",
                        details = "Seeded non-privileged citizen/candidate isolation and System Administrator separation of duties without hardcoded passwords.",
                        isImmutableRecord = true,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now - 3_600_000L
                    )
                )
            )
            sysAdminDao.insertSecurityEventsIgnore(
                listOf(
                    SecurityEventEntity(
                        eventType = SecurityEventType.UNAUTHORIZED_ACCESS_ATTEMPT.code,
                        severity = SecuritySeverity.LOW.code,
                        actorUserId = null,
                        actorIdentifier = "local-prototype-baseline",
                        actorRoleCode = "SYSTEM",
                        moduleCode = MODULE_SYSTEM_ADMIN,
                        recordReference = "SEC-BASELINE-01",
                        description = "Local prototype security baseline initialised: PBKDF2-SHA256 hashing active, Android allowBackup disabled, Room local-only storage active (Demo).",
                        resolutionStatus = SecurityResolutionStatus.ACKNOWLEDGED.code,
                        reviewedByUserId = null,
                        reviewNotes = "Baseline local prototype advisory for single-device storage.",
                        reviewedAtEpochMillis = now - 3_600_000L,
                        isDemonstrationData = true,
                        createdAtEpochMillis = now - 3_600_000L
                    )
                )
            )
        }
    }

    private companion object {
        const val MODULE_IDENTITY = "MOD_01_IDENTITY"
        const val MODULE_MAINTENANCE = "MOD_02_MAINTENANCE"
        const val MODULE_FACILITY_BOOKING = "MOD_03_FACILITY_BOOKING"
        const val MODULE_HR_RECRUITMENT = "MOD_04_HR_RECRUITMENT"
        const val MODULE_EMPLOYEE_ORG = "MOD_05_EMPLOYEE_DEPT"
        const val MODULE_NOTIFICATIONS_DOCUMENTS = "MOD_06_NOTIFICATIONS_DOCS"
        const val MODULE_FINANCE = "MOD_07_FINANCE"
        const val MODULE_SYSTEM_ADMIN = "MOD_08_SYSTEM_ADMIN"
        const val MODULE_COMPLAINTS_APPEALS = "MOD_09_COMPLAINTS_APPEALS"
        const val MODULE_GIS_ASSETS = "MOD_10_GIS_ASSETS"
        const val MODULE_FLEET = "MOD_11_FLEET"
        const val MODULE_INVENTORY = "MOD_12_INVENTORY"
        const val MODULE_PROJECTS = "MOD_13_PROJECTS"
        const val MODULE_PROCUREMENT = "MOD_14_PROCUREMENT"
        const val MODULE_COMPLIANCE_RISK_PERF = "MOD_15_COMPLIANCE_RISK_PERF"
        const val MODULE_WORKFORCE_FIELD = "MOD_16_WORKFORCE_FIELD"
    }
}
