package bi.bss.mobile.feature.cms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.common.UiState
import bi.bss.mobile.core.network.model.PageDetailReponse
import bi.bss.mobile.core.network.model.SectionReponse
import bi.bss.mobile.core.network.model.TypeDocumentReponse
import bi.bss.mobile.core.network.model.MediaReponse
import bi.bss.mobile.core.network.model.VersionReponse
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CmsUiState(
    val pages: UiState<List<CmsPage>> = UiState.Loading,
    val preview: PageDetailReponse? = null,
    val versions: List<VersionReponse> = emptyList(),
    val media: List<MediaReponse> = emptyList(),
    val documentTypes: List<TypeDocumentReponse> = emptyList(),
    val message: String? = null,
    val error: String? = null,
    val busy: Boolean = false
)

@HiltViewModel
class CmsViewModel @Inject constructor(
    private val repo: CmsRepository
) : ViewModel() {
    private val _state = MutableStateFlow(CmsUiState())
    val state: StateFlow<CmsUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(pages = UiState.Loading, error = null) }
            when (val res = repo.adminPages()) {
                is AppResult.Success -> _state.update {
                    it.copy(pages = if (res.data.isEmpty()) UiState.Empty else UiState.Success(res.data))
                }
                is AppResult.Error -> _state.update { it.copy(pages = UiState.Error(res.error.message, res.error.code)) }
                AppResult.Loading -> Unit
            }
            when (val mediaResult = repo.medias()) {
                is AppResult.Success -> _state.update { it.copy(media = mediaResult.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
            when (val typeResult = repo.documentTypes()) {
                is AppResult.Success -> _state.update { it.copy(documentTypes = typeResult.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
    }

    fun uploadMedia(typeId: Long, fileName: String, mime: String, bytes: ByteArray, caption: String) {
        viewModelScope.launch {
            if (mime !in setOf("image/jpeg", "image/png", "image/webp") || bytes.isEmpty() || bytes.size > 15 * 1024 * 1024) {
                _state.update { it.copy(error = "Image attendue : JPEG, PNG ou WebP, jusqu'à 15 Mo (limite locale).") }
                return@launch
            }
            _state.update { it.copy(busy = true, error = null, message = null) }
            when (val res = repo.uploadAndAddMedia(typeId, fileName, mime, bytes, caption.ifBlank { null })) {
                is AppResult.Success -> { _state.update { it.copy(busy = false, message = "Média ajouté au CMS") }; load() }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun openPage(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null) }
            when (val res = repo.pageDetail(id)) {
                is AppResult.Success -> _state.update { it.copy(busy = false, preview = res.data) }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
            when (val res = repo.versions(id)) {
                is AppResult.Success -> _state.update { it.copy(versions = res.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
    }

    fun closePreview() = _state.update { it.copy(preview = null, versions = emptyList()) }

    fun createPage(code: String, titre: String) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null, message = null) }
            when (val res = repo.createPage(code.trim(), titre.trim())) {
                is AppResult.Success -> { _state.update { it.copy(busy = false, message = "Page créée en BROUILLON") }; load() }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun updatePage(id: Long, code: String, titre: String) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null, message = null) }
            when (val res = repo.updatePage(id, code.trim(), titre.trim())) {
                is AppResult.Success -> { _state.update { it.copy(busy = false, message = "Page mise à jour") }; load(); openPage(id) }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun changeStatus(id: Long, status: CmsStatus) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null, message = null) }
            when (val res = repo.changeStatus(id, status)) {
                is AppResult.Success -> { _state.update { it.copy(busy = false, message = "Statut: ${status.apiValue}") }; load(); openPage(id) }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun deletePage(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null, message = null) }
            when (val res = repo.deletePage(id)) {
                is AppResult.Success -> { _state.update { it.copy(busy = false, preview = null, message = "Page supprimée") }; load() }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun addSection(pageId: Long, code: String, titre: String, contenu: String) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null, message = null) }
            when (val res = repo.addSection(pageId, code.trim(), titre.trim(), contenu.trim())) {
                is AppResult.Success -> { _state.update { it.copy(busy = false, message = "Section ajoutée") }; openPage(pageId) }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun updateSection(
        section: SectionReponse, pageId: Long, visible: Boolean, order: Int,
        code: String = section.code.orEmpty(), titre: String = section.titre.orEmpty(), contenu: String = section.contenu.orEmpty()
    ) {
        val id = section.id ?: return
        viewModelScope.launch {
            when (val res = repo.updateSection(
                id, code, titre, contenu, visible, order
            )) {
                is AppResult.Success -> { _state.update { it.copy(message = "Section mise à jour") }; openPage(pageId) }
                is AppResult.Error -> _state.update { it.copy(error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun deleteSection(sectionId: Long, pageId: Long) {
        viewModelScope.launch {
            when (val res = repo.deleteSection(sectionId)) {
                is AppResult.Success -> { _state.update { it.copy(message = "Section supprimée") }; openPage(pageId) }
                is AppResult.Error -> _state.update { it.copy(error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun addCard(sectionId: Long, titre: String, description: String, lien: String?, pageId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null, message = null) }
            when (val res = repo.addCard(sectionId, titre.trim(), description.trim(), lien?.takeIf { it.isNotBlank() })) {
                is AppResult.Success -> { _state.update { it.copy(busy = false, message = "Carte ajoutée") }; openPage(pageId) }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun updateCard(card: bi.bss.mobile.core.network.model.CarteReponse, title: String, description: String, link: String?, pageId: Long) {
        val id = card.id ?: return
        viewModelScope.launch {
            when (val res = repo.updateCard(id, title.trim(), description.trim(), link?.takeIf { it.isNotBlank() })) {
                is AppResult.Success -> { _state.update { it.copy(message = "Carte mise à jour") }; openPage(pageId) }
                is AppResult.Error -> _state.update { it.copy(error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun deleteCard(cardId: Long, pageId: Long) {
        viewModelScope.launch {
            when (val res = repo.deleteCard(cardId)) {
                is AppResult.Success -> { _state.update { it.copy(message = "Carte supprimée") }; openPage(pageId) }
                is AppResult.Error -> _state.update { it.copy(error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null, error = null) }
}
