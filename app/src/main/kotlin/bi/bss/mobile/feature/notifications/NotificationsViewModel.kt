package bi.bss.mobile.feature.notifications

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

data class NotificationsUiState(
    val items: UiState<List<NotificationItem>> = UiState.Loading,
    val unreadCount: Long = 0
)

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val repo: NotificationsRepository
) : ViewModel() {
    private val _state = MutableStateFlow(NotificationsUiState())
    val state: StateFlow<NotificationsUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(items = UiState.Loading) }
            when (val res = repo.list()) {
                is AppResult.Success -> _state.update {
                    it.copy(items = if (res.data.isEmpty()) UiState.Empty else UiState.Success(res.data))
                }
                is AppResult.Error -> _state.update { it.copy(items = UiState.Error(res.error.message, res.error.code)) }
                AppResult.Loading -> Unit
            }
            refreshUnreadCount()
        }
    }

    private fun refreshUnreadCount() {
        viewModelScope.launch {
            when (val res = repo.unreadCount()) {
                is AppResult.Success -> _state.update { it.copy(unreadCount = res.data) }
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
    }

    fun markRead(id: Long) {
        viewModelScope.launch {
            when (val res = repo.markRead(id)) {
                is AppResult.Success -> load()
                is AppResult.Error -> Unit
                AppResult.Loading -> Unit
            }
        }
    }
}
