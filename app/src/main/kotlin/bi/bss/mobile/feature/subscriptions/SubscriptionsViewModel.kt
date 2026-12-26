package bi.bss.mobile.feature.subscriptions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SubscriptionsUiState(
    val plans: UiState<List<SubscriptionPlan>> = UiState.Loading,
    val payment: PaymentFlow? = null,
    val status: String? = null,
    val busy: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class SubscriptionsViewModel @Inject constructor(
    private val repo: SubscriptionsRepository
) : ViewModel() {
    private val _state = MutableStateFlow(SubscriptionsUiState())
    val state: StateFlow<SubscriptionsUiState> = _state.asStateFlow()
    private var pollJob: Job? = null

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(plans = UiState.Loading, error = null) }
            when (val res = repo.plans()) {
                is AppResult.Success -> _state.update {
                    it.copy(plans = if (res.data.isEmpty()) UiState.Empty else UiState.Success(res.data))
                }
                is AppResult.Error -> _state.update { it.copy(plans = UiState.Error(res.error.message, res.error.code)) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun startPayment(formule: SubscriptionPlan, phoneNumber: String?) {
        pollJob?.cancel()
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null, payment = null, status = null) }
            when (val res = repo.initiate(formule, phoneNumber)) {
                is AppResult.Success -> {
                    _state.update { it.copy(busy = false, payment = res.data, status = res.data.status) }
                    res.data.reference?.let { pollStatus(it) }
                }
                is AppResult.Error -> _state.update { it.copy(busy = false, error = res.error.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    private fun pollStatus(reference: String) {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            repeat(20) {
                delay(3000)
                when (val res = repo.status(reference)) {
                    is AppResult.Success -> {
                        val s = res.data
                        _state.update { it.copy(status = s) }
                        if (s != null && s.uppercase() in TERMINAL) return@launch
                    }
                    is AppResult.Error -> _state.update { it.copy(error = res.error.message) }
                    AppResult.Loading -> Unit
                }
            }
        }
    }

    fun clearError() = _state.update { it.copy(error = null) }

    override fun onCleared() {
        pollJob?.cancel()
        super.onCleared()
    }

    private companion object {
        val TERMINAL = setOf("SUCCESS", "FAILED", "REFUNDED", "CANCELLED", "ANNULE", "REJETE", "ECHECE", "COMPLETE")
    }
}
