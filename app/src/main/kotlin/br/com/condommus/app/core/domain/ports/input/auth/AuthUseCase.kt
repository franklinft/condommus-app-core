package br.com.condommus.app.core.domain.ports.input.auth

import br.com.condommus.app.core.adapters.inbound.dtos.v1.auth.AuthReply

interface AuthUseCase {
    fun login(
        loginRequestCommand: AuthRequestCommand,
        requestedTenantId: String? = null
    ): AuthReply

    fun refresh(
        refreshTokenCommand: RefreshTokenCommand,
        requestedTenantId: String? = null
    ): AuthReply
}