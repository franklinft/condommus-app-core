package br.com.condommus.app.core.domain.ports.input.visitor

import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationModel

interface VisitorInvitationQueryHandler {
    fun findAllByTenantIdAndPersonId(
        tenantId: String,
        personId: String
    ): List<VisitorInvitationModel>

    fun findAllByTenantId(tenantId: String): List<VisitorInvitationModel>

    fun findPendingAuthorizations(
        tenantId: String,
        personId: String
    ): List<VisitorInvitationModel>

    fun findPendingByTenantId(tenantId: String): List<VisitorInvitationModel>

    fun findPublic(token: String): PublicVisitorInvitationView?
}
