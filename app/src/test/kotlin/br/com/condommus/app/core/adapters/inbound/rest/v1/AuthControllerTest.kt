package br.com.condommus.app.core.adapters.inbound.rest.v1

import br.com.condommus.app.core.adapters.inbound.dtos.v1.auth.AuthReply
import br.com.condommus.app.core.adapters.outbound.postgres.repository.AccountRepository
import br.com.condommus.app.core.domain.ports.input.auth.AuthUseCase
import br.com.condommus.app.core.domain.ports.input.auth.AuthRequestCommand
import br.com.condommus.app.core.domain.ports.input.auth.RefreshTokenCommand
import br.com.condommus.app.core.domain.ports.input.tenant.TenantUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import org.mockito.Mockito

class AuthControllerTest {
    @Test
    fun `allows auth use case to handle global admin when origin has no tenant`() {
        val accountRepository = Mockito.mock(AccountRepository::class.java)
        val tenantUseCase = Mockito.mock(TenantUseCase::class.java)
        val reply = AuthReply(
            accessToken = "access-token",
            expiresIn = 3600,
            refreshToken = "refresh-token"
        )
        var capturedTenantId: String? = "unexpected"
        val authUseCase = object : AuthUseCase {
            override fun login(
                loginRequestCommand: AuthRequestCommand,
                requestedTenantId: String?
            ): AuthReply {
                capturedTenantId = requestedTenantId
                return reply
            }

            override fun refresh(
                refreshTokenCommand: RefreshTokenCommand,
                requestedTenantId: String?
            ): AuthReply = error("Not used in this test")
        }
        Mockito.doReturn(null).`when`(tenantUseCase).findByHost("milano1.condommus.com.br")

        val controller = AuthController(authUseCase, accountRepository, tenantUseCase)
        val result = controller.generateToken(
            request = AuthRequestCommand("admin@condomus.com.br", "secret"),
            origin = "https://milano1.condommus.com.br",
            correlationId = "correlation-id",
            flowId = "flow-id"
        )

        assertEquals(reply, result)
        assertEquals(null, capturedTenantId)
    }
}
