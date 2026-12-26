package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Institutions (depuis bss-openapi.json). */
interface InstitutionsApi {
    @GET("api/institutions/{id}")
    suspend fun consulter(
        @Path("id") id: Long
    ): Response<InstitutionReponse>

    @PUT("api/institutions/{id}")
    suspend fun modifier2(
        @Path("id") id: Long,
        @Body body: InstitutionRequete
    ): Response<InstitutionReponse>

    @DELETE("api/institutions/{id}")
    suspend fun supprimer3(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @GET("api/institutions")
    suspend fun lister7(
    ): Response<List<InstitutionReponse>>

    @POST("api/institutions")
    suspend fun creer9(
        @Body body: InstitutionRequete
    ): Response<InstitutionReponse>

    @GET("api/public/institutions")
    suspend fun listerPubliques(
    ): Response<List<InstitutionReponse>>

    @GET("api/public/institutions/{id}")
    suspend fun consulterPublic(
        @Path("id") id: Long
    ): Response<InstitutionReponse>

}