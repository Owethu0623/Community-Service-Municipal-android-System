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
import com.municipal.msmp.presentation.screens.citizen.CitizenAccountSettingsScreen
import com.municipal.msmp.presentation.screens.citizen.CitizenDashboardScreen
import com.municipal.msmp.presentation.screens.citizen.CitizenDashboardViewModel
import com.municipal.msmp.presentation.screens.citizen.PublicAnnouncementsScreen
import com.municipal.msmp.presentation.screens.forgotpassword.ForgotPasswordScreen
import com.municipal.msmp.presentation.screens.forgotpassword.ForgotPasswordViewModel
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
import com.municipal.msmp.presentation.screens.placeholder.PlaceholderScreen
import com.municipal.msmp.presentation.screens.profile.ProfileScreen
import com.municipal.msmp.presentation.screens.profile.ProfileViewModel
import com.municipal.msmp.presentation.screens.registration.RegistrationScreen
import com.municipal.msmp.presentation.screens.registration.RegistrationViewModel
import com.municipal.msmp.presentation.screens.splash.SplashScreen
import com.municipal.msmp.presentation.screens.splash.SplashViewModel
import com.municipal.msmp.presentation.screens.welcome.WelcomeScreen
import com.municipal.msmp.presentation.screens.welcome.WelcomeViewModel
import kotlinx.coroutines.launch

private data class RoleDashboardConfig(
    val destination: MsmpDestination,
    val title: String,
    val subtitle: String,
    val summary: String,
    val plannedCapabilities: List<String>
)

private data class CitizenModulePlaceholderConfig(
    val destination: MsmpDestination,
    val title: String,
    val subtitle: String,
    val summary: String,
    val plannedCapabilities: List<String>
)

private val CITIZEN_MODULE_PLACEHOLDERS = listOf(
    CitizenModulePlaceholderConfig(
        destination = MsmpDestination.BookFacilityPlaceholder,
        title = "Book a Municipal Facility",
        subtitle = "Module 3 · Municipal Facility Booking & Management",
        summary = "Public reservation workflow for community halls, sports grounds, civic auditoriums, and municipal venues.",
        plannedCapabilities = listOf(
            "Browse venue availability and booking calendars",
            "Submit reservation applications and capacity details",
            "Track approval status and booking confirmations"
        )
    ),
    CitizenModulePlaceholderConfig(
        destination = MsmpDestination.SubmitComplaintPlaceholder,
        title = "Submit a Complaint",
        subtitle = "Module 9 · Citizen Engagement, Complaints & Appeals",
        summary = "Formal channel for submitting municipal service complaints, billing queries, and administrative appeals.",
        plannedCapabilities = listOf(
            "Log structured complaints and appeal references",
            "Attach supporting correspondence",
            "Monitor municipal resolution timelines"
        )
    ),
    CitizenModulePlaceholderConfig(
        destination = MsmpDestination.ApplyMunicipalJobPlaceholder,
        title = "Apply for a Municipal Job",
        subtitle = "Module 4 · Human Resources & Recruitment Management",
        summary = "Public vacancy directory allowing citizens to view municipal openings and transition into candidate applications.",
        plannedCapabilities = listOf(
            "Browse open municipal job postings",
            "Submit applicant qualifications and Candidate registration",
            "Track recruitment interview and shortlist updates"
        )
    ),
    CitizenModulePlaceholderConfig(
        destination = MsmpDestination.MunicipalProjectsPlaceholder,
        title = "View Municipal Projects",
        subtitle = "Module 12 · Municipal Projects & Infrastructure Development",
        summary = "Public transparency tracker for ward infrastructure upgrades, capital works budgets, and project completion milestones.",
        plannedCapabilities = listOf(
            "Inspect ward infrastructure initiatives",
            "View project timelines and delivery phases",
            "Connect to Module 10 GIS infrastructure maps"
        )
    ),
    CitizenModulePlaceholderConfig(
        destination = MsmpDestination.CitizenDocumentsPlaceholder,
        title = "My Documents",
        subtitle = "Module 6 · Notifications, Communication & Document Management",
        summary = "Citizen document repository for municipal receipts, facility permits, service confirmations, and verified notices.",
        plannedCapabilities = listOf(
            "Download receipts and municipal permits",
            "Access official PDF confirmations",
            "Archive verified service correspondence"
        )
    )
)

