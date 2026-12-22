package br.com.condommus.app.core.adapters.inbound.rest.v1

import br.com.condommus.app.core.adapters.outbound.postgres.repository.AccountRepository
import br.com.condommus.app.core.adapters.outbound.postgres.repository.user.UserRepository
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.entities.tenant.TenantModel
import br.com.condommus.app.core.domain.ports.input.tenant.TenantUseCase
import br.com.condommus.app.core.domain.ports.input.user.UserRequestCommand
import br.com.condommus.app.core.domain.ports.input.user.UserUseCase
import br.com.condommus.app.core.domain.ports.output.auth.JwtTokenUseCase
import br.com.condommus.app.core.domain.ports.output.globaladmin.GlobalAdminRepository
import br.com.condommus.app.core.domain.ports.output.tenant.TenantRepository
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.LocalDateTime

@WebMvcTest(UserController::class)
@Import(br.com.condommus.app.core.adapters.outbound.auth.SecurityConfig::class)
class UserControllerSecurityTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockBean
    private lateinit var userUseCase: UserUseCase

    @MockBean
    private lateinit var tenantUseCase: TenantUseCase

    @MockBean
    private lateinit var jwtTokenUseCase: JwtTokenUseCase

    @MockBean
    private lateinit var userRepository: UserRepository

    @MockBean
    private lateinit var accountRepository: AccountRepository

    @MockBean
    private lateinit var tenantRepository: TenantRepository

    @MockBean
    private lateinit var globalAdminRepository: GlobalAdminRepository

    @Test
    fun `allows anonymous user creation when origin and correlation headers are present`() {
        val tenant = TenantModel(
            id = "tenant-1",
            name = "Condomínio 1",
            cnpj = null,
            host = "condominio-1.condommus.com.br",
            createdAt = LocalDateTime.now()
        )
        val user = UserModel(
            email = "resident@example.com",
            password = "unused",
            tenantId = tenant.id,
            personId = "person-1",
            accountId = 1,
            name = "Resident"
        )
        Mockito.doReturn(tenant).`when`(tenantUseCase).findByHost(tenant.host!!)
        Mockito.doReturn(user).`when`(userUseCase).create(
            UserRequestCommand(
                "Resident",
                "resident@example.com",
                "secret",
                apartment = "1203",
                block = "B"
            ),
            tenant.id
        )

        mockMvc.perform(
            post("/v1/users")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .header("Origin", "https://${tenant.host}")
                .header("correlationId", "correlation-1")
                .header("flowId", "flow-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """{"name":"Resident","email":"resident@example.com","password":"secret","apartment":"1203","block":"B"}"""
                )
        ).andExpect(status().isCreated)
    }

    @Test
    fun `rejects creation when correlation or flow headers are missing`() {
        mockMvc.perform(userCreationRequest().header("flowId", "flow-1"))
            .andExpect(status().isBadRequest)
        mockMvc.perform(userCreationRequest().header("correlationId", "correlation-1"))
            .andExpect(status().isBadRequest)
    }

    private fun userCreationRequest() = post("/v1/users")
        .header("Origin", "https://condominio-1.condommus.com.br")
        .contentType(MediaType.APPLICATION_JSON)
        .content(
            """{"name":"Resident","email":"resident@example.com","password":"secret","apartment":"1203"}"""
        )
}
