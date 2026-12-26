package bi.bss.mobile.feature.opportunities

import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.CompetenceRequete
import bi.bss.mobile.core.network.model.CompetenceRequeteNiveau
import bi.bss.mobile.core.network.model.CreerCandidatureRequest
import bi.bss.mobile.core.network.model.OpportuniteResponse
import bi.bss.mobile.core.network.model.SpecialiteProfessionnelleReponse
import bi.bss.mobile.core.network.model.SpecialiteRequete
import bi.bss.mobile.core.network.safeApiCall
import bi.bss.mobile.core.network.safeApiCallUnit

data class OpportunityItem(
    val id: Long,
    val title: String,
    val official: Boolean = true,
    val status: String,
    val organization: String? = null,
    val reason: String? = null,
    val score: Double? = null,
    val description: String? = null,
    val deadline: String? = null
)

data class SkillItem(val id: Long, val label: String?, val level: String?)
data class SpecialtyItem(val id: Long, val label: String?, val specialtyId: Long? = null)
data class ApplicationItem(val id: Long, val title: String?, val status: String?)

interface OpportunitiesRepository {
    suspend fun listAll(): AppResult<List<OpportunityItem>>
    suspend fun listForMe(): AppResult<List<OpportunityItem>>
    suspend fun apply(opportuniteId: Long, message: String?): AppResult<Unit>
    suspend fun myApplications(): AppResult<List<ApplicationItem>>
    suspend fun mySkills(): AppResult<List<SkillItem>>
    suspend fun addSkill(libelle: String, niveau: CompetenceRequeteNiveau): AppResult<Unit>
    suspend fun deleteSkill(id: Long): AppResult<Unit>
    suspend fun mySpecialties(): AppResult<List<SpecialtyItem>>
    suspend fun publicSpecialties(): AppResult<List<SpecialtyItem>>
    suspend fun addSpecialty(specialiteId: Long): AppResult<Unit>
    suspend fun deleteSpecialty(id: Long): AppResult<Unit>
}

class RealOpportunitiesRepository(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : OpportunitiesRepository {
    override suspend fun listAll(): AppResult<List<OpportunityItem>> =
        safeApiCall(errors, { api.opportunits.lister3(page = 0, size = 50) }) { page ->
            (page.content ?: emptyList()).map { it.toItem() }
        }

    override suspend fun listForMe(): AppResult<List<OpportunityItem>> =
        safeApiCall(errors, { api.recommandations.pourMoi() }) { list ->
            list.mapNotNull { rec ->
                val opp = rec.opportunite ?: return@mapNotNull null
                OpportunityItem(
                    id = opp.id ?: 0L,
                    title = opp.titre ?: "(Sans titre)",
                    status = opp.statut ?: "INCONNU",
                    organization = opp.organisationNom,
                    reason = rec.explication,
                    score = rec.score,
                    description = opp.description,
                    deadline = opp.dateLimite
                )
            }
        }

    override suspend fun apply(opportuniteId: Long, message: String?): AppResult<Unit> =
        safeApiCallUnit(errors) {
            api.opportunits.postuler(CreerCandidatureRequest(opportuniteId = opportuniteId, message = message))
        }

    override suspend fun myApplications(): AppResult<List<ApplicationItem>> =
        safeApiCall(errors, { api.opportunits.mesCandidatures() }) { list ->
            list.map { ApplicationItem(it.id ?: 0L, it.opportunite?.titre, it.statut ?: "EN_ATTENTE") }
        }

    override suspend fun mySkills(): AppResult<List<SkillItem>> =
        safeApiCall(errors, { api.profils.listerCompetences() }) { list ->
            list.map { SkillItem(it.id ?: 0L, it.libelle, it.niveau?.name) }
        }

    override suspend fun addSkill(libelle: String, niveau: CompetenceRequeteNiveau): AppResult<Unit> =
        safeApiCallUnit(errors) {
            api.profils.ajouterCompetence(CompetenceRequete(libelle = libelle, niveau = niveau))
        }

    override suspend fun deleteSkill(id: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.profils.supprimerCompetence(id) }

    override suspend fun mySpecialties(): AppResult<List<SpecialtyItem>> =
        safeApiCall(errors, { api.profils.listerSpecialites1() }) { list ->
            list.mapNotNull { it.id?.let { id -> SpecialtyItem(id, it.libelle, it.specialiteId) } }
        }

    override suspend fun publicSpecialties(): AppResult<List<SpecialtyItem>> =
        safeApiCall(errors, { api.profils.lister11() }) { list ->
            list.mapNotNull { it.toSpecialty() }
        }

    override suspend fun addSpecialty(specialiteId: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.profils.ajouterSpecialite1(SpecialiteRequete(specialiteId = specialiteId)) }

    override suspend fun deleteSpecialty(id: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.profils.supprimerSpecialite1(id) }
}

private fun OpportuniteResponse.toItem() = OpportunityItem(
    id = id ?: 0L,
    title = titre ?: "(Sans titre)",
    status = statut ?: "INCONNU",
    organization = organisationNom,
    description = description,
    deadline = dateLimite
)

private fun SpecialiteProfessionnelleReponse.toSpecialty(): SpecialtyItem? {
    val id = id ?: return null
    return SpecialtyItem(id, libelle ?: description, id)
}
