package bi.bss.mobile.feature.publicservices

import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.ProcedureReponse
import bi.bss.mobile.core.network.model.ServiceReponse
import bi.bss.mobile.core.network.safeApiCall

data class PublicServiceItem(
    val id: Long,
    val name: String,
    val institution: String,
    val status: String,
    val category: String? = null,
    val description: String? = null,
    val conditions: String? = null,
    val cost: String? = null,
    val officialLink: String? = null
)

data class ProcedureItem(
    val id: Long,
    val title: String,
    val description: String?,
    val delay: String?,
    val cost: String?
)

data class InformationItem(val id: Long, val title: String?, val content: String?, val date: String?)

interface PublicServicesRepository {
    suspend fun list(query: String? = null): AppResult<List<PublicServiceItem>>
    suspend fun procedures(serviceId: Long): AppResult<List<ProcedureItem>>
    suspend fun informations(): AppResult<List<InformationItem>>
    suspend fun serviceDetail(id: Long): AppResult<PublicServiceItem>
    suspend fun procedureDetail(id: Long): AppResult<ProcedureItem>
}

class RealPublicServicesRepository(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : PublicServicesRepository {
    override suspend fun list(query: String?): AppResult<List<PublicServiceItem>> =
        safeApiCall(errors, { api.servicesPublics.listerPublies1(q = query?.takeIf { it.isNotBlank() }) }) { list ->
            list.map { it.toPublicItem() }
        }

    override suspend fun procedures(serviceId: Long): AppResult<List<ProcedureItem>> =
        safeApiCall(errors, { api.servicesPublics.listerPubliees(serviceId) }) { list ->
            list.map { it.toItem() }
        }

    override suspend fun informations(): AppResult<List<InformationItem>> =
        safeApiCall(errors, { api.servicesPublics.listerPubliees1() }) { list ->
            list.map { InformationItem(it.id ?: 0L, it.titre, it.contenu, it.datePublication) }
        }

    override suspend fun serviceDetail(id: Long): AppResult<PublicServiceItem> =
        safeApiCall(errors, { api.servicesPublics.detailPublic(id) }) {
            it.service?.toPublicItem() ?: PublicServiceItem(id, "(Sans nom)", "-", "INCONNU")
        }

    override suspend fun procedureDetail(id: Long): AppResult<ProcedureItem> =
        safeApiCall(errors, { api.servicesPublics.detailPublic1(id) }) {
            it.procedure?.toItem() ?: ProcedureItem(id, "(Sans titre)", null, null, null)
        }
}

private fun ServiceReponse.toPublicItem() = PublicServiceItem(
    id = id ?: 0L,
    name = nom ?: "(Sans nom)",
    institution = institutionNom ?: "-",
    status = statut?.name ?: "INCONNU",
    category = categorieLibelle,
    description = description,
    conditions = conditionsAcces,
    cost = listOfNotNull(cout?.toString(), devise).joinToString(" ").takeIf { it.isNotBlank() },
    officialLink = lienOfficiel
)

private fun ProcedureReponse.toItem() = ProcedureItem(
    id = id ?: 0L,
    title = titre ?: "(Sans titre)",
    description = description,
    delay = delaiTraitement,
    cost = listOfNotNull(cout?.toString(), devise).joinToString(" ").takeIf { it.isNotBlank() }
)
