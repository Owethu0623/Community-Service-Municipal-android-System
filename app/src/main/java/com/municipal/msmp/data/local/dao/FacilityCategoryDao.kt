package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.municipal.msmp.data.local.entity.FacilityCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FacilityCategoryDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategories(categories: List<FacilityCategoryEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCategory(category: FacilityCategoryEntity): Long

    @Update
    suspend fun updateCategory(category: FacilityCategoryEntity): Int

    @Query("SELECT * FROM facility_categories WHERE is_active = 1 ORDER BY display_order ASC, name ASC")
    fun observeActiveCategories(): Flow<List<FacilityCategoryEntity>>

    @Query("SELECT * FROM facility_categories ORDER BY display_order ASC, name ASC")
    fun observeAllCategories(): Flow<List<FacilityCategoryEntity>>

    @Query("SELECT * FROM facility_categories ORDER BY display_order ASC, name ASC")
    suspend fun getAllCategories(): List<FacilityCategoryEntity>

    @Query("SELECT * FROM facility_categories WHERE categoryId = :categoryId LIMIT 1")
    suspend fun getCategoryById(categoryId: Long): FacilityCategoryEntity?

    @Query("SELECT * FROM facility_categories WHERE category_code = :code LIMIT 1")
    suspend fun getCategoryByCode(code: String): FacilityCategoryEntity?

    @Query("SELECT COUNT(*) FROM facility_categories")
    suspend fun countCategories(): Int
}
