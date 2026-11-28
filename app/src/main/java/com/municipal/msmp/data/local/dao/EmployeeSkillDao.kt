package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.EmployeeSkillEntity

@Dao
interface EmployeeSkillDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSkills(skills: List<EmployeeSkillEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSkill(skill: EmployeeSkillEntity): Long

    @Query("SELECT * FROM employee_skills WHERE employee_profile_id = :employeeProfileId ORDER BY skill_name ASC")
    suspend fun getSkillsForProfile(employeeProfileId: Long): List<EmployeeSkillEntity>

    @Query("DELETE FROM employee_skills WHERE employee_profile_id = :employeeProfileId")
    suspend fun deleteSkillsForProfile(employeeProfileId: Long)

    @Query("DELETE FROM employee_skills WHERE employee_profile_id = :employeeProfileId AND category_id IS NOT NULL")
    suspend fun deleteCategoryMappedSkillsForProfile(employeeProfileId: Long)

    @Query("DELETE FROM employee_skills WHERE employeeSkillId = :employeeSkillId")
    suspend fun deleteSkillById(employeeSkillId: Long): Int
}
