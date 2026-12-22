package br.com.condommus.app.core.usecases

import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationModel
import br.com.condommus.app.core.domain.ports.input.visitor.VisitorInvitationQueryHandler
import br.com.condommus.app.core.domain.ports.input.visitor.PublicVisitorInvitationView
import br.com.condommus.app.core.domain.ports.output.visitor.VisitorInvitationRepository
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

@Service
class VisitorInvitationQueryHandlerImpl(
    private val invitationRepository: VisitorInvitationRepository
) : VisitorInvitationQueryHandler {
    override fun findAllByTenantIdAndPersonId(
        tenantId: String,
        personId: String
    ): List<VisitorInvitationModel> =
        invitationRepository.findAllByTenantIdAndPersonId(tenantId, personId)

    override fun findAllByTenantId(
        tenantId: String
    ): List<VisitorInvitationModel> =
        invitationRepository.findAllByTenantId(tenantId)

    override fun findPendingAuthorizations(
        tenantId: String,
        personId: String
    ): List<VisitorInvitationModel> =
        invitationRepository.findPendingAuthorizations(tenantId, personId)

    override fun findPendingByTenantId(
        tenantId: String
    ): List<VisitorInvitationModel> =
        invitationRepository.findPendingByTenantId(tenantId)

    override fun findPublic(token: String): PublicVisitorInvitationView? =
        invitationRepository.findPublicByTokenHash(hash(token))

    private fun hash(value: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
