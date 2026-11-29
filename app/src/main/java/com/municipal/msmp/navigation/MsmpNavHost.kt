package com.municipal.msmp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.municipal.msmp.di.AppContainer
import com.municipal.msmp.domain.model.AppealSourceModule
import com.municipal.msmp.domain.model.DocumentCategoryCode
import com.municipal.msmp.domain.model.IntegratedMaintenanceJobItem
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.presentation.screens.bookingadmin.BookingApplicationManagementScreen
import com.municipal.msmp.presentation.screens.bookingadmin.BookingApplicationManagementViewModel
import com.municipal.msmp.presentation.screens.bookingadmin.BookingApplicationReviewScreen
import com.municipal.msmp.presentation.screens.bookingadmin.BookingApplicationReviewViewModel
import com.municipal.msmp.presentation.screens.bookingadmin.BookingHistoryScreen
import com.municipal.msmp.presentation.screens.bookingadmin.BookingHistoryViewModel
import com.municipal.msmp.presentation.screens.bookingadmin.BookingOfficerDashboardScreen
import com.municipal.msmp.presentation.screens.bookingadmin.BookingOfficerDashboardViewModel
import com.municipal.msmp.presentation.screens.bookingadmin.FacilityClosuresScreen
import com.municipal.msmp.presentation.screens.bookingadmin.FacilityClosuresViewModel
import com.municipal.msmp.presentation.screens.bookingadmin.FacilityManagementScreen
import com.municipal.msmp.presentation.screens.bookingadmin.FacilityManagementViewModel
import com.municipal.msmp.presentation.screens.bookingadmin.FacilityOperatingHoursScreen
import com.municipal.msmp.presentation.screens.bookingadmin.FacilityOperatingHoursViewModel
import com.municipal.msmp.presentation.screens.citizen.CitizenAccountSettingsScreen
import com.municipal.msmp.presentation.screens.citizen.CitizenDashboardScreen
import com.municipal.msmp.presentation.screens.citizen.CitizenDashboardViewModel
import com.municipal.msmp.presentation.screens.citizen.PublicAnnouncementsScreen
import com.municipal.msmp.presentation.screens.complaints.AppealDetailScreen
import com.municipal.msmp.presentation.screens.complaints.AppealDetailViewModel
import com.municipal.msmp.presentation.screens.complaints.ComplaintDetailScreen
import com.municipal.msmp.presentation.screens.complaints.ComplaintDetailViewModel
import com.municipal.msmp.presentation.screens.complaints.ComplaintsPortalScreen
import com.municipal.msmp.presentation.screens.complaints.ComplaintsPortalViewModel
import com.municipal.msmp.presentation.screens.complaints.ConsultationDetailScreen
import com.municipal.msmp.presentation.screens.complaints.ConsultationDetailViewModel
import com.municipal.msmp.presentation.screens.complaints.OfficerAppealReviewScreen
import com.municipal.msmp.presentation.screens.complaints.OfficerAppealReviewViewModel
import com.municipal.msmp.presentation.screens.complaints.OfficerAppealsQueueScreen
import com.municipal.msmp.presentation.screens.complaints.OfficerAppealsQueueViewModel
import com.municipal.msmp.presentation.screens.complaints.OfficerComplaintReviewScreen
import com.municipal.msmp.presentation.screens.complaints.OfficerComplaintReviewViewModel
import com.municipal.msmp.presentation.screens.complaints.OfficerComplaintsQueueScreen
import com.municipal.msmp.presentation.screens.complaints.OfficerComplaintsQueueViewModel
import com.municipal.msmp.presentation.screens.complaints.PublicParticipationScreen
import com.municipal.msmp.presentation.screens.complaints.PublicParticipationViewModel
import com.municipal.msmp.presentation.screens.complaints.SubmitAppealScreen
import com.municipal.msmp.presentation.screens.complaints.SubmitAppealViewModel
import com.municipal.msmp.presentation.screens.complaints.SubmitComplaintScreen
import com.municipal.msmp.presentation.screens.complaints.SubmitComplaintViewModel
import com.municipal.msmp.presentation.screens.compliance.ComplianceDashboardScreen
import com.municipal.msmp.presentation.screens.compliance.ComplianceDashboardViewModel
import com.municipal.msmp.presentation.screens.compliance.ComplianceRegisterScreen
import com.municipal.msmp.presentation.screens.compliance.ComplianceRegisterViewModel
import com.municipal.msmp.presentation.screens.compliance.ComplianceReportsScreen
import com.municipal.msmp.presentation.screens.compliance.ComplianceReportsViewModel
import com.municipal.msmp.presentation.screens.compliance.ComplianceRequirementDetailScreen
import com.municipal.msmp.presentation.screens.compliance.ComplianceRequirementDetailViewModel
import com.municipal.msmp.presentation.screens.compliance.CorrectiveActionsScreen
import com.municipal.msmp.presentation.screens.compliance.CorrectiveActionsViewModel
import com.municipal.msmp.presentation.screens.compliance.PerformanceManagementScreen
import com.municipal.msmp.presentation.screens.compliance.PerformanceManagementViewModel
import com.municipal.msmp.presentation.screens.compliance.RiskDetailScreen
import com.municipal.msmp.presentation.screens.compliance.RiskDetailViewModel
import com.municipal.msmp.presentation.screens.compliance.RiskRegisterScreen
import com.municipal.msmp.presentation.screens.compliance.RiskRegisterViewModel
import com.municipal.msmp.presentation.screens.documents.DocumentCentreScreen
import com.municipal.msmp.presentation.screens.documents.DocumentCentreViewModel
import com.municipal.msmp.presentation.screens.documents.DocumentDetailScreen
import com.municipal.msmp.presentation.screens.documents.DocumentDetailViewModel
import com.municipal.msmp.presentation.screens.documents.UploadDocumentScreen
import com.municipal.msmp.presentation.screens.documents.UploadDocumentViewModel
import com.municipal.msmp.presentation.screens.facility.ApplyFacilityBookingScreen
import com.municipal.msmp.presentation.screens.facility.ApplyFacilityBookingViewModel
import com.municipal.msmp.presentation.screens.facility.FacilityAvailabilityCalendarScreen
import com.municipal.msmp.presentation.screens.facility.FacilityAvailabilityCalendarViewModel
import com.municipal.msmp.presentation.screens.facility.FacilityBookingDetailScreen
import com.municipal.msmp.presentation.screens.facility.FacilityBookingDetailViewModel
import com.municipal.msmp.presentation.screens.facility.FacilityDetailScreen
import com.municipal.msmp.presentation.screens.facility.FacilityDetailViewModel
import com.municipal.msmp.presentation.screens.facility.FacilityDirectoryScreen
import com.municipal.msmp.presentation.screens.facility.FacilityDirectoryViewModel
import com.municipal.msmp.presentation.screens.facility.MyFacilityBookingsScreen
import com.municipal.msmp.presentation.screens.facility.MyFacilityBookingsViewModel
import com.municipal.msmp.presentation.screens.finance.CitizenInvoiceDetailScreen
import com.municipal.msmp.presentation.screens.finance.CitizenInvoiceDetailViewModel
import com.municipal.msmp.presentation.screens.finance.CitizenInvoicesScreen
import com.municipal.msmp.presentation.screens.finance.CitizenInvoicesViewModel
import com.municipal.msmp.presentation.screens.finance.FinanceCreateInvoiceScreen
import com.municipal.msmp.presentation.screens.finance.FinanceCreateInvoiceViewModel
import com.municipal.msmp.presentation.screens.finance.FinanceDashboardScreen
import com.municipal.msmp.presentation.screens.finance.FinanceDashboardViewModel
import com.municipal.msmp.presentation.screens.finance.FinanceInvoiceDetailScreen
import com.municipal.msmp.presentation.screens.finance.FinanceInvoiceDetailViewModel
import com.municipal.msmp.presentation.screens.finance.FinanceInvoicesScreen
import com.municipal.msmp.presentation.screens.finance.FinanceInvoicesViewModel
import com.municipal.msmp.presentation.screens.finance.FinancePaymentDetailScreen
import com.municipal.msmp.presentation.screens.finance.FinancePaymentDetailViewModel
import com.municipal.msmp.presentation.screens.finance.FinancePaymentsScreen
import com.municipal.msmp.presentation.screens.finance.FinancePaymentsViewModel
import com.municipal.msmp.presentation.screens.finance.FinanceRefundsScreen
import com.municipal.msmp.presentation.screens.finance.FinanceRefundsViewModel
import com.municipal.msmp.presentation.screens.finance.FinanceReportsScreen
import com.municipal.msmp.presentation.screens.finance.FinanceReportsViewModel
import com.municipal.msmp.presentation.screens.fleet.FleetAssignmentsAndTripsScreen
import com.municipal.msmp.presentation.screens.fleet.FleetAssignmentsAndTripsViewModel
import com.municipal.msmp.presentation.screens.fleet.FleetDashboardScreen
import com.municipal.msmp.presentation.screens.fleet.FleetDashboardViewModel
import com.municipal.msmp.presentation.screens.fleet.FleetReportsScreen
import com.municipal.msmp.presentation.screens.fleet.FleetReportsViewModel
import com.municipal.msmp.presentation.screens.fleet.FleetVehiclesScreen
import com.municipal.msmp.presentation.screens.fleet.FleetVehiclesViewModel
import com.municipal.msmp.presentation.screens.fleet.RegisterOrEditVehicleScreen
import com.municipal.msmp.presentation.screens.fleet.RegisterOrEditVehicleViewModel
import com.municipal.msmp.presentation.screens.fleet.VehicleDetailScreen
import com.municipal.msmp.presentation.screens.fleet.VehicleDetailViewModel
import com.municipal.msmp.presentation.screens.forgotpassword.ForgotPasswordScreen
import com.municipal.msmp.presentation.screens.forgotpassword.ForgotPasswordViewModel
import com.municipal.msmp.presentation.screens.gis.AssetDetailScreen
import com.municipal.msmp.presentation.screens.gis.AssetDetailViewModel
import com.municipal.msmp.presentation.screens.gis.AssetRegisterScreen
import com.municipal.msmp.presentation.screens.gis.AssetRegisterViewModel
import com.municipal.msmp.presentation.screens.gis.GisAssetReportsScreen
import com.municipal.msmp.presentation.screens.gis.GisAssetReportsViewModel
import com.municipal.msmp.presentation.screens.gis.GisMapExplorerScreen
import com.municipal.msmp.presentation.screens.gis.GisMapExplorerViewModel
import com.municipal.msmp.presentation.screens.gis.RegisterOrEditAssetScreen
import com.municipal.msmp.presentation.screens.gis.RegisterOrEditAssetViewModel
import com.municipal.msmp.presentation.screens.hr.HrApplicantManagementScreen
import com.municipal.msmp.presentation.screens.hr.HrApplicantManagementViewModel
import com.municipal.msmp.presentation.screens.hr.HrApplicationReviewScreen
import com.municipal.msmp.presentation.screens.hr.HrApplicationReviewViewModel
import com.municipal.msmp.presentation.screens.hr.HrDashboardScreen
import com.municipal.msmp.presentation.screens.hr.HrDashboardViewModel
import com.municipal.msmp.presentation.screens.hr.HrInterviewScheduleScreen
import com.municipal.msmp.presentation.screens.hr.HrInterviewScheduleViewModel
import com.municipal.msmp.presentation.screens.hr.HrVacancyEditorScreen
import com.municipal.msmp.presentation.screens.hr.HrVacancyEditorViewModel
import com.municipal.msmp.presentation.screens.hr.HrVacancyManagementScreen
import com.municipal.msmp.presentation.screens.hr.HrVacancyManagementViewModel
import com.municipal.msmp.presentation.screens.inventory.InventoryDashboardScreen
import com.municipal.msmp.presentation.screens.inventory.InventoryDashboardViewModel
import com.municipal.msmp.presentation.screens.inventory.InventoryItemDetailScreen
import com.municipal.msmp.presentation.screens.inventory.InventoryItemDetailViewModel
import com.municipal.msmp.presentation.screens.inventory.InventoryMovementsScreen
import com.municipal.msmp.presentation.screens.inventory.InventoryMovementsViewModel
import com.municipal.msmp.presentation.screens.inventory.InventoryProcurementPrepScreen
import com.municipal.msmp.presentation.screens.inventory.InventoryProcurementPrepViewModel
import com.municipal.msmp.presentation.screens.inventory.InventoryRegisterScreen
import com.municipal.msmp.presentation.screens.inventory.InventoryRegisterViewModel
import com.municipal.msmp.presentation.screens.inventory.InventoryStockRequestsScreen
import com.municipal.msmp.presentation.screens.inventory.InventoryStockRequestsViewModel
import com.municipal.msmp.presentation.screens.inventory.RegisterOrEditInventoryItemScreen
import com.municipal.msmp.presentation.screens.inventory.RegisterOrEditInventoryItemViewModel
import com.municipal.msmp.presentation.screens.login.LoginScreen
import com.municipal.msmp.presentation.screens.login.LoginViewModel
import com.municipal.msmp.presentation.screens.maintenance.MaintenanceCategoriesScreen
import com.municipal.msmp.presentation.screens.maintenance.MaintenanceCategoriesViewModel
import com.municipal.msmp.presentation.screens.maintenance.MaintenanceRequestDetailScreen
import com.municipal.msmp.presentation.screens.maintenance.MaintenanceRequestDetailViewModel
import com.municipal.msmp.presentation.screens.maintenance.MyMaintenanceRequestsScreen
import com.municipal.msmp.presentation.screens.maintenance.MyMaintenanceRequestsViewModel
import com.municipal.msmp.presentation.screens.maintenance.SubmitMaintenanceRequestScreen
import com.municipal.msmp.presentation.screens.maintenance.SubmitMaintenanceRequestViewModel
import com.municipal.msmp.presentation.screens.notifications.NotificationCentreScreen
import com.municipal.msmp.presentation.screens.notifications.NotificationCentreViewModel
import com.municipal.msmp.presentation.screens.notifications.NotificationDetailScreen
import com.municipal.msmp.presentation.screens.notifications.NotificationDetailViewModel
import com.municipal.msmp.presentation.screens.notifications.NotificationPreferencesScreen
import com.municipal.msmp.presentation.screens.notifications.NotificationPreferencesViewModel
import com.municipal.msmp.presentation.screens.operations.AdminMaintenanceDashboardScreen
import com.municipal.msmp.presentation.screens.operations.AdminMaintenanceDashboardViewModel
import com.municipal.msmp.presentation.screens.operations.AdminRequestDetailScreen
import com.municipal.msmp.presentation.screens.operations.AdminRequestDetailViewModel
import com.municipal.msmp.presentation.screens.operations.AdminRequestManagementScreen
import com.municipal.msmp.presentation.screens.operations.AdminRequestManagementViewModel
import com.municipal.msmp.presentation.screens.operations.SupervisorDashboardScreen
import com.municipal.msmp.presentation.screens.operations.SupervisorDashboardViewModel
import com.municipal.msmp.presentation.screens.operations.SupervisorVerificationScreen
import com.municipal.msmp.presentation.screens.operations.SupervisorVerificationViewModel
import com.municipal.msmp.presentation.screens.operations.TechnicianAssignedJobsScreen
import com.municipal.msmp.presentation.screens.operations.TechnicianAssignedJobsViewModel
import com.municipal.msmp.presentation.screens.operations.TechnicianDashboardScreen
import com.municipal.msmp.presentation.screens.operations.TechnicianDashboardViewModel
import com.municipal.msmp.presentation.screens.operations.TechnicianJobDetailScreen
import com.municipal.msmp.presentation.screens.operations.TechnicianJobDetailViewModel
import com.municipal.msmp.presentation.screens.operations.TechnicianManagementScreen
import com.municipal.msmp.presentation.screens.operations.TechnicianManagementViewModel
import com.municipal.msmp.presentation.screens.organisation.DepartmentDirectoryScreen
import com.municipal.msmp.presentation.screens.organisation.DepartmentDirectoryViewModel
import com.municipal.msmp.presentation.screens.organisation.DepartmentManagerDashboardScreen
import com.municipal.msmp.presentation.screens.organisation.DepartmentManagerDashboardViewModel
import com.municipal.msmp.presentation.screens.organisation.EmployeeDetailScreen
import com.municipal.msmp.presentation.screens.organisation.EmployeeDetailViewModel
import com.municipal.msmp.presentation.screens.organisation.EmployeeDirectoryScreen
import com.municipal.msmp.presentation.screens.organisation.EmployeeDirectoryViewModel
import com.municipal.msmp.presentation.screens.organisation.OrganisationHierarchyScreen
import com.municipal.msmp.presentation.screens.organisation.OrganisationHierarchyViewModel
import com.municipal.msmp.presentation.screens.procurement.ProcurementDashboardScreen
import com.municipal.msmp.presentation.screens.procurement.ProcurementDashboardViewModel
import com.municipal.msmp.presentation.screens.procurement.ProcurementRequestDetailScreen
import com.municipal.msmp.presentation.screens.procurement.ProcurementRequestDetailViewModel
import com.municipal.msmp.presentation.screens.procurement.ProcurementRequestsScreen
import com.municipal.msmp.presentation.screens.procurement.ProcurementRequestsViewModel
import com.municipal.msmp.presentation.screens.procurement.PurchaseOrderDetailScreen
import com.municipal.msmp.presentation.screens.procurement.PurchaseOrderDetailViewModel
import com.municipal.msmp.presentation.screens.procurement.PurchaseOrdersScreen
import com.municipal.msmp.presentation.screens.procurement.PurchaseOrdersViewModel
import com.municipal.msmp.presentation.screens.procurement.SupplierDetailScreen
import com.municipal.msmp.presentation.screens.procurement.SupplierDetailViewModel
import com.municipal.msmp.presentation.screens.procurement.SupplierDirectoryScreen
import com.municipal.msmp.presentation.screens.procurement.SupplierDirectoryViewModel
import com.municipal.msmp.presentation.screens.profile.ProfileScreen
import com.municipal.msmp.presentation.screens.profile.ProfileViewModel
import com.municipal.msmp.presentation.screens.projects.ProjectDetailScreen
import com.municipal.msmp.presentation.screens.projects.ProjectDetailViewModel
import com.municipal.msmp.presentation.screens.projects.ProjectFinancialsScreen
import com.municipal.msmp.presentation.screens.projects.ProjectFinancialsViewModel
import com.municipal.msmp.presentation.screens.projects.ProjectRegisterScreen
import com.municipal.msmp.presentation.screens.projects.ProjectRegisterViewModel
import com.municipal.msmp.presentation.screens.projects.ProjectsDashboardScreen
import com.municipal.msmp.presentation.screens.projects.ProjectsDashboardViewModel
import com.municipal.msmp.presentation.screens.projects.PublicProjectsScreen
import com.municipal.msmp.presentation.screens.projects.PublicProjectsViewModel
import com.municipal.msmp.presentation.screens.projects.RegisterOrEditProjectScreen
import com.municipal.msmp.presentation.screens.projects.RegisterOrEditProjectViewModel
import com.municipal.msmp.presentation.screens.recruitment.ApplyForJobScreen
import com.municipal.msmp.presentation.screens.recruitment.ApplyForJobViewModel
import com.municipal.msmp.presentation.screens.recruitment.CandidatePortalScreen
import com.municipal.msmp.presentation.screens.recruitment.CandidatePortalViewModel
import com.municipal.msmp.presentation.screens.recruitment.CandidateProfileScreen
import com.municipal.msmp.presentation.screens.recruitment.CandidateProfileViewModel
import com.municipal.msmp.presentation.screens.recruitment.JobApplicationDetailScreen
import com.municipal.msmp.presentation.screens.recruitment.JobApplicationDetailViewModel
import com.municipal.msmp.presentation.screens.recruitment.MyJobApplicationsScreen
import com.municipal.msmp.presentation.screens.recruitment.MyJobApplicationsViewModel
import com.municipal.msmp.presentation.screens.recruitment.VacancyDetailScreen
import com.municipal.msmp.presentation.screens.recruitment.VacancyDetailViewModel
import com.municipal.msmp.presentation.screens.recruitment.VacancyDirectoryScreen
import com.municipal.msmp.presentation.screens.recruitment.VacancyDirectoryViewModel
import com.municipal.msmp.presentation.screens.registration.RegistrationScreen
import com.municipal.msmp.presentation.screens.registration.RegistrationViewModel
import com.municipal.msmp.presentation.screens.splash.SplashScreen
import com.municipal.msmp.presentation.screens.splash.SplashViewModel
import com.municipal.msmp.presentation.screens.sysadmin.AuditAndSecurityLogScreen
import com.municipal.msmp.presentation.screens.sysadmin.AuditAndSecurityLogViewModel
import com.municipal.msmp.presentation.screens.sysadmin.AuditDashboardScreen
import com.municipal.msmp.presentation.screens.sysadmin.SecurityReviewAndBackupScreen
import com.municipal.msmp.presentation.screens.sysadmin.SecurityReviewAndBackupViewModel
import com.municipal.msmp.presentation.screens.sysadmin.SystemAdminDashboardScreen
import com.municipal.msmp.presentation.screens.sysadmin.SystemAdminDashboardViewModel
import com.municipal.msmp.presentation.screens.sysadmin.SystemConfigurationScreen
import com.municipal.msmp.presentation.screens.sysadmin.SystemConfigurationViewModel
import com.municipal.msmp.presentation.screens.sysadmin.UserManagementScreen
import com.municipal.msmp.presentation.screens.sysadmin.UserManagementViewModel
import com.municipal.msmp.presentation.screens.sysadmin.UserSecurityDetailScreen
import com.municipal.msmp.presentation.screens.sysadmin.UserSecurityDetailViewModel
import com.municipal.msmp.presentation.screens.welcome.WelcomeScreen
import com.municipal.msmp.presentation.screens.welcome.WelcomeViewModel
import com.municipal.msmp.presentation.screens.workforce.AttendanceAndLeaveScreen
import com.municipal.msmp.presentation.screens.workforce.AttendanceAndLeaveViewModel
import com.municipal.msmp.presentation.screens.workforce.FieldTaskDetailScreen
import com.municipal.msmp.presentation.screens.workforce.FieldTaskDetailViewModel
import com.municipal.msmp.presentation.screens.workforce.FieldTasksScreen
import com.municipal.msmp.presentation.screens.workforce.FieldTasksViewModel
import com.municipal.msmp.presentation.screens.workforce.ShiftSchedulingScreen
import com.municipal.msmp.presentation.screens.workforce.ShiftSchedulingViewModel
import com.municipal.msmp.presentation.screens.workforce.WorkforceDashboardScreen
import com.municipal.msmp.presentation.screens.workforce.WorkforceDashboardViewModel
import kotlinx.coroutines.launch

