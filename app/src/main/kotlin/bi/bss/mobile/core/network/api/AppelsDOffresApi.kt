package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Appels d’offres (depuis bss-openapi.json). */
interface AppelsDOffresApi {
    @GET("api/appels-offres")
    suspend fun lister9(
        @Query("page") page: Int? = null, @Query("size") size: Int? = null, @Query("sort") sort: List<String>? = null
    ): Response<PageAppelOffresResponse>

    @POST("api/appels-offres")
    suspend fun creer12(
        @Body body: CreerAppelOffresRequest
    ): Response<AppelOffresResponse>

    @POST("api/appels-offres/{id}/publier")
    suspend fun publier2(
        @Path("id") id: Long
    ): Response<AppelOffresResponse>

}
