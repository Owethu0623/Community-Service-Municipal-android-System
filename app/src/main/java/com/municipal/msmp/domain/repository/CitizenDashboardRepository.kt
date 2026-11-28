package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.CitizenDashboardSnapshot
import com.municipal.msmp.domain.model.CitizenNotificationItem
import com.municipal.msmp.domain.model.CitizenServiceShortcut
import com.municipal.msmp.domain.model.PublicAnnouncement
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract for the Citizen Dashboard, Services directory, Activity feed,
 * Announcements, and Notification previews.
 *
 * Room DAOs supply real account and security activity records; upcoming modules
 * (Maintenance, Facility Bookings, Complaints, Notifications/Documents) connect cleanly
 * behind this interface in subsequent batches.
 */
interface CitizenDashboardRepository {
    fun observeDashboardSnapshot(userId: Long): Flow<CitizenDashboardSnapshot>
    fun observeAnnouncements(): Flow<List<PublicAnnouncement>>
    fun observeNotifications(): Flow<List<CitizenNotificationItem>>
    fun getServiceShortcuts(): List<CitizenServiceShortcut>
    suspend fun markNotificationAsRead(notificationId: String)
    suspend fun markAllNotificationsAsRead()
    fun isRememberSignInEnabled(): Boolean
    suspend fun updateRememberSignInPreference(
        enabled: Boolean,
        email: String,
        sessionToken: String?
    )
}
