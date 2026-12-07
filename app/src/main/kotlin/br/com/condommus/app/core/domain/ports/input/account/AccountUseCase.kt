package br.com.condommus.app.core.domain.ports.input.account

import br.com.condommus.app.core.domain.entities.account.AccountModel
import br.com.condommus.app.core.domain.entities.account.UserModel

interface AccountUseCase {
    fun createAccount(
        requestCommand: AccountRequestCommand,
        authenticatedUser: UserModel,
        channelId: String,
        correlationId: String,
        flowId: String
    ): AccountModel

    fun getAccountList(
        authenticatedUser: UserModel,
        channelId: String,
        correlationId: String,
        flowId: String
    ): List<AccountModel>
}