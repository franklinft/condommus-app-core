package br.com.condommus.app.core.domain.entities.account

import com.fasterxml.jackson.annotation.JsonCreator

enum class AccountStatus {
    ACTIVE, INACTIVE, SUSPENDED, CANCELLED;

    companion object {
        @JsonCreator
        @JvmStatic
        fun fromString(value: String): AccountStatus {
            return try {
                AccountStatus.valueOf(value.uppercase())
            } catch (e: IllegalArgumentException) {
                throw IllegalArgumentException("Status '$value' não é um AccountStatus válido")
            }
        }
    }
}