package bi.bss.mobile.core.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Le jeton d'accès reste en mémoire. Seul le jeton de renouvellement est conservé
 * chiffré avec une clé Android Keystore.
 */
interface TokenStore {
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun saveTokens(accessToken: String, refreshToken: String?)
    fun clear()
}

class SecureTokenStore(context: Context) : TokenStore {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    @Volatile
    private var accessToken: String? = null

    private val lock = Any()

    override fun getAccessToken(): String? = accessToken

    override fun getRefreshToken(): String? =
        synchronized(lock) { prefs.getString(KEY_REFRESH, null) }

    override fun saveTokens(accessToken: String, refreshToken: String?) {
        this.accessToken = accessToken
        synchronized(lock) {
            prefs.edit().apply {
                if (refreshToken == null) remove(KEY_REFRESH) else putString(KEY_REFRESH, refreshToken)
            }.apply()
        }
    }

    override fun clear() {
        accessToken = null
        synchronized(lock) {
            prefs.edit().remove(KEY_REFRESH).apply()
        }
    }

    private companion object {
        const val PREFS_NAME = "bss_secure_tokens"
        const val KEY_REFRESH = "refresh_token"
    }
}

/** Stockage en mémoire pour les tests unitaires et les aperçus. */
class InMemoryTokenStore : TokenStore {
    @Volatile private var access: String? = null
    @Volatile private var refresh: String? = null

    override fun getAccessToken(): String? = access
    override fun getRefreshToken(): String? = refresh

    override fun saveTokens(accessToken: String, refreshToken: String?) {
        access = accessToken
        refresh = refreshToken
    }

    override fun clear() {
        access = null
        refresh = null
    }
}
