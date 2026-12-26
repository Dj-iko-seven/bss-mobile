package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Marché - Produits (depuis bss-openapi.json). */
interface MarchProduitsApi {
    @PUT("api/marche/produits/{id}")
    suspend fun mettreAJour(
        @Path("id") id: Long,
        @Body body: MettreAJourProduitRequest
    ): Response<ProduitResponse>

    @DELETE("api/marche/produits/{id}")
    suspend fun supprimer2(
        @Path("id") id: Long
    ): Response<Unit>

    @GET("api/marche/produits")
    suspend fun listerPublies(
        @Query("page") page: Int? = null, @Query("size") size: Int? = null, @Query("sort") sort: List<String>? = null
    ): Response<PageProduitResponse>

    @POST("api/marche/produits")
    suspend fun creer6(
        @Body body: CreerProduitRequest
    ): Response<ProduitResponse>

    @POST("api/marche/produits/{id}/publier")
    suspend fun publier1(
        @Path("id") id: Long
    ): Response<ProduitResponse>

    @GET("api/marche/produits/reference/{reference}")
    suspend fun obtenir(
        @Path("reference") reference: String
    ): Response<ProduitResponse>

    @GET("api/marche/produits/me")
    suspend fun mesProduits(
        @Query("page") page: Int? = null, @Query("size") size: Int? = null, @Query("sort") sort: List<String>? = null
    ): Response<PageProduitResponse>

}
