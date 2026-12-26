package bi.bss.mobile.feature.account

import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.ChangementMotDePasseRequete
import bi.bss.mobile.core.network.model.DocumentDemandeRequete
import bi.bss.mobile.core.network.model.MiseAJourProfilRequete
import bi.bss.mobile.core.network.model.PreferenceLangueRequete
import bi.bss.mobile.core.network.model.PreferenceRequete
import bi.bss.mobile.core.network.model.PreferenceRequeteCanal
import bi.bss.mobile.core.network.model.UtilisateurReponse
import bi.bss.mobile.core.network.model.VerifierCodeRequete
import bi.bss.mobile.core.network.safeApiCall
import bi.bss.mobile.core.network.safeApiCallUnit
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

data class AccountProfile(
    val id: Long?,
    val referencePublique: String?,
    val email: String?,
    val telephone: String?,
    val statutCompte: String?,
    val roles: List<String>,
    val emailVerifie: Boolean,
    val telephoneVerifie: Boolean,
    val codeLangue: String?
)

data class NotificationPref(
    val id: Long?,
    val typeNotification: String?,
    val canal: String?,
    val estActif: Boolean
)

data class AdminRequest(
    val id: Long,
    val reference: String?,
    val statut: String?,
    val type: String?,
    val date: String?
)

data class SessionInfo(
    val id: Long,
    val appareil: String?,
    val adresseIp: String?,
    val dateCreation: String?,
    val dateExpiration: String?
)

interface AccountRepository {
    suspend fun me(): AppResult<AccountProfile>
    suspend fun updateProfile(telephone: String?, codeLangue: String?): AppResult<AccountProfile>
    suspend fun changePassword(ancien: String, nouveau: String): AppResult<Unit>
    suspend fun requestEmailVerification(): AppResult<Unit>
    suspend fun confirmEmailVerification(code: String): AppResult<Unit>
    suspend fun requestPhoneVerification(): AppResult<Unit>
    suspend fun confirmPhoneVerification(code: String): AppResult<Unit>
    suspend fun notificationPreferences(): AppResult<List<NotificationPref>>
    suspend fun setNotificationPreference(type: String, canal: PreferenceRequeteCanal, estActif: Boolean): AppResult<Unit>
    suspend fun setLanguagePreference(codeLangue: String): AppResult<Unit>
    suspend fun myPublicAdminRequests(): AppResult<List<AdminRequest>>
    suspend fun attachDocumentToRequest(demandeId: Long, typeDocumentId: Long, nom: String, bytes: ByteArray, typeJustificatif: String): AppResult<Unit>
    suspend fun sessions(): AppResult<List<SessionInfo>>
    suspend fun revokeSession(id: Long): AppResult<Unit>
}

class RealAccountRepository(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : AccountRepository {

    override suspend fun me(): AppResult<AccountProfile> =
        safeApiCall(errors, { api.authentification.profilCourant2() }) { it.toProfile() }

    override suspend fun updateProfile(telephone: String?, codeLangue: String?): AppResult<AccountProfile> =
        safeApiCall(errors, {
            api.authentification.mettreAJourProfil2(
                MiseAJourProfilRequete(telephone = telephone, codeLangue = codeLangue)
            )
        }) { it.toProfile() }

    override suspend fun changePassword(ancien: String, nouveau: String): AppResult<Unit> =
        safeApiCallUnit(errors) {
            api.authentification.changerMotDePasse(
                ChangementMotDePasseRequete(ancienMotDePasse = ancien, nouveauMotDePasse = nouveau)
            )
        }

    override suspend fun requestEmailVerification(): AppResult<Unit> =
        safeApiCallUnit(errors) { api.authentification.demanderVerificationEmail() }

    override suspend fun confirmEmailVerification(code: String): AppResult<Unit> =
        safeApiCallUnit(errors) { api.authentification.confirmerVerificationEmail(VerifierCodeRequete(code = code)) }

    override suspend fun requestPhoneVerification(): AppResult<Unit> =
        safeApiCallUnit(errors) { api.authentification.demanderVerificationTelephone() }

    override suspend fun confirmPhoneVerification(code: String): AppResult<Unit> =
        safeApiCallUnit(errors) { api.authentification.confirmerVerificationTelephone(VerifierCodeRequete(code = code)) }

    override suspend fun notificationPreferences(): AppResult<List<NotificationPref>> =
        safeApiCall(errors, { api.notifications.listerPreferences() }) { list ->
            list.map {
                NotificationPref(it.id, it.typeNotification, it.canal?.name, it.estActif ?: false)
            }
        }

    override suspend fun setNotificationPreference(type: String, canal: PreferenceRequeteCanal, estActif: Boolean): AppResult<Unit> =
        safeApiCallUnit(errors) {
            api.notifications.definirPreference(
                PreferenceRequete(typeNotification = type, canal = canal, estActif = estActif)
            )
        }

    override suspend fun setLanguagePreference(codeLangue: String): AppResult<Unit> =
        safeApiCallUnit(errors) {
            api.langues.definirPreference1(PreferenceLangueRequete(codeLangue = codeLangue))
        }

    override suspend fun myPublicAdminRequests(): AppResult<List<AdminRequest>> =
        safeApiCall(errors, { api.agentsPublics.listerMesDemandes1() }) { list ->
            list.map {
                AdminRequest(it.id ?: 0L, it.reference, it.statut?.name, it.typeDemande?.name, it.dateCreation)
            }
        }

    override suspend fun attachDocumentToRequest(
        demandeId: Long,
        typeDocumentId: Long,
        nom: String,
        bytes: ByteArray,
        typeJustificatif: String
    ): AppResult<Unit> = try {
        val part = MultipartBody.Part.createFormData(
            "fichier", nom, bytes.toRequestBody("application/octet-stream".toMediaType())
        )
        when (val uploaded = safeApiCall(errors, { api.documents.deposer(typeDocumentId, nom, part) }) { it }) {
            is AppResult.Error -> uploaded
            is AppResult.Success -> {
                val documentId = uploaded.data.id
                    ?: return AppResult.Error(bi.bss.mobile.core.common.AppError(code = "EMPTY_RESPONSE", message = "Identifiant du document absent."))
                safeApiCallUnit(errors) {
                    api.agentsPublics.ajouterDocument1(
                        demandeId,
                        DocumentDemandeRequete(documentId = documentId, typeJustificatif = typeJustificatif)
                    )
                }
            }
            AppResult.Loading -> AppResult.Error(bi.bss.mobile.core.common.AppError(code = "UNKNOWN", message = "Erreur inconnue."))
        }
    } catch (e: Exception) {
        AppResult.Error(errors.unexpectedError(e))
    }

    override suspend fun sessions(): AppResult<List<SessionInfo>> =
        safeApiCall(errors, { api.authentification.listerSessions() }) { list ->
            list.mapNotNull {
                it.id?.let { id ->
                    SessionInfo(id, it.appareil, it.adresseIp, it.dateCreation, it.dateExpiration)
                }
            }
        }

    override suspend fun revokeSession(id: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.authentification.revoquerSession(id) }
}

private fun UtilisateurReponse.toProfile() = AccountProfile(
    id = id,
    referencePublique = referencePublique,
    email = email,
    telephone = telephone,
    statutCompte = statutCompte?.name,
    roles = roles.orEmpty(),
    emailVerifie = emailVerifie ?: false,
    telephoneVerifie = telephoneVerifie ?: false,
    codeLangue = codeLangue
)
