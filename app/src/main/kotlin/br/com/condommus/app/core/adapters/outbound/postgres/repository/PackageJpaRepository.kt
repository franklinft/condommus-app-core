package br.com.condommus.app.core.adapters.outbound.postgres.repository

import br.com.condommus.app.core.adapters.outbound.postgres.entity.PackageEntity
import org.springframework.data.jpa.repository.JpaRepository

interface PackageJpaRepository : JpaRepository<PackageEntity, String> {
    fun findAllByTenantIdOrderByReceivedAtDesc(tenantId: String): List<PackageEntity>
}
