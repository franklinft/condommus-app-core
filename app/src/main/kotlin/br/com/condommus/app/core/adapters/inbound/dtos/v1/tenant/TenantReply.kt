package br.com.condommus.app.core.adapters.inbound.dtos.v1.tenant

import br.com.condommus.app.core.domain.entities.account.AccountStatus

data class TenantReply(
    val id: String,
    val name: String,
    val cnpj: String?,
    val host: String?,
    val status: AccountStatus
)