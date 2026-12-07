package br.com.condommus.app.core.domain.entities.visitor

import java.time.LocalDateTime

data class VisitorVisitModel(
    val id: String? = null,
    val tenantId: String,
    val invitationId: String,
    val validationId: String,
    val visitorName: String,
    val visitorType: String,
    val authorizationMode: VisitorAuthorizationMode,
    val apartment: String,
    val block: String?,
    val arrivedAt: LocalDateTime,
    val invitationStatus: VisitorInvitationStatus,
    val status: VisitorVisitStatus = VisitorVisitStatus.WAITING,
    val attendedAt: LocalDateTime? = null,
    val attendedByPersonId: String? = null
)
