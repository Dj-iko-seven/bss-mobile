package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Authentification (depuis bss-openapi.json). */
interface AuthentificationApi {
    @PUT("api/auth/mot-de-passe")
    suspend fun changerMotDePasse(
        @Body body: ChangementMotDePasseRequete
    ): Response<MessageResponse>

    @GET("api/auth/moi")
    suspend fun profilCourant2(
    ): Response<UtilisateurReponse>

    @PUT("api/auth/moi")
    suspend fun mettreAJourProfil2(
        @Body body: MiseAJourProfilRequete
    ): Response<UtilisateurReponse>

    @POST("api/auth/verification/telephone/demander")
    suspend fun demanderVerificationTelephone(
    ): Response<MessageResponse>

    @POST("api/auth/verification/telephone/confirmer")
    suspend fun confirmerVerificationTelephone(
        @Body body: VerifierCodeRequete
    ): Response<MessageResponse>

    @POST("api/auth/verification/email/demander")
    suspend fun demanderVerificationEmail(
    ): Response<MessageResponse>

    @POST("api/auth/verification/email/confirmer")
    suspend fun confirmerVerificationEmail(
        @Body body: VerifierCodeRequete
    ): Response<MessageResponse>

    @POST("api/auth/mot-de-passe/reinitialiser")
    suspend fun reinitialiser(
        @Body body: ReinitialisationMotDePasseRequete
    ): Response<MessageResponse>

    @POST("api/auth/mot-de-passe/oublie")
    suspend fun demanderReinitialisation(
        @Body body: MotDePasseOublieRequete
    ): Response<MessageResponse>

    @POST("api/auth/inscription")
    suspend fun inscrire(
        @Body body: InscriptionUnifieeRequete
    ): Response<InscriptionReponse>

    @POST("api/auth/inscription/entreprise")
    suspend fun inscrireEntreprise(
        @Body body: InscriptionEntrepriseRequete
    ): Response<UtilisateurReponse>

    @POST("api/auth/inscription/citoyen")
    suspend fun inscrireCitoyen(
        @Body body: InscriptionCitoyenRequete
    ): Response<UtilisateurReponse>

    @POST("api/auth/deconnexion")
    suspend fun deconnecter(
    ): Response<MessageResponse>

    @POST("api/auth/connexion")
    suspend fun connecter(
        @Body body: ConnexionRequete
    ): Response<JetonReponse>

    @GET("api/auth/sessions")
    suspend fun listerSessions(
    ): Response<List<SessionReponse>>

    @GET("api/auth/inscription/options")
    suspend fun optionsInscription(
    ): Response<List<OptionInscription>>

    @DELETE("api/auth/sessions/{id}")
    suspend fun revoquerSession(
        @Path("id") id: Long
    ): Response<MessageResponse>

}