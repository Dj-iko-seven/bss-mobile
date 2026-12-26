package bi.bss.mobile.feature.tenders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class TendersViewModel @Inject constructor(
    private val repo: TendersRepository
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<TenderItem>>>(UiState.Loading)
    val state: StateFlow<UiState<List<TenderItem>>> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            when (val res = repo.list()) {
                is AppResult.Success -> _state.value = if (res.data.isEmpty()) UiState.Empty else UiState.Success(res.data)
                is AppResult.Error -> _state.value = UiState.Error(res.error.message, res.error.code)
                AppResult.Loading -> _state.value = UiState.Loading
            }
        }
    }
}
