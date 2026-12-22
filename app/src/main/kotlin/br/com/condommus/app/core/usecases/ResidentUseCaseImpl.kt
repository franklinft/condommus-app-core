package br.com.condommus.app.core.usecases

import br.com.condommus.app.core.domain.entities.resident.ResidentModel
import br.com.condommus.app.core.domain.ports.input.resident.ResidentRequestCommand
import br.com.condommus.app.core.domain.ports.input.resident.ResidentUseCase
import br.com.condommus.app.core.domain.ports.output.resident.ResidentRepository
import org.springframework.stereotype.Service

@Service
class ResidentUseCaseImpl(
    private val residentRepository: ResidentRepository
) : ResidentUseCase {
    override fun create(
        tenantId: String,
        command: ResidentRequestCommand
    ): ResidentModel =
        residentRepository.save(
            ResidentModel(
                tenantId = tenantId,
                name = command.name,
                apartment = command.apartment,
                address = command.address,
                block = command.block
            )
        )

    override fun findAllByTenantId(tenantId: String): List<ResidentModel> =
        residentRepository.findAllByTenantId(tenantId)
}
