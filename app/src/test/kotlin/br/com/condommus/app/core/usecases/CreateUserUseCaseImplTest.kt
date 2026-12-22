package br.com.condommus.app.core.usecases

import br.com.condommus.app.core.adapters.outbound.postgres.repository.AccountRepository
import br.com.condommus.app.core.adapters.outbound.postgres.repository.user.UserRepository
import br.com.condommus.app.core.domain.entities.account.AccountModel
import br.com.condommus.app.core.domain.entities.account.AccountStatus
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.entities.tenant.TenantModel
import br.com.condommus.app.core.domain.ports.input.user.UserRequestCommand
import br.com.condommus.app.core.domain.ports.output.tenant.TenantRepository
import org.junit.jupiter.api.Test
import org.springframework.security.crypto.password.PasswordEncoder
import java.time.LocalDateTime
import kotlin.test.assertEquals

class CreateUserUseCaseImplTest {
    @Test
    fun `keeps resident address fields when creating a user`() {
        val tenant = TenantModel(
            id = "tenant-a",
            name = "Condomínio",
            cnpj = null,
            host = "condominio.example",
            accountId = 10,
            createdAt = LocalDateTime.now()
        )
        val account = AccountModel(10, "tenant-a", "Condomínio", AccountStatus.ACTIVE)
        var saved: UserModel? = null
        val users = object : UserRepository {
            override fun findByEmail(email: String): UserModel? = null
            override fun findByTenantIdAndPersonId(tenantId: String, personId: String): UserModel? = null
            override fun findAllByTenantId(tenantId: String): List<UserModel> = emptyList()
            override fun findAll(): List<UserModel> = emptyList()
            override fun save(user: UserModel): UserModel {
                saved = user
                return user
            }
            override fun updateStatus(
                tenantId: String,
                personId: String,
                active: Boolean
            ): UserModel? = null
            override fun updateProfile(
                tenantId: String,
                personId: String,
                name: String,
                email: String,
                role: String
            ): UserModel? = null
            override fun delete(tenantId: String, personId: String): Boolean = false
        }
        val accounts = object : AccountRepository {
            override fun save(accountModel: AccountModel) = accountModel
            override fun findById(id: Long): AccountModel? = null
            override fun getList(tenantId: String) = listOf(account)
            override fun findByIdAndTenantId(id: Long, tenantId: String): AccountModel? = null
        }
        val tenants = object : TenantRepository {
            override fun save(tenant: TenantModel) = tenant
            override fun findById(id: String) = tenant.takeIf { it.id == id }
            override fun findByHost(host: String): TenantModel? = null
            override fun findAll() = listOf(tenant)
        }
        val encoder = object : PasswordEncoder {
            override fun encode(rawPassword: CharSequence) = "encoded"
            override fun matches(rawPassword: CharSequence, encodedPassword: String) = true
        }
        val command = UserRequestCommand(
            name = "Maria",
            email = "maria@example.com",
            password = "secret",
            apartment = "1203",
            block = "B"
        )
        val created = CreateUserUseCaseImpl(users, accounts, tenants, encoder).create(command, "tenant-a")

        assertEquals("tenant-a", created.tenantId)
        assertEquals("1203", created.apartment)
        assertEquals("B", created.block)
        assertEquals("1203", saved?.apartment)
        assertEquals("B", saved?.block)
    }
}
