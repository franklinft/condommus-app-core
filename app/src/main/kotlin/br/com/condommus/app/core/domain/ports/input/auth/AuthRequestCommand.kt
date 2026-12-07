package br.com.condommus.app.core.domain.ports.input.auth

data class AuthRequestCommand(
    val email: String,
    val password: String
)