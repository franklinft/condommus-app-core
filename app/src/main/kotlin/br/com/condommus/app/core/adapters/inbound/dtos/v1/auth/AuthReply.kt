package br.com.condommus.app.core.adapters.inbound.dtos.v1.auth

data class AuthReply(
    val accessToken: String,
    val expiresIn: Long,
    val refreshToken: String
)
