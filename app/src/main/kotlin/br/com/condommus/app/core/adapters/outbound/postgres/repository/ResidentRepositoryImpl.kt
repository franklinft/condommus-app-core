package br.com.condommus.app.core.adapters.outbound.postgres.repository

import br.com.condommus.app.core.adapters.outbound.postgres.entity.ResidentEntity
import br.com.condommus.app.core.domain.entities.resident.ResidentModel
import br.com.condommus.app.core.domain.ports.output.resident.ResidentRepository
import org.springframework.stereotype.Repository

@Repository
class ResidentRepositoryImpl(
    private val repository: ResidentJpaRepository
) : ResidentRepository {
    override fun save(resident: ResidentModel): ResidentModel =
        repository.save(
            ResidentEntity(
                id = resident.id ?: java.util.UUID.randomUUID().toString(),
                tenantId = resident.tenantId,
                name = resident.name,
                apartment = resident.apartment,
                address = resident.address,
                block = resident.block
            )
        ).toModel()

    override fun findById(id: String): ResidentModel? =
        repository.findById(id).orElse(null)?.toModel()

    override fun findAllByTenantId(tenantId: String): List<ResidentModel> =
        repository.findAllByTenantId(tenantId).map { it.toModel() }

    private fun ResidentEntity.toModel() = ResidentModel(
        id = id,
        tenantId = tenantId,
        name = name,
        apartment = apartment,
        address = address,
        block = block
    )
}
