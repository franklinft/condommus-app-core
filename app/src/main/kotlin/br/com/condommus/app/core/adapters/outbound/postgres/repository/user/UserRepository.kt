package br.com.condommus.app.core.adapters.outbound.postgres.repository.user

import br.com.condommus.app.core.domain.entities.account.UserModel

interface UserRepository {
    fun findByEmail(email: String): UserModel?
    fun findByTenantIdAndPersonId(tenantId: String, personId: String): UserModel?
    fun findAllByTenantId(tenantId: String): List<UserModel>
    fun findAll(): List<UserModel>
    fun save(user: UserModel): UserModel
    fun updateStatus(tenantId: String, personId: String, active: Boolean): UserModel?
    fun updateProfile(
        tenantId: String,
        personId: String,
        name: String,
        email: String,
        role: String
    ): UserModel?
    fun delete(tenantId: String, personId: String): Boolean
}