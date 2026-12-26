package bi.bss.mobile.feature.support

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.common.UiState
import bi.bss.mobile.core.network.model.DemandeRequeteTypeDemande
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SupportUiState(
    val tickets: UiState<List<SupportTicket>> = UiState.Loading,
    val selectedDetail: Triple<SupportTicket, List<SupportMessage>, List<Long>>? = null,
    val creating: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

@HiltViewModel
class SupportViewModel @Inject constructor(
    private val repo: SupportRepository
) : ViewModel() {
    private val _state = MutableStateFlow(SupportUiState())
    val state: StateFlow<SupportUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(tickets = UiState.Loading, error = null) }
            when (val res = repo.myTickets()) {
                is AppResult.Success -> _state.update {
                    it.copy(tickets = if (res.data.isEmpty()) UiState.Empty else UiState.Success(res.data))
                }
                is AppResult.Error -> _state.update { it.copy(tickets = UiState.Error(res.error.message, res.error.code)) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun create(subject: String, description: String, type: DemandeRequeteTypeDemande, onDone: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(creating = true, error = null) }
            when (val res = repo.create(subject, description, type)) {
                is AppResult.Success -> { _state.update { it.copy(creating = false, message = "Demande ${res.data.reference} créée") }; load(); onDone() }
                is AppResult.Error -> _state.update { it.copy(creating = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun openTicket(id: Long) {
        viewModelScope.launch {
            when (val res = repo.detail(id)) {
                is AppResult.Success -> _state.update { it.copy(selectedDetail = res.data, error = null) }
                is AppResult.Error -> _state.update { it.copy(error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun closeTicket() = _state.update { it.copy(selectedDetail = null) }

    fun sendMessage(id: Long, contenu: String, onSent: () -> Unit) {
        viewModelScope.launch {
            when (val res = repo.sendMessage(id, contenu)) {
                is AppResult.Success -> { onSent(); openTicket(id) }
                is AppResult.Error -> _state.update { it.copy(error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun deleteTicket(id: Long) {
        viewModelScope.launch {
            when (val res = repo.deleteTicket(id)) {
                is AppResult.Success -> { _state.update { it.copy(selectedDetail = null, message = "Demande supprimée") }; load() }
                is AppResult.Error -> _state.update { it.copy(error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null, error = null) }
}
