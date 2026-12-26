package bi.bss.mobile.feature.market

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MarketUiState(
    val published: UiState<List<ProductItem>> = UiState.Loading,
    val mine: UiState<List<ProductItem>> = UiState.Loading,
    val categories: List<CategoryItem> = emptyList(),
    val favorites: Set<Long> = emptySet(),
    val message: String? = null,
    val error: String? = null,
    val busy: Boolean = false
)

@HiltViewModel
class MarketViewModel @Inject constructor(
    private val repo: MarketRepository
) : ViewModel() {
    private val _state = MutableStateFlow(MarketUiState())
    val state: StateFlow<MarketUiState> = _state.asStateFlow()
    val published get() = _state.value.published

    init { load() }

    fun load() {
        loadPublished()
        loadMine()
        viewModelScope.launch {
            when (val res = repo.categories()) {
                is AppResult.Success -> _state.update { it.copy(categories = res.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
        viewModelScope.launch {
            when (val res = repo.favorites()) {
                is AppResult.Success -> _state.update { it.copy(favorites = res.data.toSet()) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
    }

    fun loadPublished() {
        viewModelScope.launch {
            _state.update { it.copy(published = UiState.Loading) }
            when (val res = repo.listPublished()) {
                is AppResult.Success -> _state.update {
                    it.copy(published = if (res.data.isEmpty()) UiState.Empty else UiState.Success(res.data))
                }
                is AppResult.Error -> _state.update { it.copy(published = UiState.Error(res.error.message, res.error.code)) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun loadMine() {
        viewModelScope.launch {
            _state.update { it.copy(mine = UiState.Loading) }
            when (val res = repo.myProducts()) {
                is AppResult.Success -> _state.update {
                    it.copy(mine = if (res.data.isEmpty()) UiState.Empty else UiState.Success(res.data))
                }
                is AppResult.Error -> _state.update { it.copy(mine = UiState.Error(res.error.message, res.error.code)) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun toggleFavorite(id: Long) {
        viewModelScope.launch {
            val isFav = _state.value.favorites.contains(id)
            val res = if (isFav) repo.removeFavorite(id) else repo.addFavorite(id)
            when (res) {
                is AppResult.Success -> _state.update { s ->
                    s.copy(favorites = if (isFav) s.favorites - id else s.favorites + id)
                }
                is AppResult.Error -> _state.update { it.copy(error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun createProduct(nom: String, description: String?, prix: Double, devise: String?, quantite: Int?, categorieId: Long?, localisation: String?) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = null, error = null) }
            when (val res = repo.createProduct(nom, description, prix, devise, quantite, categorieId, localisation)) {
                is AppResult.Success -> { _state.update { it.copy(busy = false, message = "Produit créé (brouillon)"); }; loadMine() }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun publishProduct(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null, message = null) }
            when (val res = repo.publishProduct(id)) {
                is AppResult.Success -> { _state.update { it.copy(busy = false, message = "Produit publié par le backend") }; loadMine(); loadPublished() }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun deleteProduct(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null, message = null) }
            when (val res = repo.deleteProduct(id)) {
                is AppResult.Success -> { _state.update { it.copy(busy = false, message = "Produit supprimé") }; loadMine(); loadPublished() }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun reportProduct(produitId: Long, motif: String, description: String?) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null, message = null) }
            when (val res = repo.reportProduct(produitId, motif, description)) {
                is AppResult.Success -> _state.update { it.copy(busy = false, message = "Signalement transmis") }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null, error = null) }
}
