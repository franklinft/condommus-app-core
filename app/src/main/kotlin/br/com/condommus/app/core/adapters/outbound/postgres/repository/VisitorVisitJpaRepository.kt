package br.com.condommus.app.core.adapters.outbound.postgres.repository

import br.com.condommus.app.core.adapters.outbound.postgres.entity.VisitorVisitEntity
import br.com.condommus.app.core.domain.entities.visitor.VisitorVisitStatus
import org.springframework.data.jpa.repository.JpaRepository

interface VisitorVisitJpaRepository : JpaRepository<VisitorVisitEntity, String> {
    fun findByValidationId(validationId: String): VisitorVisitEntity?
    fun findByIdAndTenantId(id: String, tenantId: String): VisitorVisitEntity?
    fun findAllByTenantIdAndStatusOrderByArrivedAtDesc(
        tenantId: String,
        status: VisitorVisitStatus
    ): List<VisitorVisitEntity>
    fun findTop50ByTenantIdOrderByArrivedAtDesc(
        tenantId: String
    ): List<VisitorVisitEntity>
}
