package br.com.condommus.app.core.adapters.outbound.postgres.repository

import br.com.condommus.app.core.adapters.outbound.postgres.entity.ResidentEntity
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import kotlin.test.assertEquals

class ResidentRepositoryImplTest {
    @Test
    fun `lists only residents returned for requested tenant`() {
        val jpaRepository = Mockito.mock(ResidentJpaRepository::class.java)
        val tenantResidents = listOf(
            ResidentEntity(
                id = "resident-a",
                tenantId = "tenant-a",
                name = "Maria",
                apartment = "1203",
                address = "Rua Principal, 10",
                block = "B"
            )
        )
        Mockito.doReturn(tenantResidents)
            .`when`(jpaRepository)
            .findAllByTenantId("tenant-a")

        val residents = ResidentRepositoryImpl(jpaRepository).findAllByTenantId("tenant-a")

        assertEquals(listOf("resident-a"), residents.map { it.id })
        assertEquals(listOf("tenant-a"), residents.map { it.tenantId })
    }
}
