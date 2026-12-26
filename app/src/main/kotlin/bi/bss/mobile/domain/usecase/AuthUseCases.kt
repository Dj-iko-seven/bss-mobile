package bi.bss.mobile.domain.usecase

import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.domain.model.AuthSession
import bi.bss.mobile.domain.model.AuthUser
import bi.bss.mobile.domain.model.LoginRequest
import bi.bss.mobile.domain.model.RegisterOutcome
import bi.bss.mobile.domain.model.RegisterRequest
import bi.bss.mobile.domain.repository.AuthRepository

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(request: LoginRequest): AppResult<AuthSession> =
        repository.login(request)
}

class RegisterUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(request: RegisterRequest): AppResult<RegisterOutcome> =
        repository.register(request)
}

class LogoutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.logout()
}
