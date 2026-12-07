package br.com.condommus.app.core.adapters.outbound.auth

import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.entities.globaladmin.GlobalAdminModel
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class JwtTokenImplTest {
    private val secret = "01234567890123456789012345678901"
    private val tokenImpl = JwtTokenImpl(secret)

    @Test
    fun `operational access token carries tenant account and person context`() {
        val token = tokenImpl.generate(
            UserModel(
                email = "resident@example.com",
                password = "unused",
                personId = "person-1",
                tenantId = "tenant-1",
                accountId = 42
            )
        )
        val claims = parse(token)

        assertEquals("RESIDENT", claims["scope"])
        assertEquals(42, (claims["accountId"] as Number).toLong())
        assertEquals("person-1", claims["personId"])
        assertEquals("tenant-1", claims["tenantId"])
        assertFalse(claims.containsKey("tenantActive"))
    }

    @Test
    fun `global admin access token has no operational context`() {
        val token = tokenImpl.generate(
            GlobalAdminModel(
                id = "admin-1",
                email = "admin@example.com",
                password = "unused",
                name = "Admin"
            )
        )
        val claims = parse(token)

        assertEquals("ADMIN", claims["scope"])
        assertNull(claims["accountId"])
        assertNull(claims["personId"])
        assertNull(claims["tenantId"])
    }

    private fun parse(token: String) =
        Jwts.parser()
            .verifyWith(Keys.hmacShaKeyFor(secret.toByteArray()))
            .build()
            .parseSignedClaims(token)
            .payload
}
