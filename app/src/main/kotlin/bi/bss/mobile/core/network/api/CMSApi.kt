package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: CMS (depuis bss-openapi.json). */
interface CMSApi {
    @PUT("api/cms/sections/{id}")
    suspend fun modifierSection(
        @Path("id") id: Long,
        @Body body: SectionRequete
    ): Response<SectionReponse>

    @DELETE("api/cms/sections/{id}")
    suspend fun supprimerSection(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @GET("api/cms/pages/{id}")
    suspend fun detailPage(
        @Path("id") id: Long
    ): Response<PageDetailReponse>

    @PUT("api/cms/pages/{id}")
    suspend fun modifierPage(
        @Path("id") id: Long,
        @Body body: PageRequete
    ): Response<PageReponse>

    @DELETE("api/cms/pages/{id}")
    suspend fun supprimerPage(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @PUT("api/cms/cartes/{id}")
    suspend fun modifierCarte(
        @Path("id") id: Long,
        @Body body: CarteRequete
    ): Response<CarteReponse>

    @DELETE("api/cms/cartes/{id}")
    suspend fun supprimerCarte(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @GET("api/cms/sections/{id}/cartes")
    suspend fun listerCartes(
        @Path("id") id: Long
    ): Response<List<CarteReponse>>

    @POST("api/cms/sections/{id}/cartes")
    suspend fun ajouterCarte(
        @Path("id") id: Long,
        @Body body: CarteRequete
    ): Response<CarteReponse>

    @GET("api/cms/pages")
    suspend fun listerPages(
    ): Response<List<PageReponse>>

    @POST("api/cms/pages")
    suspend fun creerPage(
        @Body body: PageRequete
    ): Response<PageReponse>

    @GET("api/cms/pages/{id}/sections")
    suspend fun listerSections(
        @Path("id") id: Long
    ): Response<List<SectionReponse>>

    @POST("api/cms/pages/{id}/sections")
    suspend fun ajouterSection(
        @Path("id") id: Long,
        @Body body: SectionRequete
    ): Response<SectionReponse>

    @GET("api/cms/medias")
    suspend fun listerMedias(
    ): Response<List<MediaReponse>>

    @POST("api/cms/medias")
    suspend fun ajouterMedia(
        @Body body: MediaRequete
    ): Response<MediaReponse>

    @PATCH("api/cms/pages/{id}/statut")
    suspend fun changerStatutPage(
        @Path("id") id: Long,
        @Query("statut") statut: String
    ): Response<PageReponse>

    @GET("api/public/cms/pages")
    suspend fun listerPagesPubliees(
    ): Response<List<PageReponse>>

    @GET("api/public/cms/pages/{code}")
    suspend fun pagePublique(
        @Path("code") code: String
    ): Response<PageDetailReponse>

    @GET("api/cms/pages/{id}/versions")
    suspend fun listerVersions(
        @Path("id") id: Long
    ): Response<List<VersionReponse>>

    @DELETE("api/cms/medias/{id}")
    suspend fun supprimerMedia(
        @Path("id") id: Long
    ): Response<MessageResponse>

}