package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Opportunités (depuis bss-openapi.json). */
interface OpportunitSApi {
    @GET("api/opportunites")
    suspend fun lister3(
        @Query("page") page: Int? = null, @Query("size") size: Int? = null, @Query("sort") sort: List<String>? = null
    ): Response<PageOpportuniteResponse>

    @POST("api/opportunites")
    suspend fun creer5(
        @Body body: CreerOpportuniteRequest
    ): Response<OpportuniteResponse>

    @POST("api/opportunites/{id}/publier")
    suspend fun publier(
        @Path("id") id: Long
    ): Response<OpportuniteResponse>

    @POST("api/opportunites/candidatures")
    suspend fun postuler(
        @Body body: CreerCandidatureRequest
    ): Response<CandidatureOpportunite>

    @GET("api/opportunites/candidatures/me")
    suspend fun mesCandidatures(
    ): Response<List<CandidatureOpportunite>>

}
