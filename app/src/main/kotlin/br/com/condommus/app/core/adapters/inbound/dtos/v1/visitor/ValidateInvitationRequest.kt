package br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor

data class ValidateInvitationRequest(
    val token: String,
    val validationId: String? = null,
    val validatedAt: String? = null
)
