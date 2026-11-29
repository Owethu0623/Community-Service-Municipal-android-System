package com.municipal.msmp.di

import android.content.Context
import com.municipal.msmp.core.preferences.AuthPreferences
import com.municipal.msmp.core.security.PasswordHasher
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.repository.CitizenDashboardRepositoryImpl
import com.municipal.msmp.data.repository.ComplaintsAppealsRepositoryImpl
import com.municipal.msmp.data.repository.ComplianceRiskPerformanceRepositoryImpl
import com.municipal.msmp.data.repository.DocumentRepositoryImpl
import com.municipal.msmp.data.repository.EmployeeDepartmentRepositoryImpl
import com.municipal.msmp.data.repository.FacilityBookingRepositoryImpl
import com.municipal.msmp.data.repository.FinanceRepositoryImpl
import com.municipal.msmp.data.repository.FleetRepositoryImpl
import com.municipal.msmp.data.repository.GisAssetRepositoryImpl
import com.municipal.msmp.data.repository.IdentityRepositoryImpl
import com.municipal.msmp.data.repository.InventoryRepositoryImpl
import com.municipal.msmp.data.repository.LocalDemoAuthRepository
import com.municipal.msmp.data.repository.MaintenanceRepositoryImpl
import com.municipal.msmp.data.repository.MaintenanceWorkflowRepositoryImpl
import com.municipal.msmp.data.repository.NotificationRepositoryImpl
import com.municipal.msmp.data.repository.ProcurementRepositoryImpl
import com.municipal.msmp.data.repository.ProjectRepositoryImpl
import com.municipal.msmp.data.repository.RecruitmentRepositoryImpl
import com.municipal.msmp.data.repository.SystemAdminRepositoryImpl
import com.municipal.msmp.data.repository.WorkforceSchedulingRepositoryImpl
import com.municipal.msmp.domain.repository.AuthRepository
import com.municipal.msmp.domain.repository.CitizenDashboardRepository
import com.municipal.msmp.domain.repository.ComplaintsAppealsRepository
import com.municipal.msmp.domain.repository.ComplianceRiskPerformanceRepository
import com.municipal.msmp.domain.repository.DocumentRepository
import com.municipal.msmp.domain.repository.EmployeeDepartmentRepository
import com.municipal.msmp.domain.repository.FacilityBookingRepository
import com.municipal.msmp.domain.repository.FinanceRepository
import com.municipal.msmp.domain.repository.FleetRepository
import com.municipal.msmp.domain.repository.GisAssetRepository
import com.municipal.msmp.domain.repository.IdentityRepository
import com.municipal.msmp.domain.repository.InventoryRepository
import com.municipal.msmp.domain.repository.MaintenanceRepository
import com.municipal.msmp.domain.repository.MaintenanceWorkflowRepository
import com.municipal.msmp.domain.repository.NotificationRepository
import com.municipal.msmp.domain.repository.ProcurementRepository
import com.municipal.msmp.domain.repository.ProjectRepository
import com.municipal.msmp.domain.repository.RecruitmentRepository
import com.municipal.msmp.domain.repository.SystemAdminRepository
import com.municipal.msmp.domain.repository.WorkforceSchedulingRepository

