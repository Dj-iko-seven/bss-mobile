package bi.bss.mobile.feature.map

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

data class MapUiState(
    val places: UiState<List<MapPlace>> = UiState.Loading,
    val provinces: List<MapOption> = emptyList(),
    val communes: List<MapOption> = emptyList(),
    val selectedProvinceId: Long? = null,
    val selectedCommuneId: Long? = null,
    val selectedPlace: MapPlace? = null
)

@HiltViewModel
class MapViewModel @Inject constructor(
    private val repo: MapRepository
) : ViewModel() {
    private val _state = MutableStateFlow(MapUiState())
    val state: StateFlow<MapUiState> = _state.asStateFlow()

    init {
        loadPlaces()
        loadFilters()
    }

    fun loadPlaces(communeId: Long? = _state.value.selectedCommuneId) {
        viewModelScope.launch {
            _state.update { it.copy(places = UiState.Loading, selectedPlace = null) }
            when (val res = repo.localisations(communeId)) {
                is AppResult.Success -> _state.update {
                    it.copy(places = if (res.data.isEmpty()) UiState.Empty else UiState.Success(res.data))
                }
                is AppResult.Error -> _state.update { it.copy(places = UiState.Error(res.error.message, res.error.code)) }
                AppResult.Loading -> Unit
            }
        }
    }

    private fun loadFilters() {
        viewModelScope.launch {
            when (val res = repo.provinces()) {
                is AppResult.Success -> _state.update { it.copy(provinces = res.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
        loadCommunes(null)
    }

    fun selectProvince(id: Long?) {
        _state.update { it.copy(selectedProvinceId = id, selectedCommuneId = null, communes = emptyList()) }
        loadCommunes(id)
        loadPlaces(null)
    }

    fun selectCommune(id: Long?) {
        _state.update { it.copy(selectedCommuneId = id) }
        loadPlaces(id)
    }

    private fun loadCommunes(provinceId: Long?) {
        viewModelScope.launch {
            when (val res = repo.communes(provinceId)) {
                is AppResult.Success -> _state.update { it.copy(communes = res.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
    }

    fun selectPlace(place: MapPlace?) = _state.update { it.copy(selectedPlace = place) }
}
