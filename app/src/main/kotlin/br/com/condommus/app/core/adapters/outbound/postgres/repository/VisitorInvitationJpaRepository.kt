package br.com.condommus.app.core.adapters.outbound.postgres.repository

import br.com.condommus.app.core.adapters.outbound.postgres.entity.VisitorInvitationEntity
import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationStatus
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.JpaRepository
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.Lock

interface VisitorInvitationJpaRepository :
    JpaRepository<VisitorInvitationEntity, String> {
    fun findByQrCodeTokenHash(qrCodeTokenHash: String): VisitorInvitationEntity?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
        "select i from VisitorInvitationEntity i " +
            "where i.qrCodeTokenHash = :qrCodeTokenHash"
    )
    fun findByQrCodeTokenHashForUpdate(
        qrCodeTokenHash: String
    ): VisitorInvitationEntity?

    @Query(
        """
        select i.name as name,
               i.visitorType as visitorType,
               i.expiresAt as expiresAt,
               i.status as status
        from VisitorInvitationEntity i
        where i.qrCodeTokenHash = :qrCodeTokenHash
        """
    )
    fun findPublicByQrCodeTokenHash(
        qrCodeTokenHash: String
    ): PublicInvitationProjection?
    fun findAllByTenantIdAndPersonId(
        tenantId: String,
        personId: String
    ): List<VisitorInvitationEntity>
    fun findAllByTenantIdOrderByExpiresAtAsc(
        tenantId: String
    ): List<VisitorInvitationEntity>
    fun findAllByTenantIdAndPersonIdAndStatus(
        tenantId: String,
        personId: String,
        status: VisitorInvitationStatus
    ): List<VisitorInvitationEntity>
    fun findAllByTenantIdAndStatusOrderByCreatedAtDesc(
        tenantId: String,
        status: VisitorInvitationStatus
    ): List<VisitorInvitationEntity>
}

interface PublicInvitationProjection {
    val name: String
    val visitorType: String
    val expiresAt: java.time.LocalDateTime
    val status: VisitorInvitationStatus
}
