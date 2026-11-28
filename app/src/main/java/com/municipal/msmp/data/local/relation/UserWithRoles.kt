package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.CitizenProfileEntity
import com.municipal.msmp.data.local.entity.RoleEntity
import com.municipal.msmp.data.local.entity.UserEntity
import com.municipal.msmp.data.local.entity.UserRoleEntity

/**
 * Room relation aggregating a [UserEntity] with its assigned [RoleEntity] list
 * and optional [CitizenProfileEntity].
 */
data class UserWithRoles(
    @Embedded val user: UserEntity,
    @Relation(
        parentColumn = "userId",
        entityColumn = "roleId",
        associateBy = Junction(UserRoleEntity::class)
    )
    val roles: List<RoleEntity>,
    @Relation(
        parentColumn = "userId",
        entityColumn = "userId"
    )
    val citizenProfile: CitizenProfileEntity? = null
)
