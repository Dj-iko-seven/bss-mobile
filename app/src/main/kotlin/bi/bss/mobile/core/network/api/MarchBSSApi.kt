package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Marché BSS (depuis bss-openapi.json). */
interface MarchBSSApi {
    @POST("api/marche/produits/{produitId}/signalements")
    suspend fun creer7(
        @Path("produitId") produitId: Long,
        @Body body: CreerSignalementRequest
    ): Response<SignalementProduit>

    @GET("api/marche/produits/{produitId}/images")
    suspend fun lister4(
        @Path("produitId") produitId: Long
    ): Response<List<ImageProduitResponse>>

    @POST("api/marche/produits/{produitId}/images")
    suspend fun ajouter(
        @Path("produitId") produitId: Long,
        @Body body: AjouterImageProduitRequest
    ): Response<ImageProduitResponse>

    @POST("api/marche/moderation/signalements/{id}/decider")
    suspend fun decider1(
        @Path("id") id: Long,
        @Body body: DeciderModerationRequest
    ): Response<DecisionModerationProduit>

    @GET("api/marche/favoris")
    suspend fun lister5(
    ): Response<List<FavoriProduit>>

    @POST("api/marche/favoris")
    suspend fun ajouter1(
        @Body body: AjouterFavoriRequest
    ): Response<Unit>

    @GET("api/marche/categories")
    suspend fun lister6(
    ): Response<List<CategorieProduitResponse>>

    @POST("api/marche/categories")
    suspend fun creer8(
        @Body body: CreerCategorieProduitRequest
    ): Response<CategorieProduitResponse>

    @GET("api/marche/moderation/signalements")
    suspend fun lister13(
        @Query("statut") statut: String? = null
    ): Response<List<SignalementProduit>>

    @DELETE("api/marche/produits/{produitId}/images/{imageId}")
    suspend fun supprimer8(
        @Path("produitId") produitId: Long,
        @Path("imageId") imageId: Long
    ): Response<Unit>

    @DELETE("api/marche/favoris/produit/{produitId}")
    suspend fun retirer(
        @Path("produitId") produitId: Long
    ): Response<Unit>

}