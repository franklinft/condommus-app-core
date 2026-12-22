package br.com.condommus.app.core.adapters.inbound.rest.v1

import br.com.condommus.app.core.adapters.inbound.dtos.v1.account.StandardReply
import br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor.AttendGatehouseAlertRequest
import br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor.GatehouseAlertReply
import br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor.GatehouseInvitationReply
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.ports.input.visitor.GatehouseAlert
import br.com.condommus.app.core.domain.ports.input.visitor.GatehouseAlertCommandHandler
import br.com.condommus.app.core.domain.ports.input.visitor.GatehouseAlertQueryHandler
import br.com.condommus.app.core.domain.ports.input.visitor.VisitorInvitationQueryHandler
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.http.MediaType
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import br.com.condommus.app.core.usecases.GatehouseAlertStream

@RestController
@RequestMapping("/v1/gatehouse/alerts")
class GatehouseController(
    private val queryHandler: GatehouseAlertQueryHandler,
    private val invitationQueryHandler: VisitorInvitationQueryHandler,
    private val commandHandler: GatehouseAlertCommandHandler,
    private val alertStream: GatehouseAlertStream
) {
    @GetMapping("/stream", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun stream(
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): SseEmitter {
        requireGatehouseRole(authenticatedUser)
        return alertStream.subscribe(requireNotNull(authenticatedUser.tenantId))
    }

    @GetMapping
    fun findAll(
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestParam(defaultValue = "10") limit: Int,
        @RequestParam(defaultValue = "0") offset: Int,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<List<GatehouseAlertReply>> {
        requireGatehouseRole(authenticatedUser)
        val tenantId = requireNotNull(authenticatedUser.tenantId)
        return StandardReply(
            data = queryHandler.findAlerts(tenantId, limit, offset).map(::toReply)
        )
    }

    @GetMapping("/pending-invitations")
    fun findPendingInvitations(
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<List<GatehouseInvitationReply>> {
        requireGatehouseRole(authenticatedUser)
        val tenantId = requireNotNull(authenticatedUser.tenantId)
        return StandardReply(
            data = invitationQueryHandler.findPendingByTenantId(tenantId)
                .map { invitation ->
                    GatehouseInvitationReply(
                        id = requireNotNull(invitation.id),
                        visitorName = invitation.name,
                        visitorType = invitation.visitorType,
                        authorizationMode = invitation.authorizationMode.name.lowercase(),
                        apartment = invitation.apartment,
                        block = invitation.block,
                        createdAt = invitation.createdAt,
                        expiresAt = invitation.expiresAt
                    )
                }
        )
    }

    @PostMapping("/attend")
    fun attend(
        @RequestBody request: AttendGatehouseAlertRequest,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<GatehouseAlertReply> {
        requireGatehouseRole(authenticatedUser)
        val tenantId = requireNotNull(authenticatedUser.tenantId)
        val personId = requireNotNull(authenticatedUser.personId)
        return StandardReply(
            data = toReply(
                commandHandler.attend(tenantId, personId, request.alertId)
            )
        )
    }

    private fun requireGatehouseRole(user: UserModel) {
        if (user.role.uppercase() !in GATEHOUSE_ROLES) {
            throw org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.FORBIDDEN,
                "Usuário não possui acesso à portaria"
            )
        }
    }

    private fun toReply(alert: GatehouseAlert) =
        GatehouseAlertReply(
            id = alert.id,
            invitationId = alert.invitationId,
            visitorName = alert.visitorName,
            visitorType = alert.visitorType,
            authorizationMode = alert.authorizationMode.name.lowercase(),
            apartment = alert.apartment,
            block = alert.block,
            arrivedAt = alert.arrivedAt,
            invitationStatus = alert.invitationStatus.name.lowercase(),
            status = alert.status.name.lowercase(),
            attendedAt = alert.attendedAt
        )

    private companion object {
        val GATEHOUSE_ROLES = setOf("CONCIERGE", "PORTEIRO", "ADMIN")
    }
}
