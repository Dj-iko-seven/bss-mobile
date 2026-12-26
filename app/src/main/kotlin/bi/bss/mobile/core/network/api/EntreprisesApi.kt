package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Entreprises (depuis bss-openapi.json). */
interface EntreprisesApi {
    @GET("api/entreprises/me")
    suspend fun monProfil(
    ): Response<EntrepriseResponse>

    @PUT("api/entreprises/me")
    suspend fun creerOuMettreAJour(
        @Body body: CreerOuMettreAJourEntrepriseRequest
    ): Response<EntrepriseResponse>

    @GET("api/entreprises/me/zones-intervention")
    suspend fun listerZonesIntervention(
    ): Response<List<ZoneInterventionResponse>>

    @POST("api/entreprises/me/zones-intervention")
    suspend fun ajouterZoneIntervention(
        @Body body: AjouterZoneInterventionRequest
    ): Response<ZoneInterventionResponse>

    @GET("api/entreprises/me/specialites")
    suspend fun listerSpecialites(
    ): Response<List<SpecialiteEntrepriseResponse>>

    @POST("api/entreprises/me/specialites")
    suspend fun ajouterSpecialite(
        @Body body: AjouterSpecialiteEntrepriseRequest
    ): Response<SpecialiteEntrepriseResponse>

    @GET("api/entreprises/me/activites")
    suspend fun listerActivites(
    ): Response<List<ActiviteEntrepriseResponse>>

    @POST("api/entreprises/me/activites")
    suspend fun ajouterActivite(
        @Body body: AjouterActiviteEntrepriseRequest
    ): Response<ActiviteEntrepriseResponse>

    @DELETE("api/entreprises/me/zones-intervention/{id}")
    suspend fun supprimerZoneIntervention(
        @Path("id") id: Long
    ): Response<Unit>

    @DELETE("api/entreprises/me/specialites/{id}")
    suspend fun supprimerSpecialite(
        @Path("id") id: Long
    ): Response<Unit>

    @DELETE("api/entreprises/me/activites/{id}")
    suspend fun supprimerActivite(
        @Path("id") id: Long
    ): Response<Unit>

}