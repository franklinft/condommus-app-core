package br.com.condommus.app.core.adapters.inbound.rest.exception

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

data class ApiErrorPayload(
    val message: String,
    val code: String,
    val status: Int
)

data class ApiErrorResponse(
    val error: ApiErrorPayload
)

@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(ApiException::class)
    fun handleApiException(
        exception: ApiException
    ): ResponseEntity<ApiErrorResponse> =
        ResponseEntity
            .status(exception.status)
            .body(
                ApiErrorResponse(
                    error = ApiErrorPayload(
                        message = exception.message,
                        code = exception.code,
                        status = exception.status.value()
                    )
                )
            )
}
