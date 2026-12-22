package br.com.condommus.app.core.configs

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("app.sqs.invitation-created")
data class InvitationCreatedSqsProperties(
    val enabled: Boolean = false,
    val queueUrl: String = "",
    val region: String = "us-east-1"
)
