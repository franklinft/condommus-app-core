package br.com.condommus.app.core.adapters.outbound.postgres.repository

import br.com.condommus.app.core.adapters.outbound.postgres.entity.RefreshTokenEntity
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface RefreshTokenJpaRepository :
    JpaRepository<RefreshTokenEntity, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
        "select token from RefreshTokenEntity token " +
            "where token.tokenHash = :tokenHash"
    )
    fun findByTokenHashForUpdate(
        @Param("tokenHash") tokenHash: String
    ): RefreshTokenEntity?
}
