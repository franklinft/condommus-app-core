package br.com.condommus.app.core.domain.ports.output.visitor

import br.com.condommus.app.core.domain.events.visitor.InvitationCreatedEvent

interface InvitationEventPublisher {
    fun publishInvitationCreated(event: InvitationCreatedEvent)
}
