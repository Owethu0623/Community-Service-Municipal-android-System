package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.CandidateEmploymentHistoryEntity
import com.municipal.msmp.data.local.entity.CandidateLicenceEntity
import com.municipal.msmp.data.local.entity.CandidateProfileEntity
import com.municipal.msmp.data.local.entity.CandidateQualificationEntity
import com.municipal.msmp.data.local.entity.CandidateSkillEntity
import com.municipal.msmp.data.local.entity.UserEntity

data class CandidateProfileWithDetails(
    @Embedded
    val profile: CandidateProfileEntity,

    @Relation(
        parentColumn = "user_id",
        entityColumn = "userId"
    )
    val user: UserEntity?,

    @Relation(
        parentColumn = "candidateProfileId",
        entityColumn = "candidate_profile_id"
    )
    val qualifications: List<CandidateQualificationEntity>,

    @Relation(
        parentColumn = "candidateProfileId",
        entityColumn = "candidate_profile_id"
    )
    val employmentHistory: List<CandidateEmploymentHistoryEntity>,

    @Relation(
        parentColumn = "candidateProfileId",
        entityColumn = "candidate_profile_id"
    )
    val skills: List<CandidateSkillEntity>,

    @Relation(
        parentColumn = "candidateProfileId",
        entityColumn = "candidate_profile_id"
    )
    val licences: List<CandidateLicenceEntity>
)
