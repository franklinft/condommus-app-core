package br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor

data class SyncValidationsRequest(
    val validations: List<ValidateInvitationRequest> = emptyList()
)
