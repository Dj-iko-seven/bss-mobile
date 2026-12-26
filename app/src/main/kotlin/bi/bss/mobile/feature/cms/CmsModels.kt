package bi.bss.mobile.feature.cms

import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.CarteReponse
import bi.bss.mobile.core.network.model.CarteRequete
import bi.bss.mobile.core.network.model.MediaReponse
import bi.bss.mobile.core.network.model.MediaRequete
import bi.bss.mobile.core.network.model.PageDetailReponse
import bi.bss.mobile.core.network.model.PageReponse
import bi.bss.mobile.core.network.model.PageRequete
import bi.bss.mobile.core.network.model.SectionReponse
import bi.bss.mobile.core.network.model.SectionRequete
import bi.bss.mobile.core.network.model.VersionReponse
import bi.bss.mobile.core.network.model.TypeDocumentReponse
import bi.bss.mobile.core.network.safeApiCall
import bi.bss.mobile.core.network.safeApiCallUnit
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Statuts exacts du contrat OpenAPI : BROUILLON / PUBLIE / ARCHIVE. */
enum class CmsStatus(val apiValue: String) {
    DRAFT("BROUILLON"),
    PUBLISHED("PUBLIE"),
    ARCHIVED("ARCHIVE")
}

data class CmsPage(
    val id: Long,
    val code: String?,
    val title: String?,
    val status: String?,
    val publishedAt: String?
)

data class CmsSection(
    val id: Long,
    val code: String?,
    val title: String?,
    val content: String?,
    val visible: Boolean?
)

data class CmsCard(val id: Long, val title: String?, val description: String?, val link: String?)

data class CmsLandingContent(
    val heroTitle: String = "",
    val heroSubtitle: String = "",
    val about: String = "",
    val footer: String? = null,
    val published: Boolean = false
)

interface CmsRepository {
    suspend fun adminPages(): AppResult<List<CmsPage>>
    suspend fun pageDetail(id: Long): AppResult<PageDetailReponse>
    suspend fun createPage(code: String, titre: String): AppResult<CmsPage>
    suspend fun updatePage(id: Long, code: String, titre: String): AppResult<CmsPage>
    suspend fun changeStatus(id: Long, statut: CmsStatus): AppResult<CmsPage>
    suspend fun deletePage(id: Long): AppResult<Unit>
    suspend fun sections(pageId: Long): AppResult<List<CmsSection>>
    suspend fun addSection(pageId: Long, code: String, titre: String, contenu: String): AppResult<CmsSection>
    suspend fun updateSection(id: Long, code: String, titre: String, contenu: String, visible: Boolean?, ordre: Int?): AppResult<CmsSection>
    suspend fun deleteSection(id: Long): AppResult<Unit>
    suspend fun cards(sectionId: Long): AppResult<List<CmsCard>>
    suspend fun addCard(sectionId: Long, titre: String, description: String, lien: String?): AppResult<CmsCard>
    suspend fun updateCard(id: Long, titre: String, description: String, lien: String?): AppResult<CmsCard>
    suspend fun deleteCard(id: Long): AppResult<Unit>
    suspend fun medias(): AppResult<List<MediaReponse>>
    suspend fun documentTypes(): AppResult<List<TypeDocumentReponse>>
    suspend fun uploadAndAddMedia(documentTypeId: Long, fileName: String, mimeType: String, bytes: ByteArray, legende: String?): AppResult<MediaReponse>
    suspend fun addMedia(documentId: Long, legende: String?): AppResult<MediaReponse>
    suspend fun deleteMedia(id: Long): AppResult<Unit>
    suspend fun versions(pageId: Long): AppResult<List<VersionReponse>>
    suspend fun publicPages(): AppResult<List<CmsPage>>
    suspend fun publicPage(code: String): AppResult<PageDetailReponse>
}

