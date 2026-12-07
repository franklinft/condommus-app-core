package br.com.condommus.app.core.adapters.outbound.auth

import br.com.condommus.app.core.adapters.outbound.postgres.repository.user.UserRepository
import br.com.condommus.app.core.adapters.outbound.postgres.repository.AccountRepository
import br.com.condommus.app.core.domain.entities.account.AccountStatus
import br.com.condommus.app.core.domain.entities.account.UserModel
import br.com.condommus.app.core.domain.entities.auth.AuthIdentityType
import br.com.condommus.app.core.domain.ports.output.auth.JwtTokenUseCase
import br.com.condommus.app.core.domain.ports.output.globaladmin.GlobalAdminRepository
import br.com.condommus.app.core.domain.ports.output.tenant.TenantRepository
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val jwtTokenUseCase: JwtTokenUseCase,
    private val userRepository: UserRepository,
    private val accountRepository: AccountRepository,
    private val tenantRepository: TenantRepository,
    private val globalAdminRepository: GlobalAdminRepository
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authHeader = request.getHeader("Authorization")
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response)
            return
        }

        val token = authHeader.removePrefix("Bearer ")
        if (!jwtTokenUseCase.validate(token) || jwtTokenUseCase.isRefreshToken(token)) {
            reject(response)
            return
        }

        try {
            val identityType = jwtTokenUseCase.extractIdentityType(token)
            val principal = when (identityType) {
                AuthIdentityType.GLOBAL_ADMIN.name -> authenticateGlobalAdmin(token)
                AuthIdentityType.TENANT_USER.name -> authenticateTenantUser(token)
                else -> null
            }

            if (principal == null) {
                reject(response)
                return
            }

            SecurityContextHolder.getContext().authentication =
                UsernamePasswordAuthenticationToken(principal, null, emptyList())
            filterChain.doFilter(request, response)
        } catch (_: RuntimeException) {
            reject(response)
        }
    }

    private fun authenticateGlobalAdmin(token: String): UserModel? {
        val email = jwtTokenUseCase.extractSubject(token)
        val adminId = jwtTokenUseCase.extractGlobalAdminId(token)
        val admin = globalAdminRepository.findById(adminId)
        val scope = jwtTokenUseCase.extractScope(token)
        if (
            admin == null ||
            admin.email != email ||
            !admin.active ||
            scope != admin.scope ||
            scope != "ADMIN"
        ) return null

        return UserModel(
            email = admin.email,
            password = "",
            name = admin.name,
            role = "ADMIN",
            accountStatus = AccountStatus.ACTIVE,
            active = true
        )
    }

    private fun authenticateTenantUser(token: String): UserModel? {
        val email = jwtTokenUseCase.extractSubject(token)
        val accountId = jwtTokenUseCase.extractAccountId(token)
        val personId = jwtTokenUseCase.extractPersonId(token)
        val tenantId = jwtTokenUseCase.extractTenantId(token)
        val scope = jwtTokenUseCase.extractScope(token)
        val user = userRepository.findByTenantIdAndPersonId(tenantId, personId)
        val tenant = tenantRepository.findById(tenantId)
        val account = tenant?.accountId?.let(accountRepository::findById)
        if (
            user == null ||
            account == null ||
            account.status != AccountStatus.ACTIVE ||
            user.email != email ||
            user.personId != personId ||
            user.tenantId != tenantId ||
            user.accountId != account.id ||
            scope != user.role ||
            !user.active
        ) return null

        return user
    }

    private fun reject(response: HttpServletResponse) {
        response.status = HttpServletResponse.SC_UNAUTHORIZED
    }
}
