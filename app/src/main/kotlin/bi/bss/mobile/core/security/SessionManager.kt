package bi.bss.mobile.core.security

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import bi.bss.mobile.core.common.AccountStatus
import bi.bss.mobile.core.common.UserRole
import bi.bss.mobile.core.common.UserSession

/**
 * Session active en mémoire. Le jeton JWT reste dans [TokenStore] (EncryptedSharedPreferences).
 * Les métadonnées non sensibles (rôle, nom, statut, langue) sont persistées pour restaurer la session.
 */
class SessionManager(
    context: Context,
    private val tokenStore: TokenStore
) {
    private val prefs = context.getSharedPreferences("bss_session_meta", Context.MODE_PRIVATE)
    private val _session = mutableStateOf<UserSession?>(restoreSession())
    val session: State<UserSession?> = _session

    var selectedLanguage: String
        get() = prefs.getString(KEY_LANG, "").orEmpty()
        set(value) { prefs.edit().putString(KEY_LANG, value).apply() }

    fun isLoggedIn(): Boolean = _session.value != null || !tokenStore.getAccessToken().isNullOrBlank()

    fun signIn(session: UserSession) {
        _session.value = session
        selectedLanguage = session.language
        prefs.edit()
            .putString(KEY_USER_ID, session.userId)
            .putString(KEY_DISPLAY_NAME, session.displayName)
            .putString(KEY_ROLE, session.role.name)
            .putString(KEY_STATUS, session.status.name)
            .putString(KEY_LANG, session.language)
            .apply()
    }

    fun signOut() {
        _session.value = null
        tokenStore.clear()
        prefs.edit()
            .remove(KEY_USER_ID)
            .remove(KEY_DISPLAY_NAME)
            .remove(KEY_ROLE)
            .remove(KEY_STATUS)
            .apply()
        // La langue choisie est conservée intentionnellement.
    }

    fun hasRole(vararg roles: UserRole): Boolean {
        val current = _session.value ?: return false
        return current.role in roles && current.status == AccountStatus.ACTIVE
    }

    private fun restoreSession(): UserSession? {
        val token = tokenStore.getAccessToken() ?: return null
        val id = prefs.getString(KEY_USER_ID, null) ?: return null
        val role = runCatching { UserRole.valueOf(prefs.getString(KEY_ROLE, null).orEmpty()) }.getOrDefault(UserRole.CITIZEN)
        val status = runCatching { AccountStatus.valueOf(prefs.getString(KEY_STATUS, null).orEmpty()) }.getOrDefault(AccountStatus.UNKNOWN)
        val name = prefs.getString(KEY_DISPLAY_NAME, "") ?: ""
        val lang = prefs.getString(KEY_LANG, "fr") ?: "fr"
        return UserSession(userId = id, displayName = name, role = role, status = status, language = lang, token = token)
    }

    companion object {
        private const val KEY_LANG = "selected_language"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_ROLE = "role"
        private const val KEY_STATUS = "status"
    }
}
