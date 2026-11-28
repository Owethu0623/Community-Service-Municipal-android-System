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

    @Query("SELECT * FROM departments WHERE is_active = 1 ORDER BY name ASC")
    fun observeActiveDepartments(): Flow<List<DepartmentEntity>>

    @Query("SELECT * FROM departments WHERE is_active = 1 ORDER BY name ASC")
    suspend fun getActiveDepartments(): List<DepartmentEntity>

    @Query("SELECT * FROM departments WHERE departmentId = :departmentId LIMIT 1")
    suspend fun getDepartmentById(departmentId: Long): DepartmentEntity?

    @Query("SELECT * FROM departments WHERE department_code = :code LIMIT 1")
    suspend fun getDepartmentByCode(code: String): DepartmentEntity?
}
