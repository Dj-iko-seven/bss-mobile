package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Authentification et sécurité (depuis bss-openapi.json). */
interface AuthentificationEtSCuritApi {
    @PUT("api/roles/{id}/permissions")
    suspend fun assignerPermissions(
        @Path("id") id: Long,
        @Body body: AssignationPermissionsRequete
    ): Response<RoleReponse>

    @PATCH("api/utilisateurs/{id}/statut")
    suspend fun changerStatut(
        @Path("id") id: Long,
        @Body body: StatutCompteRequete
    ): Response<UtilisateurReponse>

    @GET("api/utilisateurs")
    suspend fun lister10(
        @Query("statut") statut: String? = null,
        @Query("recherche") recherche: String? = null
    ): Response<List<UtilisateurReponse>>

    @GET("api/utilisateurs/{id}")
    suspend fun consulter2(
        @Path("id") id: Long
    ): Response<UtilisateurReponse>

    @DELETE("api/utilisateurs/{id}")
    suspend fun supprimer5(
        @Path("id") id: Long
    ): Response<MessageResponse>

    @GET("api/roles")
    suspend fun listerRoles(
    ): Response<List<RoleReponse>>

    @GET("api/permissions")
    suspend fun listerPermissions(
    ): Response<List<PermissionReponse>>

}