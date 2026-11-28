package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.MaintenanceCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MaintenanceCategoryDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategories(categories: List<MaintenanceCategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: MaintenanceCategoryEntity): Long

    @Query("SELECT * FROM maintenance_categories WHERE is_active = 1 ORDER BY display_order ASC, categoryId ASC")
    fun observeActiveCategories(): Flow<List<MaintenanceCategoryEntity>>

    @Query("SELECT * FROM maintenance_categories WHERE is_active = 1 ORDER BY display_order ASC, categoryId ASC")
    suspend fun getActiveCategories(): List<MaintenanceCategoryEntity>

    @Query("SELECT * FROM maintenance_categories WHERE categoryId = :categoryId LIMIT 1")
    suspend fun getCategoryById(categoryId: Long): MaintenanceCategoryEntity?

    @Query("SELECT * FROM maintenance_categories WHERE category_code = :categoryCode LIMIT 1")
    suspend fun getCategoryByCode(categoryCode: String): MaintenanceCategoryEntity?

    @Query("SELECT COUNT(*) FROM maintenance_categories")
    suspend fun getCategoryCount(): Int
}
