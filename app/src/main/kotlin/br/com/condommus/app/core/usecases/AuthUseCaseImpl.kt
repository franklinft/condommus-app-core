package br.com.condommus.app.core.usecases

import br.com.condommus.app.core.adapters.inbound.dtos.v1.auth.AuthReply
import br.com.condommus.app.core.adapters.outbound.auth.RefreshTokenHash
import br.com.condommus.app.core.adapters.outbound.postgres.entity.RefreshTokenEntity
import br.com.condommus.app.core.adapters.outbound.postgres.repository.RefreshTokenJpaRepository
import br.com.condommus.app.core.adapters.outbound.postgres.repository.AccountRepository
import br.com.condommus.app.core.domain.ports.output.tenant.TenantRepository
import br.com.condommus.app.core.adapters.outbound.postgres.repository.user.UserRepository
import br.com.condommus.app.core.domain.entities.auth.AuthIdentityType
import br.com.condommus.app.core.domain.entities.globaladmin.GlobalAdminModel
import br.com.condommus.app.core.domain.ports.input.auth.AuthRequestCommand
import br.com.condommus.app.core.domain.ports.input.auth.AuthUseCase
import br.com.condommus.app.core.domain.ports.input.auth.RefreshTokenCommand
import br.com.condommus.app.core.domain.ports.output.auth.JwtTokenUseCase
import br.com.condommus.app.core.domain.ports.output.globaladmin.GlobalAdminRepository
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.entities.account.AccountStatus
import br.com.condommus.app.core.adapters.inbound.rest.exception.InactiveTenantException
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.time.LocalDateTime

