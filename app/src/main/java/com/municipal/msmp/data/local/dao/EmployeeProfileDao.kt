package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.EmployeeProfileEntity
import com.municipal.msmp.data.local.relation.EmployeeFullRecordRelation
import com.municipal.msmp.data.local.relation.EmployeeProfileWithSkills
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeProfileDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProfile(profile: EmployeeProfileEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProfileStrict(profile: EmployeeProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: EmployeeProfileEntity): Int

    @Query("SELECT * FROM employee_profiles WHERE employeeProfileId = :employeeProfileId LIMIT 1")
    suspend fun getById(employeeProfileId: Long): EmployeeProfileEntity?

    @Query("SELECT * FROM employee_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getByUserId(userId: Long): EmployeeProfileEntity?

    @Query("SELECT * FROM employee_profiles WHERE LOWER(employee_number) = LOWER(:employeeNumber) LIMIT 1")
    suspend fun getByEmployeeNumber(employeeNumber: String): EmployeeProfileEntity?

    @Query("SELECT * FROM employee_profiles WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getByEmail(email: String): EmployeeProfileEntity?

    @Query("SELECT MAX(employeeProfileId) FROM employee_profiles")
    suspend fun getMaxProfileId(): Long?

    @Query("SELECT COUNT(*) FROM employee_profiles")
    suspend fun countProfiles(): Int

    @Query("SELECT * FROM employee_profiles ORDER BY employee_number ASC")
    suspend fun getAllProfiles(): List<EmployeeProfileEntity>

    @Transaction
    @Query("SELECT * FROM employee_profiles ORDER BY employee_number ASC")
    fun observeAllEmployeeProfilesWithSkills(): Flow<List<EmployeeProfileWithSkills>>

    @Transaction
    @Query("SELECT * FROM employee_profiles ORDER BY employee_number ASC")
    suspend fun getAllEmployeeProfilesWithSkills(): List<EmployeeProfileWithSkills>

    @Transaction
    @Query("SELECT * FROM employee_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getEmployeeProfileWithSkillsByUserId(userId: Long): EmployeeProfileWithSkills?

    @Transaction
    @Query("SELECT * FROM employee_profiles ORDER BY employee_number ASC")
    fun observeAllEmployeeFullRecords(): Flow<List<EmployeeFullRecordRelation>>

    @Transaction
    @Query("SELECT * FROM employee_profiles WHERE employeeProfileId = :employeeProfileId LIMIT 1")
    fun observeEmployeeFullRecordById(employeeProfileId: Long): Flow<EmployeeFullRecordRelation?>

    @Transaction
    @Query("SELECT * FROM employee_profiles WHERE employeeProfileId = :employeeProfileId LIMIT 1")
    suspend fun getEmployeeFullRecordById(employeeProfileId: Long): EmployeeFullRecordRelation?

    @Query(
        """
        UPDATE employee_profiles
        SET department_id = :departmentId,
            employment_status = :employmentStatus,
            is_field_available = :isFieldAvailable,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE employeeProfileId = :employeeProfileId
        """
    )
    suspend fun updateEmployeeOperationalProfile(
        employeeProfileId: Long,
        departmentId: Long?,
        employmentStatus: String,
        isFieldAvailable: Boolean,
        updatedAtEpochMillis: Long
    ): Int

    @Query(
        """
        UPDATE employee_profiles
        SET userId = :userId,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE employeeProfileId = :employeeProfileId
        """
    )
    suspend fun updateUserAccountLink(
        employeeProfileId: Long,
        userId: Long?,
        updatedAtEpochMillis: Long
    ): Int

    @Query(
        """
        UPDATE employee_profiles
        SET supervisor_employee_id = :supervisorEmployeeId,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE employeeProfileId = :employeeProfileId
        """
    )
    suspend fun updateSupervisor(
        employeeProfileId: Long,
        supervisorEmployeeId: Long?,
        updatedAtEpochMillis: Long
    ): Int

    @Query(
        """
        UPDATE employee_profiles
        SET department_id = :departmentId,
            job_title_id = :jobTitleId,
            job_title = :jobTitle,
            work_location = :workLocation,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE employeeProfileId = :employeeProfileId
        """
    )
    suspend fun updateAssignmentAndTitle(
        employeeProfileId: Long,
        departmentId: Long?,
        jobTitleId: Long?,
        jobTitle: String,
        workLocation: String,
        updatedAtEpochMillis: Long
    ): Int

    @Query(
        """
        UPDATE employee_profiles
        SET employment_status = :employmentStatus,
            is_field_available = :isFieldAvailable,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE employeeProfileId = :employeeProfileId
        """
    )
    suspend fun updateEmploymentStatus(
        employeeProfileId: Long,
        employmentStatus: String,
        isFieldAvailable: Boolean,
        updatedAtEpochMillis: Long
    ): Int
}
