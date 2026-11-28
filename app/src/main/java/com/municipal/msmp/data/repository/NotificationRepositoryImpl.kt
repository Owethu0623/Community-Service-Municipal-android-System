package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.NotificationEntity
import com.municipal.msmp.data.local.entity.NotificationPreferenceEntity
import com.municipal.msmp.data.local.entity.NotificationReadStateEntity
import com.municipal.msmp.data.local.relation.NotificationWithReadState
import com.municipal.msmp.domain.model.NotificationActionResult
import com.municipal.msmp.domain.model.NotificationCategory
import com.municipal.msmp.domain.model.NotificationPreferenceItem
import com.municipal.msmp.domain.model.NotificationPriority
import com.municipal.msmp.domain.model.PublishNotificationInput
import com.municipal.msmp.domain.model.UserNotificationDetail
import com.municipal.msmp.domain.repository.NotificationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed implementation of [NotificationRepository].
 *
 * Enforces strict user ownership in business logic so each notification, read state,
 * and preference belongs exclusively to its owning [recipientUserId].
 * Local notifications are persisted on one device only (no cross-device push sync).
 */
class NotificationRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder
) : NotificationRepository {

    private val notificationDao = database.notificationCentreDao()

    override fun observeNotificationsForUser(userId: Long): Flow<List<UserNotificationDetail>> = flow {
        ensureUserNotificationBaseline(userId)
        emitAll(
            notificationDao.observeNotificationsForUser(userId).map { list ->
                list.map { it.toDomain() }
                    .filterNot { it.isArchived }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeUnreadCount(userId: Long): Flow<Int> = flow {
        ensureUserNotificationBaseline(userId)
        emitAll(notificationDao.observeUnreadCount(userId))
    }.flowOn(Dispatchers.IO)

    override fun observeNotificationDetail(
        notificationId: Long,
        actingUserId: Long
    ): Flow<UserNotificationDetail?> =
        notificationDao.observeNotificationByIdForUser(notificationId, actingUserId)
            .map { it?.toDomain() }
            .flowOn(Dispatchers.IO)

    override fun observePreferencesForUser(userId: Long): Flow<List<NotificationPreferenceItem>> = flow {
        ensureUserNotificationBaseline(userId)
        emitAll(
            notificationDao.observePreferencesForUser(userId).map { rows ->
                val byCode = rows.associateBy { it.categoryCode }
                NotificationCategory.entries.map { cat ->
                    val row = byCode[cat.code]
                    NotificationPreferenceItem(
                        category = cat,
                        inAppEnabled = row?.inAppEnabled ?: true,
                        digestSummaryEnabled = row?.digestSummaryEnabled ?: false,
                        urgentOnly = row?.urgentOnly ?: false,
                        updatedAtEpochMillis = row?.updatedAtEpochMillis ?: 0L
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun ensureUserNotificationBaseline(userId: Long) {
        withContext(Dispatchers.IO) {
            if (userId <= 0L) return@withContext
            seeder.seedFoundationIfNeeded()
            val user = database.userDao().getUserById(userId) ?: return@withContext
            val now = System.currentTimeMillis()

            database.withTransaction {
                val defaultPrefs = NotificationCategory.entries.map { category ->
                    NotificationPreferenceEntity(
                        userId = user.userId,
                        categoryCode = category.code,
                        inAppEnabled = true,
                        digestSummaryEnabled = false,
                        urgentOnly = false,
                        updatedAtEpochMillis = now
                    )
                }
                notificationDao.insertPreferencesIgnore(defaultPrefs)

                if (notificationDao.countNotificationsForUser(user.userId) == 0) {
                    seedStarterDemoNotificationsForUser(user.userId, now)
                }
            }
        }
    }

    override suspend fun getNotificationDetail(
        notificationId: Long,
        actingUserId: Long
    ): UserNotificationDetail? = withContext(Dispatchers.IO) {
        notificationDao.getNotificationWithReadStateForUser(notificationId, actingUserId)?.toDomain()
    }

    override suspend fun publishNotification(
        input: PublishNotificationInput
    ): NotificationActionResult = withContext(Dispatchers.IO) {
        val trimmedTitle = input.title.trim()
        val trimmedMessage = input.message.trim()
        if (input.recipientUserId <= 0L) {
            return@withContext NotificationActionResult.ValidationError("A valid recipient user is required.")
        }
        if (trimmedTitle.isBlank()) {
            return@withContext NotificationActionResult.ValidationError("Notification title is required.")
        }
        if (trimmedMessage.isBlank()) {
            return@withContext NotificationActionResult.ValidationError("Notification message is required.")
        }

        val recipient = database.userDao().getUserById(input.recipientUserId)
            ?: return@withContext NotificationActionResult.NotFound("Recipient user account was not found.")

        if (!input.bypassUserPreference) {
            val pref = notificationDao.getPreference(recipient.userId, input.category.code)
            if (pref != null) {
                if (!pref.inAppEnabled) {
                    return@withContext NotificationActionResult.Success(
                        message = "Notification skipped because ${input.category.displayName} alerts are disabled in user preferences."
                    )
                }
                if (pref.urgentOnly && input.priority != NotificationPriority.URGENT) {
                    return@withContext NotificationActionResult.Success(
                        message = "Non-urgent notification skipped because user prefers urgent-only alerts for ${input.category.displayName}."
                    )
                }
            }
        }

        val now = System.currentTimeMillis()
        val createdId = database.withTransaction {
            val notificationId = notificationDao.insertNotification(
                NotificationEntity(
                    recipientUserId = recipient.userId,
                    categoryCode = input.category.code,
                    title = trimmedTitle,
                    message = trimmedMessage,
                    priority = input.priority.code,
                    relatedEntityType = input.relatedEntityType,
                    relatedEntityId = input.relatedEntityId,
                    actionLabel = input.actionLabel,
                    isDemonstrationData = input.isDemonstrationData,
                    createdAtEpochMillis = now
                )
            )
            notificationDao.upsertReadState(
                NotificationReadStateEntity(
                    notificationId = notificationId,
                    userId = recipient.userId,
                    isRead = false,
                    readAtEpochMillis = null,
                    isArchived = false,
                    updatedAtEpochMillis = now
                )
            )
            notificationId
        }

        NotificationActionResult.Success(
            message = "Local notification delivered to user inbox.",
            notificationId = createdId
        )
    }

    override suspend fun markNotificationAsRead(
        notificationId: Long,
        actingUserId: Long
    ): NotificationActionResult = withContext(Dispatchers.IO) {
        val target = notificationDao.getNotificationById(notificationId)
            ?: return@withContext NotificationActionResult.NotFound("Notification record was not found.")
        if (target.recipientUserId != actingUserId) {
            return@withContext NotificationActionResult.AccessDenied(
                "Access denied: you may only update read state for your own notifications."
            )
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            val existingState = notificationDao.getReadState(notificationId, actingUserId)
            if (existingState == null) {
                notificationDao.upsertReadState(
                    NotificationReadStateEntity(
                        notificationId = notificationId,
                        userId = actingUserId,
                        isRead = true,
                        readAtEpochMillis = now,
                        isArchived = false,
                        updatedAtEpochMillis = now
                    )
                )
            } else if (!existingState.isRead) {
                notificationDao.markReadStateAsRead(notificationId, actingUserId, now)
            }
        }
        NotificationActionResult.Success("Notification marked as read.", notificationId = notificationId)
    }

    override suspend fun markAllNotificationsAsRead(
        actingUserId: Long
    ): NotificationActionResult = withContext(Dispatchers.IO) {
        if (actingUserId <= 0L) {
            return@withContext NotificationActionResult.AccessDenied("An authenticated user is required.")
        }
        val now = System.currentTimeMillis()
        database.withTransaction {
            val ownedIds = notificationDao.getNotificationIdsForUser(actingUserId)
            ownedIds.forEach { notifId ->
                val state = notificationDao.getReadState(notifId, actingUserId)
                if (state == null) {
                    notificationDao.upsertReadState(
                        NotificationReadStateEntity(
                            notificationId = notifId,
                            userId = actingUserId,
                            isRead = true,
                            readAtEpochMillis = now,
                            isArchived = false,
                            updatedAtEpochMillis = now
                        )
                    )
                }
            }
            notificationDao.markAllReadStatesAsRead(actingUserId, now)
        }
        NotificationActionResult.Success("All notifications marked as read.")
    }

    override suspend fun updatePreference(
        actingUserId: Long,
        category: NotificationCategory,
        inAppEnabled: Boolean,
        digestSummaryEnabled: Boolean,
        urgentOnly: Boolean
    ): NotificationActionResult = withContext(Dispatchers.IO) {
        if (actingUserId <= 0L || database.userDao().getUserById(actingUserId) == null) {
            return@withContext NotificationActionResult.AccessDenied("Valid authenticated user is required.")
        }
        val now = System.currentTimeMillis()
        val existing = notificationDao.getPreference(actingUserId, category.code)
        notificationDao.upsertPreference(
            NotificationPreferenceEntity(
                preferenceId = existing?.preferenceId ?: 0L,
                userId = actingUserId,
                categoryCode = category.code,
                inAppEnabled = inAppEnabled,
                digestSummaryEnabled = digestSummaryEnabled,
                urgentOnly = urgentOnly,
                updatedAtEpochMillis = now
            )
        )
        NotificationActionResult.Success("Updated preferences for ${category.displayName}.")
    }

    private suspend fun seedStarterDemoNotificationsForUser(userId: Long, now: Long) {
        val starterItems = listOf(
            StarterNotificationSeed(
                category = NotificationCategory.MAINTENANCE,
                title = "Ward 4 Water Maintenance Advisory",
                message = "Scheduled water pressure reduction starts at 08:00. Emergency tankers are stationed at Civic Square (Local Demonstration Notice).",
                priority = NotificationPriority.URGENT,
                isRead = false,
                offsetMillis = 60_000L
            ),
            StarterNotificationSeed(
                category = NotificationCategory.COMPLIANCE,
                title = "MSMP Local Notification Centre Active",
                message = "Your user-specific local Notification Centre is active. Notifications stay on this device and do not sync across phones.",
                priority = NotificationPriority.NORMAL,
                isRead = false,
                offsetMillis = 120_000L
            ),
            StarterNotificationSeed(
                category = NotificationCategory.PROJECTS,
                title = "Q1 Ward Infrastructure Rollout Schedule",
                message = "Stormwater culvert clearing and road resurfacing milestones have been published for demonstration review.",
                priority = NotificationPriority.NORMAL,
                isRead = true,
                offsetMillis = 86_400_000L
            )
        )

        starterItems.forEach { item ->
            val createdAt = now - item.offsetMillis
            val id = notificationDao.insertNotification(
                NotificationEntity(
                    recipientUserId = userId,
                    categoryCode = item.category.code,
                    title = item.title,
                    message = item.message,
                    priority = item.priority.code,
                    relatedEntityType = "DEMO_NOTICE",
                    relatedEntityId = null,
                    actionLabel = null,
                    isDemonstrationData = true,
                    createdAtEpochMillis = createdAt
                )
            )
            notificationDao.upsertReadState(
                NotificationReadStateEntity(
                    notificationId = id,
                    userId = userId,
                    isRead = item.isRead,
                    readAtEpochMillis = if (item.isRead) createdAt else null,
                    isArchived = false,
                    updatedAtEpochMillis = createdAt
                )
            )
        }
    }

    private data class StarterNotificationSeed(
        val category: NotificationCategory,
        val title: String,
        val message: String,
        val priority: NotificationPriority,
        val isRead: Boolean,
        val offsetMillis: Long
    )

    private fun NotificationWithReadState.toDomain(): UserNotificationDetail {
        return UserNotificationDetail(
            notificationId = notification.notificationId,
            recipientUserId = notification.recipientUserId,
            category = NotificationCategory.fromCode(notification.categoryCode),
            title = notification.title,
            message = notification.message,
            priority = NotificationPriority.fromCode(notification.priority),
            isRead = readState?.isRead ?: false,
            readAtEpochMillis = readState?.readAtEpochMillis,
            isArchived = readState?.isArchived ?: false,
            relatedEntityType = notification.relatedEntityType,
            relatedEntityId = notification.relatedEntityId,
            actionLabel = notification.actionLabel,
            isDemonstrationData = notification.isDemonstrationData,
            createdAtEpochMillis = notification.createdAtEpochMillis
        )
    }
}
