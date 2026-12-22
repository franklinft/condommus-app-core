package br.com.condommus.app.core.adapters.inbound.rest.v1

import br.com.condommus.app.core.adapters.inbound.dtos.v1.resident.ResidentRequest
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.entities.resident.ResidentModel
import br.com.condommus.app.core.domain.ports.input.resident.ResidentRequestCommand
import br.com.condommus.app.core.domain.ports.input.resident.ResidentUseCase
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import kotlin.test.assertEquals

class ResidentControllerTest {
    @Test
    fun `creates resident using tenant from authenticated principal`() {
        val useCase = Mockito.mock(ResidentUseCase::class.java)
        val controller = ResidentController(useCase)
        val created = ResidentModel(
            id = "resident-a",
            tenantId = "tenant-from-token",
            name = "Maria",
            apartment = "1203",
            address = "Rua Principal, 10",
            block = "B"
        )
        val command = ResidentRequestCommand(
            name = "Maria",
            apartment = "1203",
            address = "Rua Principal, 10",
            block = "B"
        )
        Mockito.`when`(useCase.create("tenant-from-token", command)).thenReturn(created)

        val reply = controller.create(
            request = ResidentRequest(
                name = "Maria",
                apartment = "1203",
                address = "Rua Principal, 10",
                block = "B"
            ),
            authenticatedUser = UserModel(
                email = "maria@example.com",
                password = "",
                tenantId = "tenant-from-token"
            ),
            correlationId = "correlation-a",
            flowId = "flow-a"
        )

        Mockito.verify(useCase).create("tenant-from-token", command)
        assertEquals("tenant-from-token", created.tenantId)
        assertEquals("resident-a", reply.data?.id)
    }
}
