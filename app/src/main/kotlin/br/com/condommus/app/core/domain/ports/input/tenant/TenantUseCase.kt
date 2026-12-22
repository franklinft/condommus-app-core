package br.com.condommus.app.core.domain.ports.input.tenant

import br.com.condommus.app.core.adapters.inbound.dtos.v1.tenant.TenantReply
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.entities.tenant.TenantModel

interface TenantUseCase {

    fun create(
        command: TenantRequestCommand,
        authenticatedUser: UserModel
    ): TenantReply

    fun findAll(
        authenticatedUser: UserModel
    ): List<TenantReply>

    fun findByHost(host: String): TenantModel?

    fun updateStatus(
        tenantId: String,
        command: TenantStatusCommand,
        authenticatedUser: UserModel
    ): TenantReply
}