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
    data object ComplaintsPortal : MsmpDestination("citizen_complaints_portal")
    data object SubmitComplaint : MsmpDestination("citizen_submit_complaint")
    data object ComplaintDetail : MsmpDestination("citizen_complaint_detail/{complaintId}")
    data object SubmitAppeal : MsmpDestination(
        "citizen_submit_appeal?sourceModule={sourceModule}&sourceRecordId={sourceRecordId}"
    )
    data object AppealDetail : MsmpDestination("citizen_appeal_detail/{appealId}")
    data object OfficerComplaintsQueue : MsmpDestination("officer_complaints_queue")
    data object OfficerComplaintReview : MsmpDestination("officer_complaint_review/{complaintId}")
    data object OfficerAppealsQueue : MsmpDestination("officer_appeals_queue")
    data object OfficerAppealReview : MsmpDestination("officer_appeal_review/{appealId}")
    data object PublicParticipation : MsmpDestination("public_participation")
    data object ConsultationDetail : MsmpDestination("public_consultation_detail/{consultationId}")
    data object VacancyDirectory : MsmpDestination("citizen_vacancy_directory")
    data object VacancyDetail : MsmpDestination("citizen_vacancy_detail/{vacancyId}")
    data object ApplyForJob : MsmpDestination(
        "citizen_apply_job/{vacancyId}?draftApplicationId={draftApplicationId}"
    )
    data object MyJobApplications : MsmpDestination("citizen_my_job_applications")
    data object JobApplicationDetail : MsmpDestination("citizen_job_application_detail/{applicationId}")
    data object MunicipalProjectsPlaceholder : MsmpDestination("citizen_municipal_projects")
    data object NotificationCentre : MsmpDestination("notification_centre")
    data object NotificationDetail : MsmpDestination("notification_detail/{notificationId}")
    data object NotificationPreferences : MsmpDestination("notification_preferences")
    data object DocumentCentre : MsmpDestination("document_centre")
    data object UploadDocument : MsmpDestination("upload_document?categoryCode={categoryCode}")
    data object DocumentDetail : MsmpDestination("document_detail/{documentId}")
    data object GisMapExplorer : MsmpDestination("gis_map_explorer")
    data object AssetRegister : MsmpDestination("gis_asset_register")
    data object RegisterOrEditAsset : MsmpDestination("gis_asset_editor?assetId={assetId}")
    data object AssetDetail : MsmpDestination("gis_asset_detail/{assetId}")
    data object GisAssetReports : MsmpDestination("gis_asset_reports")

    data object CandidateDashboard : MsmpDestination("candidate_dashboard")
    data object CandidateProfile : MsmpDestination("candidate_profile")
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
    data object FinanceInvoices : MsmpDestination("finance_invoices")
    data object FinanceCreateInvoice : MsmpDestination("finance_create_invoice?bookingId={bookingId}")
    data object FinanceInvoiceDetail : MsmpDestination("finance_invoice_detail/{invoiceId}")
    data object FinancePayments : MsmpDestination("finance_payments")
    data object FinancePaymentDetail : MsmpDestination("finance_payment_detail/{paymentId}")
    data object FinanceRefunds : MsmpDestination("finance_refunds")
    data object FinanceReports : MsmpDestination("finance_reports")
    data object CitizenInvoices : MsmpDestination("citizen_invoices")
    data object CitizenInvoiceDetail : MsmpDestination("citizen_invoice_detail/{invoiceId}")
    data object FacilityBookingDashboard : MsmpDestination("facility_booking_dashboard")
    data object BookingApplicationManagement : MsmpDestination("booking_application_management")
    data object BookingApplicationReview : MsmpDestination("booking_application_review/{bookingId}")
    data object FacilityManagement : MsmpDestination("facility_management")
    data object FacilityOperatingHours : MsmpDestination("facility_operating_hours/{facilityId}")
    data object FacilityClosures : MsmpDestination("facility_closures/{facilityId}")
    data object BookingHistory : MsmpDestination("booking_history")
    data object ProcurementDashboard : MsmpDestination("procurement_dashboard")
    data object SupplierDirectory : MsmpDestination("procurement_suppliers")
    data object SupplierDetail : MsmpDestination("procurement_supplier_detail/{supplierId}")
    data object ProcurementRequests : MsmpDestination("procurement_requests?fromReorderItemId={fromReorderItemId}")
    data object ProcurementRequestDetail : MsmpDestination("procurement_request_detail/{procurementRequestId}")
    data object PurchaseOrders : MsmpDestination("procurement_purchase_orders?financeOnly={financeOnly}")
    data object PurchaseOrderDetail : MsmpDestination("procurement_po_detail/{purchaseOrderId}")
    data object ProjectsDashboard : MsmpDestination("projects_dashboard")
    data object ProjectRegister : MsmpDestination("project_register")
    data object RegisterOrEditProject : MsmpDestination("project_editor?projectId={projectId}")
    data object ProjectDetail : MsmpDestination("project_detail/{projectId}")
    data object ProjectFinancials : MsmpDestination("project_financials")
    data object PublicProjects : MsmpDestination("citizen_public_projects")
    data object ComplianceDashboard : MsmpDestination("compliance_dashboard")
    data object ComplianceRegister : MsmpDestination("compliance_register")
    data object ComplianceRequirementDetail : MsmpDestination("compliance_requirement_detail/{requirementId}")
    data object RiskRegister : MsmpDestination("risk_register")
    data object RiskDetail : MsmpDestination("risk_detail/{riskId}")
    data object CorrectiveActions : MsmpDestination("corrective_actions")
    data object PerformanceManagement : MsmpDestination("performance_management")
    data object ComplianceReports : MsmpDestination("compliance_reports")
    data object AuditDashboard : MsmpDestination("audit_dashboard")
    data object DepartmentManagementDashboard : MsmpDestination("department_management_dashboard")
    data object FleetDashboard : MsmpDestination("fleet_dashboard")
    data object FleetVehicles : MsmpDestination("fleet_vehicles")
    data object RegisterOrEditVehicle : MsmpDestination("fleet_vehicle_editor?vehicleId={vehicleId}")
    data object VehicleDetail : MsmpDestination("fleet_vehicle_detail/{vehicleId}")
    data object FleetAssignmentsTrips : MsmpDestination("fleet_assignments_trips")
    data object FleetReports : MsmpDestination("fleet_reports")
    data object StoresAndInventoryDashboard : MsmpDestination("stores_inventory_dashboard")
    data object InventoryRegister : MsmpDestination("inventory_register")
    data object RegisterOrEditInventoryItem : MsmpDestination("inventory_item_editor?itemId={itemId}")
    data object InventoryItemDetail : MsmpDestination("inventory_item_detail/{itemId}")
    data object InventoryMovements : MsmpDestination("inventory_movements")
    data object InventoryStockRequests : MsmpDestination("inventory_stock_requests")
    data object InventoryProcurementPrep : MsmpDestination("inventory_procurement_prep")
    data object WorkforceDashboard : MsmpDestination("workforce_dashboard")
    data object ShiftScheduling : MsmpDestination("workforce_shifts")
    data object AttendanceAndLeave : MsmpDestination("workforce_attendance_leave")
    data object FieldTasks : MsmpDestination("workforce_field_tasks")
    data object FieldTaskDetail : MsmpDestination("workforce_field_task_detail/{taskId}")
    data object SystemAdministrationDashboard : MsmpDestination("system_administration_dashboard")
    data object SystemAdminUsers : MsmpDestination("sys_admin_users")
    data object SystemAdminUserDetail : MsmpDestination("sys_admin_user_detail/{targetUserId}")
    data object SystemAdminAuditAndSecurity : MsmpDestination("sys_admin_audit_security")
    data object SystemAdminConfiguration : MsmpDestination("sys_admin_configuration")
    data object SystemAdminSecurityAndBackup : MsmpDestination("sys_admin_security_backup")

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
        const val ARG_INVOICE_ID = "invoiceId"
        const val ARG_PAYMENT_ID = "paymentId"
        const val ARG_NOTIFICATION_ID = "notificationId"
        const val ARG_DOCUMENT_ID = "documentId"
        const val ARG_CATEGORY_CODE = "categoryCode"
        const val ARG_COMPLAINT_ID = "complaintId"
        const val ARG_APPEAL_ID = "appealId"
        const val ARG_SOURCE_MODULE = "sourceModule"
        const val ARG_SOURCE_RECORD_ID = "sourceRecordId"
        const val ARG_CONSULTATION_ID = "consultationId"
        const val ARG_ASSET_ID = "assetId"
        const val ARG_VEHICLE_ID = "vehicleId"
        const val ARG_INVENTORY_ITEM_ID = "itemId"
        const val ARG_PROJECT_ID = "projectId"
        const val ARG_SUPPLIER_ID = "supplierId"
        const val ARG_FROM_REORDER_ITEM_ID = "fromReorderItemId"
        const val ARG_PROCUREMENT_REQUEST_ID = "procurementRequestId"
        const val ARG_FINANCE_ONLY = "financeOnly"
        const val ARG_PURCHASE_ORDER_ID = "purchaseOrderId"
        const val ARG_COMPLIANCE_REQUIREMENT_ID = "requirementId"
        const val ARG_RISK_ID = "riskId"
        const val ARG_FIELD_TASK_ID = "taskId"
        const val ARG_TARGET_USER_ID = "targetUserId"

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

        fun financeCreateInvoiceRoute(bookingId: Long? = null): String {
            val bArg = bookingId ?: -1L
            return "finance_create_invoice?bookingId=$bArg"
        }

        fun financeInvoiceDetailRoute(invoiceId: Long): String =
            "finance_invoice_detail/$invoiceId"

        fun financePaymentDetailRoute(paymentId: Long): String =
            "finance_payment_detail/$paymentId"

        fun citizenInvoiceDetailRoute(invoiceId: Long): String =
            "citizen_invoice_detail/$invoiceId"

        fun notificationDetailRoute(notificationId: Long): String =
            "notification_detail/$notificationId"

        fun uploadDocumentRoute(categoryCode: String? = null): String {
            val codeArg = categoryCode.orEmpty()
            return "upload_document?categoryCode=$codeArg"
        }

        fun documentDetailRoute(documentId: Long): String =
            "document_detail/$documentId"

        fun complaintDetailRoute(complaintId: Long): String =
            "citizen_complaint_detail/$complaintId"

        fun submitAppealRoute(
            sourceModule: String? = null,
            sourceRecordId: Long? = null
        ): String {
            val moduleArg = sourceModule.orEmpty()
            val recordArg = sourceRecordId ?: -1L
            return "citizen_submit_appeal?sourceModule=$moduleArg&sourceRecordId=$recordArg"
        }

        fun appealDetailRoute(appealId: Long): String =
            "citizen_appeal_detail/$appealId"

        fun officerComplaintReviewRoute(complaintId: Long): String =
            "officer_complaint_review/$complaintId"

        fun officerAppealReviewRoute(appealId: Long): String =
            "officer_appeal_review/$appealId"

        fun consultationDetailRoute(consultationId: Long): String =
            "public_consultation_detail/$consultationId"

        fun registerOrEditAssetRoute(assetId: Long? = null): String {
            val aArg = assetId ?: -1L
            return "gis_asset_editor?assetId=$aArg"
        }

        fun assetDetailRoute(assetId: Long): String =
            "gis_asset_detail/$assetId"

        fun registerOrEditVehicleRoute(vehicleId: Long? = null): String {
            val vArg = vehicleId ?: -1L
            return "fleet_vehicle_editor?vehicleId=$vArg"
        }

        fun vehicleDetailRoute(vehicleId: Long): String =
            "fleet_vehicle_detail/$vehicleId"

        fun registerOrEditInventoryItemRoute(itemId: Long? = null): String {
            val iArg = itemId ?: -1L
            return "inventory_item_editor?itemId=$iArg"
        }

        fun inventoryItemDetailRoute(itemId: Long): String =
            "inventory_item_detail/$itemId"

        fun registerOrEditProjectRoute(projectId: Long? = null): String {
            val pArg = projectId ?: -1L
            return "project_editor?projectId=$pArg"
        }

        fun projectDetailRoute(projectId: Long): String =
            "project_detail/$projectId"

        fun supplierDetailRoute(supplierId: Long): String =
            "procurement_supplier_detail/$supplierId"

        fun procurementRequestsRoute(fromReorderItemId: Long? = null): String {
            val itemArg = fromReorderItemId ?: -1L
            return "procurement_requests?fromReorderItemId=$itemArg"
        }

        fun procurementRequestDetailRoute(requestId: Long): String =
            "procurement_request_detail/$requestId"

        fun purchaseOrdersRoute(financeOnly: Boolean = false): String =
            "procurement_purchase_orders?financeOnly=$financeOnly"

        fun purchaseOrderDetailRoute(purchaseOrderId: Long): String =
            "procurement_po_detail/$purchaseOrderId"

        fun complianceRequirementDetailRoute(requirementId: Long): String =
            "compliance_requirement_detail/$requirementId"

        fun riskDetailRoute(riskId: Long): String =
            "risk_detail/$riskId"

        fun fieldTaskDetailRoute(taskId: Long): String =
            "workforce_field_task_detail/$taskId"

        fun systemAdminUserDetailRoute(targetUserId: Long): String =
            "sys_admin_user_detail/$targetUserId"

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
            CitizenServiceShortcutId.SUBMIT_COMPLAINT -> ComplaintsPortal
            CitizenServiceShortcutId.APPLY_MUNICIPAL_JOB -> VacancyDirectory
            CitizenServiceShortcutId.VIEW_MUNICIPAL_PROJECTS -> PublicProjects
            CitizenServiceShortcutId.VIEW_PUBLIC_ANNOUNCEMENTS -> PublicAnnouncements
            CitizenServiceShortcutId.VIEW_MY_DOCUMENTS -> DocumentCentre
        }
    }
}

