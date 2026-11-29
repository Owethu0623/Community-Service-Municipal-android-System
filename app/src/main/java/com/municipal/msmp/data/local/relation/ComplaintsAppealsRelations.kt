package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.AppealDecisionEntity
import com.municipal.msmp.data.local.entity.AppealEntity
import com.municipal.msmp.data.local.entity.AppealEvidenceEntity
import com.municipal.msmp.data.local.entity.ComplaintAssignmentEntity
import com.municipal.msmp.data.local.entity.ComplaintAttachmentEntity
import com.municipal.msmp.data.local.entity.ComplaintCategoryEntity
import com.municipal.msmp.data.local.entity.ComplaintEntity
import com.municipal.msmp.data.local.entity.ComplaintInvestigationEntity
import com.municipal.msmp.data.local.entity.ComplaintResolutionEntity
import com.municipal.msmp.data.local.entity.ComplaintStatusHistoryEntity
import com.municipal.msmp.data.local.entity.ConsultationResponseEntity
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.PublicConsultationEntity
import com.municipal.msmp.data.local.entity.UserEntity

data class ComplaintWithDetails(
    @Embedded val complaint: ComplaintEntity,
    @Relation(
        parentColumn = "category_id",
        entityColumn = "categoryId"
    )
    val category: ComplaintCategoryEntity,
    @Relation(
        parentColumn = "citizen_user_id",
        entityColumn = "userId"
    )
    val citizenUser: UserEntity?,
    @Relation(
        parentColumn = "assigned_department_id",
        entityColumn = "departmentId"
    )
    val assignedDepartment: DepartmentEntity?,
    @Relation(
        parentColumn = "assigned_officer_user_id",
        entityColumn = "userId"
    )
    val assignedOfficer: UserEntity?,
    @Relation(
        parentColumn = "complaintId",
        entityColumn = "complaint_id"
    )
    val attachments: List<ComplaintAttachmentEntity>,
    @Relation(
        parentColumn = "complaintId",
        entityColumn = "complaint_id"
    )
    val assignments: List<ComplaintAssignmentEntity>,
    @Relation(
        parentColumn = "complaintId",
        entityColumn = "complaint_id"
    )
    val statusHistory: List<ComplaintStatusHistoryEntity>,
    @Relation(
        parentColumn = "complaintId",
        entityColumn = "complaint_id"
    )
    val investigations: List<ComplaintInvestigationEntity>,
    @Relation(
        parentColumn = "complaintId",
        entityColumn = "complaint_id"
    )
    val resolution: ComplaintResolutionEntity?
)

data class AppealWithDetails(
    @Embedded val appeal: AppealEntity,
    @Relation(
        parentColumn = "appellant_user_id",
        entityColumn = "userId"
    )
    val appellantUser: UserEntity?,
    @Relation(
        parentColumn = "assigned_reviewer_user_id",
        entityColumn = "userId"
    )
    val assignedReviewer: UserEntity?,
    @Relation(
        parentColumn = "appealId",
        entityColumn = "appeal_id"
    )
    val evidence: List<AppealEvidenceEntity>,
    @Relation(
        parentColumn = "appealId",
        entityColumn = "appeal_id"
    )
    val decisions: List<AppealDecisionEntity>
)

data class ConsultationWithResponses(
    @Embedded val consultation: PublicConsultationEntity,
    @Relation(
        parentColumn = "consultationId",
        entityColumn = "consultation_id"
    )
    val responses: List<ConsultationResponseEntity>
)
