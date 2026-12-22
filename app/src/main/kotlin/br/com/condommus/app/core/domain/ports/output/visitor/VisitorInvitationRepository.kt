package br.com.condommus.app.core.domain.ports.output.visitor

import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationModel
import br.com.condommus.app.core.domain.ports.input.visitor.PublicVisitorInvitationView

interface VisitorInvitationRepository {
    fun save(invitation: VisitorInvitationModel): VisitorInvitationModel
    fun findById(id: String): VisitorInvitationModel?
    fun findByTokenHash(tokenHash: String): VisitorInvitationModel?
    fun findByTokenHashForUpdate(tokenHash: String): VisitorInvitationModel?
    fun findPublicByTokenHash(tokenHash: String): PublicVisitorInvitationView?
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
}
