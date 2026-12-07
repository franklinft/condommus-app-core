package br.com.condommus.app.core.adapters.inbound.dtos.v1.auth

import br.com.condommus.app.core.domain.entities.account.AccountStatus

data class AuthProfileReply(
    val accountId: Long?,
    val personId: String?,
    val tenantId: String?,
    val scope: String,
    val email: String,
    val name: String?,
    val role: String,
    val permissions: Set<String>,
    val accountStatus: AccountStatus,
    val active: Boolean
)
