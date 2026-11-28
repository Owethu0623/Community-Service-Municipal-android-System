package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.EmployeeCertificationEntity
import com.municipal.msmp.data.local.entity.EmployeeEmploymentHistoryEntity
import com.municipal.msmp.data.local.entity.EmployeeQualificationEntity
import com.municipal.msmp.data.local.entity.EmployeeTransferEntity
import com.municipal.msmp.data.local.entity.ReportingRelationshipEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeOrgRecordsDao {

    // Employment History
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEmploymentHistory(entry: EmployeeEmploymentHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEmploymentHistoryBatch(entries: List<EmployeeEmploymentHistoryEntity>)

    @Query("SELECT * FROM employee_employment_history WHERE employee_profile_id = :employeeProfileId ORDER BY effective_date_epoch_day DESC, historyId DESC")
    suspend fun getEmploymentHistoryForEmployee(employeeProfileId: Long): List<EmployeeEmploymentHistoryEntity>

    // Qualifications
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertQualification(qualification: EmployeeQualificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQualifications(qualifications: List<EmployeeQualificationEntity>)

    @Query("DELETE FROM employee_qualifications WHERE qualificationId = :qualificationId")
    suspend fun deleteQualificationById(qualificationId: Long): Int

    @Query("SELECT * FROM employee_qualifications WHERE employee_profile_id = :employeeProfileId ORDER BY completion_year DESC, qualificationId DESC")
    suspend fun getQualificationsForEmployee(employeeProfileId: Long): List<EmployeeQualificationEntity>

    // Certifications
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCertification(certification: EmployeeCertificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCertifications(certifications: List<EmployeeCertificationEntity>)

    @Query("DELETE FROM employee_certifications WHERE certificationId = :certificationId")
    suspend fun deleteCertificationById(certificationId: Long): Int

    @Query("SELECT * FROM employee_certifications WHERE employee_profile_id = :employeeProfileId ORDER BY recorded_at_epoch_millis DESC")
    suspend fun getCertificationsForEmployee(employeeProfileId: Long): List<EmployeeCertificationEntity>

    // Transfers & Promotions
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransfer(transfer: EmployeeTransferEntity): Long

    @Query("SELECT COUNT(*) FROM employee_transfers")
    suspend fun countTransfers(): Int

    @Query("SELECT MAX(transferId) FROM employee_transfers")
    suspend fun getMaxTransferId(): Long?

    @Query("SELECT * FROM employee_transfers ORDER BY created_at_epoch_millis DESC, transferId DESC")
    fun observeAllTransfers(): Flow<List<EmployeeTransferEntity>>

    @Query("SELECT * FROM employee_transfers WHERE employee_profile_id = :employeeProfileId ORDER BY effective_date_epoch_day DESC, transferId DESC")
    suspend fun getTransfersForEmployee(employeeProfileId: Long): List<EmployeeTransferEntity>

    // Reporting Relationships
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReportingRelationship(relationship: ReportingRelationshipEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReportingRelationships(relationships: List<ReportingRelationshipEntity>)

    @Query("SELECT * FROM reporting_relationships WHERE is_active = 1 ORDER BY relationshipId ASC")
    fun observeActiveReportingRelationships(): Flow<List<ReportingRelationshipEntity>>

    @Query("SELECT * FROM reporting_relationships WHERE is_active = 1 ORDER BY relationshipId ASC")
    suspend fun getActiveReportingRelationships(): List<ReportingRelationshipEntity>

    @Query("SELECT * FROM reporting_relationships WHERE employee_profile_id = :employeeProfileId ORDER BY is_active DESC, relationshipId DESC")
    suspend fun getReportingRelationshipsForEmployee(employeeProfileId: Long): List<ReportingRelationshipEntity>

    @Query(
        """
        UPDATE reporting_relationships
        SET is_active = 0,
            end_date_epoch_day = :endDateEpochDay
        WHERE employee_profile_id = :employeeProfileId
          AND relationship_type = :relationshipType
          AND is_active = 1
        """
    )
    suspend fun deactivateActiveRelationshipsByType(
        employeeProfileId: Long,
        relationshipType: String,
        endDateEpochDay: Long
    )
}
