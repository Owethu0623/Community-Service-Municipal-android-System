package com.municipal.msmp.data.repository

import com.municipal.msmp.core.preferences.AuthPreferences
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.LoginAttemptEntity
import com.municipal.msmp.data.local.entity.NotificationEntity
import com.municipal.msmp.data.local.entity.NotificationPreferenceEntity
import com.municipal.msmp.data.local.entity.NotificationReadStateEntity
import com.municipal.msmp.data.local.entity.UserAccountHistoryEntity
import com.municipal.msmp.data.local.relation.AppealWithDetails
import com.municipal.msmp.data.local.relation.ComplaintWithDetails
import com.municipal.msmp.data.local.relation.FacilityBookingWithDetails
import com.municipal.msmp.data.local.relation.JobApplicationWithDetails
import com.municipal.msmp.data.local.relation.MaintenanceRequestWithDetails
import com.municipal.msmp.data.local.relation.NotificationWithReadState
import com.municipal.msmp.data.local.relation.UserWithRoles
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AnnouncementCategory
import com.municipal.msmp.domain.model.AppealStatus
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.BookingApplicationStatus
import com.municipal.msmp.domain.model.CitizenActivityItem
import com.municipal.msmp.domain.model.CitizenActivityType
import com.municipal.msmp.domain.model.CitizenDashboardSnapshot
import com.municipal.msmp.domain.model.CitizenNotificationItem
import com.municipal.msmp.domain.model.CitizenServiceShortcut
import com.municipal.msmp.domain.model.CitizenServiceShortcutId
import com.municipal.msmp.domain.model.CitizenStatMetric
import com.municipal.msmp.domain.model.ComplaintStatus
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.domain.model.MaintenanceRequestFilter
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.NotificationCategory
import com.municipal.msmp.domain.model.NotificationPriority
import com.municipal.msmp.domain.model.PublicAnnouncement
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.model.formatTimeMinutes
import com.municipal.msmp.domain.repository.CitizenDashboardRepository
import java.text.DateFormat
import java.util.Date
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed implementation of [CitizenDashboardRepository].
 *
 * - Queries real Room tables (`users`, `citizen_profiles`, `user_account_history`, `login_attempts`)
 *   and Module 2 tables (`maintenance_requests`, `maintenance_categories`, `request_locations`)
 *   for live citizen statistics, activity, and account/security records.
 * - Reports honest empty states (count = 0, `isModuleAvailable = false`) for facility bookings
 *   until Module 3 is implemented.
 * - Provides clearly labelled local demonstration announcements and notification previews structured
 *   to swap cleanly to Module 6 Room tables in a later batch.
 */
