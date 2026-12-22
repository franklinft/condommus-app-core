package br.com.condommus.app.core.adapters.inbound.rest.v1

import br.com.condommus.app.core.adapters.inbound.dtos.v1.user.UserReply
import br.com.condommus.app.core.adapters.outbound.postgres.repository.AccountRepository
import br.com.condommus.app.core.configs.Constants.KEY_ALL
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.entities.account.UserPermissions
import br.com.condommus.app.core.domain.ports.input.user.UserRequestCommand
import br.com.condommus.app.core.domain.ports.input.user.UserStatusCommand
import br.com.condommus.app.core.domain.ports.input.user.UserUpdateCommand
import br.com.condommus.app.core.domain.ports.input.user.UserUseCase
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/v1/tenants/{tenantId}/users")
class TenantUserController(
    private val userUseCase: UserUseCase,
    private val accountRepository: AccountRepository
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @PathVariable tenantId: String,
        @Valid @RequestBody request: UserRequestCommand,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId", required = true) correlationId: String,
        @RequestHeader("flowId", required = true) flowId: String
    ): UserReply {
        requireTenantAccess(tenantId, authenticatedUser)
        requireUserManagementAccess(authenticatedUser)
        requireRoleCreationAccess(authenticatedUser, request.role)

        return toReply(
            userUseCase.createWithRole(request, tenantId, request.role)
        )
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    fun findAll(
        @PathVariable tenantId: String,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId", required = true) correlationId: String,
        @RequestHeader("flowId", required = true) flowId: String
    ): List<UserReply> {
        requireTenantAccess(tenantId, authenticatedUser)
        requireUserManagementAccess(authenticatedUser)

        val targetAccountId = accountRepository.getList(tenantId).singleOrNull()?.id
        if (
            targetAccountId == null ||
            (
                authenticatedUser.accountId != targetAccountId &&
                    !UserPermissions.forRole(authenticatedUser.role)
                        .contains(KEY_ALL)
            )
        ) {
            throw ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuário não pertence à account informada"
            )
        }

        return userUseCase.findAllByTenantId(tenantId).map(::toReply)
    }

    @GetMapping("/{personId}")
    @ResponseStatus(HttpStatus.OK)
    fun findByPersonId(
        @PathVariable tenantId: String,
        @PathVariable personId: String,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId", required = true) correlationId: String,
        @RequestHeader("flowId", required = true) flowId: String
    ): UserReply {
        requireTenantAccess(tenantId, authenticatedUser)
        requireUserManagementAccess(authenticatedUser)

        val user = userUseCase.findByTenantIdAndPersonId(
            tenantId,
            personId,
            authenticatedUser
        )
            ?: throw ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuário não encontrado"
            )

        return toReply(user)
    }

    @PutMapping("/{personId}/status")
    fun updateStatus(
        @PathVariable tenantId: String,
        @PathVariable personId: String,
        @Valid @RequestBody request: UserStatusCommand,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId", required = true) correlationId: String,
        @RequestHeader("flowId", required = true) flowId: String
    ): UserReply {
        requireTenantAccess(tenantId, authenticatedUser)
        requireUserManagementAccess(authenticatedUser)
        return toReply(
            userUseCase.updateStatus(
                tenantId,
                personId,
                requireNotNull(request.active),
                authenticatedUser
            )
        )
    }

    @PutMapping("/{personId}")
    fun update(
        @PathVariable tenantId: String,
        @PathVariable personId: String,
        @Valid @RequestBody request: UserUpdateCommand,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId", required = true) correlationId: String,
        @RequestHeader("flowId", required = true) flowId: String
    ): UserReply {
        requireTenantAccess(tenantId, authenticatedUser)
        requireUserManagementAccess(authenticatedUser)
        return toReply(
            userUseCase.update(tenantId, personId, request, authenticatedUser)
        )
    }

    @DeleteMapping("/{personId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @PathVariable tenantId: String,
        @PathVariable personId: String,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId", required = true) correlationId: String,
        @RequestHeader("flowId", required = true) flowId: String
    ) {
        requireTenantAccess(tenantId, authenticatedUser)
        requireUserManagementAccess(authenticatedUser)
        userUseCase.delete(tenantId, personId, authenticatedUser)
    }

    private fun toReply(user: UserModel) = UserReply(
        personId = user.personId,
        accountId = user.accountId,
        tenantId = user.tenantId,
        email = user.email,
        name = user.name,
        role = user.role,
        permissions = UserPermissions.forRole(user.role),
        accountStatus = user.accountStatus,
        active = user.active
    )

    private fun requireTenantAccess(
        tenantId: String,
        authenticatedUser: UserModel
    ) {
        if (
            authenticatedUser.tenantId != null &&
            authenticatedUser.tenantId != tenantId
        ) {
            throw ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuário não pode acessar outro tenant"
            )
        }
    }

    private fun requireUserManagementAccess(user: UserModel) {
        if (
            !user.role.equals("ADMIN", ignoreCase = true) &&
            !user.role.equals("SINDICO", ignoreCase = true)
        ) {
            throw ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuário não possui permissão para gerenciar usuários"
            )
        }
    }

    private fun requireRoleCreationAccess(user: UserModel, role: String) {
        val normalizedRole = role.trim().uppercase()
        val allowedRoles = if (user.role.equals("ADMIN", ignoreCase = true)) {
            setOf("SINDICO")
        } else {
            setOf("PORTEIRO", "ZELADOR")
        }

        if (normalizedRole !in allowedRoles) {
            throw ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuário não pode cadastrar o perfil informado"
            )
        }
    }
}
