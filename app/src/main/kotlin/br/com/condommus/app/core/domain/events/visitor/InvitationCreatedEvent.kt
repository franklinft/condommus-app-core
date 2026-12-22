package br.com.condommus.app.core.domain.events.visitor

import br.com.condommus.app.core.domain.entities.visitor.VisitorAuthorizationMode
import java.time.LocalDateTime
import java.util.UUID

data class InvitationCreatedEvent(
    val eventType: String = EVENT_TYPE,
    val eventId: String = UUID.randomUUID().toString(),
    val tenantId: String,
    val invitationId: String,
    val personId: String,
    val visitorName: String,
    val visitorType: String,
    val authorizationMode: VisitorAuthorizationMode,
    val apartment: String,
    val block: String?,
    val createdAt: LocalDateTime,
    val expiresAt: LocalDateTime
) {
    companion object {
        const val EVENT_TYPE = "invitation-created"
    }
}
