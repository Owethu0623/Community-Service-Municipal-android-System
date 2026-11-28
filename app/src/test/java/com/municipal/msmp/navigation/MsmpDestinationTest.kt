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
}

