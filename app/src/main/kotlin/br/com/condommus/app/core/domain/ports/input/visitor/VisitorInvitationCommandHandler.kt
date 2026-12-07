package br.com.condommus.app.core.domain.ports.input.visitor

import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationModel
import java.time.LocalDateTime

interface VisitorInvitationCommandHandler {
    fun create(
        tenantId: String,
        personId: String,
        command: CreateVisitorInvitationCommand,
        publicOrigin: String
    ): CreatedVisitorInvitation

    fun revoke(
        tenantId: String,
        personId: String,
        invitationId: String
    ): VisitorInvitationModel

    fun authorize(
        tenantId: String,
        personId: String,
        invitationId: String,
        authorized: Boolean
    ): VisitorInvitationModel

    fun validate(
        token: String,
        validationId: String,
        validatedAt: LocalDateTime
    ): VisitorValidationOutcome
}
