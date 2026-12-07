package br.com.condommus.app.core.usecases

import br.com.condommus.app.core.domain.entities.packageinfo.PackageModel
import br.com.condommus.app.core.domain.entities.packageinfo.PackageStatus
import br.com.condommus.app.core.domain.ports.input.packageinfo.PackageRequestCommand
import br.com.condommus.app.core.domain.ports.input.packageinfo.PackageUseCase
import br.com.condommus.app.core.domain.ports.output.packageinfo.PackageRepository
import br.com.condommus.app.core.domain.ports.output.resident.ResidentRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime

@Service
class PackageUseCaseImpl(
    private val packageRepository: PackageRepository,
    private val residentRepository: ResidentRepository
) : PackageUseCase {
    override fun findAllByTenantId(tenantId: String): List<PackageModel> =
        packageRepository.findAllByTenantId(tenantId)

    override fun create(
        tenantId: String,
        command: PackageRequestCommand
    ): PackageModel {
        val resident = command.residentId?.let(residentRepository::findById)

        if (command.residentId != null &&
            (resident == null || resident.tenantId != tenantId)
        ) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Morador não pertence ao tenant informado"
            )
        }

        if (resident != null && resident.apartment != command.apartment) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Apartamento não pertence ao morador informado"
            )
        }

        return packageRepository.save(
            PackageModel(
                tenantId = tenantId,
                residentId = resident?.id,
                recipientName = command.recipientName,
                apartment = command.apartment,
                address = command.address,
                carrier = command.carrier,
                trackingCode = command.trackingCode,
                status = PackageStatus.NOTIFIED,
                receivedAt = LocalDateTime.now(),
                photoUrl = command.photoUrl
            )
        )
    }
}
