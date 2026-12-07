package br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor

import java.time.LocalDateTime

data class PublicInvitationReply(
    val name: String,
    val visitorType: String,
    val expiresAt: LocalDateTime,
    val status: String
)
