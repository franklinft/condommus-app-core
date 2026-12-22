package br.com.condommus.app.core.adapters.outbound

import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.entities.tenant.TenantModel
import br.com.condommus.app.core.domain.entities.account.AccountStatus
import br.com.condommus.app.core.domain.ports.input.tenant.TenantRequestCommand
import br.com.condommus.app.core.domain.ports.input.tenant.TenantStatusCommand
import br.com.condommus.app.core.domain.ports.output.tenant.TenantRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.web.server.ResponseStatusException

class TenantUseCaseImplTest {
    private val tenants = mutableListOf(
        TenantModel(
            id = "tenant-1",
            name = "Condomínio 1",
            cnpj = "12345678000190",
            host = "condominio-1.condommus.com.br",
            accountStatus = AccountStatus.ACTIVE,
            createdAt = java.time.LocalDateTime.now()
        )
    )
    private val useCase = TenantUseCaseImpl(
        tenantRepository = InMemoryTenantRepository(tenants)
    )

    @Test
    fun `admin can list and create tenants globally`() {
        val admin = UserModel(
            email = "admin@example.com",
            password = "unused",
            role = "ADMIN"
        )

        assertEquals(1, useCase.findAll(admin).size)
        assertEquals(
            "Novo condomínio",
            useCase.create(
                TenantRequestCommand(
                    name = "Novo condomínio",
                    cnpj = "11444777000161",
                    host = "novo.condommus.com.br"
                ),
                admin
            ).name
        )
    }

    @Test
    fun `non admin cannot list or create tenants globally`() {
        val concierge = UserModel(
            email = "concierge@example.com",
            password = "unused",
            role = "CONCIERGE"
        )

        assertFailsWith<ResponseStatusException> { useCase.findAll(concierge) }
        assertFailsWith<ResponseStatusException> {
            useCase.create(
                TenantRequestCommand(
                    name = "Bloqueado",
                    cnpj = "11444777000161",
                    host = "bloqueado.condommus.com.br"
                ),
                concierge
            )
        }
    }

    @Test
    fun `admin can update tenant status globally`() {
        val admin = UserModel(
            email = "admin@example.com",
            password = "unused",
            role = "ADMIN"
        )

        val updated = useCase.updateStatus(
            tenantId = "tenant-1",
            command = TenantStatusCommand(status = AccountStatus.INACTIVE),
            authenticatedUser = admin
        )

        assertEquals(AccountStatus.INACTIVE, updated.status)
    }

    @Test
    fun `tenant scoped admin cannot manage tenants globally`() {
        val tenantAdmin = UserModel(
            email = "admin@tenant-1.example.com",
            password = "unused",
            tenantId = "tenant-1",
            accountId = 1,
            role = "ADMIN"
        )

        assertFailsWith<ResponseStatusException> { useCase.findAll(tenantAdmin) }
        assertFailsWith<ResponseStatusException> {
            useCase.updateStatus(
                tenantId = "tenant-1",
                command = TenantStatusCommand(status = AccountStatus.INACTIVE),
                authenticatedUser = tenantAdmin
            )
        }
    }

    @Test
    fun `finds tenant by normalized host`() {
        assertEquals(
            "tenant-1",
            useCase.findByHost("CONDOMINIO-1.CONDOMMUS.COM.BR")?.id
        )
    }

    @Test
    fun `duplicate tenant values from database return conflict`() {
        val admin = UserModel(
            email = "admin@example.com",
            password = "unused",
            role = "ADMIN"
        )
        val useCaseWithDuplicate = TenantUseCaseImpl(
            tenantRepository = DuplicateTenantRepository(tenants)
        )

        val exception = assertFailsWith<ResponseStatusException> {
            useCaseWithDuplicate.create(
                TenantRequestCommand(
                    name = "Novo condomínio",
                    cnpj = "11444777000161",
                    host = "novo.condommus.com.br"
                ),
                admin
            )
        }

        assertEquals(409, exception.statusCode.value())
    }

    private class InMemoryTenantRepository(
        private val tenants: MutableList<TenantModel>
    ) : TenantRepository {
        override fun save(tenant: TenantModel): TenantModel {
            tenants += tenant
            return tenant
        }

        override fun findById(id: String): TenantModel? =
            tenants.firstOrNull { it.id == id }

        override fun findByHost(host: String): TenantModel? =
            tenants.firstOrNull { it.host == host }

        override fun findAll(): List<TenantModel> = tenants.toList()
    }

    private class DuplicateTenantRepository(
        private val tenants: MutableList<TenantModel>
    ) : TenantRepository {
        override fun save(tenant: TenantModel): TenantModel {
            throw DataIntegrityViolationException("duplicate tenant")
        }

        override fun findById(id: String): TenantModel? =
            tenants.firstOrNull { it.id == id }

        override fun findByHost(host: String): TenantModel? =
            tenants.firstOrNull { it.host == host }

        override fun findAll(): List<TenantModel> = tenants.toList()
    }
}
