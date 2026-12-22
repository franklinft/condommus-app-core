package br.com.condommus.app.core.domain.ports.output.visitor

import br.com.condommus.app.core.domain.entities.visitor.VisitorVisitModel

interface VisitorVisitRepository {
    fun save(visit: VisitorVisitModel): VisitorVisitModel
    fun findByValidationId(validationId: String): VisitorVisitModel?
    fun findByIdAndTenantId(id: String, tenantId: String): VisitorVisitModel?
    fun findWaitingByTenantId(tenantId: String): List<VisitorVisitModel>
    fun findRecentByTenantId(
        tenantId: String,
        limit: Int,
        offset: Int
    ): List<VisitorVisitModel>
}
