package br.com.condommus.app.core.domain.entities.account

import kotlin.test.Test
import kotlin.test.assertEquals

class UserPermissionsTest {
    @Test
    fun `admin receives global permission instead of granular permissions`() {
        assertEquals(
            setOf(UserPermissions.ALL),
            UserPermissions.forRole("ADMIN")
        )
    }

    @Test
    fun `role matching is case insensitive`() {
        assertEquals(
            UserPermissions.forRole("ADMIN"),
            UserPermissions.forRole("admin")
        )
    }

    @Test
    fun `non admin roles do not receive tenant permissions`() {
        assertEquals(
            false,
            UserPermissions.forRole("CONCIERGE").contains("tenants.read")
        )
        assertEquals(
            false,
            UserPermissions.forRole("CONCIERGE").contains("tenants.create")
        )
    }

    @Test
    fun `non admin roles keep granular operational permissions`() {
        assertEquals(
            setOf(
                UserPermissions.VISITOR_READ,
                UserPermissions.VISITOR_WRITE,
                UserPermissions.VISITOR_VALIDATE,
                UserPermissions.PACKAGE_READ,
                UserPermissions.PACKAGE_WRITE
            ),
            UserPermissions.forRole("CONCIERGE")
        )
    }

    @Test
    fun `disabled feature permission is not granted to the role`() {
        assertEquals(
            setOf(
                UserPermissions.VISITOR_READ,
                UserPermissions.PACKAGE_READ,
                UserPermissions.PACKAGE_WRITE
            ),
            UserPermissions.forRole(
                role = "CONCIERGE",
                enabledPermissions = setOf(
                    UserPermissions.VISITOR_READ,
                    UserPermissions.PACKAGE_READ,
                    UserPermissions.PACKAGE_WRITE
                )
            )
        )
    }

    @Test
    fun `admin permission remains global when feature permissions are disabled`() {
        assertEquals(
            setOf(UserPermissions.ALL),
            UserPermissions.forRole(
                role = "ADMIN",
                enabledPermissions = emptySet()
            )
        )
    }
}
