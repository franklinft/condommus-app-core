package br.com.condommus.app.core.usecases

import br.com.condommus.app.core.domain.entities.resident.ResidentModel
import br.com.condommus.app.core.domain.ports.input.resident.ResidentRequestCommand
import br.com.condommus.app.core.domain.ports.output.resident.ResidentRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class ResidentUseCaseImplTest {
    @Test
    fun `creates resident with required apartment and optional block`() {
        val repository = RecordingResidentRepository()
        val useCase = ResidentUseCaseImpl(repository)

        val resident = useCase.create(
            tenantId = "tenant-a",
            command = ResidentRequestCommand(
                name = "Maria",
                apartment = "1203",
                address = "Rua Principal, 10",
                block = "B"
            )
        )

        assertEquals("tenant-a", resident.tenantId)
        assertEquals("1203", resident.apartment)
        assertEquals("B", resident.block)
        assertEquals("tenant-a", repository.saved?.tenantId)
        assertEquals("1203", repository.saved?.apartment)
        assertEquals("B", repository.saved?.block)
    }

    private class RecordingResidentRepository : ResidentRepository {
        var saved: ResidentModel? = null

        override fun save(resident: ResidentModel): ResidentModel {
            saved = resident
            return resident.copy(id = "resident-a")
        }

        override fun findById(id: String): ResidentModel? = null

        override fun findAllByTenantId(tenantId: String): List<ResidentModel> = emptyList()
    }
}
