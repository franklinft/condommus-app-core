package br.com.condommus.app.core.adapters.inbound.dtos.v1.account

import br.com.condommus.app.core.domain.entities.account.AccountModel

data class AccountReply(
    val id: Long?,
    val name: String,
    val status: String
) {
    companion object {
        fun fromModel(model: AccountModel) = AccountReply(
            id = model.id,
            name = model.name,
            status = model.status.name
        )
    }
}
