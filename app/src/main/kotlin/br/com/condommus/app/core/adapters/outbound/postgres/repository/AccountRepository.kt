package br.com.condommus.app.core.adapters.outbound.postgres.repository

import br.com.condommus.app.core.domain.entities.account.AccountModel

interface AccountRepository {
    fun save(accountModel: AccountModel): AccountModel
    fun findById(id: Long): AccountModel?
    fun getList(tenantId: String): List<AccountModel>
    fun findByIdAndTenantId(id: Long, tenantId: String): AccountModel?
}
