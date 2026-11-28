package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.PermissionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PermissionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPermissions(permissions: List<PermissionEntity>)

    @Query("SELECT * FROM permissions ORDER BY module_code, permissionCode")
    suspend fun getAllPermissions(): List<PermissionEntity>

    @Query("SELECT * FROM permissions WHERE module_code = :moduleCode ORDER BY permissionCode")
    fun observePermissionsByModule(moduleCode: String): Flow<List<PermissionEntity>>

    @Query("SELECT COUNT(*) FROM permissions")
    suspend fun getPermissionCount(): Int
}
