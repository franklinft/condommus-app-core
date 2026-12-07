package br.com.condommus.app.core.usecases

import br.com.condommus.app.core.adapters.outbound.postgres.repository.AccountRepository
import br.com.condommus.app.core.adapters.outbound.postgres.repository.user.UserRepository
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.ports.input.user.UserRequestCommand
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
    override fun create(command: UserRequestCommand): UserModel {
        val tenant = tenantRepository.findById(command.tenantId)
        require(tenant != null) {
            "Tenant não encontrado"
        }

        val account = accountRepository.getList(command.tenantId).singleOrNull()
            ?: throw ResponseStatusException(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Tenant não possui uma account válida"
            )
        val accountId = requireNotNull(account.id) {
            "Usuário precisa estar associado a uma account"
        }
        require(account.tenantId == command.tenantId) {
            "Account do usuário não pertence ao tenant informado"
        }

        return userRepository.save(
            UserModel(
                email = command.email,
                password = passwordEncoder.encode(command.password),
                tenantId = command.tenantId,
                accountId = accountId,
                name = command.name,
                role = "RESIDENT",
                accountStatus = account.status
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
            !authenticatedUser.role.equals("ADMIN", ignoreCase = true)
        ) {
            throw ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuário não possui permissão para consultar este perfil"
            )
        }

        return targetUser
    }
}
