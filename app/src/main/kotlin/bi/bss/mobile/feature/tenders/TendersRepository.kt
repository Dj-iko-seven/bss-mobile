package bi.bss.mobile.feature.tenders

import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.safeApiCall
import bi.bss.mobile.core.network.model.AppelOffresResponse

data class TenderItem(
    val id: String,
    val title: String,
    val institution: String,
    val status: String,
    val deadline: String?
)

interface TendersRepository {
    suspend fun list(): AppResult<List<TenderItem>>
}

class RealTendersRepository(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : TendersRepository {
    override suspend fun list(): AppResult<List<TenderItem>> =
        safeApiCall(errors, { api.appelsDOffres.lister9(page = 0, size = 50) }) { page ->
            (page.content ?: emptyList()).map { it.toItem() }
        }
}

private fun AppelOffresResponse.toItem() = TenderItem(
    id = id?.toString() ?: referencePublique ?: "",
    title = titre ?: "(Sans titre)",
    institution = organismeNom ?: "-",
    status = statut ?: "INCONNU",
    deadline = dateLimite
)
