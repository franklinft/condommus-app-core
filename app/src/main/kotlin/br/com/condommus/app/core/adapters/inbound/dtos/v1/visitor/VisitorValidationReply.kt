package br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor

data class VisitorValidationReply(
    val valid: Boolean,
    val message: String,
    val invitation: VisitorInvitationReply?,
    val synchronized: Boolean,
    val residentWhatsappUrl: String? = null,
    val requiresResidentConfirmation: Boolean = false
)
