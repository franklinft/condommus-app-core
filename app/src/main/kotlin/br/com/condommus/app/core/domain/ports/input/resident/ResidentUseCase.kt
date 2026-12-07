package br.com.condommus.app.core.domain.ports.input.resident

import br.com.condommus.app.core.domain.entities.resident.ResidentModel

interface ResidentUseCase {
    fun findAllByTenantId(tenantId: String): List<ResidentModel>
}
