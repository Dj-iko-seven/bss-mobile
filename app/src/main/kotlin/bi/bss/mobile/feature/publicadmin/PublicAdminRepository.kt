package bi.bss.mobile.feature.publicadmin

import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.common.AppError
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.ChangementStatutRequete
import bi.bss.mobile.core.network.model.ChangementStatutRequeteStatut
import bi.bss.mobile.core.network.model.DemandeReponse
import bi.bss.mobile.core.network.model.DemandeRequete
import bi.bss.mobile.core.network.model.DemandeRequeteTypeDemande
import bi.bss.mobile.core.network.model.InformationReponse
import bi.bss.mobile.core.network.model.InformationRequete
import bi.bss.mobile.core.network.model.InformationRequeteStatut
import bi.bss.mobile.core.network.model.MessageReponse
import bi.bss.mobile.core.network.model.MessageRequete
import bi.bss.mobile.core.network.model.ProfilReponse
import bi.bss.mobile.core.network.model.ServiceReponse
import bi.bss.mobile.core.network.model.ServiceRequete
import bi.bss.mobile.core.network.model.TableauDeBordResponse
import bi.bss.mobile.core.network.safeApiCall
import bi.bss.mobile.feature.publicservices.PublicServiceItem

data class PublicAdminDashboardData(
    val profile: ProfilReponse?,
    val institutionId: Long?,
    val institutionName: String?,
    val myRequests: List<DemandeReponse>,
    val scopedTickets: List<DemandeReponse>,
    val scopedServices: List<PublicServiceItem>,
    val scopedServiceResponses: List<ServiceReponse>,
    val scopedInformation: List<InformationReponse>,
    val stats: TableauDeBordResponse?
)

interface PublicAdminRepository {
    suspend fun dashboard(): AppResult<PublicAdminDashboardData>
    suspend fun submitRequest(type: DemandeRequeteTypeDemande, titre: String, description: String): AppResult<DemandeReponse>
    suspend fun createService(institutionId: Long, request: ServiceRequete): AppResult<ServiceReponse>
    suspend fun updateService(id: Long, request: ServiceRequete): AppResult<ServiceReponse>
    suspend fun createInformation(institutionId: Long, request: InformationRequete): AppResult<InformationReponse>
    suspend fun updateInformation(id: Long, request: InformationRequete): AppResult<InformationReponse>
    suspend fun publishInformation(id: Long): AppResult<InformationReponse>
    suspend fun replyToTicket(id: Long, text: String): AppResult<MessageReponse>
    suspend fun updateTicketStatus(id: Long, status: ChangementStatutRequeteStatut): AppResult<DemandeReponse>
}

class RealPublicAdminRepository(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : PublicAdminRepository {
    override suspend fun dashboard(): AppResult<PublicAdminDashboardData> {
        val profileResult = safeApiCall(errors, { api.agentsPublics.profilCourant3() }) { it }
        if (profileResult !is AppResult.Success) {
            return when (profileResult) {
                is AppResult.Error -> profileResult
                AppResult.Loading -> AppResult.Loading
                else -> AppResult.Error(AppError(message = "Profil institutionnel indisponible."))
            }
        }

        val profile = profileResult.data
        val institutionId = profile.institutionId
        val requestsResult = safeApiCall(errors, { api.agentsPublics.listerMesDemandes1() }) { it }
        val ticketsResult = institutionId?.let { id ->
            safeApiCall(errors, { api.assistance.listerDemandes(institutionId = id) }) { it }
        }
        val servicesResult = safeApiCall(errors, {
            api.servicesPublics.listerPublies1(institutionId = institutionId)
        }) { it }
        val informationResult = safeApiCall(errors, {
            api.servicesPublics.listerPubliees1(institutionId = institutionId)
        }) { it }
        val statsResult = safeApiCall(errors, { api.statistiques.tableauDeBord() }) { it }

        val services = (servicesResult as? AppResult.Success)?.data.orEmpty()
            .filter { it.institutionId == institutionId }
        val information = (informationResult as? AppResult.Success)?.data.orEmpty()
            .filter { it.institutionId == institutionId }
        return AppResult.Success(
            PublicAdminDashboardData(
                profile = profile,
                institutionId = institutionId,
                institutionName = profile.institutionNom,
                myRequests = (requestsResult as? AppResult.Success)?.data.orEmpty(),
                scopedTickets = (ticketsResult as? AppResult.Success)?.data.orEmpty()
                    .filter { it.institutionId == institutionId },
                scopedServices = services.map { it.toPublicItem() },
                scopedServiceResponses = services,
                scopedInformation = information,
                stats = (statsResult as? AppResult.Success)?.data
            )
        )
    }

    override suspend fun submitRequest(
        type: DemandeRequeteTypeDemande,
        titre: String,
        description: String
    ): AppResult<DemandeReponse> = safeApiCall(errors, {
        api.agentsPublics.soumettre(DemandeRequete(typeDemande = type, titre = titre, description = description))
    }) { it }

    override suspend fun createService(institutionId: Long, request: ServiceRequete): AppResult<ServiceReponse> =
        safeApiCall(errors, { api.servicesPublics.creer2(request.copy(institutionId = institutionId)) }) { it }

    override suspend fun updateService(id: Long, request: ServiceRequete): AppResult<ServiceReponse> =
        safeApiCall(errors, { api.servicesPublics.modifier(id, request) }) { it }

    override suspend fun createInformation(institutionId: Long, request: InformationRequete): AppResult<InformationReponse> =
        safeApiCall(errors, { api.servicesPublics.creer10(request.copy(institutionId = institutionId)) }) { it }

    override suspend fun updateInformation(id: Long, request: InformationRequete): AppResult<InformationReponse> =
        safeApiCall(errors, { api.servicesPublics.modifier3(id, request) }) { it }

    override suspend fun publishInformation(id: Long): AppResult<InformationReponse> =
        safeApiCall(errors, { api.servicesPublics.changerStatut3(id, InformationRequeteStatut.PUBLIE.name) }) { it }

    override suspend fun replyToTicket(id: Long, text: String): AppResult<MessageReponse> =
        safeApiCall(errors, { api.assistance.ajouterMessageAdmin(id, MessageRequete(contenu = text, estInterne = false)) }) { it }

    override suspend fun updateTicketStatus(id: Long, status: ChangementStatutRequeteStatut): AppResult<DemandeReponse> =
        safeApiCall(errors, { api.assistance.changerStatut4(id, ChangementStatutRequete(status)) }) { it }
}

private fun ServiceReponse.toPublicItem() = PublicServiceItem(
    id = id ?: 0L,
    name = nom ?: "(Sans nom)",
    institution = institutionNom ?: "-",
    status = statut?.name ?: "INCONNU",
    category = categorieLibelle,
    description = description
)
