package br.com.condommus.app.core.adapters.inbound.rest.v1

import br.com.condommus.app.core.adapters.inbound.dtos.v1.tenant.TenantReply
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.ports.input.tenant.TenantRequestCommand
import br.com.condommus.app.core.domain.ports.input.tenant.TenantStatusCommand
import br.com.condommus.app.core.domain.ports.input.tenant.TenantUseCase
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.security.core.annotation.AuthenticationPrincipal

@RestController
@RequestMapping("/v1/tenants")
class TenantController(
    private val tenantUseCase: TenantUseCase
) {
    private val logger = LoggerFactory.getLogger(TenantController::class.java)

    @GetMapping
    fun findAll(
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId", required = true) correlationId: String,
        @RequestHeader("flowId", required = true) flowId: String
    ): List<TenantReply> {
        logger.info(
            "Received request to list tenants - correlationId: {}, flowId: {}",
            correlationId,
            flowId
        )
        return tenantUseCase.findAll(authenticatedUser)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Valid @RequestBody request: TenantRequestCommand,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId", required = true) correlationId: String,
        @RequestHeader("flowId", required = true) flowId: String
    ): TenantReply {
        logger.info(
            "Received request to create tenant - correlationId: {}, flowId: {}",
            correlationId,
            flowId
        )
        return tenantUseCase.create(request, authenticatedUser)
    }

    @PutMapping("/status")
    fun updateStatus(
        @Valid @RequestBody request: TenantStatusCommand,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("tenantId", required = true) tenantId: String,
        @RequestHeader("correlationId", required = true) correlationId: String,
        @RequestHeader("flowId", required = true) flowId: String
    ): TenantReply {
        logger.info(
            "Received request to update tenant status - tenantId: {}, correlationId: {}, flowId: {}",
            tenantId,
            correlationId,
            flowId
        )
        return tenantUseCase.updateStatus(tenantId, request, authenticatedUser)
    }
}
