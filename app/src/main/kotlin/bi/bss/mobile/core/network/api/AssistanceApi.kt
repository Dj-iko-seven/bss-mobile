package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Assistance (depuis bss-openapi.json). */
interface AssistanceApi {
    @GET("api/assistance/demandes")
    suspend fun listerDemandes(
        @Query("statut") statut: String? = null,
        @Query("institutionId") institutionId: Long? = null
    ): Response<List<DemandeReponse>>

    @POST("api/assistance/demandes")
    suspend fun creer11(
        @Body body: DemandeRequete
    ): Response<DemandeReponse>

    @GET("api/assistance/demandes/{id}/pieces-jointes")
    suspend fun listerPiecesJointes(
        @Path("id") id: Long
    ): Response<List<PieceJointeReponse>>

    @POST("api/assistance/demandes/{id}/pieces-jointes")
    suspend fun ajouterPieceJointe(
        @Path("id") id: Long,
        @Body body: PieceJointeRequete
    ): Response<PieceJointeReponse>

    @GET("api/assistance/demandes/{id}/messages")
    suspend fun listerMessagesAdmin(
        @Path("id") id: Long
    ): Response<List<MessageReponse>>

    @POST("api/assistance/demandes/{id}/messages")
    suspend fun ajouterMessageAdmin(
        @Path("id") id: Long,
        @Body body: MessageRequete
    ): Response<MessageReponse>

    @POST("api/assistance/demandes/moi/{id}/pieces-jointes")
    suspend fun ajouterMaPieceJointe(
        @Path("id") id: Long,
        @Body body: PieceJointeRequete
    ): Response<PieceJointeReponse>

    @GET("api/assistance/demandes/moi/{id}/messages")
    suspend fun listerMesMessages(
        @Path("id") id: Long
    ): Response<List<MessageReponse>>

    @POST("api/assistance/demandes/moi/{id}/messages")
    suspend fun ajouterMonMessage(
        @Path("id") id: Long,
        @Body body: MessageRequete
    ): Response<MessageReponse>

    @PATCH("api/assistance/demandes/{id}/statut")
    suspend fun changerStatut4(
        @Path("id") id: Long,
        @Body body: ChangementStatutRequete
    ): Response<DemandeReponse>

    @GET("api/assistance/demandes/{id}")
    suspend fun detailAdmin1(
        @Path("id") id: Long
    ): Response<DetailDemandeReponse>

    @DELETE("api/assistance/demandes/{id}")
    suspend fun supprimerAdmin(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @GET("api/assistance/demandes/{id}/historique")
    suspend fun listerHistorique(
        @Path("id") id: Long
    ): Response<List<HistoriqueReponse>>

    @GET("api/assistance/demandes/moi")
    suspend fun listerMesDemandes(
    ): Response<List<DemandeReponse>>

    @GET("api/assistance/demandes/moi/{id}")
    suspend fun detailMoi(
        @Path("id") id: Long
    ): Response<DetailDemandeReponse>

    @DELETE("api/assistance/demandes/moi/{id}")
    suspend fun supprimerMoi(
        @Path("id") id: Long
    ): Response<MessageResponse>

}