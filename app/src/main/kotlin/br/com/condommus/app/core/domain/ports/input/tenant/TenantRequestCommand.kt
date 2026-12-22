package br.com.condommus.app.core.domain.ports.input.tenant

import jakarta.validation.constraints.NotBlank

data class TenantRequestCommand(
    @field:NotBlank
    val name: String,
    @field:NotBlank
    val cnpj: String,
    @field:NotBlank
    val host: String,
    @field:jakarta.validation.Valid
    val syndic: SyndicRequestCommand? = null
)