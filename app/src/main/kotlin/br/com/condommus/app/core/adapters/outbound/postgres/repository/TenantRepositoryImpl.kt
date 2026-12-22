package br.com.condommus.app.core.adapters.outbound.postgres.repository

import br.com.condommus.app.core.adapters.outbound.postgres.entity.TenantEntity
import br.com.condommus.app.core.adapters.outbound.postgres.entity.AccountEntity
import br.com.condommus.app.core.domain.entities.tenant.TenantModel
import br.com.condommus.app.core.domain.ports.output.tenant.TenantRepository
import org.springframework.stereotype.Repository

@Repository
class TenantRepositoryImpl(
    private val repository: TenantJpaRepository,
    private val accountRepository: AccountJpaRepository
) : TenantRepository {
    override fun save(tenant: TenantModel): TenantModel =
        run {
            val account = accountRepository.save(
                AccountEntity(
                    id = tenant.accountId,
                    name = tenant.name,
                    status = tenant.accountStatus
                )
            )
            repository.save(
                TenantEntity(
                    id = tenant.id,
                    name = tenant.name,
                    cnpj = tenant.cnpj,
                    host = tenant.host,
                    accountId = requireNotNull(account.id),
                    createdAt = tenant.createdAt
                )
            ).toModel()
        }

    override fun findById(id: String): TenantModel? =
        repository.findById(id).orElse(null)?.toModel()

    override fun findByHost(host: String): TenantModel? =
        repository.findByHost(host)?.toModel()

    override fun findAll(): List<TenantModel> =
        repository.findAll().map { it.toModel() }

    private fun TenantEntity.toModel(): TenantModel {
        val account = accountRepository.findById(requireNotNull(accountId))
            .orElseThrow { IllegalStateException("Account do tenant não encontrada") }
        return TenantModel(
            id = id,
            name = name,
            cnpj = cnpj,
            host = host,
            accountId = account.id,
            accountStatus = account.status,
            createdAt = createdAt
        )
    }
}
