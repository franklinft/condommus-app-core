package br.com.condommus.app.core.adapters.inbound.dtos.v1.resident

import jakarta.validation.constraints.NotBlank

data class ResidentRequest(
    @field:NotBlank
    val name: String,
    @field:NotBlank
    val apartment: String,
    @field:NotBlank
    val address: String,
    val block: String? = null
)
