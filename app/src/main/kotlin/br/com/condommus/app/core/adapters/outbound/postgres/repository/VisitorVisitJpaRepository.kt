package br.com.condommus.app.core.adapters.outbound.postgres.repository

import br.com.condommus.app.core.adapters.outbound.postgres.entity.VisitorVisitEntity
import br.com.condommus.app.core.domain.entities.visitor.VisitorVisitStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface VisitorVisitJpaRepository : JpaRepository<VisitorVisitEntity, String> {
    fun findByValidationId(validationId: String): VisitorVisitEntity?
    fun findByIdAndTenantId(id: String, tenantId: String): VisitorVisitEntity?
    fun findAllByTenantIdAndStatusOrderByArrivedAtDesc(
        tenantId: String,
        status: VisitorVisitStatus
    ): List<VisitorVisitEntity>
    @Query(
        value = """
            select *
            from visitor_visits
            where tenant_id = :tenantId
            order by arrived_at desc
            limit :limit offset :offset
        """,
        nativeQuery = true
    )
    fun findRecentByTenantId(
        tenantId: String,
        limit: Int,
        offset: Int
    ): List<VisitorVisitEntity>
}
