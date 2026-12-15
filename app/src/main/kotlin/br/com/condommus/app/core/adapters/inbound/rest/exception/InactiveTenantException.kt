package br.com.condommus.app.core.adapters.inbound.rest.exception

import org.springframework.http.HttpStatus

class InactiveTenantException : ApiException(
    message = "O condomínio está inativo. Entre em contato com o administrador.",
    code = "TENANT_INACTIVE",
    status = HttpStatus.FORBIDDEN
)
