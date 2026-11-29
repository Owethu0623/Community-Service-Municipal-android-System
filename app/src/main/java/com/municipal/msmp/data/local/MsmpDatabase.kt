package com.municipal.msmp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.municipal.msmp.data.local.dao.AssignmentReassignmentRequestDao
import com.municipal.msmp.data.local.dao.BookingAvailabilityHoldDao
import com.municipal.msmp.data.local.dao.BookingCancellationDao
import com.municipal.msmp.data.local.dao.CandidateProfileDao
import com.municipal.msmp.data.local.dao.ComplaintsAppealsDao
import com.municipal.msmp.data.local.dao.CompletionVerificationDao
import com.municipal.msmp.data.local.dao.ComplianceRiskPerformanceDao
import com.municipal.msmp.data.local.dao.DepartmentDao
import com.municipal.msmp.data.local.dao.DocumentManagementDao
import com.municipal.msmp.data.local.dao.EmployeeOrgRecordsDao
import com.municipal.msmp.data.local.dao.EmployeeProfileDao
import com.municipal.msmp.data.local.dao.EmployeeSkillDao
import com.municipal.msmp.data.local.dao.FacilityBookingDao
import com.municipal.msmp.data.local.dao.FacilityCategoryDao
import com.municipal.msmp.data.local.dao.FacilityClosureDao
import com.municipal.msmp.data.local.dao.FacilityDao
import com.municipal.msmp.data.local.dao.FinanceDao
import com.municipal.msmp.data.local.dao.FleetDao
import com.municipal.msmp.data.local.dao.GisAssetDao
import com.municipal.msmp.data.local.dao.InterviewDao
import com.municipal.msmp.data.local.dao.InventoryDao
import com.municipal.msmp.data.local.dao.JobApplicationDao
import com.municipal.msmp.data.local.dao.JobTitleDao
import com.municipal.msmp.data.local.dao.JobVacancyDao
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
import com.municipal.msmp.data.local.dao.NotificationCentreDao
import com.municipal.msmp.data.local.dao.OperationalNotificationDao
import com.municipal.msmp.data.local.dao.PermissionDao
import com.municipal.msmp.data.local.dao.ProcurementDao
import com.municipal.msmp.data.local.dao.ProjectDao
import com.municipal.msmp.data.local.dao.RequestAssignmentDao
import com.municipal.msmp.data.local.dao.RequestLocationDao
import com.municipal.msmp.data.local.dao.RequestPriorityHistoryDao
import com.municipal.msmp.data.local.dao.RequestReviewDao
import com.municipal.msmp.data.local.dao.RequestStatusHistoryDao
import com.municipal.msmp.data.local.dao.RoleDao
import com.municipal.msmp.data.local.dao.SystemAdminDao
import com.municipal.msmp.data.local.dao.UserAccountHistoryDao
import com.municipal.msmp.data.local.dao.UserDao
import com.municipal.msmp.data.local.dao.UserRoleDao
import com.municipal.msmp.data.local.dao.UserSessionDao
import com.municipal.msmp.data.local.dao.WorkforceSchedulingDao
import com.municipal.msmp.data.local.entity.AccountStatusHistoryEntity
import com.municipal.msmp.data.local.entity.ApplicantEmploymentHistoryEntity
import com.municipal.msmp.data.local.entity.ApplicantQualificationEntity
import com.municipal.msmp.data.local.entity.ApplicantSkillEntity
import com.municipal.msmp.data.local.entity.AssignmentReassignmentRequestEntity
import com.municipal.msmp.data.local.entity.AuditLogEntity
import com.municipal.msmp.data.local.entity.BookingAvailabilityHoldEntity
import com.municipal.msmp.data.local.entity.BookingCancellationEntity
import com.municipal.msmp.data.local.entity.BookingDocumentEntity
import com.municipal.msmp.data.local.entity.BookingRequirementEntity
import com.municipal.msmp.data.local.entity.BookingRequirementResponseEntity
import com.municipal.msmp.data.local.entity.BookingReviewEntity
import com.municipal.msmp.data.local.entity.BookingStatusHistoryEntity
import com.municipal.msmp.data.local.entity.AppealDecisionEntity
import com.municipal.msmp.data.local.entity.AppealEntity
import com.municipal.msmp.data.local.entity.AppealEvidenceEntity
import com.municipal.msmp.data.local.entity.AssetCategoryEntity
import com.municipal.msmp.data.local.entity.AssetConditionHistoryEntity
import com.municipal.msmp.data.local.entity.AssetInspectionEntity
import com.municipal.msmp.data.local.entity.AssetLocationEntity
import com.municipal.msmp.data.local.entity.AssetMaintenanceHistoryEntity
import com.municipal.msmp.data.local.entity.CandidateEmploymentHistoryEntity
import com.municipal.msmp.data.local.entity.CandidateLicenceEntity
import com.municipal.msmp.data.local.entity.CandidateProfileEntity
import com.municipal.msmp.data.local.entity.CandidateQualificationEntity
import com.municipal.msmp.data.local.entity.CandidateSkillEntity
import com.municipal.msmp.data.local.entity.CitizenProfileEntity
import com.municipal.msmp.data.local.entity.ComplaintAssignmentEntity
import com.municipal.msmp.data.local.entity.ComplaintAttachmentEntity
import com.municipal.msmp.data.local.entity.ComplaintCategoryEntity
import com.municipal.msmp.data.local.entity.ComplaintEntity
import com.municipal.msmp.data.local.entity.ComplaintInvestigationEntity
import com.municipal.msmp.data.local.entity.ComplaintResolutionEntity
import com.municipal.msmp.data.local.entity.ComplaintStatusHistoryEntity
import com.municipal.msmp.data.local.entity.CompletionVerificationEntity
import com.municipal.msmp.data.local.entity.ComplianceEvidenceEntity
import com.municipal.msmp.data.local.entity.ComplianceRequirementEntity
import com.municipal.msmp.data.local.entity.ComplianceReviewEntity
import com.municipal.msmp.data.local.entity.ConsultationResponseEntity
import com.municipal.msmp.data.local.entity.CorrectiveActionEntity
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.DocumentAccessEntity
import com.municipal.msmp.data.local.entity.DocumentCategoryEntity
import com.municipal.msmp.data.local.entity.DocumentEntity
import com.municipal.msmp.data.local.entity.DocumentVersionEntity
import com.municipal.msmp.data.local.entity.EmployeeCertificationEntity
import com.municipal.msmp.data.local.entity.EmployeeAttendanceEntity
import com.municipal.msmp.data.local.entity.EmployeeEmploymentHistoryEntity
import com.municipal.msmp.data.local.entity.EmployeeProfileEntity
import com.municipal.msmp.data.local.entity.EmployeeQualificationEntity
import com.municipal.msmp.data.local.entity.EmployeeSkillEntity
import com.municipal.msmp.data.local.entity.EmployeeTransferEntity
import com.municipal.msmp.data.local.entity.FacilityBookingEntity
import com.municipal.msmp.data.local.entity.FacilityCategoryEntity
import com.municipal.msmp.data.local.entity.FacilityClosureEntity
import com.municipal.msmp.data.local.entity.FacilityEntity
import com.municipal.msmp.data.local.entity.FacilityImageEntity
import com.municipal.msmp.data.local.entity.FacilityOperatingHoursEntity
import com.municipal.msmp.data.local.entity.FacilityRateEntity
import com.municipal.msmp.data.local.entity.FieldTaskAssignmentEntity
import com.municipal.msmp.data.local.entity.FieldTaskEntity
import com.municipal.msmp.data.local.entity.FieldTaskEvidenceEntity
import com.municipal.msmp.data.local.entity.FieldTaskStatusHistoryEntity
import com.municipal.msmp.data.local.entity.FieldTaskUpdateEntity
import com.municipal.msmp.data.local.entity.FinanceAuditEntity
import com.municipal.msmp.data.local.entity.FinancialTransactionEntity
import com.municipal.msmp.data.local.entity.FuelTransactionEntity
import com.municipal.msmp.data.local.entity.GeographicReferenceEntity
import com.municipal.msmp.data.local.entity.GoodsReceiptEntity
import com.municipal.msmp.data.local.entity.GoodsReceiptItemEntity
import com.municipal.msmp.data.local.entity.InterviewEntity
import com.municipal.msmp.data.local.entity.InterviewEvaluationEntity
import com.municipal.msmp.data.local.entity.InventoryAuditEntity
import com.municipal.msmp.data.local.entity.InventoryCategoryEntity
import com.municipal.msmp.data.local.entity.InventoryItemEntity
import com.municipal.msmp.data.local.entity.InventoryLocationEntity
import com.municipal.msmp.data.local.entity.InvoiceCreditNoteEntity
import com.municipal.msmp.data.local.entity.InvoiceEntity
import com.municipal.msmp.data.local.entity.InvoiceLineItemEntity
import com.municipal.msmp.data.local.entity.JobApplicationEntity
import com.municipal.msmp.data.local.entity.JobTitleEntity
import com.municipal.msmp.data.local.entity.JobVacancyEntity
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
import com.municipal.msmp.data.local.entity.MunicipalAssetEntity
import com.municipal.msmp.data.local.entity.MunicipalProjectEntity
import com.municipal.msmp.data.local.entity.MunicipalSuburbEntity
import com.municipal.msmp.data.local.entity.MunicipalWardEntity
import com.municipal.msmp.data.local.entity.NotificationEntity
import com.municipal.msmp.data.local.entity.NotificationPreferenceEntity
import com.municipal.msmp.data.local.entity.NotificationReadStateEntity
import com.municipal.msmp.data.local.entity.OperationalNotificationEntity
import com.municipal.msmp.data.local.entity.PaymentEntity
import com.municipal.msmp.data.local.entity.PaymentProofEntity
import com.municipal.msmp.data.local.entity.PaymentVerificationEntity
import com.municipal.msmp.data.local.entity.PerformanceEvidenceEntity
import com.municipal.msmp.data.local.entity.PerformanceIndicatorEntity
import com.municipal.msmp.data.local.entity.PerformanceResultEntity
import com.municipal.msmp.data.local.entity.PerformanceTargetEntity
import com.municipal.msmp.data.local.entity.PermissionEntity
import com.municipal.msmp.data.local.entity.ProcurementApprovalEntity
import com.municipal.msmp.data.local.entity.ProcurementRequestEntity
import com.municipal.msmp.data.local.entity.ProcurementRequestItemEntity
import com.municipal.msmp.data.local.entity.ProcurementStatusHistoryEntity
import com.municipal.msmp.data.local.entity.ProjectActivityEntity
import com.municipal.msmp.data.local.entity.ProjectAssignmentEntity
import com.municipal.msmp.data.local.entity.ProjectAttachmentEntity
import com.municipal.msmp.data.local.entity.ProjectBudgetEntity
import com.municipal.msmp.data.local.entity.ProjectExpenditureEntity
import com.municipal.msmp.data.local.entity.ProjectMilestoneEntity
import com.municipal.msmp.data.local.entity.ProjectPhaseEntity
import com.municipal.msmp.data.local.entity.ProjectProgressUpdateEntity
import com.municipal.msmp.data.local.entity.ProjectRiskEntity
import com.municipal.msmp.data.local.entity.PublicAnnouncementEntity
import com.municipal.msmp.data.local.entity.PublicConsultationEntity
import com.municipal.msmp.data.local.entity.PurchaseOrderEntity
import com.municipal.msmp.data.local.entity.PurchaseOrderItemEntity
import com.municipal.msmp.data.local.entity.QuotationEvaluationEntity
import com.municipal.msmp.data.local.entity.QuotationItemEntity
import com.municipal.msmp.data.local.entity.RecruitmentDocumentEntity
import com.municipal.msmp.data.local.entity.RecruitmentStatusHistoryEntity
import com.municipal.msmp.data.local.entity.RefundRequestEntity
import com.municipal.msmp.data.local.entity.ReportingRelationshipEntity
import com.municipal.msmp.data.local.entity.RequestAssignmentEntity
import com.municipal.msmp.data.local.entity.RequestLocationEntity
import com.municipal.msmp.data.local.entity.RequestPriorityHistoryEntity
import com.municipal.msmp.data.local.entity.RequestReviewEntity
import com.municipal.msmp.data.local.entity.RequestStatusHistoryEntity
import com.municipal.msmp.data.local.entity.RiskEntity
import com.municipal.msmp.data.local.entity.RiskMitigationEntity
import com.municipal.msmp.data.local.entity.RiskReviewEntity
import com.municipal.msmp.data.local.entity.RoleEntity
import com.municipal.msmp.data.local.entity.RolePermissionEntity
import com.municipal.msmp.data.local.entity.SecurityEventEntity
import com.municipal.msmp.data.local.entity.ShiftAssignmentEntity
import com.municipal.msmp.data.local.entity.ShortlistingEntity
import com.municipal.msmp.data.local.entity.StockApprovalEntity
import com.municipal.msmp.data.local.entity.StockMovementEntity
import com.municipal.msmp.data.local.entity.StockReorderLevelEntity
import com.municipal.msmp.data.local.entity.StockRequestEntity
import com.municipal.msmp.data.local.entity.StockRequestItemEntity
import com.municipal.msmp.data.local.entity.StockSupplierLinkEntity
import com.municipal.msmp.data.local.entity.SupplierDocumentEntity
import com.municipal.msmp.data.local.entity.SupplierEntity
import com.municipal.msmp.data.local.entity.SupplierQuotationEntity
import com.municipal.msmp.data.local.entity.SystemSettingEntity
import com.municipal.msmp.data.local.entity.UserAccountHistoryEntity
import com.municipal.msmp.data.local.entity.UserEntity
import com.municipal.msmp.data.local.entity.UserRoleEntity
import com.municipal.msmp.data.local.entity.UserRoleHistoryEntity
import com.municipal.msmp.data.local.entity.UserSessionEntity
import com.municipal.msmp.data.local.entity.VehicleAssignmentEntity
import com.municipal.msmp.data.local.entity.VehicleDocumentEntity
import com.municipal.msmp.data.local.entity.VehicleDriverEntity
import com.municipal.msmp.data.local.entity.VehicleEntity
import com.municipal.msmp.data.local.entity.VehicleMaintenanceEntity
import com.municipal.msmp.data.local.entity.VehicleServiceEntity
import com.municipal.msmp.data.local.entity.VehicleStatusHistoryEntity
import com.municipal.msmp.data.local.entity.VehicleTripEntity
import com.municipal.msmp.data.local.entity.WorkShiftEntity
import com.municipal.msmp.data.local.entity.WorkforceAvailabilityEntity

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
        OperationalNotificationEntity::class,
        FacilityCategoryEntity::class,
        FacilityEntity::class,
        FacilityImageEntity::class,
        FacilityOperatingHoursEntity::class,
        FacilityClosureEntity::class,
        FacilityRateEntity::class,
        BookingRequirementEntity::class,
        FacilityBookingEntity::class,
        BookingRequirementResponseEntity::class,
        BookingDocumentEntity::class,
        BookingStatusHistoryEntity::class,
        BookingReviewEntity::class,
        BookingAvailabilityHoldEntity::class,
        BookingCancellationEntity::class,
        JobVacancyEntity::class,
        JobApplicationEntity::class,
        ApplicantQualificationEntity::class,
        ApplicantEmploymentHistoryEntity::class,
        ApplicantSkillEntity::class,
        RecruitmentDocumentEntity::class,
        ShortlistingEntity::class,
        InterviewEntity::class,
        InterviewEvaluationEntity::class,
        RecruitmentStatusHistoryEntity::class,
        JobTitleEntity::class,
        EmployeeEmploymentHistoryEntity::class,
        EmployeeQualificationEntity::class,
        EmployeeCertificationEntity::class,
        EmployeeTransferEntity::class,
        ReportingRelationshipEntity::class,
        InvoiceEntity::class,
        InvoiceLineItemEntity::class,
        PaymentEntity::class,
        PaymentProofEntity::class,
        PaymentVerificationEntity::class,
        RefundRequestEntity::class,
        FinancialTransactionEntity::class,
        FinanceAuditEntity::class,
        NotificationEntity::class,
        NotificationPreferenceEntity::class,
        NotificationReadStateEntity::class,
        DocumentCategoryEntity::class,
        DocumentEntity::class,
        DocumentVersionEntity::class,
        DocumentAccessEntity::class,
        ComplaintCategoryEntity::class,
        ComplaintEntity::class,
        ComplaintAttachmentEntity::class,
        ComplaintAssignmentEntity::class,
        ComplaintStatusHistoryEntity::class,
        ComplaintInvestigationEntity::class,
        ComplaintResolutionEntity::class,
        AppealEntity::class,
        AppealEvidenceEntity::class,
        AppealDecisionEntity::class,
        PublicAnnouncementEntity::class,
        PublicConsultationEntity::class,
        ConsultationResponseEntity::class,
        MunicipalWardEntity::class,
        MunicipalSuburbEntity::class,
        GeographicReferenceEntity::class,
        AssetCategoryEntity::class,
        MunicipalAssetEntity::class,
        AssetLocationEntity::class,
        AssetInspectionEntity::class,
        AssetConditionHistoryEntity::class,
        AssetMaintenanceHistoryEntity::class,
        VehicleDriverEntity::class,
        VehicleEntity::class,
        VehicleAssignmentEntity::class,
        VehicleTripEntity::class,
        VehicleMaintenanceEntity::class,
        VehicleServiceEntity::class,
        FuelTransactionEntity::class,
        VehicleDocumentEntity::class,
        VehicleStatusHistoryEntity::class,
        InventoryCategoryEntity::class,
        InventoryLocationEntity::class,
        InventoryItemEntity::class,
        StockMovementEntity::class,
        StockRequestEntity::class,
        StockRequestItemEntity::class,
        StockApprovalEntity::class,
        StockReorderLevelEntity::class,
        StockSupplierLinkEntity::class,
        InventoryAuditEntity::class,
        MunicipalProjectEntity::class,
        ProjectPhaseEntity::class,
        ProjectActivityEntity::class,
        ProjectMilestoneEntity::class,
        ProjectProgressUpdateEntity::class,
        ProjectRiskEntity::class,
        ProjectBudgetEntity::class,
        ProjectExpenditureEntity::class,
        ProjectAttachmentEntity::class,
        ProjectAssignmentEntity::class,
        SupplierEntity::class,
        SupplierDocumentEntity::class,
        ProcurementRequestEntity::class,
        ProcurementRequestItemEntity::class,
        ProcurementApprovalEntity::class,
        SupplierQuotationEntity::class,
        QuotationItemEntity::class,
        QuotationEvaluationEntity::class,
        PurchaseOrderEntity::class,
        PurchaseOrderItemEntity::class,
        GoodsReceiptEntity::class,
        GoodsReceiptItemEntity::class,
        ProcurementStatusHistoryEntity::class,
        ComplianceRequirementEntity::class,
        ComplianceEvidenceEntity::class,
        ComplianceReviewEntity::class,
        RiskEntity::class,
        RiskMitigationEntity::class,
        RiskReviewEntity::class,
        CorrectiveActionEntity::class,
        PerformanceIndicatorEntity::class,
        PerformanceTargetEntity::class,
        PerformanceResultEntity::class,
        PerformanceEvidenceEntity::class,
        WorkShiftEntity::class,
        ShiftAssignmentEntity::class,
        EmployeeAttendanceEntity::class,
        WorkforceAvailabilityEntity::class,
        FieldTaskEntity::class,
        FieldTaskAssignmentEntity::class,
        FieldTaskUpdateEntity::class,
        FieldTaskEvidenceEntity::class,
        FieldTaskStatusHistoryEntity::class,
        AuditLogEntity::class,
        SecurityEventEntity::class,
        RolePermissionEntity::class,
        UserRoleHistoryEntity::class,
        AccountStatusHistoryEntity::class,
        SystemSettingEntity::class,
        CandidateProfileEntity::class,
        CandidateQualificationEntity::class,
        CandidateEmploymentHistoryEntity::class,
        CandidateSkillEntity::class,
        CandidateLicenceEntity::class,
        InvoiceCreditNoteEntity::class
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
    abstract fun facilityCategoryDao(): FacilityCategoryDao
    abstract fun facilityDao(): FacilityDao
    abstract fun facilityClosureDao(): FacilityClosureDao
    abstract fun facilityBookingDao(): FacilityBookingDao
    abstract fun bookingAvailabilityHoldDao(): BookingAvailabilityHoldDao
    abstract fun bookingCancellationDao(): BookingCancellationDao
    abstract fun jobVacancyDao(): JobVacancyDao
    abstract fun jobApplicationDao(): JobApplicationDao
    abstract fun interviewDao(): InterviewDao
    abstract fun jobTitleDao(): JobTitleDao
    abstract fun employeeOrgRecordsDao(): EmployeeOrgRecordsDao
    abstract fun financeDao(): FinanceDao
    abstract fun notificationCentreDao(): NotificationCentreDao
    abstract fun documentManagementDao(): DocumentManagementDao
    abstract fun complaintsAppealsDao(): ComplaintsAppealsDao
    abstract fun gisAssetDao(): GisAssetDao
    abstract fun fleetDao(): FleetDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun projectDao(): ProjectDao
    abstract fun procurementDao(): ProcurementDao
    abstract fun complianceRiskPerformanceDao(): ComplianceRiskPerformanceDao
    abstract fun workforceSchedulingDao(): WorkforceSchedulingDao
    abstract fun systemAdminDao(): SystemAdminDao
    abstract fun candidateProfileDao(): CandidateProfileDao

    companion object {
        const val DATABASE_VERSION = 19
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

    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `facility_categories` (
                    `categoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `category_code` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `icon_key` TEXT NOT NULL,
                    `display_order` INTEGER NOT NULL DEFAULT 0,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_facility_categories_category_code` ON `facility_categories` (`category_code`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `facilities` (
                    `facilityId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `facility_code` TEXT NOT NULL,
                    `category_id` INTEGER NOT NULL,
                    `name` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `physical_address` TEXT NOT NULL,
                    `suburb_or_area` TEXT NOT NULL,
                    `municipal_ward` TEXT,
                    `capacity` INTEGER NOT NULL,
                    `features_summary` TEXT NOT NULL,
                    `availability_status` TEXT NOT NULL DEFAULT 'AVAILABLE',
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 1,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`category_id`) REFERENCES `facility_categories`(`categoryId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_facilities_facility_code` ON `facilities` (`facility_code`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_facilities_category_id` ON `facilities` (`category_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_facilities_is_active` ON `facilities` (`is_active`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_facilities_availability_status` ON `facilities` (`availability_status`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `facility_images` (
                    `imageId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `facility_id` INTEGER NOT NULL,
                    `image_title` TEXT NOT NULL,
                    `image_caption` TEXT NOT NULL,
                    `relative_storage_path` TEXT,
                    `placeholder_key` TEXT NOT NULL,
                    `display_order` INTEGER NOT NULL DEFAULT 0,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 1,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`facility_id`) REFERENCES `facilities`(`facilityId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_facility_images_facility_id` ON `facility_images` (`facility_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `facility_operating_hours` (
                    `operatingHoursId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `facility_id` INTEGER NOT NULL,
                    `day_of_week` INTEGER NOT NULL,
                    `is_closed` INTEGER NOT NULL DEFAULT 0,
                    `open_time_minutes` INTEGER NOT NULL,
                    `close_time_minutes` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`facility_id`) REFERENCES `facilities`(`facilityId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_facility_operating_hours_facility_id_day_of_week` ON `facility_operating_hours` (`facility_id`, `day_of_week`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_facility_operating_hours_facility_id` ON `facility_operating_hours` (`facility_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `facility_closures` (
                    `closureId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `facility_id` INTEGER NOT NULL,
                    `closure_type` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `reason` TEXT NOT NULL,
                    `start_date_epoch_day` INTEGER NOT NULL,
                    `end_date_epoch_day` INTEGER NOT NULL,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `created_by_user_id` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`facility_id`) REFERENCES `facilities`(`facilityId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_facility_closures_facility_id` ON `facility_closures` (`facility_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_facility_closures_created_by_user_id` ON `facility_closures` (`created_by_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_facility_closures_start_date_epoch_day_end_date_epoch_day` ON `facility_closures` (`start_date_epoch_day`, `end_date_epoch_day`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `facility_rates` (
                    `rateId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `facility_id` INTEGER NOT NULL,
                    `rate_name` TEXT NOT NULL,
                    `rate_type` TEXT NOT NULL,
                    `amount_cents` INTEGER NOT NULL,
                    `currency_code` TEXT NOT NULL DEFAULT 'ZAR',
                    `notes` TEXT,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 1,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`facility_id`) REFERENCES `facilities`(`facilityId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_facility_rates_facility_id` ON `facility_rates` (`facility_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `booking_requirements` (
                    `requirementId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `facility_id` INTEGER NOT NULL,
                    `requirement_code` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `is_mandatory` INTEGER NOT NULL DEFAULT 1,
                    `requires_document_upload` INTEGER NOT NULL DEFAULT 0,
                    `display_order` INTEGER NOT NULL DEFAULT 0,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`facility_id`) REFERENCES `facilities`(`facilityId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_requirements_facility_id` ON `booking_requirements` (`facility_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `facility_bookings` (
                    `bookingId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `booking_reference` TEXT NOT NULL,
                    `facility_id` INTEGER NOT NULL,
                    `facility_name_snapshot` TEXT NOT NULL,
                    `facility_address_snapshot` TEXT NOT NULL,
                    `rate_summary_snapshot` TEXT NOT NULL,
                    `estimated_fee_cents` INTEGER NOT NULL DEFAULT 0,
                    `citizen_user_id` INTEGER NOT NULL,
                    `applicant_name` TEXT NOT NULL,
                    `contact_number` TEXT NOT NULL,
                    `email_address` TEXT NOT NULL,
                    `booking_date_epoch_day` INTEGER NOT NULL,
                    `start_time_minutes` INTEGER NOT NULL,
                    `end_time_minutes` INTEGER NOT NULL,
                    `event_type` TEXT NOT NULL,
                    `event_description` TEXT NOT NULL,
                    `estimated_attendees` INTEGER NOT NULL,
                    `additional_requirements` TEXT,
                    `special_arrangements` TEXT,
                    `application_status` TEXT NOT NULL DEFAULT 'SUBMITTED',
                    `payment_status` TEXT NOT NULL DEFAULT 'NOT_INVOICED',
                    `confirmation_status` TEXT NOT NULL DEFAULT 'NOT_CONFIRMED',
                    `invoice_reference_demo` TEXT,
                    `invoice_issued_at_epoch_millis` INTEGER,
                    `payment_verified_by_finance_demo` INTEGER NOT NULL DEFAULT 0,
                    `officer_feedback` TEXT,
                    `submitted_at_epoch_millis` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`facility_id`) REFERENCES `facilities`(`facilityId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`citizen_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_facility_bookings_booking_reference` ON `facility_bookings` (`booking_reference`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_facility_bookings_facility_id` ON `facility_bookings` (`facility_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_facility_bookings_citizen_user_id` ON `facility_bookings` (`citizen_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_facility_bookings_booking_date_epoch_day` ON `facility_bookings` (`booking_date_epoch_day`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_facility_bookings_application_status` ON `facility_bookings` (`application_status`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_facility_bookings_confirmation_status` ON `facility_bookings` (`confirmation_status`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `booking_requirement_responses` (
                    `responseId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `booking_id` INTEGER NOT NULL,
                    `requirement_id` INTEGER NOT NULL,
                    `requirement_title_snapshot` TEXT NOT NULL,
                    `is_acknowledged` INTEGER NOT NULL DEFAULT 0,
                    `applicant_notes` TEXT,
                    `responded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`booking_id`) REFERENCES `facility_bookings`(`bookingId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`requirement_id`) REFERENCES `booking_requirements`(`requirementId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_requirement_responses_booking_id` ON `booking_requirement_responses` (`booking_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_requirement_responses_requirement_id` ON `booking_requirement_responses` (`requirement_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `booking_documents` (
                    `documentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `booking_id` INTEGER NOT NULL,
                    `uploaded_by_user_id` INTEGER NOT NULL,
                    `document_type` TEXT NOT NULL,
                    `file_name` TEXT NOT NULL,
                    `relative_storage_path` TEXT NOT NULL,
                    `mime_type` TEXT NOT NULL,
                    `file_size_bytes` INTEGER NOT NULL,
                    `notes` TEXT,
                    `uploaded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`booking_id`) REFERENCES `facility_bookings`(`bookingId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_documents_booking_id` ON `booking_documents` (`booking_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_documents_uploaded_by_user_id` ON `booking_documents` (`uploaded_by_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `booking_status_history` (
                    `historyId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `booking_id` INTEGER NOT NULL,
                    `previous_status` TEXT,
                    `new_status` TEXT NOT NULL,
                    `changed_by_user_id` INTEGER NOT NULL,
                    `change_reason` TEXT NOT NULL,
                    `is_citizen_visible` INTEGER NOT NULL DEFAULT 1,
                    `changed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`booking_id`) REFERENCES `facility_bookings`(`bookingId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`changed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_status_history_booking_id` ON `booking_status_history` (`booking_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_status_history_changed_by_user_id` ON `booking_status_history` (`changed_by_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `booking_reviews` (
                    `reviewId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `booking_id` INTEGER NOT NULL,
                    `reviewed_by_user_id` INTEGER NOT NULL,
                    `review_decision` TEXT NOT NULL,
                    `citizen_feedback` TEXT,
                    `internal_comments` TEXT,
                    `reviewed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`booking_id`) REFERENCES `facility_bookings`(`bookingId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`reviewed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_reviews_booking_id` ON `booking_reviews` (`booking_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_reviews_reviewed_by_user_id` ON `booking_reviews` (`reviewed_by_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `booking_availability_holds` (
                    `holdId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `facility_id` INTEGER NOT NULL,
                    `booking_id` INTEGER,
                    `created_by_user_id` INTEGER NOT NULL,
                    `hold_date_epoch_day` INTEGER NOT NULL,
                    `start_time_minutes` INTEGER NOT NULL,
                    `end_time_minutes` INTEGER NOT NULL,
                    `reason` TEXT NOT NULL,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `expires_at_epoch_millis` INTEGER NOT NULL,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`facility_id`) REFERENCES `facilities`(`facilityId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`booking_id`) REFERENCES `facility_bookings`(`bookingId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_availability_holds_facility_id` ON `booking_availability_holds` (`facility_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_availability_holds_booking_id` ON `booking_availability_holds` (`booking_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_availability_holds_created_by_user_id` ON `booking_availability_holds` (`created_by_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_availability_holds_hold_date_epoch_day` ON `booking_availability_holds` (`hold_date_epoch_day`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `booking_cancellations` (
                    `cancellationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `booking_id` INTEGER NOT NULL,
                    `requested_by_user_id` INTEGER NOT NULL,
                    `request_type` TEXT NOT NULL,
                    `reason` TEXT NOT NULL,
                    `previous_date_epoch_day` INTEGER NOT NULL,
                    `previous_start_time_minutes` INTEGER NOT NULL,
                    `previous_end_time_minutes` INTEGER NOT NULL,
                    `requested_date_epoch_day` INTEGER,
                    `requested_start_time_minutes` INTEGER,
                    `requested_end_time_minutes` INTEGER,
                    `review_decision` TEXT NOT NULL DEFAULT 'PENDING',
                    `refund_status_label` TEXT NOT NULL DEFAULT 'NONE',
                    `officer_user_id` INTEGER,
                    `decision_notes` TEXT,
                    `requested_at_epoch_millis` INTEGER NOT NULL,
                    `decision_at_epoch_millis` INTEGER,
                    FOREIGN KEY(`booking_id`) REFERENCES `facility_bookings`(`bookingId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`requested_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`officer_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_cancellations_booking_id` ON `booking_cancellations` (`booking_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_cancellations_requested_by_user_id` ON `booking_cancellations` (`requested_by_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_booking_cancellations_officer_user_id` ON `booking_cancellations` (`officer_user_id`)"
            )
        }
    }

    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `job_vacancies` (
                    `vacancyId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `vacancy_reference` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `department_id` INTEGER NOT NULL,
                    `department_name_snapshot` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `responsibilities` TEXT NOT NULL,
                    `required_qualifications` TEXT NOT NULL,
                    `experience_requirements` TEXT NOT NULL,
                    `employment_type` TEXT NOT NULL,
                    `salary_min_cents` INTEGER,
                    `salary_max_cents` INTEGER,
                    `is_salary_disclosed` INTEGER NOT NULL DEFAULT 0,
                    `opening_date_epoch_day` INTEGER NOT NULL,
                    `closing_date_epoch_day` INTEGER NOT NULL,
                    `required_documents_summary` TEXT NOT NULL,
                    `vacancy_status` TEXT NOT NULL DEFAULT 'DRAFT',
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_by_user_id` INTEGER,
                    `published_at_epoch_millis` INTEGER,
                    `closed_at_epoch_millis` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_job_vacancies_vacancy_reference` ON `job_vacancies` (`vacancy_reference`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_job_vacancies_department_id` ON `job_vacancies` (`department_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_job_vacancies_created_by_user_id` ON `job_vacancies` (`created_by_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_job_vacancies_vacancy_status` ON `job_vacancies` (`vacancy_status`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_job_vacancies_closing_date_epoch_day` ON `job_vacancies` (`closing_date_epoch_day`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `job_applications` (
                    `applicationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `application_reference` TEXT NOT NULL,
                    `vacancy_id` INTEGER NOT NULL,
                    `vacancy_reference_snapshot` TEXT NOT NULL,
                    `vacancy_title_snapshot` TEXT NOT NULL,
                    `department_name_snapshot` TEXT NOT NULL,
                    `applicant_user_id` INTEGER NOT NULL,
                    `applicant_full_name` TEXT NOT NULL,
                    `email_address` TEXT NOT NULL,
                    `phone_number` TEXT NOT NULL,
                    `national_id_number` TEXT,
                    `residential_address` TEXT NOT NULL,
                    `motivation_summary` TEXT NOT NULL,
                    `application_status` TEXT NOT NULL DEFAULT 'DRAFT',
                    `allow_resubmission` INTEGER NOT NULL DEFAULT 0,
                    `internal_hr_notes` TEXT,
                    `applicant_feedback` TEXT,
                    `submitted_at_epoch_millis` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`vacancy_id`) REFERENCES `job_vacancies`(`vacancyId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`applicant_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_job_applications_application_reference` ON `job_applications` (`application_reference`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_job_applications_vacancy_id` ON `job_applications` (`vacancy_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_job_applications_applicant_user_id` ON `job_applications` (`applicant_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_job_applications_application_status` ON `job_applications` (`application_status`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_job_applications_vacancy_id_applicant_user_id` ON `job_applications` (`vacancy_id`, `applicant_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `applicant_qualifications` (
                    `qualificationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `application_id` INTEGER NOT NULL,
                    `qualification_title` TEXT NOT NULL,
                    `institution_name` TEXT NOT NULL,
                    `nqf_or_level` TEXT NOT NULL,
                    `completion_year` TEXT NOT NULL,
                    `is_completed` INTEGER NOT NULL DEFAULT 1,
                    FOREIGN KEY(`application_id`) REFERENCES `job_applications`(`applicationId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_applicant_qualifications_application_id` ON `applicant_qualifications` (`application_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `applicant_employment_history` (
                    `employmentHistoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `application_id` INTEGER NOT NULL,
                    `employer_name` TEXT NOT NULL,
                    `job_title` TEXT NOT NULL,
                    `start_date_label` TEXT NOT NULL,
                    `end_date_label` TEXT NOT NULL,
                    `is_current_role` INTEGER NOT NULL DEFAULT 0,
                    `key_duties` TEXT NOT NULL,
                    FOREIGN KEY(`application_id`) REFERENCES `job_applications`(`applicationId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_applicant_employment_history_application_id` ON `applicant_employment_history` (`application_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `applicant_skills` (
                    `skillId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `application_id` INTEGER NOT NULL,
                    `skill_name` TEXT NOT NULL,
                    `proficiency_level` TEXT NOT NULL DEFAULT 'INTERMEDIATE',
                    `years_experience` INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY(`application_id`) REFERENCES `job_applications`(`applicationId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_applicant_skills_application_id` ON `applicant_skills` (`application_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `recruitment_documents` (
                    `documentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `application_id` INTEGER NOT NULL,
                    `uploaded_by_user_id` INTEGER NOT NULL,
                    `document_type` TEXT NOT NULL,
                    `file_name` TEXT NOT NULL,
                    `relative_storage_path` TEXT NOT NULL,
                    `mime_type` TEXT NOT NULL,
                    `file_size_bytes` INTEGER NOT NULL,
                    `notes` TEXT,
                    `uploaded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`application_id`) REFERENCES `job_applications`(`applicationId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_recruitment_documents_application_id` ON `recruitment_documents` (`application_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_recruitment_documents_uploaded_by_user_id` ON `recruitment_documents` (`uploaded_by_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `shortlistings` (
                    `shortlistingId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `application_id` INTEGER NOT NULL,
                    `reviewed_by_user_id` INTEGER NOT NULL,
                    `shortlist_decision` TEXT NOT NULL,
                    `screening_score` INTEGER,
                    `internal_rationale` TEXT NOT NULL,
                    `reviewed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`application_id`) REFERENCES `job_applications`(`applicationId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`reviewed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_shortlistings_application_id` ON `shortlistings` (`application_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_shortlistings_reviewed_by_user_id` ON `shortlistings` (`reviewed_by_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `interviews` (
                    `interviewId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `application_id` INTEGER NOT NULL,
                    `scheduled_by_user_id` INTEGER NOT NULL,
                    `interview_round` INTEGER NOT NULL DEFAULT 1,
                    `interview_date_epoch_day` INTEGER NOT NULL,
                    `start_time_minutes` INTEGER NOT NULL,
                    `end_time_minutes` INTEGER NOT NULL,
                    `interview_mode` TEXT NOT NULL,
                    `location_or_link` TEXT NOT NULL,
                    `panel_members_summary` TEXT NOT NULL,
                    `interview_status` TEXT NOT NULL DEFAULT 'SCHEDULED',
                    `applicant_instructions` TEXT,
                    `internal_prep_notes` TEXT,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`application_id`) REFERENCES `job_applications`(`applicationId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`scheduled_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_interviews_application_id` ON `interviews` (`application_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_interviews_scheduled_by_user_id` ON `interviews` (`scheduled_by_user_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_interviews_interview_date_epoch_day` ON `interviews` (`interview_date_epoch_day`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_interviews_interview_status` ON `interviews` (`interview_status`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `interview_evaluations` (
                    `evaluationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `interview_id` INTEGER NOT NULL,
                    `application_id` INTEGER NOT NULL,
                    `evaluator_user_id` INTEGER NOT NULL,
                    `technical_score` INTEGER NOT NULL,
                    `communication_score` INTEGER NOT NULL,
                    `overall_score` INTEGER NOT NULL,
                    `recommendation` TEXT NOT NULL,
                    `evaluation_notes` TEXT NOT NULL,
                    `recorded_decision` TEXT,
                    `evaluated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`interview_id`) REFERENCES `interviews`(`interviewId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`application_id`) REFERENCES `job_applications`(`applicationId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`evaluator_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_interview_evaluations_interview_id` ON `interview_evaluations` (`interview_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_interview_evaluations_application_id` ON `interview_evaluations` (`application_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_interview_evaluations_evaluator_user_id` ON `interview_evaluations` (`evaluator_user_id`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `recruitment_status_history` (
                    `historyId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `application_id` INTEGER NOT NULL,
                    `previous_status` TEXT,
                    `new_status` TEXT NOT NULL,
                    `changed_by_user_id` INTEGER NOT NULL,
                    `change_reason` TEXT NOT NULL,
                    `is_applicant_visible` INTEGER NOT NULL DEFAULT 1,
                    `changed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`application_id`) REFERENCES `job_applications`(`applicationId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`changed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_recruitment_status_history_application_id` ON `recruitment_status_history` (`application_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_recruitment_status_history_changed_by_user_id` ON `recruitment_status_history` (`changed_by_user_id`)"
            )
        }
    }

    val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // 1. Extend departments table non-destructively
            db.execSQL("ALTER TABLE `departments` ADD COLUMN `parent_department_id` INTEGER")
            db.execSQL("ALTER TABLE `departments` ADD COLUMN `head_employee_profile_id` INTEGER")
            db.execSQL("ALTER TABLE `departments` ADD COLUMN `office_location` TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE `departments` ADD COLUMN `contact_email` TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE `departments` ADD COLUMN `is_demonstration_data` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE `departments` ADD COLUMN `updated_at_epoch_millis` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_departments_parent_department_id` ON `departments` (`parent_department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_departments_head_employee_profile_id` ON `departments` (`head_employee_profile_id`)")

            // 2. Safely rebuild employee_profiles to allow optional userId links while preserving all rows and employee_skills
            db.execSQL("CREATE TEMP TABLE `_backup_employee_skills` AS SELECT * FROM `employee_skills`")
            db.execSQL("DROP TABLE IF EXISTS `employee_skills`")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `employee_profiles_new` (
                    `employeeProfileId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `userId` INTEGER,
                    `employee_number` TEXT NOT NULL,
                    `first_name` TEXT NOT NULL DEFAULT '',
                    `last_name` TEXT NOT NULL DEFAULT '',
                    `full_name` TEXT NOT NULL DEFAULT '',
                    `email` TEXT NOT NULL DEFAULT '',
                    `phone_number` TEXT NOT NULL DEFAULT '',
                    `department_id` INTEGER,
                    `job_title_id` INTEGER,
                    `job_title` TEXT NOT NULL,
                    `employment_type` TEXT NOT NULL DEFAULT 'FULL_TIME',
                    `start_date_epoch_day` INTEGER NOT NULL DEFAULT 0,
                    `employment_status` TEXT NOT NULL DEFAULT 'ACTIVE',
                    `supervisor_employee_id` INTEGER,
                    `work_location` TEXT NOT NULL DEFAULT '',
                    `is_field_available` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`supervisor_employee_id`) REFERENCES `employee_profiles`(`employeeProfileId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO `employee_profiles_new` (
                    `employeeProfileId`, `userId`, `employee_number`,
                    `first_name`, `last_name`, `full_name`, `email`, `phone_number`,
                    `department_id`, `job_title_id`, `job_title`,
                    `employment_type`, `start_date_epoch_day`, `employment_status`,
                    `supervisor_employee_id`, `work_location`, `is_field_available`,
                    `is_demonstration_data`, `created_at_epoch_millis`, `updated_at_epoch_millis`
                )
                SELECT
                    ep.`employeeProfileId`,
                    ep.`userId`,
                    ep.`employee_number`,
                    COALESCE(u.`first_name`, ''),
                    COALESCE(u.`last_name`, ''),
                    COALESCE(u.`full_name`, ''),
                    COALESCE(u.`email`, ''),
                    COALESCE(u.`phone_number`, ''),
                    ep.`department_id`,
                    NULL,
                    ep.`job_title`,
                    'FULL_TIME',
                    (ep.`created_at_epoch_millis` / 86400000),
                    ep.`employment_status`,
                    NULL,
                    '',
                    ep.`is_field_available`,
                    0,
                    ep.`created_at_epoch_millis`,
                    ep.`updated_at_epoch_millis`
                FROM `employee_profiles` ep
                LEFT JOIN `users` u ON ep.`userId` = u.`userId`
                """.trimIndent()
            )
            db.execSQL("DROP TABLE `employee_profiles`")
            db.execSQL("ALTER TABLE `employee_profiles_new` RENAME TO `employee_profiles`")
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_employee_profiles_userId` ON `employee_profiles` (`userId`)")
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_employee_profiles_employee_number` ON `employee_profiles` (`employee_number`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_profiles_department_id` ON `employee_profiles` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_profiles_supervisor_employee_id` ON `employee_profiles` (`supervisor_employee_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_profiles_job_title_id` ON `employee_profiles` (`job_title_id`)")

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
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_skills_employee_profile_id` ON `employee_skills` (`employee_profile_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_skills_category_id` ON `employee_skills` (`category_id`)")
            db.execSQL(
                """
                INSERT INTO `employee_skills` (
                    `employeeSkillId`, `employee_profile_id`, `skill_code`, `skill_name`,
                    `category_id`, `proficiency_level`, `verified_at_epoch_millis`
                )
                SELECT
                    `employeeSkillId`, `employee_profile_id`, `skill_code`, `skill_name`,
                    `category_id`, `proficiency_level`, `verified_at_epoch_millis`
                FROM `_backup_employee_skills`
                """.trimIndent()
            )
            db.execSQL("DROP TABLE `_backup_employee_skills`")

            // 3. Create new Batch 8 organisational & employee management tables
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `job_titles` (
                    `jobTitleId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `title_code` TEXT NOT NULL,
                    `title_name` TEXT NOT NULL,
                    `department_id` INTEGER,
                    `grade_level` TEXT NOT NULL DEFAULT '',
                    `default_role_code` TEXT,
                    `description` TEXT NOT NULL DEFAULT '',
                    `is_management_role` INTEGER NOT NULL DEFAULT 0,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_job_titles_title_code` ON `job_titles` (`title_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_job_titles_department_id` ON `job_titles` (`department_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `employee_employment_history` (
                    `historyId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `employee_profile_id` INTEGER NOT NULL,
                    `event_type` TEXT NOT NULL,
                    `department_id` INTEGER,
                    `department_name_snapshot` TEXT NOT NULL,
                    `job_title_snapshot` TEXT NOT NULL,
                    `employment_type_snapshot` TEXT NOT NULL,
                    `employment_status_snapshot` TEXT NOT NULL,
                    `work_location_snapshot` TEXT NOT NULL,
                    `effective_date_epoch_day` INTEGER NOT NULL,
                    `end_date_epoch_day` INTEGER,
                    `recorded_by_user_id` INTEGER,
                    `notes` TEXT,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`employee_profile_id`) REFERENCES `employee_profiles`(`employeeProfileId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_employment_history_employee_profile_id` ON `employee_employment_history` (`employee_profile_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_employment_history_department_id` ON `employee_employment_history` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_employment_history_recorded_by_user_id` ON `employee_employment_history` (`recorded_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `employee_qualifications` (
                    `qualificationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `employee_profile_id` INTEGER NOT NULL,
                    `qualification_title` TEXT NOT NULL,
                    `institution_name` TEXT NOT NULL,
                    `nqf_or_level` TEXT NOT NULL,
                    `field_of_study` TEXT NOT NULL,
                    `completion_year` TEXT NOT NULL,
                    `is_verified` INTEGER NOT NULL DEFAULT 0,
                    `verified_by_user_id` INTEGER,
                    `recorded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`employee_profile_id`) REFERENCES `employee_profiles`(`employeeProfileId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`verified_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_qualifications_employee_profile_id` ON `employee_qualifications` (`employee_profile_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_qualifications_verified_by_user_id` ON `employee_qualifications` (`verified_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `employee_certifications` (
                    `certificationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `employee_profile_id` INTEGER NOT NULL,
                    `certification_name` TEXT NOT NULL,
                    `issuing_authority` TEXT NOT NULL,
                    `certificate_number` TEXT,
                    `issued_date_epoch_day` INTEGER,
                    `expiry_date_epoch_day` INTEGER,
                    `certification_status` TEXT NOT NULL DEFAULT 'ACTIVE',
                    `recorded_by_user_id` INTEGER,
                    `recorded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`employee_profile_id`) REFERENCES `employee_profiles`(`employeeProfileId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_certifications_employee_profile_id` ON `employee_certifications` (`employee_profile_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_certifications_recorded_by_user_id` ON `employee_certifications` (`recorded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_certifications_certification_status` ON `employee_certifications` (`certification_status`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `employee_transfers` (
                    `transferId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `transfer_reference` TEXT NOT NULL,
                    `employee_profile_id` INTEGER NOT NULL,
                    `action_type` TEXT NOT NULL,
                    `from_department_id` INTEGER,
                    `from_department_name` TEXT,
                    `to_department_id` INTEGER,
                    `to_department_name` TEXT,
                    `from_job_title` TEXT NOT NULL,
                    `to_job_title` TEXT NOT NULL,
                    `from_work_location` TEXT,
                    `to_work_location` TEXT,
                    `effective_date_epoch_day` INTEGER NOT NULL,
                    `reason` TEXT NOT NULL,
                    `approved_by_user_id` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`employee_profile_id`) REFERENCES `employee_profiles`(`employeeProfileId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`from_department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`to_department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`approved_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_employee_transfers_transfer_reference` ON `employee_transfers` (`transfer_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_transfers_employee_profile_id` ON `employee_transfers` (`employee_profile_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_transfers_from_department_id` ON `employee_transfers` (`from_department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_transfers_to_department_id` ON `employee_transfers` (`to_department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_transfers_approved_by_user_id` ON `employee_transfers` (`approved_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `reporting_relationships` (
                    `relationshipId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `employee_profile_id` INTEGER NOT NULL,
                    `supervisor_employee_profile_id` INTEGER NOT NULL,
                    `department_id` INTEGER,
                    `relationship_type` TEXT NOT NULL DEFAULT 'DIRECT',
                    `effective_date_epoch_day` INTEGER NOT NULL,
                    `end_date_epoch_day` INTEGER,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `assigned_by_user_id` INTEGER,
                    `notes` TEXT,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`employee_profile_id`) REFERENCES `employee_profiles`(`employeeProfileId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`supervisor_employee_profile_id`) REFERENCES `employee_profiles`(`employeeProfileId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`assigned_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_reporting_relationships_employee_profile_id` ON `reporting_relationships` (`employee_profile_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_reporting_relationships_supervisor_employee_profile_id` ON `reporting_relationships` (`supervisor_employee_profile_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_reporting_relationships_department_id` ON `reporting_relationships` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_reporting_relationships_assigned_by_user_id` ON `reporting_relationships` (`assigned_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_reporting_relationships_is_active` ON `reporting_relationships` (`is_active`)")
        }
    }

    val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `invoices` (
                    `invoiceId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `invoice_number` TEXT NOT NULL,
                    `citizen_user_id` INTEGER NOT NULL,
                    `customer_name_snapshot` TEXT NOT NULL,
                    `customer_email_snapshot` TEXT NOT NULL,
                    `customer_phone_snapshot` TEXT NOT NULL,
                    `booking_id` INTEGER,
                    `service_type` TEXT NOT NULL DEFAULT 'FACILITY_BOOKING',
                    `service_reference` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `notes` TEXT,
                    `issue_date_epoch_day` INTEGER NOT NULL,
                    `due_date_epoch_day` INTEGER NOT NULL,
                    `subtotal_cents` INTEGER NOT NULL DEFAULT 0,
                    `charges_cents` INTEGER NOT NULL DEFAULT 0,
                    `total_cents` INTEGER NOT NULL DEFAULT 0,
                    `paid_verified_cents` INTEGER NOT NULL DEFAULT 0,
                    `overpayment_cents` INTEGER NOT NULL DEFAULT 0,
                    `outstanding_balance_cents` INTEGER NOT NULL DEFAULT 0,
                    `currency_code` TEXT NOT NULL DEFAULT 'ZAR',
                    `status` TEXT NOT NULL DEFAULT 'DRAFT',
                    `cancellation_reason` TEXT,
                    `cancelled_by_user_id` INTEGER,
                    `cancelled_at_epoch_millis` INTEGER,
                    `issued_by_user_id` INTEGER,
                    `issued_at_epoch_millis` INTEGER,
                    `created_by_user_id` INTEGER NOT NULL,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`citizen_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`booking_id`) REFERENCES `facility_bookings`(`bookingId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`issued_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`cancelled_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_invoices_invoice_number` ON `invoices` (`invoice_number`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoices_citizen_user_id` ON `invoices` (`citizen_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoices_booking_id` ON `invoices` (`booking_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoices_created_by_user_id` ON `invoices` (`created_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoices_issued_by_user_id` ON `invoices` (`issued_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoices_cancelled_by_user_id` ON `invoices` (`cancelled_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoices_status` ON `invoices` (`status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoices_due_date_epoch_day` ON `invoices` (`due_date_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `invoice_line_items` (
                    `lineItemId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `invoice_id` INTEGER NOT NULL,
                    `description` TEXT NOT NULL,
                    `item_type` TEXT NOT NULL DEFAULT 'BASE_FEE',
                    `quantity` INTEGER NOT NULL DEFAULT 1,
                    `unit_price_cents` INTEGER NOT NULL DEFAULT 0,
                    `line_total_cents` INTEGER NOT NULL DEFAULT 0,
                    `display_order` INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY(`invoice_id`) REFERENCES `invoices`(`invoiceId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoice_line_items_invoice_id` ON `invoice_line_items` (`invoice_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `payments` (
                    `paymentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `payment_reference` TEXT NOT NULL,
                    `invoice_id` INTEGER NOT NULL,
                    `booking_id` INTEGER,
                    `payer_user_id` INTEGER NOT NULL,
                    `recorded_by_user_id` INTEGER NOT NULL,
                    `amount_cents` INTEGER NOT NULL,
                    `payment_date_epoch_day` INTEGER NOT NULL,
                    `payment_method` TEXT NOT NULL DEFAULT 'EFT_BANK_TRANSFER',
                    `verification_status` TEXT NOT NULL DEFAULT 'PENDING_VERIFICATION',
                    `is_underpayment` INTEGER NOT NULL DEFAULT 0,
                    `is_overpayment` INTEGER NOT NULL DEFAULT 0,
                    `overpayment_cents` INTEGER NOT NULL DEFAULT 0,
                    `notes` TEXT,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `recorded_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`invoice_id`) REFERENCES `invoices`(`invoiceId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`booking_id`) REFERENCES `facility_bookings`(`bookingId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`payer_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_payments_payment_reference` ON `payments` (`payment_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_invoice_id` ON `payments` (`invoice_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_booking_id` ON `payments` (`booking_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_payer_user_id` ON `payments` (`payer_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_recorded_by_user_id` ON `payments` (`recorded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_verification_status` ON `payments` (`verification_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_payment_date_epoch_day` ON `payments` (`payment_date_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `payment_proofs` (
                    `proofId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `payment_id` INTEGER NOT NULL,
                    `uploaded_by_user_id` INTEGER NOT NULL,
                    `file_name` TEXT NOT NULL,
                    `relative_storage_path` TEXT NOT NULL,
                    `mime_type` TEXT NOT NULL,
                    `file_size_bytes` INTEGER NOT NULL,
                    `notes` TEXT,
                    `uploaded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`payment_id`) REFERENCES `payments`(`paymentId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payment_proofs_payment_id` ON `payment_proofs` (`payment_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payment_proofs_uploaded_by_user_id` ON `payment_proofs` (`uploaded_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `payment_verifications` (
                    `verificationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `payment_id` INTEGER NOT NULL,
                    `invoice_id` INTEGER NOT NULL,
                    `verified_by_user_id` INTEGER NOT NULL,
                    `decision` TEXT NOT NULL,
                    `reason` TEXT NOT NULL,
                    `verified_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`payment_id`) REFERENCES `payments`(`paymentId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`invoice_id`) REFERENCES `invoices`(`invoiceId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`verified_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payment_verifications_payment_id` ON `payment_verifications` (`payment_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payment_verifications_invoice_id` ON `payment_verifications` (`invoice_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payment_verifications_verified_by_user_id` ON `payment_verifications` (`verified_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `refund_requests` (
                    `refundRequestId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `refund_reference` TEXT NOT NULL,
                    `payment_id` INTEGER NOT NULL,
                    `invoice_id` INTEGER NOT NULL,
                    `booking_id` INTEGER,
                    `requested_by_user_id` INTEGER NOT NULL,
                    `reason` TEXT NOT NULL,
                    `amount_cents` INTEGER NOT NULL,
                    `refund_status` TEXT NOT NULL DEFAULT 'REQUESTED',
                    `reviewed_by_user_id` INTEGER,
                    `review_notes` TEXT,
                    `processing_reference` TEXT,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `requested_at_epoch_millis` INTEGER NOT NULL,
                    `reviewed_at_epoch_millis` INTEGER,
                    `processed_at_epoch_millis` INTEGER,
                    FOREIGN KEY(`payment_id`) REFERENCES `payments`(`paymentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`invoice_id`) REFERENCES `invoices`(`invoiceId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`booking_id`) REFERENCES `facility_bookings`(`bookingId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`requested_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`reviewed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_refund_requests_refund_reference` ON `refund_requests` (`refund_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_refund_requests_payment_id` ON `refund_requests` (`payment_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_refund_requests_invoice_id` ON `refund_requests` (`invoice_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_refund_requests_booking_id` ON `refund_requests` (`booking_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_refund_requests_requested_by_user_id` ON `refund_requests` (`requested_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_refund_requests_reviewed_by_user_id` ON `refund_requests` (`reviewed_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_refund_requests_refund_status` ON `refund_requests` (`refund_status`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `financial_transactions` (
                    `transactionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `transaction_reference` TEXT NOT NULL,
                    `invoice_id` INTEGER NOT NULL,
                    `payment_id` INTEGER,
                    `refund_request_id` INTEGER,
                    `entry_type` TEXT NOT NULL,
                    `debit_credit` TEXT NOT NULL,
                    `amount_cents` INTEGER NOT NULL,
                    `description` TEXT NOT NULL,
                    `recorded_by_user_id` INTEGER NOT NULL,
                    `occurred_at_epoch_day` INTEGER NOT NULL,
                    `occurred_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`invoice_id`) REFERENCES `invoices`(`invoiceId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`payment_id`) REFERENCES `payments`(`paymentId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`refund_request_id`) REFERENCES `refund_requests`(`refundRequestId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_financial_transactions_transaction_reference` ON `financial_transactions` (`transaction_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_financial_transactions_invoice_id` ON `financial_transactions` (`invoice_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_financial_transactions_payment_id` ON `financial_transactions` (`payment_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_financial_transactions_refund_request_id` ON `financial_transactions` (`refund_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_financial_transactions_recorded_by_user_id` ON `financial_transactions` (`recorded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_financial_transactions_occurred_at_epoch_day` ON `financial_transactions` (`occurred_at_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `finance_audit_logs` (
                    `auditId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `entity_type` TEXT NOT NULL,
                    `entity_id` INTEGER NOT NULL,
                    `action` TEXT NOT NULL,
                    `actor_user_id` INTEGER,
                    `actor_role_code` TEXT,
                    `summary` TEXT NOT NULL,
                    `details` TEXT,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`actor_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_finance_audit_logs_entity_type_entity_id` ON `finance_audit_logs` (`entity_type`, `entity_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_finance_audit_logs_actor_user_id` ON `finance_audit_logs` (`actor_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_finance_audit_logs_created_at_epoch_millis` ON `finance_audit_logs` (`created_at_epoch_millis`)")
        }
    }

    val MIGRATION_8_9 = object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `notifications` (
                    `notificationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `recipient_user_id` INTEGER NOT NULL,
                    `category_code` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `message` TEXT NOT NULL,
                    `priority` TEXT NOT NULL DEFAULT 'NORMAL',
                    `related_entity_type` TEXT,
                    `related_entity_id` INTEGER,
                    `action_label` TEXT,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`recipient_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_notifications_recipient_user_id` ON `notifications` (`recipient_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_notifications_category_code` ON `notifications` (`category_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_notifications_created_at_epoch_millis` ON `notifications` (`created_at_epoch_millis`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `notification_preferences` (
                    `preferenceId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `user_id` INTEGER NOT NULL,
                    `category_code` TEXT NOT NULL,
                    `in_app_enabled` INTEGER NOT NULL DEFAULT 1,
                    `digest_summary_enabled` INTEGER NOT NULL DEFAULT 0,
                    `urgent_only` INTEGER NOT NULL DEFAULT 0,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_notification_preferences_user_id` ON `notification_preferences` (`user_id`)")
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_notification_preferences_user_id_category_code` ON `notification_preferences` (`user_id`, `category_code`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `notification_read_states` (
                    `readStateId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `notification_id` INTEGER NOT NULL,
                    `user_id` INTEGER NOT NULL,
                    `is_read` INTEGER NOT NULL DEFAULT 0,
                    `read_at_epoch_millis` INTEGER,
                    `is_archived` INTEGER NOT NULL DEFAULT 0,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`notification_id`) REFERENCES `notifications`(`notificationId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_notification_read_states_user_id` ON `notification_read_states` (`user_id`)")
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_notification_read_states_notification_id_user_id` ON `notification_read_states` (`notification_id`, `user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `document_categories` (
                    `categoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `category_code` TEXT NOT NULL,
                    `display_name` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `default_confidentiality` TEXT NOT NULL DEFAULT 'ROLE_RESTRICTED',
                    `allowed_roles_csv` TEXT NOT NULL,
                    `citizen_upload_allowed` INTEGER NOT NULL DEFAULT 0,
                    `display_order` INTEGER NOT NULL DEFAULT 0,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `created_at_epoch_millis` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_document_categories_category_code` ON `document_categories` (`category_code`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `documents` (
                    `documentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `document_reference` TEXT NOT NULL,
                    `owner_user_id` INTEGER NOT NULL,
                    `category_id` INTEGER NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `confidentiality_level` TEXT NOT NULL DEFAULT 'CONFIDENTIAL_OWNER_ONLY',
                    `linked_entity_type` TEXT,
                    `linked_entity_id` INTEGER,
                    `current_version_number` INTEGER NOT NULL DEFAULT 1,
                    `is_archived` INTEGER NOT NULL DEFAULT 0,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`owner_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`category_id`) REFERENCES `document_categories`(`categoryId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_documents_document_reference` ON `documents` (`document_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_documents_owner_user_id` ON `documents` (`owner_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_documents_category_id` ON `documents` (`category_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_documents_updated_at_epoch_millis` ON `documents` (`updated_at_epoch_millis`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `document_versions` (
                    `versionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `document_id` INTEGER NOT NULL,
                    `version_number` INTEGER NOT NULL,
                    `file_name` TEXT NOT NULL,
                    `relative_storage_path` TEXT NOT NULL,
                    `mime_type` TEXT NOT NULL,
                    `file_size_bytes` INTEGER NOT NULL,
                    `uploaded_by_user_id` INTEGER NOT NULL,
                    `change_notes` TEXT,
                    `uploaded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`document_id`) REFERENCES `documents`(`documentId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_document_versions_document_id_version_number` ON `document_versions` (`document_id`, `version_number`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_document_versions_uploaded_by_user_id` ON `document_versions` (`uploaded_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `document_access_controls` (
                    `accessId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `document_id` INTEGER NOT NULL,
                    `grantee_user_id` INTEGER,
                    `grantee_role_code` TEXT,
                    `access_level` TEXT NOT NULL DEFAULT 'VIEW',
                    `granted_by_user_id` INTEGER NOT NULL,
                    `notes` TEXT,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `granted_at_epoch_millis` INTEGER NOT NULL,
                    `revoked_at_epoch_millis` INTEGER,
                    FOREIGN KEY(`document_id`) REFERENCES `documents`(`documentId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`grantee_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`granted_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_document_access_controls_document_id` ON `document_access_controls` (`document_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_document_access_controls_grantee_user_id` ON `document_access_controls` (`grantee_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_document_access_controls_grantee_role_code` ON `document_access_controls` (`grantee_role_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_document_access_controls_granted_by_user_id` ON `document_access_controls` (`granted_by_user_id`)")
        }
    }

    val MIGRATION_9_10 = object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `complaint_categories` (
                    `categoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `category_code` TEXT NOT NULL,
                    `display_name` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `default_department_code` TEXT,
                    `display_order` INTEGER NOT NULL DEFAULT 0,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `created_at_epoch_millis` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_complaint_categories_category_code` ON `complaint_categories` (`category_code`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `complaints` (
                    `complaintId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `complaint_reference` TEXT NOT NULL,
                    `citizen_user_id` INTEGER NOT NULL,
                    `category_id` INTEGER NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `related_reference` TEXT,
                    `related_entity_type` TEXT,
                    `related_entity_id` INTEGER,
                    `location_description` TEXT NOT NULL,
                    `municipal_ward` TEXT,
                    `current_status` TEXT NOT NULL DEFAULT 'SUBMITTED',
                    `assigned_department_id` INTEGER,
                    `assigned_officer_user_id` INTEGER,
                    `is_escalated` INTEGER NOT NULL DEFAULT 0,
                    `escalation_reason` TEXT,
                    `information_request_prompt` TEXT,
                    `citizen_reply_text` TEXT,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `submitted_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    `closed_at_epoch_millis` INTEGER,
                    FOREIGN KEY(`citizen_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`category_id`) REFERENCES `complaint_categories`(`categoryId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`assigned_department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`assigned_officer_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_complaints_complaint_reference` ON `complaints` (`complaint_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaints_citizen_user_id` ON `complaints` (`citizen_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaints_category_id` ON `complaints` (`category_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaints_current_status` ON `complaints` (`current_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaints_assigned_department_id` ON `complaints` (`assigned_department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaints_assigned_officer_user_id` ON `complaints` (`assigned_officer_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `complaint_attachments` (
                    `attachmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `complaint_id` INTEGER NOT NULL,
                    `uploaded_by_user_id` INTEGER NOT NULL,
                    `file_name` TEXT NOT NULL,
                    `relative_storage_path` TEXT NOT NULL,
                    `mime_type` TEXT NOT NULL,
                    `file_size_bytes` INTEGER NOT NULL,
                    `attachment_stage` TEXT NOT NULL DEFAULT 'INITIAL_SUBMISSION',
                    `notes` TEXT,
                    `uploaded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`complaint_id`) REFERENCES `complaints`(`complaintId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaint_attachments_complaint_id` ON `complaint_attachments` (`complaint_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaint_attachments_uploaded_by_user_id` ON `complaint_attachments` (`uploaded_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `complaint_assignments` (
                    `assignmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `complaint_id` INTEGER NOT NULL,
                    `department_id` INTEGER NOT NULL,
                    `assigned_officer_user_id` INTEGER,
                    `assigned_by_user_id` INTEGER NOT NULL,
                    `assignment_reason` TEXT NOT NULL,
                    `is_current` INTEGER NOT NULL DEFAULT 1,
                    `assigned_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`complaint_id`) REFERENCES `complaints`(`complaintId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`assigned_officer_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`assigned_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaint_assignments_complaint_id` ON `complaint_assignments` (`complaint_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaint_assignments_department_id` ON `complaint_assignments` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaint_assignments_assigned_officer_user_id` ON `complaint_assignments` (`assigned_officer_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaint_assignments_assigned_by_user_id` ON `complaint_assignments` (`assigned_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `complaint_status_history` (
                    `statusHistoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `complaint_id` INTEGER NOT NULL,
                    `previous_status` TEXT,
                    `new_status` TEXT NOT NULL,
                    `changed_by_user_id` INTEGER NOT NULL,
                    `reason` TEXT NOT NULL,
                    `is_citizen_visible` INTEGER NOT NULL DEFAULT 1,
                    `changed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`complaint_id`) REFERENCES `complaints`(`complaintId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`changed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaint_status_history_complaint_id` ON `complaint_status_history` (`complaint_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaint_status_history_changed_by_user_id` ON `complaint_status_history` (`changed_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `complaint_investigations` (
                    `investigationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `complaint_id` INTEGER NOT NULL,
                    `investigator_user_id` INTEGER NOT NULL,
                    `finding_summary` TEXT NOT NULL,
                    `internal_notes` TEXT NOT NULL,
                    `evidence_reviewed_summary` TEXT,
                    `recommended_action` TEXT,
                    `is_private` INTEGER NOT NULL DEFAULT 1,
                    `recorded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`complaint_id`) REFERENCES `complaints`(`complaintId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`investigator_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaint_investigations_complaint_id` ON `complaint_investigations` (`complaint_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaint_investigations_investigator_user_id` ON `complaint_investigations` (`investigator_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `complaint_resolutions` (
                    `resolutionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `complaint_id` INTEGER NOT NULL,
                    `resolved_by_user_id` INTEGER NOT NULL,
                    `outcome_status` TEXT NOT NULL,
                    `resolution_summary` TEXT NOT NULL,
                    `reason` TEXT NOT NULL,
                    `corrective_action` TEXT,
                    `is_appealable` INTEGER NOT NULL DEFAULT 1,
                    `resolved_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`complaint_id`) REFERENCES `complaints`(`complaintId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`resolved_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_complaint_resolutions_complaint_id` ON `complaint_resolutions` (`complaint_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaint_resolutions_resolved_by_user_id` ON `complaint_resolutions` (`resolved_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `appeals` (
                    `appealId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `appeal_reference` TEXT NOT NULL,
                    `appellant_user_id` INTEGER NOT NULL,
                    `source_module` TEXT NOT NULL,
                    `source_record_id` INTEGER NOT NULL,
                    `source_reference` TEXT NOT NULL,
                    `original_decision` TEXT NOT NULL,
                    `original_decision_summary` TEXT NOT NULL,
                    `appeal_reason` TEXT NOT NULL,
                    `requested_outcome` TEXT NOT NULL,
                    `current_status` TEXT NOT NULL DEFAULT 'SUBMITTED',
                    `assigned_reviewer_user_id` INTEGER,
                    `final_outcome` TEXT,
                    `final_outcome_reason` TEXT,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `submitted_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    `closed_at_epoch_millis` INTEGER,
                    FOREIGN KEY(`appellant_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`assigned_reviewer_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_appeals_appeal_reference` ON `appeals` (`appeal_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_appeals_appellant_user_id` ON `appeals` (`appellant_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_appeals_assigned_reviewer_user_id` ON `appeals` (`assigned_reviewer_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_appeals_current_status` ON `appeals` (`current_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_appeals_source_module_source_record_id` ON `appeals` (`source_module`, `source_record_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `appeal_evidence` (
                    `evidenceId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `appeal_id` INTEGER NOT NULL,
                    `uploaded_by_user_id` INTEGER NOT NULL,
                    `file_name` TEXT NOT NULL,
                    `relative_storage_path` TEXT NOT NULL,
                    `mime_type` TEXT NOT NULL,
                    `file_size_bytes` INTEGER NOT NULL,
                    `notes` TEXT,
                    `uploaded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`appeal_id`) REFERENCES `appeals`(`appealId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_appeal_evidence_appeal_id` ON `appeal_evidence` (`appeal_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_appeal_evidence_uploaded_by_user_id` ON `appeal_evidence` (`uploaded_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `appeal_decisions` (
                    `decisionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `appeal_id` INTEGER NOT NULL,
                    `reviewer_user_id` INTEGER NOT NULL,
                    `previous_status` TEXT,
                    `new_status` TEXT NOT NULL,
                    `decision_outcome` TEXT NOT NULL,
                    `decision_reason` TEXT NOT NULL,
                    `remedial_instructions` TEXT,
                    `is_citizen_visible` INTEGER NOT NULL DEFAULT 1,
                    `decided_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`appeal_id`) REFERENCES `appeals`(`appealId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`reviewer_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_appeal_decisions_appeal_id` ON `appeal_decisions` (`appeal_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_appeal_decisions_reviewer_user_id` ON `appeal_decisions` (`reviewer_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `public_announcements` (
                    `announcementId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `announcement_code` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `summary` TEXT NOT NULL,
                    `body` TEXT NOT NULL,
                    `category` TEXT NOT NULL,
                    `department_name` TEXT NOT NULL,
                    `published_date_label` TEXT NOT NULL,
                    `published_by_user_id` INTEGER,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`published_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_public_announcements_announcement_code` ON `public_announcements` (`announcement_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_public_announcements_published_by_user_id` ON `public_announcements` (`published_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_public_announcements_is_active` ON `public_announcements` (`is_active`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `public_consultations` (
                    `consultationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `consultation_reference` TEXT NOT NULL,
                    `participation_type` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `summary` TEXT NOT NULL,
                    `full_details` TEXT NOT NULL,
                    `department_name` TEXT NOT NULL,
                    `ward_or_scope` TEXT NOT NULL,
                    `meeting_schedule_label` TEXT,
                    `status` TEXT NOT NULL DEFAULT 'OPEN',
                    `allow_citizen_responses` INTEGER NOT NULL DEFAULT 1,
                    `opens_at_epoch_day` INTEGER NOT NULL,
                    `closes_at_epoch_day` INTEGER NOT NULL,
                    `created_by_user_id` INTEGER,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_public_consultations_consultation_reference` ON `public_consultations` (`consultation_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_public_consultations_participation_type` ON `public_consultations` (`participation_type`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_public_consultations_status` ON `public_consultations` (`status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_public_consultations_created_by_user_id` ON `public_consultations` (`created_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `consultation_responses` (
                    `responseId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `consultation_id` INTEGER NOT NULL,
                    `respondent_user_id` INTEGER NOT NULL,
                    `stance_or_rating` TEXT NOT NULL,
                    `subject` TEXT NOT NULL,
                    `response_text` TEXT NOT NULL,
                    `ward_label` TEXT,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `submitted_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`consultation_id`) REFERENCES `public_consultations`(`consultationId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`respondent_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_consultation_responses_consultation_id` ON `consultation_responses` (`consultation_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_consultation_responses_respondent_user_id` ON `consultation_responses` (`respondent_user_id`)")
        }
    }

    val MIGRATION_10_11 = object : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `municipal_wards` (
                    `wardId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `ward_code` TEXT NOT NULL,
                    `ward_name` TEXT NOT NULL,
                    `councillor_office_label` TEXT,
                    `center_latitude` REAL,
                    `center_longitude` REAL,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 1,
                    `created_at_epoch_millis` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_municipal_wards_ward_code` ON `municipal_wards` (`ward_code`)")
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_municipal_wards_ward_name` ON `municipal_wards` (`ward_name`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_wards_is_active` ON `municipal_wards` (`is_active`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `municipal_suburbs` (
                    `suburbId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `suburb_code` TEXT NOT NULL,
                    `ward_id` INTEGER NOT NULL,
                    `suburb_name` TEXT NOT NULL,
                    `postal_code` TEXT,
                    `zone_type` TEXT NOT NULL DEFAULT 'URBAN_MIXED',
                    `center_latitude` REAL,
                    `center_longitude` REAL,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 1,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`ward_id`) REFERENCES `municipal_wards`(`wardId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_municipal_suburbs_suburb_code` ON `municipal_suburbs` (`suburb_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_suburbs_ward_id` ON `municipal_suburbs` (`ward_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_suburbs_suburb_name` ON `municipal_suburbs` (`suburb_name`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_suburbs_is_active` ON `municipal_suburbs` (`is_active`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `geographic_references` (
                    `geoRefId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `reference_code` TEXT NOT NULL,
                    `entity_type` TEXT NOT NULL,
                    `entity_id` INTEGER NOT NULL,
                    `gis_parcel_code` TEXT,
                    `ward_name` TEXT,
                    `suburb_name` TEXT,
                    `street_address` TEXT,
                    `landmark` TEXT,
                    `latitude` REAL,
                    `longitude` REAL,
                    `coordinate_source` TEXT NOT NULL DEFAULT 'MANUAL',
                    `map_sdk_ready` INTEGER NOT NULL DEFAULT 0,
                    `notes` TEXT,
                    `updated_at_epoch_millis` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_geographic_references_reference_code` ON `geographic_references` (`reference_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_geographic_references_entity_type_entity_id` ON `geographic_references` (`entity_type`, `entity_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_geographic_references_ward_name` ON `geographic_references` (`ward_name`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_geographic_references_suburb_name` ON `geographic_references` (`suburb_name`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `asset_categories` (
                    `categoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `category_code` TEXT NOT NULL,
                    `display_name` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `default_department_code` TEXT,
                    `map_layer_key` TEXT NOT NULL,
                    `display_order` INTEGER NOT NULL DEFAULT 0,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `created_at_epoch_millis` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_asset_categories_category_code` ON `asset_categories` (`category_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_categories_is_active` ON `asset_categories` (`is_active`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `municipal_assets` (
                    `assetId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `asset_number` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `category_id` INTEGER NOT NULL,
                    `responsible_department_id` INTEGER NOT NULL,
                    `linked_facility_id` INTEGER,
                    `acquisition_or_install_date_epoch_day` INTEGER NOT NULL,
                    `estimated_useful_life_years` INTEGER,
                    `condition_rating` TEXT NOT NULL DEFAULT 'GOOD',
                    `operational_status` TEXT NOT NULL DEFAULT 'OPERATIONAL',
                    `is_damaged` INTEGER NOT NULL DEFAULT 0,
                    `damage_summary` TEXT,
                    `last_inspection_at_epoch_millis` INTEGER,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_by_user_id` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`category_id`) REFERENCES `asset_categories`(`categoryId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`responsible_department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`linked_facility_id`) REFERENCES `facilities`(`facilityId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_municipal_assets_asset_number` ON `municipal_assets` (`asset_number`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_assets_category_id` ON `municipal_assets` (`category_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_assets_responsible_department_id` ON `municipal_assets` (`responsible_department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_assets_linked_facility_id` ON `municipal_assets` (`linked_facility_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_assets_created_by_user_id` ON `municipal_assets` (`created_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_assets_condition_rating` ON `municipal_assets` (`condition_rating`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_assets_operational_status` ON `municipal_assets` (`operational_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_assets_is_damaged` ON `municipal_assets` (`is_damaged`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `asset_locations` (
                    `assetLocationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `asset_id` INTEGER NOT NULL,
                    `ward_id` INTEGER,
                    `suburb_id` INTEGER,
                    `ward_name` TEXT NOT NULL,
                    `suburb_name` TEXT NOT NULL,
                    `street_address` TEXT NOT NULL,
                    `landmark` TEXT,
                    `location_description` TEXT NOT NULL,
                    `latitude` REAL,
                    `longitude` REAL,
                    `location_source` TEXT NOT NULL DEFAULT 'MANUAL',
                    `gis_parcel_code` TEXT,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`asset_id`) REFERENCES `municipal_assets`(`assetId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`ward_id`) REFERENCES `municipal_wards`(`wardId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`suburb_id`) REFERENCES `municipal_suburbs`(`suburbId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_asset_locations_asset_id` ON `asset_locations` (`asset_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_locations_ward_id` ON `asset_locations` (`ward_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_locations_suburb_id` ON `asset_locations` (`suburb_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_locations_ward_name` ON `asset_locations` (`ward_name`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_locations_suburb_name` ON `asset_locations` (`suburb_name`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `asset_inspections` (
                    `inspectionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `asset_id` INTEGER NOT NULL,
                    `inspector_user_id` INTEGER NOT NULL,
                    `inspection_type` TEXT NOT NULL DEFAULT 'ROUTINE',
                    `recorded_condition` TEXT NOT NULL,
                    `recorded_operational_status` TEXT NOT NULL,
                    `damage_reported` INTEGER NOT NULL DEFAULT 0,
                    `findings_summary` TEXT NOT NULL,
                    `recommended_action` TEXT,
                    `latitude_at_inspection` REAL,
                    `longitude_at_inspection` REAL,
                    `inspected_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`asset_id`) REFERENCES `municipal_assets`(`assetId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`inspector_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_inspections_asset_id` ON `asset_inspections` (`asset_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_inspections_inspector_user_id` ON `asset_inspections` (`inspector_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_inspections_inspected_at_epoch_millis` ON `asset_inspections` (`inspected_at_epoch_millis`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `asset_condition_history` (
                    `historyId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `asset_id` INTEGER NOT NULL,
                    `previous_condition` TEXT,
                    `new_condition` TEXT NOT NULL,
                    `previous_operational_status` TEXT,
                    `new_operational_status` TEXT NOT NULL,
                    `changed_by_user_id` INTEGER,
                    `change_source` TEXT NOT NULL,
                    `reason` TEXT NOT NULL,
                    `changed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`asset_id`) REFERENCES `municipal_assets`(`assetId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`changed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_condition_history_asset_id` ON `asset_condition_history` (`asset_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_condition_history_changed_by_user_id` ON `asset_condition_history` (`changed_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_condition_history_changed_at_epoch_millis` ON `asset_condition_history` (`changed_at_epoch_millis`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `asset_maintenance_history` (
                    `maintenanceHistoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `asset_id` INTEGER NOT NULL,
                    `linked_maintenance_request_id` INTEGER,
                    `maintenance_type` TEXT NOT NULL DEFAULT 'CORRECTIVE',
                    `work_summary` TEXT NOT NULL,
                    `work_performed_notes` TEXT NOT NULL,
                    `cost_cents` INTEGER,
                    `recorded_by_user_id` INTEGER,
                    `performed_at_epoch_millis` INTEGER NOT NULL,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`asset_id`) REFERENCES `municipal_assets`(`assetId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`linked_maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_maintenance_history_asset_id` ON `asset_maintenance_history` (`asset_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_maintenance_history_linked_maintenance_request_id` ON `asset_maintenance_history` (`linked_maintenance_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_maintenance_history_recorded_by_user_id` ON `asset_maintenance_history` (`recorded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_asset_maintenance_history_performed_at_epoch_millis` ON `asset_maintenance_history` (`performed_at_epoch_millis`)")
        }
    }

    val MIGRATION_11_12 = object : Migration(11, 12) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `vehicle_drivers` (
                    `driverId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `employee_profile_id` INTEGER,
                    `department_id` INTEGER,
                    `driver_code` TEXT NOT NULL,
                    `full_name` TEXT NOT NULL,
                    `phone_number` TEXT NOT NULL,
                    `licence_number` TEXT NOT NULL,
                    `licence_code` TEXT NOT NULL,
                    `licence_expiry_epoch_day` INTEGER NOT NULL,
                    `prdp_expiry_epoch_day` INTEGER,
                    `driver_status` TEXT NOT NULL DEFAULT 'ACTIVE',
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`employee_profile_id`) REFERENCES `employee_profiles`(`employeeProfileId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_vehicle_drivers_driver_code` ON `vehicle_drivers` (`driver_code`)")
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_vehicle_drivers_licence_number` ON `vehicle_drivers` (`licence_number`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_drivers_employee_profile_id` ON `vehicle_drivers` (`employee_profile_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_drivers_department_id` ON `vehicle_drivers` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_drivers_driver_status` ON `vehicle_drivers` (`driver_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_drivers_licence_expiry_epoch_day` ON `vehicle_drivers` (`licence_expiry_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `vehicles` (
                    `vehicleId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `fleet_number` TEXT NOT NULL,
                    `registration_number` TEXT NOT NULL,
                    `vehicle_type` TEXT NOT NULL,
                    `make` TEXT NOT NULL,
                    `model` TEXT NOT NULL,
                    `model_year` INTEGER NOT NULL,
                    `vin_number` TEXT,
                    `department_id` INTEGER NOT NULL,
                    `assigned_driver_id` INTEGER,
                    `current_mileage_km` INTEGER NOT NULL DEFAULT 0,
                    `fuel_type` TEXT NOT NULL,
                    `tank_capacity_litres` REAL,
                    `licence_expiry_epoch_day` INTEGER NOT NULL,
                    `insurance_expiry_epoch_day` INTEGER NOT NULL,
                    `roadworthy_expiry_epoch_day` INTEGER,
                    `service_interval_km` INTEGER NOT NULL DEFAULT 15000,
                    `service_interval_days` INTEGER NOT NULL DEFAULT 180,
                    `last_service_date_epoch_day` INTEGER,
                    `last_service_mileage_km` INTEGER,
                    `next_service_due_date_epoch_day` INTEGER,
                    `next_service_due_mileage_km` INTEGER,
                    `condition_rating` TEXT NOT NULL DEFAULT 'GOOD',
                    `operational_status` TEXT NOT NULL DEFAULT 'AVAILABLE',
                    `home_depot` TEXT NOT NULL DEFAULT 'Civic Fleet Depot',
                    `notes` TEXT,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_by_user_id` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`assigned_driver_id`) REFERENCES `vehicle_drivers`(`driverId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_vehicles_fleet_number` ON `vehicles` (`fleet_number`)")
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_vehicles_registration_number` ON `vehicles` (`registration_number`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicles_department_id` ON `vehicles` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicles_assigned_driver_id` ON `vehicles` (`assigned_driver_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicles_created_by_user_id` ON `vehicles` (`created_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicles_operational_status` ON `vehicles` (`operational_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicles_condition_rating` ON `vehicles` (`condition_rating`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicles_licence_expiry_epoch_day` ON `vehicles` (`licence_expiry_epoch_day`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicles_insurance_expiry_epoch_day` ON `vehicles` (`insurance_expiry_epoch_day`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicles_next_service_due_date_epoch_day` ON `vehicles` (`next_service_due_date_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `vehicle_assignments` (
                    `assignmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `assignment_reference` TEXT NOT NULL,
                    `vehicle_id` INTEGER NOT NULL,
                    `driver_id` INTEGER NOT NULL,
                    `department_id` INTEGER NOT NULL,
                    `assigned_by_user_id` INTEGER,
                    `returned_by_user_id` INTEGER,
                    `purpose` TEXT NOT NULL,
                    `assigned_at_epoch_millis` INTEGER NOT NULL,
                    `expected_return_epoch_day` INTEGER,
                    `returned_at_epoch_millis` INTEGER,
                    `start_mileage_km` INTEGER NOT NULL,
                    `end_mileage_km` INTEGER,
                    `assignment_status` TEXT NOT NULL DEFAULT 'ACTIVE',
                    `return_condition_notes` TEXT,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`vehicle_id`) REFERENCES `vehicles`(`vehicleId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`driver_id`) REFERENCES `vehicle_drivers`(`driverId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`assigned_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`returned_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_vehicle_assignments_assignment_reference` ON `vehicle_assignments` (`assignment_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_assignments_vehicle_id` ON `vehicle_assignments` (`vehicle_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_assignments_driver_id` ON `vehicle_assignments` (`driver_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_assignments_department_id` ON `vehicle_assignments` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_assignments_assigned_by_user_id` ON `vehicle_assignments` (`assigned_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_assignments_returned_by_user_id` ON `vehicle_assignments` (`returned_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_assignments_assignment_status` ON `vehicle_assignments` (`assignment_status`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `vehicle_trips` (
                    `tripId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `trip_reference` TEXT NOT NULL,
                    `assignment_id` INTEGER,
                    `vehicle_id` INTEGER NOT NULL,
                    `driver_id` INTEGER NOT NULL,
                    `linked_maintenance_request_id` INTEGER,
                    `purpose` TEXT NOT NULL,
                    `origin_location` TEXT NOT NULL,
                    `destination_location` TEXT NOT NULL,
                    `started_at_epoch_millis` INTEGER NOT NULL,
                    `ended_at_epoch_millis` INTEGER,
                    `start_mileage_km` INTEGER NOT NULL,
                    `end_mileage_km` INTEGER,
                    `distance_km` INTEGER,
                    `trip_status` TEXT NOT NULL DEFAULT 'COMPLETED',
                    `notes` TEXT,
                    `recorded_by_user_id` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`assignment_id`) REFERENCES `vehicle_assignments`(`assignmentId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`vehicle_id`) REFERENCES `vehicles`(`vehicleId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`driver_id`) REFERENCES `vehicle_drivers`(`driverId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`linked_maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_vehicle_trips_trip_reference` ON `vehicle_trips` (`trip_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_trips_assignment_id` ON `vehicle_trips` (`assignment_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_trips_vehicle_id` ON `vehicle_trips` (`vehicle_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_trips_driver_id` ON `vehicle_trips` (`driver_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_trips_linked_maintenance_request_id` ON `vehicle_trips` (`linked_maintenance_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_trips_recorded_by_user_id` ON `vehicle_trips` (`recorded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_trips_trip_status` ON `vehicle_trips` (`trip_status`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `vehicle_maintenance` (
                    `maintenanceId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `vehicle_id` INTEGER NOT NULL,
                    `maintenance_type` TEXT NOT NULL DEFAULT 'CORRECTIVE_REPAIR',
                    `issue_summary` TEXT NOT NULL,
                    `work_performed` TEXT NOT NULL,
                    `provider_name` TEXT NOT NULL,
                    `cost_cents` INTEGER NOT NULL DEFAULT 0,
                    `odometer_mileage_km` INTEGER NOT NULL,
                    `started_date_epoch_day` INTEGER NOT NULL,
                    `completed_date_epoch_day` INTEGER,
                    `downtime_days` INTEGER NOT NULL DEFAULT 0,
                    `maintenance_status` TEXT NOT NULL DEFAULT 'COMPLETED',
                    `recorded_by_user_id` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`vehicle_id`) REFERENCES `vehicles`(`vehicleId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_maintenance_vehicle_id` ON `vehicle_maintenance` (`vehicle_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_maintenance_recorded_by_user_id` ON `vehicle_maintenance` (`recorded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_maintenance_maintenance_status` ON `vehicle_maintenance` (`maintenance_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_maintenance_started_date_epoch_day` ON `vehicle_maintenance` (`started_date_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `vehicle_services` (
                    `serviceId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `vehicle_id` INTEGER NOT NULL,
                    `service_type` TEXT NOT NULL DEFAULT 'SCHEDULED_MINOR',
                    `service_date_epoch_day` INTEGER NOT NULL,
                    `service_mileage_km` INTEGER NOT NULL,
                    `provider_name` TEXT NOT NULL,
                    `cost_cents` INTEGER NOT NULL DEFAULT 0,
                    `downtime_days` INTEGER NOT NULL DEFAULT 0,
                    `next_service_date_epoch_day` INTEGER NOT NULL,
                    `next_service_mileage_km` INTEGER NOT NULL,
                    `notes` TEXT,
                    `recorded_by_user_id` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`vehicle_id`) REFERENCES `vehicles`(`vehicleId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_services_vehicle_id` ON `vehicle_services` (`vehicle_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_services_recorded_by_user_id` ON `vehicle_services` (`recorded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_services_service_date_epoch_day` ON `vehicle_services` (`service_date_epoch_day`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_services_next_service_date_epoch_day` ON `vehicle_services` (`next_service_date_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `fuel_transactions` (
                    `fuelTransactionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `vehicle_id` INTEGER NOT NULL,
                    `driver_id` INTEGER,
                    `receipt_reference` TEXT NOT NULL,
                    `fuel_type` TEXT NOT NULL,
                    `quantity_litres` REAL NOT NULL,
                    `cost_cents` INTEGER NOT NULL,
                    `odometer_mileage_km` INTEGER NOT NULL,
                    `station_name` TEXT NOT NULL,
                    `transaction_date_epoch_day` INTEGER NOT NULL,
                    `is_full_tank` INTEGER NOT NULL DEFAULT 1,
                    `notes` TEXT,
                    `recorded_by_user_id` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`vehicle_id`) REFERENCES `vehicles`(`vehicleId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`driver_id`) REFERENCES `vehicle_drivers`(`driverId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_fuel_transactions_vehicle_id` ON `fuel_transactions` (`vehicle_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_fuel_transactions_driver_id` ON `fuel_transactions` (`driver_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_fuel_transactions_recorded_by_user_id` ON `fuel_transactions` (`recorded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_fuel_transactions_transaction_date_epoch_day` ON `fuel_transactions` (`transaction_date_epoch_day`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_fuel_transactions_odometer_mileage_km` ON `fuel_transactions` (`odometer_mileage_km`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `vehicle_documents` (
                    `vehicleDocumentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `vehicle_id` INTEGER NOT NULL,
                    `document_type` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `file_name` TEXT NOT NULL,
                    `relative_storage_path` TEXT NOT NULL,
                    `mime_type` TEXT NOT NULL,
                    `file_size_bytes` INTEGER NOT NULL,
                    `expiry_date_epoch_day` INTEGER,
                    `uploaded_by_user_id` INTEGER,
                    `uploaded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`vehicle_id`) REFERENCES `vehicles`(`vehicleId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_documents_vehicle_id` ON `vehicle_documents` (`vehicle_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_documents_uploaded_by_user_id` ON `vehicle_documents` (`uploaded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_documents_document_type` ON `vehicle_documents` (`document_type`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `vehicle_status_history` (
                    `statusHistoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `vehicle_id` INTEGER NOT NULL,
                    `previous_status` TEXT,
                    `new_status` TEXT NOT NULL,
                    `previous_condition` TEXT,
                    `new_condition` TEXT NOT NULL,
                    `mileage_at_change_km` INTEGER NOT NULL,
                    `changed_by_user_id` INTEGER,
                    `change_source` TEXT NOT NULL,
                    `reason` TEXT NOT NULL,
                    `changed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`vehicle_id`) REFERENCES `vehicles`(`vehicleId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`changed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_status_history_vehicle_id` ON `vehicle_status_history` (`vehicle_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_status_history_changed_by_user_id` ON `vehicle_status_history` (`changed_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehicle_status_history_changed_at_epoch_millis` ON `vehicle_status_history` (`changed_at_epoch_millis`)")
        }
    }

    val MIGRATION_12_13 = object : Migration(12, 13) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `inventory_categories` (
                    `categoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `category_code` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `display_order` INTEGER NOT NULL DEFAULT 0,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_inventory_categories_category_code` ON `inventory_categories` (`category_code`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `inventory_locations` (
                    `locationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `location_code` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `depot_or_building` TEXT NOT NULL,
                    `aisle_or_bin` TEXT NOT NULL,
                    `department_id` INTEGER,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_inventory_locations_location_code` ON `inventory_locations` (`location_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_locations_department_id` ON `inventory_locations` (`department_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `inventory_items` (
                    `itemId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `item_code` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `category_id` INTEGER NOT NULL,
                    `unit_of_measurement` TEXT NOT NULL,
                    `quantity_on_hand` REAL NOT NULL DEFAULT 0,
                    `reorder_level` REAL NOT NULL DEFAULT 0,
                    `unit_cost_cents` INTEGER NOT NULL DEFAULT 0,
                    `storage_location_id` INTEGER NOT NULL,
                    `department_id` INTEGER NOT NULL,
                    `item_status` TEXT NOT NULL DEFAULT 'ACTIVE',
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_by_user_id` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`category_id`) REFERENCES `inventory_categories`(`categoryId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`storage_location_id`) REFERENCES `inventory_locations`(`locationId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_inventory_items_item_code` ON `inventory_items` (`item_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_items_category_id` ON `inventory_items` (`category_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_items_storage_location_id` ON `inventory_items` (`storage_location_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_items_department_id` ON `inventory_items` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_items_created_by_user_id` ON `inventory_items` (`created_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_items_item_status` ON `inventory_items` (`item_status`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `stock_requests` (
                    `stockRequestId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `request_reference` TEXT NOT NULL,
                    `requested_by_user_id` INTEGER NOT NULL,
                    `department_id` INTEGER NOT NULL,
                    `linked_maintenance_request_id` INTEGER,
                    `purpose` TEXT NOT NULL,
                    `urgency_level` TEXT NOT NULL DEFAULT 'NORMAL',
                    `request_status` TEXT NOT NULL DEFAULT 'SUBMITTED',
                    `required_by_epoch_day` INTEGER,
                    `requested_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`requested_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`linked_maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_stock_requests_request_reference` ON `stock_requests` (`request_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_requests_requested_by_user_id` ON `stock_requests` (`requested_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_requests_department_id` ON `stock_requests` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_requests_linked_maintenance_request_id` ON `stock_requests` (`linked_maintenance_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_requests_request_status` ON `stock_requests` (`request_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_requests_requested_at_epoch_millis` ON `stock_requests` (`requested_at_epoch_millis`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `stock_request_items` (
                    `requestItemId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `stock_request_id` INTEGER NOT NULL,
                    `item_id` INTEGER NOT NULL,
                    `requested_quantity` REAL NOT NULL,
                    `approved_quantity` REAL,
                    `issued_quantity` REAL NOT NULL DEFAULT 0,
                    `notes` TEXT,
                    FOREIGN KEY(`stock_request_id`) REFERENCES `stock_requests`(`stockRequestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`item_id`) REFERENCES `inventory_items`(`itemId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_request_items_stock_request_id` ON `stock_request_items` (`stock_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_request_items_item_id` ON `stock_request_items` (`item_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `stock_approvals` (
                    `approvalId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `stock_request_id` INTEGER NOT NULL,
                    `approval_stage` TEXT NOT NULL,
                    `decision` TEXT NOT NULL,
                    `reviewer_user_id` INTEGER NOT NULL,
                    `comments` TEXT,
                    `decided_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`stock_request_id`) REFERENCES `stock_requests`(`stockRequestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`reviewer_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_approvals_stock_request_id` ON `stock_approvals` (`stock_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_approvals_approval_stage` ON `stock_approvals` (`approval_stage`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_approvals_reviewer_user_id` ON `stock_approvals` (`reviewer_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `stock_movements` (
                    `movementId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `movement_reference` TEXT NOT NULL,
                    `item_id` INTEGER NOT NULL,
                    `movement_type` TEXT NOT NULL,
                    `quantity` REAL NOT NULL,
                    `quantity_before` REAL NOT NULL,
                    `quantity_after` REAL NOT NULL,
                    `unit_cost_cents` INTEGER NOT NULL DEFAULT 0,
                    `movement_date_epoch_day` INTEGER NOT NULL,
                    `recorded_at_epoch_millis` INTEGER NOT NULL,
                    `responsible_employee_user_id` INTEGER,
                    `source_location_id` INTEGER,
                    `destination_location_id` INTEGER,
                    `linked_stock_request_id` INTEGER,
                    `linked_maintenance_request_id` INTEGER,
                    `linked_material_usage_id` INTEGER,
                    `reason` TEXT NOT NULL,
                    `notes` TEXT,
                    FOREIGN KEY(`item_id`) REFERENCES `inventory_items`(`itemId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`responsible_employee_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`source_location_id`) REFERENCES `inventory_locations`(`locationId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`destination_location_id`) REFERENCES `inventory_locations`(`locationId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`linked_stock_request_id`) REFERENCES `stock_requests`(`stockRequestId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`linked_maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`linked_material_usage_id`) REFERENCES `maintenance_materials`(`materialUsageId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_stock_movements_movement_reference` ON `stock_movements` (`movement_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_item_id` ON `stock_movements` (`item_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_movement_type` ON `stock_movements` (`movement_type`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_movement_date_epoch_day` ON `stock_movements` (`movement_date_epoch_day`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_recorded_at_epoch_millis` ON `stock_movements` (`recorded_at_epoch_millis`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_responsible_employee_user_id` ON `stock_movements` (`responsible_employee_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_source_location_id` ON `stock_movements` (`source_location_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_destination_location_id` ON `stock_movements` (`destination_location_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_linked_stock_request_id` ON `stock_movements` (`linked_stock_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_linked_maintenance_request_id` ON `stock_movements` (`linked_maintenance_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_linked_material_usage_id` ON `stock_movements` (`linked_material_usage_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `stock_reorder_levels` (
                    `reorderLevelId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `item_id` INTEGER NOT NULL,
                    `minimum_level` REAL NOT NULL DEFAULT 0,
                    `reorder_point` REAL NOT NULL,
                    `target_max_level` REAL NOT NULL,
                    `recommended_reorder_qty` REAL NOT NULL,
                    `lead_time_days` INTEGER NOT NULL DEFAULT 7,
                    `auto_flag_for_procurement` INTEGER NOT NULL DEFAULT 1,
                    `updated_by_user_id` INTEGER,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`item_id`) REFERENCES `inventory_items`(`itemId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`updated_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_stock_reorder_levels_item_id` ON `stock_reorder_levels` (`item_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_reorder_levels_updated_by_user_id` ON `stock_reorder_levels` (`updated_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `stock_supplier_links` (
                    `supplierLinkId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `item_id` INTEGER NOT NULL,
                    `supplier_code` TEXT NOT NULL,
                    `supplier_name` TEXT NOT NULL,
                    `supplier_sku` TEXT,
                    `contact_phone` TEXT NOT NULL,
                    `contact_email` TEXT,
                    `quoted_unit_cost_cents` INTEGER NOT NULL,
                    `lead_time_days` INTEGER NOT NULL DEFAULT 7,
                    `is_preferred` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`item_id`) REFERENCES `inventory_items`(`itemId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_supplier_links_item_id` ON `stock_supplier_links` (`item_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_supplier_links_supplier_code` ON `stock_supplier_links` (`supplier_code`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `inventory_audits` (
                    `auditId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `item_id` INTEGER,
                    `stock_request_id` INTEGER,
                    `movement_id` INTEGER,
                    `action_type` TEXT NOT NULL,
                    `previous_quantity` REAL,
                    `new_quantity` REAL,
                    `actor_user_id` INTEGER,
                    `actor_role_code` TEXT NOT NULL,
                    `summary` TEXT NOT NULL,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`item_id`) REFERENCES `inventory_items`(`itemId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`stock_request_id`) REFERENCES `stock_requests`(`stockRequestId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`movement_id`) REFERENCES `stock_movements`(`movementId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`actor_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_audits_item_id` ON `inventory_audits` (`item_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_audits_stock_request_id` ON `inventory_audits` (`stock_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_audits_movement_id` ON `inventory_audits` (`movement_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_audits_action_type` ON `inventory_audits` (`action_type`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_audits_actor_user_id` ON `inventory_audits` (`actor_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_audits_created_at_epoch_millis` ON `inventory_audits` (`created_at_epoch_millis`)")
        }
    }

    val MIGRATION_13_14 = object : Migration(13, 14) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `municipal_projects` (
                    `projectId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `project_reference` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `objectives` TEXT NOT NULL,
                    `department_id` INTEGER NOT NULL,
                    `project_manager_user_id` INTEGER NOT NULL,
                    `location_summary` TEXT NOT NULL,
                    `ward_id` INTEGER,
                    `suburb_id` INTEGER,
                    `latitude` REAL,
                    `longitude` REAL,
                    `start_date_epoch_day` INTEGER NOT NULL,
                    `planned_completion_epoch_day` INTEGER NOT NULL,
                    `actual_completion_epoch_day` INTEGER,
                    `approved_budget_cents` INTEGER NOT NULL DEFAULT 0,
                    `allocated_budget_cents` INTEGER NOT NULL DEFAULT 0,
                    `project_status` TEXT NOT NULL DEFAULT 'PLANNED',
                    `progress_percentage` INTEGER NOT NULL DEFAULT 0,
                    `is_published_to_citizens` INTEGER NOT NULL DEFAULT 0,
                    `public_summary` TEXT,
                    `public_location_label` TEXT,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_by_user_id` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`project_manager_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`ward_id`) REFERENCES `municipal_wards`(`wardId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`suburb_id`) REFERENCES `municipal_suburbs`(`suburbId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_municipal_projects_project_reference` ON `municipal_projects` (`project_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_projects_department_id` ON `municipal_projects` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_projects_project_manager_user_id` ON `municipal_projects` (`project_manager_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_projects_ward_id` ON `municipal_projects` (`ward_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_projects_suburb_id` ON `municipal_projects` (`suburb_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_projects_created_by_user_id` ON `municipal_projects` (`created_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_projects_project_status` ON `municipal_projects` (`project_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_municipal_projects_is_published_to_citizens` ON `municipal_projects` (`is_published_to_citizens`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `project_phases` (
                    `phaseId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `project_id` INTEGER NOT NULL,
                    `phase_order` INTEGER NOT NULL DEFAULT 1,
                    `phase_name` TEXT NOT NULL,
                    `objectives` TEXT NOT NULL,
                    `deliverables` TEXT NOT NULL,
                    `start_date_epoch_day` INTEGER NOT NULL,
                    `planned_end_epoch_day` INTEGER NOT NULL,
                    `actual_end_epoch_day` INTEGER,
                    `phase_status` TEXT NOT NULL DEFAULT 'PLANNED',
                    `dependency_note` TEXT,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`project_id`) REFERENCES `municipal_projects`(`projectId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_phases_project_id` ON `project_phases` (`project_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_phases_project_id_phase_order` ON `project_phases` (`project_id`, `phase_order`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `project_activities` (
                    `activityId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `project_id` INTEGER NOT NULL,
                    `phase_id` INTEGER NOT NULL,
                    `activity_code` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `deliverable` TEXT NOT NULL,
                    `responsible_user_id` INTEGER,
                    `depends_on_activity_id` INTEGER,
                    `start_date_epoch_day` INTEGER NOT NULL,
                    `due_date_epoch_day` INTEGER NOT NULL,
                    `completed_date_epoch_day` INTEGER,
                    `activity_status` TEXT NOT NULL DEFAULT 'PLANNED',
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`project_id`) REFERENCES `municipal_projects`(`projectId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`phase_id`) REFERENCES `project_phases`(`phaseId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`responsible_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`depends_on_activity_id`) REFERENCES `project_activities`(`activityId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_activities_project_id` ON `project_activities` (`project_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_activities_phase_id` ON `project_activities` (`phase_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_activities_responsible_user_id` ON `project_activities` (`responsible_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_activities_depends_on_activity_id` ON `project_activities` (`depends_on_activity_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_activities_activity_status` ON `project_activities` (`activity_status`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `project_milestones` (
                    `milestoneId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `project_id` INTEGER NOT NULL,
                    `phase_id` INTEGER,
                    `title` TEXT NOT NULL,
                    `deliverable` TEXT NOT NULL,
                    `target_date_epoch_day` INTEGER NOT NULL,
                    `completed_date_epoch_day` INTEGER,
                    `responsible_user_id` INTEGER,
                    `milestone_status` TEXT NOT NULL DEFAULT 'PENDING',
                    `is_public_visible` INTEGER NOT NULL DEFAULT 1,
                    `verification_notes` TEXT,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`project_id`) REFERENCES `municipal_projects`(`projectId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`phase_id`) REFERENCES `project_phases`(`phaseId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`responsible_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_milestones_project_id` ON `project_milestones` (`project_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_milestones_phase_id` ON `project_milestones` (`phase_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_milestones_responsible_user_id` ON `project_milestones` (`responsible_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_milestones_milestone_status` ON `project_milestones` (`milestone_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_milestones_target_date_epoch_day` ON `project_milestones` (`target_date_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `project_progress_updates` (
                    `updateId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `project_id` INTEGER NOT NULL,
                    `recorded_by_user_id` INTEGER NOT NULL,
                    `previous_progress_percentage` INTEGER NOT NULL,
                    `new_progress_percentage` INTEGER NOT NULL,
                    `summary` TEXT NOT NULL,
                    `challenges_or_delays` TEXT,
                    `corrective_action` TEXT,
                    `delay_days_reported` INTEGER NOT NULL DEFAULT 0,
                    `is_significant_update` INTEGER NOT NULL DEFAULT 0,
                    `has_evidence_attached` INTEGER NOT NULL DEFAULT 0,
                    `is_public_visible` INTEGER NOT NULL DEFAULT 0,
                    `recorded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`project_id`) REFERENCES `municipal_projects`(`projectId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_progress_updates_project_id` ON `project_progress_updates` (`project_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_progress_updates_recorded_by_user_id` ON `project_progress_updates` (`recorded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_progress_updates_recorded_at_epoch_millis` ON `project_progress_updates` (`recorded_at_epoch_millis`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `project_risks` (
                    `riskId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `project_id` INTEGER NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `risk_severity` TEXT NOT NULL DEFAULT 'MEDIUM',
                    `likelihood` TEXT NOT NULL DEFAULT 'MEDIUM',
                    `mitigation_plan` TEXT NOT NULL,
                    `corrective_action` TEXT,
                    `owner_user_id` INTEGER,
                    `risk_status` TEXT NOT NULL DEFAULT 'OPEN',
                    `identified_epoch_day` INTEGER NOT NULL,
                    `resolved_epoch_day` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`project_id`) REFERENCES `municipal_projects`(`projectId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`owner_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_risks_project_id` ON `project_risks` (`project_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_risks_owner_user_id` ON `project_risks` (`owner_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_risks_risk_severity` ON `project_risks` (`risk_severity`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_risks_risk_status` ON `project_risks` (`risk_status`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `project_budgets` (
                    `budgetId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `project_id` INTEGER NOT NULL,
                    `fiscal_year` TEXT NOT NULL,
                    `funding_source` TEXT NOT NULL,
                    `cost_centre_code` TEXT NOT NULL,
                    `approved_amount_cents` INTEGER NOT NULL DEFAULT 0,
                    `allocated_amount_cents` INTEGER NOT NULL DEFAULT 0,
                    `notes` TEXT,
                    `approved_by_user_id` INTEGER,
                    `approved_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`project_id`) REFERENCES `municipal_projects`(`projectId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`approved_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_budgets_project_id` ON `project_budgets` (`project_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_budgets_approved_by_user_id` ON `project_budgets` (`approved_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_budgets_fiscal_year` ON `project_budgets` (`fiscal_year`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `project_expenditures` (
                    `expenditureId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `project_id` INTEGER NOT NULL,
                    `budget_id` INTEGER,
                    `expenditure_reference` TEXT NOT NULL,
                    `expenditure_category` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `vendor_or_payee` TEXT NOT NULL,
                    `amount_cents` INTEGER NOT NULL,
                    `incurred_epoch_day` INTEGER NOT NULL,
                    `recorded_by_user_id` INTEGER NOT NULL,
                    `finance_audit_id` INTEGER,
                    `linked_finance_reference` TEXT,
                    `approval_notes` TEXT,
                    `recorded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`project_id`) REFERENCES `municipal_projects`(`projectId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`budget_id`) REFERENCES `project_budgets`(`budgetId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`finance_audit_id`) REFERENCES `finance_audit_logs`(`auditId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_project_expenditures_expenditure_reference` ON `project_expenditures` (`expenditure_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_expenditures_project_id` ON `project_expenditures` (`project_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_expenditures_budget_id` ON `project_expenditures` (`budget_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_expenditures_recorded_by_user_id` ON `project_expenditures` (`recorded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_expenditures_finance_audit_id` ON `project_expenditures` (`finance_audit_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_expenditures_incurred_epoch_day` ON `project_expenditures` (`incurred_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `project_attachments` (
                    `attachmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `project_id` INTEGER NOT NULL,
                    `progress_update_id` INTEGER,
                    `attachment_category` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `file_name` TEXT NOT NULL,
                    `relative_storage_path` TEXT NOT NULL,
                    `mime_type` TEXT NOT NULL,
                    `file_size_bytes` INTEGER NOT NULL,
                    `is_confidential` INTEGER NOT NULL DEFAULT 0,
                    `is_public_visible` INTEGER NOT NULL DEFAULT 0,
                    `uploaded_by_user_id` INTEGER,
                    `uploaded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`project_id`) REFERENCES `municipal_projects`(`projectId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`progress_update_id`) REFERENCES `project_progress_updates`(`updateId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_attachments_project_id` ON `project_attachments` (`project_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_attachments_progress_update_id` ON `project_attachments` (`progress_update_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_attachments_uploaded_by_user_id` ON `project_attachments` (`uploaded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_attachments_attachment_category` ON `project_attachments` (`attachment_category`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_attachments_is_confidential` ON `project_attachments` (`is_confidential`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_attachments_is_public_visible` ON `project_attachments` (`is_public_visible`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `project_assignments` (
                    `assignmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `project_id` INTEGER NOT NULL,
                    `employee_user_id` INTEGER NOT NULL,
                    `project_role` TEXT NOT NULL,
                    `responsibilities` TEXT NOT NULL,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `assigned_by_user_id` INTEGER,
                    `assigned_epoch_day` INTEGER NOT NULL,
                    `ended_epoch_day` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`project_id`) REFERENCES `municipal_projects`(`projectId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`employee_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`assigned_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_assignments_project_id` ON `project_assignments` (`project_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_assignments_employee_user_id` ON `project_assignments` (`employee_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_assignments_assigned_by_user_id` ON `project_assignments` (`assigned_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_project_assignments_is_active` ON `project_assignments` (`is_active`)")
        }
    }

    val MIGRATION_14_15 = object : Migration(14, 15) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `suppliers` (
                    `supplierId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `supplier_code` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `category` TEXT NOT NULL,
                    `status` TEXT NOT NULL DEFAULT 'PENDING_VERIFICATION',
                    `contact_person` TEXT NOT NULL,
                    `phone` TEXT NOT NULL,
                    `email` TEXT NOT NULL,
                    `physical_address` TEXT NOT NULL,
                    `postal_address` TEXT,
                    `registration_number` TEXT NOT NULL,
                    `tax_vat_number` TEXT NOT NULL,
                    `csd_number` TEXT NOT NULL,
                    `bbbee_level` TEXT,
                    `bank_reference_masked` TEXT,
                    `compliance_notes` TEXT,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_by_user_id` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_suppliers_supplier_code` ON `suppliers` (`supplier_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_suppliers_status` ON `suppliers` (`status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_suppliers_category` ON `suppliers` (`category`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_suppliers_created_by_user_id` ON `suppliers` (`created_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `supplier_documents` (
                    `documentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `supplier_id` INTEGER NOT NULL,
                    `document_type` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `file_name` TEXT NOT NULL,
                    `relative_storage_path` TEXT NOT NULL,
                    `mime_type` TEXT NOT NULL,
                    `file_size_bytes` INTEGER NOT NULL,
                    `expiry_epoch_day` INTEGER,
                    `is_verified` INTEGER NOT NULL DEFAULT 0,
                    `is_confidential` INTEGER NOT NULL DEFAULT 1,
                    `uploaded_by_user_id` INTEGER,
                    `uploaded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`supplier_id`) REFERENCES `suppliers`(`supplierId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_supplier_documents_supplier_id` ON `supplier_documents` (`supplier_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_supplier_documents_document_type` ON `supplier_documents` (`document_type`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_supplier_documents_uploaded_by_user_id` ON `supplier_documents` (`uploaded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_supplier_documents_expiry_epoch_day` ON `supplier_documents` (`expiry_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `procurement_requests` (
                    `procurementRequestId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `request_reference` TEXT NOT NULL,
                    `department_id` INTEGER NOT NULL,
                    `requested_by_user_id` INTEGER NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `motivation` TEXT NOT NULL,
                    `required_date_epoch_day` INTEGER NOT NULL,
                    `estimated_total_cents` INTEGER NOT NULL DEFAULT 0,
                    `workflow_status` TEXT NOT NULL DEFAULT 'DRAFT',
                    `linked_reorder_item_ids_csv` TEXT,
                    `evidence_title` TEXT,
                    `evidence_file_name` TEXT,
                    `evidence_relative_path` TEXT,
                    `evidence_mime_type` TEXT,
                    `evidence_size_bytes` INTEGER,
                    `awarded_supplier_id` INTEGER,
                    `award_justification` TEXT,
                    `rejection_or_cancel_reason` TEXT,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `submitted_at_epoch_millis` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`requested_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`awarded_supplier_id`) REFERENCES `suppliers`(`supplierId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_procurement_requests_request_reference` ON `procurement_requests` (`request_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_requests_department_id` ON `procurement_requests` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_requests_requested_by_user_id` ON `procurement_requests` (`requested_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_requests_awarded_supplier_id` ON `procurement_requests` (`awarded_supplier_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_requests_workflow_status` ON `procurement_requests` (`workflow_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_requests_required_date_epoch_day` ON `procurement_requests` (`required_date_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `procurement_request_items` (
                    `requestItemId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `procurement_request_id` INTEGER NOT NULL,
                    `inventory_item_id` INTEGER,
                    `item_code` TEXT,
                    `description` TEXT NOT NULL,
                    `unit_of_measurement` TEXT NOT NULL,
                    `quantity` REAL NOT NULL,
                    `estimated_unit_cost_cents` INTEGER NOT NULL,
                    `estimated_line_total_cents` INTEGER NOT NULL,
                    `specifications` TEXT,
                    FOREIGN KEY(`procurement_request_id`) REFERENCES `procurement_requests`(`procurementRequestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`inventory_item_id`) REFERENCES `inventory_items`(`itemId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_request_items_procurement_request_id` ON `procurement_request_items` (`procurement_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_request_items_inventory_item_id` ON `procurement_request_items` (`inventory_item_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `supplier_quotations` (
                    `quotationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `procurement_request_id` INTEGER NOT NULL,
                    `supplier_id` INTEGER NOT NULL,
                    `quotation_reference` TEXT NOT NULL,
                    `quoted_total_cents` INTEGER NOT NULL,
                    `delivery_lead_days` INTEGER NOT NULL,
                    `valid_until_epoch_day` INTEGER NOT NULL,
                    `warranty_terms` TEXT,
                    `compliance_notes` TEXT,
                    `document_file_name` TEXT,
                    `relative_storage_path` TEXT,
                    `mime_type` TEXT,
                    `file_size_bytes` INTEGER,
                    `evaluation_status` TEXT NOT NULL DEFAULT 'RECEIVED',
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `recorded_by_user_id` INTEGER,
                    `received_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`procurement_request_id`) REFERENCES `procurement_requests`(`procurementRequestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`supplier_id`) REFERENCES `suppliers`(`supplierId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_supplier_quotations_procurement_request_id` ON `supplier_quotations` (`procurement_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_supplier_quotations_supplier_id` ON `supplier_quotations` (`supplier_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_supplier_quotations_recorded_by_user_id` ON `supplier_quotations` (`recorded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_supplier_quotations_evaluation_status` ON `supplier_quotations` (`evaluation_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_supplier_quotations_quotation_reference` ON `supplier_quotations` (`quotation_reference`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `quotation_items` (
                    `quotationItemId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `quotation_id` INTEGER NOT NULL,
                    `request_item_id` INTEGER,
                    `description` TEXT NOT NULL,
                    `quantity` REAL NOT NULL,
                    `unit_price_cents` INTEGER NOT NULL,
                    `line_total_cents` INTEGER NOT NULL,
                    `notes` TEXT,
                    FOREIGN KEY(`quotation_id`) REFERENCES `supplier_quotations`(`quotationId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`request_item_id`) REFERENCES `procurement_request_items`(`requestItemId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_quotation_items_quotation_id` ON `quotation_items` (`quotation_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_quotation_items_request_item_id` ON `quotation_items` (`request_item_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `quotation_evaluations` (
                    `evaluationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `procurement_request_id` INTEGER NOT NULL,
                    `quotation_id` INTEGER NOT NULL,
                    `evaluator_user_id` INTEGER NOT NULL,
                    `price_score` INTEGER NOT NULL,
                    `compliance_score` INTEGER NOT NULL,
                    `technical_quality_score` INTEGER NOT NULL,
                    `delivery_score` INTEGER NOT NULL,
                    `total_weighted_score` REAL NOT NULL,
                    `weights_note` TEXT NOT NULL,
                    `meets_mandatory_compliance` INTEGER NOT NULL DEFAULT 1,
                    `evaluation_notes` TEXT NOT NULL,
                    `is_recommended_award` INTEGER NOT NULL DEFAULT 0,
                    `evaluated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`procurement_request_id`) REFERENCES `procurement_requests`(`procurementRequestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`quotation_id`) REFERENCES `supplier_quotations`(`quotationId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`evaluator_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_quotation_evaluations_procurement_request_id` ON `quotation_evaluations` (`procurement_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_quotation_evaluations_quotation_id` ON `quotation_evaluations` (`quotation_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_quotation_evaluations_evaluator_user_id` ON `quotation_evaluations` (`evaluator_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_quotation_evaluations_is_recommended_award` ON `quotation_evaluations` (`is_recommended_award`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `purchase_orders` (
                    `purchaseOrderId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `po_number` TEXT NOT NULL,
                    `procurement_request_id` INTEGER NOT NULL,
                    `supplier_id` INTEGER NOT NULL,
                    `selected_quotation_id` INTEGER,
                    `department_id` INTEGER NOT NULL,
                    `order_date_epoch_day` INTEGER NOT NULL,
                    `expected_delivery_epoch_day` INTEGER NOT NULL,
                    `total_amount_cents` INTEGER NOT NULL,
                    `po_status` TEXT NOT NULL DEFAULT 'DRAFT_PENDING_APPROVAL',
                    `delivery_address` TEXT NOT NULL,
                    `payment_terms` TEXT NOT NULL,
                    `notes` TEXT,
                    `created_by_user_id` INTEGER NOT NULL,
                    `authorised_by_user_id` INTEGER,
                    `authorised_at_epoch_millis` INTEGER,
                    `supplier_invoice_number` TEXT,
                    `supplier_invoice_amount_cents` INTEGER,
                    `finance_handoff_status` TEXT NOT NULL DEFAULT 'NOT_READY',
                    `finance_audit_id` INTEGER,
                    `finance_prepared_by_user_id` INTEGER,
                    `finance_prepared_at_epoch_millis` INTEGER,
                    `finance_notes` TEXT,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`procurement_request_id`) REFERENCES `procurement_requests`(`procurementRequestId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`supplier_id`) REFERENCES `suppliers`(`supplierId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`selected_quotation_id`) REFERENCES `supplier_quotations`(`quotationId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`authorised_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`finance_audit_id`) REFERENCES `finance_audit_logs`(`auditId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`finance_prepared_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_purchase_orders_po_number` ON `purchase_orders` (`po_number`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_procurement_request_id` ON `purchase_orders` (`procurement_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_supplier_id` ON `purchase_orders` (`supplier_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_selected_quotation_id` ON `purchase_orders` (`selected_quotation_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_department_id` ON `purchase_orders` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_created_by_user_id` ON `purchase_orders` (`created_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_authorised_by_user_id` ON `purchase_orders` (`authorised_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_po_status` ON `purchase_orders` (`po_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_finance_handoff_status` ON `purchase_orders` (`finance_handoff_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_finance_audit_id` ON `purchase_orders` (`finance_audit_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_finance_prepared_by_user_id` ON `purchase_orders` (`finance_prepared_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `purchase_order_items` (
                    `poItemId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `purchase_order_id` INTEGER NOT NULL,
                    `inventory_item_id` INTEGER,
                    `description` TEXT NOT NULL,
                    `unit_of_measurement` TEXT NOT NULL,
                    `ordered_quantity` REAL NOT NULL,
                    `received_accepted_quantity` REAL NOT NULL DEFAULT 0,
                    `damaged_quantity` REAL NOT NULL DEFAULT 0,
                    `missing_quantity` REAL NOT NULL DEFAULT 0,
                    `unit_price_cents` INTEGER NOT NULL,
                    `line_total_cents` INTEGER NOT NULL,
                    FOREIGN KEY(`purchase_order_id`) REFERENCES `purchase_orders`(`purchaseOrderId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`inventory_item_id`) REFERENCES `inventory_items`(`itemId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_order_items_purchase_order_id` ON `purchase_order_items` (`purchase_order_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_order_items_inventory_item_id` ON `purchase_order_items` (`inventory_item_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `goods_receipts` (
                    `goodsReceiptId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `receipt_reference` TEXT NOT NULL,
                    `purchase_order_id` INTEGER NOT NULL,
                    `receiving_officer_user_id` INTEGER NOT NULL,
                    `received_date_epoch_day` INTEGER NOT NULL,
                    `delivery_note_reference` TEXT NOT NULL,
                    `overall_condition` TEXT NOT NULL,
                    `notes` TEXT NOT NULL,
                    `evidence_file_name` TEXT,
                    `evidence_relative_path` TEXT,
                    `evidence_mime_type` TEXT,
                    `evidence_size_bytes` INTEGER,
                    `inventory_updated_count` INTEGER NOT NULL DEFAULT 0,
                    `recorded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`purchase_order_id`) REFERENCES `purchase_orders`(`purchaseOrderId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`receiving_officer_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_goods_receipts_receipt_reference` ON `goods_receipts` (`receipt_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_goods_receipts_purchase_order_id` ON `goods_receipts` (`purchase_order_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_goods_receipts_receiving_officer_user_id` ON `goods_receipts` (`receiving_officer_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_goods_receipts_received_date_epoch_day` ON `goods_receipts` (`received_date_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `goods_receipt_items` (
                    `goodsReceiptItemId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `goods_receipt_id` INTEGER NOT NULL,
                    `purchase_order_item_id` INTEGER NOT NULL,
                    `inventory_item_id` INTEGER,
                    `description` TEXT NOT NULL,
                    `received_quantity` REAL NOT NULL,
                    `accepted_quantity` REAL NOT NULL,
                    `damaged_quantity` REAL NOT NULL,
                    `missing_quantity` REAL NOT NULL,
                    `unit_cost_cents` INTEGER NOT NULL,
                    `notes` TEXT,
                    FOREIGN KEY(`goods_receipt_id`) REFERENCES `goods_receipts`(`goodsReceiptId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`purchase_order_item_id`) REFERENCES `purchase_order_items`(`poItemId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`inventory_item_id`) REFERENCES `inventory_items`(`itemId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_goods_receipt_items_goods_receipt_id` ON `goods_receipt_items` (`goods_receipt_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_goods_receipt_items_purchase_order_item_id` ON `goods_receipt_items` (`purchase_order_item_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_goods_receipt_items_inventory_item_id` ON `goods_receipt_items` (`inventory_item_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `procurement_approvals` (
                    `approvalId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `procurement_request_id` INTEGER NOT NULL,
                    `purchase_order_id` INTEGER,
                    `approval_stage` TEXT NOT NULL,
                    `decision` TEXT NOT NULL,
                    `approver_user_id` INTEGER NOT NULL,
                    `approver_role_code` TEXT NOT NULL,
                    `comments` TEXT NOT NULL,
                    `decided_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`procurement_request_id`) REFERENCES `procurement_requests`(`procurementRequestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`purchase_order_id`) REFERENCES `purchase_orders`(`purchaseOrderId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`approver_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_approvals_procurement_request_id` ON `procurement_approvals` (`procurement_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_approvals_purchase_order_id` ON `procurement_approvals` (`purchase_order_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_approvals_approver_user_id` ON `procurement_approvals` (`approver_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_approvals_approval_stage` ON `procurement_approvals` (`approval_stage`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `procurement_status_history` (
                    `historyId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `procurement_request_id` INTEGER NOT NULL,
                    `purchase_order_id` INTEGER,
                    `previous_status` TEXT,
                    `new_status` TEXT NOT NULL,
                    `changed_by_user_id` INTEGER NOT NULL,
                    `change_reason` TEXT NOT NULL,
                    `changed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`procurement_request_id`) REFERENCES `procurement_requests`(`procurementRequestId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`purchase_order_id`) REFERENCES `purchase_orders`(`purchaseOrderId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`changed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_status_history_procurement_request_id` ON `procurement_status_history` (`procurement_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_status_history_purchase_order_id` ON `procurement_status_history` (`purchase_order_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_status_history_changed_by_user_id` ON `procurement_status_history` (`changed_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_procurement_status_history_changed_at_epoch_millis` ON `procurement_status_history` (`changed_at_epoch_millis`)")
        }
    }

    val MIGRATION_15_16 = object : Migration(15, 16) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `compliance_requirements` (
                    `requirementId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `requirement_code` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `policy_reference` TEXT NOT NULL,
                    `category` TEXT NOT NULL,
                    `responsible_department_id` INTEGER NOT NULL,
                    `responsible_user_id` INTEGER,
                    `due_date_epoch_day` INTEGER NOT NULL,
                    `evidence_requirements` TEXT NOT NULL,
                    `status` TEXT NOT NULL DEFAULT 'OPEN',
                    `last_reviewed_at_epoch_millis` INTEGER,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_by_user_id` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`responsible_department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`responsible_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_compliance_requirements_requirement_code` ON `compliance_requirements` (`requirement_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_compliance_requirements_responsible_department_id` ON `compliance_requirements` (`responsible_department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_compliance_requirements_responsible_user_id` ON `compliance_requirements` (`responsible_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_compliance_requirements_created_by_user_id` ON `compliance_requirements` (`created_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_compliance_requirements_status` ON `compliance_requirements` (`status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_compliance_requirements_due_date_epoch_day` ON `compliance_requirements` (`due_date_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `compliance_evidence` (
                    `evidenceId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `requirement_id` INTEGER NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `file_name` TEXT NOT NULL,
                    `relative_storage_path` TEXT NOT NULL,
                    `mime_type` TEXT NOT NULL,
                    `file_size_bytes` INTEGER NOT NULL,
                    `evidence_status` TEXT NOT NULL DEFAULT 'PENDING_REVIEW',
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `uploaded_by_user_id` INTEGER NOT NULL,
                    `uploaded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`requirement_id`) REFERENCES `compliance_requirements`(`requirementId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_compliance_evidence_requirement_id` ON `compliance_evidence` (`requirement_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_compliance_evidence_uploaded_by_user_id` ON `compliance_evidence` (`uploaded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_compliance_evidence_evidence_status` ON `compliance_evidence` (`evidence_status`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `compliance_reviews` (
                    `reviewId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `requirement_id` INTEGER NOT NULL,
                    `evidence_id` INTEGER,
                    `reviewer_user_id` INTEGER NOT NULL,
                    `reviewer_role_code` TEXT NOT NULL,
                    `decision` TEXT NOT NULL,
                    `previous_requirement_status` TEXT NOT NULL,
                    `resulting_requirement_status` TEXT NOT NULL,
                    `review_notes` TEXT NOT NULL,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `reviewed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`requirement_id`) REFERENCES `compliance_requirements`(`requirementId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`evidence_id`) REFERENCES `compliance_evidence`(`evidenceId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`reviewer_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_compliance_reviews_requirement_id` ON `compliance_reviews` (`requirement_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_compliance_reviews_evidence_id` ON `compliance_reviews` (`evidence_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_compliance_reviews_reviewer_user_id` ON `compliance_reviews` (`reviewer_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_compliance_reviews_reviewed_at_epoch_millis` ON `compliance_reviews` (`reviewed_at_epoch_millis`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `risks` (
                    `riskId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `risk_code` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `category` TEXT NOT NULL,
                    `likelihood` INTEGER NOT NULL,
                    `impact` INTEGER NOT NULL,
                    `scoring_method` TEXT NOT NULL,
                    `score_value` INTEGER NOT NULL,
                    `rating` TEXT NOT NULL,
                    `calculation_explanation` TEXT NOT NULL,
                    `responsible_department_id` INTEGER NOT NULL,
                    `owner_user_id` INTEGER,
                    `mitigation_summary` TEXT NOT NULL,
                    `review_date_epoch_day` INTEGER NOT NULL,
                    `status` TEXT NOT NULL DEFAULT 'OPEN',
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_by_user_id` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`responsible_department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`owner_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_risks_risk_code` ON `risks` (`risk_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_risks_responsible_department_id` ON `risks` (`responsible_department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_risks_owner_user_id` ON `risks` (`owner_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_risks_created_by_user_id` ON `risks` (`created_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_risks_rating` ON `risks` (`rating`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_risks_status` ON `risks` (`status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_risks_review_date_epoch_day` ON `risks` (`review_date_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `risk_mitigations` (
                    `mitigationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `risk_id` INTEGER NOT NULL,
                    `control_title` TEXT NOT NULL,
                    `action_plan` TEXT NOT NULL,
                    `owner_user_id` INTEGER,
                    `target_date_epoch_day` INTEGER NOT NULL,
                    `mitigation_status` TEXT NOT NULL DEFAULT 'PLANNED',
                    `effectiveness_note` TEXT,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`risk_id`) REFERENCES `risks`(`riskId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`owner_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_risk_mitigations_risk_id` ON `risk_mitigations` (`risk_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_risk_mitigations_owner_user_id` ON `risk_mitigations` (`owner_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_risk_mitigations_mitigation_status` ON `risk_mitigations` (`mitigation_status`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `risk_reviews` (
                    `riskReviewId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `risk_id` INTEGER NOT NULL,
                    `reviewer_user_id` INTEGER NOT NULL,
                    `reviewer_role_code` TEXT NOT NULL,
                    `previous_rating` TEXT NOT NULL,
                    `new_rating` TEXT NOT NULL,
                    `assessed_likelihood` INTEGER NOT NULL,
                    `assessed_impact` INTEGER NOT NULL,
                    `assessed_score` INTEGER NOT NULL,
                    `scoring_method` TEXT NOT NULL,
                    `resulting_status` TEXT NOT NULL,
                    `review_notes` TEXT NOT NULL,
                    `next_review_date_epoch_day` INTEGER NOT NULL,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `reviewed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`risk_id`) REFERENCES `risks`(`riskId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`reviewer_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_risk_reviews_risk_id` ON `risk_reviews` (`risk_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_risk_reviews_reviewer_user_id` ON `risk_reviews` (`reviewer_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_risk_reviews_reviewed_at_epoch_millis` ON `risk_reviews` (`reviewed_at_epoch_millis`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `corrective_actions` (
                    `actionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `action_code` TEXT NOT NULL,
                    `compliance_requirement_id` INTEGER,
                    `risk_id` INTEGER,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `responsible_department_id` INTEGER NOT NULL,
                    `assigned_employee_user_id` INTEGER,
                    `due_date_epoch_day` INTEGER NOT NULL,
                    `progress_percentage` INTEGER NOT NULL DEFAULT 0,
                    `progress_notes` TEXT NOT NULL DEFAULT '',
                    `status` TEXT NOT NULL DEFAULT 'OPEN',
                    `evidence_title` TEXT,
                    `evidence_file_name` TEXT,
                    `evidence_relative_path` TEXT,
                    `evidence_mime_type` TEXT,
                    `evidence_size_bytes` INTEGER,
                    `evidence_uploaded_by_user_id` INTEGER,
                    `evidence_uploaded_at_epoch_millis` INTEGER,
                    `evidence_review_decision` TEXT,
                    `evidence_review_notes` TEXT,
                    `evidence_reviewed_by_user_id` INTEGER,
                    `evidence_reviewed_at_epoch_millis` INTEGER,
                    `closure_notes` TEXT,
                    `closed_by_user_id` INTEGER,
                    `closed_at_epoch_millis` INTEGER,
                    `action_history_log` TEXT NOT NULL DEFAULT '',
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_by_user_id` INTEGER NOT NULL,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`compliance_requirement_id`) REFERENCES `compliance_requirements`(`requirementId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`risk_id`) REFERENCES `risks`(`riskId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`responsible_department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`assigned_employee_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`evidence_uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`evidence_reviewed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`closed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_corrective_actions_action_code` ON `corrective_actions` (`action_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_corrective_actions_compliance_requirement_id` ON `corrective_actions` (`compliance_requirement_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_corrective_actions_risk_id` ON `corrective_actions` (`risk_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_corrective_actions_responsible_department_id` ON `corrective_actions` (`responsible_department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_corrective_actions_assigned_employee_user_id` ON `corrective_actions` (`assigned_employee_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_corrective_actions_created_by_user_id` ON `corrective_actions` (`created_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_corrective_actions_evidence_uploaded_by_user_id` ON `corrective_actions` (`evidence_uploaded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_corrective_actions_evidence_reviewed_by_user_id` ON `corrective_actions` (`evidence_reviewed_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_corrective_actions_closed_by_user_id` ON `corrective_actions` (`closed_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_corrective_actions_status` ON `corrective_actions` (`status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_corrective_actions_due_date_epoch_day` ON `corrective_actions` (`due_date_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `performance_indicators` (
                    `indicatorId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `indicator_code` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `category` TEXT NOT NULL,
                    `responsible_department_id` INTEGER NOT NULL,
                    `owner_user_id` INTEGER,
                    `unit_of_measurement` TEXT NOT NULL,
                    `direction` TEXT NOT NULL DEFAULT 'HIGHER_IS_BETTER',
                    `reporting_frequency` TEXT NOT NULL DEFAULT 'QUARTERLY',
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`responsible_department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`owner_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_performance_indicators_indicator_code` ON `performance_indicators` (`indicator_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_indicators_responsible_department_id` ON `performance_indicators` (`responsible_department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_indicators_owner_user_id` ON `performance_indicators` (`owner_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_indicators_is_active` ON `performance_indicators` (`is_active`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `performance_targets` (
                    `targetId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `indicator_id` INTEGER NOT NULL,
                    `reporting_period` TEXT NOT NULL,
                    `target_value` REAL NOT NULL,
                    `warning_threshold_value` REAL NOT NULL,
                    `period_start_epoch_day` INTEGER NOT NULL,
                    `period_end_epoch_day` INTEGER NOT NULL,
                    `target_rationale` TEXT NOT NULL DEFAULT '',
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `set_by_user_id` INTEGER,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`indicator_id`) REFERENCES `performance_indicators`(`indicatorId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`set_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_performance_targets_indicator_id_reporting_period` ON `performance_targets` (`indicator_id`, `reporting_period`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_targets_indicator_id` ON `performance_targets` (`indicator_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_targets_set_by_user_id` ON `performance_targets` (`set_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_targets_reporting_period` ON `performance_targets` (`reporting_period`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `performance_results` (
                    `resultId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `indicator_id` INTEGER NOT NULL,
                    `target_id` INTEGER,
                    `reporting_period` TEXT NOT NULL,
                    `actual_value` REAL NOT NULL,
                    `data_classification` TEXT NOT NULL DEFAULT 'ACTUAL_VERIFIED',
                    `performance_status` TEXT NOT NULL DEFAULT 'ON_TRACK',
                    `calculation_note` TEXT NOT NULL DEFAULT '',
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `recorded_by_user_id` INTEGER NOT NULL,
                    `recorded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`indicator_id`) REFERENCES `performance_indicators`(`indicatorId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`target_id`) REFERENCES `performance_targets`(`targetId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_results_indicator_id` ON `performance_results` (`indicator_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_results_target_id` ON `performance_results` (`target_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_results_recorded_by_user_id` ON `performance_results` (`recorded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_results_reporting_period` ON `performance_results` (`reporting_period`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_results_data_classification` ON `performance_results` (`data_classification`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_results_performance_status` ON `performance_results` (`performance_status`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `performance_evidence` (
                    `evidenceId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `result_id` INTEGER NOT NULL,
                    `indicator_id` INTEGER NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `file_name` TEXT NOT NULL,
                    `relative_storage_path` TEXT NOT NULL,
                    `mime_type` TEXT NOT NULL,
                    `file_size_bytes` INTEGER NOT NULL,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `uploaded_by_user_id` INTEGER NOT NULL,
                    `uploaded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`result_id`) REFERENCES `performance_results`(`resultId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`indicator_id`) REFERENCES `performance_indicators`(`indicatorId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_evidence_result_id` ON `performance_evidence` (`result_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_evidence_indicator_id` ON `performance_evidence` (`indicator_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_performance_evidence_uploaded_by_user_id` ON `performance_evidence` (`uploaded_by_user_id`)")
        }
    }

    val MIGRATION_16_17: Migration = object : Migration(16, 17) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `work_shifts` (
                    `shiftId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `shift_code` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `department_id` INTEGER NOT NULL,
                    `location_name` TEXT NOT NULL,
                    `shift_date_epoch_day` INTEGER NOT NULL,
                    `start_minutes_of_day` INTEGER NOT NULL,
                    `end_minutes_of_day` INTEGER NOT NULL,
                    `shift_status` TEXT NOT NULL DEFAULT 'SCHEDULED',
                    `supervisor_user_id` INTEGER,
                    `notes` TEXT NOT NULL DEFAULT '',
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_by_user_id` INTEGER NOT NULL,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`supervisor_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_work_shifts_shift_code` ON `work_shifts` (`shift_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_work_shifts_department_id` ON `work_shifts` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_work_shifts_supervisor_user_id` ON `work_shifts` (`supervisor_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_work_shifts_created_by_user_id` ON `work_shifts` (`created_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_work_shifts_shift_date_epoch_day` ON `work_shifts` (`shift_date_epoch_day`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_work_shifts_shift_status` ON `work_shifts` (`shift_status`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `shift_assignments` (
                    `shiftAssignmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `shift_id` INTEGER NOT NULL,
                    `employee_user_id` INTEGER NOT NULL,
                    `assigned_role_label` TEXT NOT NULL DEFAULT 'CREW_MEMBER',
                    `assignment_status` TEXT NOT NULL DEFAULT 'SCHEDULED',
                    `acknowledged_at_epoch_millis` INTEGER,
                    `notes` TEXT NOT NULL DEFAULT '',
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `assigned_by_user_id` INTEGER NOT NULL,
                    `assigned_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`shift_id`) REFERENCES `work_shifts`(`shiftId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`employee_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`assigned_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_shift_assignments_shift_id` ON `shift_assignments` (`shift_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_shift_assignments_employee_user_id` ON `shift_assignments` (`employee_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_shift_assignments_assigned_by_user_id` ON `shift_assignments` (`assigned_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_shift_assignments_assignment_status` ON `shift_assignments` (`assignment_status`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `employee_attendance` (
                    `attendanceId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `employee_user_id` INTEGER NOT NULL,
                    `shift_id` INTEGER,
                    `attendance_date_epoch_day` INTEGER NOT NULL,
                    `clock_in_epoch_millis` INTEGER,
                    `clock_out_epoch_millis` INTEGER,
                    `attendance_status` TEXT NOT NULL,
                    `reason_note` TEXT NOT NULL DEFAULT '',
                    `is_local_prototype_record` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `recorded_by_user_id` INTEGER NOT NULL,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`employee_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`shift_id`) REFERENCES `work_shifts`(`shiftId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`recorded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_attendance_employee_user_id` ON `employee_attendance` (`employee_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_attendance_shift_id` ON `employee_attendance` (`shift_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_attendance_recorded_by_user_id` ON `employee_attendance` (`recorded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_attendance_attendance_date_epoch_day` ON `employee_attendance` (`attendance_date_epoch_day`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_employee_attendance_attendance_status` ON `employee_attendance` (`attendance_status`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `workforce_availability` (
                    `availabilityId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `employee_user_id` INTEGER NOT NULL,
                    `department_id` INTEGER,
                    `start_date_epoch_day` INTEGER NOT NULL,
                    `end_date_epoch_day` INTEGER NOT NULL,
                    `availability_type` TEXT NOT NULL,
                    `approval_status` TEXT NOT NULL DEFAULT 'PENDING',
                    `reason` TEXT NOT NULL,
                    `approved_by_user_id` INTEGER,
                    `approved_at_epoch_millis` INTEGER,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_by_user_id` INTEGER NOT NULL,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`employee_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`approved_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_workforce_availability_employee_user_id` ON `workforce_availability` (`employee_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_workforce_availability_department_id` ON `workforce_availability` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_workforce_availability_approved_by_user_id` ON `workforce_availability` (`approved_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_workforce_availability_created_by_user_id` ON `workforce_availability` (`created_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_workforce_availability_approval_status` ON `workforce_availability` (`approval_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_workforce_availability_start_date_epoch_day` ON `workforce_availability` (`start_date_epoch_day`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_workforce_availability_end_date_epoch_day` ON `workforce_availability` (`end_date_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `field_tasks` (
                    `taskId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `task_reference` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `department_id` INTEGER NOT NULL,
                    `location_description` TEXT NOT NULL,
                    `latitude` REAL,
                    `longitude` REAL,
                    `priority` TEXT NOT NULL DEFAULT 'MEDIUM',
                    `due_date_epoch_day` INTEGER NOT NULL,
                    `task_category` TEXT NOT NULL DEFAULT 'FIELD_INSPECTION',
                    `linked_maintenance_request_id` INTEGER,
                    `required_team_label` TEXT NOT NULL DEFAULT '',
                    `task_status` TEXT NOT NULL DEFAULT 'UNASSIGNED',
                    `completion_summary` TEXT,
                    `materials_used_summary` TEXT,
                    `supervisor_review_notes` TEXT,
                    `reviewed_by_user_id` INTEGER,
                    `reviewed_at_epoch_millis` INTEGER,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_by_user_id` INTEGER NOT NULL,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`linked_maintenance_request_id`) REFERENCES `maintenance_requests`(`requestId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`reviewed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_field_tasks_task_reference` ON `field_tasks` (`task_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_tasks_department_id` ON `field_tasks` (`department_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_tasks_linked_maintenance_request_id` ON `field_tasks` (`linked_maintenance_request_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_tasks_reviewed_by_user_id` ON `field_tasks` (`reviewed_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_tasks_created_by_user_id` ON `field_tasks` (`created_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_tasks_task_status` ON `field_tasks` (`task_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_tasks_priority` ON `field_tasks` (`priority`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_tasks_due_date_epoch_day` ON `field_tasks` (`due_date_epoch_day`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `field_task_assignments` (
                    `taskAssignmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `task_id` INTEGER NOT NULL,
                    `employee_user_id` INTEGER NOT NULL,
                    `team_name` TEXT NOT NULL DEFAULT '',
                    `assignment_role` TEXT NOT NULL DEFAULT 'LEAD',
                    `assignment_status` TEXT NOT NULL DEFAULT 'ACTIVE',
                    `acknowledged_at_epoch_millis` INTEGER,
                    `reassignment_reason` TEXT,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `assigned_by_user_id` INTEGER NOT NULL,
                    `assigned_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`task_id`) REFERENCES `field_tasks`(`taskId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`employee_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`assigned_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_task_assignments_task_id` ON `field_task_assignments` (`task_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_task_assignments_employee_user_id` ON `field_task_assignments` (`employee_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_task_assignments_assigned_by_user_id` ON `field_task_assignments` (`assigned_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_task_assignments_is_active` ON `field_task_assignments` (`is_active`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `field_task_updates` (
                    `taskUpdateId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `task_id` INTEGER NOT NULL,
                    `updated_by_user_id` INTEGER NOT NULL,
                    `update_type` TEXT NOT NULL,
                    `progress_percentage` INTEGER NOT NULL DEFAULT 0,
                    `progress_note` TEXT NOT NULL,
                    `materials_used_summary` TEXT NOT NULL DEFAULT '',
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`task_id`) REFERENCES `field_tasks`(`taskId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`updated_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_task_updates_task_id` ON `field_task_updates` (`task_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_task_updates_updated_by_user_id` ON `field_task_updates` (`updated_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_task_updates_created_at_epoch_millis` ON `field_task_updates` (`created_at_epoch_millis`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `field_task_evidence` (
                    `taskEvidenceId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `task_id` INTEGER NOT NULL,
                    `evidence_type` TEXT NOT NULL,
                    `caption` TEXT NOT NULL,
                    `file_name` TEXT NOT NULL,
                    `relative_storage_path` TEXT NOT NULL,
                    `mime_type` TEXT NOT NULL,
                    `file_size_bytes` INTEGER NOT NULL,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `uploaded_by_user_id` INTEGER NOT NULL,
                    `uploaded_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`task_id`) REFERENCES `field_tasks`(`taskId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`uploaded_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_task_evidence_task_id` ON `field_task_evidence` (`task_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_task_evidence_uploaded_by_user_id` ON `field_task_evidence` (`uploaded_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_task_evidence_evidence_type` ON `field_task_evidence` (`evidence_type`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `field_task_status_history` (
                    `historyId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `task_id` INTEGER NOT NULL,
                    `previous_status` TEXT NOT NULL,
                    `new_status` TEXT NOT NULL,
                    `changed_by_user_id` INTEGER NOT NULL,
                    `actor_role_code` TEXT NOT NULL,
                    `change_notes` TEXT NOT NULL,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `changed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`task_id`) REFERENCES `field_tasks`(`taskId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`changed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_task_status_history_task_id` ON `field_task_status_history` (`task_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_task_status_history_changed_by_user_id` ON `field_task_status_history` (`changed_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_field_task_status_history_changed_at_epoch_millis` ON `field_task_status_history` (`changed_at_epoch_millis`)")
        }
    }

    val MIGRATION_17_18 = object : Migration(17, 18) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `audit_logs` (
                    `auditLogId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `actor_user_id` INTEGER,
                    `actor_name` TEXT NOT NULL,
                    `actor_email` TEXT NOT NULL,
                    `actor_role_code` TEXT NOT NULL,
                    `action_type` TEXT NOT NULL,
                    `module_code` TEXT NOT NULL,
                    `record_reference` TEXT NOT NULL,
                    `target_user_id` INTEGER,
                    `summary` TEXT NOT NULL,
                    `details` TEXT NOT NULL,
                    `is_immutable_record` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`actor_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`target_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_logs_actor_user_id` ON `audit_logs` (`actor_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_logs_target_user_id` ON `audit_logs` (`target_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_logs_action_type` ON `audit_logs` (`action_type`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_logs_module_code` ON `audit_logs` (`module_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_logs_record_reference` ON `audit_logs` (`record_reference`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_logs_created_at_epoch_millis` ON `audit_logs` (`created_at_epoch_millis`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `security_events` (
                    `securityEventId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `event_type` TEXT NOT NULL,
                    `severity` TEXT NOT NULL,
                    `actor_user_id` INTEGER,
                    `actor_identifier` TEXT NOT NULL,
                    `actor_role_code` TEXT NOT NULL,
                    `module_code` TEXT NOT NULL,
                    `record_reference` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `resolution_status` TEXT NOT NULL DEFAULT 'OPEN',
                    `reviewed_by_user_id` INTEGER,
                    `review_notes` TEXT,
                    `reviewed_at_epoch_millis` INTEGER,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`actor_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL,
                    FOREIGN KEY(`reviewed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_security_events_actor_user_id` ON `security_events` (`actor_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_security_events_reviewed_by_user_id` ON `security_events` (`reviewed_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_security_events_event_type` ON `security_events` (`event_type`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_security_events_severity` ON `security_events` (`severity`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_security_events_module_code` ON `security_events` (`module_code`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_security_events_resolution_status` ON `security_events` (`resolution_status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_security_events_created_at_epoch_millis` ON `security_events` (`created_at_epoch_millis`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `role_permissions` (
                    `role_id` INTEGER NOT NULL,
                    `permission_id` INTEGER NOT NULL,
                    `is_granted` INTEGER NOT NULL DEFAULT 1,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `updated_by_user_id` INTEGER,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    PRIMARY KEY(`role_id`, `permission_id`),
                    FOREIGN KEY(`role_id`) REFERENCES `roles`(`roleId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`permission_id`) REFERENCES `permissions`(`permissionId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`updated_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_role_permissions_role_id` ON `role_permissions` (`role_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_role_permissions_permission_id` ON `role_permissions` (`permission_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_role_permissions_updated_by_user_id` ON `role_permissions` (`updated_by_user_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `user_role_history` (
                    `roleHistoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `user_id` INTEGER NOT NULL,
                    `role_id` INTEGER NOT NULL,
                    `role_code` TEXT NOT NULL,
                    `change_action` TEXT NOT NULL,
                    `reason` TEXT NOT NULL,
                    `changed_by_user_id` INTEGER,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `changed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`role_id`) REFERENCES `roles`(`roleId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`changed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_role_history_user_id` ON `user_role_history` (`user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_role_history_role_id` ON `user_role_history` (`role_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_role_history_changed_by_user_id` ON `user_role_history` (`changed_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_role_history_change_action` ON `user_role_history` (`change_action`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_role_history_changed_at_epoch_millis` ON `user_role_history` (`changed_at_epoch_millis`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `account_status_history` (
                    `statusHistoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `user_id` INTEGER NOT NULL,
                    `previous_status` TEXT NOT NULL,
                    `new_status` TEXT NOT NULL,
                    `previous_is_active` INTEGER NOT NULL,
                    `new_is_active` INTEGER NOT NULL,
                    `reason` TEXT NOT NULL,
                    `changed_by_user_id` INTEGER,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `changed_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`changed_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_account_status_history_user_id` ON `account_status_history` (`user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_account_status_history_changed_by_user_id` ON `account_status_history` (`changed_by_user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_account_status_history_changed_at_epoch_millis` ON `account_status_history` (`changed_at_epoch_millis`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `system_settings` (
                    `settingId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `setting_key` TEXT NOT NULL,
                    `setting_category` TEXT NOT NULL,
                    `setting_label` TEXT NOT NULL,
                    `setting_value` TEXT NOT NULL,
                    `value_type` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `is_sensitive` INTEGER NOT NULL DEFAULT 0,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `updated_by_user_id` INTEGER,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`updated_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_system_settings_setting_key` ON `system_settings` (`setting_key`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_system_settings_setting_category` ON `system_settings` (`setting_category`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_system_settings_updated_by_user_id` ON `system_settings` (`updated_by_user_id`)")
        }
    }

    val MIGRATION_18_19 = object : Migration(18, 19) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `candidate_profiles` (
                    `candidateProfileId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `user_id` INTEGER NOT NULL,
                    `national_id_number` TEXT,
                    `residential_address` TEXT NOT NULL DEFAULT '',
                    `preferred_city_or_ward` TEXT NOT NULL DEFAULT '',
                    `professional_summary` TEXT NOT NULL DEFAULT '',
                    `highest_qualification_summary` TEXT NOT NULL DEFAULT '',
                    `years_experience_total` INTEGER NOT NULL DEFAULT 0,
                    `is_profile_complete` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    `updated_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_candidate_profiles_user_id` ON `candidate_profiles` (`user_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_candidate_profiles_national_id_number` ON `candidate_profiles` (`national_id_number`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `candidate_qualifications` (
                    `qualificationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `candidate_profile_id` INTEGER NOT NULL,
                    `qualification_title` TEXT NOT NULL,
                    `institution_name` TEXT NOT NULL,
                    `nqf_or_level` TEXT NOT NULL,
                    `completion_year` TEXT NOT NULL,
                    `is_completed` INTEGER NOT NULL DEFAULT 1,
                    FOREIGN KEY(`candidate_profile_id`) REFERENCES `candidate_profiles`(`candidateProfileId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_candidate_qualifications_candidate_profile_id` ON `candidate_qualifications` (`candidate_profile_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `candidate_employment_history` (
                    `employmentHistoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `candidate_profile_id` INTEGER NOT NULL,
                    `employer_name` TEXT NOT NULL,
                    `job_title` TEXT NOT NULL,
                    `start_date_label` TEXT NOT NULL,
                    `end_date_label` TEXT NOT NULL,
                    `is_current_role` INTEGER NOT NULL DEFAULT 0,
                    `key_duties` TEXT NOT NULL,
                    FOREIGN KEY(`candidate_profile_id`) REFERENCES `candidate_profiles`(`candidateProfileId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_candidate_employment_history_candidate_profile_id` ON `candidate_employment_history` (`candidate_profile_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `candidate_skills` (
                    `skillId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `candidate_profile_id` INTEGER NOT NULL,
                    `skill_name` TEXT NOT NULL,
                    `proficiency_level` TEXT NOT NULL DEFAULT 'INTERMEDIATE',
                    `years_experience` INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY(`candidate_profile_id`) REFERENCES `candidate_profiles`(`candidateProfileId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_candidate_skills_candidate_profile_id` ON `candidate_skills` (`candidate_profile_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `candidate_licences` (
                    `licenceId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `candidate_profile_id` INTEGER NOT NULL,
                    `licence_name` TEXT NOT NULL,
                    `licence_code` TEXT NOT NULL DEFAULT '',
                    `issuing_authority` TEXT NOT NULL,
                    `licence_number` TEXT,
                    `issued_date_epoch_day` INTEGER,
                    `expiry_date_epoch_day` INTEGER,
                    `is_active` INTEGER NOT NULL DEFAULT 1,
                    FOREIGN KEY(`candidate_profile_id`) REFERENCES `candidate_profiles`(`candidateProfileId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_candidate_licences_candidate_profile_id` ON `candidate_licences` (`candidate_profile_id`)")

            db.execSQL("ALTER TABLE `interviews` ADD COLUMN `candidate_response_status` TEXT NOT NULL DEFAULT 'PENDING'")
            db.execSQL("ALTER TABLE `interviews` ADD COLUMN `candidate_response_notes` TEXT")
            db.execSQL("ALTER TABLE `interviews` ADD COLUMN `candidate_responded_at_epoch_millis` INTEGER")

            db.execSQL("ALTER TABLE `job_applications` ADD COLUMN `correction_requested` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE `job_applications` ADD COLUMN `correction_request_reason` TEXT")
            db.execSQL("ALTER TABLE `job_applications` ADD COLUMN `offer_status` TEXT NOT NULL DEFAULT 'NONE'")
            db.execSQL("ALTER TABLE `job_applications` ADD COLUMN `offer_salary_cents` INTEGER")
            db.execSQL("ALTER TABLE `job_applications` ADD COLUMN `offer_start_date_epoch_day` INTEGER")
            db.execSQL("ALTER TABLE `job_applications` ADD COLUMN `offer_notes` TEXT")
            db.execSQL("ALTER TABLE `job_applications` ADD COLUMN `offer_issued_at_epoch_millis` INTEGER")
            db.execSQL("ALTER TABLE `job_applications` ADD COLUMN `offer_responded_at_epoch_millis` INTEGER")
            db.execSQL("ALTER TABLE `job_applications` ADD COLUMN `converted_employee_profile_id` INTEGER")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_job_applications_converted_employee_profile_id` ON `job_applications` (`converted_employee_profile_id`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `invoice_credit_notes` (
                    `creditNoteId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `credit_note_number` TEXT NOT NULL,
                    `invoice_id` INTEGER NOT NULL,
                    `amount_cents` INTEGER NOT NULL,
                    `reason` TEXT NOT NULL,
                    `is_full_reversal` INTEGER NOT NULL DEFAULT 0,
                    `created_by_user_id` INTEGER NOT NULL,
                    `is_demonstration_data` INTEGER NOT NULL DEFAULT 0,
                    `created_at_epoch_millis` INTEGER NOT NULL,
                    FOREIGN KEY(`invoice_id`) REFERENCES `invoices`(`invoiceId`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`created_by_user_id`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_invoice_credit_notes_credit_note_number` ON `invoice_credit_notes` (`credit_note_number`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoice_credit_notes_invoice_id` ON `invoice_credit_notes` (`invoice_id`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoice_credit_notes_created_by_user_id` ON `invoice_credit_notes` (`created_by_user_id`)")
        }
    }

    val ALL_MIGRATIONS: Array<Migration> = arrayOf(
        MIGRATION_1_2,
        MIGRATION_2_3,
        MIGRATION_3_4,
        MIGRATION_4_5,
        MIGRATION_5_6,
        MIGRATION_6_7,
        MIGRATION_7_8,
        MIGRATION_8_9,
        MIGRATION_9_10,
        MIGRATION_10_11,
        MIGRATION_11_12,
        MIGRATION_12_13,
        MIGRATION_13_14,
        MIGRATION_14_15,
        MIGRATION_15_16,
        MIGRATION_16_17,
        MIGRATION_17_18,
        MIGRATION_18_19
    )
}
