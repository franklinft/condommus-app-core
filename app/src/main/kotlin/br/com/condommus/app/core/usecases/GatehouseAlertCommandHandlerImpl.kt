package br.com.condommus.app.core.usecases

import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationStatus
import br.com.condommus.app.core.domain.entities.visitor.VisitorVisitStatus
import br.com.condommus.app.core.domain.ports.input.visitor.GatehouseAlert
import br.com.condommus.app.core.domain.ports.input.visitor.GatehouseAlertCommandHandler
import br.com.condommus.app.core.domain.ports.output.visitor.VisitorInvitationRepository
import br.com.condommus.app.core.domain.ports.output.visitor.VisitorVisitRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime
import java.time.ZoneId

@Service
class GatehouseAlertCommandHandlerImpl(
    private val visitRepository: VisitorVisitRepository,
    private val invitationRepository: VisitorInvitationRepository,
    private val alertStream: GatehouseAlertStream
) : GatehouseAlertCommandHandler {
    private val businessZone = ZoneId.of("America/Sao_Paulo")

    @Transactional
    override fun attend(
        tenantId: String,
        personId: String,
        alertId: String
    ): GatehouseAlert {
        val visit = visitRepository.findByIdAndTenantId(alertId, tenantId)
            ?: throw ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Alerta de portaria não encontrado"
            )

        if (visit.status != VisitorVisitStatus.WAITING) {
            throw ResponseStatusException(
                HttpStatus.CONFLICT,
                "Alerta de portaria já foi atendido"
            )
        }

        val invitation = invitationRepository.findById(visit.invitationId)
            ?: throw ResponseStatusException(
                HttpStatus.CONFLICT,
                "Convite associado à visita não encontrado"
            )
        val attendedAt = LocalDateTime.now(businessZone)
        val updatedInvitation = invitationRepository.save(
            invitation.copy(
                status = VisitorInvitationStatus.VALIDATED,
                validatedAt = invitation.validatedAt ?: attendedAt
            )
        )
        val attendedVisit = visitRepository.save(
            visit.copy(
                invitationStatus = updatedInvitation.status,
                status = VisitorVisitStatus.ATTENDED,
                attendedAt = attendedAt,
                attendedByPersonId = personId
            )
        )

        val alert = GatehouseAlert(
            id = requireNotNull(attendedVisit.id),
            invitationId = attendedVisit.invitationId,
            visitorName = attendedVisit.visitorName,
            visitorType = attendedVisit.visitorType,
            authorizationMode = attendedVisit.authorizationMode,
            apartment = attendedVisit.apartment,
            block = attendedVisit.block,
            arrivedAt = attendedVisit.arrivedAt,
            invitationStatus = updatedInvitation.status,
            status = attendedVisit.status,
            attendedAt = attendedVisit.attendedAt
        )
        alertStream.publish(tenantId)
        return alert
    }
}
