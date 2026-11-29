package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.AssetCategoryEntity
import com.municipal.msmp.data.local.entity.AssetConditionHistoryEntity
import com.municipal.msmp.data.local.entity.AssetInspectionEntity
import com.municipal.msmp.data.local.entity.AssetLocationEntity
import com.municipal.msmp.data.local.entity.AssetMaintenanceHistoryEntity
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.FacilityEntity
import com.municipal.msmp.data.local.entity.MunicipalAssetEntity
import com.municipal.msmp.data.local.entity.MunicipalSuburbEntity
import com.municipal.msmp.data.local.entity.MunicipalWardEntity

data class SuburbWithWard(
    @Embedded val suburb: MunicipalSuburbEntity,
    @Relation(
        parentColumn = "ward_id",
        entityColumn = "wardId"
    )
    val ward: MunicipalWardEntity
)

data class MunicipalAssetWithDetails(
    @Embedded val asset: MunicipalAssetEntity,
    @Relation(
        parentColumn = "category_id",
        entityColumn = "categoryId"
    )
    val category: AssetCategoryEntity,
    @Relation(
        parentColumn = "responsible_department_id",
        entityColumn = "departmentId"
    )
    val responsibleDepartment: DepartmentEntity,
    @Relation(
        parentColumn = "linked_facility_id",
        entityColumn = "facilityId"
    )
    val linkedFacility: FacilityEntity?,
    @Relation(
        parentColumn = "assetId",
        entityColumn = "asset_id"
    )
    val location: AssetLocationEntity?,
    @Relation(
        parentColumn = "assetId",
        entityColumn = "asset_id"
    )
    val inspections: List<AssetInspectionEntity>,
    @Relation(
        parentColumn = "assetId",
        entityColumn = "asset_id"
    )
    val conditionHistory: List<AssetConditionHistoryEntity>,
    @Relation(
        parentColumn = "assetId",
        entityColumn = "asset_id"
    )
    val maintenanceHistory: List<AssetMaintenanceHistoryEntity>
)