private val OTHER_ROLE_DASHBOARDS = listOf(
    RoleDashboardConfig(
        destination = MsmpDestination.CandidateDashboard,
        title = "Candidate Dashboard",
        subtitle = "Municipal Recruitment & Applicant Portal",
        summary = "Dedicated applicant workspace for viewing municipal vacancies, submitting applications, and tracking recruitment milestones.",
        plannedCapabilities = listOf(
            "Module 4: Human Resources & Recruitment Management",
            "Module 6: Notifications, Communication & Document Management"
        )
    ),
    RoleDashboardConfig(
        destination = MsmpDestination.HrDashboard,
        title = "HR Dashboard",
        subtitle = "Human Resources & Recruitment Management",
        summary = "HR workspace for publishing municipal vacancies, reviewing candidate applications, and managing employee onboarding.",
        plannedCapabilities = listOf(
            "Module 4: Human Resources & Recruitment Management",
            "Module 5: Municipal Administration & Employee Management"
        )
    ),
    RoleDashboardConfig(
        destination = MsmpDestination.FinanceDashboard,
        title = "Finance Dashboard",
        subtitle = "Municipal Financial Management & Revenue",
        summary = "Finance workspace for municipal billing cycles, revenue collections, budget tracking, and payment reconciliation.",
        plannedCapabilities = listOf(
            "Module 7: Municipal Financial Management & Revenue",
            "Module 13: Financial Verification & Procurement Payables"
        )
    ),
    RoleDashboardConfig(
        destination = MsmpDestination.FacilityBookingDashboard,
        title = "Facility Booking Dashboard",
        subtitle = "Municipal Venues & Public Facility Operations",
        summary = "Booking officer workspace for approving hall/venue reservations, scheduling municipal facilities, and managing usage calendars.",
        plannedCapabilities = listOf(
            "Module 3: Municipal Facility Booking & Management",
            "Module 6: Booking Confirmations & Document Management"
        )
    ),
    RoleDashboardConfig(
        destination = MsmpDestination.ProcurementDashboard,
        title = "Procurement Dashboard",
        subtitle = "Supply Chain, Tenders & Supplier Management",
        summary = "Procurement officer workspace for managing supplier onboarding, tender evaluations, purchase orders, and contract compliance.",
        plannedCapabilities = listOf(
            "Module 13: Municipal Procurement & Supplier Management",
            "Module 14: Procurement Compliance & Risk Checks"
        )
    ),
    RoleDashboardConfig(
        destination = MsmpDestination.ProjectsDashboard,
        title = "Projects Dashboard",
        subtitle = "Capital Projects & Infrastructure Development",
        summary = "Project manager workspace for monitoring municipal infrastructure timelines, milestones, and capital expenditure progress.",
        plannedCapabilities = listOf(
            "Module 12: Municipal Projects & Infrastructure Development",
            "Module 10: GIS Infrastructure Project Mapping"
        )
    ),
    RoleDashboardConfig(
        destination = MsmpDestination.ComplianceDashboard,
        title = "Compliance Dashboard",
        subtitle = "Regulatory Compliance, Risk & Performance",
        summary = "Compliance officer workspace for tracking municipal statutory obligations, risk registers, and departmental performance metrics.",
        plannedCapabilities = listOf(
            "Module 14: Municipal Compliance, Risk & Performance Management"
        )
    ),
    RoleDashboardConfig(
        destination = MsmpDestination.AuditDashboard,
        title = "Audit Dashboard",
        subtitle = "Independent Municipal Audit & Assurance",
        summary = "Auditor workspace for reviewing immutable audit trails, control testing evidence, and assurance findings across modules.",
        plannedCapabilities = listOf(
            "Module 8: Audit Log Inspection & Security Verification",
            "Module 14: Assurance & Risk Findings"
        )
    ),
    RoleDashboardConfig(
        destination = MsmpDestination.DepartmentManagementDashboard,
        title = "Department Management Dashboard",
        subtitle = "Departmental Leadership & Service Targets",
        summary = "Department manager workspace for overseeing service delivery SLAs, staffing capacity, and cross-unit municipal execution.",
        plannedCapabilities = listOf(
            "Module 5: Departmental Staffing & Operations",
            "Module 14: Departmental Performance Scorecards"
        )
    ),
    RoleDashboardConfig(
        destination = MsmpDestination.FleetDashboard,
        title = "Fleet Dashboard",
        subtitle = "Municipal Fleet, Equipment & Resource Control",
        summary = "Fleet officer workspace for municipal vehicle assignments, preventative maintenance schedules, and fuel/equipment tracking.",
        plannedCapabilities = listOf(
            "Module 11: Municipal Fleet, Equipment & Resource Management"
        )
    ),
    RoleDashboardConfig(
        destination = MsmpDestination.StoresAndInventoryDashboard,
        title = "Stores and Inventory Dashboard",
        subtitle = "Warehouse Stock & Material Issuance",
        summary = "Stores officer workspace for municipal spare parts, stock levels, reorder thresholds, and field material issuance.",
        plannedCapabilities = listOf(
            "Module 11: Equipment & Stores Inventory Control",
            "Module 13: Supply Replenishment Requisitions"
        )
    ),
    RoleDashboardConfig(
        destination = MsmpDestination.SystemAdministrationDashboard,
        title = "System Administration Dashboard",
        subtitle = "Technical Identity, Security & Platform Configuration",
        summary = "Technical system administration console scoped to identity configuration, security policies, and system health—separate from financial or operational business approvals.",
        plannedCapabilities = listOf(
            "Module 1: Technical Identity & Role Provisioning",
            "Module 8: System Administration, Security & Audit Configuration"
        )
    )
)

@Composable
fun MsmpNavHost(
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val currentUser by appContainer.sessionManager.currentUser.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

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
                onNavigateBack = { navController.popBackStack() }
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

        CITIZEN_MODULE_PLACEHOLDERS.forEach { placeholder ->
            composable(route = placeholder.destination.route) {
                PlaceholderScreen(
                    title = placeholder.title,
                    subtitle = placeholder.subtitle,
                    moduleSummary = placeholder.summary,
                    plannedItems = placeholder.plannedCapabilities,
                    onNavigateBack = { navController.popBackStack() },
                    authenticatedUser = currentUser,
                    primaryActionLabel = "Return to Citizen Dashboard",
                    onPrimaryAction = { navController.popBackStack() }
                )
            }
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
                onSignOut = handleSignOut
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
                onSignOut = handleSignOut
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
                    sessionManager = appContainer.sessionManager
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
                onSignOut = handleSignOut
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

        OTHER_ROLE_DASHBOARDS.forEach { config ->
            composable(route = config.destination.route) {
                PlaceholderScreen(
                    title = config.title,
                    subtitle = config.subtitle,
                    moduleSummary = config.summary,
                    plannedItems = config.plannedCapabilities,
                    authenticatedUser = currentUser,
                    onOpenProfile = {
                        navController.navigate(MsmpDestination.Profile.route) {
                            launchSingleTop = true
                        }
                    },
                    primaryActionLabel = "Sign Out",
                    onPrimaryAction = handleSignOut
                )
            }
        }
    }
}

