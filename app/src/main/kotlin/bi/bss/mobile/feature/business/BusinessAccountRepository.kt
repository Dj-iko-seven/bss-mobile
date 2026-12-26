package bi.bss.mobile.feature.business

import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.AttacherDocumentDemandeRequest
import bi.bss.mobile.core.network.model.CreerDemandeVerificationRequest
import bi.bss.mobile.core.network.model.DemandeVerificationResponse
import bi.bss.mobile.core.network.model.ActiviteEntrepriseResponse
import bi.bss.mobile.core.network.model.AjouterActiviteEntrepriseRequest
import bi.bss.mobile.core.network.model.AjouterSpecialiteEntrepriseRequest
import bi.bss.mobile.core.network.model.AjouterZoneInterventionRequest
import bi.bss.mobile.core.network.model.SpecialiteEntrepriseResponse
import bi.bss.mobile.core.network.model.ZoneInterventionResponse
import bi.bss.mobile.core.network.model.ProfilEntrepriseReponse
import bi.bss.mobile.core.network.model.ProfilEntrepriseRequete
import bi.bss.mobile.core.network.safeApiCall
import bi.bss.mobile.core.network.safeApiCallUnit
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

interface BusinessAccountRepository {
    suspend fun profile(): AppResult<ProfilEntrepriseReponse>
    suspend fun updateProfile(request: ProfilEntrepriseRequete): AppResult<ProfilEntrepriseReponse>
    suspend fun verificationRequests(): AppResult<List<DemandeVerificationResponse>>
    suspend fun requestVerification(note: String?): AppResult<DemandeVerificationResponse>
    suspend fun attachVerificationDocument(id: Long, documentTypeId: Long, fileName: String, bytes: ByteArray, typePiece: String): AppResult<DemandeVerificationResponse>
    suspend fun specialties(): AppResult<List<SpecialiteEntrepriseResponse>>
    suspend fun addSpecialty(label: String): AppResult<SpecialiteEntrepriseResponse>
    suspend fun deleteSpecialty(id: Long): AppResult<Unit>
    suspend fun activities(): AppResult<List<ActiviteEntrepriseResponse>>
    suspend fun addActivity(label: String, description: String?): AppResult<ActiviteEntrepriseResponse>
    suspend fun deleteActivity(id: Long): AppResult<Unit>
    suspend fun interventionZones(): AppResult<List<ZoneInterventionResponse>>
    suspend fun addInterventionZone(provinceId: Long?, communeId: Long?, label: String?): AppResult<ZoneInterventionResponse>
    suspend fun deleteInterventionZone(id: Long): AppResult<Unit>
}

class RealBusinessAccountRepository(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : BusinessAccountRepository {
    override suspend fun profile(): AppResult<ProfilEntrepriseReponse> =
        safeApiCall(errors, { api.profils.profilCourant() }) { it }

    override suspend fun updateProfile(request: ProfilEntrepriseRequete): AppResult<ProfilEntrepriseReponse> =
        safeApiCall(errors, { api.profils.mettreAJourProfil(request) }) { it }

    override suspend fun verificationRequests(): AppResult<List<DemandeVerificationResponse>> =
        safeApiCall(errors, { api.vrificationEntreprises.mesDemandes() }) { it }

    override suspend fun requestVerification(note: String?): AppResult<DemandeVerificationResponse> =
        safeApiCall(errors, {
            api.vrificationEntreprises.creer(CreerDemandeVerificationRequest(note = note))
        }) { it }

    override suspend fun specialties(): AppResult<List<SpecialiteEntrepriseResponse>> =
        safeApiCall(errors, { api.entreprises.listerSpecialites() }) { it }

    override suspend fun addSpecialty(label: String): AppResult<SpecialiteEntrepriseResponse> =
        safeApiCall(errors, { api.entreprises.ajouterSpecialite(AjouterSpecialiteEntrepriseRequest(libelle = label)) }) { it }

    override suspend fun deleteSpecialty(id: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.entreprises.supprimerSpecialite(id) }

    override suspend fun activities(): AppResult<List<ActiviteEntrepriseResponse>> =
        safeApiCall(errors, { api.entreprises.listerActivites() }) { it }

    override suspend fun addActivity(label: String, description: String?): AppResult<ActiviteEntrepriseResponse> =
        safeApiCall(errors, {
            api.entreprises.ajouterActivite(AjouterActiviteEntrepriseRequest(libelle = label, description = description))
        }) { it }

    override suspend fun deleteActivity(id: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.entreprises.supprimerActivite(id) }

    override suspend fun interventionZones(): AppResult<List<ZoneInterventionResponse>> =
        safeApiCall(errors, { api.entreprises.listerZonesIntervention() }) { it }

    override suspend fun addInterventionZone(provinceId: Long?, communeId: Long?, label: String?): AppResult<ZoneInterventionResponse> =
        safeApiCall(errors, {
            api.entreprises.ajouterZoneIntervention(
                AjouterZoneInterventionRequest(provinceId = provinceId, communeId = communeId, libelleZone = label)
            )
        }) { it }

    override suspend fun deleteInterventionZone(id: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.entreprises.supprimerZoneIntervention(id) }

    override suspend fun attachVerificationDocument(
        id: Long,
        documentTypeId: Long,
        fileName: String,
        bytes: ByteArray,
        typePiece: String
    ): AppResult<DemandeVerificationResponse> {
        val part = MultipartBody.Part.createFormData(
            "fichier", fileName, bytes.toRequestBody("application/octet-stream".toMediaType())
        )
        val uploaded = safeApiCall(errors, {
            api.documents.deposer(documentTypeId, fileName, part)
        }) { it }
        if (uploaded !is AppResult.Success) {
            return when (uploaded) {
                is AppResult.Error -> uploaded
                AppResult.Loading -> AppResult.Loading
                else -> AppResult.Error(bi.bss.mobile.core.common.AppError(code = "EMPTY_RESPONSE", message = "Document non reçu."))
            }
        }
        val documentId = uploaded.data.id ?: return AppResult.Error(
            bi.bss.mobile.core.common.AppError(code = "EMPTY_RESPONSE", message = "Identifiant du document absent.")
        )
        return safeApiCall(errors, {
            api.vrificationEntreprises.attacherDocument(id, AttacherDocumentDemandeRequest(documentId, typePiece))
        }) { it }
    }
}
