package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Vérification entreprises (depuis bss-openapi.json). */
interface VRificationEntreprisesApi {
    @GET("api/verifications-entreprises/demandes")
    suspend fun mesDemandes(
    ): Response<List<DemandeVerificationResponse>>

    @POST("api/verifications-entreprises/demandes")
    suspend fun creer(
        @Body body: CreerDemandeVerificationRequest
    ): Response<DemandeVerificationResponse>

    @POST("api/verifications-entreprises/demandes/{id}/documents")
    suspend fun attacherDocument(
        @Path("id") id: Long,
        @Body body: AttacherDocumentDemandeRequest
    ): Response<DemandeVerificationResponse>

    @POST("api/verifications-entreprises/demandes/{id}/decider")
    suspend fun decider(
        @Path("id") id: Long,
        @Body body: DeciderDemandeVerificationRequest
    ): Response<DemandeVerificationResponse>

    @GET("api/verifications-entreprises/demandes/{id}/historique")
    suspend fun historique(
        @Path("id") id: Long
    ): Response<List<HistoriqueDecisionResponse>>

}