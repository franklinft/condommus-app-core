package br.com.condommus.app.core.adapters.outbound.postgres.repository

import br.com.condommus.app.core.adapters.outbound.postgres.entity.PackageEntity
import br.com.condommus.app.core.domain.entities.packageinfo.PackageModel
import br.com.condommus.app.core.domain.ports.output.packageinfo.PackageRepository
import org.springframework.stereotype.Repository

@Repository
class PackageRepositoryImpl(
    private val repository: PackageJpaRepository
) : PackageRepository {
    override fun save(packageModel: PackageModel): PackageModel =
        repository.save(
            PackageEntity(
                id = packageModel.id ?: java.util.UUID.randomUUID().toString(),
                tenantId = packageModel.tenantId,
                residentId = packageModel.residentId,
                recipientName = packageModel.recipientName,
                apartment = packageModel.apartment,
                address = packageModel.address,
                carrier = packageModel.carrier,
                trackingCode = packageModel.trackingCode,
                status = packageModel.status,
                receivedAt = packageModel.receivedAt,
                photoUrl = packageModel.photoUrl
            )
        ).toModel()

    override fun findById(id: String): PackageModel? =
        repository.findById(id).orElse(null)?.toModel()

    override fun findAllByTenantId(tenantId: String): List<PackageModel> =
        repository.findAllByTenantIdOrderByReceivedAtDesc(tenantId)
            .map { it.toModel() }

    private fun PackageEntity.toModel() = PackageModel(
        id = id,
        tenantId = tenantId,
        residentId = residentId,
        recipientName = recipientName,
        apartment = apartment,
        address = address,
        carrier = carrier,
        trackingCode = trackingCode,
        status = status,
        receivedAt = receivedAt,
        photoUrl = photoUrl
    )
}
