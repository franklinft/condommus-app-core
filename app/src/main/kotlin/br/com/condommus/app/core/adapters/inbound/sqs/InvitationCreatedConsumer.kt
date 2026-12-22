package br.com.condommus.app.core.adapters.inbound.sqs

import br.com.condommus.app.core.usecases.GatehouseAlertStream
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import software.amazon.awssdk.services.sqs.SqsClient
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest
import software.amazon.awssdk.services.sqs.model.Message
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest

@Component
@ConditionalOnProperty(
    prefix = "app.invitation-created-consumer",
    name = ["enabled"],
    havingValue = "true"
)
class InvitationCreatedConsumer(
    private val sqsClient: SqsClient,
    private val objectMapper: ObjectMapper,
    private val gatehouseAlertStream: GatehouseAlertStream,
    @Value("\${app.invitation-created-consumer.queue-url}")
    private val queueUrl: String,
    @Value("\${app.invitation-created-consumer.wait-time-seconds:10}")
    private val waitTimeSeconds: Int
) {
    @Scheduled(
        fixedDelayString = "\${app.invitation-created-consumer.fixed-delay-ms:1000}",
        initialDelayString = "\${app.invitation-created-consumer.initial-delay-ms:1000}"
    )
    fun poll() {
        require(queueUrl.isNotBlank()) {
            "app.invitation-created-consumer.queue-url must be configured when the consumer is enabled"
        }

        val messages = sqsClient.receiveMessage(
            ReceiveMessageRequest.builder()
                .queueUrl(queueUrl)
                .maxNumberOfMessages(1)
                .waitTimeSeconds(waitTimeSeconds.coerceIn(0, 20))
                .build()
        ).messages()

        messages.firstOrNull()?.let(::process)
    }

    private fun process(message: Message) {
        val event = objectMapper.readValue(message.body(), InvitationCreatedEvent::class.java)
        validate(event)

        gatehouseAlertStream.publish(
            event.tenantId,
            "invitation-created",
            objectMapper.writeValueAsString(event)
        )

        sqsClient.deleteMessage(
            DeleteMessageRequest.builder()
                .queueUrl(queueUrl)
                .receiptHandle(requireNotNull(message.receiptHandle()))
                .build()
        )
        logger.debug("Processed invitation-created message for invitation {}", event.invitationId)
    }

    private fun validate(event: InvitationCreatedEvent) {
        require(event.tenantId.isNotBlank()) { "tenantId must not be blank" }
        require(event.invitationId.isNotBlank()) { "invitationId must not be blank" }
    }

    private companion object {
        val logger = LoggerFactory.getLogger(InvitationCreatedConsumer::class.java)
    }
}
