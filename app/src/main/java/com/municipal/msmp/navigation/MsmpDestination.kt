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
    data object FacilityDirectory : MsmpDestination("citizen_facility_directory")
    data object FacilityDetails : MsmpDestination("citizen_facility_detail/{facilityId}")
    data object FacilityAvailabilityCalendar : MsmpDestination("citizen_facility_calendar/{facilityId}")
    data object ApplyFacilityBooking : MsmpDestination(
        "citizen_apply_booking/{facilityId}?dateEpochDay={dateEpochDay}&startMinutes={startMinutes}&endMinutes={endMinutes}&draftBookingId={draftBookingId}"
    )
    data object MyFacilityBookings : MsmpDestination("citizen_my_bookings")
    data object BookingDetails : MsmpDestination("citizen_booking_detail/{bookingId}")
    data object SubmitComplaintPlaceholder : MsmpDestination("citizen_submit_complaint")
    data object VacancyDirectory : MsmpDestination("citizen_vacancy_directory")
    data object VacancyDetail : MsmpDestination("citizen_vacancy_detail/{vacancyId}")
    data object ApplyForJob : MsmpDestination(
        "citizen_apply_job/{vacancyId}?draftApplicationId={draftApplicationId}"
    )
    data object MyJobApplications : MsmpDestination("citizen_my_job_applications")
    data object JobApplicationDetail : MsmpDestination("citizen_job_application_detail/{applicationId}")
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
    data object HrVacancyManagement : MsmpDestination("hr_vacancy_management")
    data object HrVacancyEditor : MsmpDestination("hr_vacancy_editor?vacancyId={vacancyId}")
    data object HrApplicantManagement : MsmpDestination("hr_applicant_management")
    data object HrApplicationReview : MsmpDestination("hr_application_review/{applicationId}")
    data object HrInterviewSchedule : MsmpDestination("hr_interview_schedule")
    data object DepartmentDirectory : MsmpDestination("org_department_directory")
    data object EmployeeDirectory : MsmpDestination("org_employee_directory")
    data object EmployeeDetail : MsmpDestination("org_employee_detail/{employeeProfileId}")
    data object OrganisationHierarchy : MsmpDestination("org_hierarchy")
    data object FinanceDashboard : MsmpDestination("finance_dashboard")
    data object FacilityBookingDashboard : MsmpDestination("facility_booking_dashboard")
    data object BookingApplicationManagement : MsmpDestination("booking_application_management")
    data object BookingApplicationReview : MsmpDestination("booking_application_review/{bookingId}")
    data object FacilityManagement : MsmpDestination("facility_management")
    data object FacilityOperatingHours : MsmpDestination("facility_operating_hours/{facilityId}")
    data object FacilityClosures : MsmpDestination("facility_closures/{facilityId}")
    data object BookingHistory : MsmpDestination("booking_history")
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
        const val ARG_FACILITY_ID = "facilityId"
        const val ARG_BOOKING_ID = "bookingId"
        const val ARG_DATE_EPOCH_DAY = "dateEpochDay"
        const val ARG_START_MINUTES = "startMinutes"
        const val ARG_END_MINUTES = "endMinutes"
        const val ARG_DRAFT_BOOKING_ID = "draftBookingId"
        const val ARG_VACANCY_ID = "vacancyId"
        const val ARG_APPLICATION_ID = "applicationId"
        const val ARG_DRAFT_APPLICATION_ID = "draftApplicationId"
        const val ARG_EMPLOYEE_PROFILE_ID = "employeeProfileId"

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

        fun facilityDetailsRoute(facilityId: Long): String =
            "citizen_facility_detail/$facilityId"

        fun facilityAvailabilityCalendarRoute(facilityId: Long): String =
            "citizen_facility_calendar/$facilityId"

        fun applyFacilityBookingRoute(
            facilityId: Long,
            dateEpochDay: Long? = null,
            startMinutes: Int? = null,
            endMinutes: Int? = null,
            draftBookingId: Long? = null
        ): String {
            val dateArg = dateEpochDay ?: -1L
            val startArg = startMinutes ?: -1
            val endArg = endMinutes ?: -1
            val draftArg = draftBookingId ?: -1L
            return "citizen_apply_booking/$facilityId?dateEpochDay=$dateArg&startMinutes=$startArg&endMinutes=$endArg&draftBookingId=$draftArg"
        }

        fun bookingDetailsRoute(bookingId: Long): String =
            "citizen_booking_detail/$bookingId"

        fun bookingApplicationReviewRoute(bookingId: Long): String =
            "booking_application_review/$bookingId"

        fun facilityOperatingHoursRoute(facilityId: Long): String =
            "facility_operating_hours/$facilityId"

        fun facilityClosuresRoute(facilityId: Long): String =
            "facility_closures/$facilityId"

        fun vacancyDetailRoute(vacancyId: Long): String =
            "citizen_vacancy_detail/$vacancyId"

        fun applyForJobRoute(
            vacancyId: Long,
            draftApplicationId: Long? = null
        ): String {
            val draftArg = draftApplicationId ?: -1L
            return "citizen_apply_job/$vacancyId?draftApplicationId=$draftArg"
        }

        fun jobApplicationDetailRoute(applicationId: Long): String =
            "citizen_job_application_detail/$applicationId"

        fun hrVacancyEditorRoute(vacancyId: Long? = null): String {
            val vArg = vacancyId ?: -1L
            return "hr_vacancy_editor?vacancyId=$vArg"
        }

        fun hrApplicationReviewRoute(applicationId: Long): String =
            "hr_application_review/$applicationId"

        fun employeeDetailRoute(employeeProfileId: Long): String =
            "org_employee_detail/$employeeProfileId"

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
            CitizenServiceShortcutId.BOOK_FACILITY -> FacilityDirectory
            CitizenServiceShortcutId.SUBMIT_COMPLAINT -> SubmitComplaintPlaceholder
            CitizenServiceShortcutId.APPLY_MUNICIPAL_JOB -> VacancyDirectory
            CitizenServiceShortcutId.VIEW_MUNICIPAL_PROJECTS -> MunicipalProjectsPlaceholder
            CitizenServiceShortcutId.VIEW_PUBLIC_ANNOUNCEMENTS -> PublicAnnouncements
            CitizenServiceShortcutId.VIEW_MY_DOCUMENTS -> CitizenDocumentsPlaceholder
        }
    }
}

