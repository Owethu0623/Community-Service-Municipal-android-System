package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.RoleEntity
import com.municipal.msmp.data.local.entity.UserRoleEntity

@Dao
interface UserRoleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun assignRole(userRole: UserRoleEntity)

    @Query("DELETE FROM user_roles WHERE userId = :userId AND roleId = :roleId")
    suspend fun removeRole(userId: Long, roleId: Long)

    @Query("SELECT * FROM user_roles WHERE userId = :userId")
    suspend fun getUserRolesForUser(userId: Long): List<UserRoleEntity>

    @Query(
        """
        SELECT r.* FROM roles r
        INNER JOIN user_roles ur ON r.roleId = ur.roleId
        WHERE ur.userId = :userId
        ORDER BY ur.is_primary DESC, r.roleId ASC
        """
    )
    suspend fun getRolesForUser(userId: Long): List<RoleEntity>
}
