package br.com.condommus.app.core.domain.ports.output.packageinfo

import br.com.condommus.app.core.domain.entities.packageinfo.PackageModel

interface PackageRepository {
    fun save(packageModel: PackageModel): PackageModel
    fun findById(id: String): PackageModel?
    fun findAllByTenantId(tenantId: String): List<PackageModel>
}
