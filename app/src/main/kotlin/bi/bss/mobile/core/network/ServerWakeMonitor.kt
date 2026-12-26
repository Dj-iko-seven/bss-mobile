package bi.bss.mobile.core.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Détecte un réveil de l'instance Render Free : si une requête reste en cours
 * au-delà de [SLOW_THRESHOLD_MS], expose un indicateur « réveil serveur en cours ».
 */
object ServerWakeMonitor {
    private const val SLOW_THRESHOLD_MS = 10_000L

    private val scheduler = Executors.newSingleThreadScheduledExecutor { r ->
        Thread(r, "bss-wake-monitor").apply { isDaemon = true }
    }
    private val _slow = MutableStateFlow(false)
    val slow: StateFlow<Boolean> = _slow.asStateFlow()

    private val lock = Any()
    private var inFlight = 0
    private var slowRequests = 0

    fun begin(): () -> Unit {
        synchronized(lock) { inFlight++ }
        val task = scheduler.schedule({
            synchronized(lock) {
                slowRequests++
                _slow.value = slowRequests > 0 && inFlight > 0
            }
        }, SLOW_THRESHOLD_MS, TimeUnit.MILLISECONDS)
        var ended = false
        return {
            if (!ended) {
                ended = true
                task.cancel(false)
                synchronized(lock) {
                    inFlight = (inFlight - 1).coerceAtLeast(0)
                    if (inFlight == 0) {
                        slowRequests = 0
                        _slow.value = false
                    }
                }
            }
        }
    }
}
