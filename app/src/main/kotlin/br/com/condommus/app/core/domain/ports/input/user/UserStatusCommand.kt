package br.com.condommus.app.core.domain.ports.input.user

import jakarta.validation.constraints.NotNull

data class UserStatusCommand(
    @field:NotNull
    val active: Boolean?
)