@Service
class AuthUseCaseImpl(
    private val userRepository: UserRepository,
    private val globalAdminRepository: GlobalAdminRepository,
    private val jwtTokenUseCase: JwtTokenUseCase,
    private val passwordEncoder: PasswordEncoder,
    private val refreshTokenRepository: RefreshTokenJpaRepository,
    private val accountRepository: AccountRepository,
    private val tenantRepository: TenantRepository
) : AuthUseCase {
    private val logger: Logger = LoggerFactory.getLogger(AuthUseCaseImpl::class.java)

    override fun login(
        loginRequestCommand: AuthRequestCommand,
        requestedTenantId: String?
    ): AuthReply {
        val email = loginRequestCommand.email.trim().lowercase()
        val globalAdmin = globalAdminRepository.findByEmail(email)
        logger.info(
            "Auth lookup email={}, requestedTenantIdPresent={}, globalAdminFound={}",
            email,
            requestedTenantId != null,
            globalAdmin != null
        )
        if (globalAdmin != null) {
            val passwordMatches = passwordEncoder.matches(
                loginRequestCommand.password,
                globalAdmin.password
            )
            logger.info(
                "Global admin authentication email={}, active={}, passwordMatches={}",
                email,
                globalAdmin.active,
                passwordMatches
            )
            if (!globalAdmin.active || !passwordMatches) {
                throw invalidCredentials()
            }
            logger.info("Global admin authentication succeeded email={}", email)
            return issueTokens(globalAdmin)
        }

        val user = userRepository.findByEmail(email)
        if (user == null) {
            logger.info("Tenant user authentication failed: user not found email={}", email)
            throw invalidCredentials()
        }
        val passwordMatches = passwordEncoder.matches(loginRequestCommand.password, user.password)
        logger.info(
            "Tenant user authentication email={}, active={}, passwordMatches={}, requestedTenantIdMatches={}",
            email,
            user.active,
            passwordMatches,
            requestedTenantId == user.tenantId
        )
        if (!user.active || !passwordMatches) {
            throw invalidCredentials()
        }
        if (requestedTenantId != user.tenantId) {
            throw invalidCredentials()
        }

        if (
            user.tenantId
                ?.let(tenantRepository::findById)
                ?.accountStatus != AccountStatus.ACTIVE
        ) {
            throw InactiveTenantException()
        }

        resolveActiveOperationalAccount(user) ?: throw invalidCredentials()
        return issueTokens(user)
    }

    @Transactional
    override fun refresh(
        requestRefreshCommand: RefreshTokenCommand,
        requestedTenantId: String?
    ): AuthReply {
        val refreshToken = requestRefreshCommand.refreshToken
        if (!jwtTokenUseCase.validate(refreshToken) || !jwtTokenUseCase.isRefreshToken(refreshToken)) {
            throw invalidRefreshToken()
        }

        val email = jwtTokenUseCase.extractSubject(refreshToken)
        val identityType = runCatching { jwtTokenUseCase.extractIdentityType(refreshToken) }
            .getOrNull()
        val storedRefreshToken = refreshTokenRepository.findByTokenHashForUpdate(
            RefreshTokenHash.hash(refreshToken)
        )

        if (
            storedRefreshToken == null ||
            storedRefreshToken.email != email ||
            storedRefreshToken.identityType != identityType ||
            storedRefreshToken.revokedAt != null ||
            !storedRefreshToken.expiresAt.isAfter(LocalDateTime.now())
        ) {
            throw invalidRefreshToken()
        }

        storedRefreshToken.revokedAt = LocalDateTime.now()
        refreshTokenRepository.save(storedRefreshToken)

        return when (identityType) {
            AuthIdentityType.GLOBAL_ADMIN.name -> {
                val admin = globalAdminRepository.findByEmail(email)
                if (admin == null || !admin.active) throw invalidRefreshToken()
                issueTokens(admin)
            }
            AuthIdentityType.TENANT_USER.name -> {
                val user = userRepository.findByEmail(email)
                if (
                    user == null ||
                    !user.active ||
                    user.tenantId != requestedTenantId ||
                    resolveActiveOperationalAccount(user) == null
                ) {
                    throw invalidRefreshToken()
                }
                issueTokens(user)
            }
            else -> throw invalidRefreshToken()
        }
    }

    private fun issueTokens(user: UserModel): AuthReply {
        val account = resolveActiveOperationalAccount(user)
            ?: throw invalidCredentials()
        val accessToken = jwtTokenUseCase.generate(user)
        val refreshToken = jwtTokenUseCase.generateRefreshToken(user)
        persistRefreshToken(refreshToken, user.email, AuthIdentityType.TENANT_USER)
        return AuthReply(
            accessToken = accessToken,
            expiresIn = ACCESS_TOKEN_TTL_SECONDS,
            refreshToken = refreshToken
        )
    }

    private fun resolveActiveOperationalAccount(user: UserModel) =
        user.tenantId
            ?.let(tenantRepository::findById)
            ?.accountId
            ?.let(accountRepository::findById)
            ?.takeIf { it.status == AccountStatus.ACTIVE }

    private fun issueTokens(admin: GlobalAdminModel): AuthReply {
        val accessToken = jwtTokenUseCase.generate(admin)
        val refreshToken = jwtTokenUseCase.generateRefreshToken(admin)
        persistRefreshToken(refreshToken, admin.email, AuthIdentityType.GLOBAL_ADMIN)
        return AuthReply(
            accessToken = accessToken,
            expiresIn = ACCESS_TOKEN_TTL_SECONDS,
            refreshToken = refreshToken
        )
    }

    private fun persistRefreshToken(
        refreshToken: String,
        email: String,
        identityType: AuthIdentityType
    ) {
        refreshTokenRepository.save(
            RefreshTokenEntity(
                tokenHash = RefreshTokenHash.hash(refreshToken),
                email = email,
                identityType = identityType.name,
                expiresAt = LocalDateTime.now().plusDays(7),
                createdAt = LocalDateTime.now()
            )
        )
    }

    private fun invalidCredentials() = ResponseStatusException(
        HttpStatus.UNAUTHORIZED,
        "Usuário ou senha inválidos"
    )

    private fun invalidRefreshToken() = ResponseStatusException(
        HttpStatus.UNAUTHORIZED,
        "Refresh token inválido"
    )

    private companion object {
        const val ACCESS_TOKEN_TTL_SECONDS = 15L * 60L
    }
}
