package br.com.condommus.app.core.adapters.outbound.postgres.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.time.LocalDateTime

@Entity
@Table(name = "refresh_tokens")
data class RefreshTokenEntity(
    @Id
    val id: String = java.util.UUID.randomUUID().toString(),

    @Column(name = "token_hash", nullable = false, unique = true, length = 128)
    val tokenHash: String,

    @Column(nullable = false, length = 255)
    val email: String,

    @Column(name = "identity_type", nullable = false, length = 32)
    val identityType: String,

    @Column(name = "expires_at", nullable = false)
    val expiresAt: LocalDateTime,

    @Column(name = "created_at", nullable = false)
    val createdAt: LocalDateTime,

    @Column(name = "revoked_at")
    var revokedAt: LocalDateTime? = null,

    @Version
    var version: Long? = null
)
