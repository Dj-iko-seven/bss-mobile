package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Profils (depuis bss-openapi.json). */
interface ProfilsApi {
    @GET("api/entreprises/moi")
    suspend fun profilCourant(
    ): Response<ProfilEntrepriseReponse>

    @PUT("api/entreprises/moi")
    suspend fun mettreAJourProfil(
        @Body body: ProfilEntrepriseRequete
    ): Response<ProfilEntrepriseReponse>

    @GET("api/citoyens/moi")
    suspend fun profilCourant1(
    ): Response<ProfilCitoyenReponse>

    @PUT("api/citoyens/moi")
    suspend fun mettreAJourProfil1(
        @Body body: ProfilCitoyenRequete
    ): Response<ProfilCitoyenReponse>

    @PUT("api/citoyens/moi/localisation")
    suspend fun mettreAJourLocalisation(
        @Body body: LocalisationCitoyenRequete
    ): Response<ProfilCitoyenReponse>

    @PUT("api/citoyens/moi/competences/{id}")
    suspend fun modifierCompetence(
        @Path("id") id: Long,
        @Body body: CompetenceRequete
    ): Response<CompetenceReponse>

    @DELETE("api/citoyens/moi/competences/{id}")
    suspend fun supprimerCompetence(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @POST("api/specialites")
    suspend fun creer1(
        @Body body: SpecialiteProfessionnelleRequete
    ): Response<SpecialiteProfessionnelleReponse>

    @POST("api/entreprises/{id}/verifications")
    suspend fun verifier(
        @Path("id") id: Long,
        @Body body: VerificationEntrepriseRequete
    ): Response<ProfilEntrepriseReponse>

    @POST("api/entreprises/{id}/decisions")
    suspend fun decider2(
        @Path("id") id: Long,
        @Body body: DecisionEntrepriseRequete
    ): Response<ProfilEntrepriseReponse>

    @GET("api/citoyens/moi/specialites")
    suspend fun listerSpecialites1(
    ): Response<List<SpecialiteReponse>>

    @POST("api/citoyens/moi/specialites")
    suspend fun ajouterSpecialite1(
        @Body body: SpecialiteRequete
    ): Response<SpecialiteReponse>

    @GET("api/citoyens/moi/competences")
    suspend fun listerCompetences(
    ): Response<List<CompetenceReponse>>

    @POST("api/citoyens/moi/competences")
    suspend fun ajouterCompetence(
        @Body body: CompetenceRequete
    ): Response<CompetenceReponse>

    @GET("api/public/specialites")
    suspend fun lister11(
    ): Response<List<SpecialiteProfessionnelleReponse>>

    @GET("api/entreprises")
    suspend fun lister14(
        @Query("statut") statut: String? = null
    ): Response<List<ProfilEntrepriseReponse>>

    @GET("api/entreprises/{id}")
    suspend fun consulter3(
        @Path("id") id: Long
    ): Response<ProfilEntrepriseReponse>

    @GET("api/citoyens")
    suspend fun lister15(
    ): Response<List<ProfilCitoyenReponse>>

    @GET("api/citoyens/{id}")
    suspend fun consulter5(
        @Path("id") id: Long
    ): Response<ProfilCitoyenReponse>

    @DELETE("api/citoyens/moi/specialites/{id}")
    suspend fun supprimerSpecialite1(
        @Path("id") id: Long
    ): Response<MessageResponse>

}