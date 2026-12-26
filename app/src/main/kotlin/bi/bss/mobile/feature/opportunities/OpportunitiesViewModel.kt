package bi.bss.mobile.feature.opportunities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.common.UiState
import bi.bss.mobile.core.network.model.CompetenceRequeteNiveau
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OpportunitiesUiState(
    val all: UiState<List<OpportunityItem>> = UiState.Loading,
    val forMe: UiState<List<OpportunityItem>> = UiState.Loading,
    val skills: List<SkillItem> = emptyList(),
    val specialties: List<SpecialtyItem> = emptyList(),
    val mySpecialties: List<SpecialtyItem> = emptyList(),
    val applications: List<ApplicationItem> = emptyList(),
    val message: String? = null,
    val error: String? = null,
    val busy: Boolean = false
)

@HiltViewModel
class OpportunitiesViewModel @Inject constructor(
    private val repo: OpportunitiesRepository
) : ViewModel() {
    private val _state = MutableStateFlow(OpportunitiesUiState())
    val state: StateFlow<OpportunitiesUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        loadAll()
        loadForMe()
        loadSkills()
        viewModelScope.launch {
            when (val res = repo.myApplications()) {
                is AppResult.Success -> _state.update { it.copy(applications = res.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
    }

    fun loadAll() {
        viewModelScope.launch {
            _state.update { it.copy(all = UiState.Loading) }
            when (val res = repo.listAll()) {
                is AppResult.Success -> _state.update {
                    it.copy(all = if (res.data.isEmpty()) UiState.Empty else UiState.Success(res.data))
                }
                is AppResult.Error -> _state.update { it.copy(all = UiState.Error(res.error.message, res.error.code)) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun loadForMe() {
        viewModelScope.launch {
            _state.update { it.copy(forMe = UiState.Loading) }
            when (val res = repo.listForMe()) {
                is AppResult.Success -> _state.update {
                    it.copy(forMe = if (res.data.isEmpty()) UiState.Empty else UiState.Success(res.data))
                }
                is AppResult.Error -> _state.update { it.copy(forMe = UiState.Error(res.error.message, res.error.code)) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun loadSkills() {
        viewModelScope.launch {
            when (val res = repo.mySkills()) {
                is AppResult.Success -> _state.update { it.copy(skills = res.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
        viewModelScope.launch {
            when (val res = repo.publicSpecialties()) {
                is AppResult.Success -> _state.update { it.copy(specialties = res.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
        viewModelScope.launch {
            when (val res = repo.mySpecialties()) {
                is AppResult.Success -> _state.update { it.copy(mySpecialties = res.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
    }

    fun apply(opportuniteId: Long, message: String?) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = null, error = null) }
            when (val res = repo.apply(opportuniteId, message)) {
                is AppResult.Success -> {
                    _state.update { it.copy(busy = false, message = "Candidature envoyée") }
                    load()
                }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun addSkill(libelle: String, niveau: CompetenceRequeteNiveau) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = null, error = null) }
            when (val res = repo.addSkill(libelle, niveau)) {
                is AppResult.Success -> { _state.update { it.copy(busy = false, message = "Compétence ajoutée") }; loadSkills() }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun deleteSkill(id: Long) {
        viewModelScope.launch {
            when (val res = repo.deleteSkill(id)) {
                is AppResult.Success -> loadSkills()
                is AppResult.Error -> _state.update { it.copy(error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun addSpecialty(specialiteId: Long) {
        viewModelScope.launch {
            when (val res = repo.addSpecialty(specialiteId)) {
                is AppResult.Success -> {
                    _state.update { it.copy(message = "Spécialité ajoutée") }
                    loadSkills()
                }
                is AppResult.Error -> _state.update { it.copy(error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun deleteSpecialty(id: Long) {
        viewModelScope.launch {
            when (val res = repo.deleteSpecialty(id)) {
                is AppResult.Success -> loadSkills()
                is AppResult.Error -> _state.update { it.copy(error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null, error = null) }
}
