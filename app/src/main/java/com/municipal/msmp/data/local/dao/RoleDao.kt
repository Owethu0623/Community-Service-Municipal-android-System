package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.RoleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RoleDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRoles(roles: List<RoleEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRole(role: RoleEntity): Long

    @Query("SELECT * FROM roles WHERE roleCode = :roleCode LIMIT 1")
    suspend fun getRoleByCode(roleCode: String): RoleEntity?

    @Query("SELECT * FROM roles ORDER BY roleId ASC")
    suspend fun getAllRoles(): List<RoleEntity>

    @Query("SELECT * FROM roles ORDER BY roleId ASC")
    fun observeAllRoles(): Flow<List<RoleEntity>>

    @Query("SELECT COUNT(*) FROM roles")
    suspend fun getRoleCount(): Int
}
