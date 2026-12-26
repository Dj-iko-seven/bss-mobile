package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Agents publics (depuis bss-openapi.json). */
interface AgentsPublicsApi {
    @GET("api/admin-public/moi")
    suspend fun profilCourant3(
    ): Response<ProfilReponse>

    @PUT("api/admin-public/moi")
    suspend fun mettreAJourProfil3(
        @Body body: ProfilRequete
    ): Response<ProfilReponse>

    @GET("api/admin-public/demandes")
    suspend fun listerDemandes1(
        @Query("statut") statut: String? = null
    ): Response<List<DemandeReponse>>

    @POST("api/admin-public/demandes")
    suspend fun soumettre(
        @Body body: DemandeRequete
    ): Response<DemandeReponse>

    @POST("api/admin-public/demandes/{id}/verifications")
    suspend fun verifier1(
        @Path("id") id: Long,
        @Body body: VerificationRequete
    ): Response<DemandeReponse>

    @POST("api/admin-public/demandes/{id}/decisions")
    suspend fun decider3(
        @Path("id") id: Long,
        @Body body: DecisionRequete
    ): Response<DemandeReponse>

    @GET("api/admin-public/demandes/moi/{id}/documents")
    suspend fun listerMesDocuments(
        @Path("id") id: Long
    ): Response<List<DocumentDemandeReponse>>

    @POST("api/admin-public/demandes/moi/{id}/documents")
    suspend fun ajouterDocument1(
        @Path("id") id: Long,
        @Body body: DocumentDemandeRequete
    ): Response<DocumentDemandeReponse>

    @GET("api/admin-public/profils")
    suspend fun listerProfils(
        @Query("institutionId") institutionId: Long? = null
    ): Response<List<ProfilReponse>>

    @GET("api/admin-public/demandes/{id}")
    suspend fun consulter6(
        @Path("id") id: Long
    ): Response<DemandeReponse>

    @GET("api/admin-public/demandes/{id}/documents")
    suspend fun listerDocuments1(
        @Path("id") id: Long
    ): Response<List<DocumentDemandeReponse>>

    @GET("api/admin-public/demandes/moi")
    suspend fun listerMesDemandes1(
    ): Response<List<DemandeReponse>>

}