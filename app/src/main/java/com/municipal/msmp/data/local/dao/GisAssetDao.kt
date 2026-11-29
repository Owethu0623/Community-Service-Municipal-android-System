package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.AssetCategoryEntity
import com.municipal.msmp.data.local.entity.AssetConditionHistoryEntity
import com.municipal.msmp.data.local.entity.AssetInspectionEntity
import com.municipal.msmp.data.local.entity.AssetLocationEntity
import com.municipal.msmp.data.local.entity.AssetMaintenanceHistoryEntity
import com.municipal.msmp.data.local.entity.GeographicReferenceEntity
import com.municipal.msmp.data.local.entity.MunicipalAssetEntity
import com.municipal.msmp.data.local.entity.MunicipalSuburbEntity
import com.municipal.msmp.data.local.entity.MunicipalWardEntity
import com.municipal.msmp.data.local.relation.MunicipalAssetWithDetails
import com.municipal.msmp.data.local.relation.SuburbWithWard
import kotlinx.coroutines.flow.Flow

@Dao
interface GisAssetDao {

    // Wards & Suburbs
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWards(wards: List<MunicipalWardEntity>): List<Long>

    @Query("SELECT * FROM municipal_wards WHERE is_active = 1 ORDER BY wardId ASC")
    fun observeActiveWards(): Flow<List<MunicipalWardEntity>>

    @Query("SELECT * FROM municipal_wards WHERE is_active = 1 ORDER BY wardId ASC")
    suspend fun getActiveWards(): List<MunicipalWardEntity>

    @Query("SELECT * FROM municipal_wards WHERE LOWER(ward_name) = LOWER(:wardName) LIMIT 1")
    suspend fun getWardByName(wardName: String): MunicipalWardEntity?

    @Query("SELECT * FROM municipal_wards WHERE wardId = :wardId LIMIT 1")
    suspend fun getWardById(wardId: Long): MunicipalWardEntity?

