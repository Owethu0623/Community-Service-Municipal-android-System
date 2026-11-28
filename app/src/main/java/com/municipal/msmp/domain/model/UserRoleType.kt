package com.municipal.msmp.domain.model

/**
 * Supported municipal user roles in MSMP.
 *
 * Governance rules:
 * - Public registration may assign ONLY [CITIZEN].
 * - [CANDIDATE] access is assigned via recruitment registration.
 * - Operational staff roles require authorized employee administration.
 * - [SYSTEM_ADMINISTRATOR] manages technical platform administration and security,
 *   and does not automatically receive business/financial approval authority.
 */
enum class UserRoleType(
    val roleCode: String,
    val displayName: String,
    val dashboardTitle: String,
    val description: String,
    val canPubliclyRegister: Boolean = false,
    val isEmployeeRole: Boolean = true
) {
    CITIZEN(
        roleCode = "CITIZEN",
        displayName = "Citizen",
        dashboardTitle = "Citizen Dashboard",
        description = "Public portal for municipal service requests, facility bookings, and civic engagement.",
        canPubliclyRegister = true,
        isEmployeeRole = false
    ),
    CANDIDATE(
        roleCode = "CANDIDATE",
        displayName = "Candidate",
        dashboardTitle = "Candidate Dashboard",
        description = "Applicant portal for municipal recruitment, job applications, and onboarding status.",
        canPubliclyRegister = false,
        isEmployeeRole = false
    ),
    TECHNICIAN(
        roleCode = "TECHNICIAN",
        displayName = "Technician",
        dashboardTitle = "Technician Dashboard",
        description = "Field maintenance, municipal work orders, inspections, and task updates."
    ),
    SUPERVISOR(
        roleCode = "SUPERVISOR",
        displayName = "Supervisor",
        dashboardTitle = "Supervisor Dashboard",
        description = "Team task dispatch, field crew oversight, and operational sign-off."
    ),
    ADMINISTRATOR(
        roleCode = "ADMINISTRATOR",
        displayName = "Administrator",
        dashboardTitle = "Administrator Dashboard",
        description = "Municipal administrative operations, employee records, and departmental coordination."
    ),
    HR_OFFICER(
        roleCode = "HR_OFFICER",
        displayName = "HR Officer",
        dashboardTitle = "HR Dashboard",
        description = "Human resources, recruitment pipelines, candidate screening, and onboarding."
    ),
    FINANCE_OFFICER(
        roleCode = "FINANCE_OFFICER",
        displayName = "Finance Officer",
        dashboardTitle = "Finance Dashboard",
        description = "Municipal billing, revenue management, budgets, and financial controls."
    ),
    BOOKING_OFFICER(
        roleCode = "BOOKING_OFFICER",
        displayName = "Booking Officer",
        dashboardTitle = "Facility Booking Dashboard",
        description = "Municipal venue scheduling, reservations, and public facility coordination."
    ),
    PROCUREMENT_OFFICER(
        roleCode = "PROCUREMENT_OFFICER",
        displayName = "Procurement Officer",
        dashboardTitle = "Procurement Dashboard",
        description = "Supplier management, tenders, purchase requisitions, and contract tracking."
    ),
    PROJECT_MANAGER(
        roleCode = "PROJECT_MANAGER",
        displayName = "Project Manager",
        dashboardTitle = "Projects Dashboard",
        description = "Capital infrastructure planning, project milestones, and contractor oversight."
    ),
    COMPLIANCE_OFFICER(
        roleCode = "COMPLIANCE_OFFICER",
        displayName = "Compliance Officer",
        dashboardTitle = "Compliance Dashboard",
        description = "Regulatory compliance, municipal risk registers, and policy adherence."
    ),
    AUDITOR(
        roleCode = "AUDITOR",
        displayName = "Auditor",
        dashboardTitle = "Audit Dashboard",
        description = "Independent municipal audit trails, control reviews, and assurance findings."
    ),
    DEPARTMENT_MANAGER(
        roleCode = "DEPARTMENT_MANAGER",
        displayName = "Department Manager",
        dashboardTitle = "Department Management Dashboard",
        description = "Departmental performance oversight, staffing, and service delivery targets."
    ),
    FLEET_OFFICER(
        roleCode = "FLEET_OFFICER",
        displayName = "Fleet Officer",
        dashboardTitle = "Fleet Dashboard",
        description = "Municipal vehicle allocations, fuel logs, maintenance, and fleet readiness."
    ),
    STORES_OFFICER(
        roleCode = "STORES_OFFICER",
        displayName = "Stores Officer",
        dashboardTitle = "Stores and Inventory Dashboard",
        description = "Municipal warehouse stock, material requisitions, and inventory control."
    ),
    SYSTEM_ADMINISTRATOR(
        roleCode = "SYSTEM_ADMINISTRATOR",
        displayName = "System Administrator",
        dashboardTitle = "System Administration Dashboard",
        description = "Technical platform security, identity configuration, and system health."
    );

    companion object {
        fun fromCode(code: String): UserRoleType? {
            if (code.equals("EMPLOYEE", ignoreCase = true)) {
                // Backward-compatible mapping for Batch 1 database rows during v1 -> v2 upgrade.
                return TECHNICIAN
            }
            return entries.firstOrNull { it.roleCode.equals(code, ignoreCase = true) }
        }
    }
}
