package br.com.condommus.app.core.adapters.inbound.dtos.v1.visitor

data class VisitorScheduleReply(
    val id: String,
    val name: String,
    val time: String,
    val type: String,
    val day: String,
    val apartment: String?,
    val block: String?,
    val accessStatus: String,
    val qrCodeToken: String?,
    val publicUrl: String
)
