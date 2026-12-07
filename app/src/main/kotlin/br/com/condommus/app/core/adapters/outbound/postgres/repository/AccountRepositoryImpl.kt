package br.com.condommus.app.core.adapters.outbound.postgres.repository

import br.com.condommus.app.core.adapters.outbound.postgres.entity.AccountEntity
import br.com.condommus.app.core.domain.entities.account.AccountModel
import org.springframework.stereotype.Repository

@Repository
class AccountRepositoryImpl(
    private val accountJpaRepository: AccountJpaRepository,
    private val tenantJpaRepository: TenantJpaRepository
) : AccountRepository {

    override fun findById(id: Long): AccountModel? =
        accountJpaRepository.findById(id).orElse(null)?.let { entity ->
            AccountModel(
                id = entity.id,
                name = entity.name,
                status = entity.status
            )
        }

    override fun save(accountModel: AccountModel): AccountModel {
        val tenantId = requireNotNull(accountModel.tenantId) {
            "Account precisa estar associada a um tenant"
        }
        val tenant = tenantJpaRepository.findById(tenantId).orElseThrow {
            IllegalArgumentException("Tenant não encontrado")
        }
        val accountId = requireNotNull(tenant.accountId) {
            "Tenant não possui account"
        }
        val entity = accountJpaRepository.save(
            AccountEntity(
                id = accountId,
                name = accountModel.name,
                status = accountModel.status
            )
        )

        return AccountModel(
            id = entity.id,
            tenantId = tenantId,
            name = entity.name,
            status = entity.status
        )
    }

    override fun getList(tenantId: String): List<AccountModel> {
        val accountId = tenantJpaRepository.findById(tenantId).orElse(null)?.accountId
            ?: return emptyList()
        val entity = accountJpaRepository.findById(accountId).orElse(null)
            ?: return emptyList()
        return listOf(AccountModel(entity.id, tenantId, entity.name, entity.status))
    }

    override fun findByIdAndTenantId(id: Long, tenantId: String): AccountModel? =
        tenantJpaRepository.findById(tenantId).orElse(null)
            ?.takeIf { it.accountId == id }
            ?.let { accountJpaRepository.findById(id).orElse(null) }
            ?.let { entity ->
            AccountModel(
                id = entity.id,
                tenantId = tenantId,
                name = entity.name,
                status = entity.status
            )
        }
}