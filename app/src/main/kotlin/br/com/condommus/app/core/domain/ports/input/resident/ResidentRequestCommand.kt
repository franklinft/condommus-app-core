package br.com.condommus.app.core.domain.ports.input.resident

import jakarta.validation.constraints.NotBlank

data class ResidentRequestCommand(
    @field:NotBlank
    val name: String,
    @field:NotBlank
    val apartment: String,
    @field:NotBlank
    val address: String,
    val block: String? = null
)
