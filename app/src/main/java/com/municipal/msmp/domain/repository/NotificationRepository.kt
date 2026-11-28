package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.NotificationActionResult
import com.municipal.msmp.domain.model.NotificationCategory
import com.municipal.msmp.domain.model.NotificationPreferenceItem
import com.municipal.msmp.domain.model.PublishNotificationInput
import com.municipal.msmp.domain.model.UserNotificationDetail
import kotlinx.coroutines.flow.Flow

/**
 * User-scoped local Notification Centre contract (Batch 10).
 *
 * Room stores notifications locally on one device; there is no cross-device push
 * notification synchronization in this local prototype.
 */
interface NotificationRepository {

    fun observeNotificationsForUser(userId: Long): Flow<List<UserNotificationDetail>>

    fun observeUnreadCount(userId: Long): Flow<Int>

    fun observeNotificationDetail(
        notificationId: Long,
        actingUserId: Long
    ): Flow<UserNotificationDetail?>

    fun observePreferencesForUser(userId: Long): Flow<List<NotificationPreferenceItem>>

    suspend fun ensureUserNotificationBaseline(userId: Long)

    suspend fun getNotificationDetail(
        notificationId: Long,
        actingUserId: Long
    ): UserNotificationDetail?

    suspend fun publishNotification(input: PublishNotificationInput): NotificationActionResult

    suspend fun markNotificationAsRead(
        notificationId: Long,
        actingUserId: Long
    ): NotificationActionResult

    suspend fun markAllNotificationsAsRead(actingUserId: Long): NotificationActionResult

    suspend fun updatePreference(
        actingUserId: Long,
        category: NotificationCategory,
        inAppEnabled: Boolean,
        digestSummaryEnabled: Boolean,
        urgentOnly: Boolean
    ): NotificationActionResult
}
