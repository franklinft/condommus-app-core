package br.com.condommus.app.core.domain.ports.input.user

import br.com.condommus.app.core.domain.entities.account.UserModel

interface UserUseCase {
    fun create(command: UserRequestCommand, tenantId: String): UserModel
    fun createWithRole(
        command: UserRequestCommand,
        tenantId: String,
        role: String
    ): UserModel
    fun findAllByTenantId(tenantId: String): List<UserModel>
    fun findByTenantIdAndPersonId(tenantId: String, personId: String): UserModel?
    fun findByTenantIdAndPersonId(
        tenantId: String,
        personId: String,
        authenticatedUser: UserModel
    ): UserModel?

    fun updateStatus(
        tenantId: String,
        personId: String,
        active: Boolean,
        authenticatedUser: UserModel
    ): UserModel

    fun update(
        tenantId: String,
        personId: String,
        command: UserUpdateCommand,
        authenticatedUser: UserModel
    ): UserModel

    fun delete(
        tenantId: String,
        personId: String,
        authenticatedUser: UserModel
    )
}
