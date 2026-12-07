package br.com.condommus.app.core.adapters.inbound.dtos.v1.account

import com.fasterxml.jackson.annotation.JsonInclude

@JsonInclude(JsonInclude.Include.NON_EMPTY)
data class StandardReply<T>(
    val data: T? = null,
    val errors: List<ApiError>? = null
)

data class ApiError(
    val code: String,
    val message: String
)
