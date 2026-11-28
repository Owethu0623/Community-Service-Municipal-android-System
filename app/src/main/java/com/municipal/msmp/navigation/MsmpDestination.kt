package com.municipal.msmp.navigation

import com.municipal.msmp.domain.model.CitizenServiceShortcutId
import com.municipal.msmp.domain.model.UserRoleType

/**
 * Navigation route definitions for the MSMP application, covering all 16 municipal roles
 * and Citizen Portal sub-destinations.
 */
sealed class MsmpDestination(val route: String) {
    data object Splash : MsmpDestination("splash")
    data object Welcome : MsmpDestination("welcome")
    data object Login : MsmpDestination("login")
    data object Registration : MsmpDestination("registration")
    data object ForgotPassword : MsmpDestination("forgot_password")
    data object Profile : MsmpDestination("profile")

    data object CitizenDashboard : MsmpDestination("citizen_dashboard")
    data object CitizenAccountSettings : MsmpDestination("citizen_account_settings")
    data object PublicAnnouncements : MsmpDestination("public_announcements")
    data object MaintenanceCategories : MsmpDestination("maintenance_categories")
    data object SubmitMaintenanceRequest : MsmpDestination(
        "submit_maintenance_request?categoryId={categoryId}&editRequestId={editRequestId}"
    )
    data object MyMaintenanceRequests : MsmpDestination("my_maintenance_requests")
    data object MaintenanceRequestDetail : MsmpDestination("maintenance_request_detail/{requestId}")
    data object BookFacilityPlaceholder : MsmpDestination("citizen_book_facility")
    data object SubmitComplaintPlaceholder : MsmpDestination("citizen_submit_complaint")
    data object ApplyMunicipalJobPlaceholder : MsmpDestination("citizen_apply_municipal_job")
    data object MunicipalProjectsPlaceholder : MsmpDestination("citizen_municipal_projects")
    data object CitizenDocumentsPlaceholder : MsmpDestination("citizen_documents")

    data object CandidateDashboard : MsmpDestination("candidate_dashboard")
    data object TechnicianDashboard : MsmpDestination("technician_dashboard")
    data object TechnicianAssignedJobs : MsmpDestination("technician_assigned_jobs")
    data object TechnicianJobDetail : MsmpDestination("technician_job_detail/{requestId}")
    data object SupervisorDashboard : MsmpDestination("supervisor_dashboard")
    data object SupervisorVerification : MsmpDestination("supervisor_verification/{requestId}")
    data object AdministratorDashboard : MsmpDestination("administrator_dashboard")
    data object AdminRequestManagement : MsmpDestination("admin_request_management")
    data object AdminRequestDetail : MsmpDestination("admin_request_detail/{requestId}")
    data object TechnicianManagement : MsmpDestination("technician_management")
    data object HrDashboard : MsmpDestination("hr_dashboard")
    data object FinanceDashboard : MsmpDestination("finance_dashboard")
    data object FacilityBookingDashboard : MsmpDestination("facility_booking_dashboard")
    data object ProcurementDashboard : MsmpDestination("procurement_dashboard")
    data object ProjectsDashboard : MsmpDestination("projects_dashboard")
    data object ComplianceDashboard : MsmpDestination("compliance_dashboard")
    data object AuditDashboard : MsmpDestination("audit_dashboard")
    data object DepartmentManagementDashboard : MsmpDestination("department_management_dashboard")
    data object FleetDashboard : MsmpDestination("fleet_dashboard")
    data object StoresAndInventoryDashboard : MsmpDestination("stores_inventory_dashboard")
    data object SystemAdministrationDashboard : MsmpDestination("system_administration_dashboard")

    companion object {
        const val ARG_CATEGORY_ID = "categoryId"
        const val ARG_EDIT_REQUEST_ID = "editRequestId"
        const val ARG_REQUEST_ID = "requestId"

        fun submitMaintenanceRequestRoute(
            categoryId: Long? = null,
            editRequestId: Long? = null
        ): String {
            val cat = categoryId ?: -1L
            val edit = editRequestId ?: -1L
            return "submit_maintenance_request?categoryId=$cat&editRequestId=$edit"
        }

        fun maintenanceRequestDetailRoute(requestId: Long): String =
            "maintenance_request_detail/$requestId"

        fun adminRequestDetailRoute(requestId: Long): String =
            "admin_request_detail/$requestId"

        fun technicianJobDetailRoute(requestId: Long): String =
            "technician_job_detail/$requestId"

        fun supervisorVerificationRoute(requestId: Long): String =
            "supervisor_verification/$requestId"

        fun dashboardForRole(role: UserRoleType): MsmpDestination = when (role) {
            UserRoleType.CITIZEN -> CitizenDashboard
            UserRoleType.CANDIDATE -> CandidateDashboard
            UserRoleType.TECHNICIAN -> TechnicianDashboard
            UserRoleType.SUPERVISOR -> SupervisorDashboard
            UserRoleType.ADMINISTRATOR -> AdministratorDashboard
            UserRoleType.HR_OFFICER -> HrDashboard
            UserRoleType.FINANCE_OFFICER -> FinanceDashboard
            UserRoleType.BOOKING_OFFICER -> FacilityBookingDashboard
            UserRoleType.PROCUREMENT_OFFICER -> ProcurementDashboard
            UserRoleType.PROJECT_MANAGER -> ProjectsDashboard
            UserRoleType.COMPLIANCE_OFFICER -> ComplianceDashboard
            UserRoleType.AUDITOR -> AuditDashboard
            UserRoleType.DEPARTMENT_MANAGER -> DepartmentManagementDashboard
            UserRoleType.FLEET_OFFICER -> FleetDashboard
            UserRoleType.STORES_OFFICER -> StoresAndInventoryDashboard
            UserRoleType.SYSTEM_ADMINISTRATOR -> SystemAdministrationDashboard
        }

        fun destinationForCitizenShortcut(shortcutId: CitizenServiceShortcutId): MsmpDestination = when (shortcutId) {
            CitizenServiceShortcutId.REPORT_MAINTENANCE -> MaintenanceCategories
            CitizenServiceShortcutId.TRACK_SERVICE_REQUEST -> MyMaintenanceRequests
            CitizenServiceShortcutId.BOOK_FACILITY -> BookFacilityPlaceholder
            CitizenServiceShortcutId.SUBMIT_COMPLAINT -> SubmitComplaintPlaceholder
            CitizenServiceShortcutId.APPLY_MUNICIPAL_JOB -> ApplyMunicipalJobPlaceholder
            CitizenServiceShortcutId.VIEW_MUNICIPAL_PROJECTS -> MunicipalProjectsPlaceholder
            CitizenServiceShortcutId.VIEW_PUBLIC_ANNOUNCEMENTS -> PublicAnnouncements
            CitizenServiceShortcutId.VIEW_MY_DOCUMENTS -> CitizenDocumentsPlaceholder
        }
    }
}