@Composable
fun MsmpNavHost(
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val currentUser by appContainer.sessionManager.currentUser.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    val handleOpenNotifications: () -> Unit = {
        navController.navigate(MsmpDestination.NotificationCentre.route) {
            launchSingleTop = true
        }
    }
    val handleOpenDocuments: () -> Unit = {
        navController.navigate(MsmpDestination.DocumentCentre.route) {
            launchSingleTop = true
        }
    }
    val handleOpenGisMap: () -> Unit = {
        navController.navigate(MsmpDestination.GisMapExplorer.route) {
            launchSingleTop = true
        }
    }
    val handleOpenAssetRegister: () -> Unit = {
        navController.navigate(MsmpDestination.AssetRegister.route) {
            launchSingleTop = true
        }
    }
    val handleOpenFleet: () -> Unit = {
        navController.navigate(MsmpDestination.FleetDashboard.route) {
            launchSingleTop = true
        }
    }
    val handleOpenInventory: () -> Unit = {
        navController.navigate(MsmpDestination.StoresAndInventoryDashboard.route) {
            launchSingleTop = true
        }
    }
    val handleOpenProjects: () -> Unit = {
        navController.navigate(MsmpDestination.ProjectsDashboard.route) {
            launchSingleTop = true
        }
    }
    val handleOpenProcurement: () -> Unit = {
        navController.navigate(MsmpDestination.ProcurementDashboard.route) {
            launchSingleTop = true
        }
    }
    val handleOpenProcurementPayables: () -> Unit = {
        navController.navigate(MsmpDestination.purchaseOrdersRoute(financeOnly = true)) {
            launchSingleTop = true
        }
    }
    val handleOpenComplianceRiskPerformance: () -> Unit = {
        navController.navigate(MsmpDestination.ComplianceDashboard.route) {
            launchSingleTop = true
        }
    }
    val handleOpenWorkforceScheduling: () -> Unit = {
        navController.navigate(MsmpDestination.WorkforceDashboard.route) {
            launchSingleTop = true
        }
    }
    val handleOpenIntegratedMaintenanceJob: (IntegratedMaintenanceJobItem) -> Unit = { job ->
        val role = currentUser?.primaryRoleCode
        val targetRoute = when {
            role.equals(UserRoleType.TECHNICIAN.roleCode, ignoreCase = true) ->
                MsmpDestination.technicianJobDetailRoute(job.requestId)
            role.equals(UserRoleType.SUPERVISOR.roleCode, ignoreCase = true) &&
                (job.statusCode == "COMPLETION_SUBMITTED" || job.statusCode == "VERIFICATION_REQUIRED") ->
                MsmpDestination.supervisorVerificationRoute(job.requestId)
            role.equals(UserRoleType.SUPERVISOR.roleCode, ignoreCase = true) ->
                MsmpDestination.supervisorVerificationRoute(job.requestId)
            else -> MsmpDestination.adminRequestDetailRoute(job.requestId)
        }
        navController.navigate(targetRoute) {
            launchSingleTop = true
        }
    }
    val handleSignOut: () -> Unit = {
        val activeToken = currentUser?.sessionToken
        coroutineScope.launch {
            appContainer.authRepository.logout(activeToken)
            appContainer.sessionManager.clearSession()
            navController.navigate(MsmpDestination.Welcome.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = MsmpDestination.Splash.route,
        modifier = modifier
    ) {
        composable(route = MsmpDestination.Splash.route) {
            val splashViewModel: SplashViewModel = viewModel(
                factory = SplashViewModel.provideFactory(
                    identityRepository = appContainer.identityRepository,
                    authRepository = appContainer.authRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            SplashScreen(
                viewModel = splashViewModel,
                onNavigateToWelcome = {
                    navController.navigate(MsmpDestination.Welcome.route) {
                        popUpTo(MsmpDestination.Splash.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToDashboard = { role ->
                    val destination = MsmpDestination.dashboardForRole(role)
                    navController.navigate(destination.route) {
                        popUpTo(MsmpDestination.Splash.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.Welcome.route) {
            val welcomeViewModel: WelcomeViewModel = viewModel(
                factory = WelcomeViewModel.provideFactory(appContainer.identityRepository)
            )
            WelcomeScreen(
                viewModel = welcomeViewModel,
                onNavigateToLogin = {
                    navController.navigate(MsmpDestination.Login.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToRegistration = {
                    navController.navigate(MsmpDestination.Registration.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.Login.route) {
            val loginViewModel: LoginViewModel = viewModel(
                factory = LoginViewModel.provideFactory(
                    authRepository = appContainer.authRepository,
                    identityRepository = appContainer.identityRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            LoginScreen(
                viewModel = loginViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRegistration = {
                    navController.navigate(MsmpDestination.Registration.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToForgotPassword = {
                    navController.navigate(MsmpDestination.ForgotPassword.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToDashboard = { role ->
                    val destination = MsmpDestination.dashboardForRole(role)
                    navController.navigate(destination.route) {
                        popUpTo(MsmpDestination.Welcome.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.Registration.route) {
            val registrationViewModel: RegistrationViewModel = viewModel(
                factory = RegistrationViewModel.provideFactory(appContainer.authRepository)
            )
            RegistrationScreen(
                viewModel = registrationViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLogin = {
                    navController.navigate(MsmpDestination.Login.route) {
                        popUpTo(MsmpDestination.Welcome.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.ForgotPassword.route) {
            val forgotPasswordViewModel: ForgotPasswordViewModel = viewModel(
                factory = ForgotPasswordViewModel.provideFactory(appContainer.authRepository)
            )
            ForgotPasswordScreen(
                viewModel = forgotPasswordViewModel,
                onNavigateBack = { navController.popBackStack() },
                onReturnToLogin = {
                    navController.navigate(MsmpDestination.Login.route) {
                        popUpTo(MsmpDestination.Welcome.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.Profile.route) {
            val profileViewModel: ProfileViewModel = viewModel(
                factory = ProfileViewModel.provideFactory(
                    identityRepository = appContainer.identityRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            ProfileScreen(
                viewModel = profileViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSignOut = handleSignOut
            )
        }

        composable(route = MsmpDestination.CitizenDashboard.route) {
            val dashboardViewModel: CitizenDashboardViewModel = viewModel(
                factory = CitizenDashboardViewModel.provideFactory(
                    citizenDashboardRepository = appContainer.citizenDashboardRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            val profileViewModel: ProfileViewModel = viewModel(
                factory = ProfileViewModel.provideFactory(
                    identityRepository = appContainer.identityRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            CitizenDashboardScreen(
                viewModel = dashboardViewModel,
                profileViewModel = profileViewModel,
                onNavigateToShortcut = { shortcutId ->
                    val target = MsmpDestination.destinationForCitizenShortcut(shortcutId)
                    navController.navigate(target.route) {
                        launchSingleTop = true
                    }
                },
                onOpenMaintenanceRequestDetail = { requestId ->
                    navController.navigate(
                        MsmpDestination.maintenanceRequestDetailRoute(requestId)
                    ) {
                        launchSingleTop = true
                    }
                },
                onOpenFacilityBookingDetail = { bookingId ->
                    navController.navigate(
                        MsmpDestination.bookingDetailsRoute(bookingId)
                    ) {
                        launchSingleTop = true
                    }
                },
                onOpenJobApplicationDetail = { applicationId ->
                    navController.navigate(
                        MsmpDestination.jobApplicationDetailRoute(applicationId)
                    ) {
                        launchSingleTop = true
                    }
                },
                onOpenComplaintDetail = { complaintId ->
                    navController.navigate(
                        MsmpDestination.complaintDetailRoute(complaintId)
                    ) {
                        launchSingleTop = true
                    }
                },
                onOpenAppealDetail = { appealId ->
                    navController.navigate(
                        MsmpDestination.appealDetailRoute(appealId)
                    ) {
                        launchSingleTop = true
                    }
                },
                onOpenPublicParticipation = {
                    navController.navigate(MsmpDestination.PublicParticipation.route) {
                        launchSingleTop = true
                    }
                },
                onOpenGisMap = handleOpenGisMap,
                onOpenAnnouncements = {
                    navController.navigate(MsmpDestination.PublicAnnouncements.route) {
                        launchSingleTop = true
                    }
                },
                onOpenAccountSettings = {
                    navController.navigate(MsmpDestination.CitizenAccountSettings.route) {
                        launchSingleTop = true
                    }
                },
                onOpenInvoices = {
                    navController.navigate(MsmpDestination.CitizenInvoices.route) {
                        launchSingleTop = true
                    }
                },
                onOpenNotificationCentre = handleOpenNotifications,
                onOpenNotificationPreferences = {
                    navController.navigate(MsmpDestination.NotificationPreferences.route) {
                        launchSingleTop = true
                    }
                },
                onOpenDocumentCentre = handleOpenDocuments,
                onSignOut = handleSignOut
            )
        }

        composable(route = MsmpDestination.MaintenanceCategories.route) {
            val categoriesViewModel: MaintenanceCategoriesViewModel = viewModel(
                factory = MaintenanceCategoriesViewModel.provideFactory(
                    maintenanceRepository = appContainer.maintenanceRepository
                )
            )
            MaintenanceCategoriesScreen(
                viewModel = categoriesViewModel,
                onNavigateBack = { navController.popBackStack() },
                onCategorySelected = { categoryId ->
                    navController.navigate(
                        MsmpDestination.submitMaintenanceRequestRoute(categoryId = categoryId)
                    ) {
                        launchSingleTop = true
                    }
                },
                onOpenMyRequests = {
                    navController.navigate(MsmpDestination.MyMaintenanceRequests.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.SubmitMaintenanceRequest.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_CATEGORY_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                },
                navArgument(MsmpDestination.ARG_EDIT_REQUEST_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val rawCategoryId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_CATEGORY_ID) ?: -1L
            val rawEditId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_EDIT_REQUEST_ID) ?: -1L
            val submitViewModel: SubmitMaintenanceRequestViewModel = viewModel(
                factory = SubmitMaintenanceRequestViewModel.provideFactory(
                    initialCategoryId = rawCategoryId.takeIf { it > 0L },
                    editRequestId = rawEditId.takeIf { it > 0L },
                    maintenanceRepository = appContainer.maintenanceRepository,
                    attachmentStorageManager = appContainer.attachmentStorageManager,
                    sessionManager = appContainer.sessionManager
                )
            )
            SubmitMaintenanceRequestScreen(
                viewModel = submitViewModel,
                attachmentStorageManager = appContainer.attachmentStorageManager,
                onNavigateBack = { navController.popBackStack() },
                onOpenRequestDetail = { requestId ->
                    navController.navigate(
                        MsmpDestination.maintenanceRequestDetailRoute(requestId)
                    ) {
                        popUpTo(MsmpDestination.CitizenDashboard.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onOpenMyRequests = {
                    navController.navigate(MsmpDestination.MyMaintenanceRequests.route) {
                        popUpTo(MsmpDestination.CitizenDashboard.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onReturnToDashboard = {
                    navController.popBackStack(
                        route = MsmpDestination.CitizenDashboard.route,
                        inclusive = false
                    )
                }
            )
        }

        composable(route = MsmpDestination.MyMaintenanceRequests.route) {
            val myRequestsViewModel: MyMaintenanceRequestsViewModel = viewModel(
                factory = MyMaintenanceRequestsViewModel.provideFactory(
                    maintenanceRepository = appContainer.maintenanceRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            MyMaintenanceRequestsScreen(
                viewModel = myRequestsViewModel,
                onNavigateBack = { navController.popBackStack() },
                onReportNewIssue = {
                    navController.navigate(MsmpDestination.MaintenanceCategories.route) {
                        launchSingleTop = true
                    }
                },
                onRequestSelected = { requestId ->
                    navController.navigate(
                        MsmpDestination.maintenanceRequestDetailRoute(requestId)
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.MaintenanceRequestDetail.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_REQUEST_ID) {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val requestId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_REQUEST_ID) ?: -1L
            val detailViewModel: MaintenanceRequestDetailViewModel = viewModel(
                factory = MaintenanceRequestDetailViewModel.provideFactory(
                    requestId = requestId,
                    maintenanceRepository = appContainer.maintenanceRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            MaintenanceRequestDetailScreen(
                viewModel = detailViewModel,
                attachmentStorageManager = appContainer.attachmentStorageManager,
                onNavigateBack = { navController.popBackStack() },
                onEditRequest = { targetRequestId, categoryId ->
                    navController.navigate(
                        MsmpDestination.submitMaintenanceRequestRoute(
                            categoryId = categoryId,
                            editRequestId = targetRequestId
                        )
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.PublicAnnouncements.route) {
            val dashboardViewModel: CitizenDashboardViewModel = viewModel(
                factory = CitizenDashboardViewModel.provideFactory(
                    citizenDashboardRepository = appContainer.citizenDashboardRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            PublicAnnouncementsScreen(
                viewModel = dashboardViewModel,
                onNavigateBack = { navController.popBackStack() },
                onOpenPublicParticipation = {
                    navController.navigate(MsmpDestination.PublicParticipation.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.CitizenAccountSettings.route) {
            val dashboardViewModel: CitizenDashboardViewModel = viewModel(
                factory = CitizenDashboardViewModel.provideFactory(
                    citizenDashboardRepository = appContainer.citizenDashboardRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            CitizenAccountSettingsScreen(
                viewModel = dashboardViewModel,
                onNavigateBack = { navController.popBackStack() },
                onOpenForgotPasswordRecovery = {
                    navController.navigate(MsmpDestination.ForgotPassword.route) {
                        launchSingleTop = true
                    }
                },
                onSignOut = handleSignOut
            )
        }

        composable(route = MsmpDestination.PublicProjects.route) {
            val publicProjectsVm: PublicProjectsViewModel = viewModel(
                factory = PublicProjectsViewModel.provideFactory(appContainer.projectRepository)
            )
            PublicProjectsScreen(
                viewModel = publicProjectsVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.MunicipalProjectsPlaceholder.route) {
            val publicProjectsVm: PublicProjectsViewModel = viewModel(
                factory = PublicProjectsViewModel.provideFactory(appContainer.projectRepository)
            )
            PublicProjectsScreen(
                viewModel = publicProjectsVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.AdministratorDashboard.route) {
            val adminDashboardVm: AdminMaintenanceDashboardViewModel = viewModel(
                factory = AdminMaintenanceDashboardViewModel.provideFactory(
                    workflowRepository = appContainer.maintenanceWorkflowRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            AdminMaintenanceDashboardScreen(
                viewModel = adminDashboardVm,
                onOpenRequestManagement = {
                    navController.navigate(MsmpDestination.AdminRequestManagement.route) {
                        launchSingleTop = true
                    }
                },
                onOpenTechnicianManagement = {
                    navController.navigate(MsmpDestination.TechnicianManagement.route) {
                        launchSingleTop = true
                    }
                },
                onOpenRequestDetail = { requestId ->
                    navController.navigate(MsmpDestination.adminRequestDetailRoute(requestId)) {
                        launchSingleTop = true
                    }
                },
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onSignOut = handleSignOut,
                onOpenFacilityManagement = {
                    navController.navigate(MsmpDestination.FacilityManagement.route) {
                        launchSingleTop = true
                    }
                },
                onOpenDepartmentDirectory = {
                    navController.navigate(MsmpDestination.DepartmentDirectory.route) {
                        launchSingleTop = true
                    }
                },
                onOpenEmployeeDirectory = {
                    navController.navigate(MsmpDestination.EmployeeDirectory.route) {
                        launchSingleTop = true
                    }
                },
                onOpenOrganisationHierarchy = {
                    navController.navigate(MsmpDestination.OrganisationHierarchy.route) {
                        launchSingleTop = true
                    }
                },
                onOpenComplaintsAppeals = {
                    navController.navigate(MsmpDestination.OfficerComplaintsQueue.route) {
                        launchSingleTop = true
                    }
                },
                onOpenPublicParticipation = {
                    navController.navigate(MsmpDestination.PublicParticipation.route) {
                        launchSingleTop = true
                    }
                },
                onOpenGisMap = handleOpenGisMap,
                onOpenAssetRegister = handleOpenAssetRegister,
                onOpenFleet = handleOpenFleet,
                onOpenInventory = handleOpenInventory,
                onOpenProjects = handleOpenProjects,
                onOpenProcurement = handleOpenProcurement,
                onOpenComplianceRiskPerformance = handleOpenComplianceRiskPerformance,
                onOpenWorkforceScheduling = handleOpenWorkforceScheduling,
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments
            )
        }

        composable(route = MsmpDestination.AdminRequestManagement.route) {
            val queueVm: AdminRequestManagementViewModel = viewModel(
                factory = AdminRequestManagementViewModel.provideFactory(
                    workflowRepository = appContainer.maintenanceWorkflowRepository,
                    maintenanceRepository = appContainer.maintenanceRepository
                )
            )
            AdminRequestManagementScreen(
                viewModel = queueVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenRequestDetail = { requestId ->
                    navController.navigate(MsmpDestination.adminRequestDetailRoute(requestId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.AdminRequestDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_REQUEST_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val requestId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_REQUEST_ID) ?: -1L
            val detailVm: AdminRequestDetailViewModel = viewModel(
                factory = AdminRequestDetailViewModel.provideFactory(
                    requestId = requestId,
                    workflowRepository = appContainer.maintenanceWorkflowRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            AdminRequestDetailScreen(
                viewModel = detailVm,
                attachmentStorageManager = appContainer.attachmentStorageManager,
                onNavigateBack = { navController.popBackStack() },
                onOpenTechnicianManagement = {
                    navController.navigate(MsmpDestination.TechnicianManagement.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.TechnicianManagement.route) {
            val techMgmtVm: TechnicianManagementViewModel = viewModel(
                factory = TechnicianManagementViewModel.provideFactory(
                    workflowRepository = appContainer.maintenanceWorkflowRepository,
                    maintenanceRepository = appContainer.maintenanceRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            TechnicianManagementScreen(
                viewModel = techMgmtVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenRequestDetail = { requestId ->
                    navController.navigate(MsmpDestination.adminRequestDetailRoute(requestId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.TechnicianDashboard.route) {
            val techDashboardVm: TechnicianDashboardViewModel = viewModel(
                factory = TechnicianDashboardViewModel.provideFactory(
                    workflowRepository = appContainer.maintenanceWorkflowRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            TechnicianDashboardScreen(
                viewModel = techDashboardVm,
                onOpenAssignedJobs = {
                    navController.navigate(MsmpDestination.TechnicianAssignedJobs.route) {
                        launchSingleTop = true
                    }
                },
                onOpenJobDetail = { requestId ->
                    navController.navigate(MsmpDestination.technicianJobDetailRoute(requestId)) {
                        launchSingleTop = true
                    }
                },
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onSignOut = handleSignOut,
                onOpenGisMap = handleOpenGisMap,
                onOpenAssetRegister = handleOpenAssetRegister,
                onOpenInventory = handleOpenInventory,
                onOpenWorkforceScheduling = handleOpenWorkforceScheduling,
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments
            )
        }

        composable(route = MsmpDestination.TechnicianAssignedJobs.route) {
            val assignedVm: TechnicianAssignedJobsViewModel = viewModel(
                factory = TechnicianAssignedJobsViewModel.provideFactory(
                    workflowRepository = appContainer.maintenanceWorkflowRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            TechnicianAssignedJobsScreen(
                viewModel = assignedVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenJobDetail = { requestId ->
                    navController.navigate(MsmpDestination.technicianJobDetailRoute(requestId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.TechnicianJobDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_REQUEST_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val requestId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_REQUEST_ID) ?: -1L
            val jobDetailVm: TechnicianJobDetailViewModel = viewModel(
                factory = TechnicianJobDetailViewModel.provideFactory(
                    requestId = requestId,
                    workflowRepository = appContainer.maintenanceWorkflowRepository,
                    attachmentStorageManager = appContainer.attachmentStorageManager,
                    sessionManager = appContainer.sessionManager,
                    inventoryRepository = appContainer.inventoryRepository
                )
            )
            TechnicianJobDetailScreen(
                viewModel = jobDetailVm,
                attachmentStorageManager = appContainer.attachmentStorageManager,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.SupervisorDashboard.route) {
            val supervisorVm: SupervisorDashboardViewModel = viewModel(
                factory = SupervisorDashboardViewModel.provideFactory(
                    workflowRepository = appContainer.maintenanceWorkflowRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            SupervisorDashboardScreen(
                viewModel = supervisorVm,
                onOpenVerification = { requestId ->
                    navController.navigate(MsmpDestination.supervisorVerificationRoute(requestId)) {
                        launchSingleTop = true
                    }
                },
                onOpenTechnicianManagement = {
                    navController.navigate(MsmpDestination.TechnicianManagement.route) {
                        launchSingleTop = true
                    }
                },
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onSignOut = handleSignOut,
                onOpenGisMap = handleOpenGisMap,
                onOpenAssetRegister = handleOpenAssetRegister,
                onOpenFleet = handleOpenFleet,
                onOpenInventory = handleOpenInventory,
                onOpenWorkforceScheduling = handleOpenWorkforceScheduling,
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments
            )
        }

        composable(
            route = MsmpDestination.SupervisorVerification.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_REQUEST_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val requestId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_REQUEST_ID) ?: -1L
            val verifyVm: SupervisorVerificationViewModel = viewModel(
                factory = SupervisorVerificationViewModel.provideFactory(
                    requestId = requestId,
                    workflowRepository = appContainer.maintenanceWorkflowRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            SupervisorVerificationScreen(
                viewModel = verifyVm,
                attachmentStorageManager = appContainer.attachmentStorageManager,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.FacilityDirectory.route) {
            val directoryVm: FacilityDirectoryViewModel = viewModel(
                factory = FacilityDirectoryViewModel.provideFactory(
                    repository = appContainer.facilityBookingRepository
                )
            )
            FacilityDirectoryScreen(
                viewModel = directoryVm,
                onNavigateBack = { navController.popBackStack() },
                onFacilitySelected = { facilityId ->
                    navController.navigate(MsmpDestination.facilityDetailsRoute(facilityId)) {
                        launchSingleTop = true
                    }
                },
                onOpenMyBookings = {
                    navController.navigate(MsmpDestination.MyFacilityBookings.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.FacilityDetails.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_FACILITY_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val facilityId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_FACILITY_ID) ?: -1L
            val detailVm: FacilityDetailViewModel = viewModel(
                factory = FacilityDetailViewModel.provideFactory(
                    facilityId = facilityId,
                    repository = appContainer.facilityBookingRepository
                )
            )
            FacilityDetailScreen(
                viewModel = detailVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenAvailabilityCalendar = { id ->
                    navController.navigate(MsmpDestination.facilityAvailabilityCalendarRoute(id)) {
                        launchSingleTop = true
                    }
                },
                onApplyForBooking = { id ->
                    navController.navigate(MsmpDestination.applyFacilityBookingRoute(facilityId = id)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.FacilityAvailabilityCalendar.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_FACILITY_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val facilityId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_FACILITY_ID) ?: -1L
            val calendarVm: FacilityAvailabilityCalendarViewModel = viewModel(
                factory = FacilityAvailabilityCalendarViewModel.provideFactory(
                    facilityId = facilityId,
                    repository = appContainer.facilityBookingRepository
                )
            )
            FacilityAvailabilityCalendarScreen(
                viewModel = calendarVm,
                onNavigateBack = { navController.popBackStack() },
                onProceedToBooking = { fId, dateEpochDay, startMins, endMins ->
                    navController.navigate(
                        MsmpDestination.applyFacilityBookingRoute(
                            facilityId = fId,
                            dateEpochDay = dateEpochDay,
                            startMinutes = startMins,
                            endMinutes = endMins
                        )
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.ApplyFacilityBooking.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_FACILITY_ID) { type = NavType.LongType },
                navArgument(MsmpDestination.ARG_DATE_EPOCH_DAY) {
                    type = NavType.LongType
                    defaultValue = -1L
                },
                navArgument(MsmpDestination.ARG_START_MINUTES) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(MsmpDestination.ARG_END_MINUTES) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(MsmpDestination.ARG_DRAFT_BOOKING_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val facilityId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_FACILITY_ID) ?: -1L
            val rawDate = backStackEntry.arguments?.getLong(MsmpDestination.ARG_DATE_EPOCH_DAY) ?: -1L
            val rawStart = backStackEntry.arguments?.getInt(MsmpDestination.ARG_START_MINUTES) ?: -1
            val rawEnd = backStackEntry.arguments?.getInt(MsmpDestination.ARG_END_MINUTES) ?: -1
            val rawDraftId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_DRAFT_BOOKING_ID) ?: -1L

            val applyVm: ApplyFacilityBookingViewModel = viewModel(
                factory = ApplyFacilityBookingViewModel.provideFactory(
                    facilityId = facilityId,
                    initialDateEpochDay = rawDate.takeIf { it > 0L },
                    initialStartMinutes = rawStart.takeIf { it >= 0 },
                    initialEndMinutes = rawEnd.takeIf { it > 0 },
                    draftBookingId = rawDraftId.takeIf { it > 0L },
                    repository = appContainer.facilityBookingRepository,
                    attachmentStorageManager = appContainer.attachmentStorageManager,
                    sessionManager = appContainer.sessionManager
                )
            )
            ApplyFacilityBookingScreen(
                viewModel = applyVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenBookingDetail = { bookingId ->
                    navController.navigate(MsmpDestination.bookingDetailsRoute(bookingId)) {
                        popUpTo(MsmpDestination.CitizenDashboard.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onOpenMyBookings = {
                    navController.navigate(MsmpDestination.MyFacilityBookings.route) {
                        popUpTo(MsmpDestination.CitizenDashboard.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.MyFacilityBookings.route) {
            val myBookingsVm: MyFacilityBookingsViewModel = viewModel(
                factory = MyFacilityBookingsViewModel.provideFactory(
                    repository = appContainer.facilityBookingRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            MyFacilityBookingsScreen(
                viewModel = myBookingsVm,
                onNavigateBack = { navController.popBackStack() },
                onBrowseFacilities = {
                    navController.navigate(MsmpDestination.FacilityDirectory.route) {
                        launchSingleTop = true
                    }
                },
                onBookingSelected = { bookingId ->
                    navController.navigate(MsmpDestination.bookingDetailsRoute(bookingId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.BookingDetails.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_BOOKING_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_BOOKING_ID) ?: -1L
            val detailVm: FacilityBookingDetailViewModel = viewModel(
                factory = FacilityBookingDetailViewModel.provideFactory(
                    bookingId = bookingId,
                    repository = appContainer.facilityBookingRepository,
                    attachmentStorageManager = appContainer.attachmentStorageManager,
                    sessionManager = appContainer.sessionManager,
                    financeRepository = appContainer.financeRepository
                )
            )
            FacilityBookingDetailScreen(
                viewModel = detailVm,
                onNavigateBack = { navController.popBackStack() },
                onResumeDraft = { facilityId, draftId ->
                    navController.navigate(
                        MsmpDestination.applyFacilityBookingRoute(
                            facilityId = facilityId,
                            draftBookingId = draftId
                        )
                    ) {
                        launchSingleTop = true
                    }
                },
                onOpenInvoiceDetail = { invoiceId ->
                    navController.navigate(MsmpDestination.citizenInvoiceDetailRoute(invoiceId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.FacilityBookingDashboard.route) {
            val officerDashboardVm: BookingOfficerDashboardViewModel = viewModel(
                factory = BookingOfficerDashboardViewModel.provideFactory(
                    repository = appContainer.facilityBookingRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            BookingOfficerDashboardScreen(
                viewModel = officerDashboardVm,
                onOpenApplicationManagement = {
                    navController.navigate(MsmpDestination.BookingApplicationManagement.route) {
                        launchSingleTop = true
                    }
                },
                onOpenFacilityManagement = {
                    navController.navigate(MsmpDestination.FacilityManagement.route) {
                        launchSingleTop = true
                    }
                },
                onOpenBookingHistory = {
                    navController.navigate(MsmpDestination.BookingHistory.route) {
                        launchSingleTop = true
                    }
                },
                onOpenReview = { bookingId ->
                    navController.navigate(MsmpDestination.bookingApplicationReviewRoute(bookingId)) {
                        launchSingleTop = true
                    }
                },
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onSignOut = handleSignOut,
                onOpenGisMap = handleOpenGisMap,
                onOpenAssetRegister = handleOpenAssetRegister,
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments
            )
        }

        composable(route = MsmpDestination.BookingApplicationManagement.route) {
            val queueVm: BookingApplicationManagementViewModel = viewModel(
                factory = BookingApplicationManagementViewModel.provideFactory(
                    repository = appContainer.facilityBookingRepository
                )
            )
            BookingApplicationManagementScreen(
                viewModel = queueVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenApplicationReview = { bookingId ->
                    navController.navigate(MsmpDestination.bookingApplicationReviewRoute(bookingId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.BookingApplicationReview.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_BOOKING_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_BOOKING_ID) ?: -1L
            val reviewVm: BookingApplicationReviewViewModel = viewModel(
                factory = BookingApplicationReviewViewModel.provideFactory(
                    bookingId = bookingId,
                    repository = appContainer.facilityBookingRepository,
                    sessionManager = appContainer.sessionManager,
                    financeRepository = appContainer.financeRepository
                )
            )
            BookingApplicationReviewScreen(
                viewModel = reviewVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenInvoiceDetail = { invoiceId ->
                    navController.navigate(MsmpDestination.financeInvoiceDetailRoute(invoiceId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.FacilityManagement.route) {
            val mgmtVm: FacilityManagementViewModel = viewModel(
                factory = FacilityManagementViewModel.provideFactory(
                    repository = appContainer.facilityBookingRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            FacilityManagementScreen(
                viewModel = mgmtVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenOperatingHours = { facilityId ->
                    navController.navigate(MsmpDestination.facilityOperatingHoursRoute(facilityId)) {
                        launchSingleTop = true
                    }
                },
                onOpenClosures = { facilityId ->
                    navController.navigate(MsmpDestination.facilityClosuresRoute(facilityId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.FacilityOperatingHours.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_FACILITY_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val facilityId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_FACILITY_ID) ?: -1L
            val hoursVm: FacilityOperatingHoursViewModel = viewModel(
                factory = FacilityOperatingHoursViewModel.provideFactory(
                    facilityId = facilityId,
                    repository = appContainer.facilityBookingRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            FacilityOperatingHoursScreen(
                viewModel = hoursVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = MsmpDestination.FacilityClosures.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_FACILITY_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val facilityId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_FACILITY_ID) ?: -1L
            val closuresVm: FacilityClosuresViewModel = viewModel(
                factory = FacilityClosuresViewModel.provideFactory(
                    facilityId = facilityId,
                    repository = appContainer.facilityBookingRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            FacilityClosuresScreen(
                viewModel = closuresVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.BookingHistory.route) {
            val historyVm: BookingHistoryViewModel = viewModel(
                factory = BookingHistoryViewModel.provideFactory(
                    repository = appContainer.facilityBookingRepository
                )
            )
            BookingHistoryScreen(
                viewModel = historyVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenApplicationReview = { bookingId ->
                    navController.navigate(MsmpDestination.bookingApplicationReviewRoute(bookingId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.CandidateDashboard.route) {
            val myAppsVm: MyJobApplicationsViewModel = viewModel(
                factory = MyJobApplicationsViewModel.provideFactory(
                    repository = appContainer.recruitmentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            val vacancyVm: VacancyDirectoryViewModel = viewModel(
                factory = VacancyDirectoryViewModel.provideFactory(
                    repository = appContainer.recruitmentRepository
                )
            )
            val candidatePortalVm: CandidatePortalViewModel = viewModel(
                factory = CandidatePortalViewModel.provideFactory(
                    recruitmentRepository = appContainer.recruitmentRepository,
                    notificationRepository = appContainer.notificationRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            CandidatePortalScreen(
                applicantName = currentUser?.fullName ?: "Candidate",
                myApplicationsViewModel = myAppsVm,
                vacancyDirectoryViewModel = vacancyVm,
                candidatePortalViewModel = candidatePortalVm,
                onBrowseVacancies = {
                    navController.navigate(MsmpDestination.VacancyDirectory.route) {
                        launchSingleTop = true
                    }
                },
                onOpenMyApplications = {
                    navController.navigate(MsmpDestination.MyJobApplications.route) {
                        launchSingleTop = true
                    }
                },
                onOpenCandidateProfile = {
                    navController.navigate(MsmpDestination.CandidateProfile.route) {
                        launchSingleTop = true
                    }
                },
                onOpenVacancyDetail = { vacancyId ->
                    navController.navigate(MsmpDestination.vacancyDetailRoute(vacancyId)) {
                        launchSingleTop = true
                    }
                },
                onOpenApplicationDetail = { applicationId ->
                    navController.navigate(MsmpDestination.jobApplicationDetailRoute(applicationId)) {
                        launchSingleTop = true
                    }
                },
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onSignOut = handleSignOut,
                onOpenNotifications = handleOpenNotifications,
                onOpenNotificationDetail = { notificationId ->
                    navController.navigate(MsmpDestination.notificationDetailRoute(notificationId)) {
                        launchSingleTop = true
                    }
                },
                onOpenDocuments = handleOpenDocuments
            )
        }

        composable(route = MsmpDestination.CandidateProfile.route) {
            val candidateProfileVm: CandidateProfileViewModel = viewModel(
                factory = CandidateProfileViewModel.provideFactory(
                    repository = appContainer.recruitmentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            CandidateProfileScreen(
                viewModel = candidateProfileVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.VacancyDirectory.route) {
            val vacancyVm: VacancyDirectoryViewModel = viewModel(
                factory = VacancyDirectoryViewModel.provideFactory(
                    repository = appContainer.recruitmentRepository
                )
            )
            VacancyDirectoryScreen(
                viewModel = vacancyVm,
                onNavigateBack = { navController.popBackStack() },
                onVacancySelected = { vacancyId ->
                    navController.navigate(MsmpDestination.vacancyDetailRoute(vacancyId)) {
                        launchSingleTop = true
                    }
                },
                onOpenMyApplications = {
                    navController.navigate(MsmpDestination.MyJobApplications.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.VacancyDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_VACANCY_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val vacancyId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_VACANCY_ID) ?: -1L
            val detailVm: VacancyDetailViewModel = viewModel(
                factory = VacancyDetailViewModel.provideFactory(
                    vacancyId = vacancyId,
                    repository = appContainer.recruitmentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            VacancyDetailScreen(
                viewModel = detailVm,
                onNavigateBack = { navController.popBackStack() },
                onApplyForVacancy = { targetVacancyId, draftApplicationId ->
                    navController.navigate(
                        MsmpDestination.applyForJobRoute(
                            vacancyId = targetVacancyId,
                            draftApplicationId = draftApplicationId
                        )
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.ApplyForJob.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_VACANCY_ID) { type = NavType.LongType },
                navArgument(MsmpDestination.ARG_DRAFT_APPLICATION_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val vacancyId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_VACANCY_ID) ?: -1L
            val rawDraftId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_DRAFT_APPLICATION_ID) ?: -1L
            val applyVm: ApplyForJobViewModel = viewModel(
                factory = ApplyForJobViewModel.provideFactory(
                    vacancyId = vacancyId,
                    draftApplicationId = rawDraftId.takeIf { it > 0L },
                    repository = appContainer.recruitmentRepository,
                    attachmentStorageManager = appContainer.attachmentStorageManager,
                    sessionManager = appContainer.sessionManager
                )
            )
            ApplyForJobScreen(
                viewModel = applyVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenApplicationDetail = { applicationId ->
                    navController.navigate(MsmpDestination.jobApplicationDetailRoute(applicationId)) {
                        popUpTo(MsmpDestination.VacancyDirectory.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onOpenMyApplications = {
                    navController.navigate(MsmpDestination.MyJobApplications.route) {
                        popUpTo(MsmpDestination.VacancyDirectory.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.MyJobApplications.route) {
            val myAppsVm: MyJobApplicationsViewModel = viewModel(
                factory = MyJobApplicationsViewModel.provideFactory(
                    repository = appContainer.recruitmentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            MyJobApplicationsScreen(
                viewModel = myAppsVm,
                onNavigateBack = { navController.popBackStack() },
                onBrowseVacancies = {
                    navController.navigate(MsmpDestination.VacancyDirectory.route) {
                        launchSingleTop = true
                    }
                },
                onApplicationSelected = { applicationId ->
                    navController.navigate(MsmpDestination.jobApplicationDetailRoute(applicationId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.JobApplicationDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_APPLICATION_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val applicationId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_APPLICATION_ID) ?: -1L
            val detailVm: JobApplicationDetailViewModel = viewModel(
                factory = JobApplicationDetailViewModel.provideFactory(
                    applicationId = applicationId,
                    repository = appContainer.recruitmentRepository,
                    attachmentStorageManager = appContainer.attachmentStorageManager,
                    sessionManager = appContainer.sessionManager
                )
            )
            JobApplicationDetailScreen(
                viewModel = detailVm,
                onNavigateBack = { navController.popBackStack() },
                onResumeDraft = { vacancyId, draftId ->
                    navController.navigate(
                        MsmpDestination.applyForJobRoute(
                            vacancyId = vacancyId,
                            draftApplicationId = draftId
                        )
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.HrDashboard.route) {
            val hrDashboardVm: HrDashboardViewModel = viewModel(
                factory = HrDashboardViewModel.provideFactory(
                    repository = appContainer.recruitmentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            HrDashboardScreen(
                viewModel = hrDashboardVm,
                onOpenVacancyManagement = {
                    navController.navigate(MsmpDestination.HrVacancyManagement.route) {
                        launchSingleTop = true
                    }
                },
                onOpenApplicantManagement = {
                    navController.navigate(MsmpDestination.HrApplicantManagement.route) {
                        launchSingleTop = true
                    }
                },
                onOpenInterviewSchedule = {
                    navController.navigate(MsmpDestination.HrInterviewSchedule.route) {
                        launchSingleTop = true
                    }
                },
                onOpenApplicationReview = { applicationId ->
                    navController.navigate(MsmpDestination.hrApplicationReviewRoute(applicationId)) {
                        launchSingleTop = true
                    }
                },
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onSignOut = handleSignOut,
                onOpenEmployeeDirectory = {
                    navController.navigate(MsmpDestination.EmployeeDirectory.route) {
                        launchSingleTop = true
                    }
                },
                onOpenDepartmentDirectory = {
                    navController.navigate(MsmpDestination.DepartmentDirectory.route) {
                        launchSingleTop = true
                    }
                },
                onOpenOrganisationHierarchy = {
                    navController.navigate(MsmpDestination.OrganisationHierarchy.route) {
                        launchSingleTop = true
                    }
                },
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments
            )
        }

        composable(route = MsmpDestination.HrVacancyManagement.route) {
            val vacancyMgmtVm: HrVacancyManagementViewModel = viewModel(
                factory = HrVacancyManagementViewModel.provideFactory(
                    repository = appContainer.recruitmentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            HrVacancyManagementScreen(
                viewModel = vacancyMgmtVm,
                onNavigateBack = { navController.popBackStack() },
                onCreateVacancy = {
                    navController.navigate(MsmpDestination.hrVacancyEditorRoute(null)) {
                        launchSingleTop = true
                    }
                },
                onEditVacancy = { vacancyId ->
                    navController.navigate(MsmpDestination.hrVacancyEditorRoute(vacancyId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.HrVacancyEditor.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_VACANCY_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val rawVacancyId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_VACANCY_ID) ?: -1L
            val editorVm: HrVacancyEditorViewModel = viewModel(
                factory = HrVacancyEditorViewModel.provideFactory(
                    vacancyId = rawVacancyId.takeIf { it > 0L },
                    repository = appContainer.recruitmentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            HrVacancyEditorScreen(
                viewModel = editorVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.HrApplicantManagement.route) {
            val applicantMgmtVm: HrApplicantManagementViewModel = viewModel(
                factory = HrApplicantManagementViewModel.provideFactory(
                    repository = appContainer.recruitmentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            HrApplicantManagementScreen(
                viewModel = applicantMgmtVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenApplicationReview = { applicationId ->
                    navController.navigate(MsmpDestination.hrApplicationReviewRoute(applicationId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.HrApplicationReview.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_APPLICATION_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val applicationId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_APPLICATION_ID) ?: -1L
            val reviewVm: HrApplicationReviewViewModel = viewModel(
                factory = HrApplicationReviewViewModel.provideFactory(
                    applicationId = applicationId,
                    repository = appContainer.recruitmentRepository,
                    employeeDepartmentRepository = appContainer.employeeDepartmentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            HrApplicationReviewScreen(
                viewModel = reviewVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenEmployeeProfile = { employeeProfileId ->
                    navController.navigate(MsmpDestination.employeeDetailRoute(employeeProfileId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.HrInterviewSchedule.route) {
            val interviewVm: HrInterviewScheduleViewModel = viewModel(
                factory = HrInterviewScheduleViewModel.provideFactory(
                    repository = appContainer.recruitmentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            HrInterviewScheduleScreen(
                viewModel = interviewVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenApplicationReview = { applicationId ->
                    navController.navigate(MsmpDestination.hrApplicationReviewRoute(applicationId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.DepartmentManagementDashboard.route) {
            val deptManagerVm: DepartmentManagerDashboardViewModel = viewModel(
                factory = DepartmentManagerDashboardViewModel.provideFactory(
                    repository = appContainer.employeeDepartmentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            DepartmentManagerDashboardScreen(
                viewModel = deptManagerVm,
                onOpenDepartments = {
                    navController.navigate(MsmpDestination.DepartmentDirectory.route) {
                        launchSingleTop = true
                    }
                },
                onOpenEmployeeDirectory = {
                    navController.navigate(MsmpDestination.EmployeeDirectory.route) {
                        launchSingleTop = true
                    }
                },
                onOpenOrganisationHierarchy = {
                    navController.navigate(MsmpDestination.OrganisationHierarchy.route) {
                        launchSingleTop = true
                    }
                },
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onSignOut = handleSignOut,
                onOpenComplaintsAppeals = {
                    navController.navigate(MsmpDestination.OfficerComplaintsQueue.route) {
                        launchSingleTop = true
                    }
                },
                onOpenPublicParticipation = {
                    navController.navigate(MsmpDestination.PublicParticipation.route) {
                        launchSingleTop = true
                    }
                },
                onOpenGisMap = handleOpenGisMap,
                onOpenAssetRegister = handleOpenAssetRegister,
                onOpenFleet = handleOpenFleet,
                onOpenInventory = handleOpenInventory,
                onOpenProjects = handleOpenProjects,
                onOpenProcurement = handleOpenProcurement,
                onOpenComplianceRiskPerformance = handleOpenComplianceRiskPerformance,
                onOpenWorkforceScheduling = handleOpenWorkforceScheduling,
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments
            )
        }

        composable(route = MsmpDestination.DepartmentDirectory.route) {
            val deptDirVm: DepartmentDirectoryViewModel = viewModel(
                factory = DepartmentDirectoryViewModel.provideFactory(
                    repository = appContainer.employeeDepartmentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            DepartmentDirectoryScreen(
                viewModel = deptDirVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenHierarchy = {
                    navController.navigate(MsmpDestination.OrganisationHierarchy.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.EmployeeDirectory.route) {
            val empDirVm: EmployeeDirectoryViewModel = viewModel(
                factory = EmployeeDirectoryViewModel.provideFactory(
                    repository = appContainer.employeeDepartmentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            EmployeeDirectoryScreen(
                viewModel = empDirVm,
                onNavigateBack = { navController.popBackStack() },
                onEmployeeSelected = { profileId ->
                    navController.navigate(MsmpDestination.employeeDetailRoute(profileId)) {
                        launchSingleTop = true
                    }
                },
                onOpenDepartments = {
                    navController.navigate(MsmpDestination.DepartmentDirectory.route) {
                        launchSingleTop = true
                    }
                },
                onOpenHierarchy = {
                    navController.navigate(MsmpDestination.OrganisationHierarchy.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.EmployeeDetail.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_EMPLOYEE_PROFILE_ID) {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_EMPLOYEE_PROFILE_ID) ?: -1L
            val empDetailVm: EmployeeDetailViewModel = viewModel(
                factory = EmployeeDetailViewModel.provideFactory(
                    employeeProfileId = profileId,
                    repository = appContainer.employeeDepartmentRepository,
                    maintenanceRepository = appContainer.maintenanceRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            EmployeeDetailScreen(
                viewModel = empDetailVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenEmployeeDetail = { targetProfileId ->
                    navController.navigate(MsmpDestination.employeeDetailRoute(targetProfileId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.OrganisationHierarchy.route) {
            val hierarchyVm: OrganisationHierarchyViewModel = viewModel(
                factory = OrganisationHierarchyViewModel.provideFactory(
                    repository = appContainer.employeeDepartmentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            OrganisationHierarchyScreen(
                viewModel = hierarchyVm,
                onNavigateBack = { navController.popBackStack() },
                onEmployeeSelected = { profileId ->
                    navController.navigate(MsmpDestination.employeeDetailRoute(profileId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // Batch 9: Municipal Finance & Citizen Invoices
        composable(route = MsmpDestination.FinanceDashboard.route) {
            val financeDashVm: FinanceDashboardViewModel = viewModel(
                factory = FinanceDashboardViewModel.provideFactory(
                    financeRepository = appContainer.financeRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            FinanceDashboardScreen(
                viewModel = financeDashVm,
                onOpenInvoices = {
                    navController.navigate(MsmpDestination.FinanceInvoices.route) {
                        launchSingleTop = true
                    }
                },
                onOpenCreateInvoice = { bookingId ->
                    navController.navigate(MsmpDestination.financeCreateInvoiceRoute(bookingId)) {
                        launchSingleTop = true
                    }
                },
                onOpenInvoiceDetail = { invoiceId ->
                    navController.navigate(MsmpDestination.financeInvoiceDetailRoute(invoiceId)) {
                        launchSingleTop = true
                    }
                },
                onOpenPaymentsQueue = {
                    navController.navigate(MsmpDestination.FinancePayments.route) {
                        launchSingleTop = true
                    }
                },
                onOpenPaymentDetail = { paymentId ->
                    navController.navigate(MsmpDestination.financePaymentDetailRoute(paymentId)) {
                        launchSingleTop = true
                    }
                },
                onOpenRefunds = {
                    navController.navigate(MsmpDestination.FinanceRefunds.route) {
                        launchSingleTop = true
                    }
                },
                onOpenReports = {
                    navController.navigate(MsmpDestination.FinanceReports.route) {
                        launchSingleTop = true
                    }
                },
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onSignOut = handleSignOut,
                onOpenProjectFinancials = {
                    navController.navigate(MsmpDestination.ProjectFinancials.route) {
                        launchSingleTop = true
                    }
                },
                onOpenProcurementPayables = handleOpenProcurementPayables,
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments
            )
        }

        composable(route = MsmpDestination.FinanceInvoices.route) {
            val invoicesVm: FinanceInvoicesViewModel = viewModel(
                factory = FinanceInvoicesViewModel.provideFactory(
                    financeRepository = appContainer.financeRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            FinanceInvoicesScreen(
                viewModel = invoicesVm,
                onNavigateBack = { navController.popBackStack() },
                onCreateInvoice = { bookingId ->
                    navController.navigate(MsmpDestination.financeCreateInvoiceRoute(bookingId)) {
                        launchSingleTop = true
                    }
                },
                onInvoiceSelected = { invoiceId ->
                    navController.navigate(MsmpDestination.financeInvoiceDetailRoute(invoiceId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.FinanceCreateInvoice.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_BOOKING_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val rawBookingId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_BOOKING_ID) ?: -1L
            val createVm: FinanceCreateInvoiceViewModel = viewModel(
                factory = FinanceCreateInvoiceViewModel.provideFactory(
                    bookingId = rawBookingId.takeIf { it > 0L },
                    financeRepository = appContainer.financeRepository,
                    bookingRepository = appContainer.facilityBookingRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            FinanceCreateInvoiceScreen(
                viewModel = createVm,
                onNavigateBack = { navController.popBackStack() },
                onInvoiceCreated = { invoiceId ->
                    navController.navigate(MsmpDestination.financeInvoiceDetailRoute(invoiceId)) {
                        popUpTo(MsmpDestination.FinanceDashboard.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.FinanceInvoiceDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_INVOICE_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val invoiceId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_INVOICE_ID) ?: -1L
            val detailVm: FinanceInvoiceDetailViewModel = viewModel(
                factory = FinanceInvoiceDetailViewModel.provideFactory(
                    invoiceId = invoiceId,
                    financeRepository = appContainer.financeRepository,
                    attachmentStorageManager = appContainer.attachmentStorageManager,
                    sessionManager = appContainer.sessionManager
                )
            )
            FinanceInvoiceDetailScreen(
                viewModel = detailVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenPaymentDetail = { paymentId ->
                    navController.navigate(MsmpDestination.financePaymentDetailRoute(paymentId)) {
                        launchSingleTop = true
                    }
                },
                onOpenLinkedBooking = { bookingId ->
                    navController.navigate(MsmpDestination.bookingApplicationReviewRoute(bookingId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.FinancePayments.route) {
            val paymentsVm: FinancePaymentsViewModel = viewModel(
                factory = FinancePaymentsViewModel.provideFactory(
                    financeRepository = appContainer.financeRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            FinancePaymentsScreen(
                viewModel = paymentsVm,
                onNavigateBack = { navController.popBackStack() },
                onPaymentSelected = { paymentId ->
                    navController.navigate(MsmpDestination.financePaymentDetailRoute(paymentId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.FinancePaymentDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_PAYMENT_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val paymentId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_PAYMENT_ID) ?: -1L
            val payDetailVm: FinancePaymentDetailViewModel = viewModel(
                factory = FinancePaymentDetailViewModel.provideFactory(
                    paymentId = paymentId,
                    financeRepository = appContainer.financeRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            FinancePaymentDetailScreen(
                viewModel = payDetailVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenInvoiceDetail = { invoiceId ->
                    navController.navigate(MsmpDestination.financeInvoiceDetailRoute(invoiceId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.FinanceRefunds.route) {
            val refundsVm: FinanceRefundsViewModel = viewModel(
                factory = FinanceRefundsViewModel.provideFactory(
                    financeRepository = appContainer.financeRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            FinanceRefundsScreen(
                viewModel = refundsVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenInvoiceDetail = { invoiceId ->
                    navController.navigate(MsmpDestination.financeInvoiceDetailRoute(invoiceId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.FinanceReports.route) {
            val reportsVm: FinanceReportsViewModel = viewModel(
                factory = FinanceReportsViewModel.provideFactory(
                    financeRepository = appContainer.financeRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            FinanceReportsScreen(
                viewModel = reportsVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenInvoiceDetail = { invoiceId ->
                    navController.navigate(MsmpDestination.financeInvoiceDetailRoute(invoiceId)) {
                        launchSingleTop = true
                    }
                },
                onOpenPaymentDetail = { paymentId ->
                    navController.navigate(MsmpDestination.financePaymentDetailRoute(paymentId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.CitizenInvoices.route) {
            val citizenInvoicesVm: CitizenInvoicesViewModel = viewModel(
                factory = CitizenInvoicesViewModel.provideFactory(
                    financeRepository = appContainer.financeRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            CitizenInvoicesScreen(
                viewModel = citizenInvoicesVm,
                onNavigateBack = { navController.popBackStack() },
                onInvoiceSelected = { invoiceId ->
                    navController.navigate(MsmpDestination.citizenInvoiceDetailRoute(invoiceId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.CitizenInvoiceDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_INVOICE_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val invoiceId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_INVOICE_ID) ?: -1L
            val citizenDetailVm: CitizenInvoiceDetailViewModel = viewModel(
                factory = CitizenInvoiceDetailViewModel.provideFactory(
                    invoiceId = invoiceId,
                    financeRepository = appContainer.financeRepository,
                    attachmentStorageManager = appContainer.attachmentStorageManager,
                    sessionManager = appContainer.sessionManager
                )
            )
            CitizenInvoiceDetailScreen(
                viewModel = citizenDetailVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenLinkedBooking = { bookingId ->
                    navController.navigate(MsmpDestination.bookingDetailsRoute(bookingId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // Batch 10: Notifications & Document Management
        composable(route = MsmpDestination.NotificationCentre.route) {
            val notifCentreVm: NotificationCentreViewModel = viewModel(
                factory = NotificationCentreViewModel.provideFactory(
                    notificationRepository = appContainer.notificationRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            NotificationCentreScreen(
                viewModel = notifCentreVm,
                onNavigateBack = { navController.popBackStack() },
                onNotificationSelected = { notificationId ->
                    navController.navigate(MsmpDestination.notificationDetailRoute(notificationId)) {
                        launchSingleTop = true
                    }
                },
                onOpenPreferences = {
                    navController.navigate(MsmpDestination.NotificationPreferences.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.NotificationDetail.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_NOTIFICATION_ID) { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val notificationId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_NOTIFICATION_ID) ?: -1L
            val notifDetailVm: NotificationDetailViewModel = viewModel(
                factory = NotificationDetailViewModel.provideFactory(
                    notificationId = notificationId,
                    notificationRepository = appContainer.notificationRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            NotificationDetailScreen(
                viewModel = notifDetailVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.NotificationPreferences.route) {
            val prefsVm: NotificationPreferencesViewModel = viewModel(
                factory = NotificationPreferencesViewModel.provideFactory(
                    notificationRepository = appContainer.notificationRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            NotificationPreferencesScreen(
                viewModel = prefsVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.DocumentCentre.route) {
            val docCentreVm: DocumentCentreViewModel = viewModel(
                factory = DocumentCentreViewModel.provideFactory(
                    documentRepository = appContainer.documentRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            DocumentCentreScreen(
                viewModel = docCentreVm,
                onNavigateBack = { navController.popBackStack() },
                onUploadDocument = { categoryCode ->
                    navController.navigate(MsmpDestination.uploadDocumentRoute(categoryCode?.name)) {
                        launchSingleTop = true
                    }
                },
                onDocumentSelected = { documentId ->
                    navController.navigate(MsmpDestination.documentDetailRoute(documentId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.UploadDocument.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_CATEGORY_CODE) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val rawCat = backStackEntry.arguments?.getString(MsmpDestination.ARG_CATEGORY_CODE)
            val initialCategory = rawCat?.takeIf { it.isNotBlank() }?.let { DocumentCategoryCode.fromCode(it) }
            val uploadVm: UploadDocumentViewModel = viewModel(
                factory = UploadDocumentViewModel.provideFactory(
                    initialCategoryCode = initialCategory,
                    documentRepository = appContainer.documentRepository,
                    attachmentStorageManager = appContainer.attachmentStorageManager,
                    sessionManager = appContainer.sessionManager
                )
            )
            UploadDocumentScreen(
                viewModel = uploadVm,
                onNavigateBack = { navController.popBackStack() },
                onDocumentUploaded = { documentId ->
                    navController.navigate(MsmpDestination.documentDetailRoute(documentId)) {
                        popUpTo(MsmpDestination.DocumentCentre.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.DocumentDetail.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_DOCUMENT_ID) { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val documentId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_DOCUMENT_ID) ?: -1L
            val docDetailVm: DocumentDetailViewModel = viewModel(
                factory = DocumentDetailViewModel.provideFactory(
                    documentId = documentId,
                    documentRepository = appContainer.documentRepository,
                    attachmentStorageManager = appContainer.attachmentStorageManager,
                    sessionManager = appContainer.sessionManager
                )
            )
            DocumentDetailScreen(
                viewModel = docDetailVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Batch 11: Complaints, Appeals & Public Participation
        composable(route = MsmpDestination.ComplaintsPortal.route) {
            val portalVm: ComplaintsPortalViewModel = viewModel(
                factory = ComplaintsPortalViewModel.provideFactory(
                    repository = appContainer.complaintsAppealsRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            ComplaintsPortalScreen(
                viewModel = portalVm,
                onNavigateBack = { navController.popBackStack() },
                onSubmitComplaint = {
                    navController.navigate(MsmpDestination.SubmitComplaint.route) {
                        launchSingleTop = true
                    }
                },
                onSubmitAppeal = {
                    navController.navigate(MsmpDestination.submitAppealRoute()) {
                        launchSingleTop = true
                    }
                },
                onOpenComplaintDetail = { complaintId ->
                    navController.navigate(MsmpDestination.complaintDetailRoute(complaintId)) {
                        launchSingleTop = true
                    }
                },
                onOpenAppealDetail = { appealId ->
                    navController.navigate(MsmpDestination.appealDetailRoute(appealId)) {
                        launchSingleTop = true
                    }
                },
                onOpenPublicParticipation = {
                    navController.navigate(MsmpDestination.PublicParticipation.route) {
                        launchSingleTop = true
                    }
                },
                onOpenOfficerComplaintsQueue = {
                    navController.navigate(MsmpDestination.OfficerComplaintsQueue.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.SubmitComplaint.route) {
            val submitVm: SubmitComplaintViewModel = viewModel(
                factory = SubmitComplaintViewModel.provideFactory(
                    repository = appContainer.complaintsAppealsRepository,
                    attachmentStorageManager = appContainer.attachmentStorageManager,
                    sessionManager = appContainer.sessionManager
                )
            )
            SubmitComplaintScreen(
                viewModel = submitVm,
                onNavigateBack = { navController.popBackStack() },
                onComplaintSubmitted = { complaintId ->
                    navController.navigate(MsmpDestination.complaintDetailRoute(complaintId)) {
                        popUpTo(MsmpDestination.ComplaintsPortal.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.ComplaintDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_COMPLAINT_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val complaintId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_COMPLAINT_ID) ?: -1L
            val detailVm: ComplaintDetailViewModel = viewModel(
                factory = ComplaintDetailViewModel.provideFactory(
                    complaintId = complaintId,
                    repository = appContainer.complaintsAppealsRepository,
                    attachmentStorageManager = appContainer.attachmentStorageManager,
                    sessionManager = appContainer.sessionManager
                )
            )
            ComplaintDetailScreen(
                viewModel = detailVm,
                onNavigateBack = { navController.popBackStack() },
                onLodgeAppealForComplaint = { id ->
                    navController.navigate(
                        MsmpDestination.submitAppealRoute(
                            sourceModule = AppealSourceModule.COMPLAINT.code,
                            sourceRecordId = id
                        )
                    ) {
                        launchSingleTop = true
                    }
                },
                onOpenAppealDetail = { appealId ->
                    navController.navigate(MsmpDestination.appealDetailRoute(appealId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.SubmitAppeal.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_SOURCE_MODULE) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument(MsmpDestination.ARG_SOURCE_RECORD_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val rawModule = backStackEntry.arguments?.getString(MsmpDestination.ARG_SOURCE_MODULE)
            val rawId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_SOURCE_RECORD_ID) ?: -1L
            val preselectedModule = rawModule?.takeIf { it.isNotBlank() }?.let { AppealSourceModule.fromCode(it) }
            val preselectedId = rawId.takeIf { it > 0L }
            val submitAppealVm: SubmitAppealViewModel = viewModel(
                factory = SubmitAppealViewModel.provideFactory(
                    sourceModule = preselectedModule,
                    sourceRecordId = preselectedId,
                    repository = appContainer.complaintsAppealsRepository,
                    attachmentStorageManager = appContainer.attachmentStorageManager,
                    sessionManager = appContainer.sessionManager
                )
            )
            SubmitAppealScreen(
                viewModel = submitAppealVm,
                onNavigateBack = { navController.popBackStack() },
                onAppealSubmitted = { appealId ->
                    navController.navigate(MsmpDestination.appealDetailRoute(appealId)) {
                        popUpTo(MsmpDestination.ComplaintsPortal.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.AppealDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_APPEAL_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val appealId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_APPEAL_ID) ?: -1L
            val appealDetailVm: AppealDetailViewModel = viewModel(
                factory = AppealDetailViewModel.provideFactory(
                    appealId = appealId,
                    repository = appContainer.complaintsAppealsRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            AppealDetailScreen(
                viewModel = appealDetailVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.OfficerComplaintsQueue.route) {
            val officerQueueVm: OfficerComplaintsQueueViewModel = viewModel(
                factory = OfficerComplaintsQueueViewModel.provideFactory(
                    repository = appContainer.complaintsAppealsRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            OfficerComplaintsQueueScreen(
                viewModel = officerQueueVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenComplaintReview = { complaintId ->
                    navController.navigate(MsmpDestination.officerComplaintReviewRoute(complaintId)) {
                        launchSingleTop = true
                    }
                },
                onOpenAppealsQueue = {
                    navController.navigate(MsmpDestination.OfficerAppealsQueue.route) {
                        launchSingleTop = true
                    }
                },
                onOpenPublicParticipation = {
                    navController.navigate(MsmpDestination.PublicParticipation.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.OfficerComplaintReview.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_COMPLAINT_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val complaintId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_COMPLAINT_ID) ?: -1L
            val reviewVm: OfficerComplaintReviewViewModel = viewModel(
                factory = OfficerComplaintReviewViewModel.provideFactory(
                    complaintId = complaintId,
                    repository = appContainer.complaintsAppealsRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            OfficerComplaintReviewScreen(
                viewModel = reviewVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.OfficerAppealsQueue.route) {
            val appealsQueueVm: OfficerAppealsQueueViewModel = viewModel(
                factory = OfficerAppealsQueueViewModel.provideFactory(
                    repository = appContainer.complaintsAppealsRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            OfficerAppealsQueueScreen(
                viewModel = appealsQueueVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenAppealReview = { appealId ->
                    navController.navigate(MsmpDestination.officerAppealReviewRoute(appealId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.OfficerAppealReview.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_APPEAL_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val appealId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_APPEAL_ID) ?: -1L
            val appealReviewVm: OfficerAppealReviewViewModel = viewModel(
                factory = OfficerAppealReviewViewModel.provideFactory(
                    appealId = appealId,
                    repository = appContainer.complaintsAppealsRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            OfficerAppealReviewScreen(
                viewModel = appealReviewVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.PublicParticipation.route) {
            val participationVm: PublicParticipationViewModel = viewModel(
                factory = PublicParticipationViewModel.provideFactory(
                    repository = appContainer.complaintsAppealsRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            PublicParticipationScreen(
                viewModel = participationVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenConsultationDetail = { consultationId ->
                    navController.navigate(MsmpDestination.consultationDetailRoute(consultationId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.ConsultationDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_CONSULTATION_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val consultationId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_CONSULTATION_ID) ?: -1L
            val detailVm: ConsultationDetailViewModel = viewModel(
                factory = ConsultationDetailViewModel.provideFactory(
                    consultationId = consultationId,
                    repository = appContainer.complaintsAppealsRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            ConsultationDetailScreen(
                viewModel = detailVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.GisMapExplorer.route) {
            val mapVm: GisMapExplorerViewModel = viewModel(
                factory = GisMapExplorerViewModel.provideFactory(
                    repository = appContainer.gisAssetRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            GisMapExplorerScreen(
                viewModel = mapVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenAssetRegister = handleOpenAssetRegister,
                onOpenGisReports = {
                    navController.navigate(MsmpDestination.GisAssetReports.route) {
                        launchSingleTop = true
                    }
                },
                onOpenAssetDetail = { assetId ->
                    navController.navigate(MsmpDestination.assetDetailRoute(assetId)) {
                        launchSingleTop = true
                    }
                },
                onOpenFacilityDetail = { facilityId ->
                    navController.navigate(MsmpDestination.facilityDetailsRoute(facilityId)) {
                        launchSingleTop = true
                    }
                },
                onOpenMaintenanceRequestDetail = { requestId ->
                    navController.navigate(MsmpDestination.adminRequestDetailRoute(requestId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.AssetRegister.route) {
            val registerVm: AssetRegisterViewModel = viewModel(
                factory = AssetRegisterViewModel.provideFactory(
                    repository = appContainer.gisAssetRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            AssetRegisterScreen(
                viewModel = registerVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenMapExplorer = handleOpenGisMap,
                onOpenGisReports = {
                    navController.navigate(MsmpDestination.GisAssetReports.route) {
                        launchSingleTop = true
                    }
                },
                onOpenCreateAsset = {
                    navController.navigate(MsmpDestination.registerOrEditAssetRoute(null)) {
                        launchSingleTop = true
                    }
                },
                onOpenAssetDetail = { assetId ->
                    navController.navigate(MsmpDestination.assetDetailRoute(assetId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.RegisterOrEditAsset.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_ASSET_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val rawAssetId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_ASSET_ID) ?: -1L
            val editAssetId = rawAssetId.takeIf { it > 0L }
            val editorVm: RegisterOrEditAssetViewModel = viewModel(
                factory = RegisterOrEditAssetViewModel.provideFactory(
                    assetId = editAssetId,
                    repository = appContainer.gisAssetRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            RegisterOrEditAssetScreen(
                viewModel = editorVm,
                onNavigateBack = { navController.popBackStack() },
                onAssetSaved = { savedId ->
                    navController.navigate(MsmpDestination.assetDetailRoute(savedId)) {
                        popUpTo(MsmpDestination.RegisterOrEditAsset.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.AssetDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_ASSET_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val assetId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_ASSET_ID) ?: -1L
            val detailVm: AssetDetailViewModel = viewModel(
                factory = AssetDetailViewModel.provideFactory(
                    assetId = assetId,
                    repository = appContainer.gisAssetRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            AssetDetailScreen(
                viewModel = detailVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenEditAsset = { id ->
                    navController.navigate(MsmpDestination.registerOrEditAssetRoute(id)) {
                        launchSingleTop = true
                    }
                },
                onOpenMaintenanceRequestDetail = { requestId ->
                    navController.navigate(MsmpDestination.adminRequestDetailRoute(requestId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.GisAssetReports.route) {
            val reportsVm: GisAssetReportsViewModel = viewModel(
                factory = GisAssetReportsViewModel.provideFactory(
                    repository = appContainer.gisAssetRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            GisAssetReportsScreen(
                viewModel = reportsVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenAssetDetail = { assetId ->
                    navController.navigate(MsmpDestination.assetDetailRoute(assetId)) {
                        launchSingleTop = true
                    }
                },
                onOpenMaintenanceRequestDetail = { requestId ->
                    navController.navigate(MsmpDestination.adminRequestDetailRoute(requestId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.FleetDashboard.route) {
            val fleetVm: FleetDashboardViewModel = viewModel(
                factory = FleetDashboardViewModel.provideFactory(
                    repository = appContainer.fleetRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            val canGoBack = navController.previousBackStackEntry != null
            FleetDashboardScreen(
                viewModel = fleetVm,
                onOpenVehicleRegister = {
                    navController.navigate(MsmpDestination.FleetVehicles.route) {
                        launchSingleTop = true
                    }
                },
                onOpenRegisterVehicle = {
                    navController.navigate(MsmpDestination.registerOrEditVehicleRoute()) {
                        launchSingleTop = true
                    }
                },
                onOpenVehicleDetail = { vehicleId ->
                    navController.navigate(MsmpDestination.vehicleDetailRoute(vehicleId)) {
                        launchSingleTop = true
                    }
                },
                onOpenAssignmentsAndTrips = {
                    navController.navigate(MsmpDestination.FleetAssignmentsTrips.route) {
                        launchSingleTop = true
                    }
                },
                onOpenFleetReports = {
                    navController.navigate(MsmpDestination.FleetReports.route) {
                        launchSingleTop = true
                    }
                },
                onOpenGisMap = handleOpenGisMap,
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onSignOut = handleSignOut,
                onNavigateBack = if (canGoBack) ({ navController.popBackStack() }) else null,
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments
            )
        }

        composable(route = MsmpDestination.FleetVehicles.route) {
            val vehiclesVm: FleetVehiclesViewModel = viewModel(
                factory = FleetVehiclesViewModel.provideFactory(
                    repository = appContainer.fleetRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            FleetVehiclesScreen(
                viewModel = vehiclesVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenVehicleDetail = { vehicleId ->
                    navController.navigate(MsmpDestination.vehicleDetailRoute(vehicleId)) {
                        launchSingleTop = true
                    }
                },
                onOpenRegisterVehicle = {
                    navController.navigate(MsmpDestination.registerOrEditVehicleRoute()) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.RegisterOrEditVehicle.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_VEHICLE_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val rawVehicleId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_VEHICLE_ID) ?: -1L
            val editVehicleId = rawVehicleId.takeIf { it > 0L }
            val editorVm: RegisterOrEditVehicleViewModel = viewModel(
                factory = RegisterOrEditVehicleViewModel.provideFactory(
                    vehicleId = editVehicleId,
                    repository = appContainer.fleetRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            RegisterOrEditVehicleScreen(
                viewModel = editorVm,
                onNavigateBack = { navController.popBackStack() },
                onVehicleSaved = { savedId ->
                    navController.navigate(MsmpDestination.vehicleDetailRoute(savedId)) {
                        popUpTo(MsmpDestination.RegisterOrEditVehicle.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.VehicleDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_VEHICLE_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_VEHICLE_ID) ?: -1L
            val detailVm: VehicleDetailViewModel = viewModel(
                factory = VehicleDetailViewModel.provideFactory(
                    vehicleId = vehicleId,
                    repository = appContainer.fleetRepository,
                    sessionManager = appContainer.sessionManager,
                    attachmentStorageManager = appContainer.attachmentStorageManager
                )
            )
            VehicleDetailScreen(
                viewModel = detailVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenEditVehicle = { id ->
                    navController.navigate(MsmpDestination.registerOrEditVehicleRoute(id)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.FleetAssignmentsTrips.route) {
            val assignVm: FleetAssignmentsAndTripsViewModel = viewModel(
                factory = FleetAssignmentsAndTripsViewModel.provideFactory(
                    repository = appContainer.fleetRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            FleetAssignmentsAndTripsScreen(
                viewModel = assignVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenVehicleDetail = { vehicleId ->
                    navController.navigate(MsmpDestination.vehicleDetailRoute(vehicleId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.FleetReports.route) {
            val reportsVm: FleetReportsViewModel = viewModel(
                factory = FleetReportsViewModel.provideFactory(
                    repository = appContainer.fleetRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            FleetReportsScreen(
                viewModel = reportsVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenVehicleDetail = { vehicleId ->
                    navController.navigate(MsmpDestination.vehicleDetailRoute(vehicleId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.StoresAndInventoryDashboard.route) {
            val inventoryDashboardVm: InventoryDashboardViewModel = viewModel(
                factory = InventoryDashboardViewModel.provideFactory(
                    repository = appContainer.inventoryRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            val isPrimaryStoresDashboard = currentUser?.primaryRoleCode ==
                UserRoleType.STORES_OFFICER.roleCode
            InventoryDashboardScreen(
                viewModel = inventoryDashboardVm,
                onOpenRegister = {
                    navController.navigate(MsmpDestination.InventoryRegister.route) {
                        launchSingleTop = true
                    }
                },
                onOpenAddItem = {
                    navController.navigate(MsmpDestination.registerOrEditInventoryItemRoute()) {
                        launchSingleTop = true
                    }
                },
                onOpenItemDetail = { itemId ->
                    navController.navigate(MsmpDestination.inventoryItemDetailRoute(itemId)) {
                        launchSingleTop = true
                    }
                },
                onOpenMovements = {
                    navController.navigate(MsmpDestination.InventoryMovements.route) {
                        launchSingleTop = true
                    }
                },
                onOpenStockRequests = {
                    navController.navigate(MsmpDestination.InventoryStockRequests.route) {
                        launchSingleTop = true
                    }
                },
                onOpenProcurementPrep = {
                    navController.navigate(MsmpDestination.InventoryProcurementPrep.route) {
                        launchSingleTop = true
                    }
                },
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onSignOut = if (isPrimaryStoresDashboard) handleSignOut else null,
                onNavigateBack = if (!isPrimaryStoresDashboard) {
                    { navController.popBackStack() }
                } else {
                    null
                },
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments
            )
        }

        composable(route = MsmpDestination.InventoryRegister.route) {
            val registerVm: InventoryRegisterViewModel = viewModel(
                factory = InventoryRegisterViewModel.provideFactory(
                    repository = appContainer.inventoryRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            InventoryRegisterScreen(
                viewModel = registerVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenItemDetail = { itemId ->
                    navController.navigate(MsmpDestination.inventoryItemDetailRoute(itemId)) {
                        launchSingleTop = true
                    }
                },
                onOpenAddItem = {
                    navController.navigate(MsmpDestination.registerOrEditInventoryItemRoute()) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.RegisterOrEditInventoryItem.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_INVENTORY_ITEM_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val rawItemId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_INVENTORY_ITEM_ID) ?: -1L
            val editItemId = rawItemId.takeIf { it > 0L }
            val editorVm: RegisterOrEditInventoryItemViewModel = viewModel(
                factory = RegisterOrEditInventoryItemViewModel.provideFactory(
                    itemId = editItemId,
                    repository = appContainer.inventoryRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            RegisterOrEditInventoryItemScreen(
                viewModel = editorVm,
                onNavigateBack = { navController.popBackStack() },
                onItemSaved = { savedId ->
                    navController.navigate(MsmpDestination.inventoryItemDetailRoute(savedId)) {
                        popUpTo(MsmpDestination.RegisterOrEditInventoryItem.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.InventoryItemDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_INVENTORY_ITEM_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_INVENTORY_ITEM_ID) ?: -1L
            val detailVm: InventoryItemDetailViewModel = viewModel(
                factory = InventoryItemDetailViewModel.provideFactory(
                    itemId = itemId,
                    repository = appContainer.inventoryRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            InventoryItemDetailScreen(
                viewModel = detailVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenEditItem = { id ->
                    navController.navigate(MsmpDestination.registerOrEditInventoryItemRoute(id)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.InventoryMovements.route) {
            val movementsVm: InventoryMovementsViewModel = viewModel(
                factory = InventoryMovementsViewModel.provideFactory(
                    repository = appContainer.inventoryRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            InventoryMovementsScreen(
                viewModel = movementsVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenItemDetail = { itemId ->
                    navController.navigate(MsmpDestination.inventoryItemDetailRoute(itemId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.InventoryStockRequests.route) {
            val requestsVm: InventoryStockRequestsViewModel = viewModel(
                factory = InventoryStockRequestsViewModel.provideFactory(
                    repository = appContainer.inventoryRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            InventoryStockRequestsScreen(
                viewModel = requestsVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenItemDetail = { itemId ->
                    navController.navigate(MsmpDestination.inventoryItemDetailRoute(itemId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.InventoryProcurementPrep.route) {
            val prepVm: InventoryProcurementPrepViewModel = viewModel(
                factory = InventoryProcurementPrepViewModel.provideFactory(
                    repository = appContainer.inventoryRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            InventoryProcurementPrepScreen(
                viewModel = prepVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenItemDetail = { itemId ->
                    navController.navigate(MsmpDestination.inventoryItemDetailRoute(itemId)) {
                        launchSingleTop = true
                    }
                },
                onCreateProcurementRequest = { itemId ->
                    navController.navigate(MsmpDestination.procurementRequestsRoute(itemId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // Batch 15: Municipal Projects & Infrastructure Development
        composable(route = MsmpDestination.ProjectsDashboard.route) {
            val projectsDashboardVm: ProjectsDashboardViewModel = viewModel(
                factory = ProjectsDashboardViewModel.provideFactory(
                    repository = appContainer.projectRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            val isPrimaryProjectsDashboard = currentUser?.primaryRoleCode ==
                UserRoleType.PROJECT_MANAGER.roleCode
            ProjectsDashboardScreen(
                viewModel = projectsDashboardVm,
                onOpenRegister = {
                    navController.navigate(MsmpDestination.ProjectRegister.route) {
                        launchSingleTop = true
                    }
                },
                onOpenCreateProject = {
                    navController.navigate(MsmpDestination.registerOrEditProjectRoute()) {
                        launchSingleTop = true
                    }
                },
                onOpenProjectDetail = { projectId ->
                    navController.navigate(MsmpDestination.projectDetailRoute(projectId)) {
                        launchSingleTop = true
                    }
                },
                onOpenFinancials = {
                    navController.navigate(MsmpDestination.ProjectFinancials.route) {
                        launchSingleTop = true
                    }
                },
                onOpenPublicView = {
                    navController.navigate(MsmpDestination.PublicProjects.route) {
                        launchSingleTop = true
                    }
                },
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onSignOut = if (isPrimaryProjectsDashboard) handleSignOut else null,
                onNavigateBack = if (!isPrimaryProjectsDashboard) {
                    { navController.popBackStack() }
                } else {
                    null
                },
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments
            )
        }

        composable(route = MsmpDestination.ProjectRegister.route) {
            val registerVm: ProjectRegisterViewModel = viewModel(
                factory = ProjectRegisterViewModel.provideFactory(
                    repository = appContainer.projectRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            ProjectRegisterScreen(
                viewModel = registerVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenCreateProject = {
                    navController.navigate(MsmpDestination.registerOrEditProjectRoute()) {
                        launchSingleTop = true
                    }
                },
                onOpenProjectDetail = { projectId ->
                    navController.navigate(MsmpDestination.projectDetailRoute(projectId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.RegisterOrEditProject.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_PROJECT_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val rawProjectId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_PROJECT_ID) ?: -1L
            val editProjectId = rawProjectId.takeIf { it > 0L }
            val editorVm: RegisterOrEditProjectViewModel = viewModel(
                factory = RegisterOrEditProjectViewModel.provideFactory(
                    projectId = editProjectId,
                    repository = appContainer.projectRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            RegisterOrEditProjectScreen(
                viewModel = editorVm,
                onNavigateBack = { navController.popBackStack() },
                onSavedProject = { savedId ->
                    navController.navigate(MsmpDestination.projectDetailRoute(savedId)) {
                        popUpTo(MsmpDestination.RegisterOrEditProject.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.ProjectDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_PROJECT_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_PROJECT_ID) ?: -1L
            val detailVm: ProjectDetailViewModel = viewModel(
                factory = ProjectDetailViewModel.provideFactory(
                    projectId = projectId,
                    repository = appContainer.projectRepository,
                    sessionManager = appContainer.sessionManager,
                    attachmentStorageManager = appContainer.attachmentStorageManager
                )
            )
            ProjectDetailScreen(
                viewModel = detailVm,
                onNavigateBack = { navController.popBackStack() },
                onEditProject = { id ->
                    navController.navigate(MsmpDestination.registerOrEditProjectRoute(id)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = MsmpDestination.ProjectFinancials.route) {
            val financialsVm: ProjectFinancialsViewModel = viewModel(
                factory = ProjectFinancialsViewModel.provideFactory(
                    repository = appContainer.projectRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            ProjectFinancialsScreen(
                viewModel = financialsVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenProjectDetail = { projectId ->
                    navController.navigate(MsmpDestination.projectDetailRoute(projectId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // Batch 16: Procurement & Supplier Management
        composable(route = MsmpDestination.ProcurementDashboard.route) {
            val procurementDashboardVm: ProcurementDashboardViewModel = viewModel(
                factory = ProcurementDashboardViewModel.provideFactory(
                    repository = appContainer.procurementRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            val isPrimaryProcurementDashboard = currentUser?.primaryRoleCode ==
                UserRoleType.PROCUREMENT_OFFICER.roleCode
            ProcurementDashboardScreen(
                viewModel = procurementDashboardVm,
                onOpenSuppliers = {
                    navController.navigate(MsmpDestination.SupplierDirectory.route) {
                        launchSingleTop = true
                    }
                },
                onOpenRequests = {
                    navController.navigate(MsmpDestination.procurementRequestsRoute()) {
                        launchSingleTop = true
                    }
                },
                onOpenRequestDetail = { requestId ->
                    navController.navigate(MsmpDestination.procurementRequestDetailRoute(requestId)) {
                        launchSingleTop = true
                    }
                },
                onOpenPurchaseOrders = {
                    navController.navigate(MsmpDestination.purchaseOrdersRoute()) {
                        launchSingleTop = true
                    }
                },
                onOpenPurchaseOrderDetail = { poId ->
                    navController.navigate(MsmpDestination.purchaseOrderDetailRoute(poId)) {
                        launchSingleTop = true
                    }
                },
                onOpenInventoryReorderAlerts = {
                    navController.navigate(MsmpDestination.InventoryProcurementPrep.route) {
                        launchSingleTop = true
                    }
                },
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onSignOut = if (isPrimaryProcurementDashboard) handleSignOut else null,
                onNavigateBack = if (!isPrimaryProcurementDashboard) {
                    { navController.popBackStack() }
                } else {
                    null
                },
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments
            )
        }

        composable(route = MsmpDestination.SupplierDirectory.route) {
            val supplierDirVm: SupplierDirectoryViewModel = viewModel(
                factory = SupplierDirectoryViewModel.provideFactory(
                    repository = appContainer.procurementRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            SupplierDirectoryScreen(
                viewModel = supplierDirVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenSupplierDetail = { supplierId ->
                    navController.navigate(MsmpDestination.supplierDetailRoute(supplierId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.SupplierDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_SUPPLIER_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val supplierId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_SUPPLIER_ID) ?: -1L
            val supplierDetailVm: SupplierDetailViewModel = viewModel(
                factory = SupplierDetailViewModel.provideFactory(
                    supplierId = supplierId,
                    repository = appContainer.procurementRepository,
                    sessionManager = appContainer.sessionManager,
                    attachmentStorageManager = appContainer.attachmentStorageManager
                )
            )
            SupplierDetailScreen(
                viewModel = supplierDetailVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = MsmpDestination.ProcurementRequests.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_FROM_REORDER_ITEM_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val rawReorderId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_FROM_REORDER_ITEM_ID) ?: -1L
            val fromReorderItemId = rawReorderId.takeIf { it > 0L }
            val requestsVm: ProcurementRequestsViewModel = viewModel(
                factory = ProcurementRequestsViewModel.provideFactory(
                    fromReorderItemId = fromReorderItemId,
                    repository = appContainer.procurementRepository,
                    inventoryRepository = appContainer.inventoryRepository,
                    sessionManager = appContainer.sessionManager,
                    attachmentStorageManager = appContainer.attachmentStorageManager
                )
            )
            ProcurementRequestsScreen(
                viewModel = requestsVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenRequestDetail = { requestId ->
                    navController.navigate(MsmpDestination.procurementRequestDetailRoute(requestId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.ProcurementRequestDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_PROCUREMENT_REQUEST_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val requestId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_PROCUREMENT_REQUEST_ID) ?: -1L
            val reqDetailVm: ProcurementRequestDetailViewModel = viewModel(
                factory = ProcurementRequestDetailViewModel.provideFactory(
                    requestId = requestId,
                    repository = appContainer.procurementRepository,
                    sessionManager = appContainer.sessionManager,
                    attachmentStorageManager = appContainer.attachmentStorageManager
                )
            )
            ProcurementRequestDetailScreen(
                viewModel = reqDetailVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenPurchaseOrder = { poId ->
                    navController.navigate(MsmpDestination.purchaseOrderDetailRoute(poId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.PurchaseOrders.route,
            arguments = listOf(
                navArgument(MsmpDestination.ARG_FINANCE_ONLY) {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->
            val financeOnly = backStackEntry.arguments?.getBoolean(MsmpDestination.ARG_FINANCE_ONLY) ?: false
            val ordersVm: PurchaseOrdersViewModel = viewModel(
                factory = PurchaseOrdersViewModel.provideFactory(
                    initialFinanceOnly = financeOnly,
                    repository = appContainer.procurementRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            PurchaseOrdersScreen(
                viewModel = ordersVm,
                onNavigateBack = { navController.popBackStack() },
                onOpenOrderDetail = { poId ->
                    navController.navigate(MsmpDestination.purchaseOrderDetailRoute(poId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = MsmpDestination.PurchaseOrderDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_PURCHASE_ORDER_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val poId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_PURCHASE_ORDER_ID) ?: -1L
            val poDetailVm: PurchaseOrderDetailViewModel = viewModel(
                factory = PurchaseOrderDetailViewModel.provideFactory(
                    purchaseOrderId = poId,
                    repository = appContainer.procurementRepository,
                    sessionManager = appContainer.sessionManager,
                    attachmentStorageManager = appContainer.attachmentStorageManager
                )
            )
            PurchaseOrderDetailScreen(
                viewModel = poDetailVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Batch 17: Compliance, Risk and Performance Management
        composable(route = MsmpDestination.ComplianceDashboard.route) {
            val complianceDashboardVm: ComplianceDashboardViewModel = viewModel(
                factory = ComplianceDashboardViewModel.provideFactory(
                    repository = appContainer.complianceRiskPerformanceRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            val isPrimaryComplianceDashboard = currentUser?.primaryRoleCode ==
                UserRoleType.COMPLIANCE_OFFICER.roleCode
            ComplianceDashboardScreen(
                viewModel = complianceDashboardVm,
                onOpenComplianceRegister = {
                    navController.navigate(MsmpDestination.ComplianceRegister.route) {
                        launchSingleTop = true
                    }
                },
                onOpenRequirementDetail = { reqId ->
                    navController.navigate(MsmpDestination.complianceRequirementDetailRoute(reqId)) {
                        launchSingleTop = true
                    }
                },
                onOpenRiskRegister = {
                    navController.navigate(MsmpDestination.RiskRegister.route) {
                        launchSingleTop = true
                    }
                },
                onOpenRiskDetail = { riskId ->
                    navController.navigate(MsmpDestination.riskDetailRoute(riskId)) {
                        launchSingleTop = true
                    }
                },
                onOpenCorrectiveActions = {
                    navController.navigate(MsmpDestination.CorrectiveActions.route) {
                        launchSingleTop = true
                    }
                },
                onOpenPerformanceManagement = {
                    navController.navigate(MsmpDestination.PerformanceManagement.route) {
                        launchSingleTop = true
                    }
                },
                onOpenReports = {
                    navController.navigate(MsmpDestination.ComplianceReports.route) {
                        launchSingleTop = true
                    }
                },
                onOpenComplaintsQueue = {
                    navController.navigate(MsmpDestination.OfficerComplaintsQueue.route) {
                        launchSingleTop = true
                    }
                },
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onSignOut = if (isPrimaryComplianceDashboard) handleSignOut else null,
                onNavigateBack = if (!isPrimaryComplianceDashboard) {
                    { navController.popBackStack() }
                } else {
                    null
                },
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments
            )
        }

        composable(route = MsmpDestination.ComplianceRegister.route) {
            val registerVm: ComplianceRegisterViewModel = viewModel(
                factory = ComplianceRegisterViewModel.provideFactory(
                    repository = appContainer.complianceRiskPerformanceRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            ComplianceRegisterScreen(
                viewModel = registerVm,
                onOpenRequirementDetail = { reqId ->
                    navController.navigate(MsmpDestination.complianceRequirementDetailRoute(reqId)) {
                        launchSingleTop = true
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = MsmpDestination.ComplianceRequirementDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_COMPLIANCE_REQUIREMENT_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val reqId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_COMPLIANCE_REQUIREMENT_ID) ?: -1L
            val detailVm: ComplianceRequirementDetailViewModel = viewModel(
                factory = ComplianceRequirementDetailViewModel.provideFactory(
                    requirementId = reqId,
                    repository = appContainer.complianceRiskPerformanceRepository,
                    sessionManager = appContainer.sessionManager,
                    attachmentStorageManager = appContainer.attachmentStorageManager
                )
            )
            ComplianceRequirementDetailScreen(
                viewModel = detailVm,
                onOpenCorrectiveActions = {
                    navController.navigate(MsmpDestination.CorrectiveActions.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.RiskRegister.route) {
            val riskRegVm: RiskRegisterViewModel = viewModel(
                factory = RiskRegisterViewModel.provideFactory(
                    repository = appContainer.complianceRiskPerformanceRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            RiskRegisterScreen(
                viewModel = riskRegVm,
                onOpenRiskDetail = { riskId ->
                    navController.navigate(MsmpDestination.riskDetailRoute(riskId)) {
                        launchSingleTop = true
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = MsmpDestination.RiskDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_RISK_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val riskId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_RISK_ID) ?: -1L
            val riskDetailVm: RiskDetailViewModel = viewModel(
                factory = RiskDetailViewModel.provideFactory(
                    riskId = riskId,
                    repository = appContainer.complianceRiskPerformanceRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            RiskDetailScreen(
                viewModel = riskDetailVm,
                onOpenCorrectiveActions = {
                    navController.navigate(MsmpDestination.CorrectiveActions.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.CorrectiveActions.route) {
            val actionsVm: CorrectiveActionsViewModel = viewModel(
                factory = CorrectiveActionsViewModel.provideFactory(
                    repository = appContainer.complianceRiskPerformanceRepository,
                    sessionManager = appContainer.sessionManager,
                    attachmentStorageManager = appContainer.attachmentStorageManager
                )
            )
            CorrectiveActionsScreen(
                viewModel = actionsVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.PerformanceManagement.route) {
            val perfVm: PerformanceManagementViewModel = viewModel(
                factory = PerformanceManagementViewModel.provideFactory(
                    repository = appContainer.complianceRiskPerformanceRepository,
                    sessionManager = appContainer.sessionManager,
                    attachmentStorageManager = appContainer.attachmentStorageManager
                )
            )
            PerformanceManagementScreen(
                viewModel = perfVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.ComplianceReports.route) {
            val reportsVm: ComplianceReportsViewModel = viewModel(
                factory = ComplianceReportsViewModel.provideFactory(
                    repository = appContainer.complianceRiskPerformanceRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            ComplianceReportsScreen(
                viewModel = reportsVm,
                onOpenRequirementDetail = { reqId ->
                    navController.navigate(MsmpDestination.complianceRequirementDetailRoute(reqId)) {
                        launchSingleTop = true
                    }
                },
                onOpenRiskDetail = { riskId ->
                    navController.navigate(MsmpDestination.riskDetailRoute(riskId)) {
                        launchSingleTop = true
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.WorkforceDashboard.route) {
            val workforceDashVm: WorkforceDashboardViewModel = viewModel(
                factory = WorkforceDashboardViewModel.provideFactory(
                    repository = appContainer.workforceSchedulingRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            WorkforceDashboardScreen(
                viewModel = workforceDashVm,
                onOpenShifts = {
                    navController.navigate(MsmpDestination.ShiftScheduling.route) {
                        launchSingleTop = true
                    }
                },
                onOpenAttendanceAndLeave = {
                    navController.navigate(MsmpDestination.AttendanceAndLeave.route) {
                        launchSingleTop = true
                    }
                },
                onOpenFieldTasks = {
                    navController.navigate(MsmpDestination.FieldTasks.route) {
                        launchSingleTop = true
                    }
                },
                onOpenFieldTaskDetail = { taskId ->
                    navController.navigate(MsmpDestination.fieldTaskDetailRoute(taskId)) {
                        launchSingleTop = true
                    }
                },
                onOpenIntegratedMaintenanceJob = handleOpenIntegratedMaintenanceJob,
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateBack = { navController.popBackStack() },
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments
            )
        }

        composable(route = MsmpDestination.ShiftScheduling.route) {
            val shiftVm: ShiftSchedulingViewModel = viewModel(
                factory = ShiftSchedulingViewModel.provideFactory(
                    repository = appContainer.workforceSchedulingRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            ShiftSchedulingScreen(
                viewModel = shiftVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.AttendanceAndLeave.route) {
            val attendanceVm: AttendanceAndLeaveViewModel = viewModel(
                factory = AttendanceAndLeaveViewModel.provideFactory(
                    repository = appContainer.workforceSchedulingRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            AttendanceAndLeaveScreen(
                viewModel = attendanceVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.FieldTasks.route) {
            val tasksVm: FieldTasksViewModel = viewModel(
                factory = FieldTasksViewModel.provideFactory(
                    repository = appContainer.workforceSchedulingRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            FieldTasksScreen(
                viewModel = tasksVm,
                onOpenFieldTaskDetail = { taskId ->
                    navController.navigate(MsmpDestination.fieldTaskDetailRoute(taskId)) {
                        launchSingleTop = true
                    }
                },
                onOpenIntegratedMaintenanceJob = handleOpenIntegratedMaintenanceJob,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = MsmpDestination.FieldTaskDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_FIELD_TASK_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_FIELD_TASK_ID) ?: -1L
            val taskDetailVm: FieldTaskDetailViewModel = viewModel(
                factory = FieldTaskDetailViewModel.provideFactory(
                    taskId = taskId,
                    repository = appContainer.workforceSchedulingRepository,
                    sessionManager = appContainer.sessionManager,
                    attachmentStorageManager = appContainer.attachmentStorageManager
                )
            )
            FieldTaskDetailScreen(
                viewModel = taskDetailVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.SystemAdministrationDashboard.route) {
            val sysAdminDashVm: SystemAdminDashboardViewModel = viewModel(
                factory = SystemAdminDashboardViewModel.provideFactory(
                    repository = appContainer.systemAdminRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            val isPrimarySysAdmin = currentUser?.primaryRoleCode ==
                UserRoleType.SYSTEM_ADMINISTRATOR.roleCode
            SystemAdminDashboardScreen(
                viewModel = sysAdminDashVm,
                onOpenUserManagement = {
                    navController.navigate(MsmpDestination.SystemAdminUsers.route) {
                        launchSingleTop = true
                    }
                },
                onOpenAuditAndSecurityLogs = {
                    navController.navigate(MsmpDestination.SystemAdminAuditAndSecurity.route) {
                        launchSingleTop = true
                    }
                },
                onOpenSystemConfiguration = {
                    navController.navigate(MsmpDestination.SystemAdminConfiguration.route) {
                        launchSingleTop = true
                    }
                },
                onOpenSecurityReviewAndBackup = {
                    navController.navigate(MsmpDestination.SystemAdminSecurityAndBackup.route) {
                        launchSingleTop = true
                    }
                },
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments,
                onSignOut = if (isPrimarySysAdmin) handleSignOut else null,
                onNavigateBack = if (!isPrimarySysAdmin) {
                    { navController.popBackStack() }
                } else {
                    null
                }
            )
        }

        composable(route = MsmpDestination.SystemAdminUsers.route) {
            val usersVm: UserManagementViewModel = viewModel(
                factory = UserManagementViewModel.provideFactory(
                    repository = appContainer.systemAdminRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            UserManagementScreen(
                viewModel = usersVm,
                onOpenUserDetail = { userId ->
                    navController.navigate(MsmpDestination.systemAdminUserDetailRoute(userId)) {
                        launchSingleTop = true
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = MsmpDestination.SystemAdminUserDetail.route,
            arguments = listOf(navArgument(MsmpDestination.ARG_TARGET_USER_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val targetUserId = backStackEntry.arguments?.getLong(MsmpDestination.ARG_TARGET_USER_ID) ?: -1L
            val detailVm: UserSecurityDetailViewModel = viewModel(
                factory = UserSecurityDetailViewModel.provideFactory(
                    targetUserId = targetUserId,
                    repository = appContainer.systemAdminRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            UserSecurityDetailScreen(
                viewModel = detailVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.SystemAdminAuditAndSecurity.route) {
            val auditVm: AuditAndSecurityLogViewModel = viewModel(
                factory = AuditAndSecurityLogViewModel.provideFactory(
                    repository = appContainer.systemAdminRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            AuditAndSecurityLogScreen(
                viewModel = auditVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.SystemAdminConfiguration.route) {
            val configVm: SystemConfigurationViewModel = viewModel(
                factory = SystemConfigurationViewModel.provideFactory(
                    repository = appContainer.systemAdminRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            SystemConfigurationScreen(
                viewModel = configVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.SystemAdminSecurityAndBackup.route) {
            val reviewBackupVm: SecurityReviewAndBackupViewModel = viewModel(
                factory = SecurityReviewAndBackupViewModel.provideFactory(
                    repository = appContainer.systemAdminRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            SecurityReviewAndBackupScreen(
                viewModel = reviewBackupVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = MsmpDestination.AuditDashboard.route) {
            val auditDashVm: AuditAndSecurityLogViewModel = viewModel(
                factory = AuditAndSecurityLogViewModel.provideFactory(
                    repository = appContainer.systemAdminRepository,
                    sessionManager = appContainer.sessionManager
                )
            )
            AuditDashboardScreen(
                viewModel = auditDashVm,
                onOpenAuditAndSecurityLogs = {
                    navController.navigate(MsmpDestination.SystemAdminAuditAndSecurity.route) {
                        launchSingleTop = true
                    }
                },
                onOpenSecurityReview = {
                    navController.navigate(MsmpDestination.SystemAdminSecurityAndBackup.route) {
                        launchSingleTop = true
                    }
                },
                onOpenComplianceRiskPerformance = handleOpenComplianceRiskPerformance,
                onOpenFinanceReports = {
                    navController.navigate(MsmpDestination.FinanceReports.route) {
                        launchSingleTop = true
                    }
                },
                onOpenProfile = {
                    navController.navigate(MsmpDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onOpenNotifications = handleOpenNotifications,
                onOpenDocuments = handleOpenDocuments,
                onSignOut = handleSignOut
            )
        }
    }
}


