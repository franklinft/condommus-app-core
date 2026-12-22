package br.com.condommus.app.core.usecases

import br.com.condommus.app.core.domain.entities.visitor.VisitorAuthorizationMode
import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationModel
import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationStatus
import br.com.condommus.app.core.domain.events.visitor.InvitationCreatedEvent
import br.com.condommus.app.core.domain.ports.input.visitor.CreateVisitorInvitationCommand
import br.com.condommus.app.core.domain.ports.input.visitor.CreatedVisitorInvitation
import br.com.condommus.app.core.domain.ports.input.visitor.VisitorInvitationCommandHandler
import br.com.condommus.app.core.domain.ports.input.visitor.VisitorValidationOutcome
import br.com.condommus.app.core.domain.ports.output.resident.ResidentRepository
import br.com.condommus.app.core.domain.ports.output.visitor.VisitorInvitationRepository
import br.com.condommus.app.core.domain.ports.output.visitor.VisitorVisitRepository
import br.com.condommus.app.core.domain.ports.output.visitor.InvitationEventPublisher
import org.springframework.transaction.annotation.Transactional
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.UUID

@Service
class VisitorInvitationCommandHandlerImpl(
    private val invitationRepository: VisitorInvitationRepository,
    private val residentRepository: ResidentRepository,
    private val visitRepository: VisitorVisitRepository,
    private val alertStream: GatehouseAlertStream,
    private val invitationEventPublisher: InvitationEventPublisher
) : VisitorInvitationCommandHandler {
    private val businessZone = ZoneId.of("America/Sao_Paulo")

    override fun create(
        tenantId: String,
        personId: String,
        command: CreateVisitorInvitationCommand,
        publicOrigin: String
    ): CreatedVisitorInvitation {
        val resident = residentRepository.findAllByTenantId(tenantId).firstOrNull()
        val token = UUID.randomUUID().toString()
        val now = LocalDateTime.now(businessZone)

        val invitation = invitationRepository.save(
            VisitorInvitationModel(
                tenantId = tenantId,
                personId = personId,
                residentId = resident?.id,
                name = command.name,
                visitorType = command.visitorType,
                additionalInfo = command.additionalInfo,
                authorizationMode = command.authorizationMode,
                apartment = resident?.apartment ?: "101",
                block = resident?.block ?: "A",
                createdAt = now,
                expiresAt = now.plusDays(1),
                status = VisitorInvitationStatus.PENDING,
                qrCodeTokenHash = hash(token),
                publicUrl = "$publicOrigin/visitor-access?token=$token",
                residentAuthorized =
                    if (command.authorizationMode == VisitorAuthorizationMode.PREAUTHORIZED) {
                        true
                    } else {
                        null
                    }
            )
        )
        invitationEventPublisher.publishInvitationCreated(
            InvitationCreatedEvent(
                tenantId = invitation.tenantId,
                invitationId = requireNotNull(invitation.id),
                personId = invitation.personId,
                visitorName = invitation.name,
                visitorType = invitation.visitorType,
                authorizationMode = invitation.authorizationMode,
                apartment = invitation.apartment,
                block = invitation.block,
                createdAt = invitation.createdAt,
                expiresAt = invitation.expiresAt
            )
        )
        return CreatedVisitorInvitation(invitation, token)
    }

    override fun revoke(
        tenantId: String,
        personId: String,
        invitationId: String
    ): VisitorInvitationModel {
        val invitation = findOwnedInvitation(tenantId, personId, invitationId)

        if (
            invitation.status != VisitorInvitationStatus.PENDING &&
            invitation.status != VisitorInvitationStatus.AWAITING_CONFIRMATION
        ) {
            throw ResponseStatusException(
                HttpStatus.CONFLICT,
                "Convite não pode ser revogado"
            )
        }

        return invitationRepository.save(
            invitation.copy(status = VisitorInvitationStatus.REVOKED)
        )
    }

    override fun authorize(
        tenantId: String,
        personId: String,
        invitationId: String,
        authorized: Boolean
    ): VisitorInvitationModel {
        val invitation = findOwnedInvitation(tenantId, personId, invitationId)

        if (invitation.status != VisitorInvitationStatus.AWAITING_CONFIRMATION) {
            throw ResponseStatusException(
                HttpStatus.CONFLICT,
                "Convite não aguarda autorização"
            )
        }

        return invitationRepository.save(
            invitation.copy(
                status = if (authorized) {
                    VisitorInvitationStatus.PENDING
                } else {
                    VisitorInvitationStatus.DENIED
                },
                residentAuthorized = authorized,
                authorizedAt = LocalDateTime.now(businessZone)
            )
        )
    }

    @Transactional
    override fun validate(
        token: String,
        validationId: String,
        validatedAt: LocalDateTime
    ): VisitorValidationOutcome {
        val existingVisit = visitRepository.findByValidationId(validationId)
        if (existingVisit != null) {
            val invitation = invitationRepository.findById(existingVisit.invitationId)
            return VisitorValidationOutcome(
                valid = existingVisit.invitationStatus ==
                    VisitorInvitationStatus.VALIDATED,
                message = "Validação já processada.",
                invitation = invitation
            )
        }

        val invitation = findByTokenForUpdate(token)
            ?: return VisitorValidationOutcome(
                valid = false,
                message = "Convite não encontrado.",
                invitation = null
            )

        if (invitation.expiresAt.isBefore(validatedAt)) {
            val expired = invitationRepository.save(
                invitation.copy(status = VisitorInvitationStatus.EXPIRED)
            )
            return VisitorValidationOutcome(
                valid = false,
                message = "Convite expirado.",
                invitation = expired
            )
        }

        if (invitation.status != VisitorInvitationStatus.PENDING) {
            return VisitorValidationOutcome(
                valid = false,
                message = "Convite não está disponível para validação.",
                invitation = invitation
            )
        }

        if (
            invitation.authorizationMode == VisitorAuthorizationMode.ARRIVAL &&
            invitation.residentAuthorized != true
        ) {
            val awaiting = invitationRepository.save(
                invitation.copy(
                    status = VisitorInvitationStatus.AWAITING_CONFIRMATION,
                    arrivalRequestedAt = validatedAt
                )
            )
            visitRepository.save(
                awaiting.toVisit(
                    validationId = validationId,
                    arrivedAt = validatedAt,
                    invitationStatus = awaiting.status
                )
            )
            alertStream.publish(invitation.tenantId)
            return VisitorValidationOutcome(
                valid = false,
                message = "Aguardando confirmação do morador.",
                invitation = awaiting,
                requiresResidentConfirmation = true
            )
        }

        val validated = invitationRepository.save(
            invitation.copy(
                status = VisitorInvitationStatus.VALIDATED,
                validatedAt = validatedAt
            )
        )
        visitRepository.save(
            validated.toVisit(
                validationId = validationId,
                arrivedAt = validatedAt,
                invitationStatus = validated.status
            )
        )
        alertStream.publish(invitation.tenantId)

        return VisitorValidationOutcome(
            valid = true,
            message = "Acesso autorizado pelo morador. Entrada validada.",
            invitation = validated
        )
    }

    private fun findOwnedInvitation(
        tenantId: String,
        personId: String,
        invitationId: String
    ): VisitorInvitationModel {
        val invitation = invitationRepository.findById(invitationId)
            ?: throw ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Convite não encontrado"
            )

        if (
            invitation.tenantId != tenantId ||
            invitation.personId != personId
        ) {
            throw ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Convite não pertence ao contexto do usuário"
            )
        }

        return invitation
    }

    private fun findByTokenForUpdate(token: String): VisitorInvitationModel? =
        invitationRepository.findByTokenHashForUpdate(hash(token))

    private fun VisitorInvitationModel.toVisit(
        validationId: String,
        arrivedAt: LocalDateTime,
        invitationStatus: VisitorInvitationStatus
    ) = br.com.condommus.app.core.domain.entities.visitor.VisitorVisitModel(
        tenantId = tenantId,
        invitationId = requireNotNull(id),
        validationId = validationId,
        visitorName = name,
        visitorType = visitorType,
        authorizationMode = authorizationMode,
        apartment = apartment,
        block = block,
        arrivedAt = arrivedAt,
        invitationStatus = invitationStatus
    )

    private fun hash(value: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
