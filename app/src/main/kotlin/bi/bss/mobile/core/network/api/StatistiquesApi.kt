package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Statistiques (depuis bss-openapi.json). */
interface StatistiquesApi {
    @GET("api/statistiques/tableau-de-bord")
    suspend fun tableauDeBord(
    ): Response<TableauDeBordResponse>

}