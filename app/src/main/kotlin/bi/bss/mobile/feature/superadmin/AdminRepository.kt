package bi.bss.mobile.feature.superadmin

import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.DecisionRequete
import bi.bss.mobile.core.network.model.DecisionRequeteDecision
import bi.bss.mobile.core.network.model.VerificationRequete
import bi.bss.mobile.core.network.model.VerificationRequeteResultat
import bi.bss.mobile.core.network.safeApiCall
import bi.bss.mobile.core.network.safeApiCallUnit

data class AdminPublicAdminRequest(
    val id: Long,
    val reference: String,
    val applicantName: String,
    val institution: String,
    val type: String,
    val status: String,
    val date: String?
)

interface AdminRepository {
    suspend fun listPublicAdminRequests(): AppResult<List<AdminPublicAdminRequest>>
    suspend fun verify(id: Long, resultat: VerificationRequeteResultat, observations: String?): AppResult<Unit>
    suspend fun decide(id: Long, decision: DecisionRequeteDecision, motif: String?): AppResult<Unit>
}

class RealAdminRepository(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : AdminRepository {
    override suspend fun listPublicAdminRequests(): AppResult<List<AdminPublicAdminRequest>> =
        safeApiCall(errors, { api.agentsPublics.listerDemandes1() }) { list ->
            list.map { it.toItem() }
        }

    override suspend fun verify(id: Long, resultat: VerificationRequeteResultat, observations: String?): AppResult<Unit> =
        safeApiCallUnit(errors) {
            api.agentsPublics.verifier1(id, VerificationRequete(resultat = resultat, observations = observations))
        }

    override suspend fun decide(id: Long, decision: DecisionRequeteDecision, motif: String?): AppResult<Unit> =
        safeApiCallUnit(errors) {
            api.agentsPublics.decider3(id, DecisionRequete(decision = decision, motif = motif))
        }
}

private fun bi.bss.mobile.core.network.model.DemandeReponse.toItem() = AdminPublicAdminRequest(
    id = id ?: 0L,
    reference = reference ?: "-",
    applicantName = utilisateurEmail ?: "-",
    institution = institutionNom ?: "-",
    type = typeDemande?.name ?: "-",
    status = statut?.name ?: "EN_ATTENTE",
    date = dateCreation
)
