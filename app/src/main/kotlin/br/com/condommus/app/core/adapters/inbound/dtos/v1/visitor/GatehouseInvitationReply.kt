package br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor

import java.time.LocalDateTime

data class GatehouseInvitationReply(
    val id: String,
    val visitorName: String,
    val visitorType: String,
    val authorizationMode: String,
    val apartment: String,
    val block: String?,
    val createdAt: LocalDateTime,
    val expiresAt: LocalDateTime
)
