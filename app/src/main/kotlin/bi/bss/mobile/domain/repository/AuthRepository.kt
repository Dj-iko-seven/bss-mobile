package bi.bss.mobile.domain.repository

import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.domain.model.AuthSession
import bi.bss.mobile.domain.model.AuthTokens
import bi.bss.mobile.domain.model.AuthUser
import bi.bss.mobile.domain.model.LoginRequest
import bi.bss.mobile.domain.model.RegisterOutcome
import bi.bss.mobile.domain.model.RegisterRequest

/** Contrat métier de l'authentification. L'implémentation est dans `data`. */
interface AuthRepository {
    suspend fun login(request: LoginRequest): AppResult<AuthSession>
    suspend fun register(request: RegisterRequest): AppResult<RegisterOutcome>

    /**
     * Non supporté: `bss-openapi.json` ne contient aucun endpoint de refresh.
     * Conservé dans le contrat pour ne pas inventer de capacité côté client.
     */
    suspend fun refresh(refreshToken: String): AppResult<AuthTokens>

    suspend fun logout()
}
