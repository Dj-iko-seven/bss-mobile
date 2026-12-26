package bi.bss.mobile.feature.publicadmin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.common.UiState
import bi.bss.mobile.core.network.model.ChangementStatutRequeteStatut
import bi.bss.mobile.core.network.model.DemandeRequeteTypeDemande
import bi.bss.mobile.core.network.model.InformationRequete
import bi.bss.mobile.core.network.model.InformationRequeteStatut
import bi.bss.mobile.core.network.model.ServiceRequete
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PublicAdminUiState(
    val dashboard: UiState<PublicAdminDashboardData> = UiState.Loading,
    val message: String? = null,
    val error: String? = null,
    val busy: Boolean = false
)

@HiltViewModel
class PublicAdminViewModel @Inject constructor(
    private val repo: PublicAdminRepository
) : ViewModel() {
    private val _state = MutableStateFlow(PublicAdminUiState())
    val state: StateFlow<PublicAdminUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = PublicAdminUiState(dashboard = UiState.Loading)
            when (val res = repo.dashboard()) {
                is AppResult.Success -> _state.value = PublicAdminUiState(
                    dashboard = if (res.data.myRequests.isEmpty() && res.data.scopedServices.isEmpty() && res.data.scopedTickets.isEmpty())
                        UiState.Empty else UiState.Success(res.data)
                )
                is AppResult.Error -> _state.value = PublicAdminUiState(dashboard = UiState.Error(res.error.message, res.error.code))
                AppResult.Loading -> Unit
            }
        }
    }

    fun submitRequest(type: DemandeRequeteTypeDemande, titre: String, description: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(busy = true, error = null, message = null)
            when (val res = repo.submitRequest(type, titre, description)) {
                is AppResult.Success -> {
                    _state.value = _state.value.copy(busy = false, message = "Demande ${res.data.reference ?: ""} transmise")
                    load()
                }
                is AppResult.Error -> _state.value = _state.value.copy(busy = false, error = res.error.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun createService(name: String, description: String, conditions: String, cost: Double?) {
        val id = (_state.value.dashboard as? UiState.Success)?.data?.institutionId ?: return
        viewModelScope.launch {
            _state.value = _state.value.copy(busy = true, error = null)
            when (val res = repo.createService(id, ServiceRequete(
                institutionId = id, nom = name, description = description,
                conditionsAcces = conditions.ifBlank { null }, cout = cost
            ))) {
                is AppResult.Success -> { _state.value = _state.value.copy(busy = false, message = "Service enregistré"); load() }
                is AppResult.Error -> _state.value = _state.value.copy(busy = false, error = res.error.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun createInformation(title: String, content: String, type: String) {
        val id = (_state.value.dashboard as? UiState.Success)?.data?.institutionId ?: return
        viewModelScope.launch {
            _state.value = _state.value.copy(busy = true, error = null)
            when (val res = repo.createInformation(id, InformationRequete(
                institutionId = id, titre = title, contenu = content, typeInformation = type,
                statut = InformationRequeteStatut.BROUILLON
            ))) {
                is AppResult.Success -> { _state.value = _state.value.copy(busy = false, message = "Information enregistrée en brouillon"); load() }
                is AppResult.Error -> _state.value = _state.value.copy(busy = false, error = res.error.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun publishInformation(id: Long) {
        viewModelScope.launch {
            when (val res = repo.publishInformation(id)) {
                is AppResult.Success -> { _state.value = _state.value.copy(message = "Information publiée"); load() }
                is AppResult.Error -> _state.value = _state.value.copy(error = res.error.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun replyToTicket(id: Long, text: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(busy = true, error = null)
            when (val res = repo.replyToTicket(id, text)) {
                is AppResult.Success -> { _state.value = _state.value.copy(busy = false, message = "Réponse envoyée"); load() }
                is AppResult.Error -> _state.value = _state.value.copy(busy = false, error = res.error.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun updateTicketStatus(id: Long, status: ChangementStatutRequeteStatut) {
        viewModelScope.launch {
            when (val res = repo.updateTicketStatus(id, status)) {
                is AppResult.Success -> { _state.value = _state.value.copy(message = "Statut de la demande mis à jour"); load() }
                is AppResult.Error -> _state.value = _state.value.copy(error = res.error.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun clearMessage() {
        _state.value = _state.value.copy(message = null, error = null)
    }
}
