package br.com.condommus.app.core.adapters.inbound.rest.v1

import br.com.condommus.app.core.adapters.inbound.dtos.v1.account.StandardReply
import br.com.condommus.app.core.adapters.inbound.dtos.v1.resident.ResidentRequest
import br.com.condommus.app.core.adapters.inbound.dtos.v1.resident.ResidentReply
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.ports.input.resident.ResidentRequestCommand
import br.com.condommus.app.core.domain.ports.input.resident.ResidentUseCase
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/residents")
class ResidentController(
    private val residentUseCase: ResidentUseCase
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Valid @RequestBody request: ResidentRequest,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<ResidentReply> {
        val tenantId = requireNotNull(authenticatedUser.tenantId)
        val resident = residentUseCase.create(
            tenantId = tenantId,
            command = ResidentRequestCommand(
                name = request.name,
                apartment = request.apartment,
                address = request.address,
                block = request.block
            )
        )

        return StandardReply(data = resident.toReply())
    }

    @GetMapping
    fun findAll(
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<List<ResidentReply>> {
        val tenantId = requireNotNull(authenticatedUser.tenantId)

        return StandardReply(
            data = residentUseCase.findAllByTenantId(tenantId).map { it.toReply() }
        )
    }

    private fun br.com.condommus.app.core.domain.entities.resident.ResidentModel.toReply() =
        ResidentReply(
            id = requireNotNull(id),
            name = name,
            apartment = apartment,
            address = address,
            block = block
        )
}
