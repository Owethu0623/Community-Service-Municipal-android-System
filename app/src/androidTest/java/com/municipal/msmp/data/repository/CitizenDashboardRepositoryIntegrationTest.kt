package com.municipal.msmp.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.municipal.msmp.core.preferences.AuthPreferences
import com.municipal.msmp.core.security.PasswordHasher
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.domain.model.AuthResult
import com.municipal.msmp.domain.model.CitizenActivityType
import com.municipal.msmp.domain.model.RegistrationResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CitizenDashboardRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authPreferences: AuthPreferences
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var dashboardRepository: CitizenDashboardRepositoryImpl

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, MsmpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        authPreferences = AuthPreferences(context)
        authPreferences.clearActiveSessionToken()
        authRepository = LocalDemoAuthRepository(
            database = database,
            seeder = DatabaseSeeder(database),
            passwordHasher = PasswordHasher(),
            authPreferences = authPreferences
        )
        dashboardRepository = CitizenDashboardRepositoryImpl(
            database = database,
            authPreferences = authPreferences
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun citizenDashboardSnapshot_loadsRegisteredCitizenAndRealRoomActivity() = runBlocking {
        val reg = authRepository.registerCitizen(
            firstName = "Kagiso",
            lastName = "Mokoena",
            email = "kagiso@example.com",
            phoneNumber = "+27 83 555 0144",
            nationalIdNumber = "",
            password = "CitizenStrongPassword1",
            confirmPassword = "CitizenStrongPassword1"
        )
        assertTrue(reg is RegistrationResult.Success)
        val registeredUser = (reg as RegistrationResult.Success).user

        val auth = authRepository.authenticate(
            email = "kagiso@example.com",
            password = "CitizenStrongPassword1",
            rememberMe = true
        )
        assertTrue(auth is AuthResult.Success)

        val snapshot = dashboardRepository.observeDashboardSnapshot(registeredUser.userId).first()
        assertNotNull(snapshot.citizen)
        assertEquals("Kagiso Mokoena", snapshot.citizen?.fullName)
        assertEquals(8, snapshot.shortcuts.size)
        assertEquals(4, snapshot.stats.size)
        assertTrue(snapshot.stats.all { it.count == 0 })
        assertTrue(snapshot.stats.first { it.id == "total_maintenance" }.isModuleAvailable)
        assertTrue(snapshot.stats.first { it.id == "in_progress_requests" }.isModuleAvailable)
        assertTrue(snapshot.stats.first { it.id == "completed_requests" }.isModuleAvailable)
        assertFalse(snapshot.stats.first { it.id == "pending_bookings" }.isModuleAvailable)

        // Verifies Room-backed history records (REGISTERED + SIGNED_IN)
        assertTrue(snapshot.recentActivity.any { it.type == CitizenActivityType.ACCOUNT })
        assertTrue(snapshot.recentActivity.any { it.isRealStoredRecord })

        // Verify notification mark-as-read state update
        val initialUnread = snapshot.unreadNotificationCount
        assertTrue(initialUnread > 0)
        val firstUnreadId = snapshot.notifications.first { !it.isRead }.id
        dashboardRepository.markNotificationAsRead(firstUnreadId)
        val updatedSnapshot = dashboardRepository.observeDashboardSnapshot(registeredUser.userId).first()
        assertEquals(initialUnread - 1, updatedSnapshot.unreadNotificationCount)

        dashboardRepository.markAllNotificationsAsRead()
        val clearedSnapshot = dashboardRepository.observeDashboardSnapshot(registeredUser.userId).first()
        assertEquals(0, clearedSnapshot.unreadNotificationCount)
        assertFalse(clearedSnapshot.notifications.any { !it.isRead })
    }
}
