package br.com.condommus.app.core.domain.ports.input.visitor

import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationModel

data class CreatedVisitorInvitation(
    val invitation: VisitorInvitationModel,
    val qrCodeToken: String
)
