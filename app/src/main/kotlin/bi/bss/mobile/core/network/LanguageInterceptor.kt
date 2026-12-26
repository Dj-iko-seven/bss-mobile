package bi.bss.mobile.core.network

import bi.bss.mobile.core.i18n.AppLocaleManager
import okhttp3.Interceptor
import okhttp3.Response

/** Ajoute Accept-Language selon la langue active (fr, rn, en, sw). */
class LanguageInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val lang = AppLocaleManager.currentTag().ifBlank { "fr" }
        val request = chain.request().newBuilder()
            .header("Accept-Language", lang)
            .build()
        return chain.proceed(request)
    }
}
