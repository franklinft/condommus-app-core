package br.com.condommus.app.core.adapters.outbound

import br.com.condommus.app.core.adapters.inbound.dtos.v1.tenant.TenantReply
import br.com.condommus.app.core.configs.Constants.KEY_ALL
import br.com.condommus.app.core.domain.entities.tenant.TenantModel
import br.com.condommus.app.core.domain.entities.account.AccountStatus
import br.com.condommus.app.core.domain.ports.input.tenant.TenantRequestCommand
import br.com.condommus.app.core.domain.ports.input.tenant.TenantStatusCommand
import br.com.condommus.app.core.domain.ports.input.tenant.TenantUseCase
import br.com.condommus.app.core.domain.ports.input.user.UserRequestCommand
import br.com.condommus.app.core.domain.ports.input.user.UserUseCase
import org.springframework.transaction.annotation.Transactional
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.entities.account.UserPermissions
import br.com.condommus.app.core.domain.ports.output.tenant.TenantRepository
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime
import java.util.Locale

@Service
class TenantUseCaseImpl(
    private val tenantRepository: TenantRepository,
    private val userUseCase: UserUseCase? = null
) : TenantUseCase {

    private fun createTenant(command: TenantRequestCommand): TenantReply {
        val tenantId = java.util.UUID.randomUUID().toString()
        val cnpj = normalizeCnpj(command.cnpj)
        val host = normalizeHost(command.host)

        if (tenantRepository.findAll().any { it.cnpj == cnpj }) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "CNPJ já cadastrado")
        }

        if (tenantRepository.findAll().any { it.host == host }) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Host já cadastrado")
        }

        val tenant =
            TenantModel(
                id = tenantId,
                name = command.name,
                cnpj = cnpj,
                host = host,
                createdAt = LocalDateTime.now(),
                accountStatus = AccountStatus.ACTIVE
            )

        try {
            tenantRepository.save(tenant)
        } catch (_: DataIntegrityViolationException) {
            throw ResponseStatusException(
                HttpStatus.CONFLICT,
                "CNPJ ou host já cadastrado"
            )
        }

        return TenantReply(
            id = tenant.id,
            name = tenant.name,
            cnpj = tenant.cnpj,
            host = tenant.host,
            status = tenant.accountStatus
        )
    }

    @Transactional
    override fun create(
        command: TenantRequestCommand,
        authenticatedUser: UserModel
    ): TenantReply {
        requireGlobalTenantPermission(authenticatedUser)
        val tenant = createTenant(command)
        val syndic = command.syndic

        if (syndic != null) {
            val userService = userUseCase
                ?: error("Serviço de usuários não configurado")
            userService.createWithRole(
                UserRequestCommand(
                    name = syndic.name,
                    email = syndic.email,
                    password = syndic.password
                ),
                tenant.id,
                "SINDICO"
            )
        }

        return tenant
    }

    override fun findAll(authenticatedUser: UserModel): List<TenantReply> {
        requireGlobalTenantPermission(authenticatedUser)
        return tenantRepository.findAll().map(::toReply)
    }

    override fun findByHost(host: String): TenantModel? =
        tenantRepository.findByHost(normalizeHost(host))

    override fun updateStatus(
        tenantId: String,
        command: TenantStatusCommand,
        authenticatedUser: UserModel
    ): TenantReply {
        requireGlobalTenantPermission(authenticatedUser)

        val tenant = tenantRepository.findById(tenantId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant não encontrada")

        return toReply(
            tenantRepository.save(
                tenant.copy(
                    accountStatus = requireNotNull(command.status)
                )
            )
        )
    }

    private fun requireGlobalTenantPermission(user: UserModel) {
        if (
            user.tenantId != null ||
            !UserPermissions.forRole(user.role).contains(KEY_ALL)
        ) {
            throw ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuário não possui permissão global para gerenciar tenants"
            )
        }
    }

    private fun normalizeCnpj(value: String): String {
        val digits = value.filter(Char::isDigit)

        if (
            digits.length != 14 ||
            digits.all { it == digits.first() } ||
            !isValidCnpj(digits)
        ) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "CNPJ inválido")
        }

        return digits
    }

    private fun toReply(tenant: TenantModel) = TenantReply(
        id = tenant.id,
        name = tenant.name,
        cnpj = tenant.cnpj,
        host = tenant.host,
        status = tenant.accountStatus
    )

    private fun isValidCnpj(value: String): Boolean {
        fun checkDigit(length: Int): Int {
            var factor = length - 7
            var sum = 0

            for (index in 0 until length) {
                sum += value[index].digitToInt() * factor
                factor = if (factor == 2) 9 else factor - 1
            }

            val remainder = sum % 11
            return if (remainder < 2) 0 else 11 - remainder
        }

        return checkDigit(12) == value[12].digitToInt() &&
            checkDigit(13) == value[13].digitToInt()
    }

    private fun normalizeHost(value: String): String {
        val host = value.trim().lowercase(Locale.ROOT)
        val validHost = Regex(
            "^(?=.{1,253}$)[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?" +
                "(?:\\.[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?)+$"
        ).matches(host)

        if (!validHost) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Host inválido")
        }

        return host
    }
}