package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.AssetCategoryItem
import com.municipal.msmp.domain.model.AssetDepartmentOption
import com.municipal.msmp.domain.model.AssetFacilityOption
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.GisAssetActionResult
import com.municipal.msmp.domain.model.GisAssetReportSummary
import com.municipal.msmp.domain.model.GisMapSdkStatus
import com.municipal.msmp.domain.model.LinkableMaintenanceRequestItem
import com.municipal.msmp.domain.model.MapLocationItem
import com.municipal.msmp.domain.model.MunicipalAssetDetail
import com.municipal.msmp.domain.model.MunicipalAssetSummary
import com.municipal.msmp.domain.model.RecordAssetInspectionInput
import com.municipal.msmp.domain.model.RecordAssetMaintenanceInput
import com.municipal.msmp.domain.model.RegisterAssetInput
import com.municipal.msmp.domain.model.ReportAssetDamageInput
import com.municipal.msmp.domain.model.SuburbItem
import com.municipal.msmp.domain.model.UpdateAssetInput
import com.municipal.msmp.domain.model.WardItem
import kotlinx.coroutines.flow.Flow

interface GisAssetRepository {

    fun getMapSdkStatus(): GisMapSdkStatus

    fun observeWards(): Flow<List<WardItem>>

    fun observeSuburbs(): Flow<List<SuburbItem>>

    fun observeAssetCategories(): Flow<List<AssetCategoryItem>>

    fun observeActiveDepartments(): Flow<List<AssetDepartmentOption>>

    fun observeActiveFacilities(): Flow<List<AssetFacilityOption>>

    fun observeMapLocations(actor: AuthenticatedUser?): Flow<List<MapLocationItem>>

    fun observeAssets(): Flow<List<MunicipalAssetSummary>>

    fun observeAssetDetail(assetId: Long): Flow<MunicipalAssetDetail?>

    fun observeLinkableMaintenanceRequests(assetId: Long): Flow<List<LinkableMaintenanceRequestItem>>

    fun observeGisAssetReports(actor: AuthenticatedUser?): Flow<GisAssetReportSummary>

    suspend fun registerAsset(
        actor: AuthenticatedUser,
        input: RegisterAssetInput
    ): GisAssetActionResult

    suspend fun updateAsset(
        actor: AuthenticatedUser,
        input: UpdateAssetInput
    ): GisAssetActionResult

    suspend fun recordInspection(
        actor: AuthenticatedUser,
        input: RecordAssetInspectionInput
    ): GisAssetActionResult

    suspend fun reportDamage(
        actor: AuthenticatedUser,
        input: ReportAssetDamageInput
    ): GisAssetActionResult

    suspend fun recordOrLinkMaintenance(
        actor: AuthenticatedUser,
        input: RecordAssetMaintenanceInput
    ): GisAssetActionResult
}
