package br.com.condommus.app.core.adapters.outbound.postgres.entity

import br.com.condommus.app.core.domain.entities.packageinfo.PackageStatus
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "packages")
data class PackageEntity(
    @Id
    val id: String = java.util.UUID.randomUUID().toString(),

    @Column(name = "tenant_id", nullable = false)
    val tenantId: String,

    @Column(name = "resident_id")
    val residentId: String? = null,

    @Column(name = "recipient_name", nullable = false, length = 150)
    val recipientName: String,

    @Column(nullable = false, length = 30)
    val apartment: String,

    @Column(length = 255)
    val address: String? = null,

    @Column(length = 100)
    val carrier: String? = null,

    @Column(name = "tracking_code", length = 150)
    val trackingCode: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    val status: PackageStatus,

    @Column(name = "received_at", nullable = false)
    val receivedAt: LocalDateTime,

    @Column(name = "photo_url", length = 1000)
    val photoUrl: String? = null
)
