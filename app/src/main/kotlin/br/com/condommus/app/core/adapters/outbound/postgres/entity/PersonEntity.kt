package br.com.condommus.app.core.adapters.outbound.postgres.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "persons")
data class PersonEntity(
    @Id
    val id: String,

    @Column(name = "tenant_id", nullable = false)
    val tenantId: String,

    @Column(nullable = false, length = 150)
    val name: String
)
