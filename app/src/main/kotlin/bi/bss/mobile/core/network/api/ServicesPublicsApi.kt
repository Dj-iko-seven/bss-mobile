package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Services publics (depuis bss-openapi.json). */
interface ServicesPublicsApi {
    @GET("api/services/{id}")
    suspend fun detailAdmin(
        @Path("id") id: Long
    ): Response<ServiceDetailReponse>

    @PUT("api/services/{id}")
    suspend fun modifier(
        @Path("id") id: Long,
        @Body body: ServiceRequete
    ): Response<ServiceReponse>

    @DELETE("api/services/{id}")
    suspend fun supprimer(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @GET("api/procedures/{id}")
    suspend fun detail(
        @Path("id") id: Long
    ): Response<ProcedureDetailReponse>

    @PUT("api/procedures/{id}")
    suspend fun modifier1(
        @Path("id") id: Long,
        @Body body: ProcedureRequete
    ): Response<ProcedureReponse>

    @DELETE("api/procedures/{id}")
    suspend fun supprimer1(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @GET("api/informations/{id}")
    suspend fun consulter1(
        @Path("id") id: Long
    ): Response<InformationReponse>

    @PUT("api/informations/{id}")
    suspend fun modifier3(
        @Path("id") id: Long,
        @Body body: InformationRequete
    ): Response<InformationReponse>

    @DELETE("api/informations/{id}")
    suspend fun supprimer4(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @PUT("api/horaires/{id}")
    suspend fun modifierHoraire(
        @Path("id") id: Long,
        @Body body: HoraireRequete
    ): Response<HoraireReponse>

    @DELETE("api/horaires/{id}")
    suspend fun supprimerHoraire(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @PUT("api/exigences/{id}")
    suspend fun modifierExigence(
        @Path("id") id: Long,
        @Body body: ExigenceRequete
    ): Response<ExigenceReponse>

    @DELETE("api/exigences/{id}")
    suspend fun supprimerExigence(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @PUT("api/etapes/{id}")
    suspend fun modifierEtape(
        @Path("id") id: Long,
        @Body body: EtapeRequete
    ): Response<EtapeReponse>

    @DELETE("api/etapes/{id}")
    suspend fun supprimerEtape(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @PUT("api/contacts/{id}")
    suspend fun modifierContact(
        @Path("id") id: Long,
        @Body body: ContactRequete
    ): Response<ContactReponse>

    @DELETE("api/contacts/{id}")
    suspend fun supprimerContact(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @GET("api/services")
    suspend fun lister(
    ): Response<List<ServiceReponse>>

    @POST("api/services")
    suspend fun creer2(
        @Body body: ServiceRequete
    ): Response<ServiceReponse>

    @GET("api/services/{serviceId}/procedures")
    suspend fun lister1(
        @Path("serviceId") serviceId: Long
    ): Response<List<ProcedureReponse>>

    @POST("api/services/{serviceId}/procedures")
    suspend fun creer3(
        @Path("serviceId") serviceId: Long,
        @Body body: ProcedureRequete
    ): Response<ProcedureReponse>

    @GET("api/services/{id}/horaires")
    suspend fun listerHoraires(
        @Path("id") id: Long
    ): Response<List<HoraireReponse>>

    @POST("api/services/{id}/horaires")
    suspend fun ajouterHoraire(
        @Path("id") id: Long,
        @Body body: HoraireRequete
    ): Response<HoraireReponse>

    @GET("api/services/{id}/contacts")
    suspend fun listerContacts(
        @Path("id") id: Long
    ): Response<List<ContactReponse>>

    @POST("api/services/{id}/contacts")
    suspend fun ajouterContact(
        @Path("id") id: Long,
        @Body body: ContactRequete
    ): Response<ContactReponse>

    @GET("api/procedures/{id}/exigences")
    suspend fun listerExigences(
        @Path("id") id: Long
    ): Response<List<ExigenceReponse>>

    @POST("api/procedures/{id}/exigences")
    suspend fun ajouterExigence(
        @Path("id") id: Long,
        @Body body: ExigenceRequete
    ): Response<ExigenceReponse>

    @GET("api/procedures/{id}/etapes")
    suspend fun listerEtapes(
        @Path("id") id: Long
    ): Response<List<EtapeReponse>>

    @POST("api/procedures/{id}/etapes")
    suspend fun ajouterEtape(
        @Path("id") id: Long,
        @Body body: EtapeRequete
    ): Response<EtapeReponse>

    @GET("api/procedures/{id}/documents")
    suspend fun listerDocuments(
        @Path("id") id: Long
    ): Response<List<DocumentServiceReponse>>

    @POST("api/procedures/{id}/documents")
    suspend fun ajouterDocument(
        @Path("id") id: Long,
        @Body body: DocumentServiceRequete
    ): Response<DocumentServiceReponse>

    @GET("api/informations")
    suspend fun lister8(
    ): Response<List<InformationReponse>>

    @POST("api/informations")
    suspend fun creer10(
        @Body body: InformationRequete
    ): Response<InformationReponse>

    @POST("api/categories-services")
    suspend fun creerCategorie(
        @Body body: CategorieRequete
    ): Response<CategorieReponse>

    @PATCH("api/services/{id}/statut")
    suspend fun changerStatut1(
        @Path("id") id: Long,
        @Query("statut") statut: String
    ): Response<ServiceReponse>

    @PATCH("api/procedures/{id}/statut")
    suspend fun changerStatut2(
        @Path("id") id: Long,
        @Query("statut") statut: String
    ): Response<ProcedureReponse>

    @PATCH("api/informations/{id}/statut")
    suspend fun changerStatut3(
        @Path("id") id: Long,
        @Query("statut") statut: String
    ): Response<InformationReponse>

    @GET("api/public/services")
    suspend fun listerPublies1(
        @Query("institutionId") institutionId: Long? = null,
        @Query("categorieId") categorieId: Long? = null,
        @Query("q") q: String? = null
    ): Response<List<ServiceReponse>>

    @GET("api/public/services/{serviceId}/procedures")
    suspend fun listerPubliees(
        @Path("serviceId") serviceId: Long
    ): Response<List<ProcedureReponse>>

    @GET("api/public/services/{id}")
    suspend fun detailPublic(
        @Path("id") id: Long
    ): Response<ServiceDetailReponse>

    @GET("api/public/procedures/{id}")
    suspend fun detailPublic1(
        @Path("id") id: Long
    ): Response<ProcedureDetailReponse>

    @GET("api/public/informations")
    suspend fun listerPubliees1(
        @Query("institutionId") institutionId: Long? = null
    ): Response<List<InformationReponse>>

    @GET("api/public/informations/{id}")
    suspend fun consulterPublic1(
        @Path("id") id: Long
    ): Response<InformationReponse>

    @GET("api/public/categories-services")
    suspend fun listerCategoriesPubliques(
    ): Response<List<CategorieReponse>>

    @DELETE("api/documents-procedures/{id}")
    suspend fun supprimerDocument(
        @Path("id") id: Long
    ): Response<MessageResponse>

}