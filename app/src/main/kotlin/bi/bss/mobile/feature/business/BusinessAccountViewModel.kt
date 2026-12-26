package bi.bss.mobile.feature.business

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.common.UiState
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.ProfilEntrepriseRequete
import bi.bss.mobile.core.network.model.TypeDocumentReponse
import bi.bss.mobile.core.network.safeApiCall
import bi.bss.mobile.core.network.ApiErrorParser
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BusinessAccountState(
    val profile: UiState<bi.bss.mobile.core.network.model.ProfilEntrepriseReponse> = UiState.Loading,
    val requests: List<bi.bss.mobile.core.network.model.DemandeVerificationResponse> = emptyList(),
    val documentTypes: List<TypeDocumentReponse> = emptyList(),
    val specialties: List<bi.bss.mobile.core.network.model.SpecialiteEntrepriseResponse> = emptyList(),
    val activities: List<bi.bss.mobile.core.network.model.ActiviteEntrepriseResponse> = emptyList(),
    val interventionZones: List<bi.bss.mobile.core.network.model.ZoneInterventionResponse> = emptyList(),
    val busy: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

@HiltViewModel
class BusinessAccountViewModel @Inject constructor(
    private val repository: BusinessAccountRepository,
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : ViewModel() {
    private val mutableState = MutableStateFlow(BusinessAccountState())
    val state = mutableState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            mutableState.update { it.copy(profile = UiState.Loading, error = null) }
            when (val result = repository.profile()) {
                is AppResult.Success -> mutableState.update { it.copy(profile = UiState.Success(result.data)) }
                is AppResult.Error -> mutableState.update { it.copy(profile = UiState.Error(result.error.message, result.error.code)) }
                AppResult.Loading -> Unit
            }
            when (val result = repository.verificationRequests()) {
                is AppResult.Success -> mutableState.update { it.copy(requests = result.data) }
                is AppResult.Error -> mutableState.update { it.copy(error = result.error.message) }
                AppResult.Loading -> Unit
            }
            when (val result = safeApiCall(errors, { api.documents.listerTypes() }) { it }) {
                is AppResult.Success -> mutableState.update { it.copy(documentTypes = result.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
            when (val result = repository.specialties()) {
                is AppResult.Success -> mutableState.update { it.copy(specialties = result.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
            when (val result = repository.activities()) {
                is AppResult.Success -> mutableState.update { it.copy(activities = result.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
            when (val result = repository.interventionZones()) {
                is AppResult.Success -> mutableState.update { it.copy(interventionZones = result.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
    }

    fun saveProfile(request: ProfilEntrepriseRequete) {
        viewModelScope.launch {
            mutableState.update { it.copy(busy = true, error = null, message = null) }
            when (val result = repository.updateProfile(request)) {
                is AppResult.Success -> mutableState.update {
                    it.copy(profile = UiState.Success(result.data), busy = false, message = "Profil entreprise enregistré")
                }
                is AppResult.Error -> mutableState.update { it.copy(busy = false, error = result.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun requestVerification(note: String?) {
        viewModelScope.launch {
            mutableState.update { it.copy(busy = true, error = null, message = null) }
            when (val result = repository.requestVerification(note)) {
                is AppResult.Success -> {
                    mutableState.update { it.copy(busy = false, message = "Demande de vérification transmise") }
                    load()
                }
                is AppResult.Error -> mutableState.update { it.copy(busy = false, error = result.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun attachDocument(id: Long, typeDocumentId: Long, name: String, bytes: ByteArray, typePiece: String) {
        viewModelScope.launch {
            mutableState.update { it.copy(busy = true, error = null, message = null) }
            when (val result = repository.attachVerificationDocument(id, typeDocumentId, name, bytes, typePiece)) {
                is AppResult.Success -> {
                    mutableState.update { it.copy(busy = false, message = "Justificatif transmis de manière privée") }
                    load()
                }
                is AppResult.Error -> mutableState.update { it.copy(busy = false, error = result.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun addSpecialty(label: String) {
        viewModelScope.launch {
            when (val result = repository.addSpecialty(label)) {
                is AppResult.Success -> load()
                is AppResult.Error -> mutableState.update { it.copy(error = result.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun deleteSpecialty(id: Long) {
        viewModelScope.launch {
            when (val result = repository.deleteSpecialty(id)) {
                is AppResult.Success -> load()
                is AppResult.Error -> mutableState.update { it.copy(error = result.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun addActivity(label: String, description: String?) {
        viewModelScope.launch {
            when (val result = repository.addActivity(label, description)) {
                is AppResult.Success -> load()
                is AppResult.Error -> mutableState.update { it.copy(error = result.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun deleteActivity(id: Long) {
        viewModelScope.launch {
            when (val result = repository.deleteActivity(id)) {
                is AppResult.Success -> load()
                is AppResult.Error -> mutableState.update { it.copy(error = result.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun addInterventionZone(provinceId: Long?, communeId: Long?, label: String?) {
        viewModelScope.launch {
            when (val result = repository.addInterventionZone(provinceId, communeId, label)) {
                is AppResult.Success -> load()
                is AppResult.Error -> mutableState.update { it.copy(error = result.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun deleteInterventionZone(id: Long) {
        viewModelScope.launch {
            when (val result = repository.deleteInterventionZone(id)) {
                is AppResult.Success -> load()
                is AppResult.Error -> mutableState.update { it.copy(error = result.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun clearMessage() { mutableState.update { it.copy(message = null, error = null) } }
}
