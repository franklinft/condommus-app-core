package br.com.condommus.app.core.usecases

import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationStatus
import br.com.condommus.app.core.domain.ports.input.visitor.GatehouseAlert
import br.com.condommus.app.core.domain.ports.input.visitor.GatehouseAlertQueryHandler
import br.com.condommus.app.core.domain.ports.output.visitor.VisitorInvitationRepository
import br.com.condommus.app.core.domain.ports.output.visitor.VisitorVisitRepository
import org.springframework.stereotype.Service

@Service
class GatehouseAlertQueryHandlerImpl(
    private val visitRepository: VisitorVisitRepository,
    private val invitationRepository: VisitorInvitationRepository
) : GatehouseAlertQueryHandler {
    override fun findAlerts(
        tenantId: String,
        limit: Int,
        offset: Int
    ): List<GatehouseAlert> =
        visitRepository.findRecentByTenantId(tenantId, limit, offset)
            .map { visit ->
                val invitation = invitationRepository.findById(visit.invitationId)
                GatehouseAlert(
                    id = requireNotNull(visit.id),
                    invitationId = visit.invitationId,
                    visitorName = visit.visitorName,
                    visitorType = visit.visitorType,
                    authorizationMode = visit.authorizationMode,
                    apartment = visit.apartment,
                    block = visit.block,
                    arrivedAt = visit.arrivedAt,
                    invitationStatus = invitation?.status ?: visit.invitationStatus,
                    status = visit.status,
                    attendedAt = visit.attendedAt
                )
            }
}
