package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.BookingRequirementEntity
import com.municipal.msmp.data.local.entity.FacilityCategoryEntity
import com.municipal.msmp.data.local.entity.FacilityClosureEntity
import com.municipal.msmp.data.local.entity.FacilityEntity
import com.municipal.msmp.data.local.entity.FacilityImageEntity
import com.municipal.msmp.data.local.entity.FacilityOperatingHoursEntity
import com.municipal.msmp.data.local.entity.FacilityRateEntity

data class FacilityWithDetails(
    @Embedded
    val facility: FacilityEntity,

    @Relation(
        parentColumn = "category_id",
        entityColumn = "categoryId"
    )
    val category: FacilityCategoryEntity,

    @Relation(
        parentColumn = "facilityId",
        entityColumn = "facility_id"
    )
    val images: List<FacilityImageEntity>,

    @Relation(
        parentColumn = "facilityId",
        entityColumn = "facility_id"
    )
    val operatingHours: List<FacilityOperatingHoursEntity>,

    @Relation(
        parentColumn = "facilityId",
        entityColumn = "facility_id"
    )
    val closures: List<FacilityClosureEntity>,

    @Relation(
        parentColumn = "facilityId",
        entityColumn = "facility_id"
    )
    val rates: List<FacilityRateEntity>,

    @Relation(
        parentColumn = "facilityId",
        entityColumn = "facility_id"
    )
    val requirements: List<BookingRequirementEntity>
)
