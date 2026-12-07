package br.com.condommus.app.core.adapters.inbound.rest.v1

import br.com.condommus.app.core.adapters.inbound.dtos.v1.account.StandardReply
import br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor.AuthorizeInvitationRequest
import br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor.PublicInvitationReply
import br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor.RevokeInvitationRequest
import br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor.SyncValidationsReply
import br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor.SyncValidationsRequest
import br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor.ValidateInvitationRequest
import br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor.VisitorInvitationReply
import br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor.VisitorInvitationRequest
import br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor.VisitorValidationReply
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.ports.input.visitor.CreateVisitorInvitationCommand
import br.com.condommus.app.core.domain.ports.input.visitor.VisitorInvitationCommandHandler
import br.com.condommus.app.core.domain.ports.input.visitor.VisitorInvitationQueryHandler
import br.com.condommus.app.core.domain.ports.input.visitor.VisitorValidationOutcome
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.beans.factory.annotation.Value
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID

@RestController
@RequestMapping("/v1/visitor-invitations")
class VisitorInvitationController(
    private val commandHandler: VisitorInvitationCommandHandler,
    private val queryHandler: VisitorInvitationQueryHandler,
    @Value("\${app.public-origin}")
    private val defaultPublicOrigin: String
) {
    private val businessZone = ZoneId.of("America/Sao_Paulo")

    @GetMapping
    fun findAll(
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String,
        @RequestHeader("tenantId", required = false) requestedTenantId: String?
    ): StandardReply<List<br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor.VisitorScheduleReply>> {
        val tenantId = resolveTenantId(authenticatedUser, requestedTenantId)
        val invitations = if (
            authenticatedUser.role.uppercase() in DASHBOARD_ROLES
        ) {
            queryHandler.findAllByTenantId(tenantId)
        } else {
            val personId = requireNotNull(authenticatedUser.personId)
            queryHandler.findAllByTenantIdAndPersonId(tenantId, personId)
        }

        return StandardReply(
            data = invitations.map(::toScheduleReply)
        )
    }

    private fun resolveTenantId(
        authenticatedUser: UserModel,
        requestedTenantId: String?
    ): String {
        val headerTenantId = requestedTenantId
            ?.trim()
            ?.takeIf(String::isNotEmpty)
        val authenticatedTenantId = authenticatedUser.tenantId

        if (authenticatedTenantId == null) {
            return headerTenantId ?: throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "tenantId é obrigatório para administradores globais"
            )
        }

        if (headerTenantId != null && headerTenantId != authenticatedTenantId) {
            throw ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuário não pode consultar outro tenant"
            )
        }

        return authenticatedTenantId
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestBody request: VisitorInvitationRequest,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("Origin", required = false) origin: String?,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<VisitorInvitationReply> {
        val tenantId = requireNotNull(authenticatedUser.tenantId)
        val personId = requireNotNull(authenticatedUser.personId)
        val result = commandHandler.create(
            tenantId = tenantId,
            personId = personId,
            command = CreateVisitorInvitationCommand(
                name = request.name,
                visitorType = request.visitorType,
                additionalInfo = request.additionalInfo,
                authorizationMode = request.authorizationMode
            ),
            publicOrigin = origin ?: defaultPublicOrigin
        )

        return StandardReply(
            data = toReply(result.invitation, result.qrCodeToken)
        )
    }

    @PostMapping("/revoke")
    fun revoke(
        @RequestBody request: RevokeInvitationRequest,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<VisitorInvitationReply> {
        val tenantId = requireNotNull(authenticatedUser.tenantId)
        val personId = requireNotNull(authenticatedUser.personId)
        return StandardReply(
            data = toReply(
                commandHandler.revoke(
                    tenantId,
                    personId,
                    request.invitationId
                )
            )
        )
    }

    @PostMapping("/validate")
    fun validate(
        @RequestBody request: ValidateInvitationRequest,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<VisitorValidationReply> {
        val outcome = commandHandler.validate(
            token = request.token,
            validationId = request.validationId ?: UUID.randomUUID().toString(),
            validatedAt = parseDateTime(request.validatedAt)
        )

        return StandardReply(data = toValidationReply(outcome))
    }

    @PostMapping("/authorize")
    fun authorize(
        @RequestBody request: AuthorizeInvitationRequest,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<VisitorInvitationReply> {
        val tenantId = requireNotNull(authenticatedUser.tenantId)
        val personId = requireNotNull(authenticatedUser.personId)
        return StandardReply(
            data = toReply(
                commandHandler.authorize(
                    tenantId,
                    personId,
                    request.invitationId,
                    request.authorized
                )
            )
        )
    }

    @GetMapping("/pending-authorizations")
    fun findPendingAuthorizations(
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<List<VisitorInvitationReply>> {
        val tenantId = requireNotNull(authenticatedUser.tenantId)
        val personId = requireNotNull(authenticatedUser.personId)
        return StandardReply(
            data = queryHandler
                .findPendingAuthorizations(tenantId, personId)
                .map(::toReply)
        )
    }

    @GetMapping("/public")
    fun findPublic(
        @RequestParam token: String,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<PublicInvitationReply?> {
        val invitation = queryHandler.findPublic(token)
            ?: return StandardReply(data = null)

        return StandardReply(
            data = PublicInvitationReply(
                name = invitation.name,
                visitorType = invitation.visitorType,
                expiresAt = invitation.expiresAt,
                status = invitation.status.name.lowercase()
            )
        )
    }

    @PostMapping("/sync")
    fun sync(
        @RequestBody request: SyncValidationsRequest,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<SyncValidationsReply> {
        val synchronizedIds = mutableListOf<String>()
        val rejectedIds = mutableListOf<String>()

        request.validations.forEach { validation ->
            val outcome = commandHandler.validate(
                validation.token,
                validation.validationId ?: UUID.randomUUID().toString(),
                parseDateTime(validation.validatedAt)
            )

            if (outcome.valid) {
                validation.validationId?.let(synchronizedIds::add)
            } else {
                validation.validationId?.let(rejectedIds::add)
            }
        }

        return StandardReply(
            data = SyncValidationsReply(synchronizedIds, rejectedIds)
        )
    }

    private fun toValidationReply(
        outcome: VisitorValidationOutcome
    ) = VisitorValidationReply(
        valid = outcome.valid,
        message = outcome.message,
        invitation = outcome.invitation?.let(::toReply),
        synchronized = true,
        requiresResidentConfirmation = outcome.requiresResidentConfirmation
    )

    private fun toReply(
        model: br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationModel,
        qrCodeToken: String? = null
    ) = VisitorInvitationReply(
        id = requireNotNull(model.id),
        name = model.name,
        visitorType = model.visitorType,
        additionalInfo = model.additionalInfo,
        authorizationMode = model.authorizationMode.name.lowercase(),
        apartment = model.apartment,
        block = model.block,
        createdAt = model.createdAt,
        expiresAt = model.expiresAt,
        status = model.status.name.lowercase(),
        qrCodeToken = qrCodeToken,
        publicUrl = model.publicUrl,
        residentAuthorized = model.residentAuthorized
    )

    private fun parseDateTime(value: String?): LocalDateTime =
        value?.let {
            runCatching {
                OffsetDateTime.parse(it)
                    .atZoneSameInstant(businessZone)
                    .toLocalDateTime()
            }
                .getOrElse { LocalDateTime.parse(value) }
        } ?: LocalDateTime.now(businessZone)

    private companion object {
        val DASHBOARD_ROLES = setOf("CONCIERGE", "ADMIN")
    }

    private fun toScheduleReply(
        model: br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationModel
    ) = br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor.VisitorScheduleReply(
        id = requireNotNull(model.id),
        name = model.name,
        time = model.expiresAt.format(DateTimeFormatter.ofPattern("HH:mm")),
        type = when (model.visitorType.lowercase()) {
            "prestador" -> "service"
            "delivery" -> "delivery"
            else -> "visitor"
        },
        day = "Hoje",
        apartment = model.apartment,
        block = model.block,
        qrCodeToken = model.publicUrl
            .substringAfter("token=", "")
            .ifBlank { null },
        publicUrl = model.publicUrl,
        accessStatus = if (
            model.status.name == "PENDING" &&
            model.authorizationMode.name == "PREAUTHORIZED"
        ) {
            "preauthorized"
        } else {
            model.status.name.lowercase()
        }
    )
}
