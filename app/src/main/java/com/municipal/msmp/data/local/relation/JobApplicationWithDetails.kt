package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.ApplicantEmploymentHistoryEntity
import com.municipal.msmp.data.local.entity.ApplicantQualificationEntity
import com.municipal.msmp.data.local.entity.ApplicantSkillEntity
import com.municipal.msmp.data.local.entity.InterviewEntity
import com.municipal.msmp.data.local.entity.InterviewEvaluationEntity
import com.municipal.msmp.data.local.entity.JobApplicationEntity
import com.municipal.msmp.data.local.entity.JobVacancyEntity
import com.municipal.msmp.data.local.entity.RecruitmentDocumentEntity
import com.municipal.msmp.data.local.entity.RecruitmentStatusHistoryEntity
import com.municipal.msmp.data.local.entity.ShortlistingEntity

data class JobApplicationWithDetails(
    @Embedded
    val application: JobApplicationEntity,

    @Relation(
        parentColumn = "vacancy_id",
        entityColumn = "vacancyId"
    )
    val vacancy: JobVacancyEntity?,

    @Relation(
        parentColumn = "applicationId",
        entityColumn = "application_id"
    )
    val qualifications: List<ApplicantQualificationEntity>,

    @Relation(
        parentColumn = "applicationId",
        entityColumn = "application_id"
    )
    val employmentHistory: List<ApplicantEmploymentHistoryEntity>,

    @Relation(
        parentColumn = "applicationId",
        entityColumn = "application_id"
    )
    val skills: List<ApplicantSkillEntity>,

    @Relation(
        parentColumn = "applicationId",
        entityColumn = "application_id"
    )
    val documents: List<RecruitmentDocumentEntity>,

    @Relation(
        parentColumn = "applicationId",
        entityColumn = "application_id"
    )
    val shortlistings: List<ShortlistingEntity>,

    @Relation(
        parentColumn = "applicationId",
        entityColumn = "application_id"
    )
    val interviews: List<InterviewEntity>,

    @Relation(
        parentColumn = "applicationId",
        entityColumn = "application_id"
    )
    val evaluations: List<InterviewEvaluationEntity>,

    @Relation(
        parentColumn = "applicationId",
        entityColumn = "application_id"
    )
    val statusHistory: List<RecruitmentStatusHistoryEntity>
)
