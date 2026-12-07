package br.com.condommus.app.core.configs

object Constants {

    // Key Roles
    const val ROLE_ADMIN = "ADMIN"
    const val ROLE_CONCIERGE = "CONCIERGE"
    const val ROLE_DEFAULT = "DEFAULT"

    // Key constants for permissions tenants
    const val KEY_ALL = "ALL"
    const val KEY_TENANTS_READ = "tenants.read"
    const val KEY_TENANTS_CREATE = "tenants.create"

    // Key constants for permissions visitors
    const val KEY_VISITOR_READ = "visitor:read"
    const val KEY_VISITOR_WRITE = "visitor:write"
    const val KEY_VISITOR_VALIDATE = "visitor:validate"

    // Key constants for permissions packages
    const val KEY_PACKAGE_READ = "package:read"
    const val KEY_PACKAGE_WRITE = "package:write"

}
