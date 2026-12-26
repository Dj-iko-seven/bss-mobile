package bi.bss.mobile.feature.publicservices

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

data class PublicServicesUiState(
    val services: UiState<List<PublicServiceItem>> = UiState.Loading,
    val informations: List<InformationItem> = emptyList(),
    val selectedService: PublicServiceItem? = null,
    val procedures: UiState<List<ProcedureItem>> = UiState.Empty
)

@HiltViewModel
class PublicServicesViewModel @Inject constructor(
    private val repo: PublicServicesRepository
) : ViewModel() {
    private val _state = MutableStateFlow(PublicServicesUiState())
    val state: StateFlow<PublicServicesUiState> = _state.asStateFlow()
    private var query: String? = null

    init {
        load()
        loadInformations()
    }

    fun load(search: String? = query) {
        query = search
        viewModelScope.launch {
            _state.update { it.copy(services = UiState.Loading) }
            when (val res = repo.list(search)) {
                is AppResult.Success -> _state.update {
                    it.copy(services = if (res.data.isEmpty()) UiState.Empty else UiState.Success(res.data))
                }
                is AppResult.Error -> _state.update { it.copy(services = UiState.Error(res.error.message, res.error.code)) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun loadInformations() {
        viewModelScope.launch {
            when (val res = repo.informations()) {
                is AppResult.Success -> _state.update { it.copy(informations = res.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
    }

    fun openService(service: PublicServiceItem) {
        _state.update { it.copy(selectedService = service, procedures = UiState.Loading) }
        viewModelScope.launch {
            when (val res = repo.procedures(service.id)) {
                is AppResult.Success -> _state.update {
                    it.copy(procedures = if (res.data.isEmpty()) UiState.Empty else UiState.Success(res.data))
                }
                is AppResult.Error -> _state.update { it.copy(procedures = UiState.Error(res.error.message, res.error.code)) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun closeService() = _state.update { it.copy(selectedService = null, procedures = UiState.Empty) }
}
