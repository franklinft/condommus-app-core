package br.com.condommus.app.core.adapters.outbound.postgres.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "global_admins")
data class GlobalAdminEntity(
    @Id
    val id: String? = null,

    @Column(nullable = false, length = 150)
    val name: String = "",

    @Column(nullable = false, length = 255, unique = true)
    val email: String = "",

    @Column(name = "password_hash", nullable = false, length = 255)
    val passwordHash: String = "",

    @Column(nullable = false, length = 32)
    val scope: String = "ADMIN",

    @Column(nullable = false)
    val active: Boolean = true,

    @Column(name = "created_at", nullable = false)
    val createdAt: LocalDateTime? = null
)
