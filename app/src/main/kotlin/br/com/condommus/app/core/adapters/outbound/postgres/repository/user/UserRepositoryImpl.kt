package br.com.condommus.app.core.adapters.outbound.postgres.repository.user

import br.com.condommus.app.core.adapters.outbound.postgres.entity.PersonEntity
import br.com.condommus.app.core.adapters.outbound.postgres.entity.UserEntity
import br.com.condommus.app.core.adapters.outbound.postgres.repository.AccountJpaRepository
import br.com.condommus.app.core.adapters.outbound.postgres.repository.PersonJpaRepository
import br.com.condommus.app.core.adapters.outbound.postgres.repository.TenantJpaRepository
import br.com.condommus.app.core.domain.entities.account.UserModel
import org.springframework.stereotype.Repository

@Repository
class UserRepositoryImpl(
    private val userRepository: UserJpaRepository,
    private val personRepository: PersonJpaRepository,
    private val tenantRepository: TenantJpaRepository,
    private val accountRepository: AccountJpaRepository
) : UserRepository {

    override fun findByEmail(email: String): UserModel? =
        userRepository.findUserByEmail(email)?.let(::toModel)

    override fun findByTenantIdAndPersonId(tenantId: String, personId: String): UserModel? =
        userRepository.findByPersonId(personId)
            ?.let(::toModel)
            ?.takeIf { it.tenantId == tenantId }

    override fun findAllByTenantId(tenantId: String): List<UserModel> {
        val personIds = personRepository.findAllByTenantId(tenantId).map { it.id }
        return userRepository.findAllByPersonIdIn(personIds)
            .map(::toModel)
            .filter { it.tenantId == tenantId }
    }

    override fun findAll(): List<UserModel> =
        userRepository.findAll().map(::toModel)

    override fun save(user: UserModel): UserModel {
        val personId = user.personId ?: java.util.UUID.randomUUID().toString()
        val tenantId = requireNotNull(user.tenantId) { "Usuário precisa estar associado a um tenant" }
        val name = requireNotNull(user.name) { "Pessoa precisa possuir nome" }
        personRepository.save(
            PersonEntity(
                id = personId,
                tenantId = tenantId,
                name = name
            )
        )
        return userRepository.save(
            UserEntity(
                id = java.util.UUID.randomUUID().toString(),
                personId = personId,
                email = user.email,
                passwordHash = user.password,
                role = user.role,
                active = user.active
            )
        ).let(::toModel)
    }

    private fun toModel(user: UserEntity): UserModel {
        val person = personRepository.findById(requireNotNull(user.personId)).orElseThrow {
            IllegalStateException("Usuário sem pessoa associada")
        }
        val tenant = tenantRepository.findById(person.tenantId).orElseThrow {
            IllegalStateException("Pessoa sem tenant associado")
        }
        val account = accountRepository.findById(requireNotNull(tenant.accountId)).orElseThrow {
            IllegalStateException("Tenant sem account associada")
        }
        return UserModel(
            email = user.email,
            password = user.passwordHash,
            tenantId = tenant.id,
            personId = person.id,
            accountId = account.id,
            name = person.name,
            role = user.role,
            accountStatus = account.status,
            active = user.active
        )
    }
}
