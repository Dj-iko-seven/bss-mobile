package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Recommandations (depuis bss-openapi.json). */
interface RecommandationsApi {
    @GET("api/recommandations/pour-moi")
    suspend fun pourMoi(
    ): Response<List<Recommandation>>

}