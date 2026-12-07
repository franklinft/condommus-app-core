package br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor

import java.time.LocalDateTime

data class GatehouseAlertReply(
    val id: String,
    val invitationId: String,
    val visitorName: String,
    val visitorType: String,
    val authorizationMode: String,
    val apartment: String,
    val block: String?,
    val arrivedAt: LocalDateTime,
    val invitationStatus: String,
    val status: String,
    val attendedAt: LocalDateTime?
)

data class AttendGatehouseAlertRequest(
    val alertId: String
)
