package bi.bss.mobile.feature.cms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.model.PageDetailReponse
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PublicCmsState(
    val pages: List<CmsPage> = emptyList(),
    val selectedCode: String? = null,
    val detail: PageDetailReponse? = null,
    val loading: Boolean = true
)

@HiltViewModel
class PublicCmsViewModel @Inject constructor(
    private val repo: CmsRepository
) : ViewModel() {
    private val _state = MutableStateFlow(PublicCmsState())
    val state: StateFlow<PublicCmsState> = _state.asStateFlow()

    init { loadLanding() }

    fun loadLanding() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true) }
            when (val res = repo.publicPages()) {
                is AppResult.Success -> {
                    val firstPublished = res.data.firstOrNull()
                    _state.update { it.copy(pages = res.data, selectedCode = firstPublished?.code) }
                    val code = firstPublished?.code
                    if (code != null) {
                        when (val detail = repo.publicPage(code)) {
                            is AppResult.Success -> _state.update { it.copy(detail = detail.data, loading = false) }
                            is AppResult.Error -> _state.update { it.copy(loading = false) }
                            AppResult.Loading -> Unit
                        }
                    } else {
                        _state.update { it.copy(loading = false) }
                    }
                }
                is AppResult.Error -> _state.update { it.copy(loading = false) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun openPage(code: String) {
        viewModelScope.launch {
            _state.update { it.copy(selectedCode = code, detail = null, loading = true) }
            when (val res = repo.publicPage(code)) {
                is AppResult.Success -> _state.update { it.copy(detail = res.data, loading = false) }
                is AppResult.Error -> _state.update { it.copy(loading = false) }
                AppResult.Loading -> Unit
            }
        }
    }
}
