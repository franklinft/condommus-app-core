package br.com.condommus.app.core.domain.ports.output.auth

import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.entities.globaladmin.GlobalAdminModel

interface JwtTokenUseCase {
    fun generate(user: UserModel): String
    fun generate(globalAdmin: GlobalAdminModel): String
    fun generateRefreshToken(user: UserModel): String
    fun generateRefreshToken(globalAdmin: GlobalAdminModel): String
    fun validate(token: String): Boolean
    fun isRefreshToken(token: String): Boolean
    fun extractSubject(token: String): String
    fun extractIdentityType(token: String): String
    fun extractScope(token: String): String
    fun extractGlobalAdminId(token: String): String
    fun extractAccountId(token: String): Long
    fun extractPersonId(token: String): String
    fun extractTenantId(token: String): String
}