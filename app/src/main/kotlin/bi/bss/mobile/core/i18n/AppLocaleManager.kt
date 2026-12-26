package bi.bss.mobile.core.i18n

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

object AppLocaleManager {
    private val supportedLanguages = setOf("fr", "rn", "en", "sw")

    /** Changes and persists the application's language through AndroidX AppCompat. */
    fun changerLangue(codeLangue: String) {
        val safeLanguage = codeLangue
            .trim()
            .lowercase()
            .takeIf { it in supportedLanguages }
            ?: "fr"
        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(safeLanguage)
        )
    }

    /** Compatibility wrapper for existing callers. */
    fun applyLanguage(tag: String) = changerLangue(tag)

    fun currentTag(): String {
        val tags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        return if (tags.isBlank()) "fr" else tags.split(",").first()
    }
}