class CitizenDashboardRepositoryImpl(
    private val database: MsmpDatabase,
    private val authPreferences: AuthPreferences
) : CitizenDashboardRepository {

    private val demoAnnouncementsState = MutableStateFlow(buildDemonstrationAnnouncements())
    private val lastObservedUserId = AtomicLong(0L)

    override fun observeDashboardSnapshot(userId: Long): Flow<CitizenDashboardSnapshot> = flow {
        lastObservedUserId.set(userId)
        ensureBaselineCitizenNotifications(userId)

        val profileFlow = flow {
            emit(database.userDao().getUserWithRolesById(userId)?.toAuthenticatedUser())
        }

        val primaryDataFlow = combine(
            profileFlow,
            database.userAccountHistoryDao().observeHistoryForUser(userId, limit = 15),
            database.loginAttemptDao().observeRecentAttemptsForUser(userId, limit = 8),
            database.maintenanceRequestDao().observeRequestsForCitizenWithDetails(userId),
            database.facilityBookingDao().observeBookingsForCitizen(userId)
        ) { citizen, historyRows, loginAttempts, maintenanceRequests, facilityBookings ->
            CitizenRoomBundle(
                citizen = citizen,
                historyRows = historyRows,
                loginAttempts = loginAttempts,
                maintenanceRequests = maintenanceRequests,
                facilityBookings = facilityBookings
            )
        }

        val citizenDataFlow = combine(
            primaryDataFlow,
            database.jobApplicationDao().observeApplicationsForApplicant(userId),
            database.complaintsAppealsDao().observeComplaintsForCitizen(userId),
            database.complaintsAppealsDao().observeAppealsForUser(userId)
        ) { bundle, jobApplications, complaints, appeals ->
            bundle.copy(
                jobApplications = jobApplications,
                complaints = complaints,
                appeals = appeals
            )
        }

        val notificationsFlow = database.notificationCentreDao()
            .observeNotificationsForUser(userId)
            .map { rows ->
                rows.filter { it.readState?.isArchived != true }
                    .map { it.toCitizenNotificationItem() }
            }

        val announcementsFlow = database.complaintsAppealsDao()
            .observeActivePublicAnnouncements()
            .map { rows ->
                if (rows.isEmpty()) {
                    demoAnnouncementsState.value
                } else {
                    rows.map { ann ->
                        PublicAnnouncement(
                            id = ann.announcementCode,
                            title = ann.title,
                            shortDescription = ann.summary,
                            fullBody = ann.body,
                            publishedDateLabel = ann.publishedDateLabel,
                            category = when {
                                ann.category.contains("Water", ignoreCase = true) -> AnnouncementCategory.UTILITIES
                                ann.category.contains("Facilit", ignoreCase = true) -> AnnouncementCategory.FACILITIES
                                ann.category.contains("Safety", ignoreCase = true) -> AnnouncementCategory.COMMUNITY_SAFETY
                                ann.category.contains("Career", ignoreCase = true) -> AnnouncementCategory.CAREERS
                                else -> AnnouncementCategory.GOVERNANCE
                            },
                            isUrgent = ann.category.contains("Water", ignoreCase = true),
                            departmentSource = ann.departmentName,
                            isDemonstrationData = ann.isDemonstrationData
                        )
                    }
                }
            }

        emitAll(
            combine(
                citizenDataFlow,
                announcementsFlow,
                notificationsFlow
            ) { roomBundle, announcements, notifications ->
                val activity = buildCombinedActivityFeed(
                    historyRows = roomBundle.historyRows,
                    loginAttempts = roomBundle.loginAttempts,
                    maintenanceRequests = roomBundle.maintenanceRequests,
                    facilityBookings = roomBundle.facilityBookings,
                    jobApplications = roomBundle.jobApplications,
                    complaints = roomBundle.complaints,
                    appeals = roomBundle.appeals
                )
                CitizenDashboardSnapshot(
                    citizen = roomBundle.citizen,
                    stats = buildDashboardStats(
                        maintenanceRequests = roomBundle.maintenanceRequests,
                        facilityBookings = roomBundle.facilityBookings
                    ),
                    shortcuts = getServiceShortcuts(),
                    recentActivity = activity,
                    announcements = announcements,
                    notifications = notifications,
                    unreadNotificationCount = notifications.count { !it.isRead }
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAnnouncements(): Flow<List<PublicAnnouncement>> =
        database.complaintsAppealsDao().observeActivePublicAnnouncements().map { rows ->
            if (rows.isEmpty()) {
                demoAnnouncementsState.value
            } else {
                rows.map { ann ->
                    PublicAnnouncement(
                        id = ann.announcementCode,
                        title = ann.title,
                        shortDescription = ann.summary,
                        fullBody = ann.body,
                        publishedDateLabel = ann.publishedDateLabel,
                        category = when {
                            ann.category.contains("Water", ignoreCase = true) -> AnnouncementCategory.UTILITIES
                            ann.category.contains("Facilit", ignoreCase = true) -> AnnouncementCategory.FACILITIES
                            ann.category.contains("Safety", ignoreCase = true) -> AnnouncementCategory.COMMUNITY_SAFETY
                            ann.category.contains("Career", ignoreCase = true) -> AnnouncementCategory.CAREERS
                            else -> AnnouncementCategory.GOVERNANCE
                        },
                        isUrgent = ann.category.contains("Water", ignoreCase = true),
                        departmentSource = ann.departmentName,
                        isDemonstrationData = ann.isDemonstrationData
                    )
                }
            }
        }.flowOn(Dispatchers.IO)

    override fun observeNotifications(): Flow<List<CitizenNotificationItem>> = flow {
        val targetUserId = resolveTargetUserId()
        if (targetUserId <= 0L) {
            emit(emptyList())
        } else {
            ensureBaselineCitizenNotifications(targetUserId)
            emitAll(
                database.notificationCentreDao().observeNotificationsForUser(targetUserId).map { rows ->
                    rows.filter { it.readState?.isArchived != true }
                        .map { it.toCitizenNotificationItem() }
                }
            )
        }
    }.flowOn(Dispatchers.IO)

    override fun getServiceShortcuts(): List<CitizenServiceShortcut> = listOf(
        CitizenServiceShortcut(
            id = CitizenServiceShortcutId.REPORT_MAINTENANCE,
            title = "Report a Maintenance Problem",
            shortDescription = "Log water leaks, streetlights, potholes, or waste issues.",
            moduleReference = "Module 2 · Active",
            isModuleImplemented = true,
            categoryLabel = "Core Service"
        ),
        CitizenServiceShortcut(
            id = CitizenServiceShortcutId.TRACK_SERVICE_REQUEST,
            title = "Track a Service Request",
            shortDescription = "Follow crew dispatch progress and resolution milestones.",
            moduleReference = "Module 2 · Active",
            isModuleImplemented = true,
            categoryLabel = "Core Service"
        ),
        CitizenServiceShortcut(
            id = CitizenServiceShortcutId.BOOK_FACILITY,
            title = "Book a Municipal Facility",
            shortDescription = "Reserve community halls, sports grounds, and civic venues.",
            moduleReference = "Module 3 · Active",
            isModuleImplemented = true,
            categoryLabel = "Core Service"
        ),
        CitizenServiceShortcut(
            id = CitizenServiceShortcutId.SUBMIT_COMPLAINT,
            title = "Complaints & Appeals",
            shortDescription = "Submit service complaints, track progress, or lodge formal appeals.",
            moduleReference = "Module 9 · Active",
            isModuleImplemented = true,
            categoryLabel = "Core Service"
        ),
        CitizenServiceShortcut(
            id = CitizenServiceShortcutId.APPLY_MUNICIPAL_JOB,
            title = "Apply for a Municipal Job",
            shortDescription = "Browse municipal vacancies and submit candidate applications.",
            moduleReference = "Module 4 · Active",
            isModuleImplemented = true,
            categoryLabel = "Civic & Careers"
        ),
        CitizenServiceShortcut(
            id = CitizenServiceShortcutId.VIEW_MUNICIPAL_PROJECTS,
            title = "View Municipal Projects",
            shortDescription = "Inspect ward infrastructure upgrades and public works timelines.",
            moduleReference = "Module 12 · Upcoming Batch",
            isModuleImplemented = false,
            categoryLabel = "Civic & Careers"
        ),
        CitizenServiceShortcut(
            id = CitizenServiceShortcutId.VIEW_PUBLIC_ANNOUNCEMENTS,
            title = "View Public Announcements",
            shortDescription = "Read local civic notices, service advisories, and schedules.",
            moduleReference = "Local Demo · Module 6 Preview",
            isModuleImplemented = true,
            categoryLabel = "Information"
        ),
        CitizenServiceShortcut(
            id = CitizenServiceShortcutId.VIEW_MY_DOCUMENTS,
            title = "View My Documents",
            shortDescription = "Access municipal receipts, permits, uploads, and verified notices.",
            moduleReference = "Module 6 · Active",
            isModuleImplemented = true,
            categoryLabel = "Information"
        )
    )

    override suspend fun markNotificationAsRead(notificationId: String) {
        withContext(Dispatchers.IO) {
            val numericId = notificationId.toLongOrNull() ?: return@withContext
            val targetUserId = resolveTargetUserId()
            if (targetUserId <= 0L) return@withContext
            val notificationDao = database.notificationCentreDao()
            val target = notificationDao.getNotificationById(numericId) ?: return@withContext
            if (target.recipientUserId != targetUserId) return@withContext

            val now = System.currentTimeMillis()
            val existing = notificationDao.getReadState(numericId, targetUserId)
            if (existing == null) {
                notificationDao.upsertReadState(
                    NotificationReadStateEntity(
                        notificationId = numericId,
                        userId = targetUserId,
                        isRead = true,
                        readAtEpochMillis = now,
                        isArchived = false,
                        updatedAtEpochMillis = now
                    )
                )
            } else if (!existing.isRead) {
                notificationDao.markReadStateAsRead(numericId, targetUserId, now)
            }
        }
    }

    override suspend fun markAllNotificationsAsRead() {
        withContext(Dispatchers.IO) {
            val targetUserId = resolveTargetUserId()
            if (targetUserId <= 0L) return@withContext
            val now = System.currentTimeMillis()
            val notificationDao = database.notificationCentreDao()
            notificationDao.getNotificationIdsForUser(targetUserId).forEach { notifId ->
                if (notificationDao.getReadState(notifId, targetUserId) == null) {
                    notificationDao.upsertReadState(
                        NotificationReadStateEntity(
                            notificationId = notifId,
                            userId = targetUserId,
                            isRead = true,
                            readAtEpochMillis = now,
                            isArchived = false,
                            updatedAtEpochMillis = now
                        )
                    )
                }
            }
            notificationDao.markAllReadStatesAsRead(targetUserId, now)
        }
    }

    private suspend fun resolveTargetUserId(): Long {
        val observed = lastObservedUserId.get()
        if (observed > 0L) return observed
        val token = authPreferences.getActiveSessionToken() ?: return 0L
        return database.userSessionDao().getByToken(token)?.userId ?: 0L
    }

    private suspend fun ensureBaselineCitizenNotifications(userId: Long) {
        if (userId <= 0L) return
        val user = database.userDao().getUserById(userId) ?: return
        val notificationDao = database.notificationCentreDao()
        val now = System.currentTimeMillis()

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
            val seeds = listOf(
                Triple(
                    NotificationCategory.MAINTENANCE,
                    "Ward 4 Water Maintenance Advisory",
                    "Scheduled water pressure reduction starts at 08:00. Emergency tankers stationed at Civic Square (Local Demonstration Notice)."
                ) to false,
                Triple(
                    NotificationCategory.COMPLIANCE,
                    "Notification Centre & Document Vault Ready",
                    "Your local MSMP notifications and private Document Centre are active on this device."
                ) to false,
                Triple(
                    NotificationCategory.PROJECTS,
                    "Municipal Service Rollout Update",
                    "Maintenance, Facility Bookings, Careers, Finance, and Document Management are active locally."
                ) to true
            )
            seeds.forEachIndexed { idx, (triple, isRead) ->
                val createdAt = now - (idx + 1) * 60_000L
                val id = notificationDao.insertNotification(
                    NotificationEntity(
                        recipientUserId = user.userId,
                        categoryCode = triple.first.code,
                        title = triple.second,
                        message = triple.third,
                        priority = if (idx == 0) NotificationPriority.URGENT.code else NotificationPriority.NORMAL.code,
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
                        userId = user.userId,
                        isRead = isRead,
                        readAtEpochMillis = if (isRead) createdAt else null,
                        isArchived = false,
                        updatedAtEpochMillis = createdAt
                    )
                )
            }
        }
    }

    private fun NotificationWithReadState.toCitizenNotificationItem(): CitizenNotificationItem {
        val category = NotificationCategory.fromCode(notification.categoryCode)
        val formattedTime = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
            .format(Date(notification.createdAtEpochMillis))
        return CitizenNotificationItem(
            id = notification.notificationId.toString(),
            title = notification.title,
            shortMessage = notification.message,
            dateTimeLabel = formattedTime,
            isRead = readState?.isRead ?: false,
            categoryLabel = category.displayName,
            isDemonstrationData = notification.isDemonstrationData
        )
    }

    override fun isRememberSignInEnabled(): Boolean = authPreferences.isRememberMeEnabled()

    override suspend fun updateRememberSignInPreference(
        enabled: Boolean,
        email: String,
        sessionToken: String?
    ) {
        withContext(Dispatchers.IO) {
            authPreferences.saveRememberMe(
                enabled = enabled,
                email = email,
                sessionToken = sessionToken
            )
        }
    }

    private fun buildDashboardStats(
        maintenanceRequests: List<MaintenanceRequestWithDetails>,
        facilityBookings: List<FacilityBookingWithDetails>
    ): List<CitizenStatMetric> {
        val totalCount = maintenanceRequests.size
        val inProgressCount = maintenanceRequests.count { item ->
            val status = MaintenanceRequestStatus.fromCode(item.request.currentStatus)
            !status.isTerminal
        }
        val completedCount = maintenanceRequests.count { item ->
            val status = MaintenanceRequestStatus.fromCode(item.request.currentStatus)
            status.filterBucket == MaintenanceRequestFilter.COMPLETED
        }
        val pendingBookingsCount = facilityBookings.count { item ->
            val appStatus = BookingApplicationStatus.fromCode(item.booking.applicationStatus)
            !appStatus.isTerminal
        }

        return listOf(
            CitizenStatMetric(
                id = "total_maintenance",
                label = "Total Maintenance Requests",
                count = totalCount,
                moduleReference = "Room · Module 2 Live",
                emptyStateHint = "No requests submitted yet",
                isModuleAvailable = true
            ),
            CitizenStatMetric(
                id = "in_progress_requests",
                label = "Requests In Progress",
                count = inProgressCount,
                moduleReference = "Active & Under Review",
                emptyStateHint = "No active requests",
                isModuleAvailable = true
            ),
            CitizenStatMetric(
                id = "completed_requests",
                label = "Completed Requests",
                count = completedCount,
                moduleReference = "Resolved & Closed",
                emptyStateHint = "No completed requests",
                isModuleAvailable = true
            ),
            CitizenStatMetric(
                id = "pending_bookings",
                label = "Active Facility Bookings",
                count = pendingBookingsCount,
                moduleReference = "Room · Module 3 Live",
                emptyStateHint = "No facility bookings yet",
                isModuleAvailable = true
            )
        )
    }

    private fun buildCombinedActivityFeed(
        historyRows: List<UserAccountHistoryEntity>,
        loginAttempts: List<LoginAttemptEntity>,
        maintenanceRequests: List<MaintenanceRequestWithDetails>,
        facilityBookings: List<FacilityBookingWithDetails>,
        jobApplications: List<JobApplicationWithDetails>,
        complaints: List<ComplaintWithDetails>,
        appeals: List<AppealWithDetails>
    ): List<CitizenActivityItem> {
        val maintenanceItems = maintenanceRequests.map { item ->
            val status = MaintenanceRequestStatus.fromCode(item.request.currentStatus)
            val area = item.location?.let { "${it.streetName}, ${it.suburbOrArea}" } ?: "Municipal area"
            CitizenActivityItem(
                id = "maintenance_${item.request.requestId}",
                title = "${item.request.requestReference} · ${item.request.title}",
                type = CitizenActivityType.SERVICE_REQUEST,
                timestampEpochMillis = item.request.updatedAtEpochMillis,
                statusLabel = status.citizenLabel,
                summary = "${item.category.name} at $area — ${status.citizenDescription}",
                isRealStoredRecord = true,
                hasDetailAction = true,
                detailActionLabel = "View Request Details",
                maintenanceRequestId = item.request.requestId
            )
        }

        val bookingItems = facilityBookings.map { item ->
            val status = BookingApplicationStatus.fromCode(item.booking.applicationStatus)
            val slot = "${formatEpochDay(item.booking.bookingDateEpochDay)} · " +
                "${formatTimeMinutes(item.booking.startTimeMinutes)}–${formatTimeMinutes(item.booking.endTimeMinutes)}"
            CitizenActivityItem(
                id = "booking_${item.booking.bookingId}",
                title = "${item.booking.bookingReference} · ${item.booking.facilityNameSnapshot}",
                type = CitizenActivityType.FACILITY_BOOKING,
                timestampEpochMillis = item.booking.updatedAtEpochMillis,
                statusLabel = status.displayName,
                summary = "${item.booking.eventType} on $slot — ${status.description}",
                isRealStoredRecord = true,
                hasDetailAction = true,
                detailActionLabel = "View Booking Details",
                facilityBookingId = item.booking.bookingId
            )
        }

        val jobItems = jobApplications.map { item ->
            val status = JobApplicationStatus.fromCode(item.application.applicationStatus)
            CitizenActivityItem(
                id = "job_app_${item.application.applicationId}",
                title = "${item.application.applicationReference} · ${item.application.vacancyTitleSnapshot}",
                type = CitizenActivityType.JOB_APPLICATION,
                timestampEpochMillis = item.application.updatedAtEpochMillis,
                statusLabel = status.displayName,
                summary = "${item.application.departmentNameSnapshot} (${item.application.vacancyReferenceSnapshot}) — ${status.description}",
                isRealStoredRecord = true,
                hasDetailAction = true,
                detailActionLabel = "View Job Application",
                jobApplicationId = item.application.applicationId
            )
        }

        val complaintItems = complaints.map { item ->
            val status = ComplaintStatus.fromCode(item.complaint.currentStatus)
            CitizenActivityItem(
                id = "complaint_${item.complaint.complaintId}",
                title = "${item.complaint.complaintReference} · ${item.complaint.title}",
                type = CitizenActivityType.COMPLAINT,
                timestampEpochMillis = item.complaint.updatedAtEpochMillis,
                statusLabel = status.displayName,
                summary = "${item.category.displayName} at ${item.complaint.locationDescription}",
                isRealStoredRecord = true,
                hasDetailAction = true,
                detailActionLabel = "View Complaint Details",
                complaintId = item.complaint.complaintId
            )
        }

        val appealItems = appeals.map { item ->
            val status = AppealStatus.fromCode(item.appeal.currentStatus)
            CitizenActivityItem(
                id = "appeal_${item.appeal.appealId}",
                title = "${item.appeal.appealReference} · Appeal vs ${item.appeal.sourceReference}",
                type = CitizenActivityType.COMPLAINT,
                timestampEpochMillis = item.appeal.updatedAtEpochMillis,
                statusLabel = status.displayName,
                summary = "Original decision: ${item.appeal.originalDecision}",
                isRealStoredRecord = true,
                hasDetailAction = true,
                detailActionLabel = "View Appeal Details",
                appealId = item.appeal.appealId
            )
        }

        val historyItems = historyRows
            .filterNot {
                it.eventType == "MAINTENANCE_SUBMITTED" ||
                    it.eventType == "MAINTENANCE_CANCELLED" ||
                    it.eventType == "FACILITY_BOOKING_SUBMITTED" ||
                    it.eventType == "JOB_APPLICATION_SUBMITTED"
            }
            .map { entry ->
                CitizenActivityItem(
                    id = "history_${entry.historyId}",
                    title = formatHistoryTitle(entry.eventType),
                    type = CitizenActivityType.ACCOUNT,
                    timestampEpochMillis = entry.createdAtEpochMillis,
                    statusLabel = formatHistoryStatus(entry.eventType),
                    summary = entry.summary,
                    isRealStoredRecord = true,
                    hasDetailAction = true,
                    detailActionLabel = "Open Account Profile"
                )
            }

        val failedSecurityItems = loginAttempts
            .filter { !it.wasSuccessful }
            .map { attempt ->
                CitizenActivityItem(
                    id = "attempt_${attempt.attemptId}",
                    title = "Failed Sign-In Attempt Recorded",
                    type = CitizenActivityType.SECURITY,
                    timestampEpochMillis = attempt.attemptedAtEpochMillis,
                    statusLabel = attempt.failureReason ?: "Flagged",
                    summary = "An unsuccessful sign-in attempt for ${attempt.email} was logged in Room security records.",
                    isRealStoredRecord = true,
                    hasDetailAction = true,
                    detailActionLabel = "Review Account Settings"
                )
            }

        return (maintenanceItems + bookingItems + jobItems + complaintItems + appealItems + historyItems + failedSecurityItems)
            .sortedByDescending { it.timestampEpochMillis }
    }

    private data class CitizenRoomBundle(
        val citizen: AuthenticatedUser?,
        val historyRows: List<UserAccountHistoryEntity>,
        val loginAttempts: List<LoginAttemptEntity>,
        val maintenanceRequests: List<MaintenanceRequestWithDetails>,
        val facilityBookings: List<FacilityBookingWithDetails>,
        val jobApplications: List<JobApplicationWithDetails> = emptyList(),
        val complaints: List<ComplaintWithDetails> = emptyList(),
        val appeals: List<AppealWithDetails> = emptyList()
    )

    private fun formatHistoryTitle(eventType: String): String = when (eventType) {
        "REGISTERED" -> "Citizen Account Registered"
        "PROFILE_UPDATED" -> "Personal Profile Updated"
        "SIGNED_IN" -> "Portal Sign-In Recorded"
        "PASSWORD_RESET_DEMO" -> "Account Password Reset"
        "ACCOUNT_LOCKED" -> "Temporary Sign-In Lockout"
        "DEMO_PROVISIONED" -> "Local Account Provisioned"
        else -> "Account Activity"
    }

    private fun formatHistoryStatus(eventType: String): String = when (eventType) {
        "REGISTERED" -> "Verified"
        "PROFILE_UPDATED" -> "Saved"
        "SIGNED_IN" -> "Active"
        "PASSWORD_RESET_DEMO" -> "Completed"
        "ACCOUNT_LOCKED" -> "Locked"
        else -> "Recorded"
    }

    private fun UserWithRoles.toAuthenticatedUser(): AuthenticatedUser? {
        val mappedRoles = roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }
        val primaryRole = mappedRoles.firstOrNull() ?: return null
        val derivedFirst = user.firstName.ifBlank {
            user.fullName.substringBefore(' ', user.fullName)
        }
        val derivedLast = user.lastName.ifBlank {
            user.fullName.substringAfter(' ', "")
        }

        return AuthenticatedUser(
            userId = user.userId,
            email = user.email,
            firstName = derivedFirst,
            lastName = derivedLast,
            fullName = user.fullName,
            phoneNumber = user.phoneNumber,
            nationalIdNumber = citizenProfile?.nationalIdNumber,
            accountStatus = AccountStatus.fromCode(user.accountStatus),
            roles = mappedRoles,
            primaryRole = primaryRole,
            createdAtEpochMillis = user.createdAtEpochMillis,
            sessionToken = null,
            isDemonstrationSession = true
        )
    }

    private companion object {
        fun buildDemonstrationAnnouncements(): List<PublicAnnouncement> = listOf(
            PublicAnnouncement(
                id = "demo_ann_1",
                title = "Scheduled Water Valve Maintenance — Ward 4 & Central District",
                shortDescription = "Planned pressure reduction between 08:00 and 14:00 for main line inspection. Emergency tankers stationed at Civic Square.",
                fullBody = "Municipal Water Services is conducting preventative valve replacements along Main Trunk Sector B. Residents in Ward 4 and Central District may experience temporary low water pressure from 08:00 to 14:00. Store drinking water in advance; tanker stations are active at Civic Square and North Park Hall. Demonstration notice prepared for Module 6.",
                publishedDateLabel = "28 Nov 2026",
                category = AnnouncementCategory.UTILITIES,
                isUrgent = true,
                departmentSource = "Water & Sanitation Directorate"
            ),
            PublicAnnouncement(
                id = "demo_ann_2",
                title = "Community Hall & Sports Complex Holiday Booking Window Open",
                shortDescription = "Public facilities for Q1 civic events can be previewed ahead of the upcoming online reservation release.",
                fullBody = "Community halls, municipal auditoriums, and ward sports grounds are publishing their Q1 availability calendar. Direct digital reservations and deposit tracking will open once Module 3 (Facility Booking & Management) is activated in an upcoming release.",
                publishedDateLabel = "26 Nov 2026",
                category = AnnouncementCategory.FACILITIES,
                isUrgent = false,
                departmentSource = "Public Facilities Office"
            ),
            PublicAnnouncement(
                id = "demo_ann_3",
                title = "Stormwater Drain Clearing & Seasonal Flood Preparedness",
                shortDescription = "Field crews are inspecting stormwater culverts across low-lying suburbs. Keep kerb inlets clear of garden refuse.",
                fullBody = "Municipal field engineering teams have begun pre-season culvert and storm drain clearing across priority flood zones. Citizens are reminded not to sweep garden clippings into street drains. Issue reporting will connect directly through Module 2 in the next release.",
                publishedDateLabel = "22 Nov 2026",
                category = AnnouncementCategory.COMMUNITY_SAFETY,
                isUrgent = false,
                departmentSource = "Roads & Stormwater Division"
            ),
            PublicAnnouncement(
                id = "demo_ann_4",
                title = "2027 Municipal Integrated Budget Public Consultation",
                shortDescription = "Citizens may review ward capital priorities and submit civic feedback ahead of council adoption.",
                fullBody = "Draft capital infrastructure allocations for roads, street lighting, and neighborhood clinics are available for civic review. Public participation schedules and ward meeting dates will link through the Municipal Projects & Governance modules.",
                publishedDateLabel = "18 Nov 2026",
                category = AnnouncementCategory.GOVERNANCE,
                isUrgent = false,
                departmentSource = "Office of the Municipal Manager"
            )
        )
    }
}
