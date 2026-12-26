package bi.bss.mobile.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.common.UiState
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.PreferenceRequeteCanal
import bi.bss.mobile.core.network.model.TypeDocumentReponse
import bi.bss.mobile.core.network.safeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountUiState(
    val profile: UiState<AccountProfile> = UiState.Loading,
    val preferences: List<NotificationPref> = emptyList(),
    val requests: List<AdminRequest> = emptyList(),
    val sessions: List<SessionInfo> = emptyList(),
    val documentTypes: List<TypeDocumentReponse> = emptyList(),
    val busy: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val verificationSent: String? = null
)

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val repo: AccountRepository,
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : ViewModel() {
    private val _state = MutableStateFlow(AccountUiState())
    val state: StateFlow<AccountUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(profile = UiState.Loading, error = null) }
            when (val res = repo.me()) {
                is AppResult.Success -> _state.update { it.copy(profile = UiState.Success(res.data)) }
                is AppResult.Error -> _state.update { it.copy(profile = UiState.Error(res.error.message, res.error.code)) }
                AppResult.Loading -> Unit
            }
            loadAuxiliary()
        }
    }

    private fun loadAuxiliary() {
        viewModelScope.launch {
            when (val res = repo.notificationPreferences()) {
                is AppResult.Success -> _state.update { it.copy(preferences = res.data) }
                is AppResult.Error -> _state.update { it.copy(error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
        viewModelScope.launch {
            when (val res = repo.sessions()) {
                is AppResult.Success -> _state.update { it.copy(sessions = res.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
        viewModelScope.launch {
            when (val res = repo.myPublicAdminRequests()) {
                is AppResult.Success -> _state.update { it.copy(requests = res.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
        viewModelScope.launch {
            when (val res = safeApiCall(errors, { api.documents.listerTypes() }) { it }) {
                is AppResult.Success -> _state.update { it.copy(documentTypes = res.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
    }

    fun savePhone(telephone: String, codeLangue: String?) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = null, error = null) }
            when (val res = repo.updateProfile(telephone.takeIf { it.isNotBlank() }, codeLangue)) {
                is AppResult.Success -> _state.update {
                    it.copy(busy = false, profile = UiState.Success(res.data), message = "Profil mis à jour")
                }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun saveLanguage(codeLangue: String, onApplied: (String) -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = null, error = null) }
            when (val res = repo.setLanguagePreference(codeLangue)) {
                is AppResult.Success -> {
                    onApplied(codeLangue)
                    _state.update { it.copy(busy = false, message = "Langue enregistrée") }
                    load()
                }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun changePassword(ancien: String, nouveau: String) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = null, error = null) }
            when (val res = repo.changePassword(ancien, nouveau)) {
                is AppResult.Success -> _state.update { it.copy(busy = false, message = "Mot de passe modifié") }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun requestVerification(target: String) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = null, error = null, verificationSent = null) }
            val res = if (target == "EMAIL") repo.requestEmailVerification() else repo.requestPhoneVerification()
            _state.update {
                when (res) {
                    is AppResult.Success -> it.copy(busy = false, verificationSent = target, message = "Code envoyé")
                    is AppResult.Error -> it.copy(busy = false, error = res.error.message)
                    AppResult.Loading -> it.copy(busy = false)
                }
            }
        }
    }

    fun confirmVerification(target: String, code: String) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = null, error = null) }
            val res = if (target == "EMAIL") repo.confirmEmailVerification(code) else repo.confirmPhoneVerification(code)
            _state.update {
                when (res) {
                    is AppResult.Success -> it.copy(busy = false, verificationSent = null, message = "Vérification confirmée")
                    is AppResult.Error -> it.copy(busy = false, error = res.error.message)
                    AppResult.Loading -> it.copy(busy = false)
                }
            }
            if (res is AppResult.Success) load()
        }
    }

    fun togglePreference(type: String, canal: PreferenceRequeteCanal, actif: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null, message = null) }
            when (val res = repo.setNotificationPreference(type, canal, actif)) {
                is AppResult.Success -> {
                    _state.update { s -> s.copy(busy = false, preferences = s.preferences.map {
                        if (it.typeNotification == type && it.canal == canal.name) it.copy(estActif = actif) else it
                    }) }
                }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun attachDocument(demandeId: Long, typeDocumentId: Long, nom: String, bytes: ByteArray, typeJustificatif: String) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = null, error = null) }
            when (val res = repo.attachDocumentToRequest(demandeId, typeDocumentId, nom, bytes, typeJustificatif)) {
                is AppResult.Success -> _state.update { it.copy(busy = false, message = "Justificatif transmis") }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun revokeSession(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null, message = null) }
            when (val res = repo.revokeSession(id)) {
                is AppResult.Success -> {
                    _state.update { s -> s.copy(busy = false, sessions = s.sessions.filterNot { it.id == id }, message = "Session révoquée") }
                }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null, error = null) }
}
