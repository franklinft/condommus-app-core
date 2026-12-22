package br.com.condommus.app.core.usecases

import br.com.condommus.app.core.adapters.outbound.postgres.repository.AccountRepository
import br.com.condommus.app.core.adapters.outbound.postgres.repository.user.UserRepository
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.ports.input.user.UserRequestCommand
import br.com.condommus.app.core.domain.ports.input.user.UserUpdateCommand
import br.com.condommus.app.core.domain.ports.input.user.UserUseCase
import br.com.condommus.app.core.domain.ports.output.tenant.TenantRepository
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class CreateUserUseCaseImpl(
    private val userRepository: UserRepository,
    private val accountRepository: AccountRepository,
    private val tenantRepository: TenantRepository,
    private val passwordEncoder: PasswordEncoder
) : UserUseCase {
    override fun create(command: UserRequestCommand, tenantId: String): UserModel {
        return createWithRole(command, tenantId, "RESIDENT")
    }

    override fun createWithRole(
        command: UserRequestCommand,
        tenantId: String,
        role: String
    ): UserModel {
        val normalizedRole = role.trim().uppercase()
        if (normalizedRole == "RESIDENT" && command.apartment.isBlank()) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Apartamento é obrigatório para moradores"
            )
        }
        val tenant = tenantRepository.findById(tenantId)
        require(tenant != null) {
            "Tenant não encontrado"
        }

        val account = accountRepository.getList(tenantId).singleOrNull()
            ?: throw ResponseStatusException(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Tenant não possui uma account válida"
            )
        val accountId = requireNotNull(account.id) {
            "Usuário precisa estar associado a uma account"
        }
        require(account.tenantId == tenantId) {
            "Account do usuário não pertence ao tenant informado"
        }

        return userRepository.save(
            UserModel(
                email = command.email,
                password = passwordEncoder.encode(command.password),
                tenantId = tenantId,
                accountId = accountId,
                name = command.name,
                role = normalizedRole,
                accountStatus = account.status,
                apartment = command.apartment,
                block = command.block,
                address = command.address
            )
        )
    }

    override fun findAllByTenantId(tenantId: String): List<UserModel> =
        userRepository.findAllByTenantId(tenantId)

    override fun findByTenantIdAndPersonId(
        tenantId: String,
        personId: String
    ): UserModel? =
        userRepository.findByTenantIdAndPersonId(tenantId, personId)

    override fun findByTenantIdAndPersonId(
        tenantId: String,
        personId: String,
        authenticatedUser: UserModel
    ): UserModel? {
        if (
            authenticatedUser.tenantId != null &&
            authenticatedUser.tenantId != tenantId
        ) {
            throw ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuário não pode acessar outro tenant"
            )
        }

        val targetUser = findByTenantIdAndPersonId(tenantId, personId)
        if (
            targetUser == null ||
            (
                authenticatedUser.accountId != targetUser.accountId &&
                    !authenticatedUser.role.equals("ADMIN", ignoreCase = true)
                )
        ) {
            throw ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuário não pertence à account informada"
            )
        }
        if (
            authenticatedUser.personId != personId &&
            !authenticatedUser.role.equals("ADMIN", ignoreCase = true) &&
            !(
                authenticatedUser.role.equals("SINDICO", ignoreCase = true) &&
                    targetUser.role.uppercase() in setOf("PORTEIRO", "ZELADOR")
                )
        ) {
            throw ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuário não possui permissão para consultar este perfil"
            )
        }

        return targetUser
    }

    override fun updateStatus(
        tenantId: String,
        personId: String,
        active: Boolean,
        authenticatedUser: UserModel
    ): UserModel {
        requireManagementAccess(tenantId, authenticatedUser)
        val target = userRepository.findByTenantIdAndPersonId(tenantId, personId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado")
        requireTargetAccess(authenticatedUser, target)
        return userRepository.updateStatus(tenantId, personId, active)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado")
    }

    override fun delete(
        tenantId: String,
        personId: String,
        authenticatedUser: UserModel
    ) {
        requireManagementAccess(tenantId, authenticatedUser)
        val target = userRepository.findByTenantIdAndPersonId(tenantId, personId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado")
        requireTargetAccess(authenticatedUser, target)
        if (!userRepository.delete(tenantId, personId)) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado")
        }
    }

    override fun update(
        tenantId: String,
        personId: String,
        command: UserUpdateCommand,
        authenticatedUser: UserModel
    ): UserModel {
        requireManagementAccess(tenantId, authenticatedUser)
        val target = userRepository.findByTenantIdAndPersonId(tenantId, personId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado")
        requireTargetAccess(authenticatedUser, target)
        val role = command.role.trim().uppercase()
        if (role !in setOf("PORTEIRO", "ZELADOR")) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Perfil deve ser PORTEIRO ou ZELADOR"
            )
        }
        return userRepository.updateProfile(
            tenantId = tenantId,
            personId = personId,
            name = command.name.trim(),
            email = command.email.trim(),
            role = role
        ) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado")
    }

    private fun requireManagementAccess(tenantId: String, user: UserModel) {
        if (
            user.tenantId != null && user.tenantId != tenantId ||
            !user.role.equals("ADMIN", ignoreCase = true) &&
            !user.role.equals("SINDICO", ignoreCase = true)
        ) {
            throw ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuário não possui permissão para gerenciar usuários"
            )
        }
    }

    private fun requireTargetAccess(actor: UserModel, target: UserModel) {
        if (
            actor.role.equals("SINDICO", ignoreCase = true) &&
            target.role.uppercase() !in setOf("PORTEIRO", "ZELADOR")
        ) {
            throw ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Síndico só pode gerenciar porteiros e zeladores"
            )
        }
    }
}
