package br.com.condommus.app.core.domain.ports.input.visitor

import br.com.condommus.app.core.domain.entities.visitor.VisitorAuthorizationMode
import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationStatus
import br.com.condommus.app.core.domain.entities.visitor.VisitorVisitStatus
import java.time.LocalDateTime

data class GatehouseAlert(
    val id: String,
    val invitationId: String,
    val visitorName: String,
    val visitorType: String,
    val authorizationMode: VisitorAuthorizationMode,
    val apartment: String,
    val block: String?,
    val arrivedAt: LocalDateTime,
    val invitationStatus: VisitorInvitationStatus,
    val status: VisitorVisitStatus,
    val attendedAt: LocalDateTime?
)
