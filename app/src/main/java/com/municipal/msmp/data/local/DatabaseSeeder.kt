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
import com.municipal.msmp.data.local.entity.FuelTransactionEntity
import com.municipal.msmp.data.local.entity.GeographicReferenceEntity
import com.municipal.msmp.data.local.entity.JobTitleEntity
import com.municipal.msmp.data.local.entity.JobVacancyEntity
import com.municipal.msmp.data.local.entity.MaintenanceCategoryEntity
import com.municipal.msmp.data.local.entity.MaintenanceCompletionChecklistEntity
import com.municipal.msmp.data.local.entity.MunicipalAssetEntity
import com.municipal.msmp.data.local.entity.MunicipalSuburbEntity
import com.municipal.msmp.data.local.entity.MunicipalWardEntity
import com.municipal.msmp.data.local.entity.PermissionEntity
import com.municipal.msmp.data.local.entity.PublicAnnouncementEntity
import com.municipal.msmp.data.local.entity.PublicConsultationEntity
import com.municipal.msmp.data.local.entity.ReportingRelationshipEntity
import com.municipal.msmp.data.local.entity.RoleEntity
import com.municipal.msmp.data.local.entity.VehicleAssignmentEntity
import com.municipal.msmp.data.local.entity.VehicleDriverEntity
import com.municipal.msmp.data.local.entity.VehicleEntity
import com.municipal.msmp.data.local.entity.VehicleMaintenanceEntity
import com.municipal.msmp.data.local.entity.VehicleServiceEntity
import com.municipal.msmp.data.local.entity.VehicleStatusHistoryEntity
import com.municipal.msmp.data.local.entity.VehicleTripEntity
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AssetCategoryCode
import com.municipal.msmp.domain.model.AssetConditionRating
import com.municipal.msmp.domain.model.AssetOperationalStatus
import com.municipal.msmp.domain.model.ComplaintCategoryCode
import com.municipal.msmp.domain.model.DocumentCategoryCode
import com.municipal.msmp.domain.model.LocationCaptureSource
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
    }
}
