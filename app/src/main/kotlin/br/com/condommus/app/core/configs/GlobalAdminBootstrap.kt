package br.com.condommus.app.core.configs

import br.com.condommus.app.core.domain.entities.globaladmin.GlobalAdminModel
import br.com.condommus.app.core.domain.ports.output.globaladmin.GlobalAdminRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class GlobalAdminBootstrap(
    private val globalAdminRepository: GlobalAdminRepository,
    private val passwordEncoder: PasswordEncoder,
    @Value("\${bootstrap.admin.email:}") private val email: String,
    @Value("\${bootstrap.admin.password:}") private val password: String
) : ApplicationRunner {

    private val logger = LoggerFactory.getLogger(GlobalAdminBootstrap::class.java)

    @Transactional
    override fun run(args: ApplicationArguments) {
        val normalizedEmail = email.trim().lowercase()
        if (normalizedEmail.isBlank() || password.isBlank()) {
            logger.info("Global admin bootstrap skipped: credentials are not configured")
            return
        }

        if (globalAdminRepository.findByEmail(normalizedEmail) != null) {
            logger.info("Global admin bootstrap skipped: configured email already exists")
            return
        }

        globalAdminRepository.save(
            GlobalAdminModel(
                name = "Administrador Global",
                email = normalizedEmail,
                password = passwordEncoder.encode(password)
            )
        )
        logger.info("Global admin bootstrap created the configured administrator")
    }
}
