package br.com.condommus.app.core.adapters.inbound.rest.v1

import br.com.condommus.app.core.adapters.inbound.dtos.v1.account.StandardReply
import br.com.condommus.app.core.adapters.inbound.dtos.v1.resident.ResidentReply
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.ports.input.resident.ResidentUseCase
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/residents")
class ResidentController(
    private val residentUseCase: ResidentUseCase
) {
    @GetMapping
    fun findAll(
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<List<ResidentReply>> {
        val tenantId = requireNotNull(authenticatedUser.tenantId)

        return StandardReply(
            data = residentUseCase.findAllByTenantId(tenantId).map {
                ResidentReply(
                    id = requireNotNull(it.id),
                    name = it.name,
                    apartment = it.apartment,
                    address = it.address,
                    block = it.block
                )
            }
        )
    }
}
