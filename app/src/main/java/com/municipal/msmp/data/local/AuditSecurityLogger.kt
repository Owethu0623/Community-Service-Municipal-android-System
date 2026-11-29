package com.municipal.msmp.data.local

import com.municipal.msmp.data.local.entity.AuditLogEntity
import com.municipal.msmp.data.local.entity.SecurityEventEntity
import com.municipal.msmp.domain.model.AuditActionType
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.SecurityEventType
import com.municipal.msmp.domain.model.SecurityResolutionStatus
import com.municipal.msmp.domain.model.SecuritySeverity

/**
 * Shared append-only audit and security event writer backed by [MsmpDatabase.systemAdminDao].
 * Enables cross-module immutable audit recording inside existing transactions without altering
 * existing repository constructor signatures.
 */
object AuditSecurityLogger {

    suspend fun recordAudit(
        database: MsmpDatabase,
        actor: AuthenticatedUser?,
        actionType: AuditActionType,
        moduleCode: String,
        recordReference: String,
        summary: String,
        details: String,
        targetUserId: Long? = null,
        isDemonstrationData: Boolean = false,
        timestampEpochMillis: Long = System.currentTimeMillis()
    ) {
        database.systemAdminDao().insertAuditLog(
            AuditLogEntity(
                actorUserId = actor?.userId,
                actorName = actor?.fullName ?: "System / Anonymous",
                actorEmail = actor?.email ?: "system@msmp.local",
                actorRoleCode = actor?.primaryRoleCode ?: "UNAUTHENTICATED",
                actionType = actionType.code,
                moduleCode = moduleCode,
                recordReference = recordReference,
                targetUserId = targetUserId,
                summary = summary,
                details = details,
                isImmutableRecord = true,
                isDemonstrationData = isDemonstrationData,
                createdAtEpochMillis = timestampEpochMillis
            )
        )
    }

    suspend fun recordAuditByActorId(
        database: MsmpDatabase,
        actorUserId: Long?,
        actionType: AuditActionType,
        moduleCode: String,
        recordReference: String,
        summary: String,
        details: String,
        targetUserId: Long? = null,
        isDemonstrationData: Boolean = false,
        timestampEpochMillis: Long = System.currentTimeMillis()
    ) {
        val actorRel = actorUserId?.let { database.userDao().getUserWithRolesById(it) }
        val primaryRole = actorRel?.roles?.firstOrNull()?.roleCode ?: "SYSTEM"
        database.systemAdminDao().insertAuditLog(
            AuditLogEntity(
                actorUserId = actorRel?.user?.userId,
                actorName = actorRel?.user?.fullName ?: (actorUserId?.let { "User #$it" } ?: "System / Anonymous"),
                actorEmail = actorRel?.user?.email ?: "system@msmp.local",
                actorRoleCode = primaryRole,
                actionType = actionType.code,
                moduleCode = moduleCode,
                recordReference = recordReference,
                targetUserId = targetUserId,
                summary = summary,
                details = details,
                isImmutableRecord = true,
                isDemonstrationData = isDemonstrationData,
                createdAtEpochMillis = timestampEpochMillis
            )
        )
    }

    suspend fun recordSecurityEvent(
        database: MsmpDatabase,
        eventType: SecurityEventType,
        severity: SecuritySeverity,
        actorUserId: Long?,
        actorIdentifier: String,
        actorRoleCode: String,
        moduleCode: String,
        recordReference: String,
        description: String,
        isDemonstrationData: Boolean = false,
        timestampEpochMillis: Long = System.currentTimeMillis()
    ) {
        database.systemAdminDao().insertSecurityEvent(
            SecurityEventEntity(
                eventType = eventType.code,
                severity = severity.code,
                actorUserId = actorUserId,
                actorIdentifier = actorIdentifier,
                actorRoleCode = actorRoleCode,
                moduleCode = moduleCode,
                recordReference = recordReference,
                description = description,
                resolutionStatus = SecurityResolutionStatus.OPEN.code,
                reviewedByUserId = null,
                reviewNotes = null,
                reviewedAtEpochMillis = null,
                isDemonstrationData = isDemonstrationData,
                createdAtEpochMillis = timestampEpochMillis
            )
        )
    }
}
