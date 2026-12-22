package br.com.condommus.app.core.adapters.inbound.rest.v1

import br.com.condommus.app.core.adapters.inbound.dtos.v1.auth.AuthReply
import br.com.condommus.app.core.adapters.inbound.dtos.v1.auth.AuthProfileReply
import br.com.condommus.app.core.adapters.outbound.postgres.repository.AccountRepository
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.entities.account.UserPermissions
import br.com.condommus.app.core.domain.entities.account.AccountStatus
import br.com.condommus.app.core.domain.ports.input.auth.AuthUseCase
import br.com.condommus.app.core.domain.ports.input.auth.AuthRequestCommand
import br.com.condommus.app.core.domain.ports.input.auth.RefreshTokenCommand
import br.com.condommus.app.core.domain.ports.input.tenant.TenantUseCase
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.bind.annotation.*
import java.net.URI

@RestController
@RequestMapping("/v1/auth")
class AuthController(
   private val authUseCase: AuthUseCase,
   private val accountRepository: AccountRepository,
   private val tenantUseCase: TenantUseCase
) {
    private val logger: Logger = LoggerFactory.getLogger(AuthController::class.java)

    @PostMapping("/token")
    fun generateToken(
        @RequestBody request: AuthRequestCommand,
        @RequestHeader("Origin", required = true) origin: String,
        @RequestHeader("correlationId", required = true) correlationId: String,
        @RequestHeader("flowId", required = true) flowId: String
    ): AuthReply {
        logger.info(
            "Received request to post auth/token - correlationId: {}, flowId: {}",
            correlationId,
            flowId
        )
        return authUseCase.login(
            AuthRequestCommand(
                email = request.email,
                password = request.password
            ),
            requestedTenantId = resolveTenantId(origin)
        )
    }

    @PostMapping("/refresh")
    fun refresh(
        @RequestBody request: RefreshTokenCommand,
        @RequestHeader("Origin", required = true) origin: String,
        @RequestHeader("correlationId", required = true) correlationId: String,
        @RequestHeader("flowId", required = true) flowId: String
    ): AuthReply {
        logger.info(
            "Received request to post auth/refresh - correlationId: {}, flowId: {}",
            correlationId,
            flowId
        )

        return authUseCase.refresh(
            RefreshTokenCommand(
                refreshToken = request.refreshToken
            ),
            requestedTenantId = resolveTenantId(origin)
        )
    }

    private fun resolveTenantId(origin: String): String? {
        val originUri = runCatching { URI.create(origin) }.getOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Origin inválida")
        val originHost = originUri.host
        if (originUri.scheme !in setOf("http", "https") || originHost.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Origin inválida")
        }

        return tenantUseCase.findByHost(originHost)?.id
    }

    @GetMapping("/profile")
    fun profile(
        @AuthenticationPrincipal authenticatedUser: UserModel?,
        @RequestHeader("correlationId", required = true) correlationId: String,
        @RequestHeader("flowId", required = true) flowId: String
    ): AuthProfileReply {
        val user = authenticatedUser
            ?: throw ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Token ausente ou inválido"
            )
        val accountStatus = user.accountId
            ?.let(accountRepository::findById)
            ?.status
            ?: AccountStatus.ACTIVE

        return AuthProfileReply(
            accountId = user.accountId,
            personId = user.personId,
            tenantId = user.tenantId,
            scope = user.role,
            email = user.email,
            name = user.name,
            role = user.role,
            permissions = UserPermissions.forRole(user.role),
            accountStatus = accountStatus,
            active = user.active
        )
    }
}