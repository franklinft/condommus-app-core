package br.com.condommus.app.core.domain.entities.visitor

import com.fasterxml.jackson.annotation.JsonCreator

enum class VisitorAuthorizationMode {
    ARRIVAL,
    PREAUTHORIZED;

    companion object {
        @JvmStatic
        @JsonCreator
        fun fromValue(value: String): VisitorAuthorizationMode =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
                ?: throw IllegalArgumentException(
                    "Unknown visitor authorization mode: $value"
                )
    }
}
