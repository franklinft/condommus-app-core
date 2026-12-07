package br.com.condommus.app.core.domain.entities.packageinfo

import java.time.LocalDateTime

data class PackageModel(
    val id: String? = null,
    val tenantId: String,
    val residentId: String? = null,
    val recipientName: String,
    val apartment: String,
    val address: String? = null,
    val carrier: String? = null,
    val trackingCode: String? = null,
    val status: PackageStatus = PackageStatus.NOTIFIED,
    val receivedAt: LocalDateTime,
    val photoUrl: String? = null
)
