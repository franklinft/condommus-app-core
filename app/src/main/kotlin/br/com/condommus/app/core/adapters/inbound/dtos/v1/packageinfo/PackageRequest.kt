package br.com.condommus.app.core.adapters.inbound.dtos.v1.packageinfo

data class PackageRequest(
    val residentId: String? = null,
    val recipientName: String,
    val apartment: String,
    val address: String? = null,
    val carrier: String? = null,
    val trackingCode: String? = null,
    val photoUrl: String? = null
)
