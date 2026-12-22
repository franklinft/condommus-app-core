package br.com.condommus.app.core.domain.ports.output.tenant

import br.com.condommus.app.core.domain.entities.tenant.TenantModel

interface TenantRepository {

    fun save(
        tenant: TenantModel
    ): TenantModel

    fun findById(
        id: String
    ): TenantModel?

    fun findByHost(
        host: String
    ): TenantModel?

    fun findAll(): List<TenantModel>
}