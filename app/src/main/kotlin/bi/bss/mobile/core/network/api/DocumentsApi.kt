package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Documents (depuis bss-openapi.json). */
interface DocumentsApi {
    @POST("api/types-documents")
    suspend fun creerType(
        @Body body: TypeDocumentRequete
    ): Response<TypeDocumentReponse>

    @GET("api/regles-acces-documents")
    suspend fun lister2(
        @Query("typeDocumentId") typeDocumentId: Long? = null,
        @Query("roleId") roleId: Long? = null
    ): Response<List<RegleAccesReponse>>

    @POST("api/regles-acces-documents")
    suspend fun creer4(
        @Body body: RegleAccesRequete
    ): Response<RegleAccesReponse>

    @GET("api/documents")
    suspend fun listerParType(
        @Query("type") type: String
    ): Response<List<DocumentReponse>>

    @Multipart
    @POST("api/documents")
    suspend fun deposer(
        @Query("typeDocumentId") typeDocumentId: Long,
        @Query("nomOriginal") nomOriginal: String? = null,
        @Part fichier: MultipartBody.Part
    ): Response<DocumentReponse>

    @GET("api/public/types-documents")
    suspend fun listerTypes(
    ): Response<List<TypeDocumentReponse>>

    @GET("api/documents/{id}")
    suspend fun consulter4(
        @Path("id") id: Long
    ): Response<DocumentReponse>

    @DELETE("api/documents/{id}")
    suspend fun supprimer6(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @GET("api/documents/{id}/telecharger")
    suspend fun telecharger(
        @Path("id") id: Long
    ): Response<okhttp3.ResponseBody>

    @GET("api/documents/moi")
    suspend fun listerMesDocuments1(
    ): Response<List<DocumentReponse>>

    @DELETE("api/regles-acces-documents/{id}")
    suspend fun supprimer7(
        @Path("id") id: Long
    ): Response<MessageResponse>

}