    @Query("SELECT COUNT(*) FROM municipal_wards")
    suspend fun countWards(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSuburbs(suburbs: List<MunicipalSuburbEntity>): List<Long>

    @Transaction
    @Query("SELECT * FROM municipal_suburbs WHERE is_active = 1 ORDER BY suburb_name ASC")
    fun observeActiveSuburbsWithWard(): Flow<List<SuburbWithWard>>

    @Transaction
    @Query("SELECT * FROM municipal_suburbs WHERE is_active = 1 ORDER BY suburb_name ASC")
    suspend fun getActiveSuburbsWithWard(): List<SuburbWithWard>

    @Query("SELECT * FROM municipal_suburbs WHERE LOWER(suburb_name) = LOWER(:suburbName) LIMIT 1")
    suspend fun getSuburbByName(suburbName: String): MunicipalSuburbEntity?

    @Query("SELECT * FROM municipal_suburbs WHERE suburbId = :suburbId LIMIT 1")
    suspend fun getSuburbById(suburbId: Long): MunicipalSuburbEntity?

    @Query("SELECT COUNT(*) FROM municipal_suburbs")
    suspend fun countSuburbs(): Int

    // Geographic references
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGeographicReferencesIgnore(references: List<GeographicReferenceEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGeographicReference(reference: GeographicReferenceEntity): Long

    @Query("SELECT * FROM geographic_references WHERE entity_type = :entityType AND entity_id = :entityId LIMIT 1")
    suspend fun getGeographicReferenceForEntity(entityType: String, entityId: Long): GeographicReferenceEntity?

    @Query("SELECT * FROM geographic_references ORDER BY updated_at_epoch_millis DESC")
    fun observeAllGeographicReferences(): Flow<List<GeographicReferenceEntity>>

    @Query("SELECT * FROM geographic_references ORDER BY updated_at_epoch_millis DESC")
    suspend fun getAllGeographicReferences(): List<GeographicReferenceEntity>

    // Asset categories
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAssetCategories(categories: List<AssetCategoryEntity>): List<Long>

    @Query("SELECT * FROM asset_categories WHERE is_active = 1 ORDER BY display_order ASC, categoryId ASC")
    fun observeActiveAssetCategories(): Flow<List<AssetCategoryEntity>>

    @Query("SELECT * FROM asset_categories WHERE is_active = 1 ORDER BY display_order ASC, categoryId ASC")
    suspend fun getActiveAssetCategories(): List<AssetCategoryEntity>

    @Query("SELECT * FROM asset_categories WHERE categoryId = :categoryId LIMIT 1")
    suspend fun getAssetCategoryById(categoryId: Long): AssetCategoryEntity?

    @Query("SELECT * FROM asset_categories WHERE LOWER(category_code) = LOWER(:code) LIMIT 1")
    suspend fun getAssetCategoryByCode(code: String): AssetCategoryEntity?

    @Query("SELECT COUNT(*) FROM asset_categories")
    suspend fun countAssetCategories(): Int

    // Municipal assets
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAsset(asset: MunicipalAssetEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAssetIgnore(asset: MunicipalAssetEntity): Long

    @Update
    suspend fun updateAsset(asset: MunicipalAssetEntity): Int

    @Query("SELECT * FROM municipal_assets WHERE assetId = :assetId LIMIT 1")
    suspend fun getAssetById(assetId: Long): MunicipalAssetEntity?

    @Query("SELECT * FROM municipal_assets WHERE LOWER(asset_number) = LOWER(:assetNumber) LIMIT 1")
    suspend fun getAssetByNumber(assetNumber: String): MunicipalAssetEntity?

    @Query("SELECT MAX(assetId) FROM municipal_assets")
    suspend fun getMaxAssetId(): Long?

    @Query("SELECT COUNT(*) FROM municipal_assets")
    suspend fun countAssets(): Int

    @Transaction
    @Query("SELECT * FROM municipal_assets ORDER BY updated_at_epoch_millis DESC, assetId DESC")
    fun observeAllAssetsWithDetails(): Flow<List<MunicipalAssetWithDetails>>

    @Transaction
    @Query("SELECT * FROM municipal_assets ORDER BY updated_at_epoch_millis DESC, assetId DESC")
    suspend fun getAllAssetsWithDetails(): List<MunicipalAssetWithDetails>

    @Transaction
    @Query("SELECT * FROM municipal_assets WHERE assetId = :assetId LIMIT 1")
    fun observeAssetWithDetailsById(assetId: Long): Flow<MunicipalAssetWithDetails?>

    @Transaction
    @Query("SELECT * FROM municipal_assets WHERE assetId = :assetId LIMIT 1")
    suspend fun getAssetWithDetailsById(assetId: Long): MunicipalAssetWithDetails?

    // Asset location
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAssetLocation(location: AssetLocationEntity): Long

    @Query("SELECT * FROM asset_locations WHERE asset_id = :assetId LIMIT 1")
    suspend fun getAssetLocationByAssetId(assetId: Long): AssetLocationEntity?

    // Inspections
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertInspection(inspection: AssetInspectionEntity): Long

    @Query("SELECT * FROM asset_inspections WHERE asset_id = :assetId ORDER BY inspected_at_epoch_millis DESC, inspectionId DESC")
    suspend fun getInspectionsForAsset(assetId: Long): List<AssetInspectionEntity>

    // Condition history
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertConditionHistory(history: AssetConditionHistoryEntity): Long

    @Query("SELECT * FROM asset_condition_history WHERE asset_id = :assetId ORDER BY changed_at_epoch_millis DESC, historyId DESC")
    suspend fun getConditionHistoryForAsset(assetId: Long): List<AssetConditionHistoryEntity>

    // Asset maintenance history & request links
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMaintenanceHistory(history: AssetMaintenanceHistoryEntity): Long

    @Query("SELECT * FROM asset_maintenance_history WHERE asset_id = :assetId ORDER BY performed_at_epoch_millis DESC, maintenanceHistoryId DESC")
    suspend fun getMaintenanceHistoryForAsset(assetId: Long): List<AssetMaintenanceHistoryEntity>

    @Query("SELECT COUNT(*) FROM asset_maintenance_history WHERE asset_id = :assetId AND linked_maintenance_request_id = :requestId")
    suspend fun countAssetRequestLink(assetId: Long, requestId: Long): Int

    @Query("SELECT * FROM asset_maintenance_history WHERE linked_maintenance_request_id = :requestId ORDER BY performed_at_epoch_millis DESC")
    suspend fun getMaintenanceHistoryByRequestId(requestId: Long): List<AssetMaintenanceHistoryEntity>
}
