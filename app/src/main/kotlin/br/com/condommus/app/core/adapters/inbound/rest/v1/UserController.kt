package br.com.condommus.app.core.adapters.inbound.rest.v1

import br.com.condommus.app.core.domain.ports.input.tenant.TenantUseCase
import br.com.condommus.app.core.domain.ports.input.user.UserRequestCommand
import br.com.condommus.app.core.domain.ports.input.user.UserUseCase
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
@RequestMapping("/v1/users")
class UserController(
    private val userUseCase: UserUseCase,
    private val tenantUseCase: TenantUseCase
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Valid @RequestBody request: UserRequestCommand,
        @RequestHeader("Origin", required = true) origin: String,
        @RequestHeader("correlationId", required = true) correlationId: String,
        @RequestHeader("flowId", required = true) flowId: String
    ): Map<String, Any?> {
        val originUri = runCatching { URI.create(origin) }.getOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Origin inválida")
        val originHost = originUri.host
        if (originUri.scheme !in setOf("http", "https") || originHost.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Origin inválida")
        }

        val tenant = tenantUseCase.findByHost(originHost)
            ?: throw ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Tenant não encontrado para o Origin informado"
            )
        val user = userUseCase.create(request, tenant.id)

        return mapOf(
            "personId" to user.personId,
            "accountId" to user.accountId,
            "tenantId" to user.tenantId,
            "email" to user.email,
            "name" to user.name,
            "accountStatus" to user.accountStatus
        )
    }
}
