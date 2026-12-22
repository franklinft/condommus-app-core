package br.com.condommus.app.core.adapters.outbound.auth

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val jwtAuthenticationFilter: JwtAuthenticationFilter
) {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {

        http
            .csrf { it.disable() }
            .cors { }
            .formLogin { it.disable() }
            .httpBasic { it.disable() }

            .authorizeHttpRequests {
                it.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                it.requestMatchers("/actuator/health").permitAll()
                it.requestMatchers("/error").permitAll()
                it.requestMatchers("/v1/auth/**").permitAll()
                it.requestMatchers(
                    HttpMethod.GET,
                    "/v1/visitor-invitations/public"
                ).permitAll()
                it.requestMatchers(
                    HttpMethod.POST,
                    "/v1/visitor-invitations/validate"
                ).permitAll()
                it.requestMatchers(
                    HttpMethod.POST,
                    "/v1/visitor-invitations/sync"
                ).permitAll()
                it.requestMatchers(HttpMethod.POST, "/v1/users").permitAll()
                it.anyRequest().authenticated()
            }

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter::class.java
            )

        return http.build()
    }

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration().apply {
            allowedOriginPatterns = listOf(
                "http://localhost:*",
                "http://127.0.0.1:*",
                "http://*.nip.io:*",
                "https://*.nip.io:*",
                "https://condommus.com.br",
                "https://www.condommus.com.br",
                "https://*.condommus.com.br",
                "https://d3um5ox5d9vgy1.cloudfront.net"
            )
            allowedMethods = listOf(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
            )
            allowedHeaders = listOf(
                "Authorization",
                "Content-Type",
                "Accept",
                "correlationId",
                "flowId",
                "channelId",
                "tenantId"
            )
            exposedHeaders = listOf("Authorization")
            allowCredentials = false
            maxAge = 3600
        }

        return UrlBasedCorsConfigurationSource().also {
            it.registerCorsConfiguration("/**", configuration)
        }
    }
}