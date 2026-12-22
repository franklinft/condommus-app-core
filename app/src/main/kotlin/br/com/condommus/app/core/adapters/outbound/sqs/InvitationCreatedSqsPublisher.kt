package br.com.condommus.app.core.adapters.outbound.sqs

import br.com.condommus.app.core.configs.InvitationCreatedSqsProperties
import br.com.condommus.app.core.domain.events.visitor.InvitationCreatedEvent
import br.com.condommus.app.core.domain.ports.output.visitor.InvitationEventPublisher
import com.fasterxml.jackson.databind.ObjectMapper
import software.amazon.awssdk.services.sqs.SqsClient
import software.amazon.awssdk.services.sqs.model.SendMessageRequest

class InvitationCreatedSqsPublisher(
    private val client: SqsClient,
    private val objectMapper: ObjectMapper,
    private val properties: InvitationCreatedSqsProperties
) : InvitationEventPublisher {
    override fun publishInvitationCreated(event: InvitationCreatedEvent) {
        require(properties.queueUrl.isNotBlank()) {
            "app.sqs.invitation-created.queue-url must be configured when publishing is enabled"
        }

        client.sendMessage(
            SendMessageRequest.builder()
                .queueUrl(properties.queueUrl)
                .messageBody(objectMapper.writeValueAsString(event))
                .build()
        )
    }
}
