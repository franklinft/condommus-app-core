package br.com.condommus.app.core.usecases

import br.com.condommus.app.core.domain.entities.visitor.VisitorAuthorizationMode
import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationModel
import br.com.condommus.app.core.domain.entities.visitor.VisitorInvitationStatus
import br.com.condommus.app.core.domain.entities.visitor.VisitorVisitModel
import br.com.condommus.app.core.domain.entities.resident.ResidentModel
import br.com.condommus.app.core.domain.events.visitor.InvitationCreatedEvent
import br.com.condommus.app.core.domain.ports.input.visitor.CreateVisitorInvitationCommand
import br.com.condommus.app.core.domain.ports.input.visitor.PublicVisitorInvitationView
import br.com.condommus.app.core.domain.ports.output.resident.ResidentRepository
import br.com.condommus.app.core.domain.ports.output.visitor.VisitorInvitationRepository
import br.com.condommus.app.core.domain.ports.output.visitor.VisitorVisitRepository
import br.com.condommus.app.core.domain.ports.output.visitor.InvitationEventPublisher
import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import org.mockito.Mockito

class VisitorInvitationCommandHandlerImplTest {
    @Test
    fun `creates invitation without a visit and publishes a tenant-scoped event`() {
        val invitations = RecordingInvitationRepository(invitation())
        val residents = object : ResidentRepository {
            override fun findAllByTenantId(tenantId: String) = emptyList<ResidentModel>()
            override fun save(resident: ResidentModel): ResidentModel = resident
            override fun findById(id: String): ResidentModel? = null
        }
        val visits = RecordingVisitRepository()
        val stream = Mockito.mock(GatehouseAlertStream::class.java)
        val publisher = Mockito.mock(InvitationEventPublisher::class.java)

        val handler = VisitorInvitationCommandHandlerImpl(
            invitations,
            residents,
            visits,
            stream,
            publisher
        )

        handler.create(
            "tenant-a",
            "person-a",
            CreateVisitorInvitationCommand(
                "Visitor",
                "GUEST",
                null,
                VisitorAuthorizationMode.PREAUTHORIZED
            ),
            "https://example.test"
        )

        assertEquals(0, visits.saved.size)
        val invocation = Mockito.mockingDetails(publisher).invocations.single()
        assertEquals("publishInvitationCreated", invocation.method.name)
        val event = invocation.arguments[0] as InvitationCreatedEvent
        assertEquals("invitation-created", event.eventType)
        assertEquals("tenant-a", event.tenantId)
        assertEquals("invitation-a", event.invitationId)
    }

    @Test
    fun `validation updates the invitation visit instead of creating a duplicate`() {
        val invitation = invitation()
        val invitations = RecordingInvitationRepository(invitation)
        val residents = object : ResidentRepository {
            override fun findAllByTenantId(tenantId: String) = emptyList<ResidentModel>()
            override fun save(resident: ResidentModel): ResidentModel = resident
            override fun findById(id: String): ResidentModel? = null
        }
        val stream = Mockito.mock(GatehouseAlertStream::class.java)
        val publisher = Mockito.mock(InvitationEventPublisher::class.java)
        val existingVisit = VisitorVisitModel(
            id = "visit-a",
            tenantId = "tenant-a",
            invitationId = "invitation-a",
            validationId = "invitation-created:invitation-a",
            visitorName = invitation.name,
            visitorType = invitation.visitorType,
            authorizationMode = invitation.authorizationMode,
            apartment = invitation.apartment,
            block = invitation.block,
            arrivedAt = invitation.createdAt,
            invitationStatus = VisitorInvitationStatus.PENDING
        )

        val visits = RecordingVisitRepository(existingVisit)

        val handler = VisitorInvitationCommandHandlerImpl(
            invitations,
            residents,
            visits,
            stream,
            publisher
        )

        handler.validate(
            "token",
            "validation-a",
            LocalDateTime.of(2026, 12, 14, 12, 0)
        )

        assertEquals(1, visits.saved.size)
        assertEquals("validation-a", visits.saved.single().validationId)
        assertEquals(VisitorInvitationStatus.VALIDATED, visits.saved.single().invitationStatus)
    }

    private fun invitation() = VisitorInvitationModel(
        id = "invitation-a",
        tenantId = "tenant-a",
        personId = "person-a",
        residentId = null,
        name = "Visitor",
        visitorType = "GUEST",
        authorizationMode = VisitorAuthorizationMode.PREAUTHORIZED,
        apartment = "101",
        createdAt = LocalDateTime.of(2026, 12, 14, 11, 0),
        expiresAt = LocalDateTime.of(2026, 12, 15, 11, 0),
        status = VisitorInvitationStatus.PENDING,
        qrCodeTokenHash = "hash",
        publicUrl = "https://example.test/visitor-access?token=token",
        residentAuthorized = true
    )

    private class RecordingInvitationRepository(
        private val stored: VisitorInvitationModel
    ) : VisitorInvitationRepository {
        override fun save(invitation: VisitorInvitationModel): VisitorInvitationModel =
            invitation.copy(id = stored.id)

        override fun findById(id: String) = stored.takeIf { it.id == id }
        override fun findByTokenHash(tokenHash: String) = stored
        override fun findByTokenHashForUpdate(tokenHash: String) = stored
        override fun findPublicByTokenHash(tokenHash: String): PublicVisitorInvitationView? = null
        override fun findAllByTenantIdAndPersonId(
            tenantId: String,
            personId: String
        ) = emptyList<VisitorInvitationModel>()
        override fun findAllByTenantId(tenantId: String) = emptyList<VisitorInvitationModel>()
        override fun findPendingAuthorizations(
            tenantId: String,
            personId: String
        ) = emptyList<VisitorInvitationModel>()
        override fun findPendingByTenantId(tenantId: String) =
            emptyList<VisitorInvitationModel>()
    }

    private class RecordingVisitRepository(
        private val existing: VisitorVisitModel? = null
    ) : VisitorVisitRepository {
        val saved = mutableListOf<VisitorVisitModel>()

        override fun save(visit: VisitorVisitModel): VisitorVisitModel {
            saved += visit
            return visit
        }

        override fun findByValidationId(validationId: String) = null
        override fun findByIdAndTenantId(id: String, tenantId: String) = null
        override fun findWaitingByTenantId(tenantId: String) = emptyList<VisitorVisitModel>()
        override fun findRecentByTenantId(
            tenantId: String,
            limit: Int,
            offset: Int
        ) =
            emptyList<VisitorVisitModel>()
    }
}
