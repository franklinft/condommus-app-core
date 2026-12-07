package br.com.condommus.app.core.domain.entities.visitor

enum class VisitorInvitationStatus {
    PENDING,
    AWAITING_CONFIRMATION,
    VALIDATED,
    DENIED,
    REVOKED,
    EXPIRED
}
