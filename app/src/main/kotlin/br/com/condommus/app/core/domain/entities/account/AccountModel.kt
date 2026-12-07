package br.com.condommus.app.core.domain.entities.account

data class AccountModel(
    val id: Long? = null,
    val tenantId: String? = null,
    val name: String,
    val status: AccountStatus
)
