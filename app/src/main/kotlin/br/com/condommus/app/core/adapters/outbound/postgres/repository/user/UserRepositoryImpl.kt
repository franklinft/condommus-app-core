package br.com.condommus.app.core.adapters.outbound.postgres.repository.user

import br.com.condommus.app.core.adapters.outbound.postgres.entity.PersonEntity
import br.com.condommus.app.core.adapters.outbound.postgres.entity.ResidentEntity
import br.com.condommus.app.core.adapters.outbound.postgres.entity.UserEntity
import br.com.condommus.app.core.adapters.outbound.postgres.repository.AccountJpaRepository
import br.com.condommus.app.core.adapters.outbound.postgres.repository.PersonJpaRepository
import br.com.condommus.app.core.adapters.outbound.postgres.repository.TenantJpaRepository
import br.com.condommus.app.core.adapters.outbound.postgres.repository.ResidentJpaRepository
import br.com.condommus.app.core.domain.entities.account.UserModel
import org.springframework.stereotype.Repository

@Repository
class UserRepositoryImpl(
    private val userRepository: UserJpaRepository,
    private val personRepository: PersonJpaRepository,
    private val tenantRepository: TenantJpaRepository,
    private val accountRepository: AccountJpaRepository,
    private val residentRepository: ResidentJpaRepository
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
        if (user.role.equals("RESIDENT", ignoreCase = true)) {
            require(!user.apartment.isNullOrBlank()) {
                "Morador precisa possuir apartamento"
            }
            residentRepository.save(
                ResidentEntity(
                    id = personId,
                    tenantId = tenantId,
                    name = name,
                    apartment = user.apartment,
                    address = user.address.orEmpty(),
                    block = user.block
                )
            )
        }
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

    override fun updateStatus(
        tenantId: String,
        personId: String,
        active: Boolean
    ): UserModel? {
        val existing = userRepository.findByPersonId(personId) ?: return null
        val person = personRepository.findById(personId).orElse(null)
            ?.takeIf { it.tenantId == tenantId }
            ?: return null
        userRepository.save(
            existing.copy(active = active)
        )
        return toModel(userRepository.findByPersonId(person.id)!!)
    }

    override fun updateProfile(
        tenantId: String,
        personId: String,
        name: String,
        email: String,
        role: String
    ): UserModel? {
        val person = personRepository.findById(personId).orElse(null)
            ?.takeIf { it.tenantId == tenantId }
            ?: return null
        val existing = userRepository.findByPersonId(personId) ?: return null
        personRepository.save(person.copy(name = name))
        userRepository.save(
            existing.copy(
                email = email,
                role = role
            )
        )
        return toModel(userRepository.findByPersonId(personId)!!)
    }

    override fun delete(tenantId: String, personId: String): Boolean {
        val person = personRepository.findById(personId).orElse(null)
            ?.takeIf { it.tenantId == tenantId }
            ?: return false
        val deletedUsers = userRepository.deleteByPersonId(person.id)
        residentRepository.deleteById(person.id)
        personRepository.deleteByIdAndTenantId(person.id, tenantId)
        return deletedUsers > 0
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
        val resident = residentRepository.findById(person.id)
            .orElse(null)
            ?.takeIf { it.tenantId == tenant.id }
        return UserModel(
            email = user.email,
            password = user.passwordHash,
            tenantId = tenant.id,
            personId = person.id,
            accountId = account.id,
            name = person.name,
            role = user.role,
            accountStatus = account.status,
            active = user.active,
            apartment = resident?.apartment,
            block = resident?.block,
            address = resident?.address
        )
    }
}
