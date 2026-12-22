package br.com.condommus.app.core.adapters.inbound.sqs

import br.com.condommus.app.core.domain.entities.visitor.VisitorAuthorizationMode
import java.time.LocalDateTime

data class InvitationCreatedEvent(
    val eventType: String = "invitation-created",
    val eventId: String? = null,
    val tenantId: String,
    val invitationId: String,
    val personId: String? = null,
    val visitorName: String? = null,
    val visitorType: String? = null,
    val authorizationMode: VisitorAuthorizationMode? = null,
    val apartment: String? = null,
    val block: String? = null,
    val createdAt: LocalDateTime? = null,
    val expiresAt: LocalDateTime? = null
)
