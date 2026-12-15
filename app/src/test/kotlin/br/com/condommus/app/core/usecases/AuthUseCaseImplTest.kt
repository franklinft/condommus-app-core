package br.com.condommus.app.core.usecases

import br.com.condommus.app.core.adapters.outbound.postgres.repository.AccountRepository
import br.com.condommus.app.core.adapters.outbound.postgres.repository.RefreshTokenJpaRepository
import br.com.condommus.app.core.adapters.outbound.postgres.repository.user.UserRepository
import br.com.condommus.app.core.adapters.inbound.rest.exception.ApiException
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.entities.account.AccountStatus
import br.com.condommus.app.core.domain.ports.input.auth.AuthRequestCommand
import br.com.condommus.app.core.domain.ports.output.auth.JwtTokenUseCase
import br.com.condommus.app.core.domain.ports.output.globaladmin.GlobalAdminRepository
import br.com.condommus.app.core.domain.ports.output.tenant.TenantRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.mockito.Mockito
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.server.ResponseStatusException
import br.com.condommus.app.core.domain.entities.tenant.TenantModel
import java.time.LocalDateTime

class AuthUseCaseImplTest {
    @Test
    fun `rejects login when origin tenant differs from user tenant`() {
        val userRepository = Mockito.mock(UserRepository::class.java)
        val globalAdminRepository = Mockito.mock(GlobalAdminRepository::class.java)
        val jwtTokenUseCase = Mockito.mock(JwtTokenUseCase::class.java)
        val passwordEncoder = Mockito.mock(PasswordEncoder::class.java)
        val refreshTokenRepository = Mockito.mock(RefreshTokenJpaRepository::class.java)
        val accountRepository = Mockito.mock(AccountRepository::class.java)
        val tenantRepository = Mockito.mock(TenantRepository::class.java)
        val user = UserModel(
            email = "user@example.com",
            password = "encoded",
            tenantId = "tenant-a",
            accountId = 1,
            personId = "person-a"
        )

        Mockito.doReturn(null).`when`(globalAdminRepository).findByEmail(user.email)
        Mockito.doReturn(user).`when`(userRepository).findByEmail(user.email)
        Mockito.doReturn(true).`when`(passwordEncoder).matches("secret", user.password)

        val useCase = AuthUseCaseImpl(
            userRepository = userRepository,
            globalAdminRepository = globalAdminRepository,
            jwtTokenUseCase = jwtTokenUseCase,
            passwordEncoder = passwordEncoder,
            refreshTokenRepository = refreshTokenRepository,
            accountRepository = accountRepository,
            tenantRepository = tenantRepository
        )

        val exception = assertFailsWith<ResponseStatusException> {
            useCase.login(
                AuthRequestCommand(user.email, "secret"),
                requestedTenantId = "tenant-b"
            )
        }

        assertEquals(401, exception.statusCode.value())
    }

    @Test
    fun `explains when login tenant is inactive`() {
        val userRepository = Mockito.mock(UserRepository::class.java)
        val globalAdminRepository = Mockito.mock(GlobalAdminRepository::class.java)
        val jwtTokenUseCase = Mockito.mock(JwtTokenUseCase::class.java)
        val passwordEncoder = Mockito.mock(PasswordEncoder::class.java)
        val refreshTokenRepository = Mockito.mock(RefreshTokenJpaRepository::class.java)
        val accountRepository = Mockito.mock(AccountRepository::class.java)
        val tenantRepository = Mockito.mock(TenantRepository::class.java)
        val user = UserModel(
            email = "user@example.com",
            password = "encoded",
            tenantId = "tenant-a",
            accountId = 1,
            personId = "person-a"
        )

        Mockito.doReturn(null).`when`(globalAdminRepository).findByEmail(user.email)
        Mockito.doReturn(user).`when`(userRepository).findByEmail(user.email)
        Mockito.doReturn(true).`when`(passwordEncoder).matches("secret", user.password)
        Mockito.doReturn(
            TenantModel(
                id = "tenant-a",
                name = "Condomínio A",
                cnpj = null,
                host = "a.condommus.com.br",
                accountId = 1,
                accountStatus = AccountStatus.INACTIVE,
                createdAt = LocalDateTime.now()
            )
        ).`when`(tenantRepository).findById("tenant-a")

        val useCase = AuthUseCaseImpl(
            userRepository = userRepository,
            globalAdminRepository = globalAdminRepository,
            jwtTokenUseCase = jwtTokenUseCase,
            passwordEncoder = passwordEncoder,
            refreshTokenRepository = refreshTokenRepository,
            accountRepository = accountRepository,
            tenantRepository = tenantRepository
        )

        val exception = assertFailsWith<ApiException> {
            useCase.login(
                AuthRequestCommand(user.email, "secret"),
                requestedTenantId = "tenant-a"
            )
        }

        assertEquals(403, exception.status.value())
        assertEquals("TENANT_INACTIVE", exception.code)
        assertEquals("O condomínio está inativo. Entre em contato com o administrador.", exception.message)
    }
}
