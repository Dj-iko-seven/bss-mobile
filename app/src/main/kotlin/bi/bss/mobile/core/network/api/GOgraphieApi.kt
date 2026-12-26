package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Géographie (depuis bss-openapi.json). */
interface GOgraphieApi {
    @POST("api/geographie/zones")
    suspend fun creerZone(
        @Body body: ZoneRequete
    ): Response<ZoneReponse>

    @POST("api/geographie/provinces")
    suspend fun creerProvince(
        @Body body: ProvinceRequete
    ): Response<ProvinceReponse>

    @POST("api/geographie/localisations")
    suspend fun creerLocalisation(
        @Body body: LocalisationRequete
    ): Response<LocalisationReponse>

    @POST("api/geographie/communes")
    suspend fun creerCommune(
        @Body body: CommuneRequete
    ): Response<CommuneReponse>

    @POST("api/geographie/collines")
    suspend fun creerColline(
        @Body body: CollineRequete
    ): Response<CollineReponse>

    @GET("api/public/geographie/zones/{id}/collines")
    suspend fun collines(
        @Path("id") id: Long
    ): Response<List<CollineReponse>>

    @GET("api/public/geographie/provinces")
    suspend fun provinces(
    ): Response<List<ProvinceReponse>>

    @GET("api/public/geographie/provinces/{id}/communes")
    suspend fun communes(
        @Path("id") id: Long
    ): Response<List<CommuneReponse>>

    @GET("api/public/geographie/localisations")
    suspend fun localisations(
        @Query("communeId") communeId: Long? = null
    ): Response<List<LocalisationReponse>>

    @GET("api/public/geographie/communes/{id}/zones")
    suspend fun zones(
        @Path("id") id: Long
    ): Response<List<ZoneReponse>>

}