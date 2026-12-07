package br.com.condommus.app.core.adapters.inbound.rest.v1

import br.com.condommus.app.core.adapters.inbound.dtos.v1.account.StandardReply
import br.com.condommus.app.core.adapters.inbound.dtos.v1.packageinfo.PackageReply
import br.com.condommus.app.core.adapters.inbound.dtos.v1.packageinfo.PackageRequest
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.ports.input.packageinfo.PackageRequestCommand
import br.com.condommus.app.core.domain.ports.input.packageinfo.PackageUseCase
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/packages")
class PackageController(
    private val packageUseCase: PackageUseCase
) {
    @GetMapping
    fun findAll(
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<List<PackageReply>> {
        val tenantId = requireNotNull(authenticatedUser.tenantId)

        return StandardReply(
            data = packageUseCase.findAllByTenantId(tenantId).map(::toReply)
        )
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestBody request: PackageRequest,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String
    ): StandardReply<PackageReply> {
        val tenantId = requireNotNull(authenticatedUser.tenantId)

        val packageModel = packageUseCase.create(
            tenantId = tenantId,
            command = PackageRequestCommand(
                residentId = request.residentId,
                recipientName = request.recipientName,
                apartment = request.apartment,
                address = request.address,
                carrier = request.carrier,
                trackingCode = request.trackingCode,
                photoUrl = request.photoUrl
            )
        )

        return StandardReply(data = toReply(packageModel))
    }

    private fun toReply(model: br.com.condommus.app.core.domain.entities.packageinfo.PackageModel) =
        PackageReply(
            id = requireNotNull(model.id),
            residentId = model.residentId,
            recipientName = model.recipientName,
            apartment = model.apartment,
            address = model.address,
            carrier = model.carrier,
            trackingCode = model.trackingCode,
            status = model.status,
            receivedAt = model.receivedAt,
            photoUrl = model.photoUrl
        )
}
