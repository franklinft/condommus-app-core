package br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor

import java.time.LocalDateTime

data class VisitorInvitationReply(
    val id: String,
    val name: String,
    val visitorType: String,
    val additionalInfo: String?,
    val authorizationMode: String,
    val apartment: String?,
    val block: String?,
    val createdAt: LocalDateTime,
    val expiresAt: LocalDateTime,
    val status: String,
    val qrCodeToken: String? = null,
    val publicUrl: String,
    val residentAuthorized: Boolean? = null
)
