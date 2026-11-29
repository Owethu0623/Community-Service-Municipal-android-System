package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.AssetConditionHistoryEntity
import com.municipal.msmp.data.local.entity.AssetInspectionEntity
import com.municipal.msmp.data.local.entity.AssetLocationEntity
import com.municipal.msmp.data.local.entity.AssetMaintenanceHistoryEntity
import com.municipal.msmp.data.local.entity.GeographicReferenceEntity
import com.municipal.msmp.data.local.entity.MunicipalAssetEntity
import com.municipal.msmp.data.local.entity.NotificationEntity
import com.municipal.msmp.data.local.entity.NotificationReadStateEntity
import com.municipal.msmp.data.local.relation.FacilityWithDetails
import com.municipal.msmp.data.local.relation.MaintenanceOperationalRequestWithDetails
import com.municipal.msmp.data.local.relation.MunicipalAssetWithDetails
import com.municipal.msmp.domain.model.AssetCategoryCode
import com.municipal.msmp.domain.model.AssetCategoryItem
import com.municipal.msmp.domain.model.AssetCategoryReportRow
import com.municipal.msmp.domain.model.AssetConditionHistoryItem
import com.municipal.msmp.domain.model.AssetConditionRating
import com.municipal.msmp.domain.model.AssetDepartmentOption
import com.municipal.msmp.domain.model.AssetFacilityOption
import com.municipal.msmp.domain.model.AssetInspectionItem
import com.municipal.msmp.domain.model.AssetLocationItem
import com.municipal.msmp.domain.model.AssetMaintenanceHistoryItem
import com.municipal.msmp.domain.model.AssetMaintenanceType
import com.municipal.msmp.domain.model.AssetOperationalStatus
import com.municipal.msmp.domain.model.AssetWardReportRow
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.GisAssetActionResult
import com.municipal.msmp.domain.model.GisAssetPolicy
import com.municipal.msmp.domain.model.GisAssetReportSummary
import com.municipal.msmp.domain.model.GisMapSdkStatus
import com.municipal.msmp.domain.model.InspectionType
import com.municipal.msmp.domain.model.LinkableMaintenanceRequestItem
import com.municipal.msmp.domain.model.LocationCaptureSource
import com.municipal.msmp.domain.model.LocationEntryInput
import com.municipal.msmp.domain.model.LocationHotspotRow
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.MapLayerType
import com.municipal.msmp.domain.model.MapLocationItem
import com.municipal.msmp.domain.model.MapPinEntityType
import com.municipal.msmp.domain.model.MunicipalAssetDetail
import com.municipal.msmp.domain.model.MunicipalAssetSummary
import com.municipal.msmp.domain.model.NotificationCategory
import com.municipal.msmp.domain.model.NotificationPriority
import com.municipal.msmp.domain.model.OpenRequestLocationRow
import com.municipal.msmp.domain.model.RecordAssetInspectionInput
import com.municipal.msmp.domain.model.RecordAssetMaintenanceInput
import com.municipal.msmp.domain.model.RegisterAssetInput
import com.municipal.msmp.domain.model.ReportAssetDamageInput
import com.municipal.msmp.domain.model.SuburbItem
import com.municipal.msmp.domain.model.UpdateAssetInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.WardItem
import com.municipal.msmp.domain.repository.GisAssetRepository
import java.time.Year
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed implementation of [GisAssetRepository] for Module 10 (Batch 12).
 *
 * - Supports optional GPS alongside manual ward/suburb/street/landmark/coordinate entry.
 * - Reuses stored [request_locations] and [facilities] without duplicating requests or facilities.
 * - Enforces all role/permission checks in business logic.
 * - Provides an honest Map SDK integration status (no fake live map tiles).
 * - Persists records locally on a single device without cross-device synchronisation.
 */
class GisAssetRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder
) : GisAssetRepository {

    private val gisDao = database.gisAssetDao()
    private val departmentDao = database.departmentDao()
    private val facilityDao = database.facilityDao()
    private val maintenanceRequestDao = database.maintenanceRequestDao()
    private val userDao = database.userDao()
    private val notificationDao = database.notificationCentreDao()

    override fun getMapSdkStatus(): GisMapSdkStatus = GisMapSdkStatus()

    override fun observeWards(): Flow<List<WardItem>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            gisDao.observeActiveWards().map { rows ->
                rows.map { row ->
                    WardItem(
                        wardId = row.wardId,
                        wardCode = row.wardCode,
                        wardName = row.wardName,
                        councillorOfficeLabel = row.councillorOfficeLabel,
                        centerLatitude = row.centerLatitude,
                        centerLongitude = row.centerLongitude,
                        isDemonstrationData = row.isDemonstrationData
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeSuburbs(): Flow<List<SuburbItem>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            gisDao.observeActiveSuburbsWithWard().map { rows ->
                rows.map { row ->
                    SuburbItem(
                        suburbId = row.suburb.suburbId,
                        suburbCode = row.suburb.suburbCode,
                        wardId = row.suburb.wardId,
                        wardName = row.ward.wardName,
                        suburbName = row.suburb.suburbName,
                        postalCode = row.suburb.postalCode,
                        zoneType = row.suburb.zoneType,
                        centerLatitude = row.suburb.centerLatitude,
                        centerLongitude = row.suburb.centerLongitude,
                        isDemonstrationData = row.suburb.isDemonstrationData
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAssetCategories(): Flow<List<AssetCategoryItem>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            gisDao.observeActiveAssetCategories().map { rows ->
                rows.map { row ->
                    AssetCategoryItem(
                        categoryId = row.categoryId,
                        categoryCode = AssetCategoryCode.fromCode(row.categoryCode),
                        displayName = row.displayName,
                        description = row.description,
                        defaultDepartmentCode = row.defaultDepartmentCode,
                        mapLayer = MapLayerType.fromCode(row.mapLayerKey)
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeActiveDepartments(): Flow<List<AssetDepartmentOption>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            departmentDao.observeActiveDepartments().map { rows ->
                rows.map { row ->
                    AssetDepartmentOption(
                        departmentId = row.departmentId,
                        departmentCode = row.departmentCode,
                        name = row.name,
                        officeLocation = row.officeLocation
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeActiveFacilities(): Flow<List<AssetFacilityOption>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            facilityDao.observeActiveFacilitiesWithDetails().map { rows ->
                rows.map { row ->
                    AssetFacilityOption(
                        facilityId = row.facility.facilityId,
                        facilityCode = row.facility.facilityCode,
                        name = row.facility.name,
                        physicalAddress = row.facility.physicalAddress,
                        suburbOrArea = row.facility.suburbOrArea,
                        municipalWard = row.facility.municipalWard
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeMapLocations(actor: AuthenticatedUser?): Flow<List<MapLocationItem>> = flow {
        seeder.seedFoundationIfNeeded()
        val includeRequests = GisAssetPolicy.canViewMaintenanceMapPins(actor)
        emitAll(
            combine(
                gisDao.observeAllAssetsWithDetails(),
                facilityDao.observeActiveFacilitiesWithDetails(),
                maintenanceRequestDao.observeAllRequestsOperational(),
                gisDao.observeAllGeographicReferences()
            ) { assets, facilities, requests, geoRefs ->
                val geoByKey = geoRefs.associateBy { "${it.entityType}:${it.entityId}" }
                val items = mutableListOf<MapLocationItem>()

                assets.forEach { assetRel ->
                    items += assetToMapLocation(assetRel)
                }

                facilities.forEach { facilityRel ->
                    val geo = geoByKey["FACILITY:${facilityRel.facility.facilityId}"]
                    items += facilityToMapLocation(facilityRel, geo?.latitude, geo?.longitude, geo?.coordinateSource, geo?.gisParcelCode)
                }

                if (includeRequests) {
                    requests.forEach { reqRel ->
                        requestToMapLocation(reqRel)?.let { items += it }
                    }
                }

                items.sortedWith(
                    compareByDescending<MapLocationItem> { it.isAttentionNeeded }
                        .thenBy { it.wardName }
                        .thenBy { it.title }
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAssets(): Flow<List<MunicipalAssetSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            gisDao.observeAllAssetsWithDetails().map { rows ->
                rows.map { it.toSummary() }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAssetDetail(assetId: Long): Flow<MunicipalAssetDetail?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            gisDao.observeAssetWithDetailsById(assetId).map { rel ->
                rel?.let { buildAssetDetail(it) }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeLinkableMaintenanceRequests(assetId: Long): Flow<List<LinkableMaintenanceRequestItem>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                maintenanceRequestDao.observeAllRequestsOperational(),
                gisDao.observeAssetWithDetailsById(assetId)
            ) { requests, assetRel ->
                val linkedIds = assetRel?.maintenanceHistory
                    ?.mapNotNull { it.linkedMaintenanceRequestId }
                    ?.toSet()
                    ?: emptySet()
                requests.map { req ->
                    val status = MaintenanceRequestStatus.fromCode(req.request.currentStatus)
                    LinkableMaintenanceRequestItem(
                        requestId = req.request.requestId,
                        requestReference = req.request.requestReference,
                        title = req.request.title,
                        status = status,
                        wardName = req.location?.municipalWard ?: "Unspecified Ward",
                        suburbName = req.location?.suburbOrArea ?: "Unspecified Suburb",
                        streetAddress = req.location?.streetName ?: "Unspecified Street",
                        alreadyLinkedToAsset = req.request.requestId in linkedIds
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeGisAssetReports(actor: AuthenticatedUser?): Flow<GisAssetReportSummary> = flow {
        seeder.seedFoundationIfNeeded()
        if (!GisAssetPolicy.canViewReports(actor)) {
            emit(
                GisAssetReportSummary(
                    totalAssets = 0,
                    operationalAssets = 0,
                    damagedAssetsCount = 0,
                    maintenanceRequiredAssetsCount = 0,
                    openMaintenanceRequestsCount = 0,
                    totalFacilitiesCount = 0,
                    coordinatesCapturedCount = 0,
                    assetsByCategory = emptyList(),
                    assetsByWard = emptyList(),
                    damagedAssets = emptyList(),
                    maintenanceHotspots = emptyList(),
                    openRequestsByLocation = emptyList()
                )
            )
            return@flow
        }

        emitAll(
            combine(
                gisDao.observeAllAssetsWithDetails(),
                maintenanceRequestDao.observeAllRequestsOperational(),
                facilityDao.observeActiveFacilitiesWithDetails()
            ) { assetRows, requestRows, facilityRows ->
                val summaries = assetRows.map { it.toSummary() }
                val damagedAssets = summaries.filter {
                    it.isDamaged || it.conditionRating.isDamagedOrCritical
                }
                val maintenanceRequiredCount = summaries.count {
                    it.operationalStatus == AssetOperationalStatus.MAINTENANCE_REQUIRED ||
                        it.operationalStatus == AssetOperationalStatus.UNDER_REPAIR ||
                        it.operationalStatus == AssetOperationalStatus.OUT_OF_SERVICE
                }
                val operationalCount = summaries.count {
                    it.operationalStatus == AssetOperationalStatus.OPERATIONAL
                }

                val openRequests = requestRows.mapNotNull { req ->
                    val status = MaintenanceRequestStatus.fromCode(req.request.currentStatus)
                    if (status.isTerminal) return@mapNotNull null
                    val loc = req.location
                    OpenRequestLocationRow(
                        requestId = req.request.requestId,
                        requestReference = req.request.requestReference,
                        title = req.request.title,
                        categoryName = req.category.name,
                        status = status,
                        priorityLabel = req.request.currentPriority,
                        wardName = loc?.municipalWard?.takeIf { it.isNotBlank() } ?: "Unassigned Ward",
                        suburbName = loc?.suburbOrArea?.takeIf { it.isNotBlank() } ?: "Unspecified Suburb",
                        streetAddress = loc?.streetName?.takeIf { it.isNotBlank() } ?: "Unspecified Street",
                        latitude = loc?.latitude,
                        longitude = loc?.longitude
                    )
                }

                val byCategory = summaries
                    .groupBy { it.category.categoryCode }
                    .map { (catCode, list) ->
                        AssetCategoryReportRow(
                            categoryName = catCode.displayName,
                            categoryCode = catCode,
                            totalCount = list.size,
                            damagedOrCriticalCount = list.count {
                                it.isDamaged || it.conditionRating.isDamagedOrCritical
                            },
                            maintenanceRequiredCount = list.count {
                                it.operationalStatus != AssetOperationalStatus.OPERATIONAL &&
                                    it.operationalStatus != AssetOperationalStatus.DECOMMISSIONED
                            }
                        )
                    }
                    .sortedByDescending { it.totalCount }

                val byWard = summaries
                    .groupBy { it.wardName.ifBlank { "Unassigned Ward" } }
                    .map { (ward, list) ->
                        AssetWardReportRow(
                            wardName = ward,
                            totalAssets = list.size,
                            damagedOrCriticalAssets = list.count {
                                it.isDamaged || it.conditionRating.isDamagedOrCritical
                            },
                            outOfServiceAssets = list.count {
                                it.operationalStatus == AssetOperationalStatus.OUT_OF_SERVICE ||
                                    it.operationalStatus == AssetOperationalStatus.UNDER_REPAIR
                            }
                        )
                    }
                    .sortedWith(compareByDescending<AssetWardReportRow> { it.damagedOrCriticalAssets }.thenByDescending { it.totalAssets })

                // Hotspots combine open maintenance requests and damaged assets grouped by (ward, suburb)
                val reqsByArea = openRequests.groupBy {
                    it.wardName to it.suburbName
                }
                val damagedByArea = damagedAssets.groupBy {
                    it.wardName.ifBlank { "Unassigned Ward" } to it.suburbName.ifBlank { "Unspecified Suburb" }
                }
                val allAreaKeys = (reqsByArea.keys + damagedByArea.keys).toSet()
                val hotspots = allAreaKeys.map { (ward, suburb) ->
                    val openCount = reqsByArea[ward to suburb]?.size ?: 0
                    val dmgCount = damagedByArea[ward to suburb]?.size ?: 0
                    LocationHotspotRow(
                        wardName = ward,
                        suburbName = suburb,
                        openMaintenanceRequestsCount = openCount,
                        damagedAssetsCount = dmgCount,
                        totalHotspotScore = openCount + (dmgCount * 2)
                    )
                }.sortedWith(
                    compareByDescending<LocationHotspotRow> { it.totalHotspotScore }
                        .thenByDescending { it.openMaintenanceRequestsCount }
                )

                val coordsCount = summaries.count { it.latitude != null && it.longitude != null } +
                    openRequests.count { it.latitude != null && it.longitude != null }

                GisAssetReportSummary(
                    totalAssets = summaries.size,
                    operationalAssets = operationalCount,
                    damagedAssetsCount = damagedAssets.size,
                    maintenanceRequiredAssetsCount = maintenanceRequiredCount,
                    openMaintenanceRequestsCount = openRequests.size,
                    totalFacilitiesCount = facilityRows.size,
                    coordinatesCapturedCount = coordsCount,
                    assetsByCategory = byCategory,
                    assetsByWard = byWard,
                    damagedAssets = damagedAssets,
                    maintenanceHotspots = hotspots,
                    openRequestsByLocation = openRequests
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun registerAsset(
        actor: AuthenticatedUser,
        input: RegisterAssetInput
    ): GisAssetActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        if (!GisAssetPolicy.canManageAssets(actor)) {
            return@withContext GisAssetActionResult.Failure(
                "Permission denied: only authorised municipal asset management staff may register municipal assets."
            )
        }

        val cleanName = input.name.trim()
        val cleanDesc = input.description.trim()
        if (cleanName.length < 3) {
            return@withContext GisAssetActionResult.Failure("Please enter a valid asset name (at least 3 characters).")
        }
        if (cleanDesc.length < 8) {
            return@withContext GisAssetActionResult.Failure("Please provide a clear asset description (at least 8 characters).")
        }

        val locError = GisAssetPolicy.validateLocationInput(input.location)
        if (locError != null) {
            return@withContext GisAssetActionResult.Failure(locError)
        }

        val category = gisDao.getAssetCategoryById(input.categoryId)
            ?: return@withContext GisAssetActionResult.Failure("Selected asset category was not found.")
        val department = departmentDao.getDepartmentById(input.responsibleDepartmentId)
            ?: return@withContext GisAssetActionResult.Failure("Selected responsible department was not found.")

        if (input.linkedFacilityId != null && facilityDao.getFacilityById(input.linkedFacilityId) == null) {
            return@withContext GisAssetActionResult.Failure("Selected municipal facility reference does not exist.")
        }

        val requestedNumber = input.assetNumber?.trim()?.uppercase(Locale.US)?.takeIf { it.isNotEmpty() }
        if (requestedNumber != null && gisDao.getAssetByNumber(requestedNumber) != null) {
            return@withContext GisAssetActionResult.Failure(
                "Asset number $requestedNumber is already in use. Asset numbers must be unique."
            )
        }

        val now = System.currentTimeMillis()
        val isDamaged = input.conditionRating.isDamagedOrCritical

        var createdAssetId = 0L
        var generatedNumber = ""

        database.withTransaction {
            val nextSeq = (gisDao.getMaxAssetId() ?: 0L) + 1L
            generatedNumber = requestedNumber ?: generateUniqueAssetNumber(nextSeq)

            createdAssetId = gisDao.insertAsset(
                MunicipalAssetEntity(
                    assetNumber = generatedNumber,
                    name = cleanName,
                    description = cleanDesc,
                    categoryId = category.categoryId,
                    responsibleDepartmentId = department.departmentId,
                    linkedFacilityId = input.linkedFacilityId,
                    acquisitionOrInstallDateEpochDay = input.acquisitionOrInstallDateEpochDay,
                    estimatedUsefulLifeYears = input.estimatedUsefulLifeYears?.takeIf { it > 0 },
                    conditionRating = input.conditionRating.code,
                    operationalStatus = input.operationalStatus.code,
                    isDamaged = isDamaged,
                    damageSummary = if (isDamaged) "Registered with ${input.conditionRating.displayName} condition." else null,
                    lastInspectionAtEpochMillis = null,
                    isDemonstrationData = false,
                    createdByUserId = actor.userId,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )

            saveAssetLocationAndGeoRef(
                assetId = createdAssetId,
                assetNumber = generatedNumber,
                location = input.location,
                updatedAt = now
            )

            gisDao.insertConditionHistory(
                AssetConditionHistoryEntity(
                    assetId = createdAssetId,
                    previousCondition = null,
                    newCondition = input.conditionRating.code,
                    previousOperationalStatus = null,
                    newOperationalStatus = input.operationalStatus.code,
                    changedByUserId = actor.userId,
                    changeSource = "REGISTRATION",
                    reason = "Initial registration in municipal asset register.",
                    changedAtEpochMillis = now
                )
            )
        }

        GisAssetActionResult.Success(
            message = "Municipal asset $generatedNumber registered successfully.",
            assetId = createdAssetId,
            assetNumber = generatedNumber
        )
    }

    override suspend fun updateAsset(
        actor: AuthenticatedUser,
        input: UpdateAssetInput
    ): GisAssetActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        if (!GisAssetPolicy.canManageAssets(actor)) {
            return@withContext GisAssetActionResult.Failure(
                "Permission denied: only authorised municipal asset management staff may update municipal assets."
            )
        }

        val existing = gisDao.getAssetById(input.assetId)
            ?: return@withContext GisAssetActionResult.Failure("Municipal asset record could not be found.")

        val cleanName = input.name.trim()
        val cleanDesc = input.description.trim()
        val cleanReason = input.updateReason.trim().ifBlank { "Updated asset register details." }
        if (cleanName.length < 3) {
            return@withContext GisAssetActionResult.Failure("Asset name must be at least 3 characters.")
        }
        if (cleanDesc.length < 8) {
            return@withContext GisAssetActionResult.Failure("Asset description must be at least 8 characters.")
        }

        val locError = GisAssetPolicy.validateLocationInput(input.location)
        if (locError != null) {
            return@withContext GisAssetActionResult.Failure(locError)
        }

        val category = gisDao.getAssetCategoryById(input.categoryId)
            ?: return@withContext GisAssetActionResult.Failure("Selected asset category was not found.")
        val department = departmentDao.getDepartmentById(input.responsibleDepartmentId)
            ?: return@withContext GisAssetActionResult.Failure("Selected responsible department was not found.")

        if (input.linkedFacilityId != null && facilityDao.getFacilityById(input.linkedFacilityId) == null) {
            return@withContext GisAssetActionResult.Failure("Selected municipal facility reference does not exist.")
        }

        val now = System.currentTimeMillis()
        val newIsDamaged = input.conditionRating.isDamagedOrCritical

        database.withTransaction {
            gisDao.updateAsset(
                existing.copy(
                    name = cleanName,
                    description = cleanDesc,
                    categoryId = category.categoryId,
                    responsibleDepartmentId = department.departmentId,
                    linkedFacilityId = input.linkedFacilityId,
                    acquisitionOrInstallDateEpochDay = input.acquisitionOrInstallDateEpochDay,
                    estimatedUsefulLifeYears = input.estimatedUsefulLifeYears?.takeIf { it > 0 },
                    conditionRating = input.conditionRating.code,
                    operationalStatus = input.operationalStatus.code,
                    isDamaged = newIsDamaged,
                    damageSummary = if (newIsDamaged) existing.damageSummary ?: cleanReason else null,
                    updatedAtEpochMillis = now
                )
            )

            saveAssetLocationAndGeoRef(
                assetId = existing.assetId,
                assetNumber = existing.assetNumber,
                location = input.location,
                updatedAt = now
            )

            if (existing.conditionRating != input.conditionRating.code ||
                existing.operationalStatus != input.operationalStatus.code
            ) {
                gisDao.insertConditionHistory(
                    AssetConditionHistoryEntity(
                        assetId = existing.assetId,
                        previousCondition = existing.conditionRating,
                        newCondition = input.conditionRating.code,
                        previousOperationalStatus = existing.operationalStatus,
                        newOperationalStatus = input.operationalStatus.code,
                        changedByUserId = actor.userId,
                        changeSource = "STATUS_UPDATE",
                        reason = cleanReason,
                        changedAtEpochMillis = now
                    )
                )
            }
        }

        GisAssetActionResult.Success(
            message = "Updated asset ${existing.assetNumber}.",
            assetId = existing.assetId,
            assetNumber = existing.assetNumber
        )
    }

    override suspend fun recordInspection(
        actor: AuthenticatedUser,
        input: RecordAssetInspectionInput
    ): GisAssetActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        if (!GisAssetPolicy.canInspectOrReportDamage(actor)) {
            return@withContext GisAssetActionResult.Failure(
                "Permission denied: only authorised municipal staff may record asset inspections."
            )
        }

        val asset = gisDao.getAssetById(input.assetId)
            ?: return@withContext GisAssetActionResult.Failure("Municipal asset not found.")

        val findings = input.findingsSummary.trim()
        if (findings.length < 6) {
            return@withContext GisAssetActionResult.Failure("Please enter inspection findings (at least 6 characters).")
        }

        val coordErr = GisAssetPolicy.validateOptionalCoordinates(
            input.latitudeAtInspection,
            input.longitudeAtInspection
        )
        if (coordErr != null) {
            return@withContext GisAssetActionResult.Failure(coordErr)
        }

        val now = System.currentTimeMillis()
        val damagedNow = input.damageReported || input.recordedCondition.isDamagedOrCritical

        database.withTransaction {
            gisDao.insertInspection(
                AssetInspectionEntity(
                    assetId = asset.assetId,
                    inspectorUserId = actor.userId,
                    inspectionType = input.inspectionType.code,
                    recordedCondition = input.recordedCondition.code,
                    recordedOperationalStatus = input.recordedOperationalStatus.code,
                    damageReported = damagedNow,
                    findingsSummary = findings,
                    recommendedAction = input.recommendedAction?.trim()?.takeIf { it.isNotEmpty() },
                    latitudeAtInspection = input.latitudeAtInspection,
                    longitudeAtInspection = input.longitudeAtInspection,
                    inspectedAtEpochMillis = now
                )
            )

            gisDao.updateAsset(
                asset.copy(
                    conditionRating = input.recordedCondition.code,
                    operationalStatus = input.recordedOperationalStatus.code,
                    isDamaged = damagedNow,
                    damageSummary = if (damagedNow) findings else null,
                    lastInspectionAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )

            gisDao.insertConditionHistory(
                AssetConditionHistoryEntity(
                    assetId = asset.assetId,
                    previousCondition = asset.conditionRating,
                    newCondition = input.recordedCondition.code,
                    previousOperationalStatus = asset.operationalStatus,
                    newOperationalStatus = input.recordedOperationalStatus.code,
                    changedByUserId = actor.userId,
                    changeSource = "INSPECTION",
                    reason = findings,
                    changedAtEpochMillis = now
                )
            )
        }

        if (damagedNow) {
            emitDamageAlertNotifications(asset, findings, now)
        }

        GisAssetActionResult.Success(
            message = "Inspection recorded for ${asset.assetNumber}.",
            assetId = asset.assetId,
            assetNumber = asset.assetNumber
        )
    }

    override suspend fun reportDamage(
        actor: AuthenticatedUser,
        input: ReportAssetDamageInput
    ): GisAssetActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        if (!GisAssetPolicy.canInspectOrReportDamage(actor)) {
            return@withContext GisAssetActionResult.Failure(
                "Permission denied: only authorised municipal staff may report asset damage."
            )
        }

        val asset = gisDao.getAssetById(input.assetId)
            ?: return@withContext GisAssetActionResult.Failure("Municipal asset not found.")

        val summary = input.damageSummary.trim()
        if (summary.length < 6) {
            return@withContext GisAssetActionResult.Failure("Please describe the asset damage (at least 6 characters).")
        }

        val coordErr = GisAssetPolicy.validateOptionalCoordinates(input.latitude, input.longitude)
        if (coordErr != null) {
            return@withContext GisAssetActionResult.Failure(coordErr)
        }

        val effectiveCondition = if (input.severityCondition.isDamagedOrCritical) {
            input.severityCondition
        } else {
            AssetConditionRating.DAMAGED
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            gisDao.insertInspection(
                AssetInspectionEntity(
                    assetId = asset.assetId,
                    inspectorUserId = actor.userId,
                    inspectionType = InspectionType.DAMAGE_ASSESSMENT.code,
                    recordedCondition = effectiveCondition.code,
                    recordedOperationalStatus = input.newOperationalStatus.code,
                    damageReported = true,
                    findingsSummary = summary,
                    recommendedAction = input.recommendedAction?.trim()?.takeIf { it.isNotEmpty() },
                    latitudeAtInspection = input.latitude,
                    longitudeAtInspection = input.longitude,
                    inspectedAtEpochMillis = now
                )
            )

            gisDao.updateAsset(
                asset.copy(
                    conditionRating = effectiveCondition.code,
                    operationalStatus = input.newOperationalStatus.code,
                    isDamaged = true,
                    damageSummary = summary,
                    lastInspectionAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )

            gisDao.insertConditionHistory(
                AssetConditionHistoryEntity(
                    assetId = asset.assetId,
                    previousCondition = asset.conditionRating,
                    newCondition = effectiveCondition.code,
                    previousOperationalStatus = asset.operationalStatus,
                    newOperationalStatus = input.newOperationalStatus.code,
                    changedByUserId = actor.userId,
                    changeSource = "DAMAGE_REPORT",
                    reason = summary,
                    changedAtEpochMillis = now
                )
            )
        }

        emitDamageAlertNotifications(asset, summary, now)

        GisAssetActionResult.Success(
            message = "Damage report recorded for ${asset.assetNumber}.",
            assetId = asset.assetId,
            assetNumber = asset.assetNumber
        )
    }

    override suspend fun recordOrLinkMaintenance(
        actor: AuthenticatedUser,
        input: RecordAssetMaintenanceInput
    ): GisAssetActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        if (!GisAssetPolicy.canRecordOrLinkMaintenance(actor)) {
            return@withContext GisAssetActionResult.Failure(
                "Permission denied: only authorised operational staff may record asset maintenance or link service requests."
            )
        }

        val asset = gisDao.getAssetById(input.assetId)
            ?: return@withContext GisAssetActionResult.Failure("Municipal asset not found.")

        val summary = input.workSummary.trim()
        val notes = input.workPerformedNotes.trim()
        if (summary.length < 4) {
            return@withContext GisAssetActionResult.Failure("Please enter a concise maintenance work summary.")
        }
        if (notes.length < 6) {
            return@withContext GisAssetActionResult.Failure("Please enter maintenance work notes (at least 6 characters).")
        }

        val linkedRequestId = input.linkedMaintenanceRequestId
        var linkedRefLabel: String? = null
        if (linkedRequestId != null) {
            val request = maintenanceRequestDao.getRequestById(linkedRequestId)
                ?: return@withContext GisAssetActionResult.Failure("Selected maintenance request could not be found.")
            if (gisDao.countAssetRequestLink(asset.assetId, linkedRequestId) > 0) {
                return@withContext GisAssetActionResult.Failure(
                    "Maintenance request ${request.requestReference} is already linked to ${asset.assetNumber}."
                )
            }
            linkedRefLabel = request.requestReference
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            gisDao.insertMaintenanceHistory(
                AssetMaintenanceHistoryEntity(
                    assetId = asset.assetId,
                    linkedMaintenanceRequestId = linkedRequestId,
                    maintenanceType = input.maintenanceType.code,
                    workSummary = summary,
                    workPerformedNotes = notes,
                    costCents = input.costCents?.takeIf { it >= 0L },
                    recordedByUserId = actor.userId,
                    performedAtEpochMillis = now,
                    createdAtEpochMillis = now
                )
            )

            val nextCondition = input.updatedCondition?.code ?: asset.conditionRating
            val nextStatus = input.updatedOperationalStatus?.code ?: asset.operationalStatus
            val nextDamaged = AssetConditionRating.fromCode(nextCondition).isDamagedOrCritical

            if (nextCondition != asset.conditionRating || nextStatus != asset.operationalStatus) {
                gisDao.updateAsset(
                    asset.copy(
                        conditionRating = nextCondition,
                        operationalStatus = nextStatus,
                        isDamaged = nextDamaged,
                        damageSummary = if (nextDamaged) asset.damageSummary else null,
                        updatedAtEpochMillis = now
                    )
                )
                gisDao.insertConditionHistory(
                    AssetConditionHistoryEntity(
                        assetId = asset.assetId,
                        previousCondition = asset.conditionRating,
                        newCondition = nextCondition,
                        previousOperationalStatus = asset.operationalStatus,
                        newOperationalStatus = nextStatus,
                        changedByUserId = actor.userId,
                        changeSource = "MAINTENANCE_COMPLETION",
                        reason = summary,
                        changedAtEpochMillis = now
                    )
                )
            }
        }

        val successMsg = if (linkedRefLabel != null) {
            "Linked request $linkedRefLabel and recorded maintenance for ${asset.assetNumber}."
        } else {
            "Recorded maintenance history for ${asset.assetNumber}."
        }
        GisAssetActionResult.Success(
            message = successMsg,
            assetId = asset.assetId,
            assetNumber = asset.assetNumber
        )
    }

    private suspend fun saveAssetLocationAndGeoRef(
        assetId: Long,
        assetNumber: String,
        location: LocationEntryInput,
        updatedAt: Long
    ) {
        val ward = location.wardId?.let { gisDao.getWardById(it) }
            ?: gisDao.getWardByName(location.wardName.trim())
        val suburb = location.suburbId?.let { gisDao.getSuburbById(it) }
            ?: gisDao.getSuburbByName(location.suburbName.trim())

        val hasCoords = location.latitude != null && location.longitude != null
        val source = when {
            !hasCoords -> LocationCaptureSource.MANUAL
            location.locationSource == LocationCaptureSource.NONE -> LocationCaptureSource.MANUAL_WITH_GPS
            else -> location.locationSource
        }

        val parcel = location.gisParcelCode?.trim()?.takeIf { it.isNotEmpty() }
            ?: "GIS-$assetNumber"

        gisDao.upsertAssetLocation(
            AssetLocationEntity(
                assetId = assetId,
                wardId = ward?.wardId,
                suburbId = suburb?.suburbId,
                wardName = ward?.wardName ?: location.wardName.trim(),
                suburbName = suburb?.suburbName ?: location.suburbName.trim(),
                streetAddress = location.streetAddress.trim(),
                landmark = location.landmark?.trim()?.takeIf { it.isNotEmpty() },
                locationDescription = location.locationDescription.trim(),
                latitude = location.latitude,
                longitude = location.longitude,
                locationSource = source.code,
                gisParcelCode = parcel,
                updatedAtEpochMillis = updatedAt
            )
        )

        val existingGeo = gisDao.getGeographicReferenceForEntity("ASSET", assetId)
        gisDao.upsertGeographicReference(
            GeographicReferenceEntity(
                geoRefId = existingGeo?.geoRefId ?: 0L,
                referenceCode = existingGeo?.referenceCode ?: "GEO-$assetNumber",
                entityType = "ASSET",
                entityId = assetId,
                gisParcelCode = parcel,
                wardName = ward?.wardName ?: location.wardName.trim(),
                suburbName = suburb?.suburbName ?: location.suburbName.trim(),
                streetAddress = location.streetAddress.trim(),
                landmark = location.landmark?.trim()?.takeIf { it.isNotEmpty() },
                latitude = location.latitude,
                longitude = location.longitude,
                coordinateSource = source.code,
                mapSdkReady = false,
                notes = location.locationDescription.trim(),
                updatedAtEpochMillis = updatedAt
            )
        )
    }

    private suspend fun generateUniqueAssetNumber(startSeq: Long): String {
        val year = Year.now().value
        var seq = startSeq
        while (true) {
            val candidate = String.format(Locale.US, "AST-%d-%05d", year, seq)
            if (gisDao.getAssetByNumber(candidate) == null) {
                return candidate
            }
            seq += 1L
        }
    }

    private suspend fun emitDamageAlertNotifications(
        asset: MunicipalAssetEntity,
        summary: String,
        now: Long
    ) {
        val allUsers = userDao.getAllUsersWithRoles()
        val recipients = allUsers.filter { rel ->
            rel.user.isActive && rel.roles.any { role ->
                val roleType = UserRoleType.fromCode(role.roleCode)
                roleType == UserRoleType.ADMINISTRATOR ||
                    roleType == UserRoleType.SUPERVISOR ||
                    roleType == UserRoleType.DEPARTMENT_MANAGER
            }
        }
        recipients.forEach { recipient ->
            val notifId = notificationDao.insertNotification(
                NotificationEntity(
                    recipientUserId = recipient.user.userId,
                    categoryCode = NotificationCategory.MAINTENANCE.code,
                    title = "Asset Damage Alert: ${asset.assetNumber}",
                    message = "${asset.name}: $summary",
                    priority = NotificationPriority.IMPORTANT.code,
                    relatedEntityType = "ASSET",
                    relatedEntityId = asset.assetId,
                    actionLabel = "Inspect Asset",
                    isDemonstrationData = asset.isDemonstrationData,
                    createdAtEpochMillis = now
                )
            )
            notificationDao.upsertReadState(
                NotificationReadStateEntity(
                    notificationId = notifId,
                    userId = recipient.user.userId,
                    isRead = false,
                    isArchived = false,
                    updatedAtEpochMillis = now
                )
            )
        }
    }

    private fun assetToMapLocation(rel: MunicipalAssetWithDetails): MapLocationItem {
        val categoryCode = AssetCategoryCode.fromCode(rel.category.categoryCode)
        val condition = AssetConditionRating.fromCode(rel.asset.conditionRating)
        val status = AssetOperationalStatus.fromCode(rel.asset.operationalStatus)
        val loc = rel.location
        val attention = rel.asset.isDamaged ||
            condition.isDamagedOrCritical ||
            status != AssetOperationalStatus.OPERATIONAL
        return MapLocationItem(
            stableKey = "ASSET:${rel.asset.assetId}",
            entityType = MapPinEntityType.ASSET,
            entityId = rel.asset.assetId,
            referenceCode = rel.asset.assetNumber,
            title = rel.asset.name,
            categoryLabel = categoryCode.displayName,
            mapLayer = categoryCode.mapLayer,
            wardName = loc?.wardName ?: "Unspecified Ward",
            suburbName = loc?.suburbName ?: "Unspecified Suburb",
            streetAddress = loc?.streetAddress ?: "Unspecified Street",
            landmark = loc?.landmark,
            statusLabel = status.displayName,
            conditionOrUrgencyLabel = "Condition: ${condition.displayName}",
            latitude = loc?.latitude,
            longitude = loc?.longitude,
            locationSource = LocationCaptureSource.fromCode(loc?.locationSource),
            gisParcelCode = loc?.gisParcelCode,
            isAttentionNeeded = attention,
            isDemonstrationData = rel.asset.isDemonstrationData
        )
    }

    private fun facilityToMapLocation(
        rel: FacilityWithDetails,
        lat: Double?,
        lon: Double?,
        sourceCode: String?,
        parcelCode: String?
    ): MapLocationItem {
        return MapLocationItem(
            stableKey = "FACILITY:${rel.facility.facilityId}",
            entityType = MapPinEntityType.FACILITY,
            entityId = rel.facility.facilityId,
            referenceCode = rel.facility.facilityCode,
            title = rel.facility.name,
            categoryLabel = rel.category.name,
            mapLayer = MapLayerType.FACILITIES,
            wardName = rel.facility.municipalWard?.takeIf { it.isNotBlank() } ?: "Unspecified Ward",
            suburbName = rel.facility.suburbOrArea,
            streetAddress = rel.facility.physicalAddress,
            landmark = rel.category.name,
            statusLabel = rel.facility.availabilityStatus,
            conditionOrUrgencyLabel = "Capacity ${rel.facility.capacity}",
            latitude = lat,
            longitude = lon,
            locationSource = if (lat != null && lon != null) {
                LocationCaptureSource.fromCode(sourceCode)
            } else {
                LocationCaptureSource.MANUAL
            },
            gisParcelCode = parcelCode ?: rel.facility.facilityCode,
            isAttentionNeeded = !rel.facility.availabilityStatus.equals("AVAILABLE", ignoreCase = true),
            isDemonstrationData = rel.facility.isDemonstrationData
        )
    }

    private fun requestToMapLocation(rel: MaintenanceOperationalRequestWithDetails): MapLocationItem? {
        val loc = rel.location ?: return null
        val status = MaintenanceRequestStatus.fromCode(rel.request.currentStatus)
        return MapLocationItem(
            stableKey = "REQUEST:${rel.request.requestId}",
            entityType = MapPinEntityType.MAINTENANCE_REQUEST,
            entityId = rel.request.requestId,
            referenceCode = rel.request.requestReference,
            title = rel.request.title,
            categoryLabel = rel.category.name,
            mapLayer = MapLayerType.MAINTENANCE_REQUESTS,
            wardName = loc.municipalWard?.takeIf { it.isNotBlank() } ?: "Unspecified Ward",
            suburbName = loc.suburbOrArea,
            streetAddress = loc.streetName,
            landmark = loc.locationDescription,
            statusLabel = status.citizenLabel,
            conditionOrUrgencyLabel = rel.request.currentPriority?.let { "Priority: $it" },
            latitude = loc.latitude,
            longitude = loc.longitude,
            locationSource = LocationCaptureSource.fromCode(loc.locationSource),
            gisParcelCode = loc.gisParcelCode,
            isAttentionNeeded = !status.isTerminal,
            isDemonstrationData = false
        )
    }

    private suspend fun buildAssetDetail(rel: MunicipalAssetWithDetails): MunicipalAssetDetail {
        val usersMap = userDao.getAllUsersWithRoles().associateBy { it.user.userId }
        val categoryItem = AssetCategoryItem(
            categoryId = rel.category.categoryId,
            categoryCode = AssetCategoryCode.fromCode(rel.category.categoryCode),
            displayName = rel.category.displayName,
            description = rel.category.description,
            defaultDepartmentCode = rel.category.defaultDepartmentCode,
            mapLayer = MapLayerType.fromCode(rel.category.mapLayerKey)
        )
        val loc = rel.location
        val locationItem = AssetLocationItem(
            wardId = loc?.wardId,
            suburbId = loc?.suburbId,
            wardName = loc?.wardName ?: "Unspecified Ward",
            suburbName = loc?.suburbName ?: "Unspecified Suburb",
            streetAddress = loc?.streetAddress ?: "Unspecified Street",
            landmark = loc?.landmark,
            locationDescription = loc?.locationDescription ?: "",
            latitude = loc?.latitude,
            longitude = loc?.longitude,
            locationSource = LocationCaptureSource.fromCode(loc?.locationSource),
            gisParcelCode = loc?.gisParcelCode
        )

        val inspectionItems = rel.inspections
            .sortedByDescending { it.inspectedAtEpochMillis }
            .map { insp ->
                val inspectorName = usersMap[insp.inspectorUserId]?.user?.fullName ?: "Municipal Staff"
                AssetInspectionItem(
                    inspectionId = insp.inspectionId,
                    assetId = insp.assetId,
                    inspectorUserId = insp.inspectorUserId,
                    inspectorName = inspectorName,
                    inspectionType = InspectionType.fromCode(insp.inspectionType),
                    recordedCondition = AssetConditionRating.fromCode(insp.recordedCondition),
                    recordedOperationalStatus = AssetOperationalStatus.fromCode(insp.recordedOperationalStatus),
                    damageReported = insp.damageReported,
                    findingsSummary = insp.findingsSummary,
                    recommendedAction = insp.recommendedAction,
                    latitudeAtInspection = insp.latitudeAtInspection,
                    longitudeAtInspection = insp.longitudeAtInspection,
                    inspectedAtEpochMillis = insp.inspectedAtEpochMillis
                )
            }

        val conditionItems = rel.conditionHistory
            .sortedByDescending { it.changedAtEpochMillis }
            .map { hist ->
                val changedByName = hist.changedByUserId?.let { usersMap[it]?.user?.fullName } ?: "System Seed"
                AssetConditionHistoryItem(
                    historyId = hist.historyId,
                    assetId = hist.assetId,
                    previousCondition = hist.previousCondition?.let { AssetConditionRating.fromCode(it) },
                    newCondition = AssetConditionRating.fromCode(hist.newCondition),
                    previousOperationalStatus = hist.previousOperationalStatus?.let {
                        AssetOperationalStatus.fromCode(it)
                    },
                    newOperationalStatus = AssetOperationalStatus.fromCode(hist.newOperationalStatus),
                    changedByName = changedByName,
                    changeSource = hist.changeSource,
                    reason = hist.reason,
                    changedAtEpochMillis = hist.changedAtEpochMillis
                )
            }

        val maintenanceItems = rel.maintenanceHistory
            .sortedByDescending { it.performedAtEpochMillis }
            .map { mh ->
                val req = mh.linkedMaintenanceRequestId?.let { maintenanceRequestDao.getRequestById(it) }
                val recorderName = mh.recordedByUserId?.let { usersMap[it]?.user?.fullName } ?: "Municipal Staff"
                AssetMaintenanceHistoryItem(
                    maintenanceHistoryId = mh.maintenanceHistoryId,
                    assetId = mh.assetId,
                    linkedMaintenanceRequestId = mh.linkedMaintenanceRequestId,
                    linkedMaintenanceRequestRef = req?.requestReference,
                    linkedMaintenanceRequestTitle = req?.title,
                    linkedMaintenanceRequestStatus = req?.currentStatus?.let {
                        MaintenanceRequestStatus.fromCode(it)
                    },
                    maintenanceType = AssetMaintenanceType.fromCode(mh.maintenanceType),
                    workSummary = mh.workSummary,
                    workPerformedNotes = mh.workPerformedNotes,
                    costCents = mh.costCents,
                    recordedByName = recorderName,
                    performedAtEpochMillis = mh.performedAtEpochMillis
                )
            }

        return MunicipalAssetDetail(
            assetId = rel.asset.assetId,
            assetNumber = rel.asset.assetNumber,
            name = rel.asset.name,
            description = rel.asset.description,
            category = categoryItem,
            responsibleDepartmentId = rel.responsibleDepartment.departmentId,
            responsibleDepartmentName = rel.responsibleDepartment.name,
            linkedFacilityId = rel.linkedFacility?.facilityId,
            linkedFacilityName = rel.linkedFacility?.name,
            acquisitionOrInstallDateEpochDay = rel.asset.acquisitionOrInstallDateEpochDay,
            estimatedUsefulLifeYears = rel.asset.estimatedUsefulLifeYears,
            conditionRating = AssetConditionRating.fromCode(rel.asset.conditionRating),
            operationalStatus = AssetOperationalStatus.fromCode(rel.asset.operationalStatus),
            isDamaged = rel.asset.isDamaged,
            damageSummary = rel.asset.damageSummary,
            lastInspectionAtEpochMillis = rel.asset.lastInspectionAtEpochMillis,
            isDemonstrationData = rel.asset.isDemonstrationData,
            location = locationItem,
            inspections = inspectionItems,
            conditionHistory = conditionItems,
            maintenanceHistory = maintenanceItems,
            createdAtEpochMillis = rel.asset.createdAtEpochMillis,
            updatedAtEpochMillis = rel.asset.updatedAtEpochMillis
        )
    }

    private fun MunicipalAssetWithDetails.toSummary(): MunicipalAssetSummary {
        val catCode = AssetCategoryCode.fromCode(category.categoryCode)
        return MunicipalAssetSummary(
            assetId = asset.assetId,
            assetNumber = asset.assetNumber,
            name = asset.name,
            category = AssetCategoryItem(
                categoryId = category.categoryId,
                categoryCode = catCode,
                displayName = category.displayName,
                description = category.description,
                defaultDepartmentCode = category.defaultDepartmentCode,
                mapLayer = MapLayerType.fromCode(category.mapLayerKey)
            ),
            responsibleDepartmentId = responsibleDepartment.departmentId,
            responsibleDepartmentName = responsibleDepartment.name,
            linkedFacilityId = linkedFacility?.facilityId,
            linkedFacilityName = linkedFacility?.name,
            conditionRating = AssetConditionRating.fromCode(asset.conditionRating),
            operationalStatus = AssetOperationalStatus.fromCode(asset.operationalStatus),
            isDamaged = asset.isDamaged,
            wardName = location?.wardName ?: "Unspecified Ward",
            suburbName = location?.suburbName ?: "Unspecified Suburb",
            streetAddress = location?.streetAddress ?: "Unspecified Street",
            latitude = location?.latitude,
            longitude = location?.longitude,
            locationSource = LocationCaptureSource.fromCode(location?.locationSource),
            gisParcelCode = location?.gisParcelCode,
            inspectionCount = inspections.size,
            maintenanceCount = maintenanceHistory.size,
            lastInspectionAtEpochMillis = asset.lastInspectionAtEpochMillis,
            isDemonstrationData = asset.isDemonstrationData,
            updatedAtEpochMillis = asset.updatedAtEpochMillis
        )
    }
}
