package bi.bss.mobile.core.network

import bi.bss.mobile.core.security.TokenStore
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Ajoute Authorization: Bearer <token> pour les endpoints protégés.
 * Sur 401/403 (session invalide/expirée), purge le token local.
 */
class AuthInterceptor(
    private val tokenStore: TokenStore,
    private val onUnauthorized: () -> Unit = {}
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath

        if (isPublicAuthEndpoint(path)) {
            return chain.proceed(original)
        }

        val token = tokenStore.getAccessToken()
        val request = if (token.isNullOrBlank()) {
            original
        } else {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }

        val response = chain.proceed(request)
        if ((response.code == 401 || response.code == 403) && !token.isNullOrBlank()) {
            tokenStore.clear()
            onUnauthorized()
        }
        return response
    }

    private fun isPublicAuthEndpoint(path: String): Boolean {
        val publicAuthPrefixes = listOf(
            "/api/auth/connexion",
            "/api/auth/inscription",
            "/api/auth/mot-de-passe/oublie",
            "/api/auth/mot-de-passe/reinitialiser",
        )
        return publicAuthPrefixes.any { path.startsWith(it) }
    }
}
