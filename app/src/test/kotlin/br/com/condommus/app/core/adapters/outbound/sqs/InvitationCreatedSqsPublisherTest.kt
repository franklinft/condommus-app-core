package br.com.condommus.app.core.adapters.outbound.sqs

import br.com.condommus.app.core.configs.InvitationCreatedSqsProperties
import br.com.condommus.app.core.domain.entities.visitor.VisitorAuthorizationMode
import br.com.condommus.app.core.domain.events.visitor.InvitationCreatedEvent
import com.fasterxml.jackson.databind.ObjectMapper
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import software.amazon.awssdk.services.sqs.SqsClient
import software.amazon.awssdk.services.sqs.model.SendMessageRequest

class InvitationCreatedSqsPublisherTest {
    @Test
    fun `publishes typed invitation event to configured queue`() {
        val client = Mockito.mock(SqsClient::class.java)
        val publisher = InvitationCreatedSqsPublisher(
            client,
            ObjectMapper().findAndRegisterModules(),
            InvitationCreatedSqsProperties(
                enabled = true,
                queueUrl = "https://sqs.us-east-1.amazonaws.com/123/invitations",
                region = "us-east-1"
            )
        )

        publisher.publishInvitationCreated(
            InvitationCreatedEvent(
                tenantId = "tenant-a",
                invitationId = "invitation-a",
                personId = "person-a",
                visitorName = "Visitor",
                visitorType = "GUEST",
                authorizationMode = VisitorAuthorizationMode.PREAUTHORIZED,
                apartment = "101",
                block = "A",
                createdAt = java.time.LocalDateTime.of(2026, 12, 14, 12, 0),
                expiresAt = java.time.LocalDateTime.of(2026, 12, 15, 12, 0)
            )
        )

        val invocation = Mockito.mockingDetails(client).invocations.single()
        assertEquals("sendMessage", invocation.method.name)
        val request = invocation.arguments[0] as SendMessageRequest
        assertEquals(
            "https://sqs.us-east-1.amazonaws.com/123/invitations",
            request.queueUrl()
        )
        assertTrue(request.messageBody().contains("\"tenantId\":\"tenant-a\""))
        assertTrue(request.messageBody().contains("\"eventType\":\"invitation-created\""))
    }
}
