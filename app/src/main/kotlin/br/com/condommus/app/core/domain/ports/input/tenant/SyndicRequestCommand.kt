package br.com.condommus.app.core.domain.ports.input.tenant

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class SyndicRequestCommand(
    @field:NotBlank
    val name: String,
    @field:Email
    @field:NotBlank
    val email: String,
    @field:NotBlank
    val password: String
)