class RealCmsRepository(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : CmsRepository {
    override suspend fun adminPages(): AppResult<List<CmsPage>> =
        safeApiCall(errors, { api.cms.listerPages() }) { list -> list.map { it.toPage() } }

    override suspend fun pageDetail(id: Long): AppResult<PageDetailReponse> =
        safeApiCall(errors, { api.cms.detailPage(id) }) { it }

    override suspend fun createPage(code: String, titre: String): AppResult<CmsPage> =
        safeApiCall(errors, { api.cms.creerPage(PageRequete(code = code, titre = titre)) }) { it.toPage() }

    override suspend fun updatePage(id: Long, code: String, titre: String): AppResult<CmsPage> =
        safeApiCall(errors, { api.cms.modifierPage(id, PageRequete(code = code, titre = titre)) }) { it.toPage() }

    override suspend fun changeStatus(id: Long, statut: CmsStatus): AppResult<CmsPage> =
        safeApiCall(errors, { api.cms.changerStatutPage(id, statut.apiValue) }) { it.toPage() }

    override suspend fun deletePage(id: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.cms.supprimerPage(id) }

    override suspend fun sections(pageId: Long): AppResult<List<CmsSection>> =
        safeApiCall(errors, { api.cms.listerSections(pageId) }) { list -> list.map { it.toSection() } }

    override suspend fun addSection(pageId: Long, code: String, titre: String, contenu: String): AppResult<CmsSection> =
        safeApiCall(errors, {
            api.cms.ajouterSection(pageId, SectionRequete(code = code, titre = titre, contenu = contenu, estVisible = true))
        }) { it.toSection() }

    override suspend fun updateSection(id: Long, code: String, titre: String, contenu: String, visible: Boolean?, ordre: Int?): AppResult<CmsSection> =
        safeApiCall(errors, {
            api.cms.modifierSection(id, SectionRequete(code = code, titre = titre, contenu = contenu, estVisible = visible, ordreAffichage = ordre))
        }) { it.toSection() }

    override suspend fun deleteSection(id: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.cms.supprimerSection(id) }

    override suspend fun cards(sectionId: Long): AppResult<List<CmsCard>> =
        safeApiCall(errors, { api.cms.listerCartes(sectionId) }) { list -> list.map { it.toCard() } }

    override suspend fun addCard(sectionId: Long, titre: String, description: String, lien: String?): AppResult<CmsCard> =
        safeApiCall(errors, {
            api.cms.ajouterCarte(sectionId, CarteRequete(titre = titre, description = description, lien = lien))
        }) { it.toCard() }

    override suspend fun updateCard(id: Long, titre: String, description: String, lien: String?): AppResult<CmsCard> =
        safeApiCall(errors, {
            api.cms.modifierCarte(id, CarteRequete(titre = titre, description = description, lien = lien))
        }) { it.toCard() }

    override suspend fun deleteCard(id: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.cms.supprimerCarte(id) }

    override suspend fun medias(): AppResult<List<MediaReponse>> =
        safeApiCall(errors, { api.cms.listerMedias() }) { it }

    override suspend fun documentTypes(): AppResult<List<TypeDocumentReponse>> =
        safeApiCall(errors, { api.documents.listerTypes() }) { it }

    override suspend fun uploadAndAddMedia(
        documentTypeId: Long,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
        legende: String?
    ): AppResult<MediaReponse> {
        val uploaded = safeApiCall(errors, {
            val part = MultipartBody.Part.createFormData(
                "fichier", fileName, bytes.toRequestBody(mimeType.toMediaType())
            )
            api.documents.deposer(documentTypeId, fileName, part)
        }) { it }
        if (uploaded !is AppResult.Success) return when (uploaded) {
            is AppResult.Error -> uploaded
            AppResult.Loading -> AppResult.Loading
            else -> AppResult.Error(bi.bss.mobile.core.common.AppError(message = "Document image indisponible."))
        }
        val documentId = uploaded.data.id ?: return AppResult.Error(
            bi.bss.mobile.core.common.AppError(message = "Le serveur n'a pas renvoyé l'identifiant du document.")
        )
        return addMedia(documentId, legende)
    }

    override suspend fun addMedia(documentId: Long, legende: String?): AppResult<MediaReponse> =
        safeApiCall(errors, { api.cms.ajouterMedia(MediaRequete(documentId = documentId, legende = legende)) }) { it }

    override suspend fun deleteMedia(id: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.cms.supprimerMedia(id) }

    override suspend fun versions(pageId: Long): AppResult<List<VersionReponse>> =
        safeApiCall(errors, { api.cms.listerVersions(pageId) }) { it }

    override suspend fun publicPages(): AppResult<List<CmsPage>> =
        safeApiCall(errors, { api.cms.listerPagesPubliees() }) { list -> list.map { it.toPage() } }

    override suspend fun publicPage(code: String): AppResult<PageDetailReponse> =
        safeApiCall(errors, { api.cms.pagePublique(code) }) { it }
}

fun PageReponse.toPage() = CmsPage(
    id = id ?: 0L,
    code = code,
    title = titre,
    status = statut?.name,
    publishedAt = datePublication
)

private fun SectionReponse.toSection() = CmsSection(
    id = id ?: 0L,
    code = code,
    title = titre,
    content = contenu,
    visible = estVisible
)

private fun CarteReponse.toCard() = CmsCard(
    id = id ?: 0L,
    title = titre,
    description = description,
    link = lien
)

fun PageDetailReponse.toLandingContent(): CmsLandingContent {
    val visibleSections = sections.orEmpty()
        .mapNotNull { it.section }
        .filter { it.estVisible != false }
        .sortedBy { it.ordreAffichage ?: 0 }
    return CmsLandingContent(
        heroTitle = visibleSections.firstOrNull { it.code.equals("HERO", true) || it.code.equals("ACCUEIL", true) }?.titre
            ?: visibleSections.firstOrNull()?.titre.orEmpty(),
        heroSubtitle = visibleSections.firstOrNull { it.code.equals("HERO", true) || it.code.equals("ACCUEIL", true) }?.contenu
            ?: visibleSections.firstOrNull()?.contenu.orEmpty(),
        about = visibleSections.drop(1).joinToString("\n\n") { listOfNotNull(it.titre, it.contenu).joinToString(" — ") },
        published = true
    )
}
