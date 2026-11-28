package com.municipal.msmp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.municipal.msmp.data.local.dao.AssignmentReassignmentRequestDao
import com.municipal.msmp.data.local.dao.CitizenProfileDao
import com.municipal.msmp.data.local.dao.CompletionVerificationDao
import com.municipal.msmp.data.local.dao.DepartmentDao
import com.municipal.msmp.data.local.dao.EmployeeProfileDao
import com.municipal.msmp.data.local.dao.EmployeeSkillDao
import com.municipal.msmp.data.local.dao.LoginAttemptDao
import com.municipal.msmp.data.local.dao.MaintenanceCategoryDao
import com.municipal.msmp.data.local.dao.MaintenanceChecklistResponseDao
import com.municipal.msmp.data.local.dao.MaintenanceCompletionChecklistDao
import com.municipal.msmp.data.local.dao.MaintenanceEvidenceDao
import com.municipal.msmp.data.local.dao.MaintenanceMaterialDao
import com.municipal.msmp.data.local.dao.MaintenanceRequestAttachmentDao
import com.municipal.msmp.data.local.dao.MaintenanceRequestCommentDao
import com.municipal.msmp.data.local.dao.MaintenanceRequestDao
import com.municipal.msmp.data.local.dao.MaintenanceUpdateDao
import com.municipal.msmp.data.local.dao.MaintenanceWorkNoteDao
import com.municipal.msmp.data.local.dao.OperationalNotificationDao
import com.municipal.msmp.data.local.dao.PermissionDao
import com.municipal.msmp.data.local.dao.RequestAssignmentDao
import com.municipal.msmp.data.local.dao.RequestLocationDao
import com.municipal.msmp.data.local.dao.RequestPriorityHistoryDao
import com.municipal.msmp.data.local.dao.RequestReviewDao
import com.municipal.msmp.data.local.dao.RequestStatusHistoryDao
import com.municipal.msmp.data.local.dao.RoleDao
import com.municipal.msmp.data.local.dao.UserAccountHistoryDao
import com.municipal.msmp.data.local.dao.UserDao
import com.municipal.msmp.data.local.dao.UserRoleDao
import com.municipal.msmp.data.local.dao.UserSessionDao
import com.municipal.msmp.data.local.entity.AssignmentReassignmentRequestEntity
import com.municipal.msmp.data.local.entity.CitizenProfileEntity
import com.municipal.msmp.data.local.entity.CompletionVerificationEntity
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.EmployeeProfileEntity
import com.municipal.msmp.data.local.entity.EmployeeSkillEntity
import com.municipal.msmp.data.local.entity.LoginAttemptEntity
import com.municipal.msmp.data.local.entity.MaintenanceCategoryEntity
import com.municipal.msmp.data.local.entity.MaintenanceChecklistResponseEntity
import com.municipal.msmp.data.local.entity.MaintenanceCompletionChecklistEntity
import com.municipal.msmp.data.local.entity.MaintenanceEvidenceEntity
import com.municipal.msmp.data.local.entity.MaintenanceMaterialEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestAttachmentEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestCommentEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestEntity
import com.municipal.msmp.data.local.entity.MaintenanceUpdateEntity
import com.municipal.msmp.data.local.entity.MaintenanceWorkNoteEntity
import com.municipal.msmp.data.local.entity.OperationalNotificationEntity
import com.municipal.msmp.data.local.entity.PermissionEntity
import com.municipal.msmp.data.local.entity.RequestAssignmentEntity
import com.municipal.msmp.data.local.entity.RequestLocationEntity
import com.municipal.msmp.data.local.entity.RequestPriorityHistoryEntity
import com.municipal.msmp.data.local.entity.RequestReviewEntity
import com.municipal.msmp.data.local.entity.RequestStatusHistoryEntity
import com.municipal.msmp.data.local.entity.RoleEntity
import com.municipal.msmp.data.local.entity.UserAccountHistoryEntity
import com.municipal.msmp.data.local.entity.UserEntity
import com.municipal.msmp.data.local.entity.UserRoleEntity
import com.municipal.msmp.data.local.entity.UserSessionEntity

