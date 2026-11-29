package com.municipal.msmp.navigation

import com.municipal.msmp.domain.model.CitizenServiceShortcutId
import com.municipal.msmp.domain.model.UserRoleType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MsmpDestinationTest {

    @Test
    fun allSixteenRoles_mapToDistinctDashboards() {
        val routes = UserRoleType.entries.map { MsmpDestination.dashboardForRole(it).route }
        assertEquals(16, routes.size)
        assertEquals(16, routes.toSet().size)
    }

    @Test
    fun onlyCitizenRole_isAllowedForPublicRegistration() {
        val publicRoles = UserRoleType.entries.filter { it.canPubliclyRegister }
        assertEquals(listOf(UserRoleType.CITIZEN), publicRoles)
        assertTrue(UserRoleType.SYSTEM_ADMINISTRATOR.isEmployeeRole)
    }

    @Test
    fun allEightCitizenShortcuts_mapToDistinctDestinations() {
        val routes = CitizenServiceShortcutId.entries.map {
            MsmpDestination.destinationForCitizenShortcut(it).route
        }
        assertEquals(8, routes.size)
        assertEquals(8, routes.toSet().size)
        assertEquals(
            MsmpDestination.MaintenanceCategories.route,
            MsmpDestination.destinationForCitizenShortcut(CitizenServiceShortcutId.REPORT_MAINTENANCE).route
        )
        assertEquals(
            MsmpDestination.MyMaintenanceRequests.route,
            MsmpDestination.destinationForCitizenShortcut(CitizenServiceShortcutId.TRACK_SERVICE_REQUEST).route
        )
        assertEquals(
            MsmpDestination.FacilityDirectory.route,
            MsmpDestination.destinationForCitizenShortcut(CitizenServiceShortcutId.BOOK_FACILITY).route
        )
        assertEquals(
            MsmpDestination.PublicAnnouncements.route,
            MsmpDestination.destinationForCitizenShortcut(CitizenServiceShortcutId.VIEW_PUBLIC_ANNOUNCEMENTS).route
        )
    }

    @Test
    fun batch5OperationalRoutes_generateExpectedParameterizedPaths() {
        assertEquals("admin_request_detail/42", MsmpDestination.adminRequestDetailRoute(42L))
        assertEquals("technician_job_detail/99", MsmpDestination.technicianJobDetailRoute(99L))
        assertEquals("supervisor_verification/7", MsmpDestination.supervisorVerificationRoute(7L))
        assertEquals(MsmpDestination.AdministratorDashboard, MsmpDestination.dashboardForRole(UserRoleType.ADMINISTRATOR))
        assertEquals(MsmpDestination.TechnicianDashboard, MsmpDestination.dashboardForRole(UserRoleType.TECHNICIAN))
        assertEquals(MsmpDestination.SupervisorDashboard, MsmpDestination.dashboardForRole(UserRoleType.SUPERVISOR))
    }

    @Test
    fun batch6FacilityBookingRoutes_generateExpectedParameterizedPaths() {
        assertEquals("citizen_facility_detail/5", MsmpDestination.facilityDetailsRoute(5L))
        assertEquals("citizen_facility_calendar/5", MsmpDestination.facilityAvailabilityCalendarRoute(5L))
        assertEquals(
            "citizen_apply_booking/5?dateEpochDay=20500&startMinutes=540&endMinutes=720&draftBookingId=-1",
            MsmpDestination.applyFacilityBookingRoute(5L, 20500L, 540, 720)
        )
        assertEquals("citizen_booking_detail/12", MsmpDestination.bookingDetailsRoute(12L))
        assertEquals("booking_application_review/12", MsmpDestination.bookingApplicationReviewRoute(12L))
        assertEquals("facility_operating_hours/5", MsmpDestination.facilityOperatingHoursRoute(5L))
        assertEquals("facility_closures/5", MsmpDestination.facilityClosuresRoute(5L))
        assertEquals(
            MsmpDestination.FacilityBookingDashboard,
            MsmpDestination.dashboardForRole(UserRoleType.BOOKING_OFFICER)
        )
    }

    @Test
    fun batch7RecruitmentAndHrRoutes_generateExpectedPathsAndShortcuts() {
        assertEquals(
            MsmpDestination.VacancyDirectory.route,
            MsmpDestination.destinationForCitizenShortcut(CitizenServiceShortcutId.APPLY_MUNICIPAL_JOB).route
        )
        assertEquals(
            MsmpDestination.CandidateDashboard,
            MsmpDestination.dashboardForRole(UserRoleType.CANDIDATE)
        )
        assertEquals("candidate_dashboard", MsmpDestination.CandidateDashboard.route)
        assertEquals("candidate_profile", MsmpDestination.CandidateProfile.route)
        assertEquals(
            MsmpDestination.HrDashboard,
            MsmpDestination.dashboardForRole(UserRoleType.HR_OFFICER)
        )
        assertEquals("citizen_vacancy_detail/15", MsmpDestination.vacancyDetailRoute(15L))
        assertEquals(
            "citizen_apply_job/15?draftApplicationId=-1",
            MsmpDestination.applyForJobRoute(15L)
        )
        assertEquals(
            "citizen_apply_job/15?draftApplicationId=9",
            MsmpDestination.applyForJobRoute(15L, 9L)
        )
        assertEquals("citizen_job_application_detail/88", MsmpDestination.jobApplicationDetailRoute(88L))
        assertEquals("hr_vacancy_editor?vacancyId=-1", MsmpDestination.hrVacancyEditorRoute())
        assertEquals("hr_vacancy_editor?vacancyId=4", MsmpDestination.hrVacancyEditorRoute(4L))
        assertEquals("hr_application_review/88", MsmpDestination.hrApplicationReviewRoute(88L))
    }

    @Test
    fun batch8OrganisationRoutes_generateExpectedPathsAndDashboard() {
        assertEquals(
            MsmpDestination.DepartmentManagementDashboard,
            MsmpDestination.dashboardForRole(UserRoleType.DEPARTMENT_MANAGER)
        )
        assertEquals("org_department_directory", MsmpDestination.DepartmentDirectory.route)
        assertEquals("org_employee_directory", MsmpDestination.EmployeeDirectory.route)
        assertEquals("org_hierarchy", MsmpDestination.OrganisationHierarchy.route)
        assertEquals("org_employee_detail/17", MsmpDestination.employeeDetailRoute(17L))
    }

    @Test
    fun batch9FinanceRoutes_generateExpectedPathsAndDashboard() {
        assertEquals(
            MsmpDestination.FinanceDashboard,
            MsmpDestination.dashboardForRole(UserRoleType.FINANCE_OFFICER)
        )
        assertEquals("finance_invoices", MsmpDestination.FinanceInvoices.route)
        assertEquals("finance_create_invoice?bookingId=-1", MsmpDestination.financeCreateInvoiceRoute())
        assertEquals("finance_create_invoice?bookingId=21", MsmpDestination.financeCreateInvoiceRoute(21L))
        assertEquals("finance_invoice_detail/33", MsmpDestination.financeInvoiceDetailRoute(33L))
        assertEquals("finance_payments", MsmpDestination.FinancePayments.route)
        assertEquals("finance_payment_detail/44", MsmpDestination.financePaymentDetailRoute(44L))
        assertEquals("finance_refunds", MsmpDestination.FinanceRefunds.route)
        assertEquals("finance_reports", MsmpDestination.FinanceReports.route)
        assertEquals("citizen_invoices", MsmpDestination.CitizenInvoices.route)
        assertEquals("citizen_invoice_detail/33", MsmpDestination.citizenInvoiceDetailRoute(33L))
    }

    @Test
    fun batch10NotificationsAndDocumentsRoutes_generateExpectedPathsAndShortcuts() {
        assertEquals("notification_centre", MsmpDestination.NotificationCentre.route)
        assertEquals("notification_detail/19", MsmpDestination.notificationDetailRoute(19L))
        assertEquals("notification_preferences", MsmpDestination.NotificationPreferences.route)
        assertEquals("document_centre", MsmpDestination.DocumentCentre.route)
        assertEquals("upload_document?categoryCode=", MsmpDestination.uploadDocumentRoute())
        assertEquals("upload_document?categoryCode=IDENTITY", MsmpDestination.uploadDocumentRoute("IDENTITY"))
        assertEquals("document_detail/77", MsmpDestination.documentDetailRoute(77L))
        assertEquals(
            MsmpDestination.DocumentCentre.route,
            MsmpDestination.destinationForCitizenShortcut(CitizenServiceShortcutId.VIEW_MY_DOCUMENTS).route
        )
    }

    @Test
    fun batch11ComplaintsAppealsAndParticipationRoutes_generateExpectedPaths() {
        assertEquals(
            MsmpDestination.ComplaintsPortal.route,
            MsmpDestination.destinationForCitizenShortcut(CitizenServiceShortcutId.SUBMIT_COMPLAINT).route
        )
        assertEquals("citizen_complaints_portal", MsmpDestination.ComplaintsPortal.route)
        assertEquals("citizen_submit_complaint", MsmpDestination.SubmitComplaint.route)
        assertEquals("citizen_complaint_detail/14", MsmpDestination.complaintDetailRoute(14L))
        assertEquals(
            "citizen_submit_appeal?sourceModule=&sourceRecordId=-1",
            MsmpDestination.submitAppealRoute()
        )
        assertEquals(
            "citizen_submit_appeal?sourceModule=COMPLAINT&sourceRecordId=14",
            MsmpDestination.submitAppealRoute("COMPLAINT", 14L)
        )
        assertEquals("citizen_appeal_detail/25", MsmpDestination.appealDetailRoute(25L))
        assertEquals("officer_complaints_queue", MsmpDestination.OfficerComplaintsQueue.route)
        assertEquals("officer_complaint_review/14", MsmpDestination.officerComplaintReviewRoute(14L))
        assertEquals("officer_appeals_queue", MsmpDestination.OfficerAppealsQueue.route)
        assertEquals("officer_appeal_review/25", MsmpDestination.officerAppealReviewRoute(25L))
        assertEquals("public_participation", MsmpDestination.PublicParticipation.route)
        assertEquals("public_consultation_detail/8", MsmpDestination.consultationDetailRoute(8L))
    }

    @Test
    fun batch12GisAndAssetsRoutes_generateExpectedPaths() {
        assertEquals("gis_map_explorer", MsmpDestination.GisMapExplorer.route)
        assertEquals("gis_asset_register", MsmpDestination.AssetRegister.route)
        assertEquals("gis_asset_editor?assetId=-1", MsmpDestination.registerOrEditAssetRoute())
        assertEquals("gis_asset_editor?assetId=12", MsmpDestination.registerOrEditAssetRoute(12L))
        assertEquals("gis_asset_detail/12", MsmpDestination.assetDetailRoute(12L))
        assertEquals("gis_asset_reports", MsmpDestination.GisAssetReports.route)
    }

    @Test
    fun batch13FleetRoutes_generateExpectedPathsAndDashboard() {
        assertEquals(
            MsmpDestination.FleetDashboard,
            MsmpDestination.dashboardForRole(UserRoleType.FLEET_OFFICER)
        )
        assertEquals("fleet_dashboard", MsmpDestination.FleetDashboard.route)
        assertEquals("fleet_vehicles", MsmpDestination.FleetVehicles.route)
        assertEquals("fleet_vehicle_editor?vehicleId=-1", MsmpDestination.registerOrEditVehicleRoute())
        assertEquals("fleet_vehicle_editor?vehicleId=18", MsmpDestination.registerOrEditVehicleRoute(18L))
        assertEquals("fleet_vehicle_detail/18", MsmpDestination.vehicleDetailRoute(18L))
        assertEquals("fleet_assignments_trips", MsmpDestination.FleetAssignmentsTrips.route)
        assertEquals("fleet_reports", MsmpDestination.FleetReports.route)
    }

    @Test
    fun batch14InventoryRoutes_generateExpectedPathsAndDashboard() {
        assertEquals(
            MsmpDestination.StoresAndInventoryDashboard,
            MsmpDestination.dashboardForRole(UserRoleType.STORES_OFFICER)
        )
        assertEquals("stores_inventory_dashboard", MsmpDestination.StoresAndInventoryDashboard.route)
        assertEquals("inventory_register", MsmpDestination.InventoryRegister.route)
        assertEquals("inventory_item_editor?itemId=-1", MsmpDestination.registerOrEditInventoryItemRoute())
        assertEquals("inventory_item_editor?itemId=24", MsmpDestination.registerOrEditInventoryItemRoute(24L))
        assertEquals("inventory_item_detail/24", MsmpDestination.inventoryItemDetailRoute(24L))
        assertEquals("inventory_movements", MsmpDestination.InventoryMovements.route)
        assertEquals("inventory_stock_requests", MsmpDestination.InventoryStockRequests.route)
        assertEquals("inventory_procurement_prep", MsmpDestination.InventoryProcurementPrep.route)
    }

    @Test
    fun batch15ProjectRoutes_generateExpectedPathsDashboardAndShortcut() {
        assertEquals(
            MsmpDestination.ProjectsDashboard,
            MsmpDestination.dashboardForRole(UserRoleType.PROJECT_MANAGER)
        )
        assertEquals("projects_dashboard", MsmpDestination.ProjectsDashboard.route)
        assertEquals("project_register", MsmpDestination.ProjectRegister.route)
        assertEquals("project_editor?projectId=-1", MsmpDestination.registerOrEditProjectRoute())
        assertEquals("project_editor?projectId=19", MsmpDestination.registerOrEditProjectRoute(19L))
        assertEquals("project_detail/19", MsmpDestination.projectDetailRoute(19L))
        assertEquals("project_financials", MsmpDestination.ProjectFinancials.route)
        assertEquals("citizen_public_projects", MsmpDestination.PublicProjects.route)
        assertEquals(
            MsmpDestination.PublicProjects.route,
            MsmpDestination.destinationForCitizenShortcut(CitizenServiceShortcutId.VIEW_MUNICIPAL_PROJECTS).route
        )
    }

    @Test
    fun batch16ProcurementRoutes_generateExpectedPathsAndDashboard() {
        assertEquals(
            MsmpDestination.ProcurementDashboard,
            MsmpDestination.dashboardForRole(UserRoleType.PROCUREMENT_OFFICER)
        )
        assertEquals("procurement_dashboard", MsmpDestination.ProcurementDashboard.route)
        assertEquals("procurement_suppliers", MsmpDestination.SupplierDirectory.route)
        assertEquals("procurement_supplier_detail/14", MsmpDestination.supplierDetailRoute(14L))
        assertEquals("procurement_requests?fromReorderItemId=-1", MsmpDestination.procurementRequestsRoute())
        assertEquals("procurement_requests?fromReorderItemId=9", MsmpDestination.procurementRequestsRoute(9L))
        assertEquals("procurement_request_detail/22", MsmpDestination.procurementRequestDetailRoute(22L))
        assertEquals("procurement_purchase_orders?financeOnly=false", MsmpDestination.purchaseOrdersRoute())
        assertEquals("procurement_purchase_orders?financeOnly=true", MsmpDestination.purchaseOrdersRoute(financeOnly = true))
        assertEquals("procurement_po_detail/31", MsmpDestination.purchaseOrderDetailRoute(31L))
    }

    @Test
    fun batch17ComplianceRiskPerformanceRoutes_generateExpectedPathsAndDashboard() {
        assertEquals(
            MsmpDestination.ComplianceDashboard,
            MsmpDestination.dashboardForRole(UserRoleType.COMPLIANCE_OFFICER)
        )
        assertEquals("compliance_dashboard", MsmpDestination.ComplianceDashboard.route)
        assertEquals("compliance_register", MsmpDestination.ComplianceRegister.route)
        assertEquals("compliance_requirement_detail/41", MsmpDestination.complianceRequirementDetailRoute(41L))
        assertEquals("risk_register", MsmpDestination.RiskRegister.route)
        assertEquals("risk_detail/19", MsmpDestination.riskDetailRoute(19L))
        assertEquals("corrective_actions", MsmpDestination.CorrectiveActions.route)
        assertEquals("performance_management", MsmpDestination.PerformanceManagement.route)
        assertEquals("compliance_reports", MsmpDestination.ComplianceReports.route)
    }

    @Test
    fun batch18WorkforceAndFieldOperationsRoutes_generateExpectedPaths() {
        assertEquals("workforce_dashboard", MsmpDestination.WorkforceDashboard.route)
        assertEquals("workforce_shifts", MsmpDestination.ShiftScheduling.route)
        assertEquals("workforce_attendance_leave", MsmpDestination.AttendanceAndLeave.route)
        assertEquals("workforce_field_tasks", MsmpDestination.FieldTasks.route)
        assertEquals("workforce_field_task_detail/{taskId}", MsmpDestination.FieldTaskDetail.route)
        assertEquals("workforce_field_task_detail/73", MsmpDestination.fieldTaskDetailRoute(73L))
    }

    @Test
    fun batch19SystemAdminAndAuditRoutes_generateExpectedPathsAndDashboards() {
        assertEquals(
            MsmpDestination.SystemAdministrationDashboard,
            MsmpDestination.dashboardForRole(UserRoleType.SYSTEM_ADMINISTRATOR)
        )
        assertEquals(
            MsmpDestination.AuditDashboard,
            MsmpDestination.dashboardForRole(UserRoleType.AUDITOR)
        )
        assertEquals("system_administration_dashboard", MsmpDestination.SystemAdministrationDashboard.route)
        assertEquals("audit_dashboard", MsmpDestination.AuditDashboard.route)
        assertEquals("sys_admin_users", MsmpDestination.SystemAdminUsers.route)
        assertEquals("sys_admin_user_detail/{targetUserId}", MsmpDestination.SystemAdminUserDetail.route)
        assertEquals("sys_admin_user_detail/42", MsmpDestination.systemAdminUserDetailRoute(42L))
        assertEquals("sys_admin_audit_security", MsmpDestination.SystemAdminAuditAndSecurity.route)
        assertEquals("sys_admin_configuration", MsmpDestination.SystemAdminConfiguration.route)
        assertEquals("sys_admin_security_backup", MsmpDestination.SystemAdminSecurityAndBackup.route)
    }
}
