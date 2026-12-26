package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Géolocalisation (depuis bss-openapi.json). */
interface GOlocalisationApi {
    @GET("api/geolocalisation/provinces")
    suspend fun listerProvinces(
    ): Response<List<Province>>

    @GET("api/geolocalisation/communes")
    suspend fun listerCommunes(
        @Query("provinceId") provinceId: Long? = null
    ): Response<List<Commune>>

}