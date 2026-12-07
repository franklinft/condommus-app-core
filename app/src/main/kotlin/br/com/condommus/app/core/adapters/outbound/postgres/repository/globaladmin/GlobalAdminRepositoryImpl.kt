package br.com.condommus.app.core.adapters.outbound.postgres.repository.globaladmin

import br.com.condommus.app.core.adapters.outbound.postgres.entity.GlobalAdminEntity
import br.com.condommus.app.core.domain.entities.globaladmin.GlobalAdminModel
import br.com.condommus.app.core.domain.ports.output.globaladmin.GlobalAdminRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.UUID

@Repository
class GlobalAdminRepositoryImpl(
    private val globalAdminRepository: GlobalAdminJpaRepository
) : GlobalAdminRepository {

    override fun findByEmail(email: String): GlobalAdminModel? =
        globalAdminRepository.findByEmail(email)?.let(::toModel)

    override fun findById(id: String): GlobalAdminModel? =
        globalAdminRepository.findById(id).orElse(null)?.let(::toModel)

    override fun save(admin: GlobalAdminModel): GlobalAdminModel {
        val saved = globalAdminRepository.save(
            GlobalAdminEntity(
                id = admin.id ?: UUID.randomUUID().toString(),
                name = admin.name,
                email = admin.email,
                passwordHash = admin.password,
                scope = admin.scope,
                active = admin.active,
                createdAt = LocalDateTime.now()
            )
        )
        return toModel(saved)
    }

    private fun toModel(admin: GlobalAdminEntity) = GlobalAdminModel(
        id = admin.id,
        name = admin.name,
        email = admin.email,
        password = admin.passwordHash,
        scope = admin.scope,
        active = admin.active
    )
}
