package br.com.condommus.app.core.domain.entities.resident


data class ResidentModel(
    val id: String? = null,
    val tenantId: String,
    val name: String,
    val apartment: String,
    val address: String,
    val block: String? = null
)
