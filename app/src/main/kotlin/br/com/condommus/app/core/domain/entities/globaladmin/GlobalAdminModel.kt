package br.com.condommus.app.core.domain.entities.globaladmin

data class GlobalAdminModel(
    val email: String,
    val password: String,
    val id: String? = null,
    val name: String,
    val scope: String = "ADMIN",
    val active: Boolean = true
)
