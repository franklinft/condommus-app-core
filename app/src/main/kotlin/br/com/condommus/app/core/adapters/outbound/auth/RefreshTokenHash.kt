package br.com.condommus.app.core.adapters.outbound.auth

import java.nio.charset.StandardCharsets
import java.security.MessageDigest

object RefreshTokenHash {
    fun hash(token: String): String =
        MessageDigest.getInstance("SHA-512")
            .digest(token.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