/**
 * Application-scoped dependency container for MSMP.
 *
 * Centralizes instantiation of Room database, repositories, security utilities, and
 * session state so screens and ViewModels remain decoupled from concrete implementations.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val database: MsmpDatabase by lazy {
        MsmpDatabase.getInstance(appContext)
    }

    private val databaseSeeder: DatabaseSeeder by lazy {
        DatabaseSeeder(database)
    }

    private val passwordHasher: PasswordHasher by lazy {
        PasswordHasher()
    }

    private val authPreferences: AuthPreferences by lazy {
        AuthPreferences(appContext)
    }

    val sessionManager: SessionManager by lazy {
        SessionManager()
    }

    val attachmentStorageManager: AttachmentStorageManager by lazy {
        AttachmentStorageManager(appContext)
    }

    val identityRepository: IdentityRepository by lazy {
        IdentityRepositoryImpl(
            database = database,
            seeder = databaseSeeder
        )
    }

    /**
     * Bound to [LocalDemoAuthRepository] for Batch 1/2 local demonstration.
     * Production authentication will swap this binding for a remote auth repository.
     */
    val authRepository: AuthRepository by lazy {
        LocalDemoAuthRepository(
            database = database,
            seeder = databaseSeeder,
            passwordHasher = passwordHasher,
            authPreferences = authPreferences
        )
    }

    val citizenDashboardRepository: CitizenDashboardRepository by lazy {
        CitizenDashboardRepositoryImpl(
            database = database,
            authPreferences = authPreferences
        )
    }

    val maintenanceRepository: MaintenanceRepository by lazy {
        MaintenanceRepositoryImpl(
            database = database,
            seeder = databaseSeeder,
            attachmentStorageManager = attachmentStorageManager
        )
    }

    val maintenanceWorkflowRepository: MaintenanceWorkflowRepository by lazy {
        MaintenanceWorkflowRepositoryImpl(
            database = database,
            seeder = databaseSeeder,
            attachmentStorageManager = attachmentStorageManager
        )
    }

    val facilityBookingRepository: FacilityBookingRepository by lazy {
        FacilityBookingRepositoryImpl(
            database = database,
            seeder = databaseSeeder
        )
    }

    val recruitmentRepository: RecruitmentRepository by lazy {
        RecruitmentRepositoryImpl(
            database = database,
            seeder = databaseSeeder,
            attachmentStorageManager = attachmentStorageManager
        )
    }

    val employeeDepartmentRepository: EmployeeDepartmentRepository by lazy {
        EmployeeDepartmentRepositoryImpl(
            database = database,
            seeder = databaseSeeder
        )
    }

    val financeRepository: FinanceRepository by lazy {
        FinanceRepositoryImpl(
            database = database,
            seeder = databaseSeeder
        )
    }

    val notificationRepository: NotificationRepository by lazy {
        NotificationRepositoryImpl(
            database = database,
            seeder = databaseSeeder
        )
    }

    val documentRepository: DocumentRepository by lazy {
        DocumentRepositoryImpl(
            database = database,
            seeder = databaseSeeder,
            attachmentStorageManager = attachmentStorageManager
        )
    }

    val complaintsAppealsRepository: ComplaintsAppealsRepository by lazy {
        ComplaintsAppealsRepositoryImpl(
            database = database,
            seeder = databaseSeeder,
            attachmentStorageManager = attachmentStorageManager
        )
    }

    val gisAssetRepository: GisAssetRepository by lazy {
        GisAssetRepositoryImpl(
            database = database,
            seeder = databaseSeeder
        )
    }

    val fleetRepository: FleetRepository by lazy {
        FleetRepositoryImpl(
            database = database,
            seeder = databaseSeeder,
            attachmentStorageManager = attachmentStorageManager
        )
    }

    val inventoryRepository: InventoryRepository by lazy {
        InventoryRepositoryImpl(
            database = database,
            seeder = databaseSeeder
        )
    }

    val projectRepository: ProjectRepository by lazy {
        ProjectRepositoryImpl(
            database = database,
            seeder = databaseSeeder
        )
    }

    val procurementRepository: ProcurementRepository by lazy {
        ProcurementRepositoryImpl(
            database = database,
            seeder = databaseSeeder
        )
    }

    val complianceRiskPerformanceRepository: ComplianceRiskPerformanceRepository by lazy {
        ComplianceRiskPerformanceRepositoryImpl(
            database = database,
            seeder = databaseSeeder
        )
    }

    val workforceSchedulingRepository: WorkforceSchedulingRepository by lazy {
        WorkforceSchedulingRepositoryImpl(
            database = database,
            seeder = databaseSeeder
        )
    }

    val systemAdminRepository: SystemAdminRepository by lazy {
        SystemAdminRepositoryImpl(
            database = database,
            seeder = databaseSeeder,
            passwordHasher = passwordHasher
        )
    }
}

