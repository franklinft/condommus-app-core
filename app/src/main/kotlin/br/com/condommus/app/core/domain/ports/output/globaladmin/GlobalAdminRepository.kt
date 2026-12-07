package br.com.condommus.app.core.domain.ports.output.globaladmin

import br.com.condommus.app.core.domain.entities.globaladmin.GlobalAdminModel

interface GlobalAdminRepository {
    fun findByEmail(email: String): GlobalAdminModel?
    fun findById(id: String): GlobalAdminModel?
    fun save(admin: GlobalAdminModel): GlobalAdminModel
}
