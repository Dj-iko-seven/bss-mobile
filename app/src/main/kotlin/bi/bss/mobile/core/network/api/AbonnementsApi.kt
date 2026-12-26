package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Abonnements (depuis bss-openapi.json). */
interface AbonnementsApi {
    @POST("api/abonnements/souscrire/{formuleId}")
    suspend fun souscrire(
        @Path("formuleId") formuleId: Long
    ): Response<Souscription>

    @GET("api/abonnements/formules")
    suspend fun formules(
    ): Response<List<FormuleAbonnement>>

}