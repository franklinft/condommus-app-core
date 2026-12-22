package br.com.condommus.app.core.adapters.inbound.rest.v1

import br.com.condommus.app.core.adapters.outbound.postgres.repository.AccountRepository
import br.com.condommus.app.core.domain.entities.account.AccountModel
import br.com.condommus.app.core.domain.entities.account.AccountStatus
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.ports.input.user.UserRequestCommand
import br.com.condommus.app.core.domain.ports.input.user.UserUpdateCommand
import br.com.condommus.app.core.domain.ports.input.user.UserUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.springframework.web.server.ResponseStatusException

class TenantUserControllerSecurityTest {
    private val user = UserModel(
        email = "admin@tenant-a.example.com",
        password = "unused",
        tenantId = "tenant-a",
        accountId = 1,
        role = "ADMIN"
    )
    private val controller = TenantUserController(
        userUseCase = NoOpUserUseCase,
        accountRepository = InMemoryAccountRepository()
    )

    @Test
    fun `tenant user cannot list users from another tenant`() {
        val exception = assertFailsWith<ResponseStatusException> {
            controller.findAll("tenant-b", user, "correlation-1", "flow-1")
        }

        assertEquals(403, exception.statusCode.value())
    }

    @Test
    fun `tenant user can list users from its own tenant`() {
        assertEquals(
            emptyList(),
            controller.findAll("tenant-a", user, "correlation-1", "flow-1")
        )
    }

    @Test
    fun `tenant user cannot update a user from another tenant`() {
        val exception = assertFailsWith<ResponseStatusException> {
            controller.update(
                "tenant-b",
                "person-1",
                UserUpdateCommand("Updated", "updated@example.com", "PORTEIRO"),
                user,
                "correlation-1",
                "flow-1"
            )
        }

        assertEquals(403, exception.statusCode.value())
    }

    @Test
    fun `tenant user can update an operational profile in its own tenant`() {
        val updated = controller.update(
            "tenant-a",
            "person-1",
            UserUpdateCommand("Updated", "updated@example.com", "ZELADOR"),
            user,
            "correlation-1",
            "flow-1"
        )

        assertEquals("Updated", updated.name)
        assertEquals("updated@example.com", updated.email)
        assertEquals("ZELADOR", updated.role)
    }

    private object NoOpUserUseCase : UserUseCase {
        override fun create(command: UserRequestCommand, tenantId: String): UserModel =
            error("not used")

        override fun createWithRole(
            command: UserRequestCommand,
            tenantId: String,
            role: String
        ): UserModel = error("not used")

        override fun findAllByTenantId(tenantId: String): List<UserModel> = emptyList()

        override fun findByTenantIdAndPersonId(
            tenantId: String,
            personId: String
        ): UserModel? = null

        override fun findByTenantIdAndPersonId(
            tenantId: String,
            personId: String,
            authenticatedUser: UserModel
        ): UserModel? = null

        override fun updateStatus(
            tenantId: String,
            personId: String,
            active: Boolean,
            authenticatedUser: UserModel
        ): UserModel = error("not used")

        override fun update(
            tenantId: String,
            personId: String,
            command: UserUpdateCommand,
            authenticatedUser: UserModel
        ): UserModel = UserModel(
            personId = personId,
            tenantId = tenantId,
            accountId = authenticatedUser.accountId,
            password = "unused",
            name = command.name,
            email = command.email,
            role = command.role
        )

        override fun delete(
            tenantId: String,
            personId: String,
            authenticatedUser: UserModel
        ) = error("not used")
    }

    private class InMemoryAccountRepository : AccountRepository {
        override fun save(accountModel: AccountModel): AccountModel = accountModel

        override fun findById(id: Long): AccountModel? = null

        override fun getList(tenantId: String): List<AccountModel> =
            listOf(
                AccountModel(
                    id = 1,
                    tenantId = tenantId,
                    name = "Account",
                    status = AccountStatus.ACTIVE
                )
            )

        override fun findByIdAndTenantId(id: Long, tenantId: String): AccountModel? = null
    }
}
