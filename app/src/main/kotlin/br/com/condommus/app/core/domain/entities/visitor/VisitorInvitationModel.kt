package br.com.condommus.app.core.domain.entities.visitor

import java.time.LocalDateTime

data class VisitorInvitationModel(
    val id: String? = null,
    val tenantId: String,
    val personId: String,
    val residentId: String?,
    val name: String,
    val visitorType: String,
    val additionalInfo: String? = null,
    val authorizationMode: VisitorAuthorizationMode,
    val apartment: String,
    val block: String? = null,
    val createdAt: LocalDateTime,
    val expiresAt: LocalDateTime,
    val status: VisitorInvitationStatus,
    val qrCodeTokenHash: String,
    val publicUrl: String,
    val residentAuthorized: Boolean? = null,
    val arrivalRequestedAt: LocalDateTime? = null,
    val authorizedAt: LocalDateTime? = null,
    val validatedAt: LocalDateTime? = null
)
