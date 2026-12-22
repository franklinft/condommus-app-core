package br.com.condommus.app.core.domain.entities.account

import br.com.condommus.app.core.configs.Constants.KEY_ALL
import br.com.condommus.app.core.configs.Constants.KEY_PACKAGE_READ
import br.com.condommus.app.core.configs.Constants.KEY_PACKAGE_WRITE
import br.com.condommus.app.core.configs.Constants.KEY_TENANTS_CREATE
import br.com.condommus.app.core.configs.Constants.KEY_TENANTS_READ
import br.com.condommus.app.core.configs.Constants.KEY_USERS_READ
import br.com.condommus.app.core.configs.Constants.KEY_USERS_WRITE
import br.com.condommus.app.core.configs.Constants.KEY_VISITOR_READ
import br.com.condommus.app.core.configs.Constants.KEY_VISITOR_VALIDATE
import br.com.condommus.app.core.configs.Constants.KEY_VISITOR_WRITE
import br.com.condommus.app.core.configs.Constants.ROLE_ADMIN
import br.com.condommus.app.core.configs.Constants.ROLE_CONCIERGE
import br.com.condommus.app.core.configs.Constants.ROLE_CARETAKER
import br.com.condommus.app.core.configs.Constants.ROLE_DEFAULT
import br.com.condommus.app.core.configs.Constants.ROLE_GATEHOUSE
import br.com.condommus.app.core.configs.Constants.ROLE_SYNDIC

object UserPermissions {
    const val ALL = KEY_ALL
    const val TENANTS_READ = KEY_TENANTS_READ
    const val TENANTS_CREATE = KEY_TENANTS_CREATE
    const val VISITOR_READ = KEY_VISITOR_READ
    const val VISITOR_WRITE = KEY_VISITOR_WRITE
    const val VISITOR_VALIDATE = KEY_VISITOR_VALIDATE
    const val PACKAGE_READ = KEY_PACKAGE_READ
    const val PACKAGE_WRITE = KEY_PACKAGE_WRITE
    const val USERS_READ = KEY_USERS_READ
    const val USERS_WRITE = KEY_USERS_WRITE

    private val permissionsByRole: Map<String, Set<String>> = mapOf(
        ROLE_SYNDIC to linkedSetOf(
            USERS_READ,
            USERS_WRITE,
            VISITOR_READ,
            VISITOR_WRITE,
            PACKAGE_READ,
            PACKAGE_WRITE
        ),
        ROLE_GATEHOUSE to linkedSetOf(
            VISITOR_READ,
            VISITOR_WRITE,
            VISITOR_VALIDATE,
            PACKAGE_READ,
            PACKAGE_WRITE
        ),
        ROLE_CARETAKER to linkedSetOf(
            PACKAGE_READ,
            PACKAGE_WRITE
        ),
        ROLE_CONCIERGE to linkedSetOf(
            VISITOR_READ,
            VISITOR_WRITE,
            VISITOR_VALIDATE,
            PACKAGE_READ,
            PACKAGE_WRITE
        ),
        ROLE_DEFAULT to linkedSetOf(
            VISITOR_READ,
            PACKAGE_READ
        )
    )

    fun forRole(
        role: String,
        enabledPermissions: Set<String> = setOf(
            KEY_TENANTS_READ,
            KEY_TENANTS_CREATE,
            KEY_VISITOR_READ,
            KEY_VISITOR_WRITE,
            KEY_VISITOR_VALIDATE,
            KEY_PACKAGE_READ,
            KEY_PACKAGE_WRITE,
            KEY_USERS_READ,
            KEY_USERS_WRITE
        )
    ): Set<String> {
        if (role.equals(ROLE_ADMIN, ignoreCase = true)) {
            return linkedSetOf(ALL)
        }

        return permissionsByRole[role.uppercase()]
            .orEmpty()
            .intersect(enabledPermissions)
            .toCollection(LinkedHashSet())
    }
}
