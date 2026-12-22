package br.com.condommus.app.core.configs

import br.com.condommus.app.core.adapters.outbound.sqs.InvitationCreatedSqsPublisher
import br.com.condommus.app.core.domain.ports.output.visitor.InvitationEventPublisher
import br.com.condommus.app.core.domain.events.visitor.InvitationCreatedEvent
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.sqs.SqsClient

@Configuration
@EnableConfigurationProperties(InvitationCreatedSqsProperties::class)
class InvitationCreatedSqsConfiguration {
    @Bean
    fun sqsClient(properties: InvitationCreatedSqsProperties): SqsClient =
        SqsClient.builder()
            .region(Region.of(properties.region))
            .build()

    @Bean
    @ConditionalOnProperty(
        prefix = "app.invitation-created-consumer",
        name = ["enabled"],
        havingValue = "true"
    )
    @ConditionalOnMissingBean(SqsClient::class)
    fun consumerSqsClient(properties: InvitationCreatedSqsProperties): SqsClient =
        SqsClient.builder()
            .region(Region.of(properties.region))
            .build()

    @Bean
    @ConditionalOnProperty(
        prefix = "app.sqs.invitation-created",
        name = ["enabled"],
        havingValue = "true"
    )
    fun invitationCreatedSqsPublisher(
        client: SqsClient,
        objectMapper: ObjectMapper,
        properties: InvitationCreatedSqsProperties
    ): InvitationEventPublisher =
        InvitationCreatedSqsPublisher(client, objectMapper, properties)

    @Bean
    @ConditionalOnProperty(
        prefix = "app.sqs.invitation-created",
        name = ["enabled"],
        havingValue = "false",
        matchIfMissing = true
    )
    fun disabledInvitationEventPublisher(): InvitationEventPublisher =
        object : InvitationEventPublisher {
            override fun publishInvitationCreated(event: InvitationCreatedEvent) = Unit
        }
}
