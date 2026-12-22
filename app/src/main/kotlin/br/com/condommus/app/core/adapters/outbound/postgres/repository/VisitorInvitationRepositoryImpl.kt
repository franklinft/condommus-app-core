package br.com.condommus.app.core.adapters.outbound.postgres.repository

import br.com.condommus.app.core.adapters.outbound.postgres.entity.VisitorInvitationEntity
import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationModel
import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationStatus
import br.com.condommus.app.core.domain.ports.input.visitor.PublicVisitorInvitationView
import br.com.condommus.app.core.domain.ports.output.visitor.VisitorInvitationRepository
import org.springframework.stereotype.Repository

@Repository
class VisitorInvitationRepositoryImpl(
    private val repository: VisitorInvitationJpaRepository
) : VisitorInvitationRepository {
    override fun save(
        invitation: VisitorInvitationModel
    ): VisitorInvitationModel =
        repository.save(
            VisitorInvitationEntity(
                id = invitation.id ?: java.util.UUID.randomUUID().toString(),
                tenantId = invitation.tenantId,
                personId = invitation.personId,
                residentId = invitation.residentId,
                name = invitation.name,
                visitorType = invitation.visitorType,
                additionalInfo = invitation.additionalInfo,
                authorizationMode = invitation.authorizationMode,
                apartment = invitation.apartment,
                block = invitation.block,
                createdAt = invitation.createdAt,
                expiresAt = invitation.expiresAt,
                status = invitation.status,
                qrCodeTokenHash = invitation.qrCodeTokenHash,
                publicUrl = invitation.publicUrl,
                residentAuthorized = invitation.residentAuthorized,
                arrivalRequestedAt = invitation.arrivalRequestedAt,
                authorizedAt = invitation.authorizedAt,
                validatedAt = invitation.validatedAt
            )
        ).toModel()

    override fun findById(id: String): VisitorInvitationModel? =
        repository.findById(id).orElse(null)?.toModel()

    override fun findByTokenHash(tokenHash: String): VisitorInvitationModel? =
        repository.findByQrCodeTokenHash(tokenHash)?.toModel()

    override fun findByTokenHashForUpdate(
        tokenHash: String
    ): VisitorInvitationModel? =
        repository.findByQrCodeTokenHashForUpdate(tokenHash)?.toModel()

    override fun findPublicByTokenHash(
        tokenHash: String
    ): PublicVisitorInvitationView? =
        repository.findPublicByQrCodeTokenHash(tokenHash)?.let {
            PublicVisitorInvitationView(
                name = it.name,
                visitorType = it.visitorType,
                expiresAt = it.expiresAt,
                status = it.status
            )
        }

    override fun findAllByTenantIdAndPersonId(
        tenantId: String,
        personId: String
    ): List<VisitorInvitationModel> =
        repository.findAllByTenantIdAndPersonId(tenantId, personId)
            .map { it.toModel() }

    override fun findAllByTenantId(
        tenantId: String
    ): List<VisitorInvitationModel> =
        repository.findAllByTenantIdOrderByExpiresAtAsc(tenantId)
            .map { it.toModel() }

    override fun findPendingAuthorizations(
        tenantId: String,
        personId: String
    ): List<VisitorInvitationModel> =
        repository.findAllByTenantIdAndPersonIdAndStatus(
            tenantId,
            personId,
            VisitorInvitationStatus.AWAITING_CONFIRMATION
        ).map { it.toModel() }

    override fun findPendingByTenantId(
        tenantId: String
    ): List<VisitorInvitationModel> =
        repository.findAllByTenantIdAndStatusOrderByCreatedAtDesc(
            tenantId,
            VisitorInvitationStatus.PENDING
        ).map { it.toModel() }

    private fun VisitorInvitationEntity.toModel() =
        VisitorInvitationModel(
            id = id,
            tenantId = tenantId,
            personId = personId,
            residentId = residentId,
            name = name,
            visitorType = visitorType,
            additionalInfo = additionalInfo,
            authorizationMode = authorizationMode,
            apartment = apartment,
            block = block,
            createdAt = createdAt,
            expiresAt = expiresAt,
            status = status,
            qrCodeTokenHash = qrCodeTokenHash,
            publicUrl = publicUrl,
            residentAuthorized = residentAuthorized,
            arrivalRequestedAt = arrivalRequestedAt,
            authorizedAt = authorizedAt,
            validatedAt = validatedAt
        )
}
