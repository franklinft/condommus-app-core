package br.com.condommus.app.core.adapters.outbound.postgres.repository

import br.com.condommus.app.core.adapters.outbound.postgres.entity.VisitorVisitEntity
import br.com.condommus.app.core.domain.entities.visitor.VisitorVisitModel
import br.com.condommus.app.core.domain.ports.output.visitor.VisitorVisitRepository
import org.springframework.stereotype.Repository

@Repository
class VisitorVisitRepositoryImpl(
    private val repository: VisitorVisitJpaRepository
) : VisitorVisitRepository {
    override fun save(visit: VisitorVisitModel): VisitorVisitModel =
        repository.save(
            VisitorVisitEntity(
                id = visit.id ?: java.util.UUID.randomUUID().toString(),
                tenantId = visit.tenantId,
                invitationId = visit.invitationId,
                validationId = visit.validationId,
                visitorName = visit.visitorName,
                visitorType = visit.visitorType,
                authorizationMode = visit.authorizationMode,
                apartment = visit.apartment,
                block = visit.block,
                arrivedAt = visit.arrivedAt,
                invitationStatus = visit.invitationStatus,
                status = visit.status,
                attendedAt = visit.attendedAt,
                attendedByPersonId = visit.attendedByPersonId
            )
        ).toModel()

    override fun findByValidationId(validationId: String): VisitorVisitModel? =
        repository.findByValidationId(validationId)?.toModel()

    override fun findByIdAndTenantId(
        id: String,
        tenantId: String
    ): VisitorVisitModel? =
        repository.findByIdAndTenantId(id, tenantId)?.toModel()

    override fun findWaitingByTenantId(tenantId: String): List<VisitorVisitModel> =
        repository.findAllByTenantIdAndStatusOrderByArrivedAtDesc(
            tenantId,
            br.com.condommus.app.core.domain.entities.visitor.VisitorVisitStatus.WAITING
        ).map { it.toModel() }

    override fun findRecentByTenantId(
        tenantId: String,
        limit: Int,
        offset: Int
    ): List<VisitorVisitModel> =
        repository.findRecentByTenantId(
            tenantId,
            limit.coerceIn(1, 50),
            offset.coerceAtLeast(0)
        )
            .map { it.toModel() }

    private fun VisitorVisitEntity.toModel() =
        VisitorVisitModel(
            id = id,
            tenantId = tenantId,
            invitationId = invitationId,
            validationId = validationId,
            visitorName = visitorName,
            visitorType = visitorType,
            authorizationMode = authorizationMode,
            apartment = apartment,
            block = block,
            arrivedAt = arrivedAt,
            invitationStatus = invitationStatus,
            status = status,
            attendedAt = attendedAt,
            attendedByPersonId = attendedByPersonId
        )
}
