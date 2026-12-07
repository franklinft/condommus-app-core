package br.com.condommus.app.core.domain.ports.input.tenant

import br.com.condommus.app.core.domain.entities.account.AccountStatus
import jakarta.validation.constraints.NotNull

data class TenantStatusCommand(
    @field:NotNull
    val status: AccountStatus?
)
