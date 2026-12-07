package br.com.condommus.app.core.domain.ports.output.resident

import br.com.condommus.app.core.domain.entities.resident.ResidentModel

interface ResidentRepository {
    fun save(resident: ResidentModel): ResidentModel
    fun findById(id: String): ResidentModel?
    fun findAllByTenantId(tenantId: String): List<ResidentModel>
}
