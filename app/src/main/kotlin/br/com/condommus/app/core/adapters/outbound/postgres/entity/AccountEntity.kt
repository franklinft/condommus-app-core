package br.com.condommus.app.core.adapters.outbound.postgres.entity

import br.com.condommus.app.core.domain.entities.account.AccountStatus
import jakarta.persistence.*

@Entity
@Table(name = "accounts")
data class AccountEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val name: String = "",

    @Enumerated(EnumType.STRING)
    val status: AccountStatus = AccountStatus.ACTIVE

) { }