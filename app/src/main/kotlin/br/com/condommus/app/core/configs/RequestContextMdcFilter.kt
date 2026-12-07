package br.com.condommus.app.core.configs

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.MDC
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class RequestContextMdcFilter : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val correlationId = request.getHeader("correlationId")
        val flowId = request.getHeader("flowId")

        try {
            correlationId?.let { MDC.put("correlationId", it) }
            flowId?.let { MDC.put("flowId", it) }
            filterChain.doFilter(request, response)
        } finally {
            MDC.remove("correlationId")
            MDC.remove("flowId")
        }
    }
}
