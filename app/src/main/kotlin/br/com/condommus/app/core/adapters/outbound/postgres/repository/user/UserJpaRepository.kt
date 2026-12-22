package br.com.condommus.app.core.adapters.outbound.postgres.repository.user

import br.com.condommus.app.core.adapters.outbound.postgres.entity.UserEntity
import org.springframework.data.jpa.repository.JpaRepository

interface UserJpaRepository : JpaRepository<UserEntity, String> {
    fun findUserByEmail(email: String): UserEntity?
    fun findByPersonId(personId: String): UserEntity?
    fun findAllByPersonIdIn(personIds: Collection<String>): List<UserEntity>

    fun deleteByPersonId(personId: String): Long
}