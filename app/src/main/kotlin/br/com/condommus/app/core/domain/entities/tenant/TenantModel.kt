package br.com.condommus.app.core.domain.entities.tenant

import java.time.LocalDateTime
import br.com.condommus.app.core.domain.entities.account.AccountStatus

data class TenantModel(
    val id: String,
    val name: String,
    val cnpj: String?,
    val host: String?,
    val accountId: Long? = null,
    val accountStatus: AccountStatus = AccountStatus.ACTIVE,
    val createdAt: LocalDateTime
)