package br.com.condommus.app.core.adapters.inbound.rest.v1

import br.com.condommus.app.core.adapters.inbound.dtos.v1.account.AccountReply
import br.com.condommus.app.core.adapters.inbound.dtos.v1.account.StandardReply
import br.com.condommus.app.core.domain.ports.input.account.AccountRequestCommand
import br.com.condommus.app.core.domain.ports.input.account.AccountUseCase
import br.com.condommus.app.core.domain.entities.account.UserModel
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import org.slf4j.Logger
import org.springframework.http.ResponseEntity

@RestController
@RequestMapping("/v1/accounts")
class AccountController(
    private val accountUseCase: AccountUseCase
) {
    private val logger: Logger = LoggerFactory.getLogger(AccountController::class.java)

    @GetMapping
    fun getAccounts(
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId", required = true) correlationId: String,
        @RequestHeader("flowId", required = true) flowId: String,
        @RequestHeader("channelId", required = true) channelId: String,
    ): ResponseEntity<StandardReply<List<AccountReply>>> {
        logger.info("Received request to get accounts - correlationId: {}, flowId: {}, channelId: {}", correlationId, flowId, channelId)
        val accounts = accountUseCase.getAccountList(
            authenticatedUser = authenticatedUser,
            channelId = channelId,
            correlationId = correlationId.toString(),
            flowId = flowId.toString()
        )
        val replies = accounts.map { AccountReply.fromModel(it) }

        val responseBody = StandardReply(data = replies)

        return ResponseEntity.ok(responseBody)
    }

    @PostMapping
    fun createAccount(
        @Valid @RequestBody requestCommand: AccountRequestCommand,
        @AuthenticationPrincipal authenticatedUser: UserModel,
        @RequestHeader("correlationId") correlationId: String,
        @RequestHeader("flowId") flowId: String,
        @RequestHeader("channelId") channelId: String
    ): ResponseEntity<StandardReply<Void>> {
        accountUseCase.createAccount(
            requestCommand = requestCommand,
            authenticatedUser = authenticatedUser,
            channelId = channelId,
            flowId = flowId.toString(),
            correlationId = correlationId.toString()
        )

        return ResponseEntity.status(HttpStatus.CREATED).body(StandardReply())
    }
}
