package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Langues (depuis bss-openapi.json). */
interface LanguesApi {
    @GET("api/langues/preference")
    suspend fun preferenceCourante(
    ): Response<PreferenceLangueReponse>

    @PUT("api/langues/preference")
    suspend fun definirPreference1(
        @Body body: PreferenceLangueRequete
    ): Response<PreferenceLangueReponse>

    @POST("api/traductions")
    suspend fun creerTraduction(
        @Body body: TraductionRequete
    ): Response<TraductionReponse>

    @POST("api/langues")
    suspend fun creerLangue(
        @Body body: LangueRequete
    ): Response<LangueReponse>

    @GET("api/public/traductions/{codeLangue}")
    suspend fun listerTraductions(
        @Path("codeLangue") codeLangue: String
    ): Response<List<TraductionReponse>>

    @GET("api/public/traductions/{codeLangue}/{cle}")
    suspend fun traduire(
        @Path("codeLangue") codeLangue: String,
        @Path("cle") cle: String
    ): Response<TraductionReponse>

    @GET("api/public/langues")
    suspend fun listerLangues(
    ): Response<List<LangueReponse>>

}