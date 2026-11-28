package com.municipal.msmp.data.local

import androidx.room.withTransaction
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.EmployeeProfileEntity
import com.municipal.msmp.data.local.entity.MaintenanceCategoryEntity
import com.municipal.msmp.data.local.entity.MaintenanceCompletionChecklistEntity
import com.municipal.msmp.data.local.entity.PermissionEntity
import com.municipal.msmp.data.local.entity.RoleEntity
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.UserRoleType
import java.util.Locale

/**
 * Seeds all 16 municipal roles, baseline + Module 2 operational permissions, the 7 municipal
 * maintenance categories, 5 canonical municipal departments, and mandatory completion checklist
 * items safely using IGNORE conflict strategy so repeated calls or migrations never duplicate.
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
        }
    }

    private suspend fun backfillMissingEmployeeProfiles(now: Long) {
        val allUsers = database.userDao().getAllUsersWithRoles()
        if (allUsers.isEmpty()) return
        val departments = database.departmentDao().getActiveDepartments()
        val defaultDepartmentId = departments.firstOrNull()?.departmentId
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
                        else -> "INACTIVE"
                    }
                    database.employeeProfileDao().insertProfile(
                        EmployeeProfileEntity(
                            userId = relation.user.userId,
                            employeeNumber = String.format(Locale.US, "EMP-%04d", nextSeq),
                            departmentId = defaultDepartmentId,
                            jobTitle = primary.displayName,
                            employmentStatus = status,
                            isFieldAvailable = status == "ACTIVE" && relation.user.isActive,
                            createdAtEpochMillis = now,
                            updatedAtEpochMillis = now
                        )
                    )
                    nextSeq += 1L
                }
            }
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
            departmentCode = "ROADS_TRANSPORT",
            name = "Roads and Transport",
            description = "Road surfacing, pothole repairs, kerbing, stormwater culverts, and traffic signage.",
            isActive = true,
            createdAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "WATER_SANITATION",
            name = "Water and Sanitation",
            description = "Potable water mains, leak repairs, pump stations, sewer lines, and municipal drains.",
            isActive = true,
            createdAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "ELECTRICITY",
            name = "Electricity",
            description = "Public street lighting, low-voltage distribution faults, and municipal electrical infrastructure.",
            isActive = true,
            createdAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "WASTE_MANAGEMENT",
            name = "Waste Management",
            description = "Refuse collection routes, illegal dumping clearance, and municipal bin maintenance.",
            isActive = true,
            createdAtEpochMillis = createdAtEpochMillis
        ),
        DepartmentEntity(
            departmentCode = "PUBLIC_FACILITIES",
            name = "Public Facilities",
            description = "Community halls, civic buildings, parks, and public recreational infrastructure.",
            isActive = true,
            createdAtEpochMillis = createdAtEpochMillis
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

    private companion object {
        const val MODULE_IDENTITY = "MOD_01_IDENTITY"
        const val MODULE_MAINTENANCE = "MOD_02_MAINTENANCE"
        const val MODULE_SYSTEM_ADMIN = "MOD_08_SYSTEM_ADMIN"
    }
}
