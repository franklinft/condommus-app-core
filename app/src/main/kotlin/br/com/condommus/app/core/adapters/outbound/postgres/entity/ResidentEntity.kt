package br.com.condommus.app.core.adapters.outbound.postgres.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "residents")
data class ResidentEntity(
    @Id
    val id: String = java.util.UUID.randomUUID().toString(),

    @Column(name = "tenant_id", nullable = false)
    val tenantId: String,

    @Column(nullable = false, length = 150)
    val name: String,

    @Column(nullable = false, length = 30)
    val apartment: String,

    @Column(nullable = false, length = 255)
    val address: String,

    @Column(length = 100)
    val block: String? = null
)
