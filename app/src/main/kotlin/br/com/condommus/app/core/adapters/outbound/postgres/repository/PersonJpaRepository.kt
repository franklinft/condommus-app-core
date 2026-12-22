package br.com.condommus.app.core.adapters.outbound.postgres.repository

import br.com.condommus.app.core.adapters.outbound.postgres.entity.PersonEntity
import org.springframework.data.jpa.repository.JpaRepository

interface PersonJpaRepository : JpaRepository<PersonEntity, String> {
    fun findAllByTenantId(tenantId: String): List<PersonEntity>

    fun deleteByIdAndTenantId(id: String, tenantId: String): Long
}
