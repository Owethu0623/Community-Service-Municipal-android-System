package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.JobVacancyEntity

data class JobVacancyWithDetails(
    @Embedded
    val vacancy: JobVacancyEntity,

    @Relation(
        parentColumn = "department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?
)
