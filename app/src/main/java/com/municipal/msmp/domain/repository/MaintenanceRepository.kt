package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.EditMaintenanceRequestInput
import com.municipal.msmp.domain.model.MaintenanceActionResult
import com.municipal.msmp.domain.model.MaintenanceCategory
import com.municipal.msmp.domain.model.MaintenanceRequestDetail
import com.municipal.msmp.domain.model.MaintenanceSubmissionResult
import com.municipal.msmp.domain.model.SubmitMaintenanceRequestInput
import kotlinx.coroutines.flow.Flow

/**
 * Contract for Module 2 Municipal Maintenance & Service Request Management.
 */
interface MaintenanceRepository {

    fun observeActiveCategories(): Flow<List<MaintenanceCategory>>

    suspend fun getActiveCategories(): List<MaintenanceCategory>

    suspend fun getCategoryById(categoryId: Long): MaintenanceCategory?

    fun observeCitizenRequests(citizenUserId: Long): Flow<List<MaintenanceRequestDetail>>

    fun observeCitizenRequestDetail(
        requestId: Long,
        citizenUserId: Long
    ): Flow<MaintenanceRequestDetail?>

    suspend fun getCitizenRequestDetail(
        requestId: Long,
        citizenUserId: Long
    ): MaintenanceRequestDetail?

    suspend fun submitMaintenanceRequest(
        input: SubmitMaintenanceRequestInput
    ): MaintenanceSubmissionResult

    suspend fun updateCitizenRequest(
        input: EditMaintenanceRequestInput
    ): MaintenanceActionResult

    suspend fun cancelOrRequestCancellation(
        requestId: Long,
        citizenUserId: Long,
        reason: String
    ): MaintenanceActionResult

    suspend fun addCitizenFollowUpComment(
        requestId: Long,
        citizenUserId: Long,
        commentText: String
    ): MaintenanceActionResult
}
