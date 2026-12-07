package br.com.condommus.app.core.domain.ports.input.account
import br.com.condommus.app.core.domain.entities.account.AccountStatus
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class AccountRequestCommand(
    @field:NotBlank(message = "The plan name must not be null, empty or contain only spaces")
    val name: String,
    @field:NotNull(message = "The status must not be null")
    val status: AccountStatus
) {

}
