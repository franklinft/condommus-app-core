package br.com.condommus.app.core.domain.ports.input.resident

import br.com.condommus.app.core.domain.entities.resident.ResidentModel

interface ResidentUseCase {
    fun create(tenantId: String, command: ResidentRequestCommand): ResidentModel

    fun findAllByTenantId(tenantId: String): List<ResidentModel>
}
