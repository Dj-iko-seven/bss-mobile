package bi.bss.mobile.feature.superadmin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.common.UiState
import bi.bss.mobile.core.network.model.DecisionRequeteDecision
import bi.bss.mobile.core.network.model.VerificationRequeteResultat
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val repo: AdminRepository
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<AdminPublicAdminRequest>>>(UiState.Loading)
    val state: StateFlow<UiState<List<AdminPublicAdminRequest>>> = _state.asStateFlow()
    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            when (val res = repo.listPublicAdminRequests()) {
                is AppResult.Success -> _state.value = if (res.data.isEmpty()) UiState.Empty else UiState.Success(res.data)
                is AppResult.Error -> _state.value = UiState.Error(res.error.message, res.error.code)
                AppResult.Loading -> _state.value = UiState.Loading
            }
        }
    }

    fun verify(id: Long, resultat: VerificationRequeteResultat, observations: String?) {
        viewModelScope.launch {
            when (val res = repo.verify(id, resultat, observations)) {
                is AppResult.Success -> { _actionMessage.value = "Vérification enregistrée"; load() }
                is AppResult.Error -> _actionMessage.value = res.error.message
                AppResult.Loading -> Unit
            }
        }
    }

    fun decide(id: Long, decision: DecisionRequeteDecision, motif: String?) {
        viewModelScope.launch {
            when (val res = repo.decide(id, decision, motif)) {
                is AppResult.Success -> { _actionMessage.value = "Décision enregistrée"; load() }
                is AppResult.Error -> _actionMessage.value = res.error.message
                AppResult.Loading -> Unit
            }
        }
    }

    fun clearMessage() { _actionMessage.value = null }
}
