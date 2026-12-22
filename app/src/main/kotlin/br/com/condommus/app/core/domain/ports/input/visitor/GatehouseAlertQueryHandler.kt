package br.com.condommus.app.core.domain.ports.input.visitor

interface GatehouseAlertQueryHandler {
    fun findAlerts(
        tenantId: String,
        limit: Int,
        offset: Int
    ): List<GatehouseAlert>
}
