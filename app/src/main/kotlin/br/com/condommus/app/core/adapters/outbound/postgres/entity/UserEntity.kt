package br.com.condommus.app.core.adapters.outbound.postgres.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "users")
data class UserEntity(

    @Id
    val id: String? = null,

    @Column(name = "person_id", nullable = false)
    val personId: String? = null,

    @Column(nullable = false, length = 255, unique = true)
    val email: String = "",

    @Column(name = "password_hash", nullable = false, length = 255)
    val passwordHash: String = "",

    @Column(nullable = false, length = 50, columnDefinition = "varchar(50) default 'RESIDENT'")
    val role: String = "RESIDENT",

    @Column(nullable = false)
    val active: Boolean = true,

    @Column(name = "created_at")
    val createdAt: LocalDateTime? = null

)