package br.com.condommus.app.core
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication

@SpringBootApplication
class CondommusAppCoreApplication {
    companion object {
        internal val logger: Logger = LoggerFactory.getLogger(CondommusAppCoreApplication::class.java)
    }
}

fun main(args: Array<String>) {
    CondommusAppCoreApplication.logger.info("Starting Condommus App Core...")
    SpringApplication.run(CondommusAppCoreApplication::class.java, *args)
    CondommusAppCoreApplication.logger.info("Condommus App Core started successfully.")
}