package bi.bss.mobile.core.network

import okhttp3.Interceptor
import okhttp3.Response

/** Alimente [ServerWakeMonitor] pour afficher l'indicateur de réveil serveur. */
class SlowNetworkInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val end = ServerWakeMonitor.begin()
        return try {
            chain.proceed(chain.request())
        } finally {
            end()
        }
    }
}
