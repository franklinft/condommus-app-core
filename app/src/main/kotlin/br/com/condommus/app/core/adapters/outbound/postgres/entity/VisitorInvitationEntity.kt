package br.com.condommus.app.core.adapters.outbound.postgres.entity

import br.com.condommus.app.core.domain.entities.visitor.VisitorAuthorizationMode
import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationStatus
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
@Table(name = "visitor_invitations")
data class VisitorInvitationEntity(
    @Id
    val id: String = java.util.UUID.randomUUID().toString(),

    @Column(name = "tenant_id", nullable = false)
    val tenantId: String,

    @Column(name = "person_id", nullable = false)
    val personId: String,

    @Column(name = "resident_id")
    val residentId: String? = null,

    @Column(name = "visitor_name", nullable = false, length = 150)
    val name: String,

    @Column(name = "visitor_type", nullable = false, length = 50)
    val visitorType: String,

    @Column(name = "additional_info", length = 500)
    val additionalInfo: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "authorization_mode", nullable = false, length = 30)
    val authorizationMode: VisitorAuthorizationMode,

    @Column(nullable = false, length = 30)
    val apartment: String,

    @Column(length = 100)
    val block: String? = null,

    @Column(name = "created_at", nullable = false)
    val createdAt: LocalDateTime,

    @Column(name = "expires_at", nullable = false)
    val expiresAt: LocalDateTime,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    val status: VisitorInvitationStatus,

    @Column(name = "qr_code_token_hash", nullable = false, unique = true, length = 128)
    val qrCodeTokenHash: String,

    @Column(name = "public_url", nullable = false, length = 500)
    val publicUrl: String,

    @Column(name = "resident_authorized")
    val residentAuthorized: Boolean? = null,

    @Column(name = "arrival_requested_at")
    val arrivalRequestedAt: LocalDateTime? = null,

    @Column(name = "authorized_at")
    val authorizedAt: LocalDateTime? = null,

    @Column(name = "validated_at")
    val validatedAt: LocalDateTime? = null
)
