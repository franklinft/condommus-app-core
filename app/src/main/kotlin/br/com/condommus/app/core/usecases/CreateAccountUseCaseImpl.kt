package br.com.condommus.app.core.usecases

import br.com.condommus.app.core.adapters.outbound.postgres.repository.AccountRepository
import br.com.condommus.app.core.domain.entities.account.AccountModel
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.ports.input.account.AccountRequestCommand
import br.com.condommus.app.core.domain.entities.account.AccountStatus
import br.com.condommus.app.core.domain.ports.input.account.AccountUseCase
import org.springframework.stereotype.Service

@Service
class CreateAccountUseCaseImpl(
    private val accountRepository: AccountRepository
) : AccountUseCase {

    override fun createAccount(
        requestCommand: AccountRequestCommand,
        authenticatedUser: UserModel,
        channelId: String,
        correlationId: String,
        flowId: String
        ): AccountModel {

        val account = AccountModel(
            tenantId = requireNotNull(authenticatedUser.tenantId),
            name = requestCommand.name,
            status = AccountStatus.fromString(requestCommand.status.toString())
        )
        return accountRepository.save(account)
    }

    override fun getAccountList(
        authenticatedUser: UserModel,
        channelId: String,
        correlationId: String,
        flowId: String
    ): List<AccountModel> {
        return accountRepository.getList(requireNotNull(authenticatedUser.tenantId))
    }
}
