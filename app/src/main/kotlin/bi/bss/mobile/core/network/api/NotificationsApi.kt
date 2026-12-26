package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Notifications (depuis bss-openapi.json). */
interface NotificationsApi {
    @GET("api/notifications/preferences")
    suspend fun listerPreferences(
    ): Response<List<PreferenceReponse>>

    @PUT("api/notifications/preferences")
    suspend fun definirPreference(
        @Body body: PreferenceRequete
    ): Response<PreferenceReponse>

    @PATCH("api/notifications/{id}/lue")
    suspend fun marquerCommeLue(
        @Path("id") id: Long
    ): Response<NotificationReponse>

    @GET("api/notifications")
    suspend fun lister12(
    ): Response<List<NotificationReponse>>

    @GET("api/notifications/non-lues/compteur")
    suspend fun compterNonLues(
    ): Response<CompteurReponse>

}