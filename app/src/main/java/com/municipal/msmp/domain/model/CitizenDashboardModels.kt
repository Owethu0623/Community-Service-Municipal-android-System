package com.municipal.msmp.domain.model

/**
 * Navigation and module identifiers for the 8 Citizen Quick Service Access shortcuts.
 */
enum class CitizenServiceShortcutId {
    REPORT_MAINTENANCE,
    TRACK_SERVICE_REQUEST,
    BOOK_FACILITY,
    SUBMIT_COMPLAINT,
    APPLY_MUNICIPAL_JOB,
    VIEW_MUNICIPAL_PROJECTS,
    VIEW_PUBLIC_ANNOUNCEMENTS,
    VIEW_MY_DOCUMENTS
}

/**
 * Quick service shortcut card descriptor for Citizen Home and Services screens.
 */
data class CitizenServiceShortcut(
    val id: CitizenServiceShortcutId,
    val title: String,
    val shortDescription: String,
    val moduleReference: String,
    val isModuleImplemented: Boolean,
    val categoryLabel: String
)

/**
 * Dashboard KPI statistic card backed by Room data where modules exist, or explicit
 * empty-state metadata when the target module is scheduled for a future batch.
 */
data class CitizenStatMetric(
    val id: String,
    val label: String,
    val count: Int,
    val moduleReference: String,
    val emptyStateHint: String,
    val isModuleAvailable: Boolean
)

/**
 * Categories of citizen activity displayed on Home and My Activity screens.
 */
enum class CitizenActivityType(val displayName: String) {
    ACCOUNT("Account Activity"),
    SECURITY("Security Activity"),
    SERVICE_REQUEST("Service Request"),
    FACILITY_BOOKING("Facility Booking"),
    JOB_APPLICATION("Job Application"),
    COMPLAINT("Complaint & Appeal")
}

/**
 * Unified citizen activity record combining real Room-stored account history with future
 * module placeholders.
 */
data class CitizenActivityItem(
    val id: String,
    val title: String,
    val type: CitizenActivityType,
    val timestampEpochMillis: Long,
    val statusLabel: String,
    val summary: String,
    val isRealStoredRecord: Boolean,
    val hasDetailAction: Boolean,
    val detailActionLabel: String? = null,
    val maintenanceRequestId: Long? = null,
    val facilityBookingId: Long? = null,
    val jobApplicationId: Long? = null,
    val complaintId: Long? = null,
    val appealId: Long? = null
)

/**
 * Civic categories for public municipal announcements.
 */
enum class AnnouncementCategory(val displayName: String) {
    UTILITIES("Water & Utilities"),
    FACILITIES("Public Facilities"),
    GOVERNANCE("Municipal Governance"),
    COMMUNITY_SAFETY("Community Safety"),
    CAREERS("Municipal Careers")
}

/**
 * Public announcement model structured to connect cleanly to Module 6 in a future batch.
 * Local demonstration records carry [isDemonstrationData] = true.
 */
data class PublicAnnouncement(
    val id: String,
    val title: String,
    val shortDescription: String,
    val fullBody: String,
    val publishedDateLabel: String,
    val category: AnnouncementCategory,
    val isUrgent: Boolean,
    val departmentSource: String,
    val isDemonstrationData: Boolean = true
)

/**
 * Citizen notification preview item structured for future Module 6 integration.
 */
data class CitizenNotificationItem(
    val id: String,
    val title: String,
    val shortMessage: String,
    val dateTimeLabel: String,
    val isRead: Boolean,
    val categoryLabel: String,
    val isDemonstrationData: Boolean = true
)

/**
 * Complete snapshot rendered by [com.municipal.msmp.presentation.screens.citizen.CitizenDashboardViewModel].
 */
data class CitizenDashboardSnapshot(
    val citizen: AuthenticatedUser?,
    val stats: List<CitizenStatMetric>,
    val shortcuts: List<CitizenServiceShortcut>,
    val recentActivity: List<CitizenActivityItem>,
    val announcements: List<PublicAnnouncement>,
    val notifications: List<CitizenNotificationItem>,
    val unreadNotificationCount: Int
)

/**
 * Derives 1-2 uppercase initials from a user's registered name for profile avatars.
 */
fun extractCitizenInitials(firstName: String, lastName: String, fullName: String): String {
    val firstChar = firstName.trim().firstOrNull()?.uppercaseChar()
    val lastChar = lastName.trim().firstOrNull()?.uppercaseChar()
    if (firstChar != null && lastChar != null) {
        return "$firstChar$lastChar"
    }
    val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.size >= 2 -> "${parts.first().first().uppercaseChar()}${parts.last().first().uppercaseChar()}"
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> "CT"
    }
}