/**
 * Central Room database for the Municipal Service Management Platform (MSMP).
 *
 * Version 1: Shared Account and Identity foundation (Module 1).
 * Version 2: Extended user profile, citizen profile, login attempt tracking, user sessions,
 *            and account history with non-destructive data-preserving migration [MIGRATION_1_2].
 * Version 3: Municipal Maintenance and Service Requests citizen foundation (Module 2) with
 *            non-destructive migration [MIGRATION_2_3].
 * Version 4: Municipal Maintenance operational workflow (departments, employee profiles/skills,
 *            reviews, assignments, updates, work notes, materials, evidence, checklists,
 *            completion verification, reassignment requests, operational notifications) with
 *            non-destructive migration [MIGRATION_3_4].
 */
@Database(
    entities = [
        UserEntity::class,
        RoleEntity::class,
        PermissionEntity::class,
        UserRoleEntity::class,
        CitizenProfileEntity::class,
        LoginAttemptEntity::class,
        UserSessionEntity::class,
        UserAccountHistoryEntity::class,
        MaintenanceCategoryEntity::class,
        MaintenanceRequestEntity::class,
        RequestLocationEntity::class,
        MaintenanceRequestAttachmentEntity::class,
        RequestStatusHistoryEntity::class,
        RequestPriorityHistoryEntity::class,
        MaintenanceRequestCommentEntity::class,
        DepartmentEntity::class,
        EmployeeProfileEntity::class,
        EmployeeSkillEntity::class,
        RequestReviewEntity::class,
        RequestAssignmentEntity::class,
        MaintenanceUpdateEntity::class,
        MaintenanceWorkNoteEntity::class,
        MaintenanceMaterialEntity::class,
        MaintenanceEvidenceEntity::class,
        MaintenanceCompletionChecklistEntity::class,
        MaintenanceChecklistResponseEntity::class,
        CompletionVerificationEntity::class,
        AssignmentReassignmentRequestEntity::class,
        OperationalNotificationEntity::class
    ],
    version = MsmpDatabase.DATABASE_VERSION,
    exportSchema = true
)
abstract class MsmpDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun roleDao(): RoleDao
    abstract fun permissionDao(): PermissionDao
    abstract fun userRoleDao(): UserRoleDao
    abstract fun citizenProfileDao(): CitizenProfileDao
    abstract fun loginAttemptDao(): LoginAttemptDao
    abstract fun userSessionDao(): UserSessionDao
    abstract fun userAccountHistoryDao(): UserAccountHistoryDao
    abstract fun maintenanceCategoryDao(): MaintenanceCategoryDao
    abstract fun maintenanceRequestDao(): MaintenanceRequestDao
    abstract fun requestLocationDao(): RequestLocationDao
    abstract fun maintenanceRequestAttachmentDao(): MaintenanceRequestAttachmentDao
    abstract fun requestStatusHistoryDao(): RequestStatusHistoryDao
    abstract fun requestPriorityHistoryDao(): RequestPriorityHistoryDao
    abstract fun maintenanceRequestCommentDao(): MaintenanceRequestCommentDao
    abstract fun departmentDao(): DepartmentDao
    abstract fun employeeProfileDao(): EmployeeProfileDao
    abstract fun employeeSkillDao(): EmployeeSkillDao
    abstract fun requestReviewDao(): RequestReviewDao
    abstract fun requestAssignmentDao(): RequestAssignmentDao
    abstract fun maintenanceUpdateDao(): MaintenanceUpdateDao
    abstract fun maintenanceWorkNoteDao(): MaintenanceWorkNoteDao
    abstract fun maintenanceMaterialDao(): MaintenanceMaterialDao
    abstract fun maintenanceEvidenceDao(): MaintenanceEvidenceDao
    abstract fun maintenanceCompletionChecklistDao(): MaintenanceCompletionChecklistDao
    abstract fun maintenanceChecklistResponseDao(): MaintenanceChecklistResponseDao
    abstract fun completionVerificationDao(): CompletionVerificationDao
    abstract fun assignmentReassignmentRequestDao(): AssignmentReassignmentRequestDao
    abstract fun operationalNotificationDao(): OperationalNotificationDao

    companion object {
        const val DATABASE_VERSION = 4
        private const val DATABASE_NAME = "msmp_platform.db"

        @Volatile
        private var instance: MsmpDatabase? = null

        fun getInstance(context: Context): MsmpDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MsmpDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(*MsmpDatabaseMigrations.ALL_MIGRATIONS)
                    .build()
                    .also { instance = it }
            }
        }
    }
}

/**
 * Registry for explicit, non-destructive Room schema migrations.
 */
