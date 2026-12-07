package br.com.condommus.app.core.domain.ports.input.tenant

import br.com.condommus.app.core.adapters.inbound.dtos.v1.tenant.TenantReply
import br.com.condommus.app.core.domain.entities.account.UserModel

interface TenantUseCase {

    fun create(
        command: TenantRequestCommand,
        authenticatedUser: UserModel
    ): TenantReply

    fun findAll(
        authenticatedUser: UserModel
    ): List<TenantReply>

    fun updateStatus(
        tenantId: String,
        command: TenantStatusCommand,
        authenticatedUser: UserModel
    ): TenantReply
}