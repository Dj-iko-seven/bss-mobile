package bi.bss.mobile.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.common.UserSession
import bi.bss.mobile.core.security.SessionManager
import bi.bss.mobile.domain.model.AuthSession
import bi.bss.mobile.domain.model.LoginRequest
import bi.bss.mobile.domain.model.RegisterRequest
import bi.bss.mobile.domain.usecase.LoginUseCase
import bi.bss.mobile.domain.usecase.LogoutUseCase
import bi.bss.mobile.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val motDePasse: String = "",
    val isLoading: Boolean = false,
    val isSlowNetworkWarning: Boolean = false,
    val errorMessage: String? = null,
    val errorCode: String? = null,
    val isAuthenticated: Boolean = false,
    val authenticatedSession: AuthSession? = null,
    val registrationCompleted: Boolean = false,
    val registrationDemandeId: Long? = null,
    val registrationStatutDemande: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState(isAuthenticated = sessionManager.isLoggedIn()))
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null, errorCode = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(motDePasse = value, errorMessage = null, errorCode = null) }
    }

    fun login() {
        val current = _uiState.value
        val email = current.email.trim()
        val password = current.motDePasse
        when {
            email.isBlank() -> {
                _uiState.update { it.copy(errorCode = "EMAIL_REQUIRED", errorMessage = null) }
                return
            }
            !EMAIL_REGEX.matches(email) -> {
                _uiState.update { it.copy(errorCode = "EMAIL_INVALID", errorMessage = null) }
                return
            }
            password.isBlank() -> {
                _uiState.update { it.copy(errorCode = "PASSWORD_REQUIRED", errorMessage = null) }
                return
            }
            current.isLoading -> return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, isSlowNetworkWarning = false, errorMessage = null, errorCode = null)
            }
            val warningJob: Job = launch {
                delay(SLOW_NETWORK_WARNING_MILLIS)
                _uiState.update { if (it.isLoading) it.copy(isSlowNetworkWarning = true) else it }
            }
            try {
                when (val result = loginUseCase(LoginRequest(email, password))) {
                    is AppResult.Success -> {
                        val user = result.data.user
                        if (user != null) {
                            sessionManager.signIn(
                                UserSession(
                                    userId = user.id,
                                    displayName = user.displayName,
                                    role = user.role,
                                    status = user.status,
                                    language = user.language,
                                    token = result.data.tokens.accessToken
                                )
                            )
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isSlowNetworkWarning = false,
                                isAuthenticated = true,
                                authenticatedSession = result.data,
                                errorMessage = null,
                                errorCode = null
                            )
                        }
                    }
                    is AppResult.Error -> {
                        if (result.error.httpStatus == 401) sessionManager.signOut()
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isSlowNetworkWarning = false,
                                isAuthenticated = false,
                                authenticatedSession = null,
                                errorMessage = result.error.message,
                                errorCode = result.error.code ?: result.error.httpStatus?.toString()
                            )
                        }
                    }
                    AppResult.Loading -> Unit
                }
            } finally {
                warningJob.cancel()
                _uiState.update { it.copy(isLoading = false, isSlowNetworkWarning = false) }
            }
        }
    }

    fun register(request: RegisterRequest) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, errorCode = null, registrationCompleted = false) }
            when (val result = registerUseCase(request)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        registrationCompleted = true,
                        registrationDemandeId = result.data.demandeId,
                        registrationStatutDemande = result.data.statutDemande
                    )
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.error.message, errorCode = result.error.code)
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun logout() {
        _uiState.update {
            it.copy(
                isAuthenticated = false,
                authenticatedSession = null,
                isLoading = false,
                isSlowNetworkWarning = false,
                errorMessage = null,
                errorCode = null
            )
        }
        viewModelScope.launch {
            try {
                logoutUseCase()
            } finally {
                sessionManager.signOut()
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null, errorCode = null) }

    fun clearRegistrationState() = _uiState.update {
        it.copy(registrationCompleted = false, registrationDemandeId = null, registrationStatutDemande = null)
    }

    private companion object {
        const val SLOW_NETWORK_WARNING_MILLIS = 10_000L
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
