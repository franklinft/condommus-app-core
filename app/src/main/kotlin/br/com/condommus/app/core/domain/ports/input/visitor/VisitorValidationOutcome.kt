package br.com.condommus.app.core.domain.ports.input.visitor

import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationModel

data class VisitorValidationOutcome(
    val valid: Boolean,
    val message: String,
    val invitation: VisitorInvitationModel?,
    val requiresResidentConfirmation: Boolean = false
)