object MsmpDatabaseMigrations {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `users` ADD COLUMN `first_name` TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE `users` ADD COLUMN `last_name` TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE `users` ADD COLUMN `phone_number` TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE `users` ADD COLUMN `account_status` TEXT NOT NULL DEFAULT 'ACTIVE'")
            db.execSQL("ALTER TABLE `users` ADD COLUMN `failed_login_attempts` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE `users` ADD COLUMN `locked_until_epoch_millis` INTEGER")
            db.execSQL("ALTER TABLE `users` ADD COLUMN `last_login_at_epoch_millis` INTEGER")

            db.execSQL(
                """
                UPDATE `users`
                SET `account_status` = CASE WHEN `is_active` = 1 THEN 'ACTIVE' ELSE 'SUSPENDED' END,
                    `first_name` = `full_name`
                WHERE `first_name` = ''
                """.trimIndent()
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `citizen_profiles` (
                    `citizenProfileId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `userId` INTEGER NOT NULL,
                    `national_id_number` TEXT,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_citizen_profiles_userId` ON `citizen_profiles` (`userId`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `login_attempts` (
                    `attemptId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `email` TEXT NOT NULL,
                    `userId` INTEGER,
                    `was_successful` INTEGER NOT NULL,
                    `failure_reason` TEXT,
                    `attempted_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_login_attempts_email` ON `login_attempts` (`email`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_login_attempts_userId` ON `login_attempts` (`userId`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `user_sessions` (
                    `sessionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `userId` INTEGER NOT NULL,
                    `session_token` TEXT NOT NULL,
                    `is_active` INTEGER NOT NULL,
                    `remember_session` INTEGER NOT NULL,
                    `started_at_epoch_millis` INTEGER NOT NULL,
                    `ended_at_epoch_millis` INTEGER,
                    FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_user_sessions_session_token` ON `user_sessions` (`session_token`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_user_sessions_userId` ON `user_sessions` (`userId`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `user_account_history` (
                    `historyId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `userId` INTEGER NOT NULL,
                    `event_type` TEXT NOT NULL,
                    `summary` TEXT NOT NULL,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_user_account_history_userId` ON `user_account_history` (`userId`)"
            )
        }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `maintenance_categories` (
                    `categoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `category_code` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `sub_types_summary` TEXT NOT NULL,
                    `icon_key` TEXT NOT NULL,
                    `display_order` INTEGER NOT NULL DEFAULT 0,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `created_at_epoch_millis` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_maintenance_categories_category_code` ON `maintenance_categories` (`category_code`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `maintenance_requests` (
                    `requestId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `request_reference` TEXT NOT NULL,
                    `citizen_user_id` INTEGER NOT NULL,
                    `category_id` INTEGER NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `current_status` TEXT NOT NULL DEFAULT 'SUBMITTED',
                    `current_priority` TEXT,
                    `assigned_department_name` TEXT,
                    `assigned_technician_user_id` INTEGER,
                    `assigned_technician_public_label` TEXT,
                    `submitted_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    `closed_at_epoch_millis` INTEGER,
                    FOREIGN KEY(`citizen_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`category_id`) REFERENCES `maintenance_categories`(`categoryId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`assigned_technician_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_maintenance_requests_request_reference` ON `maintenance_requests` (`request_reference`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_requests_citizen_user_id` ON `maintenance_requests` (`citizen_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_requests_category_id` ON `maintenance_requests` (`category_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_requests_assigned_technician_user_id` ON `maintenance_requests` (`assigned_technician_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_requests_current_status` ON `maintenance_requests` (`current_status`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `request_locations` (
                    `locationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `maintenance_request_id` INTEGER NOT NULL,
                    `location_description` TEXT NOT NULL,
                    `street_name` TEXT NOT NULL,
                    `suburb_or_area` TEXT NOT NULL,
                    `municipal_ward` TEXT,
                    `additional_instructions` TEXT,
                    `latitude` REAL,
                    `longitude` REAL,
                    `location_source` TEXT NOT NULL DEFAULT 'MANUAL',
                    `gis_parcel_code` TEXT,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_request_locations_maintenance_request_id` ON `request_locations` (`maintenance_request_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `maintenance_request_attachments` (
                    `attachmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `maintenance_request_id` INTEGER NOT NULL,
                    `uploaded_by_user_id` INTEGER NOT NULL,
                    `file_name` TEXT NOT NULL,
                    `relative_storage_path` TEXT NOT NULL,
                    `mime_type` TEXT NOT NULL,
                    `file_size_bytes` INTEGER NOT NULL,
                    `attachment_stage` TEXT NOT NULL DEFAULT 'CITIZEN_SUBMISSION',
                    `uploaded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_request_attachments_maintenance_request_id` ON `maintenance_request_attachments` (`maintenance_request_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_request_attachments_uploaded_by_user_id` ON `maintenance_request_attachments` (`uploaded_by_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `request_status_history` (
                    `statusHistoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `maintenance_request_id` INTEGER NOT NULL,
                    `previous_status` TEXT,
                    `new_status` TEXT NOT NULL,
                    `changed_by_user_id` INTEGER NOT NULL,
                    `change_reason` TEXT NOT NULL,
                    `is_citizen_visible` INTEGER NOT NULL DEFAULT 1,
                    `changed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`changed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_request_status_history_maintenance_request_id` ON `request_status_history` (`maintenance_request_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_request_status_history_changed_by_user_id` ON `request_status_history` (`changed_by_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `request_priority_history` (
                    `priorityHistoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `maintenance_request_id` INTEGER NOT NULL,
                    `previous_priority` TEXT,
                    `new_priority` TEXT NOT NULL,
                    `changed_by_user_id` INTEGER NOT NULL,
                    `change_reason` TEXT NOT NULL,
                    `changed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`changed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_request_priority_history_maintenance_request_id` ON `request_priority_history` (`maintenance_request_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_request_priority_history_changed_by_user_id` ON `request_priority_history` (`changed_by_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `maintenance_request_comments` (
                    `commentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `maintenance_request_id` INTEGER NOT NULL,
                    `author_user_id` INTEGER NOT NULL,
                    `comment_text` TEXT NOT NULL,
                    `comment_visibility` TEXT NOT NULL DEFAULT 'CITIZEN_PUBLIC',
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`author_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_request_comments_maintenance_request_id` ON `maintenance_request_comments` (`maintenance_request_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_request_comments_author_user_id` ON `maintenance_request_comments` (`author_user_id`)"
            )
        }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `departments` (
                    `departmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `department_code` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `created_at_epoch_millis` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_departments_department_code` ON `departments` (`department_code`)"
            )

            db.execSQL(
                "ALTER TABLE `maintenance_requests` ADD COLUMN `assigned_department_id` INTEGER REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE SET NULL"
            )
            db.execSQL(
                "ALTER TABLE `maintenance_requests` ADD COLUMN `sla_deadline_epoch_millis` INTEGER"
            )
            db.execSQL(
                "ALTER TABLE `maintenance_requests` ADD COLUMN `duplicate_of_request_id` INTEGER REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE SET NULL"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_requests_assigned_department_id` ON `maintenance_requests` (`assigned_department_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_requests_duplicate_of_request_id` ON `maintenance_requests` (`duplicate_of_request_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `employee_profiles` (
                    `employeeProfileId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `userId` INTEGER NOT NULL,
                    `employee_number` TEXT NOT NULL,
                    `department_id` INTEGER,
                    `job_title` TEXT NOT NULL,
                    `employment_status` TEXT NOT NULL DEFAULT 'ACTIVE',
                    `is_field_available` INTEGER NOT NULL DEFAULT 1,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_employee_profiles_userId` ON `employee_profiles` (`userId`)"
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_employee_profiles_employee_number` ON `employee_profiles` (`employee_number`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_employee_profiles_department_id` ON `employee_profiles` (`department_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `employee_skills` (
                    `employeeSkillId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `employee_profile_id` INTEGER NOT NULL,
                    `skill_code` TEXT NOT NULL,
                    `skill_name` TEXT NOT NULL,
                    `category_id` INTEGER,
                    `proficiency_level` TEXT NOT NULL DEFAULT 'INTERMEDIATE',
                    `verified_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`employee_profile_id`) REFERENCES `employee_profiles`(`employeeProfileId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`category_id`) REFERENCES `maintenance_categories`(`categoryId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_employee_skills_employee_profile_id` ON `employee_skills` (`employee_profile_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_employee_skills_category_id` ON `employee_skills` (`category_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `request_reviews` (
                    `reviewId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `maintenance_request_id` INTEGER NOT NULL,
                    `reviewed_by_user_id` INTEGER NOT NULL,
                    `review_decision` TEXT NOT NULL,
                    `citizen_facing_explanation` TEXT,
                    `internal_notes` TEXT,
                    `duplicate_of_request_id` INTEGER,
                    `reviewed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`reviewed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`duplicate_of_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_request_reviews_maintenance_request_id` ON `request_reviews` (`maintenance_request_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_request_reviews_reviewed_by_user_id` ON `request_reviews` (`reviewed_by_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_request_reviews_duplicate_of_request_id` ON `request_reviews` (`duplicate_of_request_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `request_assignments` (
                    `assignmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `maintenance_request_id` INTEGER NOT NULL,
                    `department_id` INTEGER,
                    `technician_user_id` INTEGER NOT NULL,
                    `assigned_by_user_id` INTEGER NOT NULL,
                    `assignment_status` TEXT NOT NULL DEFAULT 'ASSIGNED',
                    `assignment_notes` TEXT,
                    `is_active_assignment` INTEGER NOT NULL DEFAULT 1,
                    `assigned_at_epoch_millis` INTEGER NOT NULL,
                    `acknowledged_at_epoch_millis` INTEGER,
                    `started_at_epoch_millis` INTEGER,
                    `completed_submitted_at_epoch_millis` INTEGER,
                    `ended_at_epoch_millis` INTEGER,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`technician_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`assigned_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_request_assignments_maintenance_request_id` ON `request_assignments` (`maintenance_request_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_request_assignments_department_id` ON `request_assignments` (`department_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_request_assignments_technician_user_id` ON `request_assignments` (`technician_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_request_assignments_assigned_by_user_id` ON `request_assignments` (`assigned_by_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_request_assignments_is_active_assignment` ON `request_assignments` (`is_active_assignment`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `maintenance_updates` (
                    `updateId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `maintenance_request_id` INTEGER NOT NULL,
                    `assignment_id` INTEGER NOT NULL,
                    `updated_by_user_id` INTEGER NOT NULL,
                    `progress_description` TEXT NOT NULL,
                    `work_status` TEXT NOT NULL,
                    `percentage_completed` INTEGER NOT NULL DEFAULT 0,
                    `is_citizen_visible` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`assignment_id`) REFERENCES `request_assignments`(`assignmentId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`updated_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_updates_maintenance_request_id` ON `maintenance_updates` (`maintenance_request_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_updates_assignment_id` ON `maintenance_updates` (`assignment_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_updates_updated_by_user_id` ON `maintenance_updates` (`updated_by_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `maintenance_work_notes` (
                    `workNoteId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `maintenance_request_id` INTEGER NOT NULL,
                    `assignment_id` INTEGER NOT NULL,
                    `author_user_id` INTEGER NOT NULL,
                    `note_category` TEXT NOT NULL,
                    `note_text` TEXT NOT NULL,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`assignment_id`) REFERENCES `request_assignments`(`assignmentId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`author_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_work_notes_maintenance_request_id` ON `maintenance_work_notes` (`maintenance_request_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_work_notes_assignment_id` ON `maintenance_work_notes` (`assignment_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_work_notes_author_user_id` ON `maintenance_work_notes` (`author_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `maintenance_materials` (
                    `materialUsageId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `maintenance_request_id` INTEGER NOT NULL,
                    `assignment_id` INTEGER NOT NULL,
                    `recorded_by_user_id` INTEGER NOT NULL,
                    `material_description` TEXT NOT NULL,
                    `quantity` REAL NOT NULL,
                    `unit_of_measurement` TEXT NOT NULL,
                    `notes` TEXT,
                    `inventory_item_code` TEXT,
                    `recorded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`assignment_id`) REFERENCES `request_assignments`(`assignmentId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_materials_maintenance_request_id` ON `maintenance_materials` (`maintenance_request_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_materials_assignment_id` ON `maintenance_materials` (`assignment_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_materials_recorded_by_user_id` ON `maintenance_materials` (`recorded_by_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `maintenance_evidence` (
                    `evidenceId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `maintenance_request_id` INTEGER NOT NULL,
                    `assignment_id` INTEGER,
                    `uploaded_by_user_id` INTEGER NOT NULL,
                    `evidence_type` TEXT NOT NULL,
                    `file_name` TEXT NOT NULL,
                    `relative_storage_path` TEXT NOT NULL,
                    `mime_type` TEXT NOT NULL,
                    `file_size_bytes` INTEGER NOT NULL,
                    `is_citizen_exposed` INTEGER NOT NULL DEFAULT 0,
                    `uploaded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`assignment_id`) REFERENCES `request_assignments`(`assignmentId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_evidence_maintenance_request_id` ON `maintenance_evidence` (`maintenance_request_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_evidence_assignment_id` ON `maintenance_evidence` (`assignment_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_evidence_uploaded_by_user_id` ON `maintenance_evidence` (`uploaded_by_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `maintenance_completion_checklists` (
                    `checklistItemId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `item_code` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `is_mandatory` INTEGER NOT NULL DEFAULT 1,
                    `display_order` INTEGER NOT NULL DEFAULT 0,
                    `is_active` INTEGER NOT NULL DEFAULT 1
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_maintenance_completion_checklists_item_code` ON `maintenance_completion_checklists` (`item_code`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `maintenance_checklist_responses` (
                    `responseId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `maintenance_request_id` INTEGER NOT NULL,
                    `assignment_id` INTEGER NOT NULL,
                    `checklist_item_id` INTEGER NOT NULL,
                    `submission_round` INTEGER NOT NULL DEFAULT 1,
                    `is_checked` INTEGER NOT NULL,
                    `remarks` TEXT,
                    `responded_by_user_id` INTEGER NOT NULL,
                    `responded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`assignment_id`) REFERENCES `request_assignments`(`assignmentId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`checklist_item_id`) REFERENCES `maintenance_completion_checklists`(`checklistItemId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`responded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_checklist_responses_maintenance_request_id` ON `maintenance_checklist_responses` (`maintenance_request_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_checklist_responses_assignment_id` ON `maintenance_checklist_responses` (`assignment_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_checklist_responses_checklist_item_id` ON `maintenance_checklist_responses` (`checklist_item_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_maintenance_checklist_responses_responded_by_user_id` ON `maintenance_checklist_responses` (`responded_by_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `completion_verifications` (
                    `verificationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `maintenance_request_id` INTEGER NOT NULL,
                    `assignment_id` INTEGER NOT NULL,
                    `submitted_by_user_id` INTEGER NOT NULL,
                    `work_completed_description` TEXT NOT NULL,
                    `work_completion_date_epoch_millis` INTEGER NOT NULL,
                    `outstanding_issues` TEXT,
                    `technician_comments` TEXT,
                    `submitted_at_epoch_millis` INTEGER NOT NULL,
                    `submission_round` INTEGER NOT NULL DEFAULT 1,
                    `verification_status` TEXT NOT NULL DEFAULT 'PENDING_VERIFICATION',
                    `verified_by_user_id` INTEGER,
                    `verification_comments` TEXT,
                    `verified_at_epoch_millis` INTEGER,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`assignment_id`) REFERENCES `request_assignments`(`assignmentId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`submitted_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`verified_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_completion_verifications_maintenance_request_id` ON `completion_verifications` (`maintenance_request_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_completion_verifications_assignment_id` ON `completion_verifications` (`assignment_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_completion_verifications_submitted_by_user_id` ON `completion_verifications` (`submitted_by_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_completion_verifications_verified_by_user_id` ON `completion_verifications` (`verified_by_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `assignment_reassignment_requests` (
                    `reassignmentRequestId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `maintenance_request_id` INTEGER NOT NULL,
                    `assignment_id` INTEGER NOT NULL,
                    `requested_by_user_id` INTEGER NOT NULL,
                    `reason_category` TEXT NOT NULL,
                    `explanation` TEXT NOT NULL,
                    `request_status` TEXT NOT NULL DEFAULT 'PENDING',
                    `reviewed_by_user_id` INTEGER,
                    `review_notes` TEXT,
                    `requested_at_epoch_millis` INTEGER NOT NULL,
                    `reviewed_at_epoch_millis` INTEGER,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`assignment_id`) REFERENCES `request_assignments`(`assignmentId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`requested_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`reviewed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_assignment_reassignment_requests_maintenance_request_id` ON `assignment_reassignment_requests` (`maintenance_request_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_assignment_reassignment_requests_assignment_id` ON `assignment_reassignment_requests` (`assignment_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_assignment_reassignment_requests_requested_by_user_id` ON `assignment_reassignment_requests` (`requested_by_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_assignment_reassignment_requests_reviewed_by_user_id` ON `assignment_reassignment_requests` (`reviewed_by_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `operational_notifications` (
                    `notificationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `recipient_user_id` INTEGER NOT NULL,
                    `maintenance_request_id` INTEGER,
                    `title` TEXT NOT NULL,
                    `message` TEXT NOT NULL,
                    `notification_type` TEXT NOT NULL,
                    `is_read` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`recipient_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_operational_notifications_recipient_user_id` ON `operational_notifications` (`recipient_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_operational_notifications_maintenance_request_id` ON `operational_notifications` (`maintenance_request_id`)"
            )
        }
    }

    val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
}
