package br.com.condommus.app.core.domain.ports.input.visitor

interface GatehouseAlertCommandHandler {
    fun attend(
        tenantId: String,
        personId: String,
        alertId: String
    ): GatehouseAlert
}
