package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.DepartmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DepartmentDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDepartments(departments: List<DepartmentEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDepartment(department: DepartmentEntity): Long

    @Query("SELECT * FROM departments ORDER BY is_active DESC, name ASC")
    fun observeAllDepartments(): Flow<List<DepartmentEntity>>

    @Query("SELECT * FROM departments ORDER BY is_active DESC, name ASC")
    suspend fun getAllDepartments(): List<DepartmentEntity>

    @Query("SELECT * FROM departments WHERE is_active = 1 ORDER BY name ASC")
    fun observeActiveDepartments(): Flow<List<DepartmentEntity>>

    @Query("SELECT * FROM departments WHERE is_active = 1 ORDER BY name ASC")
    suspend fun getActiveDepartments(): List<DepartmentEntity>

    @Query("SELECT * FROM departments WHERE departmentId = :departmentId LIMIT 1")
    suspend fun getDepartmentById(departmentId: Long): DepartmentEntity?

    @Query("SELECT * FROM departments WHERE LOWER(department_code) = LOWER(:code) LIMIT 1")
    suspend fun getDepartmentByCode(code: String): DepartmentEntity?

    @Query("SELECT * FROM departments WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun getDepartmentByName(name: String): DepartmentEntity?

    @Query("SELECT COUNT(*) FROM departments")
    suspend fun countDepartments(): Int

    @Query(
        """
        UPDATE departments
        SET department_code = :departmentCode,
            name = :name,
            description = :description,
            parent_department_id = :parentDepartmentId,
            head_employee_profile_id = :headEmployeeProfileId,
            office_location = :officeLocation,
            contact_email = :contactEmail,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE departmentId = :departmentId
        """
    )
    suspend fun updateDepartmentDetails(
        departmentId: Long,
        departmentCode: String,
        name: String,
        description: String,
        parentDepartmentId: Long?,
        headEmployeeProfileId: Long?,
        officeLocation: String,
        contactEmail: String,
        updatedAtEpochMillis: Long
    ): Int

    @Query(
        """
        UPDATE departments
        SET is_active = :isActive,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE departmentId = :departmentId
        """
    )
    suspend fun setDepartmentActive(
        departmentId: Long,
        isActive: Boolean,
        updatedAtEpochMillis: Long
    ): Int

    @Query(
        """
        UPDATE departments
        SET head_employee_profile_id = :headEmployeeProfileId,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE departmentId = :departmentId
        """
    )
    suspend fun updateDepartmentHead(
        departmentId: Long,
        headEmployeeProfileId: Long?,
        updatedAtEpochMillis: Long
    ): Int
}
