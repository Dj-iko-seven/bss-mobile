package bi.bss.mobile.feature.market

import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.AjouterFavoriRequest
import bi.bss.mobile.core.network.model.CreerProduitRequest
import bi.bss.mobile.core.network.model.CreerSignalementRequest
import bi.bss.mobile.core.network.model.DeciderModerationRequest
import bi.bss.mobile.core.network.model.MettreAJourProduitRequest
import bi.bss.mobile.core.network.model.ProduitResponse
import bi.bss.mobile.core.network.safeApiCall
import bi.bss.mobile.core.network.safeApiCallUnit

data class ProductItem(
    val id: Long,
    val reference: String?,
    val name: String,
    val seller: String,
    val status: String,
    val priceLabel: String = "",
    val description: String? = null,
    val quantity: Int? = null,
    val categoryId: Long? = null
)

data class CategoryItem(val id: Long, val name: String)
data class ReportItem(val id: Long, val motif: String?, val status: String?, val date: String?)

interface MarketRepository {
    suspend fun listPublished(): AppResult<List<ProductItem>>
    suspend fun myProducts(): AppResult<List<ProductItem>>
    suspend fun categories(): AppResult<List<CategoryItem>>
    suspend fun favorites(): AppResult<List<Long>>
    suspend fun addFavorite(produitId: Long): AppResult<Unit>
    suspend fun removeFavorite(produitId: Long): AppResult<Unit>
    suspend fun createProduct(nom: String, description: String?, prix: Double, devise: String?, quantite: Int?, categorieId: Long?, localisation: String?): AppResult<ProductItem>
    suspend fun updateProduct(id: Long, nom: String, description: String?, prix: Double, devise: String?, quantite: Int?, categorieId: Long?, localisation: String?): AppResult<ProductItem>
    suspend fun publishProduct(id: Long): AppResult<ProductItem>
    suspend fun deleteProduct(id: Long): AppResult<Unit>
    suspend fun reportProduct(produitId: Long, motif: String, description: String?): AppResult<Unit>
    suspend fun moderationReports(): AppResult<List<ReportItem>>
    suspend fun decideReport(id: Long, action: String, commentaire: String?): AppResult<Unit>
}

class RealMarketRepository(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : MarketRepository {
    override suspend fun listPublished(): AppResult<List<ProductItem>> =
        safeApiCall(errors, { api.marchProduits.listerPublies(page = 0, size = 50) }) { page ->
            (page.content ?: emptyList()).map { it.toItem() }
        }

    override suspend fun myProducts(): AppResult<List<ProductItem>> =
        safeApiCall(errors, { api.marchProduits.mesProduits(page = 0, size = 50) }) { page ->
            (page.content ?: emptyList()).map { it.toItem() }
        }

    override suspend fun categories(): AppResult<List<CategoryItem>> =
        safeApiCall(errors, { api.marchBSS.lister6() }) { list ->
            list.mapNotNull { it.id?.let { id -> CategoryItem(id, it.libelle ?: it.code ?: id.toString()) } }
        }

    override suspend fun favorites(): AppResult<List<Long>> =
        safeApiCall(errors, { api.marchBSS.lister5() }) { list ->
            list.mapNotNull { it.produit?.id }
        }

    override suspend fun addFavorite(produitId: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.marchBSS.ajouter1(AjouterFavoriRequest(produitId = produitId)) }

    override suspend fun removeFavorite(produitId: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.marchBSS.retirer(produitId) }

    override suspend fun createProduct(
        nom: String, description: String?, prix: Double, devise: String?,
        quantite: Int?, categorieId: Long?, localisation: String?
    ): AppResult<ProductItem> = safeApiCall(errors, {
        api.marchProduits.creer6(
            CreerProduitRequest(
                nom = nom, description = description, prix = prix, devise = devise,
                quantiteDisponible = quantite, categorieId = categorieId, localisationTextuelle = localisation
            )
        )
    }) { it.toItem() }

    override suspend fun updateProduct(
        id: Long, nom: String, description: String?, prix: Double, devise: String?,
        quantite: Int?, categorieId: Long?, localisation: String?
    ): AppResult<ProductItem> = safeApiCall(errors, {
        api.marchProduits.mettreAJour(
            id,
            MettreAJourProduitRequest(
                nom = nom, description = description, prix = prix, devise = devise,
                quantiteDisponible = quantite, categorieId = categorieId, localisationTextuelle = localisation
            )
        )
    }) { it.toItem() }

    override suspend fun publishProduct(id: Long): AppResult<ProductItem> =
        safeApiCall(errors, { api.marchProduits.publier1(id) }) { it.toItem() }

    override suspend fun deleteProduct(id: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.marchProduits.supprimer2(id) }

    override suspend fun reportProduct(produitId: Long, motif: String, description: String?): AppResult<Unit> =
        safeApiCallUnit(errors) {
            api.marchBSS.creer7(produitId, CreerSignalementRequest(motif = motif, description = description))
        }

    override suspend fun moderationReports(): AppResult<List<ReportItem>> =
        safeApiCall(errors, { api.marchBSS.lister13() }) { list ->
            list.map { ReportItem(it.id ?: 0L, it.motif, it.statut, it.dateCreation) }
        }

    override suspend fun decideReport(id: Long, action: String, commentaire: String?): AppResult<Unit> =
        safeApiCallUnit(errors) {
            api.marchBSS.decider1(id, DeciderModerationRequest(action = action, commentaire = commentaire))
        }
}

private fun ProduitResponse.toItem() = ProductItem(
    id = id ?: 0L,
    reference = referencePublique,
    name = nom ?: "(Sans nom)",
    seller = localisationTextuelle ?: "Vendeur",
    status = statut?.name ?: "INCONNU",
    priceLabel = listOfNotNull(prix?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }, devise).joinToString(" "),
    description = description,
    quantity = quantiteDisponible,
    categoryId = categorieId
)
