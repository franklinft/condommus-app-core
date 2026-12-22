package br.com.condommus.app.core.domain.ports.input.user

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class UserRequestCommand(
    @field:NotBlank
    val name: String,
    @field:Email
    @field:NotBlank
    val email: String,
    @field:NotBlank
    val password: String,
    @field:NotBlank
    val apartment: String = "",
    val block: String? = null,
    val address: String = "",
    val role: String = "RESIDENT"
)
