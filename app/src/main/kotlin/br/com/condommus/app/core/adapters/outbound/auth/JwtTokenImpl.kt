package br.com.condommus.app.core.adapters.outbound.auth

import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.entities.auth.AuthIdentityType
import br.com.condommus.app.core.domain.entities.globaladmin.GlobalAdminModel
import br.com.condommus.app.core.domain.ports.output.auth.JwtTokenUseCase
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.util.Date

@Component
class JwtTokenImpl(
    @Value("\${jwt.secret}")
    private val secret: String
) : JwtTokenUseCase {

    override fun generate(user: UserModel): String {
        val builder = baseBuilder(user.email)
            .claim("identityType", AuthIdentityType.TENANT_USER.name)
            .claim("scope", user.role)
            .claim("accountId", requireNotNull(user.accountId))
            .claim("personId", requireNotNull(user.personId))
            .claim("tenantId", requireNotNull(user.tenantId))

        return sign(builder, ACCESS_TOKEN_TTL_MILLIS)
    }

    override fun generate(globalAdmin: GlobalAdminModel): String =
        sign(
            baseBuilder(globalAdmin.email)
                .claim("identityType", AuthIdentityType.GLOBAL_ADMIN.name)
                .claim("globalAdminId", requireNotNull(globalAdmin.id))
                .claim("scope", globalAdmin.scope),
            ACCESS_TOKEN_TTL_MILLIS
        )

    override fun generateRefreshToken(user: UserModel): String =
        generateRefreshToken(user.email, AuthIdentityType.TENANT_USER.name)

    override fun generateRefreshToken(globalAdmin: GlobalAdminModel): String =
        generateRefreshToken(globalAdmin.email, AuthIdentityType.GLOBAL_ADMIN.name)

    override fun validate(token: String): Boolean = try {
        claims(token)
        true
    } catch (_: Exception) {
        false
    }

    override fun isRefreshToken(token: String): Boolean = try {
        claims(token)["type"] == REFRESH_TOKEN_TYPE
    } catch (_: Exception) {
        false
    }

    override fun extractSubject(token: String): String = claims(token).subject

    override fun extractIdentityType(token: String): String =
        claims(token)["identityType"]?.toString()
            ?: AuthIdentityType.TENANT_USER.name

    override fun extractScope(token: String): String =
        requireNotNull(claims(token)["scope"]?.toString())

    override fun extractGlobalAdminId(token: String): String =
        requireNotNull(claims(token)["globalAdminId"]?.toString())

    override fun extractAccountId(token: String): Long =
        requireNotNull(claims(token)["accountId"]?.toString()).toLong()

    override fun extractPersonId(token: String): String =
        requireNotNull(claims(token)["personId"]?.toString())

    override fun extractTenantId(token: String): String =
        requireNotNull(claims(token)["tenantId"]?.toString())

    private fun generateRefreshToken(email: String, identityType: String): String =
        sign(
            baseBuilder(email)
                .claim("type", REFRESH_TOKEN_TYPE)
                .claim("identityType", identityType),
            REFRESH_TOKEN_TTL_MILLIS
        )

    private fun baseBuilder(subject: String) =
        Jwts.builder()
            .subject(subject)
            .issuedAt(Date())

    private fun sign(
        builder: io.jsonwebtoken.JwtBuilder,
        ttlMillis: Long
    ): String =
        builder
            .expiration(Date(System.currentTimeMillis() + ttlMillis))
            .signWith(key())
            .compact()

    private fun claims(token: String) =
        Jwts.parser()
            .verifyWith(key())
            .build()
            .parseSignedClaims(token)
            .payload

    private fun key() = Keys.hmacShaKeyFor(secret.toByteArray(StandardCharsets.UTF_8))

    private companion object {
        const val REFRESH_TOKEN_TYPE = "refresh"
        const val ACCESS_TOKEN_TTL_MILLIS = 1000L * 60 * 15
        const val REFRESH_TOKEN_TTL_MILLIS = 1000L * 60 * 60 * 24 * 7
    }
}
