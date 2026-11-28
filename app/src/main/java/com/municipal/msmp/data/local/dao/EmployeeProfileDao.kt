package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.municipal.msmp.data.local.entity.EmployeeProfileEntity
import com.municipal.msmp.data.local.relation.EmployeeProfileWithSkills
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeProfileDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProfile(profile: EmployeeProfileEntity): Long

    @Query("SELECT * FROM employee_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getByUserId(userId: Long): EmployeeProfileEntity?

    @Query("SELECT MAX(employeeProfileId) FROM employee_profiles")
    suspend fun getMaxProfileId(): Long?

    @Transaction
    @Query("SELECT * FROM employee_profiles ORDER BY employee_number ASC")
    fun observeAllEmployeeProfilesWithSkills(): Flow<List<EmployeeProfileWithSkills>>

    @Transaction
    @Query("SELECT * FROM employee_profiles ORDER BY employee_number ASC")
    suspend fun getAllEmployeeProfilesWithSkills(): List<EmployeeProfileWithSkills>

    @Transaction
    @Query("SELECT * FROM employee_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getEmployeeProfileWithSkillsByUserId(userId: Long): EmployeeProfileWithSkills?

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
}
