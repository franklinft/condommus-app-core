package br.com.condommus.app.core.adapters.inbound.rest.exception

import org.springframework.http.HttpStatus

open class ApiException(
    override val message: String,
    val code: String,
    val status: HttpStatus
) : RuntimeException(message)
