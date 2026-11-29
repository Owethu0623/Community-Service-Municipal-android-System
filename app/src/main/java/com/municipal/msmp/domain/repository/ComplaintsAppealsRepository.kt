package com.municipal.msmp.domain.repository

import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.domain.model.AppealActionResult
import com.municipal.msmp.domain.model.AppealDetail
import com.municipal.msmp.domain.model.AppealStatus
import com.municipal.msmp.domain.model.AppealSummary
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.ComplaintActionResult
import com.municipal.msmp.domain.model.ComplaintCategoryItem
import com.municipal.msmp.domain.model.ComplaintDetail
import com.municipal.msmp.domain.model.ComplaintSummary
import com.municipal.msmp.domain.model.CreateConsultationInput
import com.municipal.msmp.domain.model.EligibleAppealTarget
import com.municipal.msmp.domain.model.LocalEvidenceDraft
import com.municipal.msmp.domain.model.ParticipationActionResult
import com.municipal.msmp.domain.model.PublicAnnouncementRecord
import com.municipal.msmp.domain.model.PublicConsultationDetail
import com.municipal.msmp.domain.model.SubmitAppealInput
import com.municipal.msmp.domain.model.SubmitComplaintInput
import com.municipal.msmp.domain.model.SubmitConsultationResponseInput
import kotlinx.coroutines.flow.Flow

interface ComplaintsAppealsRepository {

    fun observeCategories(): Flow<List<ComplaintCategoryItem>>

    fun observeActiveDepartments(): Flow<List<DepartmentEntity>>

    fun observeCitizenComplaints(citizenUserId: Long): Flow<List<ComplaintSummary>>

    fun observeAllComplaints(actingUser: AuthenticatedUser): Flow<List<ComplaintSummary>>

    fun observeComplaintDetail(complaintId: Long, actingUser: AuthenticatedUser): Flow<ComplaintDetail?>

    suspend fun submitComplaint(
        actingUser: AuthenticatedUser,
        input: SubmitComplaintInput
    ): ComplaintActionResult

    suspend fun acknowledgeAndReviewComplaint(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        notes: String
    ): ComplaintActionResult

    suspend fun assignComplaintDepartment(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        departmentId: Long,
        officerUserId: Long?,
        assignmentReason: String
    ): ComplaintActionResult

    suspend fun requestComplaintInformation(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        prompt: String
    ): ComplaintActionResult

    suspend fun submitCitizenComplaintReply(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        replyText: String,
        attachments: List<LocalEvidenceDraft> = emptyList()
    ): ComplaintActionResult

    /**
     * Records a strictly internal investigation note (`isPrivate = true`) that is never exposed
     * to citizens.
     */
    suspend fun addInternalInvestigationNote(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        findingSummary: String,
        internalNotes: String,
        evidenceReviewedSummary: String?,
        recommendedAction: String?
    ): ComplaintActionResult

    suspend fun escalateComplaint(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        escalationReason: String
    ): ComplaintActionResult

    suspend fun resolveOrRejectComplaint(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        isResolved: Boolean,
        resolutionSummary: String,
        reason: String,
        correctiveAction: String?,
        isAppealable: Boolean = true
    ): ComplaintActionResult

    suspend fun closeComplaint(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        closingNotes: String
    ): ComplaintActionResult

    // Appeals
    suspend fun getEligibleAppealTargets(actingUser: AuthenticatedUser): List<EligibleAppealTarget>

    fun observeUserAppeals(userId: Long): Flow<List<AppealSummary>>

    fun observeAllAppeals(actingUser: AuthenticatedUser): Flow<List<AppealSummary>>

    fun observeAppealDetail(appealId: Long, actingUser: AuthenticatedUser): Flow<AppealDetail?>

    suspend fun submitAppeal(
        actingUser: AuthenticatedUser,
        input: SubmitAppealInput
    ): AppealActionResult

    suspend fun recordAppealReviewStep(
        actingUser: AuthenticatedUser,
        appealId: Long,
        newStatus: AppealStatus,
        decisionOutcome: String,
        decisionReason: String,
        remedialInstructions: String? = null
    ): AppealActionResult

    // Public Participation & Announcements
    fun observePublicAnnouncements(): Flow<List<PublicAnnouncementRecord>>

    fun observeConsultations(actingUser: AuthenticatedUser?): Flow<List<PublicConsultationDetail>>

    fun observeConsultationDetail(
        consultationId: Long,
        actingUser: AuthenticatedUser?
    ): Flow<PublicConsultationDetail?>

    suspend fun submitConsultationResponse(
        actingUser: AuthenticatedUser,
        input: SubmitConsultationResponseInput
    ): ParticipationActionResult

    suspend fun createConsultation(
        actingUser: AuthenticatedUser,
        input: CreateConsultationInput
    ): ParticipationActionResult

    suspend fun publishAnnouncement(
        actingUser: AuthenticatedUser,
        title: String,
        summary: String,
        body: String,
        category: String,
        departmentName: String
    ): ParticipationActionResult
}
