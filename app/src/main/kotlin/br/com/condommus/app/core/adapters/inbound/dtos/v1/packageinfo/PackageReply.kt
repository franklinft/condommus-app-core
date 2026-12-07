package br.com.condommus.app.core.adapters.inbound.dtos.v1.packageinfo

import br.com.condommus.app.core.domain.entities.packageinfo.PackageStatus
import java.time.LocalDateTime

data class PackageReply(
    val id: String,
    val residentId: String?,
    val recipientName: String,
    val apartment: String,
    val address: String?,
    val carrier: String?,
    val trackingCode: String?,
    val status: PackageStatus,
    val receivedAt: LocalDateTime,
    val photoUrl: String?
)
