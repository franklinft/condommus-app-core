package br.com.condommus.app.core.adapters.outbound.postgres.entity

import br.com.condommus.app.core.domain.entities.visitor.VisitorAuthorizationMode
import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationStatus
import br.com.condommus.app.core.domain.entities.visitor.VisitorVisitStatus
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "visitor_visits")
data class VisitorVisitEntity(
    @Id
    val id: String = java.util.UUID.randomUUID().toString(),

    @Column(name = "tenant_id", nullable = false)
    val tenantId: String,

    @Column(name = "invitation_id", nullable = false)
    val invitationId: String,

    @Column(name = "validation_id", nullable = false, unique = true)
    val validationId: String,

    @Column(name = "visitor_name", nullable = false, length = 150)
    val visitorName: String,

    @Column(name = "visitor_type", nullable = false, length = 50)
    val visitorType: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "authorization_mode", nullable = false, length = 30)
    val authorizationMode: VisitorAuthorizationMode,

    @Column(nullable = false, length = 30)
    val apartment: String,

    @Column(length = 100)
    val block: String? = null,

    @Column(name = "arrived_at", nullable = false)
    val arrivedAt: LocalDateTime,

    @Enumerated(EnumType.STRING)
    @Column(name = "invitation_status", nullable = false, length = 30)
    val invitationStatus: VisitorInvitationStatus,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    val status: VisitorVisitStatus,

    @Column(name = "attended_at")
    val attendedAt: LocalDateTime? = null,

    @Column(name = "attended_by_person_id")
    val attendedByPersonId: String? = null
)
