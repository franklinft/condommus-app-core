package br.com.condommus.app.core.domain.ports.input.user

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class UserUpdateCommand(
    @field:NotBlank
    val name: String,
    @field:Email
    @field:NotBlank
    val email: String,
    @field:NotBlank
    val role: String
)
