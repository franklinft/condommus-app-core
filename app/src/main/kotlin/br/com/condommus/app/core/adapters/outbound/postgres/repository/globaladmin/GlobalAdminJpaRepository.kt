package br.com.condommus.app.core.adapters.outbound.postgres.repository.globaladmin

import br.com.condommus.app.core.adapters.outbound.postgres.entity.GlobalAdminEntity
import org.springframework.data.jpa.repository.JpaRepository

interface GlobalAdminJpaRepository : JpaRepository<GlobalAdminEntity, String> {
    fun findByEmail(email: String): GlobalAdminEntity?
}
